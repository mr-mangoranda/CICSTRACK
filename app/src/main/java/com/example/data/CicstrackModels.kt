package com.example.data

import com.example.data.local.AccountStatuses
import com.example.data.local.UserRoles

data class AuthenticatedUser(
  val userId: Long,
  val role: String,
  val fullName: String,
  val email: String,
  val studentId: String? = null,
  val accountStatus: String = AccountStatuses.ACTIVE,
  val program: String? = null,
  val section: String? = null,
  val completedHours: Int = 0,
  val requiredHours: Int = 480,
  val establishmentName: String? = null,
  val establishmentAddress: String? = null,
  val department: String? = null,
  val position: String? = null,
  val assignedInternCount: Int = 0,
  val contactPhone: String = "",
) {
  val firstName: String
    get() {
      val cleaned = fullName
        .removePrefix("Prof. ")
        .removePrefix("Engr. ")
        .removePrefix("Ms. ")
        .removePrefix("Mr. ")
        .removePrefix("Dr. ")
        .trim()
      return cleaned.substringBefore(" ").ifBlank { fullName }
    }

  val roleDisplayName: String
    get() = when (role) {
      UserRoles.COORDINATOR -> "OJT Coordinator"
      UserRoles.SUPERVISOR -> "Site Supervisor"
      else -> "Student Intern"
    }
}

data class EstablishmentItem(
  val id: Long,
  val name: String,
  val address: String,
  val defaultDepartment: String,
  val placedStudentCount: Int = 0,
)

data class StudentAccountItem(
  val userId: Long,
  val fullName: String,
  val email: String,
  val studentId: String,
  val program: String,
  val section: String,
  val accountStatus: String,
  val completedHours: Int,
  val requiredHours: Int,
  val attendanceRate: Int,
  val evaluationScore: Float,
  val evaluationCompleted: Boolean,
  val latestAttendanceTitle: String,
  val latestAttendanceStatus: String,
  val establishmentId: Long? = null,
  val establishmentName: String? = null,
  val department: String? = null,
  val supervisorUserId: Long? = null,
  val supervisorName: String? = null,
  val startDate: String? = null,
  val endDate: String? = null,
) {
  val isPlaced: Boolean get() = establishmentId != null && !establishmentName.isNullOrBlank()

  val progressPercent: Int
    get() = if (requiredHours <= 0) 0 else ((completedHours * 100f) / requiredHours).toInt().coerceIn(0, 100)

  val progressFraction: Float
    get() = if (requiredHours <= 0) 0.05f else (completedHours.toFloat() / requiredHours.toFloat()).coerceIn(0.05f, 1f)

  val remainingHours: Int get() = (requiredHours - completedHours).coerceAtLeast(0)

  val hoursText: String get() = "$completedHours / $requiredHours hours"

  val progressSummary: String get() = "$progressPercent% complete · $remainingHours hours remaining"

  val trainingPeriod: String
    get() = if (!startDate.isNullOrBlank() && !endDate.isNullOrBlank()) {
      "$startDate – $endDate"
    } else {
      "Not scheduled yet"
    }
}

data class SupervisorAccountItem(
  val userId: Long,
  val fullName: String,
  val email: String,
  val accountStatus: String,
  val establishmentId: Long,
  val establishmentName: String,
  val department: String,
  val position: String,
  val assignedInternCount: Int,
)

enum class CoordinatorProgramScope(val label: String) {
  All("All programs"),
  Bsit("BS Information Tech."),
  Bscs("BS Computer Science"),
  Bsis("BS Information Systems"),
}

data class ActivityLogItem(
  val id: Long,
  val message: String,
  val relatedStudentUserId: Long? = null,
  val createdAt: Long = System.currentTimeMillis(),
) {
  val timestampLabel: String
    get() = AttendanceDateUtils.formatActivityTimestamp(createdAt)
}

data class CoordinatorNotificationPrefs(
  val accountAndPlacement: Boolean = true,
  val pendingEvaluations: Boolean = true,
  val weeklyDigest: Boolean = true,
) {
  val enabledCount: Int
    get() = listOf(accountAndPlacement, pendingEvaluations, weeklyDigest).count { it }

  val statusSummary: String
    get() = if (enabledCount == 0) "Off  ›" else "$enabledCount of 3 on  ›"
}

