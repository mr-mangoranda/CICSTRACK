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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.remember
import com.example.R
import com.example.data.AttendanceDateUtils
import com.example.data.AuthenticatedUser
import com.example.data.SupervisorOverviewUiState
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
import com.example.ui.theme.SupervisorStatLabel

/**
 * SS 03 / Dashboard Screen (Site Supervisor)
 * Built to match the Figma specification (390x844 reference frame with 342px Screen body at top: 68px, gap: 12px)
 * and responsive for smaller devices via vertical scrolling.
 */
@Composable
fun SupervisorDashboardScreen(
  currentUser: AuthenticatedUser? = null,
  overview: SupervisorOverviewUiState = SupervisorOverviewUiState(),
  onNavigateToAttendanceQueue: () -> Unit,
  onNavigateToInterns: () -> Unit,
  onNavigateToEvaluateIntern: () -> Unit,
  onNavigateToReports: () -> Unit,
  onNavigateToProfile: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {

  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  val liveDateBanner = remember { AttendanceDateUtils.currentDashboardDateBanner() }
  val liveGreetingPrefix = remember { AttendanceDateUtils.currentGreetingPrefix() }
  val establishmentDisplay = overview.establishmentName
    .takeIf { overview.establishmentId != 0L && it.isNotBlank() }
    ?: currentUser?.establishmentName
    ?: stringResource(id = R.string.ss_dashboard_company_label)
  val internCount = overview.activeInternCount
  val pendingCount = overview.pendingCount
  val evaluationsDue = overview.evaluationsDueCount

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("supervisor_dashboard_root")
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
          // 0. Page title: "Your team, at a glance" (width: 342px; height: 34px; font-weight: 700; font-size: 24px; line-height: 34px; color: #10254D)
          Text(
            text = stringResource(id = R.string.ss_dashboard_page_title),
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
              .testTag("ss_dashboard_title"),
          )

          // 1. Live date banner
          Text(
            text = liveDateBanner,
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 10.sp,
              lineHeight = 14.sp,
            ),
            color = OnboardingBodyGray,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("ss_dashboard_date"),
          )

          // 2. Live greeting
          Text(
            text = "$liveGreetingPrefix, ${currentUser?.firstName ?: "Maria"}",
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 22.sp,
              lineHeight = 31.sp,
            ),
            color = DashboardTextPrimary,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 31.dp)
              .testTag("ss_dashboard_greeting"),
          )

          // 3. Team overview card (live establishment intern & attendance counts)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 170.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(DashboardProgressCardBg)
              .padding(18.dp)
              .testTag("ss_dashboard_team_overview_card"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            // Establishment label
            Text(
              text = establishmentDisplay.uppercase(),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 14.sp,
              ),
              color = SupervisorCompanyLabel,
            )

            // Dynamic team headline
            val teamHeadline = if (internCount == 1) {
              "1 intern. One shared goal."
            } else {
              "$internCount interns. One shared goal."
            }
            Text(
              text = teamHeadline,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                lineHeight = 29.sp,
              ),
              color = PureWhite,
              modifier = Modifier.fillMaxWidth(),
            )

            // Active interns row
            SupervisorStatRow(
              label = stringResource(id = R.string.ss_dashboard_active_interns_label),
              value = internCount.toString(),
            )

            // Attendance pending row
            SupervisorStatRow(
              label = stringResource(id = R.string.ss_dashboard_attendance_pending_label),
              value = pendingCount.toString(),
            )

            // Evaluations due row
            SupervisorStatRow(
              label = stringResource(id = R.string.ss_dashboard_evaluations_due_label),
              value = evaluationsDue.toString(),
            )
          }

          // 4. Attendance priority card (dynamic based on live pending count)
          val priorityTitle = when {
            pendingCount == 0 -> stringResource(id = R.string.ss_dashboard_all_caught_up_title)
            pendingCount == 1 -> "1 record needs your review"
            else -> "$pendingCount records need your review"
          }
          val prioritySubtitle = if (pendingCount == 0) {
            stringResource(id = R.string.ss_dashboard_all_caught_up_subtitle)
          } else {
            stringResource(id = R.string.ss_dashboard_priority_subtitle)
          }
          val priorityCta = if (pendingCount == 0) {
            stringResource(id = R.string.ss_dashboard_view_approved_cta)
          } else {
            stringResource(id = R.string.ss_dashboard_review_attendance_cta)
          }

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 160.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(18.dp)
              .testTag("ss_dashboard_attendance_priority_card"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = priorityTitle,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                lineHeight = 24.sp,
              ),
              color = DashboardTextPrimary,
              modifier = Modifier.fillMaxWidth(),
            )

            Text(
              text = prioritySubtitle,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
              ),
              color = OnboardingBodyGray,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 36.dp),
            )

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (pendingCount > 0) OnboardingBrandBlue else DashboardSoftBlueSurface)
                .clickable(onClick = onNavigateToAttendanceQueue)
                .padding(12.dp)
                .testTag("ss_review_attendance_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = priorityCta,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 13.sp,
                  lineHeight = 18.sp,
                  textAlign = TextAlign.Center,
                ),
                color = if (pendingCount > 0) PureWhite else OnboardingBrandBlue,
              )
            }
          }

          // 5. Quick access heading (font-weight: 700; font-size: 17px; line-height: 24px; color: #10254D)
          Text(
            text = stringResource(id = R.string.ss_dashboard_quick_access_title),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 17.sp,
              lineHeight = 24.sp,
            ),
            color = DashboardTextPrimary,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 24.dp),
          )

          // 6. Supervisor shortcuts row (width: 342px; minHeight: 75px; gap: 12px)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("ss_supervisor_shortcuts_row"),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            // My interns card (width: 165px; minHeight: 75px; padding: 16px; gap: 7px; background: #FFFFFF; border-radius: 20px)
            Column(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 75.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .clickable(onClick = onNavigateToInterns)
                .padding(16.dp)
                .testTag("ss_shortcut_my_interns"),
              verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
              Text(
                text = stringResource(id = R.string.ss_dashboard_my_interns_title),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 15.sp,
                  lineHeight = 21.sp,
                ),
                color = OnboardingBrandBlue,
              )

              Text(
                text = if (internCount == 1) "1 assigned intern" else "$internCount assigned interns",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 11.sp,
                  lineHeight = 15.sp,
                ),
                color = OnboardingBodyGray,
              )
            }

            // Evaluations card
            Column(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 75.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .clickable(onClick = onNavigateToEvaluateIntern)
                .padding(16.dp)
                .testTag("ss_shortcut_evaluations"),
              verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
              Text(
                text = stringResource(id = R.string.ss_dashboard_evaluations_title),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 15.sp,
                  lineHeight = 21.sp,
                ),
                color = OnboardingBrandBlue,
              )

              Text(
                text = "$evaluationsDue pending",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 11.sp,
                  lineHeight = 15.sp,
                ),
                color = OnboardingBodyGray,
              )
            }
          }

          // 7. Recent activity card (live latest activity log)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 71.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(DashboardSoftBlueSurface)
              .clickable(onClick = onNavigateToAttendanceQueue)
              .padding(16.dp)
              .testTag("ss_dashboard_recent_activity_card"),
            verticalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Text(
              text = stringResource(id = R.string.ss_dashboard_latest_update_title),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 17.sp,
              ),
              color = DashboardTextPrimary,
            )

            Text(
              text = overview.latestActivityMessage
                ?: stringResource(id = R.string.ss_dashboard_latest_update_body),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 17.sp,
              ),
              color = OnboardingBodyGray,
            )
          }
        }
      }
    }

    // Bottom navigation pinned at the bottom (no home indicator bar)
    SupervisorBottomNavigationBar(
      selectedTab = SupervisorBottomTab.Home,
      onHomeClick = {},
      onAttendanceClick = onNavigateToAttendanceQueue,
      onReportsClick = onNavigateToReports,
      onProfileClick = onNavigateToProfile,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .testTag("ss_dashboard_bottom_navigation"),
    )
  }
}

