package ru.mesh.expressive.data.remote

import com.google.gson.JsonParser
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.mesh.expressive.data.model.AttendanceType
import ru.mesh.expressive.data.repository.GosuslugiMapper

class RegionConfigAndGosuslugiTest {

    @After
    fun resetRegion() {
        RegionRegistry.setActiveRegion(RegionRegistry.REGION_MOSCOW)
    }

    @Test
    fun `fgis regions match decompiled domains and alternate codes`() {
        val kaluga = RegionRegistry.findById(40)
        assertEquals("https://education.admoblkaluga.ru", kaluga.apiSchoolUrl)
        assertEquals("https://dnevnik.admoblkaluga.ru", kaluga.apiBaseUrl)
        assertEquals("", kaluga.aupdRoleCookie)
        assertEquals("fgismobile", kaluga.fosSlug)
        assertTrue(kaluga.isRegionalFgisMesh)
        assertFalse(kaluga.supportsMoscowExclusiveFeatures)

        val mo = RegionRegistry.findById(50)
        assertEquals("https://authedu.mosreg.ru", mo.apiSchoolUrl)
        assertEquals("https://myschool.mosreg.ru", mo.apiBaseUrl)

        val tatarstan = RegionRegistry.findById(16)
        assertEquals("https://ms-edu.tatar.ru", tatarstan.apiSchoolUrl)
        assertEquals("https://school-edu.tatar.ru", tatarstan.apiBaseUrl)

        val dagestan = RegionRegistry.findById(5)
        assertEquals("https://myschool.05edu.ru", dagestan.apiSchoolUrl)
        assertEquals("https://education.05edu.ru", dagestan.apiBaseUrl)

        val tyumen = RegionRegistry.findById(72)
        assertEquals("https://myschool.72to.ru", tyumen.apiSchoolUrl)
        assertEquals("https://education.72to.ru", tyumen.apiBaseUrl)
        assertEquals("https://www.oao-tts.ru/ttshelp/getting/index.php", tyumen.transportStopListUrl)

        val yanaoByAlt = RegionRegistry.findById(189)
        assertEquals(89, yanaoByAlt.rgn)
        assertEquals("fgismobile_89", yanaoByAlt.fosSlug)

        val chechnyaByAlt = RegionRegistry.findById(195)
        assertEquals(20, chechnyaByAlt.rgn)
        assertEquals("fgismobile_95", chechnyaByAlt.fosSlug)
    }

    @Test
    fun `college and moscow regions expose correct subsystems and rewriteUrl targets`() {
        val college = RegionRegistry.setActiveRegion(RegionRegistry.REGION_MOSCOW_COLLEGE)
        assertTrue(college.isCollege)
        assertEquals("familypom", college.mesSubsystem)
        assertEquals("api/profeducation", college.ejApiPrefix)
        assertEquals("api/profeducation/eventcalendar", college.eventCalendarPrefix)
        assertEquals("59:32", college.aupdRoleCookie)
        assertEquals("mp_college", college.fosSlug)

        RegionRegistry.setActiveRegion(50)
        assertEquals(
            "https://authedu.mosreg.ru/api/ej/partners/v1/homeworks/launch",
            RegionRegistry.rewriteUrl("https://school.mos.ru/api/ej/partners/v1/homeworks/launch")
        )
        assertEquals(
            "https://myschool.mosreg.ru/diary/home",
            RegionRegistry.rewriteUrl("https://dnevnik.mos.ru/diary/home")
        )
    }

    @Test
    fun `kursk and other epgu regions use gosuslugi provider`() {
        val kursk = RegionRegistry.findById(46)
        assertTrue(kursk.isGosuslugiProvider)
        assertEquals("https://www.gosuslugi.ru", kursk.apiSchoolUrl)
        assertEquals("https://lk.gosuslugi.ru", kursk.apiBaseUrl)
        assertEquals("https://esia.gosuslugi.ru", kursk.authBaseUrl)
    }