data class CoordinatorProgramSettings(
  val department: String = "CICS · MSU Main Campus",
  val academicTerm: String = "1st Semester 2026–2027",
  val programScope: String = "BSIT, BSCS & BSIS",
  val defaultRequiredHours: Int = 480,
  val notificationPrefs: CoordinatorNotificationPrefs = CoordinatorNotificationPrefs(),
) {
  val termBannerUpper: String
    get() = "CICS · ${academicTerm.uppercase(java.util.Locale.US)}"

  val programScopeSummary: String
    get() = "$programScope · $defaultRequiredHours required hours"
}

data class CoordinatorOverviewUiState(
  val students: List<StudentAccountItem> = emptyList(),
  val supervisors: List<SupervisorAccountItem> = emptyList(),
  val establishments: List<EstablishmentItem> = emptyList(),
  val activeAccountCount: Int = 0,
  val invitedAccountCount: Int = 0,
  val latestActivityMessage: String = "No recent OJT updates yet.",
  val latestActivityStudentId: Long? = null,
  val recentActivities: List<ActivityLogItem> = emptyList(),
  val allAttendanceRecords: List<AttendanceRecordItem> = emptyList(),
  val evaluationsByStudentId: Map<Long, InternEvaluationItem> = emptyMap(),
  val settings: CoordinatorProgramSettings = CoordinatorProgramSettings(),
) {
  val totalStudents: Int get() = students.size
  val placedStudentsCount: Int get() = students.count { it.isPlaced }
  val unassignedStudentsCount: Int get() = students.count { !it.isPlaced }
  val totalSupervisors: Int get() = supervisors.size
  val totalEstablishments: Int get() = establishments.size

  fun recordsForStudent(studentUserId: Long): List<AttendanceRecordItem> =
    allAttendanceRecords
      .filter { it.studentUserId == studentUserId }
      .sortedByDescending { it.dateKey }

  fun evaluationForStudent(studentUserId: Long): InternEvaluationItem? =
    evaluationsByStudentId[studentUserId]

  fun studentsForScope(scope: CoordinatorProgramScope): List<StudentAccountItem> = when (scope) {
    CoordinatorProgramScope.All -> students
    CoordinatorProgramScope.Bsit -> students.filter {
      it.program.contains("Technology", ignoreCase = true) || it.program.equals("BSIT", ignoreCase = true)
    }
    CoordinatorProgramScope.Bscs -> students.filter {
      it.program.contains("Computer", ignoreCase = true) || it.program.equals("BSCS", ignoreCase = true)
    }
    CoordinatorProgramScope.Bsis -> students.filter {
      it.program.contains("Systems", ignoreCase = true) || it.program.equals("BSIS", ignoreCase = true)
    }
  }

  val availableMonths: List<YearMonthKey>
    get() {
      val current = AttendanceDateUtils.currentYearMonth()
      val keys = mutableListOf(current, current.plusMonths(-1))
      allAttendanceRecords.forEach { rec ->
        val ym = AttendanceDateUtils.yearMonthFromDateKey(rec.dateKey)
        if (keys.none { it.storageKey == ym.storageKey }) {
          keys.add(ym)
        }
      }
      return keys.sortedByDescending { it.storageKey }
    }

  fun recordsForMonthAndScope(
    monthKey: YearMonthKey,
    scope: CoordinatorProgramScope,
  ): List<AttendanceRecordItem> {
    val scopedIds = studentsForScope(scope).map { it.userId }.toSet()
    val ym = monthKey.storageKey
    return allAttendanceRecords
      .filter { rec -> rec.yearMonth == ym && rec.studentUserId in scopedIds }
      .sortedByDescending { it.dateKey }
  }

  fun weeklyBucketsForMonthAndScope(
    monthKey: YearMonthKey,
    scope: CoordinatorProgramScope,
  ): List<WeeklyHoursBucket> {
    val bucketMinutes = IntArray(4)
    recordsForMonthAndScope(monthKey, scope)
      .filter {
        it.status == com.example.data.local.AttendanceStatuses.PRESENT ||
          it.status == com.example.data.local.AttendanceStatuses.PENDING
      }
      .forEach { rec ->
        val bucketIdx = AttendanceDateUtils.weekOfMonthBucket(rec.dateKey).coerceIn(0, 3)
        bucketMinutes[bucketIdx] += rec.creditedMinutes
      }
    return listOf(
      WeeklyHoursBucket("Week 1", bucketMinutes[0]),
      WeeklyHoursBucket("Week 2", bucketMinutes[1]),
      WeeklyHoursBucket("Week 3", bucketMinutes[2]),
      WeeklyHoursBucket("Week 4", bucketMinutes[3]),
    )
  }

  fun loggedMinutesForMonthAndScope(
    monthKey: YearMonthKey,
    scope: CoordinatorProgramScope,
  ): Int {
    return recordsForMonthAndScope(monthKey, scope)
      .filter {
        it.status == com.example.data.local.AttendanceStatuses.PRESENT ||
          it.status == com.example.data.local.AttendanceStatuses.PENDING
      }
      .sumOf { it.creditedMinutes }
  }

  fun approvedMinutesForMonthAndScope(
    monthKey: YearMonthKey,
    scope: CoordinatorProgramScope,
  ): Int {
    return recordsForMonthAndScope(monthKey, scope)
      .filter { it.status == com.example.data.local.AttendanceStatuses.PRESENT }
      .sumOf { it.creditedMinutes }
  }

  fun averageAttendanceRateForScope(scope: CoordinatorProgramScope): Int {
    val active = studentsForScope(scope).filter { it.attendanceRate > 0 }
    if (active.isEmpty()) return 0
    return active.map { it.attendanceRate }.average().toInt().coerceIn(0, 100)
  }

  fun averageEvaluationScoreForScope(scope: CoordinatorProgramScope): Float? {
    val scores = studentsForScope(scope).mapNotNull { student ->
      val eval = evaluationsByStudentId[student.userId]
      when {
        eval != null && !eval.isDraft -> eval.overallRating.toFloat()
        student.evaluationCompleted && student.evaluationScore > 0f -> student.evaluationScore
        else -> null
      }
    }
    if (scores.isEmpty()) return null
    return scores.average().toFloat()
  }

  fun evaluationsCompletedRatioForScope(scope: CoordinatorProgramScope): Pair<Int, Int> {
    val list = studentsForScope(scope)
    val completed = list.count { student ->
      val eval = evaluationsByStudentId[student.userId]
      eval?.let { !it.isDraft } ?: student.evaluationCompleted
    }
    return completed to list.size
  }
}

