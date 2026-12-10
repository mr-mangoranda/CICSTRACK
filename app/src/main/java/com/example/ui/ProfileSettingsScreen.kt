package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.R
import com.example.data.AuthenticatedUser
import com.example.data.PasswordChangeResult
import com.example.data.ProfileUpdateResult
import com.example.data.StudentAttendanceUiState
import com.example.ui.theme.AvatarCircleBg
import com.example.ui.theme.AvatarHairDark
import com.example.ui.theme.AvatarSkinShadow
import com.example.ui.theme.AvatarSkinTone
import com.example.ui.theme.AvatarSuitNavy
import com.example.ui.theme.AvatarTieOrange
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardBottomNavBorder
import com.example.ui.theme.DashboardCheckInGreen
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.DashboardTextSecondary
import com.example.ui.theme.HistoryPresentBadgeBg
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite

/**
 * 12 / Profile & settings Screen
 * Live Room-backed student profile with Edit Profile (name & phone), Account Info,
 * live Notifications count, Change Password, and Help & OJT Guidelines.
 */
@Composable
fun ProfileSettingsScreen(
  currentUser: AuthenticatedUser? = null,
  attendanceState: StudentAttendanceUiState = StudentAttendanceUiState(),
  unreadNotificationCount: Int = 0,
  onUpdateProfile: (
    fullName: String,
    contactPhone: String,
    onResult: (ProfileUpdateResult) -> Unit,
  ) -> Unit = { _, _, _ -> },
  onChangePassword: (
    currentPassword: String,
    newPassword: String,
    confirmPassword: String,
    onResult: (PasswordChangeResult) -> Unit,
  ) -> Unit = { _, _, _, _ -> },
  onNavigateToHome: () -> Unit,
  onNavigateToAttendance: () -> Unit,
  onNavigateToReports: () -> Unit,
  onNavigateToNotifications: () -> Unit,
  onLogOutClick: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  var showEditProfileDialog by rememberSaveable { mutableStateOf(false) }
  var showChangePasswordDialog by rememberSaveable { mutableStateOf(false) }
  var showAccountInfoDialog by rememberSaveable { mutableStateOf(false) }
  var showHelpSupportDialog by rememberSaveable { mutableStateOf(false) }
  var feedbackBanner by rememberSaveable { mutableStateOf<String?>(null) }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("profile_settings_screen_root")
  ) {
    val isCompactDevice = maxHeight < 780.dp || maxWidth < 360.dp
    val horizontalPad = if (maxWidth < 360.dp) 16.dp else 24.dp
    val topPad = if (isCompactDevice) 14.dp else 20.dp
    val sectionGapDp = 8.dp

    // Scrollable Screen body above the pinned Bottom Navigation Bar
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
          // 0. Page header (width: 342px; minHeight: 34px; gap: 10px)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 34.dp)
              .testTag("profile_header"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(id = R.string.profile_page_title),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 34.sp,
              ),
              color = DashboardTextPrimary,
              modifier = Modifier.weight(1f),
            )

            val notificationsTitle = stringResource(id = R.string.cd_notifications)
            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onNavigateToNotifications),
              contentAlignment = Alignment.Center,
            ) {
              Box {
                ProfileBellVectorIcon(
                  color = DashboardTextPrimary,
                  contentDescription = notificationsTitle,
                  modifier = Modifier
                    .size(22.dp)
                    .testTag("profile_bell_icon"),
                )
                if (unreadNotificationCount > 0) {
                  Box(
                    modifier = Modifier
                      .align(Alignment.TopEnd)
                      .size(7.dp)
                      .clip(CircleShape)
                      .background(OnboardingBrandBlue)
                  )
                }
              }
            }
          }

          feedbackBanner?.let { message ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(HistoryPresentBadgeBg)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("profile_feedback_banner"),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = message,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 12.sp,
                  lineHeight = 16.sp,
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
                modifier = Modifier
                  .clickable { feedbackBanner = null }
                  .padding(start = 8.dp),
              )
            }
          }

          // 1. Student profile card
          val editProfileTitle = stringResource(id = R.string.profile_edit_cta)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 204.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(horizontal = 18.dp, vertical = 14.dp)
              .testTag("profile_student_card"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            JuanDelaCruzAvatar(
              contentDescription = stringResource(id = R.string.cd_student_portrait),
              modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .testTag("student_portrait_avatar"),
            )

            Text(
              text = currentUser?.fullName ?: stringResource(id = R.string.profile_student_name),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 31.sp,
                textAlign = TextAlign.Center,
              ),
              color = DashboardTextPrimary,
              modifier = Modifier.testTag("profile_student_name_text"),
            )

            val courseIdText = if (currentUser != null) {
              val program = currentUser.program ?: "BS Information Technology"
              val idPart = currentUser.studentId ?: currentUser.email
              "$program · $idPart"
            } else {
              stringResource(id = R.string.profile_student_course_id)
            }
            Text(
              text = courseIdText,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                textAlign = TextAlign.Center,
              ),
              color = DashboardTextSecondary,
            )

            val phoneDisplay = currentUser?.contactPhone?.takeIf { it.isNotBlank() }
              ?: attendanceState.contactPhone.takeIf { it.isNotBlank() }
            phoneDisplay?.let { phone ->
              Text(
                text = phone,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 11.sp,
                  lineHeight = 15.sp,
                  textAlign = TextAlign.Center,
                ),
                color = OnboardingBrandBlue,
                modifier = Modifier.testTag("profile_contact_phone_text"),
              )
            }

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(DashboardSoftBlueSurface)
                .clickable { showEditProfileDialog = true }
                .padding(horizontal = 16.dp, vertical = 15.dp)
                .testTag("edit_profile_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = editProfileTitle,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 14.sp,
                  lineHeight = 20.sp,
                  textAlign = TextAlign.Center,
                ),
                color = OnboardingBrandBlue,
              )
            }
          }

          // 2. Account settings card (width: 342px; minHeight: 211px; padding: 18px; background: #FFFFFF; border-radius: 20px)
          val accountSettingsTitle = stringResource(id = R.string.profile_item_account_settings)
          val notificationsItemTitle = stringResource(id = R.string.profile_item_notifications)
          val privacySecurityTitle = stringResource(id = R.string.profile_item_privacy_security)
          val helpSupportTitle = stringResource(id = R.string.profile_item_help_support)

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 211.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(18.dp)
              .testTag("profile_settings_list_card"),
          ) {
            // Row 1: Account settings (height: 45px; padding: 10px 0px; gap: 12px)
            SettingsListItemRow(
              title = accountSettingsTitle,
              trailingText = stringResource(id = R.string.profile_chevron),
              trailingColor = DashboardTextSecondary,
              isTrailingSmall = false,
              onClick = { showAccountInfoDialog = true },
              modifier = Modifier
                .fillMaxWidth()
                .height(45.dp)
                .testTag("setting_row_account"),
            ) {
              ProfileUserVectorIcon(
                color = OnboardingBrandBlue,
                modifier = Modifier.size(20.dp),
              )
            }

            // Row 2: Notifications (live unread count)
            val notificationStatusText = if (unreadNotificationCount > 0) {
              "$unreadNotificationCount unread"
            } else {
              "All read"
            }
            SettingsListItemRow(
              title = notificationsItemTitle,
              trailingText = notificationStatusText,
              trailingColor = if (unreadNotificationCount > 0) OnboardingBrandBlue else DashboardTextSecondary,
              isTrailingSmall = true,
              onClick = onNavigateToNotifications,
              modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .testTag("setting_row_notifications"),
            ) {
              ProfileBellVectorIcon(
                color = OnboardingBrandBlue,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
            }

            // Row 3: Privacy & security -> Change password
            SettingsListItemRow(
              title = privacySecurityTitle,
              trailingText = stringResource(id = R.string.profile_chevron),
              trailingColor = DashboardTextSecondary,
              isTrailingSmall = false,
              onClick = { showChangePasswordDialog = true },
              modifier = Modifier
                .fillMaxWidth()
                .height(45.dp)
                .testTag("setting_row_privacy"),
            ) {
              ProfileShieldCheckVectorIcon(
                color = OnboardingBrandBlue,
                modifier = Modifier.size(20.dp),
              )
            }

            // Row 4: Help & support -> OJT guidelines & live contacts dialog
            SettingsListItemRow(
              title = helpSupportTitle,
              trailingText = stringResource(id = R.string.profile_chevron),
              trailingColor = DashboardTextSecondary,
              isTrailingSmall = false,
              onClick = { showHelpSupportDialog = true },
              modifier = Modifier
                .fillMaxWidth()
                .height(45.dp)
                .testTag("setting_row_help"),
            ) {
              ProfileHelpCircleVectorIcon(
                color = OnboardingBrandBlue,
                modifier = Modifier.size(20.dp),
              )
            }
          }

          // 3. Live Academic placement card
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 119.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(DashboardSoftBlueSurface)
              .padding(18.dp)
              .testTag("profile_academic_placement_card"),
            verticalArrangement = Arrangement.spacedBy(7.dp),
          ) {
            Text(
              text = stringResource(id = R.string.profile_program_label),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 14.sp,
              ),
              color = OnboardingBrandBlue,
            )

            Text(
              text = stringResource(id = R.string.profile_program_college),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
              ),
              color = DashboardTextPrimary,
            )

            val placementFooterLine = if (attendanceState.isPlaced) {
              "${attendanceState.establishmentName} · ${attendanceState.completedHours}/${attendanceState.requiredHours} hrs"
            } else {
              stringResource(id = R.string.profile_program_university)
            }
            Text(
              text = placementFooterLine,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                lineHeight = 15.sp,
              ),
              color = DashboardTextSecondary,
            )
          }

          // 4. Log out button (width: 342px; height: 50px; padding: 15px 16px; background: #E8EFFF; border-radius: 14px)
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(DashboardSoftBlueSurface)
              .clickable(onClick = onLogOutClick)
              .padding(horizontal = 16.dp, vertical = 15.dp)
              .testTag("profile_logout_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.profile_logout_cta),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
              ),
              color = OnboardingBrandBlue,
            )
          }

          // 5. CICSTrack · Version 1.0 footer (width: 342px; height: 14px)
          Text(
            text = stringResource(id = R.string.profile_version_footer),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 10.sp,
              lineHeight = 14.sp,
              textAlign = TextAlign.Center,
            ),
            color = DashboardTextSecondary,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("profile_version_footer"),
          )
        }
      }
    }

    // Bottom navigation pinned at the bottom
    Box(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .background(PureWhite)
        .border(width = 1.dp, color = DashboardBottomNavBorder)
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(vertical = 14.dp, horizontal = 18.dp)
        .testTag("profile_bottom_navigation")
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Home
        ProfileBottomNavItem(
          label = stringResource(id = R.string.nav_home),
          isSelected = false,
          onClick = onNavigateToHome,
          modifier = Modifier
            .weight(1f)
            .testTag("profile_nav_home"),
        ) {
          ProfileHomeVectorIcon(
            color = DashboardTextSecondary,
            modifier = Modifier.size(22.dp),
          )
        }

        // Attendance
        ProfileBottomNavItem(
          label = stringResource(id = R.string.nav_attendance),
          isSelected = false,
          onClick = onNavigateToAttendance,
          modifier = Modifier
            .weight(1f)
            .testTag("profile_nav_attendance"),
        ) {
          ProfileCalendarVectorIcon(
            color = DashboardTextSecondary,
            modifier = Modifier.size(22.dp),
          )
        }

        // Reports
        ProfileBottomNavItem(
          label = stringResource(id = R.string.nav_reports),
          isSelected = false,
          onClick = onNavigateToReports,
          modifier = Modifier
            .weight(1f)
            .testTag("profile_nav_reports"),
        ) {
          ProfileChartVectorIcon(
            color = DashboardTextSecondary,
            modifier = Modifier.size(22.dp),
          )
        }

        // Profile (active)
        ProfileBottomNavItem(
          label = stringResource(id = R.string.nav_profile),
          isSelected = true,
          onClick = {},
          modifier = Modifier
            .weight(1f)
            .testTag("profile_nav_profile"),
        ) {
          ProfileUserVectorIcon(
            color = OnboardingBrandBlue,
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }

    if (showEditProfileDialog && currentUser != null) {
      EditStudentProfileDialog(
        currentUser = currentUser,
        onSaveProfile = onUpdateProfile,
        onSuccessMessage = { msg -> feedbackBanner = msg },
        onDismiss = { showEditProfileDialog = false },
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
      StudentHelpSupportDialog(
        attendanceState = attendanceState,
        onDismiss = { showHelpSupportDialog = false },
      )
    }
  }
}

@Composable
private fun SettingsListItemRow(
  title: String,
  trailingText: String,
  trailingColor: Color,
  isTrailingSmall: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  iconContent: @Composable () -> Unit,
) {
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(10.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    iconContent()

    Spacer(modifier = Modifier.width(12.dp))

    Text(
      text = title,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
      ),
      color = DashboardTextPrimary,
      modifier = Modifier.weight(1f),
    )

    Text(
      text = trailingText,
      style = if (isTrailingSmall) {
        TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 11.sp,
          lineHeight = 15.sp,
          textAlign = TextAlign.End,
        )
      } else {
        TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 18.sp,
          lineHeight = 25.sp,
          textAlign = TextAlign.End,
        )
      },
      color = trailingColor,
    )
  }
}

