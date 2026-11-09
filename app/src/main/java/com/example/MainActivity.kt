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
import com.example.ui.EmptyStateScreen
import com.example.ui.HostTrainingEstablishmentScreen
import com.example.ui.MonitorOjtScreen
import com.example.ui.NotificationsScreen
import com.example.ui.OjtProgressScreen
import com.example.ui.ProfileSettingsScreen
import com.example.ui.ReportsScreen
import com.example.ui.SignInScreen
import com.example.ui.StudentDashboardScreen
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
  val view = LocalView.current

  if (!view.isInEditMode) {
    // 01 / Welcome and 04 / Sign in have dark hero headers so status bar icons are white;
    // 02, 03, 05, 06, 09, 10, 11, 12, Notifications, and InProgress have light backgrounds so status bar icons are dark.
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
          onForgotPasswordClick = { viewModel.onOpenUnfinishedScreen("Forgot Password") },
          onBackClick = viewModel::onSignInBackClicked,
        )
      }
      CicstrackScreen.StudentDashboard -> {
        StudentDashboardScreen(
          onNavigateToAttendance = viewModel::onNavigateToAttendance,
          onNavigateToReports = viewModel::onNavigateToReports,
          onNavigateToProfile = viewModel::onNavigateToProfile,
          onNavigateToOjtProgress = viewModel::onNavigateToOjtProgress,
          onNavigateToMyCompany = viewModel::onNavigateToMyCompany,
          onNavigateToNotifications = viewModel::onNavigateToNotifications,
          onOpenUnfinishedScreen = viewModel::onOpenUnfinishedScreen,
          onBackClick = viewModel::onStudentDashboardBackClicked,
        )
      }
      CicstrackScreen.Attendance -> {
        AttendanceScreen(
          onNavigateToHome = viewModel::onNavigateToHome,
          onNavigateToReports = viewModel::onNavigateToReports,
          onNavigateToProfile = viewModel::onNavigateToProfile,
          onNavigateToNotifications = viewModel::onNavigateToNotifications,
          onOpenUnfinishedScreen = viewModel::onOpenUnfinishedScreen,
          onBackClick = viewModel::onNavigateToHome,
        )
      }
      CicstrackScreen.OjtProgress -> {
        OjtProgressScreen(
          onNavigateToHome = viewModel::onNavigateToHome,
          onNavigateToAttendance = viewModel::onNavigateToAttendance,
          onNavigateToReports = viewModel::onNavigateToReports,
          onNavigateToProfile = viewModel::onNavigateToProfile,
          onBackClick = viewModel::onNavigateToHome,
        )
      }
      CicstrackScreen.HostTrainingEstablishment -> {
        HostTrainingEstablishmentScreen(
          onNavigateToHome = viewModel::onNavigateToHome,
          onNavigateToAttendance = viewModel::onNavigateToAttendance,
          onNavigateToReports = viewModel::onNavigateToReports,
          onNavigateToProfile = viewModel::onNavigateToProfile,
          onOpenUnfinishedScreen = viewModel::onOpenUnfinishedScreen,
          onBackClick = viewModel::onNavigateToHome,
        )
      }
      CicstrackScreen.Reports -> {
        ReportsScreen(
          onNavigateToHome = viewModel::onNavigateToHome,
          onNavigateToAttendance = viewModel::onNavigateToAttendance,
          onNavigateToProfile = viewModel::onNavigateToProfile,
          onNavigateToNotifications = viewModel::onNavigateToNotifications,
          onOpenUnfinishedScreen = viewModel::onOpenUnfinishedScreen,
          onBackClick = viewModel::onNavigateToHome,
        )
      }
      CicstrackScreen.ProfileSettings -> {
        ProfileSettingsScreen(
          onNavigateToHome = viewModel::onNavigateToHome,
          onNavigateToAttendance = viewModel::onNavigateToAttendance,
          onNavigateToReports = viewModel::onNavigateToReports,
          onNavigateToNotifications = viewModel::onNavigateToNotifications,
          onLogOutClick = viewModel::onLogOutClicked,
          onOpenUnfinishedScreen = viewModel::onOpenUnfinishedScreen,
          onBackClick = viewModel::onNavigateToHome,
        )
      }
      CicstrackScreen.Notifications -> {
        NotificationsScreen(
          onBackToStudentDashboard = viewModel::onNavigateToHome,
        )
      }
      is CicstrackScreen.InProgress -> {
        EmptyStateScreen(
          featureName = screen.featureName,
          onBackClick = viewModel::onBackFromInProgress,
        )
      }
    }
  }
}