data class IssuedCredentials(
  val fullName: String,
  val roleLabel: String,
  val loginIdentifier: String,
  val email: String,
  val temporaryPassword: String,
  val isPasswordReset: Boolean = false,
)

sealed interface AuthResult {
  data class Success(val user: AuthenticatedUser) : AuthResult
  data class Error(val message: String) : AuthResult
}

sealed interface AccountActionResult {
  data class Success(val credentials: IssuedCredentials) : AccountActionResult
  data class Error(val message: String) : AccountActionResult
}

sealed interface PasswordChangeResult {
  data object Success : PasswordChangeResult
  data class Error(val message: String) : PasswordChangeResult
}

sealed interface PlacementAssignResult {
  data class Success(val confirmationMessage: String) : PlacementAssignResult
  data class Error(val message: String) : PlacementAssignResult
}

data class AttendanceRecordItem(
  val id: Long,
  val studentUserId: Long,
  val dateKey: String,
  val yearMonth: String,
  val timeInMillis: Long?,
  val timeOutMillis: Long?,
  val creditedMinutes: Int,
  val status: String,
  val verificationMode: String,
  val latitude: Double?,
  val longitude: Double?,
  val locationLabel: String,
  val note: String?,
  val taskLog: String? = null,
  val supervisorNote: String? = null,
) {
  val isGpsVerified: Boolean
    get() = verificationMode == com.example.data.local.VerificationModes.GPS_VERIFIED

  val timeInDisplay: String
    get() = AttendanceDateUtils.formatTime(timeInMillis)

  val timeOutDisplay: String
    get() = AttendanceDateUtils.formatTime(timeOutMillis)

  val durationDisplay: String
    get() = AttendanceDateUtils.formatDuration(creditedMinutes)

  val coordinatesDisplay: String?
    get() = if (latitude != null && longitude != null) {
      String.format(java.util.Locale.US, "%.4f, %.4f", latitude, longitude)
    } else {
      null
    }
}