/**
 * 56dp flat vector portrait avatar of Juan Dela Cruz matching the mockup image.
 */
@Composable
private fun JuanDelaCruzAvatar(
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  Canvas(
    modifier = modifier.semantics {
      this.contentDescription = contentDescription
    }
  ) {
    val w = size.width
    val h = size.height
    val circlePath = Path().apply {
      addOval(Rect(0f, 0f, w, h))
    }

    clipPath(circlePath) {
      // Soft blue circular background
      drawRect(color = AvatarCircleBg)

      // Navy suit shoulders
      val suitPath = Path().apply {
        moveTo(w * 0.14f, h)
        quadraticTo(w * 0.18f, h * 0.68f, w * 0.36f, h * 0.67f)
        lineTo(w * 0.64f, h * 0.67f)
        quadraticTo(w * 0.82f, h * 0.68f, w * 0.86f, h)
        close()
      }
      drawPath(path = suitPath, color = AvatarSuitNavy)

      // White shirt V-neck
      val shirtPath = Path().apply {
        moveTo(w * 0.37f, h * 0.67f)
        lineTo(w * 0.50f, h * 0.94f)
        lineTo(w * 0.63f, h * 0.67f)
        close()
      }
      drawPath(path = shirtPath, color = PureWhite)

      // Orange tie
      val tiePath = Path().apply {
        moveTo(w * 0.465f, h * 0.70f)
        lineTo(w * 0.535f, h * 0.70f)
        lineTo(w * 0.55f, h * 0.92f)
        lineTo(w * 0.50f, h * 0.98f)
        lineTo(w * 0.45f, h * 0.92f)
        close()
      }
      drawPath(path = tiePath, color = AvatarTieOrange)

      // Neck
      drawRoundRect(
        color = AvatarSkinShadow,
        topLeft = Offset(w * 0.42f, h * 0.54f),
        size = Size(w * 0.16f, h * 0.17f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
      )

      // Ears
      drawCircle(
        color = AvatarSkinShadow,
        radius = w * 0.06f,
        center = Offset(w * 0.29f, h * 0.42f),
      )
      drawCircle(
        color = AvatarSkinShadow,
        radius = w * 0.06f,
        center = Offset(w * 0.71f, h * 0.42f),
      )

      // Face oval
      drawRoundRect(
        color = AvatarSkinTone,
        topLeft = Offset(w * 0.30f, h * 0.20f),
        size = Size(w * 0.40f, h * 0.42f),
        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
      )

      // Hair crown & sideburns
      val hairPath = Path().apply {
        moveTo(w * 0.28f, h * 0.36f)
        quadraticTo(w * 0.27f, h * 0.14f, w * 0.50f, h * 0.14f)
        quadraticTo(w * 0.73f, h * 0.14f, w * 0.72f, h * 0.36f)
        lineTo(w * 0.68f, h * 0.36f)
        quadraticTo(w * 0.66f, h * 0.25f, w * 0.50f, h * 0.25f)
        quadraticTo(w * 0.34f, h * 0.25f, w * 0.32f, h * 0.36f)
        close()
      }
      drawPath(path = hairPath, color = AvatarHairDark)

      // Eyebrows
      drawLine(
        color = AvatarHairDark,
        start = Offset(w * 0.38f, h * 0.36f),
        end = Offset(w * 0.45f, h * 0.36f),
        strokeWidth = 1.6.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawLine(
        color = AvatarHairDark,
        start = Offset(w * 0.55f, h * 0.36f),
        end = Offset(w * 0.62f, h * 0.36f),
        strokeWidth = 1.6.dp.toPx(),
        cap = StrokeCap.Round,
      )

      // Eyes
      drawCircle(
        color = AvatarHairDark,
        radius = w * 0.022f,
        center = Offset(w * 0.415f, h * 0.41f),
      )
      drawCircle(
        color = AvatarHairDark,
        radius = w * 0.022f,
        center = Offset(w * 0.585f, h * 0.41f),
      )

      // Gentle smile
      drawArc(
        color = AvatarHairDark,
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(w * 0.44f, h * 0.48f),
        size = Size(w * 0.12f, h * 0.06f),
        style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
      )
    }
  }
}

@Composable
private fun ProfileBottomNavItem(
  label: String,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  iconContent: @Composable () -> Unit,
) {
  Column(
    modifier = modifier
      .height(40.dp)
      .clip(RoundedCornerShape(8.dp))
      .clickable(onClick = onClick),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    iconContent()

    Text(
      text = label,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        textAlign = TextAlign.Center,
      ),
      color = if (isSelected) OnboardingBrandBlue else DashboardTextSecondary,
    )
  }
}

@Composable
private fun ProfileBellVectorIcon(
  color: Color,
  contentDescription: String?,
  modifier: Modifier = Modifier,
) {
  Canvas(
    modifier = if (contentDescription != null) {
      modifier.semantics { this.contentDescription = contentDescription }
    } else {
      modifier
    }
  ) {
    val w = size.width
    val h = size.height
    val stroke = Stroke(
      width = 1.8.dp.toPx(),
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
    )

    val bellPath = Path().apply {
      moveTo(w * 0.25f, h * 0.44f)
      arcTo(
        rect = Rect(w * 0.25f, h * 0.1667f, w * 0.75f, h * 0.66f),
        startAngleDegrees = 180f,
        sweepAngleDegrees = 180f,
        forceMoveTo = false,
      )
      lineTo(w * 0.75f, h * 0.60f)
      lineTo(w * 0.82f, h * 0.72f)
      lineTo(w * 0.18f, h * 0.72f)
      lineTo(w * 0.25f, h * 0.60f)
      close()
    }
    drawPath(path = bellPath, color = color, style = stroke)

    drawArc(
      color = color,
      startAngle = 20f,
      sweepAngle = 140f,
      useCenter = false,
      topLeft = Offset(w * 0.41f, h * 0.72f),
      size = Size(w * 0.18f, h * 0.14f),
      style = stroke,
    )
  }
}

@Composable
private fun ProfileShieldCheckVectorIcon(
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val stroke = Stroke(
      width = 1.8.dp.toPx(),
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
    )

    val shieldPath = Path().apply {
      moveTo(w * 0.50f, h * 0.0833f)
      lineTo(w * 0.8333f, h * 0.21f)
      lineTo(w * 0.8333f, h * 0.48f)
      quadraticTo(w * 0.8333f, h * 0.74f, w * 0.50f, h * 0.9167f)
      quadraticTo(w * 0.1667f, h * 0.74f, w * 0.1667f, h * 0.48f)
      lineTo(w * 0.1667f, h * 0.21f)
      close()
    }
    drawPath(path = shieldPath, color = color, style = stroke)

    val checkPath = Path().apply {
      moveTo(w * 0.31f, h * 0.49f)
      lineTo(w * 0.45f, h * 0.625f)
      lineTo(w * 0.7083f, h * 0.35f)
    }
    drawPath(path = checkPath, color = color, style = stroke)
  }
}

