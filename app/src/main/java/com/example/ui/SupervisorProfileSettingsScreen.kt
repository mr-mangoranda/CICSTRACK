package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AuthenticatedUser
import com.example.data.PasswordChangeResult
import com.example.data.ProfileUpdateResult
import com.example.data.SupervisorOverviewUiState
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardCheckInGreen
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.HistoryPresentBadgeBg
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBodyGray
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SupervisorLogoutBg
import com.example.ui.theme.SupervisorLogoutText

/**
 * SS 10 / Profile & settings Screen (Site Supervisor)
 * Live Room-backed Site Supervisor profile, editable display name/position/department,
 * persistent notification preference toggles, Help & Support guide, and Contact OJT Coordinator modal.
 */
@Composable
fun SupervisorProfileSettingsScreen(
  currentUser: AuthenticatedUser? = null,
  overview: SupervisorOverviewUiState = SupervisorOverviewUiState(),
  onUpdateProfile: (
    fullName: String,
    position: String,
    department: String,
    onResult: (ProfileUpdateResult) -> Unit,
  ) -> Unit = { _, _, _, _ -> },
  onUpdateNotificationPrefs: (
    pendingAttendance: Boolean,
    evaluationReminders: Boolean,
    coordinatorUpdates: Boolean,
  ) -> Unit = { _, _, _ -> },
  onChangePassword: (
    currentPassword: String,
    newPassword: String,
    confirmPassword: String,
    onResult: (PasswordChangeResult) -> Unit,
  ) -> Unit = { _, _, _, _ -> },
  onNavigateToHome: () -> Unit,
  onNavigateToAttendanceQueue: () -> Unit,
  onNavigateToReports: () -> Unit,
  onNavigateToInterns: () -> Unit,
  onLogOutClick: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  var showEditProfileDialog by rememberSaveable { mutableStateOf(false) }
  var showChangePasswordDialog by rememberSaveable { mutableStateOf(false) }
  var showAccountInfoDialog by rememberSaveable { mutableStateOf(false) }
  var showNotificationPrefsDialog by rememberSaveable { mutableStateOf(false) }
  var showHelpSupportDialog by rememberSaveable { mutableStateOf(false) }
  var showContactCoordinatorDialog by rememberSaveable { mutableStateOf(false) }
  var statusFeedback by rememberSaveable { mutableStateOf<String?>(null) }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("supervisor_profile_settings_root")
  ) {
    val isCompactDevice = maxHeight < 780.dp || maxWidth < 360.dp
    val horizontalPad = if (maxWidth < 360.dp) 16.dp else 24.dp
    val topPad = if (isCompactDevice) 14.dp else 20.dp
    val sectionGapDp = 8.dp

    Box(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.statusBars)
        .padding(bottom = 72.dp),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .verticalScroll(scrollState)
          .padding(horizontal = horizontalPad)
          .padding(top = topPad, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 342.dp),
          verticalArrangement = Arrangement.spacedBy(sectionGapDp),
        ) {
          // 0. Page title
          Text(
            text = stringResource(id = R.string.ss_profile_page_title),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 24.sp,
              lineHeight = 34.sp,
            ),
            color = DashboardTextPrimary,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 34.dp)
              .testTag("ss_profile_title"),
          )

          statusFeedback?.let { feedback ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(HistoryPresentBadgeBg)
                .clickable { statusFeedback = null }
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("ss_profile_feedback_banner"),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = feedback,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                ),
                color = DashboardCheckInGreen,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = "Dismiss",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 11.sp,
                ),
                color = DashboardCheckInGreen,
              )
            }
          }

          // 1. Supervisor identity card
          val editProfileTitle = stringResource(id = R.string.ss_profile_edit_cta)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 158.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(horizontal = 18.dp, vertical = 12.dp)
              .testTag("ss_profile_identity_card"),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = stringResource(id = R.string.ss_profile_role_label),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 14.sp,
              ),
              color = OnboardingBrandBlue,
            )

            Text(
              text = currentUser?.fullName ?: stringResource(id = R.string.ss_profile_name),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 31.sp,
              ),
              color = DashboardTextPrimary,
            )

            val roleMeta = if (currentUser != null) {
              val pos = currentUser.position?.takeIf { it.isNotBlank() }
              val dept = currentUser.department ?: "IT & Development"
              val company = currentUser.establishmentName ?: overview.establishmentName
              if (pos != null) "$pos · $dept · $company" else "$dept · $company"
            } else {
              stringResource(id = R.string.ss_profile_department_company)
            }
            Text(
              text = roleMeta,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 17.sp,
              ),
              color = OnboardingBodyGray,
              modifier = Modifier.fillMaxWidth(),
            )

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(DashboardSoftBlueSurface)
                .clickable(enabled = currentUser != null) { showEditProfileDialog = true }
                .padding(12.dp)
                .testTag("ss_profile_edit_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = editProfileTitle,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 13.sp,
                  lineHeight = 18.sp,
                  textAlign = TextAlign.Center,
                ),
                color = OnboardingBrandBlue,
              )
            }
          }

          // 2. Account preferences card
          val accountInfoTitle = stringResource(id = R.string.ss_profile_account_info)
          val notificationsTitle = stringResource(id = R.string.ss_profile_notifications)
          val privacyTitle = stringResource(id = R.string.ss_profile_privacy_security)
          val languageTitle = stringResource(id = R.string.ss_profile_language)
          val chevronText = stringResource(id = R.string.ss_profile_chevron)

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(horizontal = 18.dp, vertical = 12.dp)
              .testTag("ss_profile_account_preferences_card"),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            SupervisorPreferenceRow(
              label = accountInfoTitle,
              trailingText = chevronText,
              onClick = { showAccountInfoDialog = true },
              modifier = Modifier.testTag("ss_profile_row_account_info"),
            )

            SupervisorPreferenceRow(
              label = notificationsTitle,
              trailingText = overview.notificationPrefs.statusSummary,
              onClick = { showNotificationPrefsDialog = true },
              modifier = Modifier.testTag("ss_profile_row_notifications"),
            )

            SupervisorPreferenceRow(
              label = privacyTitle,
              trailingText = chevronText,
              onClick = { showChangePasswordDialog = true },
              modifier = Modifier.testTag("ss_profile_row_privacy"),
            )

            SupervisorStaticPreferenceRow(
              label = languageTitle,
              trailingText = stringResource(id = R.string.ss_profile_language_static),
              modifier = Modifier.testTag("ss_profile_row_language"),
            )
          }

          // 3. Training establishment card (live)
          val liveInternCount = if (overview.establishmentId != 0L) {
            overview.activeInternCount
          } else {
            currentUser?.assignedInternCount ?: 0
          }
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 120.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .clickable(onClick = onNavigateToInterns)
              .padding(horizontal = 18.dp, vertical = 12.dp)
              .testTag("ss_profile_establishment_card"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = stringResource(id = R.string.ss_profile_establishment_label),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 14.sp,
              ),
              color = OnboardingBodyGray,
            )

            Text(
              text = currentUser?.establishmentName ?: overview.establishmentName,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
                lineHeight = 24.sp,
              ),
              color = DashboardTextPrimary,
            )

            Text(
              text = currentUser?.establishmentAddress ?: overview.establishmentAddress,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 17.sp,
              ),
              color = OnboardingBodyGray,
              modifier = Modifier.fillMaxWidth(),
            )

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 17.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(id = R.string.ss_profile_assigned_interns_label),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = OnboardingBodyGray,
              )

              Text(
                text = "$liveInternCount active  ›",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = OnboardingBrandBlue,
              )
            }
          }

          // 4. Support card (live modals)
          val helpSupportTitle = stringResource(id = R.string.ss_profile_help_support)
          val contactCoordinatorTitle = stringResource(id = R.string.ss_profile_contact_coordinator)

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(horizontal = 18.dp, vertical = 10.dp)
              .testTag("ss_profile_support_card"),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            SupervisorPreferenceRow(
              label = helpSupportTitle,
              trailingText = chevronText,
              onClick = { showHelpSupportDialog = true },
              modifier = Modifier.testTag("ss_profile_row_help_support"),
            )

            SupervisorPreferenceRow(
              label = contactCoordinatorTitle,
              trailingText = chevronText,
              onClick = { showContactCoordinatorDialog = true },
              modifier = Modifier.testTag("ss_profile_row_contact_coordinator"),
            )
          }

          // 5. Log out button
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(SupervisorLogoutBg)
              .clickable(onClick = onLogOutClick)
              .padding(12.dp)
              .testTag("ss_profile_logout_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.ss_profile_logout_cta),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
              ),
              color = SupervisorLogoutText,
            )
          }
        }
      }
    }

    SupervisorBottomNavigationBar(
      selectedTab = SupervisorBottomTab.Profile,
      onHomeClick = onNavigateToHome,
      onAttendanceClick = onNavigateToAttendanceQueue,
      onReportsClick = onNavigateToReports,
      onProfileClick = {},
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .testTag("ss_profile_bottom_navigation"),
    )

    if (showEditProfileDialog && currentUser != null) {
      EditSupervisorProfileDialog(
        currentUser = currentUser,
        onSaveProfile = onUpdateProfile,
        onSuccessMessage = { statusFeedback = it },
        onDismiss = { showEditProfileDialog = false },
      )
    }

    if (showNotificationPrefsDialog) {
      SupervisorNotificationPrefsDialog(
        prefs = overview.notificationPrefs,
        onUpdatePrefs = onUpdateNotificationPrefs,
        onDismiss = { showNotificationPrefsDialog = false },
      )
    }

    if (showChangePasswordDialog) {
      ChangePasswordDialog(
        onSubmitPasswordChange = onChangePassword,
        onDismiss = { showChangePasswordDialog = false },
      )
    }

    if (showAccountInfoDialog && currentUser != null) {
      AccountInfoDialog(
        user = currentUser,
        onDismiss = { showAccountInfoDialog = false },
      )
    }

    if (showHelpSupportDialog) {
      SupervisorHelpSupportDialog(
        onDismiss = { showHelpSupportDialog = false },
      )
    }

    if (showContactCoordinatorDialog) {
      ContactCoordinatorDialog(
        coordinatorName = overview.coordinatorName,
        coordinatorEmail = overview.coordinatorEmail,
        establishmentName = currentUser?.establishmentName ?: overview.establishmentName,
        onDismiss = { showContactCoordinatorDialog = false },
      )
    }
  }
}

@Composable
private fun SupervisorPreferenceRow(
  label: String,
  trailingText: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 44.dp)
      .clip(RoundedCornerShape(8.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
      ),
      color = OnboardingBodyGray,
    )

    Text(
      text = trailingText,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 17.sp,
      ),
      color = DashboardTextPrimary,
    )
  }
}

@Composable
private fun SupervisorStaticPreferenceRow(
  label: String,
  trailingText: String,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 40.dp)
      .padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
      ),
      color = OnboardingBodyGray,
    )

    Text(
      text = trailingText,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 17.sp,
      ),
      color = OnboardingBodyGray,
    )
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SupervisorProfileSettingsScreenPreview() {
  MyApplicationTheme {
    SupervisorProfileSettingsScreen(
      onNavigateToHome = {},
      onNavigateToAttendanceQueue = {},
      onNavigateToReports = {},
      onNavigateToInterns = {},
      onLogOutClick = {},
      onBackClick = {},
    )
  }
}