data class WeeklyHoursBucket(
  val label: String,
  val minutes: Int,
) {
  val hoursDisplay: String
    get() {
      val wholeHours = minutes / 60
      val remMinutes = minutes % 60
      return when {
        minutes <= 0 -> "0h"
        remMinutes == 0 -> "${wholeHours}h"
        wholeHours == 0 -> "${remMinutes}m"
        else -> "${wholeHours}h"
      }
    }
}

data class OjtPaceSummary(
  val weeklyHoursPace: Float,
  val isBaselineEstimate: Boolean,
  val projectedFinishDate: String,
  val estimatedWeeksLeft: Int,
)

data class StudentNotificationItem(
  val id: Long,
  val title: String,
  val body: String,
  val timestampLabel: String,
  val sectionGroup: String,
  val targetRoute: String,
  val isRead: Boolean,
)

data class StudentAttendanceUiState(
  val studentUserId: Long = 0L,
  val program: String = "BS Information Technology",
  val section: String = "4A",
  val contactPhone: String = "",
  val completedHours: Int = 0,
  val requiredHours: Int = 480,
  val pendingMinutes: Int = 0,
  val attendanceRate: Int = 0,
  val evaluationScore: Float = 0f,
  val evaluationCompleted: Boolean = false,
  val establishmentName: String? = null,
  val establishmentAddress: String? = null,
  val department: String? = null,
  val placementStartDate: String? = null,
  val placementEndDate: String? = null,
  val supervisorName: String? = null,
  val supervisorEmail: String? = null,
  val supervisorPosition: String? = null,
  val supervisorDepartment: String? = null,
  val coordinatorName: String = "Prof. Ana Flores",
  val coordinatorEmail: String = "coordinator@gmail.com",
  val records: List<AttendanceRecordItem> = emptyList(),
  val todayDateKey: String = AttendanceDateUtils.todayDateKey(),
  val latestActivityMessage: String? = null,
) {
  val isPlaced: Boolean
    get() = !establishmentName.isNullOrBlank()

  val recordsByDate: Map<String, AttendanceRecordItem>
    get() = records.associateBy { it.dateKey }

  val todayRecord: AttendanceRecordItem?
    get() = records.firstOrNull { it.dateKey == todayDateKey }

  val progressPercent: Int
    get() = if (requiredHours <= 0) 0 else ((completedHours * 100f) / requiredHours).toInt().coerceIn(0, 100)

  val progressFraction: Float
    get() = if (requiredHours <= 0) 0.05f else (completedHours.toFloat() / requiredHours.toFloat()).coerceIn(0f, 1f)

  val remainingHours: Int
    get() = (requiredHours - completedHours).coerceAtLeast(0)

  val pendingHoursText: String?
    get() = if (pendingMinutes > 0) AttendanceDateUtils.formatDuration(pendingMinutes) else null

  val hasAnyLoggedShift: Boolean
    get() = completedHours > 0 || records.any {
      it.status == com.example.data.local.AttendanceStatuses.PRESENT ||
        it.status == com.example.data.local.AttendanceStatuses.PENDING ||
        it.status == com.example.data.local.AttendanceStatuses.CHECKED_IN
    }

  val placementScheduleDisplay: String?
    get() = if (!placementStartDate.isNullOrBlank() && !placementEndDate.isNullOrBlank()) {
      "$placementStartDate – $placementEndDate"
    } else {
      null
    }

  val paceSummary: OjtPaceSummary
    get() {
      if (remainingHours <= 0) {
        return OjtPaceSummary(
          weeklyHoursPace = 40f,
          isBaselineEstimate = false,
          projectedFinishDate = "Completed",
          estimatedWeeksLeft = 0,
        )
      }
      val approvedRecords = records.filter {
        it.status == com.example.data.local.AttendanceStatuses.PRESENT && it.creditedMinutes > 0
      }
      val isBaseline: Boolean
      val weeklyPace: Float
      if (approvedRecords.size >= 5) {
        val avgDailyHours = (approvedRecords.sumOf { it.creditedMinutes } / 60f) / approvedRecords.size
        weeklyPace = (avgDailyHours * 5f).coerceIn(8f, 48f)
        isBaseline = false
      } else {
        weeklyPace = 40f
        isBaseline = true
      }
      val weeksLeft = kotlin.math.ceil(remainingHours / weeklyPace).toInt().coerceAtLeast(1)
      val projectedDate = AttendanceDateUtils.estimateProjectedFinishDate(remainingHours, weeklyPace)
      return OjtPaceSummary(
        weeklyHoursPace = weeklyPace,
        isBaselineEstimate = isBaseline,
        projectedFinishDate = projectedDate,
        estimatedWeeksLeft = weeksLeft,
      )
    }

  val availableMonths: List<YearMonthKey>
    get() {
      val current = AttendanceDateUtils.currentYearMonth()
      val keys = mutableListOf(current, current.plusMonths(-1))
      records.forEach { rec ->
        val ym = AttendanceDateUtils.yearMonthFromDateKey(rec.dateKey)
        if (keys.none { it.storageKey == ym.storageKey }) {
          keys.add(ym)
        }
      }
      return keys.sortedByDescending { it.storageKey }
    }

  fun recordsForMonth(monthKey: YearMonthKey): List<AttendanceRecordItem> {
    val storageKey = monthKey.storageKey
    return records.filter { it.yearMonth == storageKey }.sortedByDescending { it.dateKey }
  }

  fun weeklyBucketsForMonth(monthKey: YearMonthKey): List<WeeklyHoursBucket> {
    val bucketMinutes = IntArray(4)
    recordsForMonth(monthKey)
      .filter {
        it.status == com.example.data.local.AttendanceStatuses.PRESENT ||
          it.status == com.example.data.local.AttendanceStatuses.PENDING
      }
      .forEach { rec ->
        val bucketIdx = AttendanceDateUtils.weekOfMonthBucket(rec.dateKey).coerceIn(0, 3)
        bucketMinutes[bucketIdx] += rec.creditedMinutes
      }
    return listOf(
      WeeklyHoursBucket("W1", bucketMinutes[0]),
      WeeklyHoursBucket("W2", bucketMinutes[1]),
      WeeklyHoursBucket("W3", bucketMinutes[2]),
      WeeklyHoursBucket("W4", bucketMinutes[3]),
    )
  }

  fun loggedMinutesForMonth(monthKey: YearMonthKey): Int {
    return recordsForMonth(monthKey)
      .filter {
        it.status == com.example.data.local.AttendanceStatuses.PRESENT ||
          it.status == com.example.data.local.AttendanceStatuses.PENDING
      }
      .sumOf { it.creditedMinutes }
  }

  fun approvedMinutesForMonth(monthKey: YearMonthKey): Int {
    return recordsForMonth(monthKey)
      .filter { it.status == com.example.data.local.AttendanceStatuses.PRESENT }
      .sumOf { it.creditedMinutes }
  }
}

