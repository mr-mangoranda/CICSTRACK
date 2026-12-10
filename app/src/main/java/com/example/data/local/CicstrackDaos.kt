package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
  @Query("SELECT * FROM users ORDER BY created_at DESC, id DESC")
  fun observeAllUsers(): Flow<List<UserEntity>>

  @Query("SELECT COUNT(*) FROM users")
  suspend fun countUsers(): Int

  @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
  suspend fun findById(userId: Long): UserEntity?

  @Query("SELECT * FROM users WHERE role = :role ORDER BY full_name ASC")
  suspend fun findByRole(role: String): List<UserEntity>

  @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
  suspend fun findByEmail(email: String): UserEntity?

  @Query("SELECT * FROM users WHERE student_id = :studentId LIMIT 1")
  suspend fun findByStudentId(studentId: String): UserEntity?

  @Query(
    """
    SELECT * FROM users
    WHERE LOWER(email) = LOWER(:identifier) OR student_id = :identifier
    LIMIT 1
    """
  )
  suspend fun findByEmailOrStudentId(identifier: String): UserEntity?

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insert(user: UserEntity): Long

  @Query("UPDATE users SET password_hash = :hash, password_salt = :salt WHERE id = :userId")
  suspend fun updatePassword(userId: Long, hash: String, salt: String)

  @Query("UPDATE users SET full_name = :fullName WHERE id = :userId")
  suspend fun updateFullName(userId: Long, fullName: String)

  @Query("UPDATE users SET account_status = :status WHERE id = :userId")
  suspend fun updateStatus(userId: Long, status: String)

  @Query("DELETE FROM users WHERE id = :userId")
  suspend fun deleteById(userId: Long)
}

@Dao
interface StudentProfileDao {
  @Query("SELECT * FROM student_profiles")
  fun observeAll(): Flow<List<StudentProfileEntity>>

  @Query("SELECT * FROM student_profiles")
  suspend fun findAll(): List<StudentProfileEntity>

  @Query("SELECT * FROM student_profiles WHERE user_id = :userId LIMIT 1")
  suspend fun findByUserId(userId: Long): StudentProfileEntity?

  @Query("SELECT * FROM student_profiles WHERE user_id = :userId LIMIT 1")
  fun observeByUserId(userId: Long): Flow<StudentProfileEntity?>

  @Upsert
  suspend fun upsert(profile: StudentProfileEntity)

  @Query("UPDATE student_profiles SET contact_phone = :contactPhone WHERE user_id = :userId")
  suspend fun updateContactPhone(userId: Long, contactPhone: String)

  @Query("UPDATE student_profiles SET required_hours = :requiredHours WHERE user_id = :userId")
  suspend fun updateRequiredHours(userId: Long, requiredHours: Int)
}

@Dao
interface SupervisorProfileDao {
  @Query("SELECT * FROM supervisor_profiles")
  fun observeAll(): Flow<List<SupervisorProfileEntity>>

  @Query("SELECT * FROM supervisor_profiles WHERE user_id = :userId LIMIT 1")
  suspend fun findByUserId(userId: Long): SupervisorProfileEntity?

  @Upsert
  suspend fun upsert(profile: SupervisorProfileEntity)

  @Query("UPDATE supervisor_profiles SET position = :position, department = :department WHERE user_id = :userId")
  suspend fun updateProfileDetails(userId: Long, position: String, department: String)

  @Query(
    """
    UPDATE supervisor_profiles
    SET notify_pending_attendance = :pendingAttendance,
        notify_evaluation_reminders = :evaluationReminders,
        notify_coordinator_updates = :coordinatorUpdates
    WHERE user_id = :userId
    """
  )
  suspend fun updateNotificationPrefs(
    userId: Long,
    pendingAttendance: Boolean,
    evaluationReminders: Boolean,
    coordinatorUpdates: Boolean,
  )
}

@Dao
interface EstablishmentDao {
  @Query("SELECT * FROM establishments ORDER BY id ASC")
  fun observeAll(): Flow<List<EstablishmentEntity>>

  @Query("SELECT * FROM establishments WHERE id = :id LIMIT 1")
  suspend fun findById(id: Long): EstablishmentEntity?

  @Query("SELECT * FROM establishments WHERE LOWER(name) = LOWER(:name) LIMIT 1")
  suspend fun findByName(name: String): EstablishmentEntity?

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insert(establishment: EstablishmentEntity): Long

  @Query(
    """
    UPDATE establishments
    SET name = :name, address = :address, default_department = :defaultDepartment
    WHERE id = :id
    """
  )
  suspend fun updateDetails(id: Long, name: String, address: String, defaultDepartment: String)
}

@Dao
interface PlacementDao {
  @Query("SELECT * FROM placements")
  fun observeAll(): Flow<List<PlacementEntity>>

  @Query("SELECT * FROM placements WHERE student_user_id = :studentUserId LIMIT 1")
  suspend fun findByStudentId(studentUserId: Long): PlacementEntity?

