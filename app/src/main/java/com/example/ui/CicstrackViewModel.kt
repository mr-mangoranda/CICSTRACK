package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountActionResult
import com.example.data.AnnouncementSendResult
import com.example.data.AttendanceActionResult
import com.example.data.AuthResult
import com.example.data.AuthenticatedUser
import com.example.data.CicstrackRepository
import com.example.data.CoordinatorOverviewUiState
import com.example.data.CoordinatorProgramScope
import com.example.data.EstablishmentActionResult
import com.example.data.EvaluationSaveResult
import com.example.data.IssuedCredentials
import com.example.data.PasswordChangeResult
import com.example.data.PlacementAssignResult
import com.example.data.ProfileUpdateResult
import com.example.data.ProgramSettingsUpdateResult
import com.example.data.StudentAttendanceUiState
import com.example.data.StudentNotificationItem
import com.example.data.SupervisorOverviewUiState
import com.example.data.TaskLogUpdateResult
import com.example.data.local.CicstrackDatabase
import com.example.data.local.NotificationTargets
import com.example.data.local.UserRoles
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CicstrackScreen {
  data object Welcome : CicstrackScreen
  data object MonitorOjt : CicstrackScreen
  data object VerifiedAttendance : CicstrackScreen
  data object SignIn : CicstrackScreen
  data object StudentDashboard : CicstrackScreen
  data object Attendance : CicstrackScreen
  data object OjtProgress : CicstrackScreen
  data object HostTrainingEstablishment : CicstrackScreen
  data object Reports : CicstrackScreen
  data object ProfileSettings : CicstrackScreen
  data object Notifications : CicstrackScreen
  data object SupervisorDashboard : CicstrackScreen
  data object SupervisorAttendanceQueue : CicstrackScreen
  data class SupervisorReviewAttendance(
    val recordId: Long? = null,
    val returnScreen: CicstrackScreen = SupervisorAttendanceQueue,
  ) : CicstrackScreen
  data object SupervisorInterns : CicstrackScreen
  data class SupervisorInternDetails(
    val studentUserId: Long? = null,
    val returnScreen: CicstrackScreen = SupervisorInterns,
  ) : CicstrackScreen
  data class SupervisorEvaluateIntern(
    val studentUserId: Long? = null,
    val returnScreen: CicstrackScreen = SupervisorInternDetails(),
  ) : CicstrackScreen
  data object SupervisorReports : CicstrackScreen
  data object SupervisorProfileSettings : CicstrackScreen
  data object CoordinatorDashboard : CicstrackScreen
  data object CoordinatorAccounts : CicstrackScreen
  data class CoordinatorCreateAccount(
    val initialAccountType: CoordinatorAccountType = CoordinatorAccountType.Student,
    val returnScreen: CicstrackScreen = CoordinatorAccounts,
  ) : CicstrackScreen
  data object CoordinatorStudents : CicstrackScreen
  data class CoordinatorStudentDetails(
    val studentUserId: Long? = null,
    val returnScreen: CicstrackScreen = CoordinatorStudents,
  ) : CicstrackScreen
  data class CoordinatorPlacements(
    val preselectedStudentUserId: Long? = null,
    val returnScreen: CicstrackScreen = CoordinatorDashboard,
  ) : CicstrackScreen
  data object CoordinatorReports : CicstrackScreen
  data object CoordinatorProfileSettings : CicstrackScreen
  data class InProgress(
    val featureName: String = "",
    val previousScreen: CicstrackScreen = StudentDashboard,
  ) : CicstrackScreen
}