@Composable
private fun SupervisorStatRow(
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
        lineHeight = 17.sp,
      ),
      color = SupervisorStatLabel,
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

internal enum class SupervisorBottomTab {
  Home,
  Attendance,
  Reports,
  Profile,
}

@Composable
internal fun SupervisorBottomNavigationBar(
  selectedTab: SupervisorBottomTab,
  onHomeClick: () -> Unit,
  onAttendanceClick: () -> Unit,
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
      val isHomeSelected = selectedTab == SupervisorBottomTab.Home
      SupervisorBottomNavItem(
        label = stringResource(id = R.string.nav_home),
        isSelected = isHomeSelected,
        onClick = onHomeClick,
        modifier = Modifier
          .weight(1f)
          .testTag("ss_nav_item_home"),
      ) {
        SupervisorHomeVectorIcon(
          color = if (isHomeSelected) OnboardingBrandBlue else DashboardTextSecondary,
          modifier = Modifier.size(22.dp),
        )
      }

      // Attendance
      val isAttendanceSelected = selectedTab == SupervisorBottomTab.Attendance
      SupervisorBottomNavItem(
        label = stringResource(id = R.string.nav_attendance),
        isSelected = isAttendanceSelected,
        onClick = onAttendanceClick,
        modifier = Modifier
          .weight(1f)
          .testTag("ss_nav_item_attendance"),
      ) {
        SupervisorCalendarVectorIcon(
          color = if (isAttendanceSelected) OnboardingBrandBlue else DashboardTextSecondary,
          modifier = Modifier.size(22.dp),
        )
      }

      // Reports
      val isReportsSelected = selectedTab == SupervisorBottomTab.Reports
      SupervisorBottomNavItem(
        label = stringResource(id = R.string.nav_reports),
        isSelected = isReportsSelected,
        onClick = onReportsClick,
        modifier = Modifier
          .weight(1f)
          .testTag("ss_nav_item_reports"),
      ) {
        SupervisorChartVectorIcon(
          color = if (isReportsSelected) OnboardingBrandBlue else DashboardTextSecondary,
          modifier = Modifier.size(22.dp),
        )
      }

      // Profile
      val isProfileSelected = selectedTab == SupervisorBottomTab.Profile
      SupervisorBottomNavItem(
        label = stringResource(id = R.string.nav_profile),
        isSelected = isProfileSelected,
        onClick = onProfileClick,
        modifier = Modifier
          .weight(1f)
          .testTag("ss_nav_item_profile"),
      ) {
        SupervisorUserVectorIcon(
          color = if (isProfileSelected) OnboardingBrandBlue else DashboardTextSecondary,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

@Composable
private fun SupervisorBottomNavItem(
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
private fun SupervisorHomeVectorIcon(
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
private fun SupervisorCalendarVectorIcon(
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
private fun SupervisorChartVectorIcon(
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
private fun SupervisorUserVectorIcon(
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
private fun SupervisorDashboardScreenPreview() {
  MyApplicationTheme {
    SupervisorDashboardScreen(
      onNavigateToAttendanceQueue = {},
      onNavigateToInterns = {},
      onNavigateToEvaluateIntern = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
      onBackClick = {},
    )
  }
}