data class SupervisorAttendanceRecordItem(
  val recordId: Long,
  val studentUserId: Long,
  val studentName: String,
  val studentProgram: String,
  val studentId: String,
  val dateKey: String,
  val timeInMillis: Long?,
  val timeOutMillis: Long?,
  val creditedMinutes: Int,
  val status: String,
  val verificationMode: String,
  val latitude: Double?,
  val longitude: Double?,
  val locationLabel: String,
  val studentNote: String?,
  val taskLog: String? = null,
  val supervisorNote: String?,
) {
  val yearMonthKey: String
    get() = dateKey.take(7)

  val isGpsVerified: Boolean
    get() = verificationMode == com.example.data.local.VerificationModes.GPS_VERIFIED

  val timeInDisplay: String
    get() = AttendanceDateUtils.formatTime(timeInMillis)

  val timeOutDisplay: String
    get() = AttendanceDateUtils.formatTime(timeOutMillis)

  val durationDisplay: String
    get() = AttendanceDateUtils.formatDuration(creditedMinutes)

  val suggestedHours: Int
    get() = if (creditedMinutes <= 0) 1 else ((creditedMinutes + 59) / 60).coerceIn(1, 12)

  val coordinatesDisplay: String?
    get() = if (latitude != null && longitude != null) {
      String.format(java.util.Locale.US, "%.4f, %.4f", latitude, longitude)
    } else {
      null
    }

  val courseAndId: String
    get() = "$studentProgram · $studentId"

  val shiftRangeDisplay: String
    get() = "$timeInDisplay – $timeOutDisplay"

  val formattedDate: String
    get() = AttendanceDateUtils.formatHistoryRowDate(dateKey)

  val shortDateDisplay: String
    get() = AttendanceDateUtils.formatShortMonthDay(dateKey)
}

