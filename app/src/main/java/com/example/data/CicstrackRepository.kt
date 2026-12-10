package com.example.data

import androidx.room.withTransaction
import com.example.data.local.AccountStatuses
import com.example.data.local.ActivityLogEntity
import com.example.data.local.AttendanceRecordEntity
import com.example.data.local.AttendanceStatuses
import com.example.data.local.CicstrackDatabase
import com.example.data.local.CoordinatorSettingsEntity
import com.example.data.local.EstablishmentEntity
import com.example.data.local.InternEvaluationEntity
import com.example.data.local.NotificationSections
import com.example.data.local.NotificationTargets
import com.example.data.local.PasswordSecurity
import com.example.data.local.PlacementEntity
import com.example.data.local.StudentNotificationEntity
import com.example.data.local.StudentProfileEntity
import com.example.data.local.SupervisorProfileEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRoles
import com.example.data.local.VerificationModes
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Single source of truth for CICSTrack local Room persistence, authentication,
 * account provisioning, password updates, and reactive OJT Coordinator queries.
 */
class CicstrackRepository(
  private val database: CicstrackDatabase,
) {
  private val userDao = database.userDao()
  private val studentProfileDao = database.studentProfileDao()
  private val supervisorProfileDao = database.supervisorProfileDao()
  private val establishmentDao = database.establishmentDao()
  private val placementDao = database.placementDao()
  private val activityLogDao = database.activityLogDao()
  private val attendanceRecordDao = database.attendanceRecordDao()
  private val studentNotificationDao = database.studentNotificationDao()
  private val internEvaluationDao = database.internEvaluationDao()
  private val coordinatorSettingsDao = database.coordinatorSettingsDao()

  private val seedMutex = Mutex()
  @Volatile
  private var isSeedChecked = false

  suspend fun ensureSeeded() {
    if (isSeedChecked) return
    seedMutex.withLock {
      if (isSeedChecked) return
      withContext(Dispatchers.IO) {
        if (userDao.countUsers() == 0) {
          seedInitialData()
        }
        if (attendanceRecordDao.countAll() == 0) {
          seedSampleAttendanceHistory()
        }
        seedCompanionInternAttendanceIfMissing()
        seedInitialEvaluationsIfMissing()
        seedCoordinatorSettingsIfMissing()
        isSeedChecked = true
      }
    }
  }

  private suspend fun seedCoordinatorSettingsIfMissing() {
    if (coordinatorSettingsDao.find() == null) {
      coordinatorSettingsDao.upsert(CoordinatorSettingsEntity())
    }
  }

  /**
   * Seeds realistic completed past attendance records for the default demo student (202435917)
   * across the previous month and earlier weekdays of the current month, leaving today open so
   * students can immediately test live Time In -> Time Out -> Pending Supervisor Review.
   */
  private suspend fun seedSampleAttendanceHistory() {
    val demoStudent = userDao.findByStudentId("202435917") ?: return
    val placement = placementDao.findByStudentId(demoStudent.id)
    val establishmentName = placement?.let { establishmentDao.findById(it.establishmentId)?.name }
      ?: "Tech Solutions Inc."

    val records = mutableListOf<AttendanceRecordEntity>()
    val today = Calendar.getInstance().apply {
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }

    val sampleTasks = listOf(
      "Assisted IT helpdesk tickets and documented network patch logs",
      "Built form validation screens and reviewed UI accessibility checks",
      "Updated internal inventory module and tested REST API responses",
      "Configured workstation security updates and prepared sprint notes",
      "Paired with lead developer on bug triage and QA regression checks",
      "Documented database migration scripts and attended daily stand-up",
    )

    // Previous month: pick up to 10 weekdays (9 Present + 1 Absent) for realistic History tab data.
    val prevMonthCal = (today.clone() as Calendar).apply {
      add(Calendar.MONTH, -1)
      set(Calendar.DAY_OF_MONTH, 1)
    }
    val prevMonthMaxDay = prevMonthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    var prevSeeded = 0
    for (day in prevMonthMaxDay downTo 1) {
      if (prevSeeded >= 10) break
      prevMonthCal.set(Calendar.DAY_OF_MONTH, day)
      val dow = prevMonthCal.get(Calendar.DAY_OF_WEEK)
      if (dow == Calendar.SATURDAY || dow == Calendar.SUNDAY) continue

      val dateKey = AttendanceDateUtils.formatDateKey(prevMonthCal)
      val ymKey = AttendanceDateUtils.formatYearMonthKey(prevMonthCal)
      val isAbsentDay = prevSeeded == 4
      if (isAbsentDay) {
        records.add(
          AttendanceRecordEntity(
            studentUserId = demoStudent.id,
            dateKey = dateKey,
            yearMonth = ymKey,
            timeInMillis = null,
            timeOutMillis = null,
            creditedMinutes = 0,
            status = AttendanceStatuses.ABSENT,
            verificationMode = VerificationModes.GPS_VERIFIED,
            locationLabel = establishmentName,
            note = "Excused academic seminar",
          )
        )
      } else {
        val inMinute = (prevSeeded * 3) % 12
        val outMinute = (prevSeeded * 2) % 10
        val inMillis = AttendanceDateUtils.buildMillisOnDate(dateKey, 8, inMinute)
        val outMillis = AttendanceDateUtils.buildMillisOnDate(dateKey, 17, outMinute)
        records.add(
          AttendanceRecordEntity(
            studentUserId = demoStudent.id,
            dateKey = dateKey,
            yearMonth = ymKey,
            timeInMillis = inMillis,
            timeOutMillis = outMillis,
            creditedMinutes = 480,
            status = AttendanceStatuses.PRESENT,
            verificationMode = VerificationModes.GPS_VERIFIED,
            latitude = 8.2280,
            longitude = 124.2452,
            locationLabel = establishmentName,
            note = "Verified on site",
            taskLog = sampleTasks[prevSeeded % sampleTasks.size],
          )
        )
      }
      prevSeeded++
    }

    // Current month: up to 6 earlier weekdays before today (5 Present + 1 Pending) so today stays ready for check-in.
    val currentDayOfMonth = today.get(Calendar.DAY_OF_MONTH)
    val currMonthCal = (today.clone() as Calendar)
    var currSeeded = 0
    for (day in (currentDayOfMonth - 1) downTo 1) {
      if (currSeeded >= 6) break
      currMonthCal.set(Calendar.DAY_OF_MONTH, day)
      val dow = currMonthCal.get(Calendar.DAY_OF_WEEK)
      if (dow == Calendar.SATURDAY || dow == Calendar.SUNDAY) continue

      val dateKey = AttendanceDateUtils.formatDateKey(currMonthCal)
      val ymKey = AttendanceDateUtils.formatYearMonthKey(currMonthCal)
      val isPendingDay = currSeeded == 0
      val inMinute = (currSeeded * 4) % 10
      val outMinute = (currSeeded * 3) % 8
      val inMillis = AttendanceDateUtils.buildMillisOnDate(dateKey, 8, inMinute)
      val outMillis = AttendanceDateUtils.buildMillisOnDate(dateKey, 17, outMinute)
      records.add(
        AttendanceRecordEntity(
          studentUserId = demoStudent.id,
          dateKey = dateKey,
          yearMonth = ymKey,
          timeInMillis = inMillis,
          timeOutMillis = outMillis,
          creditedMinutes = 480,
          status = if (isPendingDay) AttendanceStatuses.PENDING else AttendanceStatuses.PRESENT,
          verificationMode = VerificationModes.GPS_VERIFIED,
          latitude = 8.2280,
          longitude = 124.2452,
          locationLabel = establishmentName,
          note = if (isPendingDay) "Submitted for supervisor verification" else "Verified by site supervisor",
          taskLog = sampleTasks[(currSeeded + 2) % sampleTasks.size],
        )
      )
      currSeeded++
    }

    if (records.isNotEmpty()) {
      attendanceRecordDao.insertAll(records)
    }
  }

  /**
   * Ensures co-placed intern Angelica Reyes (22-12346 at Tech Solutions Inc.) also has realistic
   * attendance logs (1 recent pending weekday + 2 approved weekdays) so Site Supervisor
   * Engr. Maria Santos immediately sees a multi-intern queue even on upgraded v2->v3 installs.
   */
  private suspend fun seedCompanionInternAttendanceIfMissing() {
    val angelica = userDao.findByStudentId("22-12346") ?: return
    if (attendanceRecordDao.countForStudent(angelica.id) > 0) return

    val placement = placementDao.findByStudentId(angelica.id)
    val establishmentName = placement?.let { establishmentDao.findById(it.establishmentId)?.name }
      ?: "Tech Solutions Inc."

    val today = Calendar.getInstance().apply {
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    val cursor = (today.clone() as Calendar)
    val records = mutableListOf<AttendanceRecordEntity>()
    var seeded = 0
    var guardDays = 0
    while (seeded < 3 && guardDays < 21) {
      cursor.add(Calendar.DAY_OF_MONTH, -1)
      guardDays++
      val dow = cursor.get(Calendar.DAY_OF_WEEK)
      if (dow == Calendar.SATURDAY || dow == Calendar.SUNDAY) continue

      val dateKey = AttendanceDateUtils.formatDateKey(cursor)
      val ymKey = AttendanceDateUtils.formatYearMonthKey(cursor)
      val isPending = seeded == 0
      val inMillis = AttendanceDateUtils.buildMillisOnDate(dateKey, 8, 4 + seeded * 3)
      val outMillis = AttendanceDateUtils.buildMillisOnDate(dateKey, 17, 2 + seeded * 2)
      val companionTasks = listOf(
        "Prepared sprint test cases, reviewed API schemas, and updated endpoint documentation",
        "Assisted QA team with regression testing and verified form error states",
        "Refactored dashboard data loaders and documented deployment checklist",
      )
      records.add(
        AttendanceRecordEntity(
          studentUserId = angelica.id,
          dateKey = dateKey,
          yearMonth = ymKey,
          timeInMillis = inMillis,
          timeOutMillis = outMillis,
          creditedMinutes = 480,
          status = if (isPending) AttendanceStatuses.PENDING else AttendanceStatuses.PRESENT,
          verificationMode = VerificationModes.GPS_VERIFIED,
          latitude = 8.2281,
          longitude = 124.2450,
          locationLabel = establishmentName,
          note = if (isPending) "Prepared sprint test cases and API docs" else "Verified by site supervisor",
          taskLog = companionTasks[seeded % companionTasks.size],
        )
      )
      seeded++
    }

    if (records.isNotEmpty()) {
      attendanceRecordDao.insertAll(records)
    }
  }

  private suspend fun seedInitialEvaluationsIfMissing() {
    if (internEvaluationDao.countAll() > 0) return

    val now = System.currentTimeMillis()
    val maria = userDao.findByEmail("supervisor@gmail.com")
    val roberto = userDao.findByEmail("roberto.cruz@mindanaocloud.ph")
    val juan = userDao.findByStudentId("202435917")
    val angelica = userDao.findByStudentId("22-12346")
    val paolo = userDao.findByStudentId("22-12348")

    val initialEvaluations = buildList {
      if (juan != null) {
        add(
          InternEvaluationEntity(
            studentUserId = juan.id,
            supervisorUserId = maria?.id,
            overallRating = 5,
            communicationRating = "Strong",
            technicalRating = "Proficient",
            professionalismRating = "Consistent",
            feedback = "Juan consistently meets deadlines and takes initiative on IT support and development tasks. Keep building confidence when presenting technical work.",
            isDraft = false,
            submittedAt = now - 86_400_000L * 2,
            updatedAt = now - 86_400_000L * 2,
          )
        )
      }
      if (angelica != null) {
        add(
          InternEvaluationEntity(
            studentUserId = angelica.id,
            supervisorUserId = maria?.id,
            overallRating = 5,
            communicationRating = "Outstanding",
            technicalRating = "Advanced",
            professionalismRating = "Exemplary",
            feedback = "Angelica writes clean test documentation and communicates clearly during daily stand-ups. Strong analytical mindset.",
            isDraft = false,
            submittedAt = now - 86_400_000L * 3,
            updatedAt = now - 86_400_000L * 3,
          )
        )
      }
      if (paolo != null) {
        add(
          InternEvaluationEntity(
            studentUserId = paolo.id,
            supervisorUserId = roberto?.id,
            overallRating = 4,
            communicationRating = "Strong",
            technicalRating = "Proficient",
            professionalismRating = "Consistent",
            feedback = "Paolo collaborates smoothly with the engineering team and delivers reliable pull requests on schedule.",
            isDraft = false,
            submittedAt = now - 86_400_000L * 4,
            updatedAt = now - 86_400_000L * 4,
          )
        )
      }
    }

    if (initialEvaluations.isNotEmpty()) {
      internEvaluationDao.insertAll(initialEvaluations)
    }
  }

  private suspend fun seedInitialData() {
    database.withTransaction {
      val now = System.currentTimeMillis()

      // 1. Partner Host Training Establishments
      val techSolutionsId = establishmentDao.insert(
        EstablishmentEntity(
          name = "Tech Solutions Inc.",
          address = "123 Business Avenue, Iligan City",
          defaultDepartment = "IT & Development",
        )
      )
      val mindanaoCloudId = establishmentDao.insert(
        EstablishmentEntity(
          name = "Mindanao Cloud Systems",
          address = "48 Quezon Avenue, Iligan City",
          defaultDepartment = "Engineering",
        )
      )
      val iliganDigitalId = establishmentDao.insert(
        EstablishmentEntity(
          name = "Iligan Digital Labs",
          address = "210 Roxas Street, Iligan City",
          defaultDepartment = "Operations",
        )
      )

      // 2. OJT Coordinator account (coordinator@gmail.com / coordinator123)
      insertUser(
        role = UserRoles.COORDINATOR,
        fullName = "Prof. Ana Flores",
        email = "coordinator@gmail.com",
        studentId = null,
        rawPassword = "coordinator123",
        status = AccountStatuses.ACTIVE,
        createdAt = now - 60_000L,
      )

      // 3. Site Supervisors (default demo login: supervisor@gmail.com / supervisor123)
      val mariaId = insertUser(
        role = UserRoles.SUPERVISOR,
        fullName = "Engr. Maria Santos",
        email = "supervisor@gmail.com",
        studentId = null,
        rawPassword = "supervisor123",
        status = AccountStatuses.ACTIVE,
        createdAt = now - 55_000L,
      )
      supervisorProfileDao.upsert(
        SupervisorProfileEntity(
          userId = mariaId,
          establishmentId = techSolutionsId,
          department = "IT & Development",
          position = "Team lead",
        )
      )

      val robertoId = insertUser(
        role = UserRoles.SUPERVISOR,
        fullName = "Engr. Roberto Cruz",
        email = "roberto.cruz@mindanaocloud.ph",
        studentId = null,
        rawPassword = "supervisor123",
        status = AccountStatuses.ACTIVE,
        createdAt = now - 50_000L,
      )
      supervisorProfileDao.upsert(
        SupervisorProfileEntity(
          userId = robertoId,
          establishmentId = mindanaoCloudId,
          department = "Engineering",
          position = "Engineering Lead",
        )
      )

      val carlaId = insertUser(
        role = UserRoles.SUPERVISOR,
        fullName = "Ms. Carla Bautista",
        email = "carla.bautista@iligandigital.ph",
        studentId = null,
        rawPassword = "supervisor123",
        status = AccountStatuses.INVITED,
        createdAt = now - 45_000L,
      )
      supervisorProfileDao.upsert(
        SupervisorProfileEntity(
          userId = carlaId,
          establishmentId = iliganDigitalId,
          department = "Operations",
          position = "OJT Mentor",
        )
      )

      // 4. Student Interns (default demo login: 202435917 / student123)
      val juanId = insertUser(
        role = UserRoles.STUDENT,
        fullName = "Juan Dela Cruz",
        email = "juan.delacruz@msu.edu.ph",
        studentId = "202435917",
        rawPassword = "student123",
        status = AccountStatuses.ACTIVE,
        createdAt = now - 40_000L,
      )
      studentProfileDao.upsert(
        StudentProfileEntity(
          userId = juanId,
          program = "BS Information Technology",
          section = "4A",
          completedHours = 120,
          requiredHours = 480,
          attendanceRate = 96,
          evaluationScore = 4.7f,
          evaluationCompleted = true,
          latestAttendanceTitle = "Attendance · Nov 23",
          latestAttendanceStatus = "8 hours · Pending supervisor review",
          contactPhone = "+63 917 482 3109",
        )
      )
      placementDao.upsert(
        PlacementEntity(
          studentUserId = juanId,
          establishmentId = techSolutionsId,
          supervisorUserId = mariaId,
          startDate = "Nov 2, 2026",
          endDate = "Jan 29, 2027",
          assignedAt = now - 39_000L,
        )
      )

      val angelicaId = insertUser(
        role = UserRoles.STUDENT,
        fullName = "Angelica Reyes",
        email = "angelica.reyes@msu.edu.ph",
        studentId = "22-12346",
        rawPassword = "student123",
        status = AccountStatuses.ACTIVE,
        createdAt = now - 35_000L,
      )
      studentProfileDao.upsert(
        StudentProfileEntity(
          userId = angelicaId,
          program = "BS Computer Science",
          section = "4A",
          completedHours = 240,
          requiredHours = 480,
          attendanceRate = 98,
          evaluationScore = 4.8f,
          evaluationCompleted = true,
          latestAttendanceTitle = "Attendance · Nov 23",
          latestAttendanceStatus = "8 hours · Verified by Engr. Maria Santos",
        )
      )
      placementDao.upsert(
        PlacementEntity(
          studentUserId = angelicaId,
          establishmentId = techSolutionsId,
          supervisorUserId = mariaId,
          startDate = "Nov 2, 2026",
          endDate = "Jan 29, 2027",
          assignedAt = now - 34_000L,
        )
      )

      val markId = insertUser(
        role = UserRoles.STUDENT,
        fullName = "Mark Villanueva",
        email = "mark.villanueva@msu.edu.ph",
        studentId = "22-12347",
        rawPassword = "student123",
        status = AccountStatuses.INVITED,
        createdAt = now - 30_000L,
      )
      studentProfileDao.upsert(
        StudentProfileEntity(
          userId = markId,
          program = "BS Information Technology",
          section = "4B",
          completedHours = 0,
          requiredHours = 480,
          attendanceRate = 0,
          evaluationScore = 0f,
          evaluationCompleted = false,
          latestAttendanceTitle = "Placement pending",
          latestAttendanceStatus = "Awaiting establishment assignment",
        )
      )

      val paoloId = insertUser(
        role = UserRoles.STUDENT,
        fullName = "Paolo Mendoza",
        email = "paolo.mendoza@msu.edu.ph",
        studentId = "22-12348",
        rawPassword = "student123",
        status = AccountStatuses.ACTIVE,
        createdAt = now - 25_000L,
      )
      studentProfileDao.upsert(
        StudentProfileEntity(
          userId = paoloId,
          program = "BS Computer Science",
          section = "4B",
          completedHours = 180,
          requiredHours = 480,
          attendanceRate = 94,
          evaluationScore = 4.5f,
          evaluationCompleted = true,
          latestAttendanceTitle = "Attendance · Nov 22",
          latestAttendanceStatus = "8 hours · Verified by Engr. Roberto Cruz",
        )
      )
      placementDao.upsert(
        PlacementEntity(
          studentUserId = paoloId,
          establishmentId = mindanaoCloudId,
          supervisorUserId = robertoId,
          startDate = "Nov 9, 2026",
          endDate = "Feb 5, 2027",
          assignedAt = now - 24_000L,
        )
      )

      val katrinaId = insertUser(
        role = UserRoles.STUDENT,
        fullName = "Katrina Lim",
        email = "katrina.lim@msu.edu.ph",
        studentId = "22-12349",
        rawPassword = "student123",
        status = AccountStatuses.ACTIVE,
        createdAt = now - 20_000L,
      )
      studentProfileDao.upsert(
        StudentProfileEntity(
          userId = katrinaId,
          program = "BS Information Systems",
          section = "4A",
          completedHours = 96,
          requiredHours = 480,
          attendanceRate = 95,
          evaluationScore = 4.4f,
          evaluationCompleted = false,
          latestAttendanceTitle = "Attendance · Nov 23",
          latestAttendanceStatus = "8 hours · Pending supervisor review",
        )
      )
      placementDao.upsert(
        PlacementEntity(
          studentUserId = katrinaId,
          establishmentId = iliganDigitalId,
          supervisorUserId = carlaId,
          startDate = "Nov 9, 2026",
          endDate = "Feb 5, 2027",
          assignedAt = now - 19_000L,
        )
      )

      val danielId = insertUser(
        role = UserRoles.STUDENT,
        fullName = "Daniel Aquino",
        email = "daniel.aquino@msu.edu.ph",
        studentId = "22-12350",
        rawPassword = "student123",
        status = AccountStatuses.INVITED,
        createdAt = now - 15_000L,
      )
      studentProfileDao.upsert(
        StudentProfileEntity(
          userId = danielId,
          program = "BS Information Technology",
          section = "4C",
          completedHours = 0,
          requiredHours = 480,
          attendanceRate = 0,
          evaluationScore = 0f,
          evaluationCompleted = false,
          latestAttendanceTitle = "Placement pending",
          latestAttendanceStatus = "Awaiting establishment assignment",
        )
      )

      activityLogDao.insert(
        ActivityLogEntity(
          message = "Maria submitted Juan’s attendance for Nov 23.",
          relatedStudentUserId = juanId,
          createdAt = now - 5_000L,
        )
      )
    }
  }

  private suspend fun insertUser(
    role: String,
    fullName: String,
    email: String,
    studentId: String?,
    rawPassword: String,
    status: String,
    createdAt: Long = System.currentTimeMillis(),
  ): Long {
    val salt = PasswordSecurity.generateSalt()
    val hash = PasswordSecurity.hashPassword(rawPassword, salt)
    return userDao.insert(
      UserEntity(
        role = role,
        fullName = fullName,
        email = email.trim().lowercase(),
        studentId = studentId?.trim()?.ifBlank { null },
        passwordHash = hash,
        passwordSalt = salt,
        accountStatus = status,
        createdAt = createdAt,
      )
    )
  }

  suspend fun authenticate(identifier: String, password: String): AuthResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val trimmedId = identifier.trim()
    if (trimmedId.isEmpty() || password.isEmpty()) {
      return@withContext AuthResult.Error("Please enter your Student ID or email and password.")
    }

    val user = userDao.findByEmailOrStudentId(trimmedId)
      ?: return@withContext AuthResult.Error("Invalid credentials. Check your Student ID/email and password.")

    val matches = PasswordSecurity.verifyPassword(password, user.passwordSalt, user.passwordHash)
    if (!matches) {
      return@withContext AuthResult.Error("Invalid credentials. Check your Student ID/email and password.")
    }

    // Activate invited accounts on their first successful login.
    if (user.accountStatus == AccountStatuses.INVITED) {
      userDao.updateStatus(user.id, AccountStatuses.ACTIVE)
    }

    val authenticated = loadAuthenticatedUser(user.id)
      ?: return@withContext AuthResult.Error("Unable to load account profile.")

    AuthResult.Success(authenticated)
  }

  suspend fun loadAuthenticatedUser(userId: Long): AuthenticatedUser? = withContext(Dispatchers.IO) {
    val user = userDao.findById(userId) ?: return@withContext null
    when (user.role) {
      UserRoles.STUDENT -> {
        val profile = studentProfileDao.findByUserId(user.id)
        val placement = placementDao.findByStudentId(user.id)
        val establishment = placement?.let { establishmentDao.findById(it.establishmentId) }
        AuthenticatedUser(
          userId = user.id,
          role = user.role,
          fullName = user.fullName,
          email = user.email,
          studentId = user.studentId,
          accountStatus = user.accountStatus,
          program = profile?.program ?: "BS Information Technology",
          section = profile?.section ?: "4A",
          completedHours = profile?.completedHours ?: 0,
          requiredHours = profile?.requiredHours ?: 480,
          establishmentName = establishment?.name,
          establishmentAddress = establishment?.address,
          department = establishment?.defaultDepartment,
          contactPhone = profile?.contactPhone.orEmpty(),
        )
      }

      UserRoles.SUPERVISOR -> {
        val profile = supervisorProfileDao.findByUserId(user.id)
        val establishment = profile?.let { establishmentDao.findById(it.establishmentId) }
        val internCount = if (profile != null && profile.establishmentId != 0L) {
          placementDao.countByEstablishment(profile.establishmentId)
        } else {
          placementDao.countBySupervisor(user.id)
        }
        AuthenticatedUser(
          userId = user.id,
          role = user.role,
          fullName = user.fullName,
          email = user.email,
          accountStatus = user.accountStatus,
          establishmentName = establishment?.name ?: "Partner Establishment",
          establishmentAddress = establishment?.address ?: "Iligan City",
          department = profile?.department ?: "IT & Development",
          position = profile?.position ?: "Site Supervisor",
          assignedInternCount = internCount,
        )
      }

      else -> {
        val settings = coordinatorSettingsDao.find()
        AuthenticatedUser(
          userId = user.id,
          role = user.role,
          fullName = user.fullName,
          email = user.email,
          accountStatus = user.accountStatus,
          department = settings?.department ?: "CICS · MSU Main Campus",
        )
      }
    }
  }

  suspend fun createStudentAccount(
    fullName: String,
    email: String,
    studentId: String,
    program: String,
    section: String,
  ): AccountActionResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val cleanName = fullName.trim()
    val cleanEmail = email.trim().lowercase()
    val cleanStudentId = studentId.trim()
    val normalizedProgram = normalizeProgramName(program.trim())
    val cleanSection = section.trim().ifBlank { "4A" }

    if (cleanName.isBlank() || cleanEmail.isBlank() || cleanStudentId.isBlank()) {
      return@withContext AccountActionResult.Error("Please fill in full name, email address, and Student ID.")
    }
    if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
      return@withContext AccountActionResult.Error("Please enter a valid email address.")
    }
    if (userDao.findByEmail(cleanEmail) != null) {
      return@withContext AccountActionResult.Error("An account with email $cleanEmail already exists.")
    }
    if (userDao.findByStudentId(cleanStudentId) != null) {
      return@withContext AccountActionResult.Error("Student ID $cleanStudentId is already registered.")
    }

    val tempPassword = PasswordSecurity.generateTemporaryPassword()
    database.withTransaction {
      val newUserId = insertUser(
        role = UserRoles.STUDENT,
        fullName = cleanName,
        email = cleanEmail,
        studentId = cleanStudentId,
        rawPassword = tempPassword,
        status = AccountStatuses.INVITED,
      )
      val defaultRequiredHours = coordinatorSettingsDao.find()?.defaultRequiredHours ?: 480
      studentProfileDao.upsert(
        StudentProfileEntity(
          userId = newUserId,
          program = normalizedProgram,
          section = cleanSection,
          completedHours = 0,
          requiredHours = defaultRequiredHours,
          attendanceRate = 0,
          evaluationScore = 0f,
          evaluationCompleted = false,
          latestAttendanceTitle = "Account invited",
          latestAttendanceStatus = "Awaiting first sign-in and placement",
        )
      )
      activityLogDao.insert(
        ActivityLogEntity(
          message = "Created student account for $cleanName ($cleanStudentId).",
          relatedStudentUserId = newUserId,
        )
      )
    }

    AccountActionResult.Success(
      IssuedCredentials(
        fullName = cleanName,
        roleLabel = "Student Intern",
        loginIdentifier = cleanStudentId,
        email = cleanEmail,
        temporaryPassword = tempPassword,
        isPasswordReset = false,
      )
    )
  }

  suspend fun createSupervisorAccount(
    fullName: String,
    email: String,
    establishmentName: String,
    department: String,
    position: String,
  ): AccountActionResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val cleanName = fullName.trim()
    val cleanEmail = email.trim().lowercase()
    val cleanHte = establishmentName.trim()
    val cleanDept = department.trim().ifBlank { "IT & Development" }
    val cleanPosition = position.trim().ifBlank { "Site Supervisor" }

    if (cleanName.isBlank() || cleanEmail.isBlank() || cleanHte.isBlank()) {
      return@withContext AccountActionResult.Error("Please fill in full name, email address, and establishment.")
    }
    if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
      return@withContext AccountActionResult.Error("Please enter a valid email address.")
    }
    if (userDao.findByEmail(cleanEmail) != null) {
      return@withContext AccountActionResult.Error("An account with email $cleanEmail already exists.")
    }

    val tempPassword = PasswordSecurity.generateTemporaryPassword()
    database.withTransaction {
      val existingHte = establishmentDao.findByName(cleanHte)
      val hteId = existingHte?.id ?: establishmentDao.insert(
        EstablishmentEntity(
          name = cleanHte,
          address = "Iligan City",
          defaultDepartment = cleanDept,
        )
      )

      val newUserId = insertUser(
        role = UserRoles.SUPERVISOR,
        fullName = cleanName,
        email = cleanEmail,
        studentId = null,
        rawPassword = tempPassword,
        status = AccountStatuses.INVITED,
      )
      supervisorProfileDao.upsert(
        SupervisorProfileEntity(
          userId = newUserId,
          establishmentId = hteId,
          department = cleanDept,
          position = cleanPosition,
        )
      )
      activityLogDao.insert(
        ActivityLogEntity(
          message = "Created supervisor account for $cleanName at $cleanHte.",
        )
      )
    }

    AccountActionResult.Success(
      IssuedCredentials(
        fullName = cleanName,
        roleLabel = "Site Supervisor",
        loginIdentifier = cleanEmail,
        email = cleanEmail,
        temporaryPassword = tempPassword,
        isPasswordReset = false,
      )
    )
  }

  suspend fun changePassword(
    userId: Long,
    currentPassword: String,
    newPassword: String,
    confirmPassword: String,
  ): PasswordChangeResult = withContext(Dispatchers.IO) {
    val user = userDao.findById(userId)
      ?: return@withContext PasswordChangeResult.Error("Account not found.")

    if (currentPassword.isBlank() || newPassword.isBlank() || confirmPassword.isBlank()) {
      return@withContext PasswordChangeResult.Error("Please complete all password fields.")
    }
    if (!PasswordSecurity.verifyPassword(currentPassword, user.passwordSalt, user.passwordHash)) {
      return@withContext PasswordChangeResult.Error("Current password is incorrect.")
    }
    if (newPassword.length < 6) {
      return@withContext PasswordChangeResult.Error("New password must be at least 6 characters.")
    }
    if (newPassword != confirmPassword) {
      return@withContext PasswordChangeResult.Error("New password and confirmation do not match.")
    }
    if (newPassword == currentPassword) {
      return@withContext PasswordChangeResult.Error("Choose a new password different from your current one.")
    }

    val newSalt = PasswordSecurity.generateSalt()
    val newHash = PasswordSecurity.hashPassword(newPassword, newSalt)
    database.withTransaction {
      userDao.updatePassword(userId = user.id, hash = newHash, salt = newSalt)
      if (user.accountStatus == AccountStatuses.INVITED) {
        userDao.updateStatus(user.id, AccountStatuses.ACTIVE)
      }
    }
    PasswordChangeResult.Success
  }

  suspend fun resetTemporaryPassword(userId: Long): AccountActionResult = withContext(Dispatchers.IO) {
    val user = userDao.findById(userId)
      ?: return@withContext AccountActionResult.Error("Account not found.")

    val tempPassword = PasswordSecurity.generateTemporaryPassword()
    val newSalt = PasswordSecurity.generateSalt()
    val newHash = PasswordSecurity.hashPassword(tempPassword, newSalt)
    database.withTransaction {
      userDao.updatePassword(user.id, newHash, newSalt)
      activityLogDao.insert(
        ActivityLogEntity(
          message = "Issued a new temporary password for ${user.fullName}.",
          relatedStudentUserId = if (user.role == UserRoles.STUDENT) user.id else null,
        )
      )
    }

    AccountActionResult.Success(
      IssuedCredentials(
        fullName = user.fullName,
        roleLabel = when (user.role) {
          UserRoles.SUPERVISOR -> "Site Supervisor"
          UserRoles.STUDENT -> "Student Intern"
          else -> "OJT Coordinator"
        },
        loginIdentifier = user.studentId ?: user.email,
        email = user.email,
        temporaryPassword = tempPassword,
        isPasswordReset = true,
      )
    )
  }

  suspend fun deleteAccount(userId: Long): Boolean = withContext(Dispatchers.IO) {
    val user = userDao.findById(userId) ?: return@withContext false
    if (user.role == UserRoles.COORDINATOR) return@withContext false
    database.withTransaction {
      userDao.deleteById(userId)
      activityLogDao.insert(
        ActivityLogEntity(
          message = "Removed ${user.fullName} from CICSTrack accounts.",
        )
      )
    }
    true
  }

  suspend fun assignPlacement(
    studentUserId: Long,
    establishmentId: Long,
    supervisorUserId: Long?,
    startDate: String,
    endDate: String,
    requiredHours: Int? = null,
  ): PlacementAssignResult = withContext(Dispatchers.IO) {
    val student = userDao.findById(studentUserId)
      ?: return@withContext PlacementAssignResult.Error("Please select a valid student.")
    val establishment = establishmentDao.findById(establishmentId)
      ?: return@withContext PlacementAssignResult.Error("Please select a valid training establishment.")
    val supervisor = supervisorUserId?.let { userDao.findById(it) }
    val cleanStart = startDate.trim().ifBlank { "Nov 24, 2026" }
    val cleanEnd = endDate.trim().ifBlank { "Feb 19, 2027" }
    val validRequiredHours = requiredHours?.also {
      if (it < 40 || it > 2000) {
        return@withContext PlacementAssignResult.Error("Required OJT hours must be between 40 and 2000 hours.")
      }
    }

    val wasAlreadyPlaced = placementDao.findByStudentId(student.id) != null
    val supervisorLabel = supervisor?.fullName ?: "Site Supervisor"
    val now = System.currentTimeMillis()
    val timestampLabel = AttendanceDateUtils.formatTime(now)

    database.withTransaction {
      placementDao.upsert(
        PlacementEntity(
          studentUserId = student.id,
          establishmentId = establishment.id,
          supervisorUserId = supervisor?.id,
          startDate = cleanStart,
          endDate = cleanEnd,
          assignedAt = now,
        )
      )
      val existingProfile = studentProfileDao.findByUserId(student.id)
      val resolvedHours = validRequiredHours ?: existingProfile?.requiredHours ?: 480
      if (existingProfile != null) {
        if (existingProfile.completedHours == 0) {
          studentProfileDao.upsert(
            existingProfile.copy(
              requiredHours = resolvedHours,
              latestAttendanceTitle = "Placement confirmed",
              latestAttendanceStatus = "Assigned to ${establishment.name} ($cleanStart – $cleanEnd)",
            )
          )
        } else if (validRequiredHours != null && existingProfile.requiredHours != validRequiredHours) {
          studentProfileDao.updateRequiredHours(student.id, validRequiredHours)
        }
      }
      val supervisorSuffix = supervisor?.fullName?.let { " with $it" } ?: ""
      val actionVerb = if (wasAlreadyPlaced) "Updated placement for" else "Assigned"
      activityLogDao.insert(
        ActivityLogEntity(
          message = "$actionVerb ${student.fullName} to ${establishment.name}$supervisorSuffix ($resolvedHours hrs).",
          relatedStudentUserId = student.id,
          createdAt = now,
        )
      )
      studentNotificationDao.insertAll(
        listOf(
          StudentNotificationEntity(
            studentUserId = student.id,
            title = if (wasAlreadyPlaced) "OJT placement updated" else "OJT placement assigned",
            body = "You are placed at ${establishment.name} under $supervisorLabel ($cleanStart – $cleanEnd · $resolvedHours required hours).",
            timestampLabel = timestampLabel,
            sectionGroup = NotificationSections.TODAY,
            targetRoute = NotificationTargets.HTE,
            isRead = false,
            createdAt = now,
          )
        )
      )
    }

    PlacementAssignResult.Success(
      "${student.fullName} assigned to ${establishment.name} ($supervisorLabel) · Student notified."
    )
  }

  suspend fun saveEstablishment(
    establishmentId: Long? = null,
    name: String,
    address: String,
    defaultDepartment: String,
  ): EstablishmentActionResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val cleanName = name.trim()
    val cleanAddress = address.trim()
    val cleanDepartment = defaultDepartment.trim().ifBlank { "IT & Development" }

    if (cleanName.length < 2) {
      return@withContext EstablishmentActionResult.Error("Please enter a valid establishment name.")
    }
    if (cleanAddress.length < 3) {
      return@withContext EstablishmentActionResult.Error("Please enter the establishment address.")
    }

    val existingByName = establishmentDao.findByName(cleanName)
    if (existingByName != null && existingByName.id != establishmentId) {
      return@withContext EstablishmentActionResult.Error("An establishment named \"$cleanName\" already exists.")
    }

    var savedId = establishmentId ?: 0L
    database.withTransaction {
      if (establishmentId == null) {
        savedId = establishmentDao.insert(
          EstablishmentEntity(
            name = cleanName,
            address = cleanAddress,
            defaultDepartment = cleanDepartment,
          )
        )
        activityLogDao.insert(
          ActivityLogEntity(
            message = "Added partner establishment $cleanName ($cleanDepartment).",
          )
        )
      } else {
        establishmentDao.updateDetails(
          id = establishmentId,
          name = cleanName,
          address = cleanAddress,
          defaultDepartment = cleanDepartment,
        )
        activityLogDao.insert(
          ActivityLogEntity(
            message = "Updated partner establishment $cleanName.",
          )
        )
      }
    }

    val msg = if (establishmentId == null) {
      "Added $cleanName to partner establishments."
    } else {
      "Updated $cleanName."
    }
    EstablishmentActionResult.Success(message = msg, establishmentId = savedId)
  }

  suspend fun sendCoordinatorAnnouncement(
    title: String,
    message: String,
    scope: CoordinatorProgramScope = CoordinatorProgramScope.All,
    targetStudentUserId: Long? = null,
  ): AnnouncementSendResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val cleanTitle = title.trim()
    val cleanMessage = message.trim()
    if (cleanTitle.length < 3) {
      return@withContext AnnouncementSendResult.Error("Please enter a title (at least 3 characters).")
    }
    if (cleanMessage.length < 5) {
      return@withContext AnnouncementSendResult.Error("Please enter a message for students.")
    }

    val recipients: List<UserEntity>
    val audienceLabel: String
    if (targetStudentUserId != null) {
      val student = userDao.findById(targetStudentUserId)
        ?: return@withContext AnnouncementSendResult.Error("Selected student account was not found.")
      recipients = listOf(student)
      audienceLabel = student.fullName
    } else {
      val allStudents = userDao.findByRole(UserRoles.STUDENT)
      val profileById = studentProfileDao.findAll().associateBy { it.userId }
      recipients = allStudents.filter { student ->
        val program = profileById[student.id]?.program.orEmpty()
        when (scope) {
          CoordinatorProgramScope.All -> true
          CoordinatorProgramScope.Bsit ->
            program.contains("Technology", ignoreCase = true) || program.equals("BSIT", ignoreCase = true)
          CoordinatorProgramScope.Bscs ->
            program.contains("Computer", ignoreCase = true) || program.equals("BSCS", ignoreCase = true)
          CoordinatorProgramScope.Bsis ->
            program.contains("Systems", ignoreCase = true) || program.equals("BSIS", ignoreCase = true)
        }
      }
      audienceLabel = scope.label
    }

    if (recipients.isEmpty()) {
      return@withContext AnnouncementSendResult.Error("No students found in $audienceLabel.")
    }

    val now = System.currentTimeMillis()
    val timestampLabel = AttendanceDateUtils.formatTime(now)
    database.withTransaction {
      val notifications = recipients.map { student ->
        StudentNotificationEntity(
          studentUserId = student.id,
          title = cleanTitle,
          body = cleanMessage,
          timestampLabel = timestampLabel,
          sectionGroup = NotificationSections.TODAY,
          targetRoute = NotificationTargets.OJT_PROGRESS,
          isRead = false,
          createdAt = now,
        )
      }
      studentNotificationDao.insertAll(notifications)
      val logMessage = if (targetStudentUserId != null) {
        "Sent notice \"$cleanTitle\" to $audienceLabel."
      } else {
        "Sent announcement \"$cleanTitle\" to $audienceLabel (${recipients.size})."
      }
      activityLogDao.insert(
        ActivityLogEntity(
          message = logMessage,
          relatedStudentUserId = targetStudentUserId,
          createdAt = now,
        )
      )
    }

    val studentWord = if (recipients.size == 1) "student" else "students"
    AnnouncementSendResult.Success(
      message = if (targetStudentUserId != null) {
        "Notice delivered to $audienceLabel’s notifications."
      } else {
        "Announcement sent to ${recipients.size} $studentWord ($audienceLabel)."
      },
      recipientCount = recipients.size,
    )
  }

  fun observeCoordinatorOverview(): Flow<CoordinatorOverviewUiState> {
    val primaryFlow = combine(
      userDao.observeAllUsers(),
      studentProfileDao.observeAll(),
      supervisorProfileDao.observeAll(),
      establishmentDao.observeAll(),
      placementDao.observeAll(),
    ) { users, studentProfiles, supervisorProfiles, establishments, placements ->
      RawCoordinatorSnapshot(
        users = users,
        studentProfiles = studentProfiles,
        supervisorProfiles = supervisorProfiles,
        establishments = establishments,
        placements = placements,
      )
    }

    val secondaryFlow = combine(
      activityLogDao.observeRecent(25),
      attendanceRecordDao.observeAll(),
      internEvaluationDao.observeAll(),
      coordinatorSettingsDao.observe(),
    ) { recentLogs, attendanceRecords, evaluations, settingsEntity ->
      RawCoordinatorExtras(
        recentLogs = recentLogs,
        attendanceRecords = attendanceRecords,
        evaluations = evaluations,
        settingsEntity = settingsEntity,
      )
    }

    return combine(primaryFlow, secondaryFlow) { snapshot, extras ->
      val userById = snapshot.users.associateBy { it.id }
      val studentProfileById = snapshot.studentProfiles.associateBy { it.userId }
      val supervisorProfileById = snapshot.supervisorProfiles.associateBy { it.userId }
      val establishmentById = snapshot.establishments.associateBy { it.id }
      val placementByStudentId = snapshot.placements.associateBy { it.studentUserId }
      val internCountBySupervisor = snapshot.placements
        .mapNotNull { it.supervisorUserId }
        .groupingBy { it }
        .eachCount()
      val placedCountByEstablishment = snapshot.placements
        .groupingBy { it.establishmentId }
        .eachCount()

      val evaluationsMap = extras.evaluations.associate { eval ->
        val supName = eval.supervisorUserId?.let { userById[it]?.fullName } ?: "Site Supervisor"
        eval.studentUserId to InternEvaluationItem(
          studentUserId = eval.studentUserId,
          supervisorUserId = eval.supervisorUserId,
          supervisorName = supName,
          overallRating = eval.overallRating,
          communicationRating = eval.communicationRating,
          technicalRating = eval.technicalRating,
          professionalismRating = eval.professionalismRating,
          feedback = eval.feedback,
          isDraft = eval.isDraft,
          submittedAt = eval.submittedAt,
          updatedAt = eval.updatedAt,
        )
      }

      val attendanceItems = extras.attendanceRecords.map { entity ->
        AttendanceRecordItem(
          id = entity.id,
          studentUserId = entity.studentUserId,
          dateKey = entity.dateKey,
          yearMonth = entity.yearMonth,
          timeInMillis = entity.timeInMillis,
          timeOutMillis = entity.timeOutMillis,
          creditedMinutes = entity.creditedMinutes,
          status = entity.status,
          verificationMode = entity.verificationMode,
          latitude = entity.latitude,
          longitude = entity.longitude,
          locationLabel = entity.locationLabel,
          note = entity.note,
          taskLog = entity.taskLog,
          supervisorNote = entity.supervisorNote,
        )
      }

      val studentItems = snapshot.users
        .filter { it.role == UserRoles.STUDENT }
        .map { user ->
          val profile = studentProfileById[user.id]
          val placement = placementByStudentId[user.id]
          val hte = placement?.let { establishmentById[it.establishmentId] }
          val supervisor = placement?.supervisorUserId?.let { userById[it] }
          val supervisorProfile = supervisor?.let { supervisorProfileById[it.id] }
          val liveEval = evaluationsMap[user.id]
          val effectiveEvalCompleted = liveEval?.let { !it.isDraft } ?: (profile?.evaluationCompleted ?: false)
          val effectiveEvalScore = when {
            liveEval != null && !liveEval.isDraft -> liveEval.overallRating.toFloat()
            else -> profile?.evaluationScore ?: 0f
          }
          StudentAccountItem(
            userId = user.id,
            fullName = user.fullName,
            email = user.email,
            studentId = user.studentId ?: "N/A",
            program = profile?.program ?: "BS Information Technology",
            section = profile?.section ?: "4A",
            accountStatus = user.accountStatus,
            completedHours = profile?.completedHours ?: 0,
            requiredHours = profile?.requiredHours ?: 480,
            attendanceRate = profile?.attendanceRate ?: 0,
            evaluationScore = effectiveEvalScore,
            evaluationCompleted = effectiveEvalCompleted,
            latestAttendanceTitle = profile?.latestAttendanceTitle ?: "Attendance · Not started",
            latestAttendanceStatus = profile?.latestAttendanceStatus ?: "No records yet",
            establishmentId = hte?.id,
            establishmentName = hte?.name,
            department = supervisorProfile?.department ?: hte?.defaultDepartment,
            supervisorUserId = supervisor?.id,
            supervisorName = supervisor?.fullName,
            startDate = placement?.startDate,
            endDate = placement?.endDate,
          )
        }

      val supervisorItems = snapshot.users
        .filter { it.role == UserRoles.SUPERVISOR }
        .map { user ->
          val profile = supervisorProfileById[user.id]
          val hte = profile?.let { establishmentById[it.establishmentId] }
          SupervisorAccountItem(
            userId = user.id,
            fullName = user.fullName,
            email = user.email,
            accountStatus = user.accountStatus,
            establishmentId = hte?.id ?: 0L,
            establishmentName = hte?.name ?: "Partner Establishment",
            department = profile?.department ?: "IT & Development",
            position = profile?.position ?: "Site Supervisor",
            assignedInternCount = internCountBySupervisor[user.id] ?: 0,
          )
        }

      val establishmentItems = snapshot.establishments.map { hte ->
        EstablishmentItem(
          id = hte.id,
          name = hte.name,
          address = hte.address,
          defaultDepartment = hte.defaultDepartment,
          placedStudentCount = placedCountByEstablishment[hte.id] ?: 0,
        )
      }

      val managedUsers = snapshot.users.filter {
        it.role == UserRoles.STUDENT || it.role == UserRoles.SUPERVISOR
      }
      val activeCount = managedUsers.count { it.accountStatus == AccountStatuses.ACTIVE }
      val invitedCount = managedUsers.count { it.accountStatus == AccountStatuses.INVITED }

      val activityItems = extras.recentLogs.map { log ->
        ActivityLogItem(
          id = log.id,
          message = log.message,
          relatedStudentUserId = log.relatedStudentUserId,
          createdAt = log.createdAt,
        )
      }
      val latestLog = activityItems.firstOrNull()
      val settingsEntity = extras.settingsEntity ?: CoordinatorSettingsEntity()
      val programSettings = CoordinatorProgramSettings(
        department = settingsEntity.department,
        academicTerm = settingsEntity.academicTerm,
        programScope = settingsEntity.programScope,
        defaultRequiredHours = settingsEntity.defaultRequiredHours,
        notificationPrefs = CoordinatorNotificationPrefs(
          accountAndPlacement = settingsEntity.notifyAccountPlacement,
          pendingEvaluations = settingsEntity.notifyPendingEvaluations,
          weeklyDigest = settingsEntity.notifyWeeklyDigest,
        ),
      )

      CoordinatorOverviewUiState(
        students = studentItems,
        supervisors = supervisorItems,
        establishments = establishmentItems,
        activeAccountCount = activeCount,
        invitedAccountCount = invitedCount,
        latestActivityMessage = latestLog?.message ?: "No recent OJT updates yet.",
        latestActivityStudentId = latestLog?.relatedStudentUserId,
        recentActivities = activityItems,
        allAttendanceRecords = attendanceItems,
        evaluationsByStudentId = evaluationsMap,
        settings = programSettings,
      )
    }
  }

  fun observeStudentAttendance(studentUserId: Long): Flow<StudentAttendanceUiState> {
    val coreStudentFlow = combine(
      attendanceRecordDao.observeForStudent(studentUserId),
      studentProfileDao.observeByUserId(studentUserId),
      placementDao.observeAll(),
      establishmentDao.observeAll(),
      activityLogDao.observeLatestForStudent(studentUserId),
    ) { records, profile, placements, establishments, latestLog ->
      RawStudentSnapshot(
        records = records,
        profile = profile,
        placements = placements,
        establishments = establishments,
        latestLog = latestLog,
      )
    }

    return combine(
      coreStudentFlow,
      userDao.observeAllUsers(),
      supervisorProfileDao.observeAll(),
    ) { snapshot, users, supervisorProfiles ->
      val placement = snapshot.placements.firstOrNull { it.studentUserId == studentUserId }
      val establishment = placement?.let { p ->
        snapshot.establishments.firstOrNull { it.id == p.establishmentId }
      }
      val userById = users.associateBy { it.id }
      val supervisorUser = placement?.supervisorUserId?.let { userById[it] }
      val supervisorProfile = supervisorUser?.let { sup ->
        supervisorProfiles.firstOrNull { it.userId == sup.id }
      }
      val coordinatorUser = users.firstOrNull { it.role == UserRoles.COORDINATOR }

      val items = snapshot.records.map { entity ->
        AttendanceRecordItem(
          id = entity.id,
          studentUserId = entity.studentUserId,
          dateKey = entity.dateKey,
          yearMonth = entity.yearMonth,
          timeInMillis = entity.timeInMillis,
          timeOutMillis = entity.timeOutMillis,
          creditedMinutes = entity.creditedMinutes,
          status = entity.status,
          verificationMode = entity.verificationMode,
          latitude = entity.latitude,
          longitude = entity.longitude,
          locationLabel = entity.locationLabel,
          note = entity.note,
          taskLog = entity.taskLog,
          supervisorNote = entity.supervisorNote,
        )
      }
      val pendingMins = items
        .filter { it.status == AttendanceStatuses.PENDING }
        .sumOf { it.creditedMinutes }

      StudentAttendanceUiState(
        studentUserId = studentUserId,
        program = snapshot.profile?.program ?: "BS Information Technology",
        section = snapshot.profile?.section ?: "4A",
        contactPhone = snapshot.profile?.contactPhone.orEmpty(),
        completedHours = snapshot.profile?.completedHours ?: 0,
        requiredHours = snapshot.profile?.requiredHours ?: 480,
        pendingMinutes = pendingMins,
        attendanceRate = snapshot.profile?.attendanceRate ?: 0,
        evaluationScore = snapshot.profile?.evaluationScore ?: 0f,
        evaluationCompleted = snapshot.profile?.evaluationCompleted ?: false,
        establishmentName = establishment?.name,
        establishmentAddress = establishment?.address,
        department = supervisorProfile?.department ?: establishment?.defaultDepartment,
        placementStartDate = placement?.startDate,
        placementEndDate = placement?.endDate,
        supervisorName = supervisorUser?.fullName,
        supervisorEmail = supervisorUser?.email,
        supervisorPosition = supervisorProfile?.position,
        supervisorDepartment = supervisorProfile?.department ?: establishment?.defaultDepartment,
        coordinatorName = coordinatorUser?.fullName ?: "Prof. Ana Flores",
        coordinatorEmail = coordinatorUser?.email ?: "coordinator@gmail.com",
        records = items,
        todayDateKey = AttendanceDateUtils.todayDateKey(),
        latestActivityMessage = snapshot.latestLog?.message,
      )
    }
  }

  suspend fun recordStudentTimeIn(
    studentUserId: Long,
    verificationMode: String,
    latitude: Double?,
    longitude: Double?,
    note: String?,
  ): AttendanceActionResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val user = userDao.findById(studentUserId)
      ?: return@withContext AttendanceActionResult.Error("Signed-in student account not found.")

    val now = System.currentTimeMillis()
    val todayKey = AttendanceDateUtils.todayDateKey()
    val yearMonth = AttendanceDateUtils.currentYearMonth().storageKey

    val existing = attendanceRecordDao.findByStudentAndDate(studentUserId, todayKey)
    if (existing != null && existing.timeInMillis != null) {
      return@withContext AttendanceActionResult.Error("You have already recorded Time In for today.")
    }

    val placement = placementDao.findByStudentId(studentUserId)
    val establishment = placement?.let { establishmentDao.findById(it.establishmentId) }
    val locationLabel = when {
      verificationMode == VerificationModes.GPS_VERIFIED && establishment != null -> establishment.name
      verificationMode == VerificationModes.GPS_VERIFIED -> "GPS verified on device"
      establishment != null -> "${establishment.name} (GPS fallback)"
      else -> "Recorded on device (GPS fallback)"
    }
    val cleanedNote = note?.trim()?.takeIf { it.isNotEmpty() }

    database.withTransaction {
      attendanceRecordDao.upsert(
        AttendanceRecordEntity(
          id = existing?.id ?: 0L,
          studentUserId = studentUserId,
          dateKey = todayKey,
          yearMonth = yearMonth,
          timeInMillis = now,
          timeOutMillis = null,
          creditedMinutes = 0,
          status = AttendanceStatuses.CHECKED_IN,
          verificationMode = verificationMode,
          latitude = latitude,
          longitude = longitude,
          locationLabel = locationLabel,
          note = cleanedNote,
          updatedAt = now,
        )
      )

      val timeDisplay = AttendanceDateUtils.formatTime(now)
      val shortDate = AttendanceDateUtils.formatShortMonthDay(todayKey)
      val profile = studentProfileDao.findByUserId(studentUserId)
      if (profile != null) {
        studentProfileDao.upsert(
          profile.copy(
            latestAttendanceTitle = "Attendance · $shortDate",
            latestAttendanceStatus = "Checked in at $timeDisplay · Active shift",
          )
        )
      }

      val firstName = user.fullName.substringBefore(" ").ifBlank { user.fullName }
      val modeTag = if (verificationMode == VerificationModes.GPS_VERIFIED) "GPS verified" else "device fallback"
      activityLogDao.insert(
        ActivityLogEntity(
          message = "$firstName timed in at $timeDisplay ($modeTag).",
          relatedStudentUserId = studentUserId,
          createdAt = now,
        )
      )
    }

    val timeLabel = AttendanceDateUtils.formatTime(now)
    AttendanceActionResult.Success("Time In recorded at $timeLabel.")
  }

  suspend fun recordStudentTimeOut(
    studentUserId: Long,
    verificationMode: String,
    latitude: Double?,
    longitude: Double?,
    note: String?,
    taskLog: String? = null,
  ): AttendanceActionResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val user = userDao.findById(studentUserId)
      ?: return@withContext AttendanceActionResult.Error("Signed-in student account not found.")

    val now = System.currentTimeMillis()
    val todayKey = AttendanceDateUtils.todayDateKey()
    val existing = attendanceRecordDao.findByStudentAndDate(studentUserId, todayKey)
      ?: return@withContext AttendanceActionResult.Error("Please record Time In before clocking out.")

    val timeInMillis = existing.timeInMillis
      ?: return@withContext AttendanceActionResult.Error("Please record Time In before clocking out.")

    if (existing.timeOutMillis != null) {
      return@withContext AttendanceActionResult.Error("Today’s Time Out has already been submitted.")
    }

    val creditedMinutes = AttendanceDateUtils.computeCreditedMinutes(timeInMillis, now)
    val durationText = AttendanceDateUtils.formatDuration(creditedMinutes)
    val placement = placementDao.findByStudentId(studentUserId)
    val establishment = placement?.let { establishmentDao.findById(it.establishmentId) }

    val mergedVerification = if (
      existing.verificationMode == VerificationModes.GPS_VERIFIED &&
      verificationMode == VerificationModes.GPS_VERIFIED
    ) {
      VerificationModes.GPS_VERIFIED
    } else {
      VerificationModes.FALLBACK_UNVERIFIED
    }

    val updatedLocationLabel = when {
      mergedVerification == VerificationModes.GPS_VERIFIED && establishment != null -> establishment.name
      mergedVerification == VerificationModes.GPS_VERIFIED -> "GPS verified on device"
      establishment != null -> "${establishment.name} (GPS fallback)"
      else -> "Recorded on device (GPS fallback)"
    }
    val cleanedNote = note?.trim()?.takeIf { it.isNotEmpty() } ?: existing.note
    val cleanedTaskLog = taskLog?.trim()?.takeIf { it.isNotEmpty() } ?: existing.taskLog

    database.withTransaction {
      attendanceRecordDao.upsert(
        existing.copy(
          timeOutMillis = now,
          creditedMinutes = creditedMinutes,
          status = AttendanceStatuses.PENDING,
          verificationMode = mergedVerification,
          latitude = latitude ?: existing.latitude,
          longitude = longitude ?: existing.longitude,
          locationLabel = updatedLocationLabel,
          note = cleanedNote,
          taskLog = cleanedTaskLog,
          updatedAt = now,
        )
      )

      val shortDate = AttendanceDateUtils.formatShortMonthDay(todayKey)
      val profile = studentProfileDao.findByUserId(studentUserId)
      if (profile != null) {
        studentProfileDao.upsert(
          profile.copy(
            latestAttendanceTitle = "Attendance · $shortDate",
            latestAttendanceStatus = "$durationText · Pending supervisor review",
          )
        )
      }

      val timeDisplay = AttendanceDateUtils.formatTime(now)
      val firstName = user.fullName.substringBefore(" ").ifBlank { user.fullName }
      activityLogDao.insert(
        ActivityLogEntity(
          message = "$firstName timed out at $timeDisplay ($durationText) · Pending supervisor review.",
          relatedStudentUserId = studentUserId,
          createdAt = now,
        )
      )
    }

    val timeLabel = AttendanceDateUtils.formatTime(now)
    AttendanceActionResult.Success("Time Out recorded at $timeLabel ($durationText pending supervisor review).")
  }

  /**
   * Observes live Site Supervisor dashboard metrics, intern directory, evaluations, attendance queue,
   * coordinator contact info, and notification preferences scoped to ALL interns placed at the
   * signed-in supervisor's host training establishment.
   */
  fun observeSupervisorOverview(supervisorUserId: Long): Flow<SupervisorOverviewUiState> {
    val coreFlow = combine(
      supervisorProfileDao.observeAll(),
      establishmentDao.observeAll(),
      placementDao.observeAll(),
      userDao.observeAllUsers(),
      studentProfileDao.observeAll(),
    ) { supervisorProfiles, establishments, placements, users, studentProfiles ->
      RawSupervisorSnapshot(
        supervisorProfiles = supervisorProfiles,
        establishments = establishments,
        placements = placements,
        users = users,
        studentProfiles = studentProfiles,
      )
    }

    return combine(
      coreFlow,
      attendanceRecordDao.observeAll(),
      internEvaluationDao.observeAll(),
      activityLogDao.observeLatest(),
    ) { snapshot, allAttendance, allEvaluations, latestLog ->
      val supervisorProfile = snapshot.supervisorProfiles.firstOrNull { it.userId == supervisorUserId }
      val establishmentId = supervisorProfile?.establishmentId ?: 0L
      val establishment = snapshot.establishments.firstOrNull { it.id == establishmentId }

      val establishmentPlacements = if (establishmentId != 0L) {
        snapshot.placements.filter { it.establishmentId == establishmentId }
      } else {
        snapshot.placements.filter { it.supervisorUserId == supervisorUserId }
      }
      val placementByStudentId = establishmentPlacements.associateBy { it.studentUserId }
      val internIds = establishmentPlacements.map { it.studentUserId }.toSet()
      val userById = snapshot.users.associateBy { it.id }
      val studentProfileById = snapshot.studentProfiles.associateBy { it.userId }
      val evaluationByStudentId = allEvaluations.associateBy { it.studentUserId }
      val coordinatorUser = snapshot.users.firstOrNull { it.role == UserRoles.COORDINATOR }

      val mappedRecords = allAttendance
        .filter { it.studentUserId in internIds }
        .mapNotNull { entity ->
          val student = userById[entity.studentUserId] ?: return@mapNotNull null
          val studentProfile = studentProfileById[entity.studentUserId]
          SupervisorAttendanceRecordItem(
            recordId = entity.id,
            studentUserId = entity.studentUserId,
            studentName = student.fullName,
            studentProgram = studentProfile?.program ?: "BS Information Technology",
            studentId = student.studentId ?: "N/A",
            dateKey = entity.dateKey,
            timeInMillis = entity.timeInMillis,
            timeOutMillis = entity.timeOutMillis,
            creditedMinutes = entity.creditedMinutes,
            status = entity.status,
            verificationMode = entity.verificationMode,
            latitude = entity.latitude,
            longitude = entity.longitude,
            locationLabel = entity.locationLabel,
            studentNote = entity.note,
            taskLog = entity.taskLog,
            supervisorNote = entity.supervisorNote,
          )
        }

      val recordsByStudent = mappedRecords.groupBy { it.studentUserId }

      val interns = internIds.mapNotNull { studentId ->
        val student = userById[studentId] ?: return@mapNotNull null
        val profile = studentProfileById[studentId]
        val placement = placementByStudentId[studentId]
        val evalEntity = evaluationByStudentId[studentId]
        val evalItem = evalEntity?.let { eval ->
          InternEvaluationItem(
            studentUserId = eval.studentUserId,
            supervisorUserId = eval.supervisorUserId,
            supervisorName = eval.supervisorUserId?.let { userById[it]?.fullName } ?: "Site Supervisor",
            overallRating = eval.overallRating,
            communicationRating = eval.communicationRating,
            technicalRating = eval.technicalRating,
            professionalismRating = eval.professionalismRating,
            feedback = eval.feedback,
            isDraft = eval.isDraft,
            submittedAt = eval.submittedAt,
            updatedAt = eval.updatedAt,
          )
        }
        val studentRecords = recordsByStudent[studentId].orEmpty().sortedByDescending { it.dateKey }
        val latestRecord = studentRecords.firstOrNull { it.status == AttendanceStatuses.PENDING }
          ?: studentRecords.firstOrNull()

        SupervisorInternItem(
          userId = student.id,
          fullName = student.fullName,
          email = student.email,
          studentId = student.studentId ?: "N/A",
          program = profile?.program ?: "BS Information Technology",
          section = profile?.section ?: "4A",
          contactPhone = profile?.contactPhone.orEmpty(),
          completedHours = profile?.completedHours ?: 0,
          requiredHours = profile?.requiredHours ?: 480,
          attendanceRate = profile?.attendanceRate ?: 0,
          evaluationScore = profile?.evaluationScore ?: 0f,
          evaluationCompleted = profile?.evaluationCompleted ?: false,
          evaluation = evalItem,
          establishmentName = establishment?.name ?: "Partner Establishment",
          department = supervisorProfile?.department
            ?: establishment?.defaultDepartment
            ?: "IT & Development",
          startDate = placement?.startDate,
          endDate = placement?.endDate,
          pendingAttendanceCount = studentRecords.count { it.status == AttendanceStatuses.PENDING },
          latestAttendance = latestRecord,
        )
      }.sortedBy { it.fullName }

      val evaluationsDue = interns.count { !it.isEvaluated }

      val pendingRecords = mappedRecords
        .filter { it.status == AttendanceStatuses.PENDING }
        .sortedWith(compareByDescending<SupervisorAttendanceRecordItem> { it.dateKey }.thenBy { it.studentName })

      val approvedRecords = mappedRecords
        .filter { it.status == AttendanceStatuses.PRESENT }
        .sortedWith(compareByDescending<SupervisorAttendanceRecordItem> { it.dateKey }.thenBy { it.studentName })

      val availableDateKeys = mappedRecords
        .filter { it.status == AttendanceStatuses.PENDING || it.status == AttendanceStatuses.PRESENT }
        .map { it.dateKey }
        .distinct()
        .sortedDescending()

      val notifPrefs = SupervisorNotificationPrefs(
        pendingAttendance = supervisorProfile?.notifyPendingAttendance ?: true,
        evaluationReminders = supervisorProfile?.notifyEvaluationReminders ?: true,
        coordinatorUpdates = supervisorProfile?.notifyCoordinatorUpdates ?: true,
      )

      SupervisorOverviewUiState(
        establishmentId = establishment?.id ?: establishmentId,
        establishmentName = establishment?.name ?: "Partner Establishment",
        establishmentAddress = establishment?.address ?: "Iligan City",
        activeInternCount = interns.size,
        evaluationsDueCount = evaluationsDue,
        interns = interns,
        pendingRecords = pendingRecords,
        approvedRecords = approvedRecords,
        allRecords = mappedRecords,
        availableDateKeys = availableDateKeys,
        firstInternName = interns.firstOrNull()?.fullName ?: "Juan Dela Cruz",
        coordinatorName = coordinatorUser?.fullName ?: "Prof. Ana Flores",
        coordinatorEmail = coordinatorUser?.email ?: "coordinator@gmail.com",
        notificationPrefs = notifPrefs,
        latestActivityMessage = latestLog?.message,
      )
    }
  }

  /**
   * Approves a pending attendance record, crediting the supervisor-confirmed hours (1..12h)
   * directly to the student's completed_hours total and recalculating attendance_rate.
   */
  suspend fun approveAttendanceRecord(
    recordId: Long,
    supervisorUserId: Long,
    creditedHours: Int,
    supervisorNote: String?,
  ): AttendanceActionResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val supervisor = userDao.findById(supervisorUserId)
      ?: return@withContext AttendanceActionResult.Error("Signed-in supervisor account not found.")
    val existing = attendanceRecordDao.findById(recordId)
      ?: return@withContext AttendanceActionResult.Error("Attendance record not found.")

    if (existing.status == AttendanceStatuses.PRESENT) {
      return@withContext AttendanceActionResult.Error("This attendance record has already been approved.")
    }
    if (existing.status != AttendanceStatuses.PENDING) {
      return@withContext AttendanceActionResult.Error("Only pending attendance records can be approved.")
    }

    val safeHours = creditedHours.coerceIn(1, 12)
    val now = System.currentTimeMillis()
    val cleanSupervisorNote = supervisorNote?.trim()?.takeIf { it.isNotEmpty() }
    val student = userDao.findById(existing.studentUserId)
    val studentName = student?.fullName ?: "Student"
    val studentFirstName = studentName.substringBefore(" ").ifBlank { studentName }
    val shortDate = AttendanceDateUtils.formatShortMonthDay(existing.dateKey)
    val hoursLabel = if (safeHours == 1) "1 hour" else "$safeHours hours"

    database.withTransaction {
      attendanceRecordDao.upsert(
        existing.copy(
          creditedMinutes = safeHours * 60,
          status = AttendanceStatuses.PRESENT,
          supervisorNote = cleanSupervisorNote,
          reviewedByUserId = supervisor.id,
          reviewedAt = now,
          updatedAt = now,
        )
      )

      val studentRecords = attendanceRecordDao.findForStudent(existing.studentUserId)
      val presentCount = studentRecords.count { it.status == AttendanceStatuses.PRESENT }
      val absentCount = studentRecords.count { it.status == AttendanceStatuses.ABSENT }
      val recalculatedRate = if (presentCount + absentCount > 0) {
        ((presentCount * 100f) / (presentCount + absentCount)).toInt().coerceIn(0, 100)
      } else {
        100
      }

      val profile = studentProfileDao.findByUserId(existing.studentUserId)
      if (profile != null) {
        studentProfileDao.upsert(
          profile.copy(
            completedHours = profile.completedHours + safeHours,
            attendanceRate = recalculatedRate,
            latestAttendanceTitle = "Attendance · $shortDate",
            latestAttendanceStatus = "$hoursLabel · Verified by ${supervisor.fullName}",
          )
        )
      }

      activityLogDao.insert(
        ActivityLogEntity(
          message = "${supervisor.fullName} approved $studentFirstName’s attendance for $shortDate ($hoursLabel).",
          relatedStudentUserId = existing.studentUserId,
          createdAt = now,
        )
      )
    }

    AttendanceActionResult.Success("Approved $studentFirstName’s $shortDate shift ($hoursLabel credited).")
  }

  /**
   * Marks a pending attendance record as Returned (REJECTED) with the supervisor's feedback note
   * so the student sees the note and can re-submit their record for review.
   */
  suspend fun requestAttendanceCorrection(
    recordId: Long,
    supervisorUserId: Long,
    supervisorNote: String?,
  ): AttendanceActionResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val supervisor = userDao.findById(supervisorUserId)
      ?: return@withContext AttendanceActionResult.Error("Signed-in supervisor account not found.")
    val existing = attendanceRecordDao.findById(recordId)
      ?: return@withContext AttendanceActionResult.Error("Attendance record not found.")

    if (existing.status == AttendanceStatuses.PRESENT) {
      return@withContext AttendanceActionResult.Error("Approved records cannot be returned for correction.")
    }
    if (existing.status != AttendanceStatuses.PENDING) {
      return@withContext AttendanceActionResult.Error("Only pending attendance records can be returned.")
    }

    val now = System.currentTimeMillis()
    val finalNote = supervisorNote?.trim()?.takeIf { it.isNotEmpty() }
      ?: "Please review your shift details and re-submit."
    val student = userDao.findById(existing.studentUserId)
    val studentName = student?.fullName ?: "Student"
    val studentFirstName = studentName.substringBefore(" ").ifBlank { studentName }
    val shortDate = AttendanceDateUtils.formatShortMonthDay(existing.dateKey)

    database.withTransaction {
      attendanceRecordDao.upsert(
        existing.copy(
          status = AttendanceStatuses.REJECTED,
          supervisorNote = finalNote,
          reviewedByUserId = supervisor.id,
          reviewedAt = now,
          updatedAt = now,
        )
      )

      val profile = studentProfileDao.findByUserId(existing.studentUserId)
      if (profile != null) {
        studentProfileDao.upsert(
          profile.copy(
            latestAttendanceTitle = "Attendance · $shortDate",
            latestAttendanceStatus = "Correction requested · $finalNote",
          )
        )
      }

      activityLogDao.insert(
        ActivityLogEntity(
          message = "${supervisor.fullName} requested a correction for $studentFirstName’s $shortDate attendance.",
          relatedStudentUserId = existing.studentUserId,
          createdAt = now,
        )
      )
    }

    AttendanceActionResult.Success("Returned $studentFirstName’s $shortDate record for correction.")
  }

  /**
   * Re-submits a Returned (REJECTED) attendance record back to PENDING with refreshed GPS/fallback
   * verification and an optional revised student note.
   */
  suspend fun resubmitReturnedAttendance(
    recordId: Long,
    studentUserId: Long,
    verificationMode: String,
    latitude: Double?,
    longitude: Double?,
    note: String?,
    taskLog: String? = null,
  ): AttendanceActionResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val user = userDao.findById(studentUserId)
      ?: return@withContext AttendanceActionResult.Error("Signed-in student account not found.")
    val existing = attendanceRecordDao.findById(recordId)
      ?: return@withContext AttendanceActionResult.Error("Attendance record not found.")

    if (existing.studentUserId != studentUserId) {
      return@withContext AttendanceActionResult.Error("You can only re-submit your own attendance records.")
    }
    if (existing.status != AttendanceStatuses.REJECTED) {
      return@withContext AttendanceActionResult.Error("This attendance record does not require re-submission.")
    }

    val now = System.currentTimeMillis()
    val placement = placementDao.findByStudentId(studentUserId)
    val establishment = placement?.let { establishmentDao.findById(it.establishmentId) }
    val updatedLocationLabel = when {
      verificationMode == VerificationModes.GPS_VERIFIED && establishment != null -> establishment.name
      verificationMode == VerificationModes.GPS_VERIFIED -> "GPS verified on device"
      establishment != null -> "${establishment.name} (GPS fallback)"
      else -> "Recorded on device (GPS fallback)"
    }
    val cleanedNote = note?.trim()?.takeIf { it.isNotEmpty() } ?: existing.note
    val cleanedTaskLog = taskLog?.trim()?.takeIf { it.isNotEmpty() } ?: existing.taskLog
    val shortDate = AttendanceDateUtils.formatShortMonthDay(existing.dateKey)
    val durationText = AttendanceDateUtils.formatDuration(existing.creditedMinutes)

    database.withTransaction {
      attendanceRecordDao.upsert(
        existing.copy(
          status = AttendanceStatuses.PENDING,
          verificationMode = verificationMode,
          latitude = latitude ?: existing.latitude,
          longitude = longitude ?: existing.longitude,
          locationLabel = updatedLocationLabel,
          note = cleanedNote,
          taskLog = cleanedTaskLog,
          supervisorNote = null,
          updatedAt = now,
        )
      )

      val profile = studentProfileDao.findByUserId(studentUserId)
      if (profile != null) {
        studentProfileDao.upsert(
          profile.copy(
            latestAttendanceTitle = "Attendance · $shortDate",
            latestAttendanceStatus = "$durationText · Re-submitted for supervisor review",
          )
        )
      }

      val firstName = user.fullName.substringBefore(" ").ifBlank { user.fullName }
      activityLogDao.insert(
        ActivityLogEntity(
          message = "$firstName re-submitted attendance for $shortDate · Pending supervisor review.",
          relatedStudentUserId = studentUserId,
          createdAt = now,
        )
      )
    }

    AttendanceActionResult.Success("Attendance for $shortDate re-submitted for supervisor review.")
  }

  suspend fun updateAttendanceTaskLog(
    recordId: Long,
    studentUserId: Long,
    taskLog: String,
  ): TaskLogUpdateResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val existing = attendanceRecordDao.findById(recordId)
      ?: return@withContext TaskLogUpdateResult.Error("Attendance record not found.")
    if (existing.studentUserId != studentUserId) {
      return@withContext TaskLogUpdateResult.Error("You can only edit your own task log.")
    }
    val cleaned = taskLog.trim().takeIf { it.isNotEmpty() }
    attendanceRecordDao.updateTaskLog(
      recordId = recordId,
      taskLog = cleaned,
      updatedAt = System.currentTimeMillis(),
    )
    val shortDate = AttendanceDateUtils.formatShortMonthDay(existing.dateKey)
    if (cleaned != null) {
      TaskLogUpdateResult.Success("Saved daily task log for $shortDate.")
    } else {
      TaskLogUpdateResult.Success("Cleared task log for $shortDate.")
    }
  }

  suspend fun updateStudentProfile(
    userId: Long,
    fullName: String,
    contactPhone: String,
  ): ProfileUpdateResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val user = userDao.findById(userId)
      ?: return@withContext ProfileUpdateResult.Error("Student account not found.")
    val cleanName = fullName.trim()
    val cleanPhone = contactPhone.trim()

    if (cleanName.length < 2) {
      return@withContext ProfileUpdateResult.Error("Please enter a valid display name.")
    }
    if (cleanPhone.isNotEmpty() && cleanPhone.count { it.isDigit() } < 7) {
      return@withContext ProfileUpdateResult.Error("Please enter a valid contact phone number.")
    }

    database.withTransaction {
      userDao.updateFullName(user.id, cleanName)
      val existingProfile = studentProfileDao.findByUserId(user.id)
      if (existingProfile != null) {
        studentProfileDao.updateContactPhone(user.id, cleanPhone)
      }
    }
    ProfileUpdateResult.Success("Profile updated successfully.")
  }

  suspend fun ensureStudentNotificationsSeeded(studentUserId: Long) = withContext(Dispatchers.IO) {
    ensureSeeded()
    if (studentNotificationDao.countForStudent(studentUserId) > 0) return@withContext

    val placement = placementDao.findByStudentId(studentUserId)
    val establishmentName = placement?.let { establishmentDao.findById(it.establishmentId)?.name }
      ?: "your Host Training Establishment"
    val supervisorName = placement?.supervisorUserId?.let { userDao.findById(it)?.fullName }
      ?: "your Site Supervisor"
    val profile = studentProfileDao.findByUserId(studentUserId)
    val completedHours = profile?.completedHours ?: 0
    val requiredHours = profile?.requiredHours ?: 480
    val now = System.currentTimeMillis()

    val defaults = listOf(
      StudentNotificationEntity(
        studentUserId = studentUserId,
        title = "Daily shift check-in ready",
        body = "Log your attendance and daily tasks at $establishmentName so $supervisorName can verify your hours.",
        timestampLabel = "Today · 8:00 AM",
        sectionGroup = NotificationSections.TODAY,
        targetRoute = NotificationTargets.ATTENDANCE,
        isRead = false,
        createdAt = now - 1_000L,
      ),
      StudentNotificationEntity(
        studentUserId = studentUserId,
        title = "OJT hours & pace updated",
        body = "You have $completedHours of $requiredHours required hours verified. View your projected finish date and milestones.",
        timestampLabel = "Today · 10:15 AM",
        sectionGroup = NotificationSections.TODAY,
        targetRoute = NotificationTargets.OJT_PROGRESS,
        isRead = false,
        createdAt = now - 2_000L,
      ),
      StudentNotificationEntity(
        studentUserId = studentUserId,
        title = "Monthly DTR report preview ready",
        body = "Review your weekly OJT hours and detailed daily accomplishment logs in Reports.",
        timestampLabel = "Today · 1:30 PM",
        sectionGroup = NotificationSections.TODAY,
        targetRoute = NotificationTargets.REPORTS,
        isRead = false,
        createdAt = now - 3_000L,
      ),
      StudentNotificationEntity(
        studentUserId = studentUserId,
        title = "Placement & supervisor details",
        body = "Check your Host Training Establishment info and contact $supervisorName anytime from My Company.",
        timestampLabel = "Earlier this week",
        sectionGroup = NotificationSections.EARLIER,
        targetRoute = NotificationTargets.HTE,
        isRead = true,
        createdAt = now - 86_400_000L,
      ),
    )
    studentNotificationDao.insertAll(defaults)
  }

  fun observeStudentNotifications(studentUserId: Long): Flow<List<StudentNotificationItem>> {
    return combine(
      studentNotificationDao.observeForStudent(studentUserId),
      userDao.observeAllUsers(),
    ) { entities, _ ->
      entities.map { entity ->
        StudentNotificationItem(
          id = entity.id,
          title = entity.title,
          body = entity.body,
          timestampLabel = entity.timestampLabel,
          sectionGroup = entity.sectionGroup,
          targetRoute = entity.targetRoute,
          isRead = entity.isRead,
        )
      }
    }
  }

  suspend fun markStudentNotificationRead(notificationId: Long) = withContext(Dispatchers.IO) {
    studentNotificationDao.markAsRead(notificationId)
  }

  suspend fun markAllStudentNotificationsRead(studentUserId: Long) = withContext(Dispatchers.IO) {
    studentNotificationDao.markAllAsReadForStudent(studentUserId)
  }

  /**
   * Saves a Site Supervisor intern evaluation either as a local Draft (not yet published to the
   * student) or as a Submitted/Updated evaluation that syncs to Student Reports, updates OJT
   * overview counts, logs activity, and automatically sends a persistent Student Notification.
   */
  suspend fun saveInternEvaluation(
    studentUserId: Long,
    supervisorUserId: Long,
    overallRating: Int,
    communicationRating: String,
    technicalRating: String,
    professionalismRating: String,
    feedback: String,
    isDraft: Boolean,
  ): EvaluationSaveResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val supervisor = userDao.findById(supervisorUserId)
      ?: return@withContext EvaluationSaveResult.Error("Signed-in supervisor account not found.")
    val student = userDao.findById(studentUserId)
      ?: return@withContext EvaluationSaveResult.Error("Intern account not found.")

    val safeRating = overallRating.coerceIn(1, 5)
    val cleanFeedback = feedback.trim()
    if (!isDraft && cleanFeedback.length < 8) {
      return@withContext EvaluationSaveResult.Error("Please write brief feedback (at least 8 characters) before submitting.")
    }

    val existing = internEvaluationDao.findByStudentId(studentUserId)
    val wasAlreadySubmitted = existing != null && !existing.isDraft
    val now = System.currentTimeMillis()
    val studentFirstName = student.fullName.trim().substringBefore(" ").ifBlank { student.fullName }
    val descriptor = InternEvaluationItem.ratingDescriptor(safeRating)
    val scoreText = String.format(java.util.Locale.US, "%.1f / 5", safeRating.toFloat())

    database.withTransaction {
      internEvaluationDao.upsert(
        InternEvaluationEntity(
          studentUserId = studentUserId,
          supervisorUserId = supervisor.id,
          overallRating = safeRating,
          communicationRating = communicationRating.trim().ifBlank { "Strong" },
          technicalRating = technicalRating.trim().ifBlank { "Proficient" },
          professionalismRating = professionalismRating.trim().ifBlank { "Consistent" },
          feedback = cleanFeedback,
          isDraft = isDraft,
          submittedAt = if (!isDraft) now else existing?.submittedAt,
          updatedAt = now,
        )
      )

      if (!isDraft) {
        val profile = studentProfileDao.findByUserId(studentUserId)
        if (profile != null) {
          studentProfileDao.upsert(
            profile.copy(
              evaluationScore = safeRating.toFloat(),
              evaluationCompleted = true,
            )
          )
        }

        val actionVerb = if (wasAlreadySubmitted) "updated" else "submitted"
        activityLogDao.insert(
          ActivityLogEntity(
            message = "${supervisor.fullName} $actionVerb $studentFirstName’s performance evaluation ($scoreText).",
            relatedStudentUserId = studentUserId,
            createdAt = now,
          )
        )

        val timeDisplay = AttendanceDateUtils.formatTime(now)
        studentNotificationDao.insertAll(
          listOf(
            StudentNotificationEntity(
              studentUserId = studentUserId,
              title = if (wasAlreadySubmitted) "Performance evaluation updated" else "New performance evaluation posted",
              body = "${supervisor.fullName} rated your OJT performance $scoreText ($descriptor). Tap to view in Reports.",
              timestampLabel = "Today · $timeDisplay",
              sectionGroup = NotificationSections.TODAY,
              targetRoute = NotificationTargets.REPORTS,
              isRead = false,
              createdAt = now,
            )
          )
        )
      }
    }

    val message = when {
      isDraft -> "Draft saved for $studentFirstName. Not visible to the intern until submitted."
      wasAlreadySubmitted -> "Updated $studentFirstName’s evaluation ($scoreText) and notified the student."
      else -> "Submitted $studentFirstName’s evaluation ($scoreText) and notified the student."
    }
    EvaluationSaveResult.Success(message = message, isDraft = isDraft)
  }

  suspend fun updateSupervisorProfile(
    userId: Long,
    fullName: String,
    position: String,
    department: String,
  ): ProfileUpdateResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val user = userDao.findById(userId)
      ?: return@withContext ProfileUpdateResult.Error("Supervisor account not found.")
    val cleanName = fullName.trim()
    val cleanPosition = position.trim()
    val cleanDepartment = department.trim()

    if (cleanName.length < 2) {
      return@withContext ProfileUpdateResult.Error("Please enter a valid display name.")
    }
    if (cleanPosition.length < 2) {
      return@withContext ProfileUpdateResult.Error("Please enter your position or title.")
    }
    if (cleanDepartment.length < 2) {
      return@withContext ProfileUpdateResult.Error("Please enter your department.")
    }

    database.withTransaction {
      userDao.updateFullName(user.id, cleanName)
      val existingProfile = supervisorProfileDao.findByUserId(user.id)
      if (existingProfile != null) {
        supervisorProfileDao.updateProfileDetails(
          userId = user.id,
          position = cleanPosition,
          department = cleanDepartment,
        )
      }
    }
    ProfileUpdateResult.Success("Supervisor profile updated.")
  }

  suspend fun updateSupervisorNotificationPrefs(
    userId: Long,
    pendingAttendance: Boolean,
    evaluationReminders: Boolean,
    coordinatorUpdates: Boolean,
  ) = withContext(Dispatchers.IO) {
    ensureSeeded()
    supervisorProfileDao.updateNotificationPrefs(
      userId = userId,
      pendingAttendance = pendingAttendance,
      evaluationReminders = evaluationReminders,
      coordinatorUpdates = coordinatorUpdates,
    )
  }

  suspend fun updateCoordinatorProfile(
    userId: Long,
    fullName: String,
    department: String,
  ): ProfileUpdateResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val user = userDao.findById(userId)
      ?: return@withContext ProfileUpdateResult.Error("Coordinator account not found.")
    val cleanName = fullName.trim()
    val cleanDepartment = department.trim()
    if (cleanName.length < 2) {
      return@withContext ProfileUpdateResult.Error("Please enter a valid display name.")
    }
    if (cleanDepartment.length < 2) {
      return@withContext ProfileUpdateResult.Error("Please enter your college or department.")
    }

    database.withTransaction {
      userDao.updateFullName(user.id, cleanName)
      val existing = coordinatorSettingsDao.find() ?: CoordinatorSettingsEntity()
      coordinatorSettingsDao.upsert(existing.copy(department = cleanDepartment))
    }
    ProfileUpdateResult.Success("Coordinator profile updated.")
  }

  suspend fun updateCoordinatorNotificationPrefs(
    accountAndPlacement: Boolean,
    pendingEvaluations: Boolean,
    weeklyDigest: Boolean,
  ) = withContext(Dispatchers.IO) {
    ensureSeeded()
    val existing = coordinatorSettingsDao.find() ?: CoordinatorSettingsEntity()
    coordinatorSettingsDao.upsert(
      existing.copy(
        notifyAccountPlacement = accountAndPlacement,
        notifyPendingEvaluations = pendingEvaluations,
        notifyWeeklyDigest = weeklyDigest,
      )
    )
  }

  suspend fun updateCoordinatorProgramSettings(
    academicTerm: String,
    programScope: String,
    defaultRequiredHours: Int,
  ): ProgramSettingsUpdateResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val cleanTerm = academicTerm.trim()
    val cleanScope = programScope.trim()
    if (cleanTerm.length < 3) {
      return@withContext ProgramSettingsUpdateResult.Error("Please enter an academic semester/term.")
    }
    if (cleanScope.length < 2) {
      return@withContext ProgramSettingsUpdateResult.Error("Please enter the active program scope.")
    }
    if (defaultRequiredHours < 40 || defaultRequiredHours > 2000) {
      return@withContext ProgramSettingsUpdateResult.Error("Default required hours must be between 40 and 2000.")
    }

    database.withTransaction {
      val existing = coordinatorSettingsDao.find() ?: CoordinatorSettingsEntity()
      coordinatorSettingsDao.upsert(
        existing.copy(
          academicTerm = cleanTerm,
          programScope = cleanScope,
          defaultRequiredHours = defaultRequiredHours,
        )
      )
      activityLogDao.insert(
        ActivityLogEntity(
          message = "Updated OJT program settings ($cleanTerm · $defaultRequiredHours required hours).",
        )
      )
    }
    ProgramSettingsUpdateResult.Success("Program settings updated.")
  }

  private fun normalizeProgramName(raw: String): String = when {
    raw.contains("Tech", ignoreCase = true) || raw.equals("BSIT", ignoreCase = true) ->
      "BS Information Technology"
    raw.contains("Computer", ignoreCase = true) || raw.equals("BSCS", ignoreCase = true) ->
      "BS Computer Science"
    raw.contains("System", ignoreCase = true) || raw.equals("BSIS", ignoreCase = true) ->
      "BS Information Systems"
    else -> raw.ifBlank { "BS Information Technology" }
  }

  private data class RawCoordinatorSnapshot(
    val users: List<UserEntity>,
    val studentProfiles: List<StudentProfileEntity>,
    val supervisorProfiles: List<SupervisorProfileEntity>,
    val establishments: List<EstablishmentEntity>,
    val placements: List<PlacementEntity>,
  )

  private data class RawCoordinatorExtras(
    val recentLogs: List<ActivityLogEntity>,
    val attendanceRecords: List<AttendanceRecordEntity>,
    val evaluations: List<InternEvaluationEntity>,
    val settingsEntity: CoordinatorSettingsEntity?,
  )

  private data class RawSupervisorSnapshot(
    val supervisorProfiles: List<SupervisorProfileEntity>,
    val establishments: List<EstablishmentEntity>,
    val placements: List<PlacementEntity>,
    val users: List<UserEntity>,
    val studentProfiles: List<StudentProfileEntity>,
  )

  private data class RawStudentSnapshot(
    val records: List<AttendanceRecordEntity>,
    val profile: StudentProfileEntity?,
    val placements: List<PlacementEntity>,
    val establishments: List<EstablishmentEntity>,
    val latestLog: ActivityLogEntity?,
  )
}