/**
 * 20dp Help / Question mark circle icon (border: 1.8px solid #245FF2).
 */
@Composable
private fun ProfileHelpCircleVectorIcon(
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val stroke = Stroke(
      width = 1.8.dp.toPx(),
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
    )

    // Outer circle: left 12.5%, right 12.5%, top 12.5%, bottom 12.5%
    drawCircle(
      color = color,
      radius = w * 0.375f,
      center = Offset(w * 0.50f, h * 0.50f),
      style = stroke,
    )

    // Question mark curve
    val qPath = Path().apply {
      moveTo(w * 0.39f, h * 0.37f)
      arcTo(
        rect = Rect(w * 0.38f, h * 0.27f, w * 0.62f, h * 0.47f),
        startAngleDegrees = 190f,
        sweepAngleDegrees = 230f,
        forceMoveTo = false,
      )
      quadraticTo(w * 0.50f, h * 0.50f, w * 0.50f, h * 0.56f)
    }
    drawPath(path = qPath, color = color, style = stroke)

    // Question mark dot
    drawCircle(
      color = color,
      radius = 1.2.dp.toPx(),
      center = Offset(w * 0.50f, h * 0.70f),
    )
  }
}

@Composable
private fun ProfileHomeVectorIcon(
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val stroke = Stroke(
      width = 1.8.dp.toPx(),
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
    )

    val housePath = Path().apply {
      moveTo(w * 0.125f, h * 0.44f)
      lineTo(w * 0.50f, h * 0.125f)
      lineTo(w * 0.875f, h * 0.44f)
      lineTo(w * 0.875f, h * 0.8333f)
      lineTo(w * 0.125f, h * 0.8333f)
      close()
    }
    drawPath(path = housePath, color = color, style = stroke)

    val doorPath = Path().apply {
      moveTo(w * 0.39f, h * 0.8333f)
      lineTo(w * 0.39f, h * 0.54f)
      lineTo(w * 0.61f, h * 0.54f)
      lineTo(w * 0.61f, h * 0.8333f)
    }
    drawPath(path = doorPath, color = color, style = stroke)
  }
}