class CicstrackViewModel(
  application: Application,
) : AndroidViewModel(application) {
  private val repository: CicstrackRepository = CicstrackRepository(
    CicstrackDatabase.getInstance(application),
  )

  private val _currentScreen = MutableStateFlow<CicstrackScreen>(CicstrackScreen.Welcome)
  val currentScreen: StateFlow<CicstrackScreen> = _currentScreen.asStateFlow()

  private val _currentUser = MutableStateFlow<AuthenticatedUser?>(null)
  val currentUser: StateFlow<AuthenticatedUser?> = _currentUser.asStateFlow()

  private val _issuedCredentials = MutableStateFlow<IssuedCredentials?>(null)
  val issuedCredentials: StateFlow<IssuedCredentials?> = _issuedCredentials.asStateFlow()

  val coordinatorOverview: StateFlow<CoordinatorOverviewUiState> =
    repository.observeCoordinatorOverview().stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000L),
      initialValue = CoordinatorOverviewUiState(),
    )

  @OptIn(ExperimentalCoroutinesApi::class)
  val studentAttendance: StateFlow<StudentAttendanceUiState> =
    _currentUser
      .flatMapLatest { user ->
        if (user != null && user.role == UserRoles.STUDENT) {
          repository.observeStudentAttendance(user.userId)
        } else {
          flowOf(StudentAttendanceUiState())
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = StudentAttendanceUiState(),
      )

  @OptIn(ExperimentalCoroutinesApi::class)
  val studentNotifications: StateFlow<List<StudentNotificationItem>> =
    _currentUser
      .flatMapLatest { user ->
        if (user != null && user.role == UserRoles.STUDENT) {
          repository.observeStudentNotifications(user.userId)
        } else {
          flowOf(emptyList())
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList(),
      )

  @OptIn(ExperimentalCoroutinesApi::class)
  val supervisorOverview: StateFlow<SupervisorOverviewUiState> =
    _currentUser
      .flatMapLatest { user ->
        if (user != null && user.role == UserRoles.SUPERVISOR) {
          repository.observeSupervisorOverview(user.userId)
        } else {
          flowOf(SupervisorOverviewUiState())
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SupervisorOverviewUiState(),
      )

  private val _supervisorQueueFeedback = MutableStateFlow<String?>(null)
  val supervisorQueueFeedback: StateFlow<String?> = _supervisorQueueFeedback.asStateFlow()

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
    }
  }

  fun onWelcomeGetStartedClicked() {
    _currentScreen.value = CicstrackScreen.MonitorOjt
  }

  fun onMonitorOjtContinueClicked() {
    _currentScreen.value = CicstrackScreen.VerifiedAttendance
  }

  fun onMonitorOjtBackClicked() {
    _currentScreen.value = CicstrackScreen.Welcome
  }

  fun onVerifiedAttendanceGetStartedClicked() {
    _currentScreen.value = CicstrackScreen.SignIn
  }

  fun onVerifiedAttendanceBackClicked() {
    _currentScreen.value = CicstrackScreen.MonitorOjt
  }

  fun onSkipOnboardingClicked() {
    _currentScreen.value = CicstrackScreen.SignIn
  }

  /**
   * Authenticates against the local Room database for Student, Site Supervisor, and OJT Coordinator
   * accounts and routes to the matching role dashboard.
   */
  fun onSignInSubmitted(
    identifier: String,
    password: String,
    onResult: (Boolean, String?) -> Unit,
  ) {
    viewModelScope.launch {
      when (val result = repository.authenticate(identifier, password)) {
        is AuthResult.Success -> {
          _currentUser.value = result.user
          if (result.user.role == UserRoles.STUDENT) {
            repository.ensureStudentNotificationsSeeded(result.user.userId)
          }
          _currentScreen.value = when (result.user.role) {
            UserRoles.COORDINATOR -> CicstrackScreen.CoordinatorDashboard
            UserRoles.SUPERVISOR -> CicstrackScreen.SupervisorDashboard
            else -> CicstrackScreen.StudentDashboard
          }
          onResult(true, null)
        }
        is AuthResult.Error -> {
          onResult(false, result.message)
        }
      }
    }
  }

  fun onCreateStudentAccount(
    fullName: String,
    email: String,
    studentId: String,
    program: String,
    section: String,
    onResult: (AccountActionResult) -> Unit,
  ) {
    viewModelScope.launch {
      val result = repository.createStudentAccount(
        fullName = fullName,
        email = email,
        studentId = studentId,
        program = program,
        section = section,
      )
      if (result is AccountActionResult.Success) {
        _issuedCredentials.value = result.credentials
      }
      onResult(result)
    }
  }

  fun onCreateSupervisorAccount(
    fullName: String,
    email: String,
    establishmentName: String,
    department: String,
    position: String,
    onResult: (AccountActionResult) -> Unit,
  ) {
    viewModelScope.launch {
      val result = repository.createSupervisorAccount(
        fullName = fullName,
        email = email,
        establishmentName = establishmentName,
        department = department,
        position = position,
      )
      if (result is AccountActionResult.Success) {
        _issuedCredentials.value = result.credentials
      }
      onResult(result)
    }
  }

  fun onResetAccountTemporaryPassword(userId: Long) {
    viewModelScope.launch {
      val result = repository.resetTemporaryPassword(userId)
      if (result is AccountActionResult.Success) {
        _issuedCredentials.value = result.credentials
      }
    }
  }

  fun onDeleteManagedAccount(userId: Long) {
    viewModelScope.launch {
      repository.deleteAccount(userId)
    }
  }

  fun onDismissIssuedCredentials() {
    _issuedCredentials.value = null
  }

  fun onChangeCurrentUserPassword(
    currentPassword: String,
    newPassword: String,
    confirmPassword: String,
    onResult: (PasswordChangeResult) -> Unit,
  ) {
    val activeUser = _currentUser.value
    if (activeUser == null) {
      onResult(PasswordChangeResult.Error("No signed-in account found."))
      return
    }
    viewModelScope.launch {
      val result = repository.changePassword(
        userId = activeUser.userId,
        currentPassword = currentPassword,
        newPassword = newPassword,
        confirmPassword = confirmPassword,
      )
      if (result is PasswordChangeResult.Success) {
        _currentUser.value = repository.loadAuthenticatedUser(activeUser.userId)
      }
      onResult(result)
    }
  }

  fun onAssignPlacement(
    studentUserId: Long,
    establishmentId: Long,
    supervisorUserId: Long?,
    startDate: String,
    endDate: String,
    requiredHours: Int? = null,
    onResult: (PlacementAssignResult) -> Unit,
  ) {
    viewModelScope.launch {
      val result = repository.assignPlacement(
        studentUserId = studentUserId,
        establishmentId = establishmentId,
        supervisorUserId = supervisorUserId,
        startDate = startDate,
        endDate = endDate,
        requiredHours = requiredHours,
      )
      onResult(result)
    }
  }

  fun onSaveEstablishment(
    establishmentId: Long? = null,
    name: String,
    address: String,
    defaultDepartment: String,
    onResult: (EstablishmentActionResult) -> Unit,
  ) {
    viewModelScope.launch {
      val result = repository.saveEstablishment(
        establishmentId = establishmentId,
        name = name,
        address = address,
        defaultDepartment = defaultDepartment,
      )
      onResult(result)
    }
  }

  fun onSendCoordinatorAnnouncement(
    title: String,
    message: String,
    scope: CoordinatorProgramScope = CoordinatorProgramScope.All,
    targetStudentUserId: Long? = null,
    onResult: (AnnouncementSendResult) -> Unit,
  ) {
    viewModelScope.launch {
      val result = repository.sendCoordinatorAnnouncement(
        title = title,
        message = message,
        scope = scope,
        targetStudentUserId = targetStudentUserId,
      )
      onResult(result)
    }
  }

  fun onUpdateCoordinatorProfile(
    fullName: String,
    department: String,
    onResult: (ProfileUpdateResult) -> Unit,
  ) {
    val activeUser = _currentUser.value
    if (activeUser == null || activeUser.role != UserRoles.COORDINATOR) {
      onResult(ProfileUpdateResult.Error("Please sign in as an OJT Coordinator to update your profile."))
      return
    }
    viewModelScope.launch {
      val result = repository.updateCoordinatorProfile(
        userId = activeUser.userId,
        fullName = fullName,
        department = department,
      )
      if (result is ProfileUpdateResult.Success) {
        _currentUser.value = repository.loadAuthenticatedUser(activeUser.userId)
      }
      onResult(result)
    }
  }

  fun onUpdateCoordinatorNotificationPrefs(
    accountAndPlacement: Boolean,
    pendingEvaluations: Boolean,
    weeklyDigest: Boolean,
  ) {
    viewModelScope.launch {
      repository.updateCoordinatorNotificationPrefs(
        accountAndPlacement = accountAndPlacement,
        pendingEvaluations = pendingEvaluations,
        weeklyDigest = weeklyDigest,
      )
    }
  }

  fun onUpdateCoordinatorProgramSettings(
    academicTerm: String,
    programScope: String,
    defaultRequiredHours: Int,
    onResult: (ProgramSettingsUpdateResult) -> Unit,
  ) {
    viewModelScope.launch {
      val result = repository.updateCoordinatorProgramSettings(
        academicTerm = academicTerm,
        programScope = programScope,
        defaultRequiredHours = defaultRequiredHours,
      )
      onResult(result)
    }
  }

  fun onRecordStudentTimeIn(
    verificationMode: String,
    latitude: Double?,
    longitude: Double?,
    note: String?,
    onResult: (AttendanceActionResult) -> Unit,
  ) {
    val activeUser = _currentUser.value
    if (activeUser == null || activeUser.role != UserRoles.STUDENT) {
      onResult(AttendanceActionResult.Error("Please sign in as a student to record attendance."))
      return
    }
    viewModelScope.launch {
      val result = repository.recordStudentTimeIn(
        studentUserId = activeUser.userId,
        verificationMode = verificationMode,
        latitude = latitude,
        longitude = longitude,
        note = note,
      )
      onResult(result)
    }
  }

  fun onRecordStudentTimeOut(
    verificationMode: String,
    latitude: Double?,
    longitude: Double?,
    note: String?,
    taskLog: String? = null,
    onResult: (AttendanceActionResult) -> Unit,
  ) {
    val activeUser = _currentUser.value
    if (activeUser == null || activeUser.role != UserRoles.STUDENT) {
      onResult(AttendanceActionResult.Error("Please sign in as a student to record attendance."))
      return
    }
    viewModelScope.launch {
      val result = repository.recordStudentTimeOut(
        studentUserId = activeUser.userId,
        verificationMode = verificationMode,
        latitude = latitude,
        longitude = longitude,
        note = note,
        taskLog = taskLog,
      )
      onResult(result)
    }
  }

  fun onResubmitReturnedAttendance(
    recordId: Long,
    verificationMode: String,
    latitude: Double?,
    longitude: Double?,
    note: String?,
    taskLog: String? = null,
    onResult: (AttendanceActionResult) -> Unit,
  ) {
    val activeUser = _currentUser.value
    if (activeUser == null || activeUser.role != UserRoles.STUDENT) {
      onResult(AttendanceActionResult.Error("Please sign in as a student to re-submit attendance."))
      return
    }
    viewModelScope.launch {
      val result = repository.resubmitReturnedAttendance(
        recordId = recordId,
        studentUserId = activeUser.userId,
        verificationMode = verificationMode,
        latitude = latitude,
        longitude = longitude,
        note = note,
        taskLog = taskLog,
      )
      onResult(result)
    }
  }

  fun onUpdateAttendanceTaskLog(
    recordId: Long,
    taskLog: String,
    onResult: (TaskLogUpdateResult) -> Unit,
  ) {
    val activeUser = _currentUser.value
    if (activeUser == null || activeUser.role != UserRoles.STUDENT) {
      onResult(TaskLogUpdateResult.Error("Please sign in as a student to update task logs."))
      return
    }
    viewModelScope.launch {
      val result = repository.updateAttendanceTaskLog(
        recordId = recordId,
        studentUserId = activeUser.userId,
        taskLog = taskLog,
      )
      onResult(result)
    }
  }

  fun onUpdateStudentProfile(
    fullName: String,
    contactPhone: String,
    onResult: (ProfileUpdateResult) -> Unit,
  ) {
    val activeUser = _currentUser.value
    if (activeUser == null || activeUser.role != UserRoles.STUDENT) {
      onResult(ProfileUpdateResult.Error("Please sign in as a student to update your profile."))
      return
    }
    viewModelScope.launch {
      val result = repository.updateStudentProfile(
        userId = activeUser.userId,
        fullName = fullName,
        contactPhone = contactPhone,
      )
      if (result is ProfileUpdateResult.Success) {
        _currentUser.value = repository.loadAuthenticatedUser(activeUser.userId)
      }
      onResult(result)
    }
  }

  fun onStudentNotificationClicked(item: StudentNotificationItem) {
    viewModelScope.launch {
      if (!item.isRead) {
        repository.markStudentNotificationRead(item.id)
      }
    }
    _currentScreen.value = when (item.targetRoute) {
      NotificationTargets.REPORTS -> CicstrackScreen.Reports
      NotificationTargets.OJT_PROGRESS -> CicstrackScreen.OjtProgress
      NotificationTargets.HTE -> CicstrackScreen.HostTrainingEstablishment
      else -> CicstrackScreen.Attendance
    }
  }

  fun onMarkAllStudentNotificationsRead() {
    val activeUser = _currentUser.value ?: return
    if (activeUser.role != UserRoles.STUDENT) return
    viewModelScope.launch {
      repository.markAllStudentNotificationsRead(activeUser.userId)
    }
  }

  fun onApproveAttendanceRecord(
    recordId: Long,
    creditedHours: Int,
    supervisorNote: String?,
    onResult: (AttendanceActionResult) -> Unit,
  ) {
    val activeUser = _currentUser.value
    if (activeUser == null || activeUser.role != UserRoles.SUPERVISOR) {
      onResult(AttendanceActionResult.Error("Please sign in as a site supervisor to approve records."))
      return
    }
    viewModelScope.launch {
      val result = repository.approveAttendanceRecord(
        recordId = recordId,
        supervisorUserId = activeUser.userId,
        creditedHours = creditedHours,
        supervisorNote = supervisorNote,
      )
      if (result is AttendanceActionResult.Success) {
        _supervisorQueueFeedback.value = result.message
        onBackFromSupervisorReviewRecord()
      }
      onResult(result)
    }
  }

  fun onRequestAttendanceCorrection(
    recordId: Long,
    supervisorNote: String?,
    onResult: (AttendanceActionResult) -> Unit,
  ) {
    val activeUser = _currentUser.value
    if (activeUser == null || activeUser.role != UserRoles.SUPERVISOR) {
      onResult(AttendanceActionResult.Error("Please sign in as a site supervisor to return records."))
      return
    }
    viewModelScope.launch {
      val result = repository.requestAttendanceCorrection(
        recordId = recordId,
        supervisorUserId = activeUser.userId,
        supervisorNote = supervisorNote,
      )
      if (result is AttendanceActionResult.Success) {
        _supervisorQueueFeedback.value = result.message
        onBackFromSupervisorReviewRecord()
      }
      onResult(result)
    }
  }

  fun onClearSupervisorQueueFeedback() {
    _supervisorQueueFeedback.value = null
  }

  fun onSaveInternEvaluation(
    studentUserId: Long,
    overallRating: Int,
    communicationRating: String,
    technicalRating: String,
    professionalismRating: String,
    feedback: String,
    isDraft: Boolean,
    onResult: (EvaluationSaveResult) -> Unit,
  ) {
    val activeUser = _currentUser.value
    if (activeUser == null || activeUser.role != UserRoles.SUPERVISOR) {
      onResult(EvaluationSaveResult.Error("Please sign in as a site supervisor to evaluate interns."))
      return
    }
    viewModelScope.launch {
      val result = repository.saveInternEvaluation(
        studentUserId = studentUserId,
        supervisorUserId = activeUser.userId,
        overallRating = overallRating,
        communicationRating = communicationRating,
        technicalRating = technicalRating,
        professionalismRating = professionalismRating,
        feedback = feedback,
        isDraft = isDraft,
      )
      onResult(result)
    }
  }

  fun onUpdateSupervisorProfile(
    fullName: String,
    position: String,
    department: String,
    onResult: (ProfileUpdateResult) -> Unit,
  ) {
    val activeUser = _currentUser.value
    if (activeUser == null || activeUser.role != UserRoles.SUPERVISOR) {
      onResult(ProfileUpdateResult.Error("Please sign in as a site supervisor to update your profile."))
      return
    }
    viewModelScope.launch {
      val result = repository.updateSupervisorProfile(
        userId = activeUser.userId,
        fullName = fullName,
        position = position,
        department = department,
      )
      if (result is ProfileUpdateResult.Success) {
        _currentUser.value = repository.loadAuthenticatedUser(activeUser.userId)
      }
      onResult(result)
    }
  }

  fun onUpdateSupervisorNotificationPrefs(
    pendingAttendance: Boolean,
    evaluationReminders: Boolean,
    coordinatorUpdates: Boolean,
  ) {
    val activeUser = _currentUser.value ?: return
    if (activeUser.role != UserRoles.SUPERVISOR) return
    viewModelScope.launch {
      repository.updateSupervisorNotificationPrefs(
        userId = activeUser.userId,
        pendingAttendance = pendingAttendance,
        evaluationReminders = evaluationReminders,
        coordinatorUpdates = coordinatorUpdates,
      )
    }
  }

  fun onSignInBackClicked() {
    _currentScreen.value = CicstrackScreen.VerifiedAttendance
  }

  fun onStudentDashboardBackClicked() {
    onLogOutClicked()
  }

  fun onSupervisorDashboardBackClicked() {
    onLogOutClicked()
  }

  fun onCoordinatorDashboardBackClicked() {
    onLogOutClicked()
  }

  fun onNavigateToCoordinatorHome() {
    _currentScreen.value = CicstrackScreen.CoordinatorDashboard
  }

  fun onNavigateToCoordinatorAccounts() {
    _currentScreen.value = CicstrackScreen.CoordinatorAccounts
  }

  fun onNavigateToCoordinatorCreateAccount(
    initialAccountType: CoordinatorAccountType = CoordinatorAccountType.Student,
  ) {
    val current = _currentScreen.value
    val returnTo = if (current is CicstrackScreen.CoordinatorCreateAccount) {
      current.returnScreen
    } else {
      current
    }
    _currentScreen.value = CicstrackScreen.CoordinatorCreateAccount(
      initialAccountType = initialAccountType,
      returnScreen = returnTo,
    )
  }

  fun onBackFromCoordinatorCreateAccount() {
    val current = _currentScreen.value
    _currentScreen.value = if (current is CicstrackScreen.CoordinatorCreateAccount) {
      current.returnScreen
    } else {
      CicstrackScreen.CoordinatorAccounts
    }
  }

  fun onNavigateToCoordinatorStudents() {
    _currentScreen.value = CicstrackScreen.CoordinatorStudents
  }

  fun onNavigateToCoordinatorStudentDetails(studentUserId: Long? = null) {
    val current = _currentScreen.value
    val returnTo = if (current is CicstrackScreen.CoordinatorStudentDetails) {
      current.returnScreen
    } else {
      current
    }
    _currentScreen.value = CicstrackScreen.CoordinatorStudentDetails(
      studentUserId = studentUserId,
      returnScreen = returnTo,
    )
  }

  fun onBackFromCoordinatorStudentDetails() {
    val current = _currentScreen.value
    _currentScreen.value = if (current is CicstrackScreen.CoordinatorStudentDetails) {
      current.returnScreen
    } else {
      CicstrackScreen.CoordinatorStudents
    }
  }

  fun onNavigateToCoordinatorPlacements(preselectedStudentUserId: Long? = null) {
    val current = _currentScreen.value
    val returnTo = if (current is CicstrackScreen.CoordinatorPlacements) {
      current.returnScreen
    } else {
      current
    }
    _currentScreen.value = CicstrackScreen.CoordinatorPlacements(
      preselectedStudentUserId = preselectedStudentUserId,
      returnScreen = returnTo,
    )
  }

  fun onBackFromCoordinatorPlacements() {
    val current = _currentScreen.value
    _currentScreen.value = if (current is CicstrackScreen.CoordinatorPlacements) {
      current.returnScreen
    } else {
      CicstrackScreen.CoordinatorDashboard
    }
  }

  fun onNavigateToCoordinatorReports() {
    _currentScreen.value = CicstrackScreen.CoordinatorReports
  }

  fun onNavigateToCoordinatorProfile() {
    _currentScreen.value = CicstrackScreen.CoordinatorProfileSettings
  }

  fun onNavigateToHome() {
    _currentScreen.value = CicstrackScreen.StudentDashboard
  }

  fun onNavigateToSupervisorHome() {
    _currentScreen.value = CicstrackScreen.SupervisorDashboard
  }

  fun onNavigateToSupervisorAttendanceQueue() {
    _currentScreen.value = CicstrackScreen.SupervisorAttendanceQueue
  }

  fun onNavigateToSupervisorReviewRecord(recordId: Long?) {
    val current = _currentScreen.value
    val returnTo = if (current is CicstrackScreen.SupervisorReviewAttendance) {
      current.returnScreen
    } else {
      current
    }
    _currentScreen.value = CicstrackScreen.SupervisorReviewAttendance(
      recordId = recordId,
      returnScreen = returnTo,
    )
  }

  fun onBackFromSupervisorReviewRecord() {
    val current = _currentScreen.value
    _currentScreen.value = if (current is CicstrackScreen.SupervisorReviewAttendance) {
      current.returnScreen
    } else {
      CicstrackScreen.SupervisorAttendanceQueue
    }
  }

  fun onNavigateToSupervisorInterns() {
    _currentScreen.value = CicstrackScreen.SupervisorInterns
  }

  fun onNavigateToSupervisorInternDetails(studentUserId: Long) {
    val current = _currentScreen.value
    val returnTo = if (current is CicstrackScreen.SupervisorInternDetails) {
      current.returnScreen
    } else {
      current
    }
    _currentScreen.value = CicstrackScreen.SupervisorInternDetails(
      studentUserId = studentUserId,
      returnScreen = returnTo,
    )
  }

  fun onBackFromSupervisorInternDetails() {
    val current = _currentScreen.value
    _currentScreen.value = if (current is CicstrackScreen.SupervisorInternDetails) {
      current.returnScreen
    } else {
      CicstrackScreen.SupervisorInterns
    }
  }

  fun onNavigateToSupervisorEvaluateIntern(studentUserId: Long?) {
    val current = _currentScreen.value
    val returnTo = if (current is CicstrackScreen.SupervisorEvaluateIntern) {
      current.returnScreen
    } else {
      current
    }
    _currentScreen.value = CicstrackScreen.SupervisorEvaluateIntern(
      studentUserId = studentUserId,
      returnScreen = returnTo,
    )
  }

  fun onBackFromSupervisorEvaluateIntern() {
    val current = _currentScreen.value
    _currentScreen.value = if (current is CicstrackScreen.SupervisorEvaluateIntern) {
      current.returnScreen
    } else {
      CicstrackScreen.SupervisorInterns
    }
  }

  fun onNavigateToSupervisorReports() {
    _currentScreen.value = CicstrackScreen.SupervisorReports
  }

  fun onNavigateToSupervisorProfile() {
    _currentScreen.value = CicstrackScreen.SupervisorProfileSettings
  }

  fun onNavigateToAttendance() {
    _currentScreen.value = CicstrackScreen.Attendance
  }

  fun onNavigateToOjtProgress() {
    _currentScreen.value = CicstrackScreen.OjtProgress
  }

  fun onNavigateToMyCompany() {
    _currentScreen.value = CicstrackScreen.HostTrainingEstablishment
  }

  fun onNavigateToReports() {
    _currentScreen.value = CicstrackScreen.Reports
  }

  fun onNavigateToProfile() {
    _currentScreen.value = CicstrackScreen.ProfileSettings
  }

  fun onNavigateToNotifications() {
    _currentScreen.value = CicstrackScreen.Notifications
  }

  fun onLogOutClicked() {
    _currentUser.value = null
    _issuedCredentials.value = null
    _supervisorQueueFeedback.value = null
    _currentScreen.value = CicstrackScreen.SignIn
  }

  fun onOpenUnfinishedScreen(featureName: String) {
    val current = _currentScreen.value
    val returnTo = if (current is CicstrackScreen.InProgress) current.previousScreen else current
    _currentScreen.value = CicstrackScreen.InProgress(
      featureName = featureName,
      previousScreen = returnTo,
    )
  }

  fun onBackFromInProgress() {
    val current = _currentScreen.value
    _currentScreen.value = if (current is CicstrackScreen.InProgress) {
      current.previousScreen
    } else {
      CicstrackScreen.StudentDashboard
    }
  }
}
