package ru.mesh.expressive.data.repository

import com.google.gson.Gson
import ru.mesh.expressive.data.model.AttendanceType
import ru.mesh.expressive.data.model.HomeworkAttachmentItem
import ru.mesh.expressive.data.model.HomeworkItem
import ru.mesh.expressive.data.model.LessonMaterialItem
import ru.mesh.expressive.data.model.LessonScheduleItem
import ru.mesh.expressive.data.model.MarkItem
import ru.mesh.expressive.data.model.PeriodScheduleItemDTO
import ru.mesh.expressive.data.model.StudentProfile
import ru.mesh.expressive.data.model.StudyPeriodOption
import ru.mesh.expressive.data.model.SubjectPeriodInfo
import ru.mesh.expressive.data.model.SubjectSummary
import ru.mesh.expressive.data.remote.EpguClassDto
import ru.mesh.expressive.data.remote.EpguDatamartResponse
import ru.mesh.expressive.data.remote.EpguHomeworkDto
import ru.mesh.expressive.data.remote.EpguLessonDto
import ru.mesh.expressive.data.remote.EpguMarkDto
import ru.mesh.expressive.data.remote.EpguPeriodMarkDto
import ru.mesh.expressive.data.remote.EpguStudentInfoDto
import ru.mesh.expressive.data.remote.EpguYearMarkDto
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object GosuslugiMapper {
    private val gson = Gson()
    private val isoDateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun <T> extractItems(
        responses: List<EpguDatamartResponse>,
        objType: String,
        clazz: Class<T>
    ): List<T> {
        val result = mutableListOf<T>()
        for (resp in responses) {
            if (resp.objType != objType) continue
            val items = resp.data ?: continue
            for (jsonObj in items) {
                val action = jsonObj.get("obj_action")?.takeIf { !it.isJsonNull }?.asString
                if (action == "delete") continue
                try {
                    result.add(gson.fromJson(jsonObj, clazz))
                } catch (_: Exception) {
                }
            }
        }
        return result
    }

    fun mapStudentProfile(
        student: EpguStudentInfoDto,
        classes: List<EpguClassDto> = emptyList(),
        gpa: Double = 0.0
    ): StudentProfile {
        val activeClass = classes.maxByOrNull { it.academYear ?: 0 }
        val classNum = activeClass?.classNum ?: 0
        val classLetter = activeClass?.classLetter?.trim().orEmpty()
        val className = if (classNum > 0) "$classNum$classLetter" else ""

        return StudentProfile(
            id = student.studentId,
            profileId = student.studentId.toLongOrNull() ?: 0L,
            personId = student.kidId?.toLongOrNull() ?: 0L,
            contingentGuid = student.studentOid.orEmpty(),
            classUid = activeClass?.classId.orEmpty(),
            classUnitId = activeClass?.classId?.toLongOrNull() ?: 0L,
            classLevelId = classNum,
            firstName = student.firstName.orEmpty(),
            lastName = student.lastName.orEmpty(),
            middleName = student.middleName.orEmpty(),
            className = className,
            schoolName = "Госуслуги Моя школа",
            gpa = gpa
        )
    }

    fun mapLessons(
        lessons: List<EpguLessonDto>,
        marks: List<EpguMarkDto> = emptyList(),
        homeworks: List<EpguHomeworkDto> = emptyList()
    ): List<LessonScheduleItem> {
        val marksByLesson = marks.filter { !it.lessonId.isNullOrBlank() }.groupBy { it.lessonId!! }
        val hwByLesson = homeworks.filter { !it.readyLessonId.isNullOrBlank() }.groupBy { it.readyLessonId!! }

        val groupedByDate = lessons
            .filter { it.active != false }
            .sortedBy { it.startDatetime.orEmpty() }
            .groupBy { extractDate(it.startDatetime) }

        val result = mutableListOf<LessonScheduleItem>()
        for ((date, dayLessons) in groupedByDate) {
            dayLessons.forEachIndexed { index, dto ->
                val lessonId = dto.lessonId.orEmpty()
                val lessonMarks = marksByLesson[lessonId].orEmpty()
                val firstMark = lessonMarks.firstOrNull()
                val parsedMark = parseMarkValue(firstMark)

                val lessonHws = hwByLesson[lessonId].orEmpty()
                val hwText = lessonHws.mapNotNull { it.description?.trim()?.takeIf { d -> d.isNotEmpty() } }
                    .joinToString("\n")
                    .ifBlank { null }

                val fileMaterials = lessonHws.flatMap { hw ->
                    hw.additionalContent.orEmpty().map { att ->
                        LessonMaterialItem(
                            title = att.name ?: "Файл",
                            typeName = "Файл",
                            url = att.link,
                            sizeText = att.size?.let { "${(it / 1024).coerceAtLeast(1)} КБ" },
                            isFile = true
                        )
                    }
                }
                val testMaterials = lessonHws.flatMap { hw ->
                    hw.materials.orEmpty().map { mat ->
                        LessonMaterialItem(
                            title = mat.materialName ?: "Материал",
                            typeName = "Материал",
                            url = mat.materialUrl,
                            isFile = false
                        )
                    }
                }

                val teacherName = listOfNotNull(
                    dto.lastName?.trim()?.takeIf { it.isNotEmpty() },
                    dto.firstName?.trim()?.takeIf { it.isNotEmpty() },
                    dto.patronymic?.trim()?.takeIf { it.isNotEmpty() }
                ).joinToString(" ")

                val attendance = when {
                    dto.skippingId.isNullOrBlank() -> AttendanceType.PRESENT
                    dto.typeValue == 1 -> AttendanceType.ABSENT_ILLNESS
                    dto.typeValue == 2 -> AttendanceType.ABSENT_EXCUSED
                    dto.typeValue == 3 -> AttendanceType.ABSENT_UNEXCUSED
                    dto.typeValue == 4 -> AttendanceType.LATE
                    else -> AttendanceType.ABSENT_EXCUSED
                }

                result.add(
                    LessonScheduleItem(
                        id = lessonId,
                        subject = dto.subjectName.orEmpty(),
                        subjectId = dto.subjectId?.toLongOrNull() ?: 0L,
                        date = date,
                        lessonNumber = index + 1,
                        startTime = extractTime(dto.startDatetime),
                        endTime = extractTime(dto.endDatetime),
                        room = dto.room.orEmpty(),
                        teacherName = teacherName,
                        isCanceled = dto.active == false,
                        attendanceStatus = attendance,
                        mark = parsedMark.numericValue,
                        rawMark = parsedMark.rawValue,
                        isPoint = parsedMark.isPoint,
                        pointDate = firstMark?.correctionDate,
                        markId = firstMark?.marksId?.toLongOrNull(),
                        markWeight = firstMark?.weight?.toDoubleOrNull() ?: 1.0,
                        markComment = firstMark?.comment,
                        markControlForm = firstMark?.workKind ?: firstMark?.workName,
                        markCreatedAt = firstMark?.createDatetime,
                        homework = hwText,
                        topic = dto.theme,
                        testMaterials = testMaterials,
                        fileMaterials = fileMaterials,
                        materialsCount = fileMaterials.size + testMaterials.size
                    )
                )
            }
        }
        return result
    }

    fun mapHomeworks(homeworks: List<EpguHomeworkDto>): List<HomeworkItem> {
        return homeworks.map { dto ->
            val dueDate = extractDate(dto.planReadyDate)
            val assignedDate = extractDate(dto.createDatetime)
            val attachments = dto.additionalContent.orEmpty().map { att ->
                HomeworkAttachmentItem(
                    id = att.id?.toLongOrNull(),
                    name = att.name.orEmpty(),
                    url = att.link.orEmpty()
                )
            }
            val materials = dto.materials.orEmpty().map { mat ->
                LessonMaterialItem(
                    title = mat.materialName ?: "Материал",
                    typeName = "Материал",
                    url = mat.materialUrl,
                    isFile = false
                )
            }
            val firstUrl = materials.firstOrNull { !it.url.isNullOrBlank() }?.url

            HomeworkItem(
                id = dto.homeworksId.orEmpty(),
                lessonId = dto.readyLessonId?.toLongOrNull() ?: dto.issueLessonId?.toLongOrNull(),
                subject = dto.subjectName.orEmpty(),
                subjectId = dto.subjectId?.toLongOrNull() ?: 0L,
                description = dto.description.orEmpty(),
                date = dueDate,
                dueDate = dueDate,
                isDone = false,
                hasDigitalTest = !firstUrl.isNullOrBlank(),
                digitalTestUrl = firstUrl,
                createdAt = dto.createDatetime,
                attachments = attachments,
                teacherFiles = materials,
                materialsCount = attachments.size + materials.size,
                rawDueDate = dto.planReadyDate.orEmpty(),
                rawTargetDate = dto.planReadyDate.orEmpty(),
                targetDate = dueDate,
                assignedDate = assignedDate
            )
        }
    }

    fun mapMarks(marks: List<EpguMarkDto>): List<MarkItem> {
        return marks.mapNotNull { dto ->
            val parsed = parseMarkValue(dto)
            if (parsed.rawValue.isBlank()) return@mapNotNull null

            val numeric = parsed.numericValue ?: 0
            val markDate = extractDate(dto.markDate)
            MarkItem(
                id = dto.marksId.orEmpty(),
                subject = dto.subjectName.orEmpty(),
                subjectId = dto.subjectId?.toLongOrNull() ?: 0L,
                value = numeric,
                rawValue = parsed.rawValue,
                isPoint = parsed.isPoint,
                pointDate = dto.correctionDate,
                weight = dto.weight?.toDoubleOrNull() ?: 1.0,
                date = markDate,
                topic = dto.workName.orEmpty(),
                isExam = false,
                controlFormName = dto.workKind,
                comment = dto.comment,
                createdAt = dto.createDatetime
            )
        }
    }

    fun mapSubjectSummaries(
        marks: List<EpguMarkDto>,
        periodMarks: List<EpguPeriodMarkDto> = emptyList(),
        yearMarks: List<EpguYearMarkDto> = emptyList(),
        lessons: List<EpguLessonDto> = emptyList()
    ): List<SubjectSummary> {
        val mappedMarks = mapMarks(marks)
        val marksBySubject = mappedMarks.groupBy { it.subject }

        val periodItemsBySubject = periodMarks
            .flatMap { it.periods.orEmpty() }
            .filter { !it.subjectName.isNullOrBlank() }
            .groupBy { it.subjectName!! }

        val yearBySubject = yearMarks
            .filter { !it.subjectName.isNullOrBlank() }
            .associateBy { it.subjectName!! }

        val teacherBySubject = lessons
            .filter { !it.subjectName.isNullOrBlank() && (!it.lastName.isNullOrBlank() || !it.firstName.isNullOrBlank()) }
            .associate { dto ->
                val name = listOfNotNull(
                    dto.lastName?.trim()?.takeIf { it.isNotEmpty() },
                    dto.firstName?.trim()?.takeIf { it.isNotEmpty() },
                    dto.patronymic?.trim()?.takeIf { it.isNotEmpty() }
                ).joinToString(" ")
                dto.subjectName!! to name
            }

        val allSubjects = (marksBySubject.keys + periodItemsBySubject.keys + yearBySubject.keys)
            .filter { it.isNotBlank() }
            .sorted()

        return allSubjects.map { subject ->
            val subjMarks = marksBySubject[subject].orEmpty()
            val subjPeriodItems = periodItemsBySubject[subject].orEmpty()
            val subjYear = yearBySubject[subject]

            val validForAvg = subjMarks.filter { (!it.isPoint || it.isPointExpired) && it.effectiveValue in 2..5 }
            val avg = if (validForAvg.isNotEmpty()) {
                val totalW = validForAvg.sumOf { it.weight }
                if (totalW > 0.0) validForAvg.sumOf { it.effectiveValue * it.weight } / totalW
                else validForAvg.map { it.effectiveValue }.average()
            } else 0.0

            val periods = subjPeriodItems.sortedBy { it.periodNum ?: 0 }.map { p ->
                val start = extractDate(p.periodStartDate)
                val end = extractDate(p.periodEndDate)
                val pMarks = subjMarks.filter { m ->
                    (start.isBlank() || m.date >= start) && (end.isBlank() || m.date <= end)
                }
                val pValid = pMarks.filter { (!it.isPoint || it.isPointExpired) && it.effectiveValue in 2..5 }
                val pAvg = if (pValid.isNotEmpty()) {
                    val w = pValid.sumOf { it.weight }
                    if (w > 0.0) pValid.sumOf { it.effectiveValue * it.weight } / w
                    else pValid.map { it.effectiveValue }.average()
                } else 0.0

                val num = p.periodNum ?: 1
                val title = p.periodTypeValue?.takeIf { it.isNotBlank() }?.let { "$num $it" } ?: "$num четверть"
                val fixed = p.fact?.takeIf { it.isNotBlank() }
                SubjectPeriodInfo(
                    title = title,
                    average = pAvg,
                    value = fixed ?: p.recentPlan.orEmpty(),
                    fixedValue = fixed,
                    startDate = start,
                    endDate = end,
                    count = pMarks.size,
                    marks = pMarks
                )
            }

            val finalMark = subjYear?.finalFact?.takeIf { it.isNotBlank() }
                ?: subjYear?.fact?.takeIf { it.isNotBlank() }
                ?: periods.lastOrNull { !it.fixedValue.isNullOrBlank() }?.fixedValue

            SubjectSummary(
                subject = subject,
                subjectId = subjMarks.firstOrNull()?.subjectId ?: 0L,
                averageMark = avg,
                finalMark = finalMark,
                marks = subjMarks,
                periods = periods,
                teacher = teacherBySubject[subject] ?: "Учитель предмета"
            )
        }
    }

    fun mapStudyPeriods(classes: List<EpguClassDto>): List<StudyPeriodOption> {
        val today = LocalDate.now().format(isoDateFormatter)
        val periods = classes.maxByOrNull { it.academYear ?: 0 }?.periods.orEmpty()
        return periods
            .filter { it.periodIsStudy != false }
            .sortedBy { it.periodNum ?: 0 }
            .map { p ->
                val num = p.periodNum ?: 1
                val start = extractDate(p.periodStartDate)
                val end = extractDate(p.periodEndDate)
                val typeLabel = p.periodTypeValue?.takeIf { it.isNotBlank() } ?: "четверть"
                val isCurrent = start.isNotBlank() && end.isNotBlank() && today >= start && today <= end
                StudyPeriodOption(
                    id = p.periodId ?: num.toString(),
                    title = "$num $typeLabel",
                    shortTitle = "${num}ч",
                    startDate = start,
                    endDate = end,
                    isCurrent = isCurrent
                )
            }
    }

    fun mapPeriodSchedule(
        classes: List<EpguClassDto>,
        startDate: String,
        endDate: String
    ): List<PeriodScheduleItemDTO> {
        val periods = classes.maxByOrNull { it.academYear ?: 0 }?.periods.orEmpty()
        val nonStudyRanges = periods.filter { it.periodIsStudy == false }.mapNotNull { p ->
            val s = extractDate(p.periodStartDate)
            val e = extractDate(p.periodEndDate)
            if (s.isNotBlank() && e.isNotBlank()) Triple(s, e, p.periodTypeValue ?: "Каникулы") else null
        }

        val start = runCatching { LocalDate.parse(startDate.take(10)) }.getOrNull() ?: return emptyList()
        val end = runCatching { LocalDate.parse(endDate.take(10)) }.getOrNull() ?: return emptyList()
        if (end.isBefore(start)) return emptyList()

        val result = mutableListOf<PeriodScheduleItemDTO>()
        var cursor = start
        while (!cursor.isAfter(end)) {
            val dStr = cursor.format(isoDateFormatter)
            val vacation = nonStudyRanges.firstOrNull { dStr >= it.first && dStr <= it.second }
            if (vacation != null) {
                result.add(PeriodScheduleItemDTO(date = dStr, type = "vacation", title = vacation.third))
            } else {
                result.add(PeriodScheduleItemDTO(date = dStr, type = "workday", title = ""))
            }
            cursor = cursor.plusDays(1)
        }
        return result
    }

    private data class ParsedMark(
        val numericValue: Int?,
        val rawValue: String,
        val isPoint: Boolean
    )

    private fun parseMarkValue(dto: EpguMarkDto?): ParsedMark {
        if (dto == null) return ParsedMark(null, "", false)
        val raw = dto.markValue1?.trim()
            ?: dto.studentsTest?.firstOrNull()?.markValue1?.trim()
            ?: ""
        if (raw.isBlank()) return ParsedMark(null, "", false)

        val isPoint = raw == "." || raw.endsWith(".") || (dto.correctionMaybe ?: 0) > 0
        val cleanNum = raw.removeSuffix(".").toIntOrNull()
        return ParsedMark(
            numericValue = cleanNum,
            rawValue = raw,
            isPoint = isPoint
        )
    }

    private fun extractDate(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        return raw.substringBefore("T").substringBefore(" ").trim()
    }

    private fun extractTime(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val timePart = when {
            raw.contains("T") -> raw.substringAfter("T")
            raw.contains(" ") -> raw.substringAfter(" ")
            else -> return ""
        }
        return timePart.take(5)
    }
}
