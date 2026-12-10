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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.R
import com.example.data.AnnouncementSendResult
import com.example.data.AttendanceDateUtils
import com.example.data.CoordinatorOverviewUiState
import com.example.data.CoordinatorProgramScope
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardBottomNavBorder
import com.example.ui.theme.DashboardProgressCardBg
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.DashboardTextSecondary
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBodyGray
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SupervisorCompanyLabel

/**
 * OC 03 / Dashboard Screen (OJT Coordinator)
 * Live Room-backed OJT Coordinator home with dynamic date/greeting, configurable term banner,
 * announcement broadcaster, and live activity feed modal.
 */
@Composable
fun CoordinatorDashboardScreen(
  overview: CoordinatorOverviewUiState = CoordinatorOverviewUiState(),
  coordinatorFirstName: String = "Ana",
  onSendAnnouncement: (
    title: String,
    message: String,
    scope: CoordinatorProgramScope,
    targetStudentUserId: Long?,
    onResult: (AnnouncementSendResult) -> Unit,
  ) -> Unit = { _, _, _, _, _ -> },
  onNavigateToAccounts: () -> Unit,
  onNavigateToCreateAccount: () -> Unit,
  onNavigateToStudents: () -> Unit,
  onNavigateToPlacements: () -> Unit,
  onNavigateToLatestStudent: (Long?) -> Unit,
  onNavigateToReports: () -> Unit,
  onNavigateToProfile: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  var showActivityFeedDialog by rememberSaveable { mutableStateOf(false) }
  var showAnnouncementDialog by rememberSaveable { mutableStateOf(false) }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("coordinator_dashboard_root")
  ) {
    val isCompactDevice = maxHeight < 780.dp || maxWidth < 360.dp
    val horizontalPad = if (maxWidth < 360.dp) 16.dp else 24.dp
    val topPad = if (isCompactDevice) 16.dp else 20.dp
    val sectionGapDp = if (isCompactDevice) 10.dp else 12.dp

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
          // 1. Coordinator greeting (gap: 4px)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("oc_dashboard_greeting_section"),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            // Live Role & Date banner
            Text(
              text = "OJT COORDINATOR · ${AttendanceDateUtils.currentDashboardDateBanner()}",
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 16.sp,
              ),
              color = OnboardingBodyGray,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("oc_dashboard_role_date"),
            )

            // Dynamic Greeting
            Text(
              text = "${AttendanceDateUtils.currentGreetingPrefix()}, $coordinatorFirstName",
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 32.sp,
              ),
              color = DashboardTextPrimary,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 32.dp)
                .testTag("oc_dashboard_greeting"),
            )

            // Subtitle: "Your OJT program, at a glance." (13px Regular #5D6D87)
            Text(
              text = stringResource(id = R.string.oc_dashboard_subtitle),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 19.sp,
              ),
              color = OnboardingBodyGray,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("oc_dashboard_subtitle"),
            )
          }

          // 2. Program overview card (#09245C, radius: 20px, padding: 18px, gap: 8px, minHeight: 159px)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 159.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(DashboardProgressCardBg)
              .padding(18.dp)
              .testTag("oc_dashboard_program_overview_card"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            // Configurable Term Banner
            Text(
              text = overview.settings.termBannerUpper,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 16.sp,
              ),
              color = SupervisorCompanyLabel,
              modifier = Modifier.fillMaxWidth(),
            )

            // Student total headline (live count)
            val studentNoun = if (overview.totalStudents == 1) "student" else "students"
            Text(
              text = "${overview.totalStudents} $studentNoun. One shared goal.",
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 24.sp,
              ),
              color = PureWhite,
              modifier = Modifier.fillMaxWidth(),
            )

            // Site supervisors row
            CoordinatorStatRow(
              label = stringResource(id = R.string.oc_dashboard_supervisors_label),
              value = overview.totalSupervisors.toString(),
            )

            // Partner establishments row
            CoordinatorStatRow(
              label = stringResource(id = R.string.oc_dashboard_establishments_label),
              value = overview.totalEstablishments.toString(),
            )

            // Awaiting placement row
            val awaitingNoun = if (overview.unassignedStudentsCount == 1) "student" else "students"
            CoordinatorStatRow(
              label = stringResource(id = R.string.oc_dashboard_awaiting_label),
              value = "${overview.unassignedStudentsCount} $awaitingNoun",
            )
          }

          // 3. Account access priority card (#FFFFFF, radius: 20px, padding: 18px, gap: 8px, minHeight: 162px)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 162.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(18.dp)
              .testTag("oc_dashboard_access_priority_card"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            // Title: "The right access for every role" (17px Bold #10254D)
            Text(
              text = stringResource(id = R.string.oc_dashboard_access_title),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                lineHeight = 24.sp,
              ),
              color = DashboardTextPrimary,
              modifier = Modifier.fillMaxWidth(),
            )

            // Description: "Create student and supervisor accounts to get your OJT program moving."
            Text(
              text = stringResource(id = R.string.oc_dashboard_access_description),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 19.sp,
              ),
              color = OnboardingBodyGray,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 38.dp),
            )

            // Primary action: "Create account  →" (height: 48px, #245FF2, radius: 12px)
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(OnboardingBrandBlue)
                .clickable(onClick = onNavigateToCreateAccount)
                .testTag("oc_dashboard_create_account_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(id = R.string.oc_dashboard_create_account_cta),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 13.sp,
                  lineHeight = 19.sp,
                  textAlign = TextAlign.Center,
                ),
                color = PureWhite,
              )
            }

            // Secondary action: "Send announcement"
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(DashboardSoftBlueSurface)
                .clickable { showAnnouncementDialog = true }
                .testTag("oc_dashboard_send_announcement_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(id = R.string.oc_dashboard_send_announcement_cta),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 13.sp,
                  lineHeight = 19.sp,
                  textAlign = TextAlign.Center,
                ),
                color = OnboardingBrandBlue,
              )
            }
          }

          // 4. Coordinator shortcuts row (gap: 12px)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("oc_dashboard_shortcuts_row"),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            // Students shortcut card (padding: 18px, gap: 8px, minHeight: 95px, #FFFFFF, radius: 20px)
            Column(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 95.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .clickable(onClick = onNavigateToStudents)
                .padding(18.dp)
                .testTag("oc_shortcut_students"),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = stringResource(id = R.string.oc_dashboard_students_link),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 15.sp,
                  lineHeight = 19.sp,
                ),
                color = OnboardingBrandBlue,
              )

              Text(
                text = "${overview.placedStudentsCount} placed · ${overview.unassignedStudentsCount}\nunassigned",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 11.sp,
                  lineHeight = 16.sp,
                ),
                color = OnboardingBodyGray,
              )
            }

            // Placements shortcut card (padding: 18px, gap: 8px, minHeight: 95px, #FFFFFF, radius: 20px)
            Column(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 95.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .clickable(onClick = onNavigateToPlacements)
                .padding(18.dp)
                .testTag("oc_shortcut_placements"),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = stringResource(id = R.string.oc_dashboard_placements_link),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 15.sp,
                  lineHeight = 19.sp,
                ),
                color = OnboardingBrandBlue,
              )

              Text(
                text = "${overview.totalEstablishments} partner\nestablishments",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 11.sp,
                  lineHeight = 16.sp,
                ),
                color = OnboardingBodyGray,
              )
            }
          }

          // 5. Recent activity card — opens Live Activity Feed modal
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 64.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(DashboardSoftBlueSurface)
              .clickable { showActivityFeedDialog = true }
              .padding(horizontal = 16.dp, vertical = 14.dp)
              .testTag("oc_dashboard_recent_activity_card"),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = stringResource(id = R.string.oc_dashboard_latest_update_title),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 16.sp,
              ),
              color = DashboardTextPrimary,
            )

            Text(
              text = overview.latestActivityMessage,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                lineHeight = 16.sp,
              ),
              color = OnboardingBodyGray,
            )

            Text(
              text = stringResource(id = R.string.oc_dashboard_view_feed_hint),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                lineHeight = 15.sp,
              ),
              color = OnboardingBrandBlue,
            )
          }
        }
      }
    }

    // Bottom navigation pinned at the bottom (no home indicator bar)
    CoordinatorBottomNavigationBar(
      selectedTab = CoordinatorBottomTab.Home,
      onHomeClick = {},
      onAccountsClick = onNavigateToAccounts,
      onReportsClick = onNavigateToReports,
      onProfileClick = onNavigateToProfile,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .testTag("oc_dashboard_bottom_navigation"),
    )

    if (showActivityFeedDialog) {
      CoordinatorActivityFeedDialog(
        activities = overview.recentActivities,
        onOpenStudent = { studentId -> onNavigateToLatestStudent(studentId) },
        onDismiss = { showActivityFeedDialog = false },
      )
    }

    if (showAnnouncementDialog) {
      CoordinatorAnnouncementDialog(
        onSendAnnouncement = onSendAnnouncement,
        onDismiss = { showAnnouncementDialog = false },
      )
    }
  }
}