data class InternEvaluationItem(
  val studentUserId: Long,
  val supervisorUserId: Long? = null,
  val supervisorName: String = "Site Supervisor",
  val overallRating: Int = 4,
  val communicationRating: String = "Strong",
  val technicalRating: String = "Proficient",
  val professionalismRating: String = "Consistent",
  val feedback: String = "",
  val isDraft: Boolean = true,
  val submittedAt: Long? = null,
  val updatedAt: Long = System.currentTimeMillis(),
) {
  val descriptor: String
    get() = ratingDescriptor(overallRating)

  val scoreSummary: String
    get() = String.format(java.util.Locale.US, "%.1f / 5 · %s", overallRating.toFloat(), descriptor)

  companion object {
    val COMMUNICATION_OPTIONS = listOf("Outstanding", "Strong", "Satisfactory", "Needs improvement")
    val TECHNICAL_OPTIONS = listOf("Advanced", "Proficient", "Developing", "Needs support")
    val PROFESSIONALISM_OPTIONS = listOf("Exemplary", "Consistent", "Satisfactory", "Needs improvement")

    fun ratingDescriptor(rating: Int): String = when (rating.coerceIn(1, 5)) {
      1 -> "Needs improvement"
      2 -> "Developing"
      3 -> "Meets expectations"
      4 -> "Exceeds expectations"
      else -> "Outstanding"
    }
  }
}

data class SupervisorInternItem(
  val userId: Long,
  val fullName: String,
  val email: String,
  val studentId: String,
  val program: String,
  val section: String,
  val contactPhone: String = "",
  val completedHours: Int = 0,
  val requiredHours: Int = 480,
  val attendanceRate: Int = 0,
  val evaluationScore: Float = 0f,
  val evaluationCompleted: Boolean = false,
  val evaluation: InternEvaluationItem? = null,
  val establishmentName: String = "Partner Establishment",
  val department: String = "IT & Development",
  val startDate: String? = null,
  val endDate: String? = null,
  val pendingAttendanceCount: Int = 0,
  val latestAttendance: SupervisorAttendanceRecordItem? = null,
) {
  val firstName: String
    get() = fullName.trim().substringBefore(" ").ifBlank { fullName }

  val isCompleted: Boolean
    get() = requiredHours > 0 && completedHours >= requiredHours

  val isEvaluated: Boolean
    get() = evaluation?.let { !it.isDraft } ?: evaluationCompleted

  val hasDraftEvaluation: Boolean
    get() = evaluation?.isDraft == true

  val effectiveEvaluationScore: Float
    get() = when {
      evaluation != null && !evaluation.isDraft -> evaluation.overallRating.toFloat()
      evaluationCompleted && evaluationScore > 0f -> evaluationScore
      else -> 0f
    }

  val progressPercent: Int
    get() = if (requiredHours <= 0) 0 else ((completedHours * 100f) / requiredHours).toInt().coerceIn(0, 100)

  val progressFraction: Float
    get() = if (requiredHours <= 0) 0f else (completedHours.toFloat() / requiredHours.toFloat()).coerceIn(0f, 1f)

  val remainingHours: Int
    get() = (requiredHours - completedHours).coerceAtLeast(0)

  val hoursText: String
    get() = "$completedHours / $requiredHours hours"

  val progressSummary: String
    get() = if (remainingHours <= 0) {
      "100% complete · All required hours finished"
    } else {
      "$progressPercent% complete · $remainingHours hours remaining"
    }

  val trainingPeriod: String
    get() = if (!startDate.isNullOrBlank() && !endDate.isNullOrBlank()) {
      "$startDate – $endDate"
    } else {
      "Schedule not set"
    }

  val evaluationStatusLabel: String
    get() = when {
      isEvaluated -> String.format(java.util.Locale.US, "Evaluated (%.1f/5)", effectiveEvaluationScore)
      hasDraftEvaluation -> "Evaluation draft"
      else -> "Evaluation due"
    }

  val cardStatusLine: String
    get() = when {
      pendingAttendanceCount > 0 ->
        "$pendingAttendanceCount pending review · $evaluationStatusLabel"
      isCompleted ->
        "OJT hours complete · $evaluationStatusLabel"
      else ->
        "$progressPercent% complete · $evaluationStatusLabel"
    }

  val evaluateCtaLabel: String
    get() = when {
      isEvaluated -> "Edit $firstName’s evaluation  →"
      hasDraftEvaluation -> "Resume draft evaluation  →"
      else -> "Evaluate $firstName  →"
    }
}