@Composable
private fun ProfileCalendarVectorIcon(
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val strokeWidthPx = 1.8.dp.toPx()
    val stroke = Stroke(
      width = strokeWidthPx,
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
    )

    drawRoundRect(
      color = color,
      topLeft = Offset(w * 0.125f, h * 0.2083f),
      size = Size(w * 0.75f, h * 0.6667f),
      cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
      style = stroke,
    )

    drawLine(
      color = color,
      start = Offset(w * 0.3333f, h * 0.125f),
      end = Offset(w * 0.3333f, h * 0.28f),
      strokeWidth = strokeWidthPx,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = color,
      start = Offset(w * 0.6667f, h * 0.125f),
      end = Offset(w * 0.6667f, h * 0.28f),
      strokeWidth = strokeWidthPx,
      cap = StrokeCap.Round,
    )

    drawLine(
      color = color,
      start = Offset(w * 0.125f, h * 0.44f),
      end = Offset(w * 0.875f, h * 0.44f),
      strokeWidth = strokeWidthPx,
      cap = StrokeCap.Round,
    )

    drawCircle(
      color = color,
      radius = 1.3.dp.toPx(),
      center = Offset(w * 0.36f, h * 0.64f),
    )
    drawCircle(
      color = color,
      radius = 1.3.dp.toPx(),
      center = Offset(w * 0.64f, h * 0.64f),
    )
  }
}

