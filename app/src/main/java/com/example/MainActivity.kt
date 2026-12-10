package com.example

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AttendanceScreen
import com.example.ui.CicstrackScreen
import com.example.ui.CicstrackViewModel
import com.example.ui.CoordinatorAccountType
import com.example.ui.CoordinatorAccountsScreen
import com.example.ui.CoordinatorCreateAccountScreen
import com.example.ui.CoordinatorDashboardScreen
import com.example.ui.CoordinatorPlacementsScreen
import com.example.ui.CoordinatorProfileSettingsScreen
import com.example.ui.CoordinatorReportsScreen
import com.example.ui.CoordinatorStudentDetailsScreen
import com.example.ui.CoordinatorStudentsScreen
import com.example.ui.EmptyStateScreen
import com.example.ui.HostTrainingEstablishmentScreen
import com.example.ui.IssuedCredentialsDialog
import com.example.ui.MonitorOjtScreen
import com.example.ui.NotificationsScreen
import com.example.ui.OjtProgressScreen
import com.example.ui.ProfileSettingsScreen
import com.example.ui.ReportsScreen
import com.example.ui.SignInScreen
import com.example.ui.StudentDashboardScreen
import com.example.ui.SupervisorAttendanceQueueScreen
import com.example.ui.SupervisorDashboardScreen
import com.example.ui.SupervisorEvaluateInternScreen
import com.example.ui.SupervisorInternDetailsScreen
import com.example.ui.SupervisorInternsScreen
import com.example.ui.SupervisorProfileSettingsScreen
import com.example.ui.SupervisorReportsScreen
import com.example.ui.SupervisorReviewAttendanceScreen
import com.example.ui.VerifiedAttendanceScreen
import com.example.ui.WelcomeScreen
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )
    setContent {
      MyApplicationTheme {
        CicstrackApp()
      }
    }
  }
}