data class SupervisorNotificationPrefs(
  val pendingAttendance: Boolean = true,
  val evaluationReminders: Boolean = true,
  val coordinatorUpdates: Boolean = true,
) {
  val enabledCount: Int
    get() = listOf(pendingAttendance, evaluationReminders, coordinatorUpdates).count { it }

  val statusSummary: String
    get() = if (enabledCount == 0) "Off  ›" else "$enabledCount of 3 on  ›"
}

data class SupervisorOverviewUiState(
  val establishmentId: Long = 0L,
  val establishmentName: String = "Partner Establishment",
  val establishmentAddress: String = "Iligan City",
  val activeInternCount: Int = 0,
  val evaluationsDueCount: Int = 0,
  val interns: List<SupervisorInternItem> = emptyList(),
  val pendingRecords: List<SupervisorAttendanceRecordItem> = emptyList(),
  val approvedRecords: List<SupervisorAttendanceRecordItem> = emptyList(),
  val allRecords: List<SupervisorAttendanceRecordItem> = emptyList(),
  val availableDateKeys: List<String> = emptyList(),
  val firstInternName: String = "Juan Dela Cruz",
  val coordinatorName: String = "Prof. Ana Flores",
  val coordinatorEmail: String = "coordinator@gmail.com",
  val notificationPrefs: SupervisorNotificationPrefs = SupervisorNotificationPrefs(),
  val latestActivityMessage: String? = null,
) {
  val pendingCount: Int get() = pendingRecords.size
  val approvedCount: Int get() = approvedRecords.size

  val activeInterns: List<SupervisorInternItem>
    get() = interns.filter { !it.isCompleted }

  val completedInterns: List<SupervisorInternItem>
    get() = interns.filter { it.isCompleted }

  val nextInternToEvaluate: SupervisorInternItem?
    get() = interns.firstOrNull { it.hasDraftEvaluation }
      ?: interns.firstOrNull { !it.isEvaluated }
      ?: interns.firstOrNull()

  fun findInternById(studentUserId: Long?): SupervisorInternItem? =
    studentUserId?.let { id -> interns.firstOrNull { it.userId == id } }

  fun findRecordById(recordId: Long): SupervisorAttendanceRecordItem? =
    allRecords.firstOrNull { it.recordId == recordId }

  fun recordsForIntern(studentUserId: Long): List<SupervisorAttendanceRecordItem> =
    allRecords
      .filter { it.studentUserId == studentUserId }
      .sortedByDescending { it.dateKey }

  fun latestRecordForStudent(studentNameOrId: String): SupervisorAttendanceRecordItem? {
    val match = pendingRecords.firstOrNull {
      it.studentName.equals(studentNameOrId, ignoreCase = true) ||
        it.studentId.equals(studentNameOrId, ignoreCase = true)
    }
    if (match != null) return match
    return allRecords.firstOrNull {
      it.studentName.equals(studentNameOrId, ignoreCase = true) ||
        it.studentId.equals(studentNameOrId, ignoreCase = true)
    }
  }

  val availableMonths: List<YearMonthKey>
    get() {
      val current = AttendanceDateUtils.currentYearMonth()
      val keys = mutableListOf(current, current.plusMonths(-1))
      allRecords.forEach { rec ->
        val ym = AttendanceDateUtils.yearMonthFromDateKey(rec.dateKey)
        if (keys.none { it.storageKey == ym.storageKey }) {
          keys.add(ym)
        }
      }
      return keys.sortedByDescending { it.storageKey }
    }

  fun scopedInterns(studentUserId: Long?): List<SupervisorInternItem> =
    if (studentUserId == null) interns else interns.filter { it.userId == studentUserId }

  fun recordsForMonthAndIntern(
    monthKey: YearMonthKey,
    studentUserId: Long?,
  ): List<SupervisorAttendanceRecordItem> {
    val ym = monthKey.storageKey
    return allRecords
      .filter { rec ->
        rec.yearMonthKey == ym && (studentUserId == null || rec.studentUserId == studentUserId)
      }
      .sortedByDescending { it.dateKey }
  }

  fun weeklyBucketsForMonthAndIntern(
    monthKey: YearMonthKey,
    studentUserId: Long?,
  ): List<WeeklyHoursBucket> {
    val bucketMinutes = IntArray(4)
    recordsForMonthAndIntern(monthKey, studentUserId)
      .filter {
        it.status == com.example.data.local.AttendanceStatuses.PRESENT ||
          it.status == com.example.data.local.AttendanceStatuses.PENDING
      }
      .forEach { rec ->
        val bucketIdx = AttendanceDateUtils.weekOfMonthBucket(rec.dateKey).coerceIn(0, 3)
        bucketMinutes[bucketIdx] += rec.creditedMinutes
      }
    return listOf(
      WeeklyHoursBucket("Week 1", bucketMinutes[0]),
      WeeklyHoursBucket("Week 2", bucketMinutes[1]),
      WeeklyHoursBucket("Week 3", bucketMinutes[2]),
      WeeklyHoursBucket("Week 4", bucketMinutes[3]),
    )
  }

  fun loggedMinutesForMonthAndIntern(
    monthKey: YearMonthKey,
    studentUserId: Long?,
  ): Int {
    return recordsForMonthAndIntern(monthKey, studentUserId)
      .filter {
        it.status == com.example.data.local.AttendanceStatuses.PRESENT ||
          it.status == com.example.data.local.AttendanceStatuses.PENDING
      }
      .sumOf { it.creditedMinutes }
  }

  fun approvedMinutesForMonthAndIntern(
    monthKey: YearMonthKey,
    studentUserId: Long?,
  ): Int {
    return recordsForMonthAndIntern(monthKey, studentUserId)
      .filter { it.status == com.example.data.local.AttendanceStatuses.PRESENT }
      .sumOf { it.creditedMinutes }
  }

  fun averageAttendanceRate(studentUserId: Long?): Int {
    val list = scopedInterns(studentUserId)
    if (list.isEmpty()) return 0
    return (list.sumOf { it.attendanceRate }.toFloat() / list.size).toInt().coerceIn(0, 100)
  }

  fun averageEvaluationScore(studentUserId: Long?): Float? {
    val evaluated = scopedInterns(studentUserId).filter { it.isEvaluated && it.effectiveEvaluationScore > 0f }
    if (evaluated.isEmpty()) return null
    return evaluated.map { it.effectiveEvaluationScore }.average().toFloat()
  }

  fun evaluationsCompletedRatio(studentUserId: Long?): Pair<Int, Int> {
    val list = scopedInterns(studentUserId)
    return list.count { it.isEvaluated } to list.size
  }
}