    @Test
    fun `gosuslugi mapper converts college lessons marks and dsp achievements`() {
        val collegeLessons = listOf(
            EpguCollegeLessonDto(
                lessonId = "101",
                subjectName = "Алгоритмизация",
                room = "304",
                campusName = "Главный корпус",
                startDatetime = "2026-11-28T09:00:00",
                endDatetime = "2026-11-28T10:30:00",
                firstName = "Иван",
                lastName = "Петров",
                skipLesson = true,
                skipRespectful = false
            )
        )
        val convertedLessons = GosuslugiMapper.convertCollegeLessons(collegeLessons)
        val mappedLessons = GosuslugiMapper.mapLessons(convertedLessons)
        assertEquals(1, mappedLessons.size)
        assertEquals("304 • Главный корпус", mappedLessons[0].room)
        assertEquals(AttendanceType.ABSENT_UNEXCUSED, mappedLessons[0].attendanceStatus)

        val attendance = GosuslugiMapper.mapAttendance(convertedLessons)
        assertEquals(1, attendance.days.size)
        assertEquals(1, attendance.totalAbsenceLessons)
        assertEquals(1, attendance.unexcusedAbsences)

        val dsp = GosuslugiMapper.mapDspAchievements(
            gtoList = listOf(EpguGtoDto(events = listOf(EpguGtoEventDto(gtoType = "Золотой знак ГТО", gtoPassYear = 2025)))),
            volunteerList = listOf(EpguVolunteerDto(events = listOf(EpguVolunteerEventDto(eventName = "Эко-акция", verifiedHours = 6.0)))),
            olympiadsList = listOf(EpguOlympiadDto(events = listOf(EpguOlympiadEventDto(eventName = "ВсОШ", eventSubject = "Информатика", eventAchievement = "Призёр"))))
        )
        assertEquals(3, dsp.size)
        assertEquals("Золотой знак ГТО", dsp[0].title)
        assertEquals("6 ч.", dsp[1].resultText)
        assertTrue(dsp[2].isOlympiad)
    }

    @Test
    fun `gosuslugi mapper skips error datamart responses and uses statSubjects fallback`() {
        val errorObj = JsonParser.parseString("""{"marks_id":"1","subject_name":"Физика","mark_value1":"5"}""").asJsonObject
        val okObj = JsonParser.parseString("""{"marks_id":"2","subject_name":"Химия","mark_value1":"4","mark_date":"2026-11-25"}""").asJsonObject
        val responses = listOf(
            EpguDatamartResponse(objType = "student_marks", dataStatus = "error", data = listOf(errorObj)),
            EpguDatamartResponse(objType = "student_marks", dataStatus = "actual", data = listOf(okObj))
        )
        val extracted = GosuslugiMapper.extractItems(responses, "student_marks", EpguMarkDto::class.java)
        assertEquals(1, extracted.size)
        assertEquals("Химия", extracted[0].subjectName)

        val statSubjects = listOf(
            EpguStatSubjectDto(
                periodId = "1",
                fivepointTotal = 4.5,
                student = listOf(
                    EpguStatSubjectItemDto(subjectId = "10", subjectName = "История", total = 4.67, fivepointTotal = 4.67)
                )
            )
        )
        val summaries = GosuslugiMapper.mapSubjectSummaries(
            marks = extracted,
            statSubjects = statSubjects,
            targetStudentId = "stu_1"
        )
        assertEquals(2, summaries.size)
        val history = summaries.first { it.subject == "История" }
        assertEquals(4.67, history.averageMark, 0.001)
    }

    @Test
    fun `epgu homework parses float attachment sizes and maps materials vs additional_content`() {
        val hwJson = """
            {
              "homeworks_id": "hw_1",
              "subject_name": "Физика",
              "description": "Решить задачи",
              "plan_ready_date": "2026-11-30T00:00:00",
              "materials": [
                {"id": "10", "name": "task.pdf", "size": 124.5, "link": "https://lk.gosuslugi.ru/file.pdf"}
              ],
              "additional_content": [
                {"id": "20", "material_name": "Тест", "active": true, "material_url": "https://uchebnik.mos.ru/test"}
              ]
            }
        """.trimIndent()
        val obj = JsonParser.parseString(hwJson).asJsonObject
        val resp = listOf(EpguDatamartResponse(objType = "student_homeworks_materials", dataStatus = "actual", data = listOf(obj)))
        val dtos = GosuslugiMapper.extractItems(resp, "student_homeworks_materials", EpguHomeworkDto::class.java)
        assertEquals(1, dtos.size)

        val mapped = GosuslugiMapper.mapHomeworks(dtos)
        assertEquals(1, mapped.size)
        assertEquals("task.pdf", mapped[0].attachments.first().name)
        assertEquals("Тест", mapped[0].teacherFiles.first().title)
        assertEquals("https://uchebnik.mos.ru/test", mapped[0].digitalTestUrl)
    }
}
