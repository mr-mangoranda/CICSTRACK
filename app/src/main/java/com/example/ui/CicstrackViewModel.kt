package com.example.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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
  data class InProgress(
    val featureName: String = "",
    val previousScreen: CicstrackScreen = StudentDashboard,
  ) : CicstrackScreen
}

class CicstrackViewModel : ViewModel() {
  private val _currentScreen = MutableStateFlow<CicstrackScreen>(CicstrackScreen.Welcome)
  val currentScreen: StateFlow<CicstrackScreen> = _currentScreen.asStateFlow()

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

  fun onSignInSubmitted() {
    _currentScreen.value = CicstrackScreen.StudentDashboard
  }

  fun onSignInBackClicked() {
    _currentScreen.value = CicstrackScreen.VerifiedAttendance
  }

  fun onStudentDashboardBackClicked() {
    _currentScreen.value = CicstrackScreen.SignIn
  }

  fun onNavigateToHome() {
    _currentScreen.value = CicstrackScreen.StudentDashboard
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
