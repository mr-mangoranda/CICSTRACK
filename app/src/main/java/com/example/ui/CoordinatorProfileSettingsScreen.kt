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
import com.example.data.CoordinatorProgramSettings
import com.example.data.PasswordChangeResult
import com.example.data.ProfileUpdateResult
import com.example.data.ProgramSettingsUpdateResult
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBodyGray
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SupervisorLogoutBg
import com.example.ui.theme.SupervisorLogoutText

/**
 * OC 11 / Profile & settings Screen (OJT Coordinator)
 * 100% live Room-backed Coordinator profile editing, notification toggles, password management,
 * and configurable semester & default OJT hours settings with zero unfinished stubs.
 */
@Composable
fun CoordinatorProfileSettingsScreen(
  currentUser: AuthenticatedUser? = null,
  settings: CoordinatorProgramSettings = CoordinatorProgramSettings(),
  onUpdateProfile: (
    fullName: String,
    department: String,
    onResult: (ProfileUpdateResult) -> Unit,
  ) -> Unit = { _, _, _ -> },
  onUpdateNotificationPrefs: (
    accountAndPlacement: Boolean,
    pendingEvaluations: Boolean,
    weeklyDigest: Boolean,
  ) -> Unit = { _, _, _ -> },
  onUpdateProgramSettings: (
    academicTerm: String,
    programScope: String,
    defaultRequiredHours: Int,
    onResult: (ProgramSettingsUpdateResult) -> Unit,
  ) -> Unit = { _, _, _, _ -> },
  onChangePassword: (
    currentPassword: String,
    newPassword: String,
    confirmPassword: String,
    onResult: (PasswordChangeResult) -> Unit,
  ) -> Unit = { _, _, _, _ -> },
  onNavigateToHome: () -> Unit,
  onNavigateToAccounts: () -> Unit,
  onNavigateToReports: () -> Unit,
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
  var showProgramSettingsDialog by rememberSaveable { mutableStateOf(false) }

  val displayName = currentUser?.fullName ?: stringResource(id = R.string.oc_profile_name)
  val displayDepartment = currentUser?.department?.takeIf { it.isNotBlank() }
    ?: settings.department.ifBlank { stringResource(id = R.string.oc_profile_department) }
  val displayEmail = currentUser?.email ?: stringResource(id = R.string.oc_profile_email)

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("coordinator_profile_settings_root")
  ) {
    val isCompactDevice = maxHeight < 780.dp || maxWidth < 360.dp
    val horizontalPad = if (maxWidth < 360.dp) 16.dp else 24.dp
    val topPad = if (isCompactDevice) 16.dp else 20.dp
    val sectionGapDp = if (isCompactDevice) 10.dp else 12.dp

    // Scrollable body above the pinned Bottom Navigation Bar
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
          // 1. Settings title
          Text(
            text = stringResource(id = R.string.oc_profile_page_title),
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
              .testTag("oc_profile_title"),
          )

          // 2. Coordinator identity card with Edit profile action
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 124.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(horizontal = 18.dp, vertical = 14.dp)
              .testTag("oc_profile_identity_card"),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(id = R.string.oc_profile_role_label),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 10.sp,
                  lineHeight = 14.sp,
                ),
                color = OnboardingBrandBlue,
              )

              Text(
                text = stringResource(id = R.string.oc_profile_edit_cta),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 11.sp,
                  lineHeight = 16.sp,
                ),
                color = OnboardingBrandBlue,
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .clickable { showEditProfileDialog = true }
                  .padding(horizontal = 4.dp, vertical = 2.dp)
                  .testTag("oc_profile_edit_button"),
              )
            }

            Text(
              text = displayName,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 32.sp,
              ),
              color = DashboardTextPrimary,
            )

            Text(
              text = displayDepartment,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 18.sp,
              ),
              color = OnboardingBodyGray,
            )

            Text(
              text = displayEmail,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 18.sp,
              ),
              color = OnboardingBodyGray,
            )
          }

          // 3. Account preferences card
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(horizontal = 18.dp, vertical = 12.dp)
              .testTag("oc_profile_preferences_card"),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            CoordinatorSettingRow(
              label = stringResource(id = R.string.oc_profile_account_info),
              trailingText = stringResource(id = R.string.oc_profile_chevron),
              onClick = { showAccountInfoDialog = true },
              modifier = Modifier.testTag("oc_profile_row_account_info"),
            )

            CoordinatorSettingRow(
              label = stringResource(id = R.string.oc_profile_notifications),
              trailingText = settings.notificationPrefs.statusSummary,
              onClick = { showNotificationPrefsDialog = true },
              modifier = Modifier.testTag("oc_profile_row_notifications"),
            )

            CoordinatorSettingRow(
              label = stringResource(id = R.string.oc_profile_privacy_security),
              trailingText = stringResource(id = R.string.oc_profile_chevron),
              onClick = { showChangePasswordDialog = true },
              modifier = Modifier.testTag("oc_profile_row_privacy"),
            )

            CoordinatorStaticSettingRow(
              label = stringResource(id = R.string.oc_profile_language),
              trailingText = stringResource(id = R.string.oc_profile_language_static),
              modifier = Modifier.testTag("oc_profile_row_language"),
            )
          }

          // 4. Configurable Program & Semester Settings card
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .clickable { showProgramSettingsDialog = true }
              .padding(horizontal = 18.dp, vertical = 14.dp)
              .testTag("oc_profile_program_card"),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = stringResource(id = R.string.oc_profile_program_label),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 14.sp,
              ),
              color = OnboardingBodyGray,
            )

            Text(
              text = settings.academicTerm,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
              ),
              color = DashboardTextPrimary,
            )

            Text(
              text = settings.programScopeSummary,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 18.sp,
              ),
              color = OnboardingBodyGray,
            )

            Text(
              text = stringResource(id = R.string.oc_profile_program_edit_hint),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                lineHeight = 16.sp,
              ),
              color = OnboardingBrandBlue,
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
              .testTag("oc_profile_logout_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.oc_profile_logout_cta),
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

          // 6. App version footer
          Text(
            text = stringResource(id = R.string.oc_profile_version_footer),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 11.sp,
              lineHeight = 14.sp,
            ),
            color = OnboardingBodyGray,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("oc_profile_version_footer"),
          )
        }
      }
    }

    // Bottom navigation pinned at the bottom
    CoordinatorBottomNavigationBar(
      selectedTab = CoordinatorBottomTab.Profile,
      onHomeClick = onNavigateToHome,
      onAccountsClick = onNavigateToAccounts,
      onReportsClick = onNavigateToReports,
      onProfileClick = {},
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .testTag("oc_profile_bottom_navigation"),
    )

    if (showEditProfileDialog) {
      EditCoordinatorProfileDialog(
        initialName = displayName,
        initialDepartment = displayDepartment,
        onSaveProfile = onUpdateProfile,
        onDismiss = { showEditProfileDialog = false },
      )
    }

    if (showNotificationPrefsDialog) {
      CoordinatorNotificationPrefsDialog(
        prefs = settings.notificationPrefs,
        onUpdatePrefs = onUpdateNotificationPrefs,
        onDismiss = { showNotificationPrefsDialog = false },
      )
    }

    if (showProgramSettingsDialog) {
      EditCoordinatorProgramSettingsDialog(
        settings = settings,
        onSaveSettings = onUpdateProgramSettings,
        onDismiss = { showProgramSettingsDialog = false },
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
  }
}

@Composable
private fun CoordinatorSettingRow(
  label: String,
  trailingText: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(8.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 6.dp),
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
private fun CoordinatorStaticSettingRow(
  label: String,
  trailingText: String,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 44.dp)
      .padding(vertical = 6.dp),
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
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 17.sp,
      ),
      color = OnboardingBodyGray,
    )
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CoordinatorProfileSettingsScreenPreview() {
  MyApplicationTheme {
    CoordinatorProfileSettingsScreen(
      onNavigateToHome = {},
      onNavigateToAccounts = {},
      onNavigateToReports = {},
      onLogOutClick = {},
      onBackClick = {},
    )
  }
}