@Composable
private fun CoordinatorStatRow(
  label: String,
  value: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 17.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
      ),
      color = SupervisorCompanyLabel,
    )

    Text(
      text = value,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 17.sp,
      ),
      color = PureWhite,
    )
  }
}

internal enum class CoordinatorBottomTab {
  Home,
  Accounts,
  Reports,
  Profile,
}

@Composable
internal fun CoordinatorBottomNavigationBar(
  selectedTab: CoordinatorBottomTab,
  onHomeClick: () -> Unit,
  onAccountsClick: () -> Unit,
  onReportsClick: () -> Unit,
  onProfileClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .background(PureWhite)
      .border(width = 1.dp, color = DashboardBottomNavBorder)
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(vertical = 14.dp, horizontal = 18.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Home
      val isHomeSelected = selectedTab == CoordinatorBottomTab.Home
      val homeLabel = stringResource(id = R.string.nav_home)
      CoordinatorBottomNavItem(
        label = homeLabel,
        isSelected = isHomeSelected,
        onClick = onHomeClick,
        modifier = Modifier
          .weight(1f)
          .testTag("oc_nav_item_home"),
      ) {
        CoordinatorHomeVectorIcon(
          color = if (isHomeSelected) OnboardingBrandBlue else DashboardTextSecondary,
          contentDescription = homeLabel,
          modifier = Modifier.size(22.dp),
        )
      }

      // Accounts
      val isAccountsSelected = selectedTab == CoordinatorBottomTab.Accounts
      val accountsLabel = stringResource(id = R.string.nav_accounts)
      CoordinatorBottomNavItem(
        label = accountsLabel,
        isSelected = isAccountsSelected,
        onClick = onAccountsClick,
        modifier = Modifier
          .weight(1f)
          .testTag("oc_nav_item_accounts"),
      ) {
        CoordinatorUserVectorIcon(
          color = if (isAccountsSelected) OnboardingBrandBlue else DashboardTextSecondary,
          contentDescription = accountsLabel,
          modifier = Modifier.size(22.dp),
        )
      }

      // Reports
      val isReportsSelected = selectedTab == CoordinatorBottomTab.Reports
      val reportsLabel = stringResource(id = R.string.nav_reports)
      CoordinatorBottomNavItem(
        label = reportsLabel,
        isSelected = isReportsSelected,
        onClick = onReportsClick,
        modifier = Modifier
          .weight(1f)
          .testTag("oc_nav_item_reports"),
      ) {
        CoordinatorChartVectorIcon(
          color = if (isReportsSelected) OnboardingBrandBlue else DashboardTextSecondary,
          contentDescription = reportsLabel,
          modifier = Modifier.size(22.dp),
        )
      }

      // Profile
      val isProfileSelected = selectedTab == CoordinatorBottomTab.Profile
      val profileLabel = stringResource(id = R.string.nav_profile)
      CoordinatorBottomNavItem(
        label = profileLabel,
        isSelected = isProfileSelected,
        onClick = onProfileClick,
        modifier = Modifier
          .weight(1f)
          .testTag("oc_nav_item_profile"),
      ) {
        CoordinatorUserVectorIcon(
          color = if (isProfileSelected) OnboardingBrandBlue else DashboardTextSecondary,
          contentDescription = profileLabel,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

@Composable
private fun CoordinatorBottomNavItem(
  label: String,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  iconContent: @Composable () -> Unit,
) {
  Column(
    modifier = modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(8.dp))
      .clickable(onClick = onClick),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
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
private fun CoordinatorHomeVectorIcon(
  color: Color,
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
private fun CoordinatorChartVectorIcon(
  color: Color,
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
private fun CoordinatorUserVectorIcon(
  color: Color,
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
private fun CoordinatorDashboardScreenPreview() {
  MyApplicationTheme {
    CoordinatorDashboardScreen(
      onNavigateToAccounts = {},
      onNavigateToCreateAccount = {},
      onNavigateToStudents = {},
      onNavigateToPlacements = {},
      onNavigateToLatestStudent = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
      onBackClick = {},
    )
  }
}
