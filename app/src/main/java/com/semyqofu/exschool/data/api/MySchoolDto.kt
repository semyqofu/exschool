package com.semyqofu.exschool.data.api

import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName

data class LkUserDataDto(
    @SerializedName("firstName") val firstName: String? = null,
    @SerializedName("lastName") val lastName: String? = null,
    @SerializedName("middleName") val middleName: String? = null,
    @SerializedName("formattedName") val formattedName: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("mobile") val mobile: String? = null,
    @SerializedName("personEMail") val personEmail: String? = null,
    @SerializedName("personMobilePhone") val personMobilePhone: String? = null,
)

data class StudentDto(
    @SerializedName("student_id") val studentId: String? = null,
    @SerializedName("student_first_name") val firstName: String? = null,
    @SerializedName("student_last_name") val lastName: String? = null,
    @SerializedName("student_middle_name") val middleName: String? = null,
    @SerializedName("student_region") val region: String? = null,
    @SerializedName("disabled") val disabled: Boolean? = null,
)

data class CurrentYearDto(
    @SerializedName("current_year") val currentYear: String? = null,
)

data class DatamartQuery(
    @SerializedName("interval_id") val intervalId: String,
    @SerializedName("obj_type") val objType: String,
    @SerializedName("student_id") val studentId: String,
)

data class DatamartBlockDto(
    @SerializedName("interval_id") val intervalId: String? = null,
    @SerializedName("obj_type") val objType: String? = null,
    @SerializedName("data_status") val dataStatus: String? = null,
    @SerializedName("data") val data: List<JsonObject>? = null,
)

data class SchoolClassDto(
    @SerializedName("short_name") val shortName: String? = null,
    @SerializedName("class_num") val classNum: String? = null,
    @SerializedName("class_letter") val classLetter: String? = null,
    @SerializedName("periods") val periods: List<SchoolPeriodDto>? = null,
)

data class SchoolPeriodDto(
    @SerializedName("period_id") val periodId: String? = null,
    @SerializedName("period_num") val periodNum: String? = null,
    @SerializedName("period_start_date") val startDate: String? = null,
    @SerializedName("period_end_date") val endDate: String? = null,
    @SerializedName("period_type_value") val typeValue: String? = null,
    @SerializedName("period_type_descrioption") val typeDescription: String? = null,
    @SerializedName("period_is_study") val isStudy: Boolean? = null,
)

data class MarkDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("marks_id") val marksId: String? = null,
    @SerializedName("obj_id") val objId: String? = null,
    @SerializedName("period_id") val periodId: String? = null,
    @SerializedName("subject_id") val subjectId: String? = null,
    @SerializedName("subject_name") val subjectName: String? = null,
    @SerializedName("mark_value1") val markValue1: String? = null,
    @SerializedName("mark_value2") val markValue2: String? = null,
    @SerializedName("mark_date") val markDate: String? = null,
    @SerializedName("weight") val weight: String? = null,
    @SerializedName("work_type_description") val workTypeDescription: String? = null,
    @SerializedName("work_name") val workName: String? = null,
    @SerializedName("comment") val comment: String? = null,
    @SerializedName("lesson_id") val lessonId: String? = null,
)

data class LessonDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("obj_id") val objId: String? = null,
    @SerializedName("lesson_id") val lessonId: String? = null,
    @SerializedName("subject_id") val subjectId: String? = null,
    @SerializedName("subject_name") val subjectName: String? = null,
    @SerializedName("firstname") val firstName: String? = null,
    @SerializedName("lastname") val lastName: String? = null,
    @SerializedName("patronymic") val patronymic: String? = null,
    @SerializedName("room") val room: String? = null,
    @SerializedName("theme") val theme: String? = null,
    @SerializedName("is_distant") val isDistant: Boolean? = null,
    @SerializedName("active") val active: Boolean? = null,
    @SerializedName("start_datetime") val startDatetime: String? = null,
    @SerializedName("end_datetime") val endDatetime: String? = null,
    @SerializedName("skipping_id") val skippingId: String? = null,
    @SerializedName("skip_date") val skipDate: String? = null,
    @SerializedName("skipping_description") val skippingDescription: String? = null,
    @SerializedName("type_code") val typeCode: String? = null,
    @SerializedName("type_value") val typeValue: String? = null,
    @SerializedName("type_description") val typeDescription: String? = null,
)

data class HomeworkDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("obj_id") val objId: String? = null,
    @SerializedName("homeworks_id") val homeworksId: String? = null,
    @SerializedName("subject_id") val subjectId: String? = null,
    @SerializedName("subject_name") val subjectName: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("issue_date") val issueDate: String? = null,
    @SerializedName("plan_ready_date") val planReadyDate: String? = null,
    @SerializedName("ready_lesson_id") val readyLessonId: String? = null,
    @SerializedName("materials") val materials: List<HomeworkMaterialDto>? = null,
)

data class HomeworkMaterialDto(
    @SerializedName("name") val name: String? = null,
    @SerializedName("link") val link: String? = null,
)

data class PmarksDto(
    @SerializedName("periods") val periods: List<PmarkPeriodDto>? = null,
)

data class PmarkPeriodDto(
    @SerializedName("period_id") val periodId: String? = null,
    @SerializedName("period_num") val periodNum: String? = null,
    @SerializedName("period_type_descrioption") val typeDescription: String? = null,
    @SerializedName("subject_id") val subjectId: String? = null,
    @SerializedName("subject_name") val subjectName: String? = null,
    @SerializedName("fact") val fact: String? = null,
    @SerializedName("fivepoint_fact") val fivepointFact: Double? = null,
    @SerializedName("recent_plan") val recentPlan: String? = null,
    @SerializedName("fivepoint_recent_plan") val fivepointRecentPlan: Double? = null,
)