sealed interface LocationCaptureResult {
  data class Verified(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float?,
    val provider: String,
  ) : LocationCaptureResult

  data object PermissionDenied : LocationCaptureResult

  data class Unavailable(val reason: String) : LocationCaptureResult
}

sealed interface AttendanceActionResult {
  data class Success(val message: String) : AttendanceActionResult
  data class Error(val message: String) : AttendanceActionResult
}

sealed interface ProfileUpdateResult {
  data class Success(val message: String) : ProfileUpdateResult
  data class Error(val message: String) : ProfileUpdateResult
}

sealed interface TaskLogUpdateResult {
  data class Success(val message: String) : TaskLogUpdateResult
  data class Error(val message: String) : TaskLogUpdateResult
}

sealed interface EvaluationSaveResult {
  data class Success(val message: String, val isDraft: Boolean) : EvaluationSaveResult
  data class Error(val message: String) : EvaluationSaveResult
}

sealed interface EstablishmentActionResult {
  data class Success(val message: String, val establishmentId: Long) : EstablishmentActionResult
  data class Error(val message: String) : EstablishmentActionResult
}

sealed interface AnnouncementSendResult {
  data class Success(val message: String, val recipientCount: Int) : AnnouncementSendResult
  data class Error(val message: String) : AnnouncementSendResult
}

sealed interface ProgramSettingsUpdateResult {
  data class Success(val message: String) : ProgramSettingsUpdateResult
  data class Error(val message: String) : ProgramSettingsUpdateResult
}