@Composable
fun CicstrackApp(
  viewModel: CicstrackViewModel = viewModel(),
) {
  val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
  val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
  val coordinatorOverview by viewModel.coordinatorOverview.collectAsStateWithLifecycle()
  val studentAttendance by viewModel.studentAttendance.collectAsStateWithLifecycle()
  val studentNotifications by viewModel.studentNotifications.collectAsStateWithLifecycle()
  val unreadStudentNotifications = studentNotifications.count { !it.isRead }
  val supervisorOverview by viewModel.supervisorOverview.collectAsStateWithLifecycle()
  val supervisorQueueFeedback by viewModel.supervisorQueueFeedback.collectAsStateWithLifecycle()
  val issuedCredentials by viewModel.issuedCredentials.collectAsStateWithLifecycle()
  val view = LocalView.current

  if (!view.isInEditMode) {
    // 01 / Welcome and 04 / Sign in have dark hero headers so status bar icons are white;
    // all other screens have light backgrounds (#F6F9FF / #FFFFFF) so status bar icons are dark.
    val useDarkStatusBarIcons =
      currentScreen is CicstrackScreen.MonitorOjt ||
        currentScreen is CicstrackScreen.VerifiedAttendance ||
        currentScreen is CicstrackScreen.StudentDashboard ||
        currentScreen is CicstrackScreen.Attendance ||
        currentScreen is CicstrackScreen.OjtProgress ||
        currentScreen is CicstrackScreen.HostTrainingEstablishment ||
        currentScreen is CicstrackScreen.Reports ||
        currentScreen is CicstrackScreen.ProfileSettings ||
        currentScreen is CicstrackScreen.Notifications ||
        currentScreen is CicstrackScreen.SupervisorDashboard ||
        currentScreen is CicstrackScreen.SupervisorAttendanceQueue ||
        currentScreen is CicstrackScreen.SupervisorReviewAttendance ||
        currentScreen is CicstrackScreen.SupervisorInterns ||
        currentScreen is CicstrackScreen.SupervisorInternDetails ||
        currentScreen is CicstrackScreen.SupervisorEvaluateIntern ||
        currentScreen is CicstrackScreen.SupervisorReports ||
        currentScreen is CicstrackScreen.SupervisorProfileSettings ||
        currentScreen is CicstrackScreen.CoordinatorDashboard ||
        currentScreen is CicstrackScreen.CoordinatorAccounts ||
        currentScreen is CicstrackScreen.CoordinatorCreateAccount ||
        currentScreen is CicstrackScreen.CoordinatorStudents ||
        currentScreen is CicstrackScreen.CoordinatorStudentDetails ||
        currentScreen is CicstrackScreen.CoordinatorPlacements ||
        currentScreen is CicstrackScreen.CoordinatorReports ||
        currentScreen is CicstrackScreen.CoordinatorProfileSettings ||
        currentScreen is CicstrackScreen.InProgress
    val useDarkNavBarIcons =
      currentScreen is CicstrackScreen.MonitorOjt ||
        currentScreen is CicstrackScreen.VerifiedAttendance ||
        currentScreen is CicstrackScreen.SignIn ||
        currentScreen is CicstrackScreen.StudentDashboard ||
        currentScreen is CicstrackScreen.Attendance ||
        currentScreen is CicstrackScreen.OjtProgress ||
        currentScreen is CicstrackScreen.HostTrainingEstablishment ||
        currentScreen is CicstrackScreen.Reports ||
        currentScreen is CicstrackScreen.ProfileSettings ||
        currentScreen is CicstrackScreen.Notifications ||
        currentScreen is CicstrackScreen.SupervisorDashboard ||
        currentScreen is CicstrackScreen.SupervisorAttendanceQueue ||
        currentScreen is CicstrackScreen.SupervisorReviewAttendance ||
        currentScreen is CicstrackScreen.SupervisorInterns ||
        currentScreen is CicstrackScreen.SupervisorInternDetails ||
        currentScreen is CicstrackScreen.SupervisorEvaluateIntern ||
        currentScreen is CicstrackScreen.SupervisorReports ||
        currentScreen is CicstrackScreen.SupervisorProfileSettings ||
        currentScreen is CicstrackScreen.CoordinatorDashboard ||
        currentScreen is CicstrackScreen.CoordinatorAccounts ||
        currentScreen is CicstrackScreen.CoordinatorCreateAccount ||
        currentScreen is CicstrackScreen.CoordinatorStudents ||
        currentScreen is CicstrackScreen.CoordinatorStudentDetails ||
        currentScreen is CicstrackScreen.CoordinatorPlacements ||
        currentScreen is CicstrackScreen.CoordinatorReports ||
        currentScreen is CicstrackScreen.CoordinatorProfileSettings ||
        currentScreen is CicstrackScreen.InProgress
    SideEffect {
      val window = (view.context as? Activity)?.window ?: return@SideEffect
      val insetsController = WindowCompat.getInsetsController(window, view)
      insetsController.isAppearanceLightStatusBars = useDarkStatusBarIcons
      insetsController.isAppearanceLightNavigationBars = useDarkNavBarIcons
    }
  }

  // Instantaneous state switching over a solid background eliminates any alpha crossfade blink or black flash.
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(DashboardBg)
  ) {
    when (val screen = currentScreen) {
      CicstrackScreen.Welcome -> {
        WelcomeScreen(
          onGetStartedClick = viewModel::onWelcomeGetStartedClicked,
        )
      }
      CicstrackScreen.MonitorOjt -> {
        MonitorOjtScreen(
          onContinueClick = viewModel::onMonitorOjtContinueClicked,
          onSkipClick = viewModel::onSkipOnboardingClicked,
          onBackClick = viewModel::onMonitorOjtBackClicked,
        )
      }
      CicstrackScreen.VerifiedAttendance -> {
        VerifiedAttendanceScreen(
          onGetStartedClick = viewModel::onVerifiedAttendanceGetStartedClicked,
          onSkipClick = viewModel::onSkipOnboardingClicked,
          onBackClick = viewModel::onVerifiedAttendanceBackClicked,
        )
      }
      CicstrackScreen.SignIn -> {
        SignInScreen(
          onSignInClick = viewModel::onSignInSubmitted,
          onBackClick = viewModel::onSignInBackClicked,
        )
      }
      CicstrackScreen.StudentDashboard -> {
        StudentDashboardScreen(
          currentUser = currentUser,
          attendanceState = studentAttendance,
          unreadNotificationCount = unreadStudentNotifications,
          onNavigateToAttendance = viewModel::onNavigateToAttendance,
          onNavigateToReports = viewModel::onNavigateToReports,
          onNavigateToProfile = viewModel::onNavigateToProfile,
          onNavigateToOjtProgress = viewModel::onNavigateToOjtProgress,
          onNavigateToMyCompany = viewModel::onNavigateToMyCompany,
          onNavigateToNotifications = viewModel::onNavigateToNotifications,
          onBackClick = viewModel::onStudentDashboardBackClicked,
        )
      }
      CicstrackScreen.Attendance -> {
        AttendanceScreen(
          attendanceState = studentAttendance,
          onRecordTimeIn = viewModel::onRecordStudentTimeIn,
          onRecordTimeOut = viewModel::onRecordStudentTimeOut,
          onResubmitReturnedAttendance = viewModel::onResubmitReturnedAttendance,
          onUpdateTaskLog = viewModel::onUpdateAttendanceTaskLog,
          onNavigateToHome = viewModel::onNavigateToHome,
          onNavigateToReports = viewModel::onNavigateToReports,
          onNavigateToProfile = viewModel::onNavigateToProfile,
          onNavigateToNotifications = viewModel::onNavigateToNotifications,
          onBackClick = viewModel::onNavigateToHome,
        )
      }
      CicstrackScreen.OjtProgress -> {
        OjtProgressScreen(
          attendanceState = studentAttendance,
          onNavigateToHome = viewModel::onNavigateToHome,
          onNavigateToAttendance = viewModel::onNavigateToAttendance,
          onNavigateToReports = viewModel::onNavigateToReports,
          onNavigateToProfile = viewModel::onNavigateToProfile,
          onBackClick = viewModel::onNavigateToHome,
        )
      }
      CicstrackScreen.HostTrainingEstablishment -> {
        HostTrainingEstablishmentScreen(
          attendanceState = studentAttendance,
          onNavigateToHome = viewModel::onNavigateToHome,
          onNavigateToAttendance = viewModel::onNavigateToAttendance,
          onNavigateToReports = viewModel::onNavigateToReports,
          onNavigateToProfile = viewModel::onNavigateToProfile,
          onBackClick = viewModel::onNavigateToHome,
        )
      }
      CicstrackScreen.Reports -> {
        ReportsScreen(
          currentUser = currentUser,
          attendanceState = studentAttendance,
          unreadNotificationCount = unreadStudentNotifications,
          onNavigateToHome = viewModel::onNavigateToHome,
          onNavigateToAttendance = viewModel::onNavigateToAttendance,
          onNavigateToProfile = viewModel::onNavigateToProfile,
          onNavigateToNotifications = viewModel::onNavigateToNotifications,
          onBackClick = viewModel::onNavigateToHome,
        )
      }
      CicstrackScreen.ProfileSettings -> {
        ProfileSettingsScreen(
          currentUser = currentUser,
          attendanceState = studentAttendance,
          unreadNotificationCount = unreadStudentNotifications,
          onUpdateProfile = viewModel::onUpdateStudentProfile,
          onChangePassword = viewModel::onChangeCurrentUserPassword,
          onNavigateToHome = viewModel::onNavigateToHome,
          onNavigateToAttendance = viewModel::onNavigateToAttendance,
          onNavigateToReports = viewModel::onNavigateToReports,
          onNavigateToNotifications = viewModel::onNavigateToNotifications,
          onLogOutClick = viewModel::onLogOutClicked,
          onBackClick = viewModel::onNavigateToHome,
        )
      }
      CicstrackScreen.Notifications -> {
        NotificationsScreen(
          notifications = studentNotifications,
          onNotificationClick = viewModel::onStudentNotificationClicked,
          onMarkAllRead = viewModel::onMarkAllStudentNotificationsRead,
          onBackToStudentDashboard = viewModel::onNavigateToHome,
        )
      }
      CicstrackScreen.SupervisorDashboard -> {
        SupervisorDashboardScreen(
          currentUser = currentUser,
          overview = supervisorOverview,
          onNavigateToAttendanceQueue = viewModel::onNavigateToSupervisorAttendanceQueue,
          onNavigateToInterns = viewModel::onNavigateToSupervisorInterns,
          onNavigateToEvaluateIntern = {
            val targetIntern = supervisorOverview.nextInternToEvaluate
            if (targetIntern != null) {
              viewModel.onNavigateToSupervisorEvaluateIntern(targetIntern.userId)
            } else {
              viewModel.onNavigateToSupervisorInterns()
            }
          },
          onNavigateToReports = viewModel::onNavigateToSupervisorReports,
          onNavigateToProfile = viewModel::onNavigateToSupervisorProfile,
          onBackClick = viewModel::onSupervisorDashboardBackClicked,
        )
      }
      CicstrackScreen.SupervisorAttendanceQueue -> {
        SupervisorAttendanceQueueScreen(
          overview = supervisorOverview,
          feedbackBanner = supervisorQueueFeedback,
          onDismissFeedback = viewModel::onClearSupervisorQueueFeedback,
          onNavigateToHome = viewModel::onNavigateToSupervisorHome,
          onNavigateToReviewRecord = { recordId ->
            viewModel.onClearSupervisorQueueFeedback()
            viewModel.onNavigateToSupervisorReviewRecord(recordId)
          },
          onNavigateToReports = viewModel::onNavigateToSupervisorReports,
          onNavigateToProfile = viewModel::onNavigateToSupervisorProfile,
          onBackClick = viewModel::onNavigateToSupervisorHome,
        )
      }
      is CicstrackScreen.SupervisorReviewAttendance -> {
        val selectedRecord = screen.recordId?.let { supervisorOverview.findRecordById(it) }
          ?: supervisorOverview.pendingRecords.firstOrNull()
        SupervisorReviewAttendanceScreen(
          record = selectedRecord,
          establishmentName = supervisorOverview.establishmentName,
          establishmentAddress = supervisorOverview.establishmentAddress,
          onApproveAttendance = viewModel::onApproveAttendanceRecord,
          onRequestCorrection = viewModel::onRequestAttendanceCorrection,
          onBackToQueue = viewModel::onBackFromSupervisorReviewRecord,
          onNavigateToHome = viewModel::onNavigateToSupervisorHome,
          onNavigateToAttendanceQueue = viewModel::onNavigateToSupervisorAttendanceQueue,
          onNavigateToReports = viewModel::onNavigateToSupervisorReports,
          onNavigateToProfile = viewModel::onNavigateToSupervisorProfile,
        )
      }
      CicstrackScreen.SupervisorInterns -> {
        SupervisorInternsScreen(
          overview = supervisorOverview,
          onNavigateToHome = viewModel::onNavigateToSupervisorHome,
          onNavigateToAttendanceQueue = viewModel::onNavigateToSupervisorAttendanceQueue,
          onNavigateToInternDetails = viewModel::onNavigateToSupervisorInternDetails,
          onNavigateToReports = viewModel::onNavigateToSupervisorReports,
          onNavigateToProfile = viewModel::onNavigateToSupervisorProfile,
          onBackClick = viewModel::onNavigateToSupervisorHome,
        )
      }
      is CicstrackScreen.SupervisorInternDetails -> {
        val selectedIntern = supervisorOverview.findInternById(screen.studentUserId)
          ?: supervisorOverview.interns.firstOrNull()
        val internRecords = selectedIntern?.let {
          supervisorOverview.recordsForIntern(it.userId)
        }.orEmpty()
        SupervisorInternDetailsScreen(
          intern = selectedIntern,
          records = internRecords,
          onNavigateToHome = viewModel::onNavigateToSupervisorHome,
          onNavigateToAttendanceQueue = viewModel::onNavigateToSupervisorAttendanceQueue,
          onNavigateToReports = viewModel::onNavigateToSupervisorReports,
          onNavigateToProfile = viewModel::onNavigateToSupervisorProfile,
          onReviewAttendanceRecord = { recordId ->
            viewModel.onClearSupervisorQueueFeedback()
            viewModel.onNavigateToSupervisorReviewRecord(recordId)
          },
          onEvaluateInternClick = { studentUserId ->
            viewModel.onNavigateToSupervisorEvaluateIntern(studentUserId)
          },
          onBackClick = viewModel::onBackFromSupervisorInternDetails,
        )
      }
      is CicstrackScreen.SupervisorEvaluateIntern -> {
        val targetIntern = supervisorOverview.findInternById(screen.studentUserId)
          ?: supervisorOverview.nextInternToEvaluate
        SupervisorEvaluateInternScreen(
          intern = targetIntern,
          establishmentName = supervisorOverview.establishmentName,
          onSaveEvaluation = viewModel::onSaveInternEvaluation,
          onBackClick = viewModel::onBackFromSupervisorEvaluateIntern,
          onNavigateToHome = viewModel::onNavigateToSupervisorHome,
          onNavigateToAttendanceQueue = viewModel::onNavigateToSupervisorAttendanceQueue,
          onNavigateToReports = viewModel::onNavigateToSupervisorReports,
          onNavigateToProfile = viewModel::onNavigateToSupervisorProfile,
        )
      }
      CicstrackScreen.SupervisorReports -> {
        SupervisorReportsScreen(
          currentUser = currentUser,
          overview = supervisorOverview,
          onNavigateToHome = viewModel::onNavigateToSupervisorHome,
          onNavigateToAttendanceQueue = viewModel::onNavigateToSupervisorAttendanceQueue,
          onNavigateToProfile = viewModel::onNavigateToSupervisorProfile,
          onBackClick = viewModel::onNavigateToSupervisorHome,
        )
      }
      CicstrackScreen.SupervisorProfileSettings -> {
        SupervisorProfileSettingsScreen(
          currentUser = currentUser,
          overview = supervisorOverview,
          onUpdateProfile = viewModel::onUpdateSupervisorProfile,
          onUpdateNotificationPrefs = viewModel::onUpdateSupervisorNotificationPrefs,
          onChangePassword = viewModel::onChangeCurrentUserPassword,
          onNavigateToHome = viewModel::onNavigateToSupervisorHome,
          onNavigateToAttendanceQueue = viewModel::onNavigateToSupervisorAttendanceQueue,
          onNavigateToReports = viewModel::onNavigateToSupervisorReports,
          onNavigateToInterns = viewModel::onNavigateToSupervisorInterns,
          onLogOutClick = viewModel::onLogOutClicked,
          onBackClick = viewModel::onNavigateToSupervisorHome,
        )
      }
      CicstrackScreen.CoordinatorDashboard -> {
        CoordinatorDashboardScreen(
          overview = coordinatorOverview,
          coordinatorFirstName = currentUser?.firstName ?: "Ana",
          onSendAnnouncement = viewModel::onSendCoordinatorAnnouncement,
          onNavigateToAccounts = viewModel::onNavigateToCoordinatorAccounts,
          onNavigateToCreateAccount = {
            viewModel.onNavigateToCoordinatorCreateAccount(CoordinatorAccountType.Student)
          },
          onNavigateToStudents = viewModel::onNavigateToCoordinatorStudents,
          onNavigateToPlacements = { viewModel.onNavigateToCoordinatorPlacements() },
          onNavigateToLatestStudent = { studentId ->
            viewModel.onNavigateToCoordinatorStudentDetails(
              studentId ?: coordinatorOverview.students.firstOrNull()?.userId,
            )
          },
          onNavigateToReports = viewModel::onNavigateToCoordinatorReports,
          onNavigateToProfile = viewModel::onNavigateToCoordinatorProfile,
          onBackClick = viewModel::onCoordinatorDashboardBackClicked,
        )
      }
      CicstrackScreen.CoordinatorAccounts -> {
        CoordinatorAccountsScreen(
          overview = coordinatorOverview,
          onNavigateToHome = viewModel::onNavigateToCoordinatorHome,
          onNavigateToCreateAccount = viewModel::onNavigateToCoordinatorCreateAccount,
          onNavigateToPlacements = { studentUserId ->
            viewModel.onNavigateToCoordinatorPlacements(studentUserId)
          },
          onResetTemporaryPassword = viewModel::onResetAccountTemporaryPassword,
          onDeleteAccount = viewModel::onDeleteManagedAccount,
          onNavigateToReports = viewModel::onNavigateToCoordinatorReports,
          onNavigateToProfile = viewModel::onNavigateToCoordinatorProfile,
          onBackClick = viewModel::onNavigateToCoordinatorHome,
        )
      }
      is CicstrackScreen.CoordinatorCreateAccount -> {
        CoordinatorCreateAccountScreen(
          initialAccountType = screen.initialAccountType,
          establishments = coordinatorOverview.establishments,
          onCreateStudentAccount = viewModel::onCreateStudentAccount,
          onCreateSupervisorAccount = viewModel::onCreateSupervisorAccount,
          onNavigateToHome = viewModel::onNavigateToCoordinatorHome,
          onNavigateToAccounts = viewModel::onNavigateToCoordinatorAccounts,
          onNavigateToReports = viewModel::onNavigateToCoordinatorReports,
          onNavigateToProfile = viewModel::onNavigateToCoordinatorProfile,
          onBackClick = viewModel::onBackFromCoordinatorCreateAccount,
        )
      }
      CicstrackScreen.CoordinatorStudents -> {
        CoordinatorStudentsScreen(
          overview = coordinatorOverview,
          onNavigateToHome = viewModel::onNavigateToCoordinatorHome,
          onNavigateToAccounts = viewModel::onNavigateToCoordinatorAccounts,
          onNavigateToStudentDetails = { studentUserId ->
            viewModel.onNavigateToCoordinatorStudentDetails(studentUserId)
          },
          onNavigateToPlacements = { studentUserId ->
            viewModel.onNavigateToCoordinatorPlacements(studentUserId)
          },
          onNavigateToReports = viewModel::onNavigateToCoordinatorReports,
          onNavigateToProfile = viewModel::onNavigateToCoordinatorProfile,
          onBackClick = viewModel::onNavigateToCoordinatorHome,
        )
      }
      is CicstrackScreen.CoordinatorStudentDetails -> {
        val selectedStudent = coordinatorOverview.students.firstOrNull {
          it.userId == screen.studentUserId
        } ?: coordinatorOverview.students.firstOrNull()
        val studentRecords = selectedStudent?.let {
          coordinatorOverview.recordsForStudent(it.userId)
        }.orEmpty()
        val studentEvaluation = selectedStudent?.let {
          coordinatorOverview.evaluationForStudent(it.userId)
        }
        CoordinatorStudentDetailsScreen(
          student = selectedStudent,
          records = studentRecords,
          evaluation = studentEvaluation,
          onAssignOrUpdatePlacement = { studentUserId ->
            viewModel.onNavigateToCoordinatorPlacements(studentUserId)
          },
          onSendNotice = viewModel::onSendCoordinatorAnnouncement,
          onNavigateToHome = viewModel::onNavigateToCoordinatorHome,
          onNavigateToAccounts = viewModel::onNavigateToCoordinatorAccounts,
          onNavigateToReports = viewModel::onNavigateToCoordinatorReports,
          onNavigateToProfile = viewModel::onNavigateToCoordinatorProfile,
          onBackClick = viewModel::onBackFromCoordinatorStudentDetails,
        )
      }
      is CicstrackScreen.CoordinatorPlacements -> {
        CoordinatorPlacementsScreen(
          overview = coordinatorOverview,
          preselectedStudentUserId = screen.preselectedStudentUserId,
          onAssignPlacement = viewModel::onAssignPlacement,
          onSaveEstablishment = viewModel::onSaveEstablishment,
          onNavigateToHome = viewModel::onNavigateToCoordinatorHome,
          onNavigateToAccounts = viewModel::onNavigateToCoordinatorAccounts,
          onNavigateToReports = viewModel::onNavigateToCoordinatorReports,
          onNavigateToProfile = viewModel::onNavigateToCoordinatorProfile,
          onBackClick = viewModel::onBackFromCoordinatorPlacements,
        )
      }
      CicstrackScreen.CoordinatorReports -> {
        CoordinatorReportsScreen(
          currentUser = currentUser,
          overview = coordinatorOverview,
          onNavigateToHome = viewModel::onNavigateToCoordinatorHome,
          onNavigateToAccounts = viewModel::onNavigateToCoordinatorAccounts,
          onNavigateToProfile = viewModel::onNavigateToCoordinatorProfile,
          onBackClick = viewModel::onNavigateToCoordinatorHome,
        )
      }
      CicstrackScreen.CoordinatorProfileSettings -> {
        CoordinatorProfileSettingsScreen(
          currentUser = currentUser,
          settings = coordinatorOverview.settings,
          onUpdateProfile = viewModel::onUpdateCoordinatorProfile,
          onUpdateNotificationPrefs = viewModel::onUpdateCoordinatorNotificationPrefs,
          onUpdateProgramSettings = viewModel::onUpdateCoordinatorProgramSettings,
          onChangePassword = viewModel::onChangeCurrentUserPassword,
          onNavigateToHome = viewModel::onNavigateToCoordinatorHome,
          onNavigateToAccounts = viewModel::onNavigateToCoordinatorAccounts,
          onNavigateToReports = viewModel::onNavigateToCoordinatorReports,
          onLogOutClick = viewModel::onLogOutClicked,
          onBackClick = viewModel::onNavigateToCoordinatorHome,
        )
      }
      is CicstrackScreen.InProgress -> {
        EmptyStateScreen(
          featureName = screen.featureName,
          onBackClick = viewModel::onBackFromInProgress,
        )
      }
    }

    issuedCredentials?.let { creds ->
      IssuedCredentialsDialog(
        credentials = creds,
        onDismiss = viewModel::onDismissIssuedCredentials,
      )
    }
  }
}