  @Query("SELECT COUNT(*) FROM placements WHERE supervisor_user_id = :supervisorUserId")
  suspend fun countBySupervisor(supervisorUserId: Long): Int

  @Query("SELECT COUNT(*) FROM placements WHERE establishment_id = :establishmentId")
  suspend fun countByEstablishment(establishmentId: Long): Int

  @Upsert
  suspend fun upsert(placement: PlacementEntity)
}

@Dao
interface ActivityLogDao {
  @Query("SELECT * FROM activity_logs ORDER BY created_at DESC, id DESC LIMIT 1")
  fun observeLatest(): Flow<ActivityLogEntity?>

  @Query(
    """
    SELECT * FROM activity_logs
    WHERE related_student_user_id = :studentUserId
    ORDER BY created_at DESC, id DESC
    LIMIT 1
    """
  )
  fun observeLatestForStudent(studentUserId: Long): Flow<ActivityLogEntity?>

  @Query("SELECT * FROM activity_logs ORDER BY created_at DESC, id DESC LIMIT :limit")
  fun observeRecent(limit: Int = 25): Flow<List<ActivityLogEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(log: ActivityLogEntity): Long
}

@Dao
interface AttendanceRecordDao {
  @Query("SELECT * FROM attendance_records ORDER BY date_key DESC, updated_at DESC")
  fun observeAll(): Flow<List<AttendanceRecordEntity>>

  @Query(
    """
    SELECT * FROM attendance_records
    WHERE student_user_id = :studentUserId
    ORDER BY date_key DESC
    """
  )
  fun observeForStudent(studentUserId: Long): Flow<List<AttendanceRecordEntity>>

  @Query("SELECT * FROM attendance_records WHERE student_user_id = :studentUserId")
  suspend fun findForStudent(studentUserId: Long): List<AttendanceRecordEntity>

  @Query("SELECT * FROM attendance_records WHERE id = :recordId LIMIT 1")
  suspend fun findById(recordId: Long): AttendanceRecordEntity?

  @Query(
    """
    SELECT * FROM attendance_records
    WHERE student_user_id = :studentUserId AND date_key = :dateKey
    LIMIT 1
    """
  )
  suspend fun findByStudentAndDate(studentUserId: Long, dateKey: String): AttendanceRecordEntity?

  @Query("SELECT COUNT(*) FROM attendance_records")
  suspend fun countAll(): Int

  @Query("SELECT COUNT(*) FROM attendance_records WHERE student_user_id = :studentUserId")
  suspend fun countForStudent(studentUserId: Long): Int

  @Upsert
  suspend fun upsert(record: AttendanceRecordEntity): Long

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertAll(records: List<AttendanceRecordEntity>)

  @Query("UPDATE attendance_records SET task_log = :taskLog, updated_at = :updatedAt WHERE id = :recordId")
  suspend fun updateTaskLog(recordId: Long, taskLog: String?, updatedAt: Long)
}

@Dao
interface StudentNotificationDao {
  @Query(
    """
    SELECT * FROM student_notifications
    WHERE student_user_id = :studentUserId
    ORDER BY created_at DESC, id DESC
    """
  )
  fun observeForStudent(studentUserId: Long): Flow<List<StudentNotificationEntity>>

  @Query("SELECT COUNT(*) FROM student_notifications WHERE student_user_id = :studentUserId")
  suspend fun countForStudent(studentUserId: Long): Int

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertAll(notifications: List<StudentNotificationEntity>)

  @Query("UPDATE student_notifications SET is_read = 1 WHERE id = :notificationId")
  suspend fun markAsRead(notificationId: Long)

  @Query("UPDATE student_notifications SET is_read = 1 WHERE student_user_id = :studentUserId")
  suspend fun markAllAsReadForStudent(studentUserId: Long)
}

@Dao
interface InternEvaluationDao {
  @Query("SELECT * FROM intern_evaluations")
  fun observeAll(): Flow<List<InternEvaluationEntity>>

  @Query("SELECT * FROM intern_evaluations WHERE student_user_id = :studentUserId LIMIT 1")
  suspend fun findByStudentId(studentUserId: Long): InternEvaluationEntity?

  @Query("SELECT COUNT(*) FROM intern_evaluations")
  suspend fun countAll(): Int

  @Upsert
  suspend fun upsert(evaluation: InternEvaluationEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertAll(evaluations: List<InternEvaluationEntity>)
}

@Dao
interface CoordinatorSettingsDao {
  @Query("SELECT * FROM coordinator_settings WHERE id = 1 LIMIT 1")
  fun observe(): Flow<CoordinatorSettingsEntity?>

  @Query("SELECT * FROM coordinator_settings WHERE id = 1 LIMIT 1")
  suspend fun find(): CoordinatorSettingsEntity?

  @Upsert
  suspend fun upsert(settings: CoordinatorSettingsEntity)
}

