package com.semyqofu.exschool.domain

data class UserProfile(
    val studentId: String,
    val fullName: String,
    val firstName: String,
    val schoolName: String,
    val className: String,
    val region: String,
    val email: String = "",
    val phone: String = "",
    val academicYear: String = "",
    val periods: List<SchoolPeriod> = emptyList(),
)

data class SchoolPeriod(
    val id: String,
    val name: String,
    val shortName: String,
    val startDate: String,
    val endDate: String,
    val isCurrent: Boolean = false,
)

data class Lesson(
    val id: String,
    val date: String,
    val beginTime: String,
    val endTime: String,
    val subjectId: String,
    val subject: String,
    val teacher: String,
    val room: String,
    val theme: String,
    val homework: String,
    val isDistant: Boolean = false,
    val attendance: String = "",
    val marks: List<Mark> = emptyList(),
)

data class HomeworkAttachment(
    val name: String,
    val url: String,
)

data class Homework(
    val id: String,
    val subjectId: String,
    val subject: String,
    val description: String,
    val assignedDate: String,
    val dueDate: String,
    val attachments: List<HomeworkAttachment> = emptyList(),
    val isDone: Boolean = false,
)

data class Mark(
    val id: String,
    val subjectId: String,
    val subject: String,
    val valueText: String,
    val numericValue: Double?,
    val weight: Double,
    val date: String,
    val workType: String,
    val workName: String,
    val comment: String,
    val periodId: String,
)

data class SubjectMarksSummary(
    val subjectId: String,
    val subject: String,
    val average: Double?,
    val marks: List<Mark>,
)

data class FinalPeriodGrade(
    val key: String,
    val label: String,
    val valueText: String,
    val numericValue: Double?,
)

data class FinalSubjectMarks(
    val subjectId: String,
    val subject: String,
    val grades: Map<String, FinalPeriodGrade>,
)

data class AttendanceLesson(
    val id: String,
    val date: String,
    val beginTime: String,
    val endTime: String,
    val subject: String,
    val code: String,
    val reason: String,
    val isUnexcused: Boolean,
)

data class AttendanceDay(
    val date: String,
    val lessons: List<AttendanceLesson>,
    val hasUnexcused: Boolean,
)

data class AttendanceWeek(
    val weekId: String,
    val startDate: String,
    val endDate: String,
    val days: List<AttendanceDay>,
    val totalLessons: Int,
    val unexcusedLessons: Int,
)

data class DiarySnapshot(
    val profile: UserProfile? = null,
    val currentYear: String = "",
    val lessons: List<Lesson> = emptyList(),
    val homeworks: List<Homework> = emptyList(),
    val marks: List<Mark> = emptyList(),
    val finalMarks: List<FinalSubjectMarks> = emptyList(),
    val finalPeriodColumns: List<Pair<String, String>> = emptyList(),
    val absences: List<AttendanceLesson> = emptyList(),
    val updatedAtMs: Long = 0L,
)

sealed class AppError(message: String, cause: Throwable? = null) : RuntimeException(message, cause) {
    class Unauthorized(message: String = "Сессия Госуслуг истекла. Выполните вход заново.") : AppError(message)
    class Network(message: String = "Нет связи с gosuslugi.ru. Проверьте интернет.", cause: Throwable? = null) : AppError(message, cause)
    class Server(val code: Int, message: String = "Ошибка сервера ($code)") : AppError(message)
    class NoStudent(message: String = "В профиле не найден ученик.") : AppError(message)
}
