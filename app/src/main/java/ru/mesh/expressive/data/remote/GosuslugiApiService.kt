package ru.mesh.expressive.data.remote

import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import ru.mesh.expressive.data.local.SessionManager
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale
import java.util.concurrent.TimeUnit

data class EpguStudentInfoDto(
    @SerializedName("student_id") val studentId: String = "",
    @SerializedName("kid_id") val kidId: String? = null,
    @SerializedName("student_oid") val studentOid: String? = null,
    @SerializedName("student_last_name") val lastName: String? = null,
    @SerializedName("student_first_name") val firstName: String? = null,
    @SerializedName("student_middle_name") val middleName: String? = null,
    @SerializedName("student_gender") val gender: String? = null,
    @SerializedName("student_birth_date") val birthDate: String? = null,
    @SerializedName("permission_mark") val permissionMark: Boolean? = null,
    @SerializedName("trusted") val trusted: Boolean? = null,
    @SerializedName("disabled") val disabled: Boolean? = null,
    @SerializedName("student_region") val region: String? = null,
    @SerializedName("student_region_active") val regionActive: Boolean? = null
)

data class EpguCurrentYearDto(
    @SerializedName("current_year") val currentYear: Int = 2026
)

data class EpguDatamartRequest(
    @SerializedName("obj_type") val objType: String,
    @SerializedName("student_id") val studentId: String,
    @SerializedName("interval_id") val intervalId: String,
    @SerializedName("hash") val hash: String? = null
)

data class EpguDatamartResponse(
    @SerializedName("obj_type") val objType: String = "",
    @SerializedName("student_id") val studentId: String = "",
    @SerializedName("interval_id") val intervalId: String = "",
    @SerializedName("hash") val hash: String? = null,
    @SerializedName("prev_hash") val prevHash: String? = null,
    @SerializedName("data_status") val dataStatus: String? = null,
    @SerializedName("data") val data: List<JsonObject>? = null
)

data class EpguClassDto(
    @SerializedName("class_id") val classId: String? = null,
    @SerializedName("academ_year") val academYear: Int? = null,
    @SerializedName("class_num") val classNum: Int? = null,
    @SerializedName("class_letter") val classLetter: String? = null,
    @SerializedName("school_id") val schoolId: String? = null,
    @SerializedName("diary_id") val diaryId: String? = null,
    @SerializedName("periods") val periods: List<EpguPeriodDto>? = null
)

data class EpguPeriodDto(
    @SerializedName("period_id") val periodId: String? = null,
    @SerializedName("period_num") val periodNum: Int? = null,
    @SerializedName("period_type_value") val periodTypeValue: String? = null,
    @SerializedName("period_start_date") val periodStartDate: String? = null,
    @SerializedName("period_end_date") val periodEndDate: String? = null,
    @SerializedName("period_is_study") val periodIsStudy: Boolean? = null
)

data class EpguLessonDto(
    @SerializedName("lesson_id") val lessonId: String? = null,
    @SerializedName("theme") val theme: String? = null,
    @SerializedName("subject_id") val subjectId: String? = null,
    @SerializedName("subject_name") val subjectName: String? = null,
    @SerializedName("room") val room: String? = null,
    @SerializedName("start_datetime") val startDatetime: String? = null,
    @SerializedName("end_datetime") val endDatetime: String? = null,
    @SerializedName("is_distant") val isDistant: Boolean? = null,
    @SerializedName("link") val link: String? = null,
    @SerializedName("firstname") val firstName: String? = null,
    @SerializedName("lastname") val lastName: String? = null,
    @SerializedName("patronymic") val patronymic: String? = null,
    @SerializedName("teacher_id") val teacherId: String? = null,
    @SerializedName("lesson_type") val lessonType: Int? = null,
    @SerializedName("skipping_id") val skippingId: String? = null,
    @SerializedName("skip_date") val skipDate: String? = null,
    @SerializedName("type_value") val typeValue: Int? = null,
    @SerializedName("create_datetime") val createDatetime: String? = null,
    @SerializedName("active") val active: Boolean? = null
)

data class EpguNestedMarkDto(
    @SerializedName("mark_value1") val markValue1: String? = null,
    @SerializedName("mark_value2") val markValue2: String? = null,
    @SerializedName("weight") val weight: String? = null
)

data class EpguMarkDto(
    @SerializedName("marks_id") val marksId: String? = null,
    @SerializedName("student_id") val studentId: String? = null,
    @SerializedName("period_id") val periodId: String? = null,
    @SerializedName("lesson_id") val lessonId: String? = null,
    @SerializedName("subject_id") val subjectId: String? = null,
    @SerializedName("subject_name") val subjectName: String? = null,
    @SerializedName("mark_date") val markDate: String? = null,
    @SerializedName("correction_maybe") val correctionMaybe: Int? = null,
    @SerializedName("correction_date") val correctionDate: String? = null,
    @SerializedName("work_kind") val workKind: String? = null,
    @SerializedName("work_name") val workName: String? = null,
    @SerializedName("students_test") val studentsTest: List<EpguNestedMarkDto>? = null,
    @SerializedName("mark_value1") val markValue1: String? = null,
    @SerializedName("mark_value2") val markValue2: String? = null,
    @SerializedName("weight") val weight: String? = null,
    @SerializedName("work_type_value") val workTypeValue: Int? = null,
    @SerializedName("comment") val comment: String? = null,
    @SerializedName("create_datetime") val createDatetime: String? = null
)

data class EpguPeriodMarkDto(
    @SerializedName("class_id") val classId: String? = null,
    @SerializedName("academ_year") val academYear: Int? = null,
    @SerializedName("periods") val periods: List<EpguPeriodMarkItemDto>? = null
)