@Composable
private fun ProfileChartVectorIcon(
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val strokeWidthPx = 1.8.dp.toPx()
    val stroke = Stroke(
      width = strokeWidthPx,
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
    )

    val axisPath = Path().apply {
      moveTo(w * 0.1667f, h * 0.125f)
      lineTo(w * 0.1667f, h * 0.875f)
      lineTo(w * 0.875f, h * 0.875f)
    }
    drawPath(path = axisPath, color = color, style = stroke)

    drawLine(
      color = color,
      start = Offset(w * 0.36f, h * 0.72f),
      end = Offset(w * 0.36f, h * 0.48f),
      strokeWidth = strokeWidthPx,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = color,
      start = Offset(w * 0.55f, h * 0.72f),
      end = Offset(w * 0.55f, h * 0.30f),
      strokeWidth = strokeWidthPx,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = color,
      start = Offset(w * 0.74f, h * 0.72f),
      end = Offset(w * 0.74f, h * 0.18f),
      strokeWidth = strokeWidthPx,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
private fun ProfileUserVectorIcon(
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val stroke = Stroke(
      width = 1.8.dp.toPx(),
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
    )

    drawCircle(
      color = color,
      radius = w * 0.1667f,
      center = Offset(w * 0.50f, h * 0.3333f),
      style = stroke,
    )

    val shouldersPath = Path().apply {
      moveTo(w * 0.1667f, h * 0.875f)
      lineTo(w * 0.1667f, h * 0.74f)
      arcTo(
        rect = Rect(w * 0.1667f, h * 0.5417f, w * 0.8333f, h * 0.94f),
        startAngleDegrees = 180f,
        sweepAngleDegrees = 180f,
        forceMoveTo = false,
      )
      lineTo(w * 0.8333f, h * 0.875f)
    }
    drawPath(path = shouldersPath, color = color, style = stroke)
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ProfileSettingsScreenPreview() {
  MyApplicationTheme {
    ProfileSettingsScreen(
      onNavigateToHome = {},
      onNavigateToAttendance = {},
      onNavigateToReports = {},
      onNavigateToNotifications = {},
      onLogOutClick = {},
      onBackClick = {},
    )
  }
}
