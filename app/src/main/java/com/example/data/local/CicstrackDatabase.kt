package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    UserEntity::class,
    StudentProfileEntity::class,
    EstablishmentEntity::class,
    SupervisorProfileEntity::class,
    PlacementEntity::class,
    ActivityLogEntity::class,
    AttendanceRecordEntity::class,
    StudentNotificationEntity::class,
    InternEvaluationEntity::class,
    CoordinatorSettingsEntity::class,
  ],
  version = 6,
  exportSchema = false,
)
abstract class CicstrackDatabase : RoomDatabase() {
  abstract fun userDao(): UserDao
  abstract fun studentProfileDao(): StudentProfileDao
  abstract fun supervisorProfileDao(): SupervisorProfileDao
  abstract fun establishmentDao(): EstablishmentDao
  abstract fun placementDao(): PlacementDao
  abstract fun activityLogDao(): ActivityLogDao
  abstract fun attendanceRecordDao(): AttendanceRecordDao
  abstract fun studentNotificationDao(): StudentNotificationDao
  abstract fun internEvaluationDao(): InternEvaluationDao
  abstract fun coordinatorSettingsDao(): CoordinatorSettingsDao

  companion object {
    @Volatile
    private var INSTANCE: CicstrackDatabase? = null

    private val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `attendance_records` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `student_user_id` INTEGER NOT NULL,
            `date_key` TEXT NOT NULL,
            `year_month` TEXT NOT NULL,
            `time_in_millis` INTEGER,
            `time_out_millis` INTEGER,
            `credited_minutes` INTEGER NOT NULL,
            `status` TEXT NOT NULL,
            `verification_mode` TEXT NOT NULL,
            `latitude` REAL,
            `longitude` REAL,
            `location_label` TEXT NOT NULL,
            `note` TEXT,
            `updated_at` INTEGER NOT NULL,
            FOREIGN KEY(`student_user_id`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          CREATE UNIQUE INDEX IF NOT EXISTS `index_attendance_records_student_user_id_date_key`
          ON `attendance_records` (`student_user_id`, `date_key`)
          """.trimIndent()
        )
        db.execSQL(
          """
          CREATE INDEX IF NOT EXISTS `index_attendance_records_student_user_id_year_month`
          ON `attendance_records` (`student_user_id`, `year_month`)
          """.trimIndent()
        )
      }
    }

    private val MIGRATION_2_3 = object : Migration(2, 3) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `attendance_records` ADD COLUMN `supervisor_note` TEXT")
        db.execSQL("ALTER TABLE `attendance_records` ADD COLUMN `reviewed_by_user_id` INTEGER")
        db.execSQL("ALTER TABLE `attendance_records` ADD COLUMN `reviewed_at` INTEGER")
      }
    }

    private val MIGRATION_3_4 = object : Migration(3, 4) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `student_profiles` ADD COLUMN `contact_phone` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `attendance_records` ADD COLUMN `task_log` TEXT")
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `student_notifications` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `student_user_id` INTEGER NOT NULL,
            `title` TEXT NOT NULL,
            `body` TEXT NOT NULL,
            `timestamp_label` TEXT NOT NULL,
            `section_group` TEXT NOT NULL,
            `target_route` TEXT NOT NULL,
            `is_read` INTEGER NOT NULL,
            `created_at` INTEGER NOT NULL,
            FOREIGN KEY(`student_user_id`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          CREATE INDEX IF NOT EXISTS `index_student_notifications_student_user_id`
          ON `student_notifications` (`student_user_id`)
          """.trimIndent()
        )
      }
    }

    private val MIGRATION_4_5 = object : Migration(4, 5) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `supervisor_profiles` ADD COLUMN `notify_pending_attendance` INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE `supervisor_profiles` ADD COLUMN `notify_evaluation_reminders` INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE `supervisor_profiles` ADD COLUMN `notify_coordinator_updates` INTEGER NOT NULL DEFAULT 1")
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `intern_evaluations` (
            `student_user_id` INTEGER NOT NULL,
            `supervisor_user_id` INTEGER,
            `overall_rating` INTEGER NOT NULL,
            `communication_rating` TEXT NOT NULL,
            `technical_rating` TEXT NOT NULL,
            `professionalism_rating` TEXT NOT NULL,
            `feedback` TEXT NOT NULL,
            `is_draft` INTEGER NOT NULL,
            `submitted_at` INTEGER,
            `updated_at` INTEGER NOT NULL,
            PRIMARY KEY(`student_user_id`),
            FOREIGN KEY(`student_user_id`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
            FOREIGN KEY(`supervisor_user_id`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          CREATE INDEX IF NOT EXISTS `index_intern_evaluations_supervisor_user_id`
          ON `intern_evaluations` (`supervisor_user_id`)
          """.trimIndent()
        )
      }
    }

    private val MIGRATION_5_6 = object : Migration(5, 6) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `coordinator_settings` (
            `id` INTEGER NOT NULL,
            `department` TEXT NOT NULL,
            `academic_term` TEXT NOT NULL,
            `program_scope` TEXT NOT NULL,
            `default_required_hours` INTEGER NOT NULL,
            `notify_account_placement` INTEGER NOT NULL,
            `notify_pending_evaluations` INTEGER NOT NULL,
            `notify_weekly_digest` INTEGER NOT NULL,
            PRIMARY KEY(`id`)
          )
          """.trimIndent()
        )
      }
    }

    fun getInstance(context: Context): CicstrackDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          CicstrackDatabase::class.java,
          "cicstrack_local.db",
        )
          .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