data class EpguPeriodMarkItemDto(
    @SerializedName("period_id") val periodId: String? = null,
    @SerializedName("period_num") val periodNum: Int? = null,
    @SerializedName("period_type_value") val periodTypeValue: String? = null,
    @SerializedName("period_start_date") val periodStartDate: String? = null,
    @SerializedName("period_end_date") val periodEndDate: String? = null,
    @SerializedName("subject_name") val subjectName: String? = null,
    @SerializedName("fact") val fact: String? = null,
    @SerializedName("recent_plan") val recentPlan: String? = null,
    @SerializedName("class_num") val classNum: Int? = null
)

data class EpguYearMarkDto(
    @SerializedName("class_id") val classId: String? = null,
    @SerializedName("academ_year") val academYear: Int? = null,
    @SerializedName("subject_name") val subjectName: String? = null,
    @SerializedName("fact") val fact: String? = null,
    @SerializedName("recent_plan") val recentPlan: String? = null,
    @SerializedName("final_fact") val finalFact: String? = null
)

data class EpguHomeworkAttachmentDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("size") val size: Long? = null,
    @SerializedName("link") val link: String? = null
)

data class EpguHomeworkMaterialDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("material_name") val materialName: String? = null,
    @SerializedName("active") val active: Boolean? = null,
    @SerializedName("material_url") val materialUrl: String? = null
)

data class EpguHomeworkDto(
    @SerializedName("homeworks_id") val homeworksId: String? = null,
    @SerializedName("subject_id") val subjectId: String? = null,
    @SerializedName("subject_name") val subjectName: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("plan_ready_date") val planReadyDate: String? = null,
    @SerializedName("issue_lesson_id") val issueLessonId: String? = null,
    @SerializedName("ready_lesson_id") val readyLessonId: String? = null,
    @SerializedName("create_datetime") val createDatetime: String? = null,
    @SerializedName("additional_content") val additionalContent: List<EpguHomeworkAttachmentDto>? = null,
    @SerializedName("materials") val materials: List<EpguHomeworkMaterialDto>? = null
)

interface GosuslugiApiService {
    @GET("api/myschool/v2/auth/student")
    suspend fun getStudents(
        @Query("role") role: String? = null
    ): Response<List<EpguStudentInfoDto>>

    @GET("api/myschool/v1/current_year")
    suspend fun getCurrentYear(): Response<EpguCurrentYearDto>

    @POST("api/myschool/v1/datamart/welcome")
    suspend fun sendWelcome(
        @Body body: Map<String, Any> = emptyMap()
    ): Response<Unit>

    @POST("api/myschool/v1/datamart")
    suspend fun fetchDatamart(
        @Body requests: List<EpguDatamartRequest>
    ): Response<List<EpguDatamartResponse>>

    @GET("api/myschool/v2/customservices/{studentId}")
    suspend fun getCustomServices(
        @Path("studentId") studentId: String,
        @Query("intervalId") intervalId: String,
        @Query("object") obj: String
    ): Response<JsonElement>
}

object GosuslugiApiClient {
    private const val BASE_URL = "https://www.gosuslugi.ru/"
    private const val USER_AGENT = "mp_gosuslugi_android_school/5.3.0.486"

    fun create(sessionManager: SessionManager): GosuslugiApiService {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val userId = sessionManager.epguUserId.orEmpty()
                val sessionId = sessionManager.epguSessionId.orEmpty()
                val accessToken = sessionManager.epguAccessToken.orEmpty()

                val cookieParts = buildList {
                    if (userId.isNotBlank()) add("u=$userId")
                    if (sessionId.isNotBlank()) add("sp_session=$sessionId")
                    if (accessToken.isNotBlank()) add("acc_t=$accessToken")
                }

                val builder = chain.request().newBuilder()
                    .header("User-Agent", USER_AGENT)
                    .header("Content-Type", "application/json")

                if (cookieParts.isNotEmpty()) {
                    builder.header("Cookie", cookieParts.joinToString("; "))
                }
                if (accessToken.isNotBlank()) {
                    builder.header("Authorization", "Bearer $accessToken")
                }

                val req = builder.build()
                val resp = chain.proceed(req)
                if (!resp.isSuccessful) {
                    val snippet = try {
                        resp.peekBody(512).string().replace("\n", " ")
                    } catch (_: Exception) { "" }
                    ru.mesh.expressive.util.RegionDiagnosticsLog.log(
                        "EPGU_HTTP",
                        "${req.method} ${req.url.encodedPath} -> ${resp.code} $snippet"
                    )
                }
                resp
            }
            .build()

        val gson = GsonBuilder()
            .setLenient()
            .create()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(GosuslugiApiService::class.java)
    }
}

object GosuslugiIntervalHelper {
    private val ruLocale = Locale("ru", "RU")

    fun intervalIdForDate(date: LocalDate): String {
        val wf = WeekFields.of(ruLocale)
        val week = date.get(wf.weekOfWeekBasedYear())
        val year = date.get(wf.weekBasedYear())
        return "${if (week < 10) "0" else ""}$week$year"
    }

    fun intervalIdsForRange(startDate: LocalDate, endDate: LocalDate): List<String> {
        if (endDate.isBefore(startDate)) return listOf(intervalIdForDate(startDate))
        val result = LinkedHashSet<String>()
        var cursor = startDate
        while (!cursor.isAfter(endDate)) {
            result.add(intervalIdForDate(cursor))
            cursor = cursor.plusDays(1)
        }
        return result.toList()
    }
}
