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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.remember
import com.example.R
import com.example.data.AttendanceDateUtils
import com.example.data.AuthenticatedUser
import com.example.data.StudentAttendanceUiState
import com.example.data.local.AttendanceStatuses
import com.example.ui.theme.AttendanceAbsentBadgeBg
import com.example.ui.theme.AttendanceAbsentBadgeText
import com.example.ui.theme.AttendancePendingBadgeText
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardBottomNavBorder
import com.example.ui.theme.DashboardCheckInGreen
import com.example.ui.theme.DashboardHoursTotal
import com.example.ui.theme.DashboardProgressCardBg
import com.example.ui.theme.DashboardProgressFill
import com.example.ui.theme.DashboardProgressLabel
import com.example.ui.theme.DashboardProgressSummary
import com.example.ui.theme.DashboardProgressTrack
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.DashboardTextSecondary
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite

/**
 * 05 / Student dashboard Screen
 * Responsive for both standard (390x844) and smaller devices with smooth vertical scrolling in Screen body.
 */
@Composable
fun StudentDashboardScreen(
  currentUser: AuthenticatedUser? = null,
  attendanceState: StudentAttendanceUiState = StudentAttendanceUiState(),
  unreadNotificationCount: Int = 0,
  onNavigateToAttendance: () -> Unit,
  onNavigateToReports: () -> Unit,
  onNavigateToProfile: () -> Unit,
  onNavigateToOjtProgress: () -> Unit,
  onNavigateToMyCompany: () -> Unit,
  onNavigateToNotifications: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  val liveDateBanner = remember { AttendanceDateUtils.currentDashboardDateBanner() }
  val liveGreetingPrefix = remember { AttendanceDateUtils.currentGreetingPrefix() }

  val completedHours = if (attendanceState.studentUserId != 0L) {
    attendanceState.completedHours
  } else {
    currentUser?.completedHours ?: 0
  }
  val requiredHours = if (attendanceState.studentUserId != 0L) {
    attendanceState.requiredHours
  } else {
    currentUser?.requiredHours ?: 480
  }
  val progressPercent = if (requiredHours > 0) {
    ((completedHours * 100f) / requiredHours).toInt().coerceIn(0, 100)
  } else {
    0
  }
  val remainingHours = (requiredHours - completedHours).coerceAtLeast(0)
  val fillFraction = if (requiredHours > 0) {
    (completedHours.toFloat() / requiredHours.toFloat()).coerceIn(0.05f, 1f)
  } else {
    0.05f
  }
  val todayRecord = attendanceState.todayRecord
  val establishmentName = attendanceState.establishmentName ?: currentUser?.establishmentName

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("student_dashboard_root")
  ) {
    val isCompactDevice = maxHeight < 780.dp || maxWidth < 360.dp
    val horizontalPad = if (maxWidth < 360.dp) 16.dp else 24.dp
    val topPad = if (isCompactDevice) 16.dp else 20.dp
    val sectionGapDp = if (isCompactDevice) 11.dp else 13.dp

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
          // 0. Page header (width: 342px; height: 34px; gap: 10px)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 34.dp)
              .testTag("dashboard_header"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(id = R.string.dashboard_page_title),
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
                BellVectorIcon(
                  contentDescription = notificationsTitle,
                  modifier = Modifier
                    .size(22.dp)
                    .testTag("dashboard_bell_icon"),
                )
                if (unreadNotificationCount > 0) {
                  Box(
                    modifier = Modifier
                      .align(Alignment.TopEnd)
                      .size(7.dp)
                      .clip(CircleShape)
                      .background(OnboardingBrandBlue)
                      .testTag("dashboard_bell_unread_dot")
                  )
                }
              }
            }
          }

          // 1. Student greeting
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("dashboard_greeting_section"),
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Text(
              text = liveDateBanner,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 14.sp,
              ),
              color = DashboardTextSecondary,
            )

            Text(
              text = "$liveGreetingPrefix, ${currentUser?.firstName ?: "Juan"}",
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                lineHeight = 29.sp,
              ),
              color = DashboardTextPrimary,
            )
          }

          // 2. OJT hours overview
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 148.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(DashboardProgressCardBg)
              .clickable(onClick = onNavigateToOjtProgress)
              .padding(horizontal = 18.dp, vertical = 15.dp)
              .testTag("dashboard_ojt_hours_card"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = stringResource(id = R.string.dashboard_training_progress_label),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 14.sp,
              ),
              color = DashboardProgressLabel,
            )

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = completedHours.toString(),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 40.sp,
                  lineHeight = 56.sp,
                ),
                color = PureWhite,
              )

              Spacer(modifier = Modifier.width(8.dp))

              Text(
                text = "/ $requiredHours hours",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 16.sp,
                  lineHeight = 22.sp,
                ),
                color = DashboardHoursTotal,
              )
            }

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(DashboardProgressTrack),
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth(fillFraction)
                  .height(7.dp)
                  .clip(RoundedCornerShape(4.dp))
                  .background(DashboardProgressFill),
              )
            }

            val pendingSuffix = attendanceState.pendingHoursText?.let { "  ·  $it pending" } ?: ""
            Text(
              text = "$progressPercent% complete  ·  $remainingHours hours to go$pendingSuffix",
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 17.sp,
              ),
              color = DashboardProgressSummary,
            )
          }

          // 3. Today’s attendance (live Room state)
          val todayHeading = when {
            todayRecord == null || todayRecord.timeInMillis == null ->
              stringResource(id = R.string.dashboard_not_checked_in_title)
            todayRecord.status == AttendanceStatuses.CHECKED_IN ->
              stringResource(id = R.string.dashboard_checked_in_title)
            todayRecord.status == AttendanceStatuses.PRESENT ->
              stringResource(id = R.string.dashboard_verified_today_title)
            todayRecord.status == AttendanceStatuses.REJECTED ->
              stringResource(id = R.string.dashboard_correction_requested_title)
            else ->
              stringResource(id = R.string.dashboard_pending_review_title)
          }
          val todayClockColor = when {
            todayRecord == null || todayRecord.timeInMillis == null -> DashboardTextSecondary
            todayRecord.status == AttendanceStatuses.PENDING -> AttendancePendingBadgeText
            todayRecord.status == AttendanceStatuses.REJECTED -> AttendanceAbsentBadgeText
            else -> DashboardCheckInGreen
          }
          val todayCtaLabel = when {
            todayRecord == null || todayRecord.timeInMillis == null ->
              stringResource(id = R.string.attendance_record_time_in_cta)
            todayRecord.timeOutMillis == null ->
              stringResource(id = R.string.attendance_record_time_out_cta)
            todayRecord.status == AttendanceStatuses.REJECTED ->
              stringResource(id = R.string.attendance_resubmit_cta)
            else ->
              stringResource(id = R.string.dashboard_view_attendance_cta)
          }
          val todayTimeInValue = todayRecord?.timeInDisplay ?: "—"
          val todayLocationValue = todayRecord?.locationLabel?.takeIf { it.isNotBlank() }
            ?: establishmentName
            ?: stringResource(id = R.string.dashboard_placement_pending)

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 160.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(horizontal = 18.dp, vertical = 15.dp)
              .testTag("dashboard_todays_attendance_card"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 22.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              GreenClockVectorIcon(
                color = todayClockColor,
                contentDescription = stringResource(id = R.string.cd_checked_in_clock),
                modifier = Modifier.size(22.dp),
              )

              Spacer(modifier = Modifier.width(10.dp))

              Text(
                text = todayHeading,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 15.sp,
                  lineHeight = 21.sp,
                ),
                color = DashboardTextPrimary,
              )
            }

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 17.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(id = R.string.dashboard_time_in_label),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = DashboardTextSecondary,
                modifier = Modifier.weight(168.3f),
              )

              Spacer(modifier = Modifier.width(10.dp))

              Text(
                text = todayTimeInValue,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = DashboardTextPrimary,
                modifier = Modifier.weight(127.7f),
              )
            }

            if (todayRecord?.timeOutMillis != null) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 17.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = stringResource(id = R.string.attendance_time_out_label),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                  ),
                  color = DashboardTextSecondary,
                  modifier = Modifier.weight(168.3f),
                )

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                  text = "${todayRecord.timeOutDisplay} (${todayRecord.durationDisplay})",
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                  ),
                  color = DashboardTextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(127.7f),
                )
              }
            }

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 17.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(id = R.string.dashboard_location_label),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = DashboardTextSecondary,
                modifier = Modifier.weight(168.3f),
              )

              Spacer(modifier = Modifier.width(10.dp))

              Text(
                text = todayLocationValue,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = DashboardTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(127.7f),
              )
            }

            if (todayRecord?.status == AttendanceStatuses.REJECTED && !todayRecord.supervisorNote.isNullOrBlank()) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(10.dp))
                  .background(AttendanceAbsentBadgeBg)
                  .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Text(
                  text = stringResource(id = R.string.attendance_supervisor_note_label),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                  ),
                  color = AttendanceAbsentBadgeText,
                )
                Text(
                  text = todayRecord.supervisorNote,
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                  ),
                  color = DashboardTextPrimary,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(DashboardSoftBlueSurface)
                .clickable(onClick = onNavigateToAttendance)
                .padding(horizontal = 16.dp, vertical = 15.dp)
                .testTag("view_attendance_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = todayCtaLabel,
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

          // 4. Quick access title (width: 342px; height: 24px)
          Text(
            text = stringResource(id = R.string.dashboard_quick_access_title),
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

          // 5. Quick actions row (width: 342px; minHeight: 106px; gap: 12px)
          val ojtProgressTitle = stringResource(id = R.string.dashboard_ojt_progress_title)
          val myCompanyTitle = stringResource(id = R.string.dashboard_my_company_title)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("dashboard_quick_actions_row"),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            // OJT progress card (width: 165px; minHeight: 106px; padding: 18px; gap: 8px; background: #FFFFFF; border-radius: 20px)
            Column(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 106.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .clickable(onClick = onNavigateToOjtProgress)
                .padding(18.dp)
                .testTag("quick_action_ojt_progress"),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ChartVectorIcon(
                color = OnboardingBrandBlue,
                modifier = Modifier.size(22.dp),
              )

              Text(
                text = ojtProgressTitle,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 13.sp,
                  lineHeight = 18.sp,
                ),
                color = DashboardTextPrimary,
              )

              Text(
                text = stringResource(id = R.string.dashboard_ojt_progress_subtitle),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 10.sp,
                  lineHeight = 14.sp,
                ),
                color = DashboardTextSecondary,
              )
            }

            // My company card (width: 165px; minHeight: 106px; padding: 18px; gap: 8px; background: #FFFFFF; border-radius: 20px)
            Column(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 106.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .clickable(onClick = onNavigateToMyCompany)
                .padding(18.dp)
                .testTag("quick_action_my_company"),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              BuildingVectorIcon(
                color = OnboardingBrandBlue,
                modifier = Modifier.size(22.dp),
              )

              Text(
                text = myCompanyTitle,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 13.sp,
                  lineHeight = 18.sp,
                ),
                color = DashboardTextPrimary,
              )

              Text(
                text = stringResource(id = R.string.dashboard_my_company_subtitle),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 10.sp,
                  lineHeight = 14.sp,
                ),
                color = DashboardTextSecondary,
              )
            }
          }

          // 6. Recent activity card (width: 342px; minHeight: 68px; padding: 15px 18px; gap: 5px; background: #E8EFFF; border-radius: 20px)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 68.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(DashboardSoftBlueSurface)
              .clickable(onClick = onNavigateToAttendance)
              .padding(horizontal = 18.dp, vertical = 15.dp)
              .testTag("dashboard_recent_activity_card"),
            verticalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Text(
              text = stringResource(id = R.string.dashboard_recent_activity_title),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                lineHeight = 18.sp,
              ),
              color = DashboardTextPrimary,
            )

            Text(
              text = attendanceState.latestActivityMessage
                ?: stringResource(id = R.string.dashboard_no_recent_activity),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                lineHeight = 15.sp,
              ),
              color = DashboardTextSecondary,
            )
          }
        }
      }
    }

    // Bottom navigation pinned at the bottom
    val navAttendanceLabel = stringResource(id = R.string.nav_attendance)
    val navReportsLabel = stringResource(id = R.string.nav_reports)
    val navProfileLabel = stringResource(id = R.string.nav_profile)

    Box(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .background(PureWhite)
        .border(width = 1.dp, color = DashboardBottomNavBorder)
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(vertical = 14.dp, horizontal = 18.dp)
        .testTag("dashboard_bottom_navigation")
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Home (active)
        BottomNavItem(
          label = stringResource(id = R.string.nav_home),
          isSelected = true,
          onClick = {},
          modifier = Modifier
            .weight(1f)
            .testTag("nav_item_home"),
        ) {
          HomeVectorIcon(
            color = OnboardingBrandBlue,
            modifier = Modifier.size(22.dp),
          )
        }

        // Attendance
        BottomNavItem(
          label = navAttendanceLabel,
          isSelected = false,
          onClick = onNavigateToAttendance,
          modifier = Modifier
            .weight(1f)
            .testTag("nav_item_attendance"),
        ) {
          CalendarVectorIcon(
            color = DashboardTextSecondary,
            modifier = Modifier.size(22.dp),
          )
        }

        // Reports
        BottomNavItem(
          label = navReportsLabel,
          isSelected = false,
          onClick = onNavigateToReports,
          modifier = Modifier
            .weight(1f)
            .testTag("nav_item_reports"),
        ) {
          ChartVectorIcon(
            color = DashboardTextSecondary,
            modifier = Modifier.size(22.dp),
          )
        }

        // Profile
        BottomNavItem(
          label = navProfileLabel,
          isSelected = false,
          onClick = onNavigateToProfile,
          modifier = Modifier
            .weight(1f)
            .testTag("nav_item_profile"),
        ) {
          UserVectorIcon(
            color = DashboardTextSecondary,
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun BottomNavItem(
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

/**
 * 22dp Bell icon (left: 20.83%, right: 20.83%, top: 16.67%, bottom: 16.67%; border: 1.8px solid #10254D).
 */
@Composable
private fun BellVectorIcon(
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
    drawPath(path = bellPath, color = DashboardTextPrimary, style = stroke)

    // Clapper arc at bottom
    drawArc(
      color = DashboardTextPrimary,
      startAngle = 20f,
      sweepAngle = 140f,
      useCenter = false,
      topLeft = Offset(w * 0.41f, h * 0.72f),
      size = Size(w * 0.18f, h * 0.14f),
      style = stroke,
    )
  }
}

/**
 * 22dp Green Clock icon (border: 1.8px solid #168565).
 */
@Composable
private fun GreenClockVectorIcon(
  color: Color = DashboardCheckInGreen,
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
      radius = w * 0.375f,
      center = Offset(w * 0.5f, h * 0.5f),
      style = stroke,
    )

    val handsPath = Path().apply {
      moveTo(w * 0.50f, h * 0.2917f)
      lineTo(w * 0.50f, h * 0.50f)
      lineTo(w * 0.625f, h * 0.5833f)
    }
    drawPath(path = handsPath, color = color, style = stroke)
  }
}

/**
 * 22dp Chart icon (L-axis + 3 vertical bars, border: 1.8px solid).
 */
@Composable
private fun ChartVectorIcon(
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

    // L-axis: left 16.67%, right 12.5%, top 12.5%, bottom 12.5%
    val axisPath = Path().apply {
      moveTo(w * 0.1667f, h * 0.125f)
      lineTo(w * 0.1667f, h * 0.875f)
      lineTo(w * 0.875f, h * 0.875f)
    }
    drawPath(path = axisPath, color = color, style = stroke)

    // 3 vertical bars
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

/**
 * 22dp Building icon (left: 8.33%, right: 8.33%, top: 16.67%, bottom: 12.5%; border: 1.8px solid #245FF2).
 */
@Composable
private fun BuildingVectorIcon(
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

    // Base ground line
    drawLine(
      color = color,
      start = Offset(w * 0.0833f, h * 0.875f),
      end = Offset(w * 0.9167f, h * 0.875f),
      strokeWidth = strokeWidthPx,
      cap = StrokeCap.Round,
    )

    // Main left tower
    val mainTower = Path().apply {
      moveTo(w * 0.1667f, h * 0.875f)
      lineTo(w * 0.1667f, h * 0.1667f)
      lineTo(w * 0.60f, h * 0.1667f)
      lineTo(w * 0.60f, h * 0.875f)
    }
    drawPath(path = mainTower, color = color, style = stroke)

    // Right annex wing
    val rightWing = Path().apply {
      moveTo(w * 0.60f, h * 0.44f)
      lineTo(w * 0.8333f, h * 0.44f)
      lineTo(w * 0.8333f, h * 0.875f)
    }
    drawPath(path = rightWing, color = color, style = stroke)

    // 3 horizontal window lines inside main tower
    listOf(0.34f, 0.50f, 0.66f).forEach { yRatio ->
      drawLine(
        color = color,
        start = Offset(w * 0.30f, h * yRatio),
        end = Offset(w * 0.46f, h * yRatio),
        strokeWidth = strokeWidthPx,
        cap = StrokeCap.Round,
      )
    }
  }
}

/**
 * 22dp Home icon (left: 12.5%, right: 12.5%, top: 12.5%, bottom: 16.67%; border: 1.8px solid).
 */
@Composable
private fun HomeVectorIcon(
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

/**
 * 22dp Calendar icon (border: 1.8px solid #61718C).
 */
@Composable
private fun CalendarVectorIcon(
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

    // Calendar rounded body: left 12.5%, right 12.5%, top 20.83%, bottom 12.5%
    drawRoundRect(
      color = color,
      topLeft = Offset(w * 0.125f, h * 0.2083f),
      size = Size(w * 0.75f, h * 0.6667f),
      cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
      style = stroke,
    )

    // Top rings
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

    // Horizontal divider line
    drawLine(
      color = color,
      start = Offset(w * 0.125f, h * 0.44f),
      end = Offset(w * 0.875f, h * 0.44f),
      strokeWidth = strokeWidthPx,
      cap = StrokeCap.Round,
    )

    // 2 dots inside calendar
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

/**
 * 22dp User Profile icon (head circle + shoulders arch, border: 1.8px solid #61718C).
 */
@Composable
private fun UserVectorIcon(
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

    // Head circle: left 33.33%, right 33.33%, top 16.67%, bottom 50%
    drawCircle(
      color = color,
      radius = w * 0.1667f,
      center = Offset(w * 0.50f, h * 0.3333f),
      style = stroke,
    )

    // Shoulders arch: left 16.67%, right 16.67%, top 45.83%, bottom 12.5%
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
private fun StudentDashboardScreenPreview() {
  MyApplicationTheme {
    StudentDashboardScreen(
      onNavigateToAttendance = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
      onNavigateToOjtProgress = {},
      onNavigateToMyCompany = {},
      onNavigateToNotifications = {},
      onBackClick = {},
    )
  }
}

@Preview(showBackground = true, widthDp = 320, heightDp = 640)
@Composable
private fun StudentDashboardCompactPreview() {
  MyApplicationTheme {
    StudentDashboardScreen(
      onNavigateToAttendance = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
      onNavigateToOjtProgress = {},
      onNavigateToMyCompany = {},
      onNavigateToNotifications = {},
      onBackClick = {},
    )
  }
}
