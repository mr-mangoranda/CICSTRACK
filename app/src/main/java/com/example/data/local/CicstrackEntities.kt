package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

object UserRoles {
  const val COORDINATOR = "COORDINATOR"
  const val SUPERVISOR = "SUPERVISOR"
  const val STUDENT = "STUDENT"
}

object AccountStatuses {
  const val ACTIVE = "ACTIVE"
  const val INVITED = "INVITED"
}

@Entity(
  tableName = "users",
  indices = [
    Index(value = ["email"], unique = true),
    Index(value = ["student_id"], unique = true),
  ],
)
data class UserEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,
  @ColumnInfo(name = "role")
  val role: String,
  @ColumnInfo(name = "full_name")
  val fullName: String,
  @ColumnInfo(name = "email")
  val email: String,
  @ColumnInfo(name = "student_id")
  val studentId: String? = null,
  @ColumnInfo(name = "password_hash")
  val passwordHash: String,
  @ColumnInfo(name = "password_salt")
  val passwordSalt: String,
  @ColumnInfo(name = "account_status")
  val accountStatus: String = AccountStatuses.INVITED,
  @ColumnInfo(name = "created_at")
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "student_profiles",
  foreignKeys = [
    ForeignKey(
      entity = UserEntity::class,
      parentColumns = ["id"],
      childColumns = ["user_id"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
)
data class StudentProfileEntity(
  @PrimaryKey
  @ColumnInfo(name = "user_id")
  val userId: Long,
  @ColumnInfo(name = "program")
  val program: String,
  @ColumnInfo(name = "section")
  val section: String,
  @ColumnInfo(name = "completed_hours")
  val completedHours: Int = 0,
  @ColumnInfo(name = "required_hours")
  val requiredHours: Int = 480,
  @ColumnInfo(name = "attendance_rate")
  val attendanceRate: Int = 0,
  @ColumnInfo(name = "evaluation_score")
  val evaluationScore: Float = 0f,
  @ColumnInfo(name = "evaluation_completed")
  val evaluationCompleted: Boolean = false,
  @ColumnInfo(name = "latest_attendance_title")
  val latestAttendanceTitle: String = "Attendance · Not started",
  @ColumnInfo(name = "latest_attendance_status")
  val latestAttendanceStatus: String = "No attendance records submitted yet",
  @ColumnInfo(name = "contact_phone")
  val contactPhone: String = "",
)

@Entity(
  tableName = "establishments",
  indices = [
    Index(value = ["name"], unique = true),
  ],
)
data class EstablishmentEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,
  @ColumnInfo(name = "name")
  val name: String,
  @ColumnInfo(name = "address")
  val address: String,
  @ColumnInfo(name = "default_department")
  val defaultDepartment: String,
)

@Entity(
  tableName = "supervisor_profiles",
  foreignKeys = [
    ForeignKey(
      entity = UserEntity::class,
      parentColumns = ["id"],
      childColumns = ["user_id"],
      onDelete = ForeignKey.CASCADE,
    ),
    ForeignKey(
      entity = EstablishmentEntity::class,
      parentColumns = ["id"],
      childColumns = ["establishment_id"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [
    Index(value = ["establishment_id"]),
  ],
)
data class SupervisorProfileEntity(
  @PrimaryKey
  @ColumnInfo(name = "user_id")
  val userId: Long,
  @ColumnInfo(name = "establishment_id")
  val establishmentId: Long,
  @ColumnInfo(name = "department")
  val department: String,
  @ColumnInfo(name = "position")
  val position: String,
  @ColumnInfo(name = "notify_pending_attendance")
  val notifyPendingAttendance: Boolean = true,
  @ColumnInfo(name = "notify_evaluation_reminders")
  val notifyEvaluationReminders: Boolean = true,
  @ColumnInfo(name = "notify_coordinator_updates")
  val notifyCoordinatorUpdates: Boolean = true,
)

@Entity(
  tableName = "placements",
  foreignKeys = [
    ForeignKey(
      entity = UserEntity::class,
      parentColumns = ["id"],
      childColumns = ["student_user_id"],
      onDelete = ForeignKey.CASCADE,
    ),
    ForeignKey(
      entity = EstablishmentEntity::class,
      parentColumns = ["id"],
      childColumns = ["establishment_id"],
      onDelete = ForeignKey.CASCADE,
    ),
    ForeignKey(
      entity = UserEntity::class,
      parentColumns = ["id"],
      childColumns = ["supervisor_user_id"],
      onDelete = ForeignKey.SET_NULL,
    ),
  ],
  indices = [
    Index(value = ["establishment_id"]),
    Index(value = ["supervisor_user_id"]),
  ],
)
data class PlacementEntity(
  @PrimaryKey
  @ColumnInfo(name = "student_user_id")
  val studentUserId: Long,
  @ColumnInfo(name = "establishment_id")
  val establishmentId: Long,
  @ColumnInfo(name = "supervisor_user_id")
  val supervisorUserId: Long?,
  @ColumnInfo(name = "start_date")
  val startDate: String,
  @ColumnInfo(name = "end_date")
  val endDate: String,
  @ColumnInfo(name = "assigned_at")
  val assignedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,
  @ColumnInfo(name = "message")
  val message: String,
  @ColumnInfo(name = "related_student_user_id")
  val relatedStudentUserId: Long? = null,
  @ColumnInfo(name = "created_at")
  val createdAt: Long = System.currentTimeMillis(),
)

object AttendanceStatuses {
  const val CHECKED_IN = "CHECKED_IN"
  const val PENDING = "PENDING"
  const val PRESENT = "PRESENT"
  const val ABSENT = "ABSENT"
  const val REJECTED = "REJECTED"
}

object VerificationModes {
  const val GPS_VERIFIED = "GPS_VERIFIED"
  const val FALLBACK_UNVERIFIED = "FALLBACK_UNVERIFIED"
}

@Entity(
  tableName = "attendance_records",
  foreignKeys = [
    ForeignKey(
      entity = UserEntity::class,
      parentColumns = ["id"],
      childColumns = ["student_user_id"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [
    Index(value = ["student_user_id", "date_key"], unique = true),
    Index(value = ["student_user_id", "year_month"]),
  ],
)
data class AttendanceRecordEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,
  @ColumnInfo(name = "student_user_id")
  val studentUserId: Long,
  @ColumnInfo(name = "date_key")
  val dateKey: String,
  @ColumnInfo(name = "year_month")
  val yearMonth: String,
  @ColumnInfo(name = "time_in_millis")
  val timeInMillis: Long? = null,
  @ColumnInfo(name = "time_out_millis")
  val timeOutMillis: Long? = null,
  @ColumnInfo(name = "credited_minutes")
  val creditedMinutes: Int = 0,
  @ColumnInfo(name = "status")
  val status: String = AttendanceStatuses.CHECKED_IN,
  @ColumnInfo(name = "verification_mode")
  val verificationMode: String = VerificationModes.GPS_VERIFIED,
  @ColumnInfo(name = "latitude")
  val latitude: Double? = null,
  @ColumnInfo(name = "longitude")
  val longitude: Double? = null,
  @ColumnInfo(name = "location_label")
  val locationLabel: String = "",
  @ColumnInfo(name = "note")
  val note: String? = null,
  @ColumnInfo(name = "task_log")
  val taskLog: String? = null,
  @ColumnInfo(name = "supervisor_note")
  val supervisorNote: String? = null,
  @ColumnInfo(name = "reviewed_by_user_id")
  val reviewedByUserId: Long? = null,
  @ColumnInfo(name = "reviewed_at")
  val reviewedAt: Long? = null,
  @ColumnInfo(name = "updated_at")
  val updatedAt: Long = System.currentTimeMillis(),
)

object NotificationTargets {
  const val ATTENDANCE = "ATTENDANCE"
  const val REPORTS = "REPORTS"
  const val OJT_PROGRESS = "OJT_PROGRESS"
  const val HTE = "HTE"
}

object NotificationSections {
  const val TODAY = "TODAY"
  const val EARLIER = "EARLIER"
}

@Entity(
  tableName = "student_notifications",
  foreignKeys = [
    ForeignKey(
      entity = UserEntity::class,
      parentColumns = ["id"],
      childColumns = ["student_user_id"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [
    Index(value = ["student_user_id"]),
  ],
)
data class StudentNotificationEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,
  @ColumnInfo(name = "student_user_id")
  val studentUserId: Long,
  @ColumnInfo(name = "title")
  val title: String,
  @ColumnInfo(name = "body")
  val body: String,
  @ColumnInfo(name = "timestamp_label")
  val timestampLabel: String,
  @ColumnInfo(name = "section_group")
  val sectionGroup: String = NotificationSections.TODAY,
  @ColumnInfo(name = "target_route")
  val targetRoute: String = NotificationTargets.ATTENDANCE,
  @ColumnInfo(name = "is_read")
  val isRead: Boolean = false,
  @ColumnInfo(name = "created_at")
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "intern_evaluations",
  foreignKeys = [
    ForeignKey(
      entity = UserEntity::class,
      parentColumns = ["id"],
      childColumns = ["student_user_id"],
      onDelete = ForeignKey.CASCADE,
    ),
    ForeignKey(
      entity = UserEntity::class,
      parentColumns = ["id"],
      childColumns = ["supervisor_user_id"],
      onDelete = ForeignKey.SET_NULL,
    ),
  ],
  indices = [
    Index(value = ["supervisor_user_id"]),
  ],
)
data class InternEvaluationEntity(
  @PrimaryKey
  @ColumnInfo(name = "student_user_id")
  val studentUserId: Long,
  @ColumnInfo(name = "supervisor_user_id")
  val supervisorUserId: Long? = null,
  @ColumnInfo(name = "overall_rating")
  val overallRating: Int = 4,
  @ColumnInfo(name = "communication_rating")
  val communicationRating: String = "Strong",
  @ColumnInfo(name = "technical_rating")
  val technicalRating: String = "Proficient",
  @ColumnInfo(name = "professionalism_rating")
  val professionalismRating: String = "Consistent",
  @ColumnInfo(name = "feedback")
  val feedback: String = "",
  @ColumnInfo(name = "is_draft")
  val isDraft: Boolean = true,
  @ColumnInfo(name = "submitted_at")
  val submittedAt: Long? = null,
  @ColumnInfo(name = "updated_at")
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "coordinator_settings")
data class CoordinatorSettingsEntity(
  @PrimaryKey
  val id: Int = 1,
  @ColumnInfo(name = "department")
  val department: String = "CICS · MSU Main Campus",
  @ColumnInfo(name = "academic_term")
  val academicTerm: String = "1st Semester 2026–2027",
  @ColumnInfo(name = "program_scope")
  val programScope: String = "BSIT, BSCS & BSIS",
  @ColumnInfo(name = "default_required_hours")
  val defaultRequiredHours: Int = 480,
  @ColumnInfo(name = "notify_account_placement")
  val notifyAccountPlacement: Boolean = true,
  @ColumnInfo(name = "notify_pending_evaluations")
  val notifyPendingEvaluations: Boolean = true,
  @ColumnInfo(name = "notify_weekly_digest")
  val notifyWeeklyDigest: Boolean = true,
)

