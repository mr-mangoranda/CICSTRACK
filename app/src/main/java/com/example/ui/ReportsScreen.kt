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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.AttendanceDateUtils
import com.example.data.AttendanceRecordItem
import com.example.data.AuthenticatedUser
import com.example.data.StudentAttendanceUiState
import com.example.data.YearMonthKey
import com.example.data.local.AttendanceStatuses
import com.example.ui.theme.AttendanceAbsentBadgeBg
import com.example.ui.theme.AttendanceAbsentBadgeText
import com.example.ui.theme.AttendancePendingBadgeBg
import com.example.ui.theme.AttendancePendingBadgeText
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardBottomNavBorder
import com.example.ui.theme.DashboardCheckInGreen
import com.example.ui.theme.DashboardHoursTotal
import com.example.ui.theme.DashboardProgressCardBg
import com.example.ui.theme.DashboardProgressLabel
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.DashboardTextSecondary
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.ReportsBarLightBlue
import com.example.ui.theme.ReportsPerformanceBg
import java.util.Locale

private const val DETAILED_RECORDS_PAGE_SIZE = 4

/**
 * 11 / Reports & 12 / Detailed records Screen
 * Live Room-backed monthly summaries, proportional weekly bar chart,
 * paginated daily logs with task summaries, and an in-app printable DTR preview modal.
 */
@Composable
fun ReportsScreen(
  currentUser: AuthenticatedUser? = null,
  attendanceState: StudentAttendanceUiState = StudentAttendanceUiState(),
  unreadNotificationCount: Int = 0,
  onNavigateToHome: () -> Unit,
  onNavigateToAttendance: () -> Unit,
  onNavigateToProfile: () -> Unit,
  onNavigateToNotifications: () -> Unit,
  onBackClick: () -> Unit,
  initialTab: Int = 0,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  var selectedTab by rememberSaveable { mutableIntStateOf(initialTab) }

  val availableMonths = remember(attendanceState.records) { attendanceState.availableMonths }
  val defaultMonth = remember(attendanceState.records) {
    val latestLoggedDate = attendanceState.records.maxByOrNull { it.dateKey }?.dateKey
    if (latestLoggedDate != null) {
      AttendanceDateUtils.yearMonthFromDateKey(latestLoggedDate)
    } else {
      AttendanceDateUtils.currentYearMonth()
    }
  }

  var selectedYear by rememberSaveable { mutableIntStateOf(defaultMonth.year) }
  var selectedMonth by rememberSaveable { mutableIntStateOf(defaultMonth.monthZeroBased) }
  val selectedMonthKey = remember(selectedYear, selectedMonth) { YearMonthKey(selectedYear, selectedMonth) }

  var currentPage by rememberSaveable(selectedYear, selectedMonth) { mutableIntStateOf(0) }
  var showMonthPickerDialog by rememberSaveable { mutableStateOf(false) }
  var showPrintablePreview by rememberSaveable { mutableStateOf(false) }
  var previewFocusDetailed by rememberSaveable { mutableStateOf(false) }

  val monthRecords = remember(attendanceState.records, selectedMonthKey) {
    attendanceState.recordsForMonth(selectedMonthKey)
  }
  val weeklyBuckets = remember(attendanceState.records, selectedMonthKey) {
    attendanceState.weeklyBucketsForMonth(selectedMonthKey)
  }
  val loggedMinutes = remember(attendanceState.records, selectedMonthKey) {
    attendanceState.loggedMinutesForMonth(selectedMonthKey)
  }
  val approvedDays = remember(monthRecords) {
    monthRecords.count { it.status == AttendanceStatuses.PRESENT }
  }
  val pendingDays = remember(monthRecords) {
    monthRecords.count {
      it.status == AttendanceStatuses.PENDING || it.status == AttendanceStatuses.CHECKED_IN
    }
  }
  val returnedDays = remember(monthRecords) {
    monthRecords.count { it.status == AttendanceStatuses.REJECTED }
  }
  val totalPages = ((monthRecords.size + DETAILED_RECORDS_PAGE_SIZE - 1) / DETAILED_RECORDS_PAGE_SIZE).coerceAtLeast(1)
  val safePage = currentPage.coerceIn(0, totalPages - 1)
  val pageStartIndex = safePage * DETAILED_RECORDS_PAGE_SIZE
  val pageEndIndex = (pageStartIndex + DETAILED_RECORDS_PAGE_SIZE).coerceAtMost(monthRecords.size)
  val pagedRecords = if (monthRecords.isEmpty()) {
    emptyList()
  } else {
    monthRecords.subList(pageStartIndex, pageEndIndex)
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("reports_screen_root")
  ) {
    val isCompactDevice = maxHeight < 780.dp || maxWidth < 360.dp
    val horizontalPad = if (maxWidth < 360.dp) 16.dp else 24.dp
    val topPad = if (isCompactDevice) 16.dp else 20.dp
    val sectionGapDp = if (isCompactDevice) 12.dp else 14.dp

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
          // 0. Page header
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 34.dp)
              .testTag("reports_header"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(id = R.string.reports_page_title),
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
                ReportsBellVectorIcon(
                  contentDescription = notificationsTitle,
                  modifier = Modifier
                    .size(22.dp)
                    .testTag("reports_bell_icon"),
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

          // 1. Report tabs segmented toggle
          val isSummarySelected = selectedTab == 0
          val isDetailedSelected = selectedTab == 1
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(43.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(DashboardSoftBlueSurface)
              .padding(4.dp)
              .testTag("reports_tabs_toggle"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .weight(1f)
                .height(35.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(if (isSummarySelected) PureWhite else DashboardSoftBlueSurface)
                .clickable { selectedTab = 0 }
                .testTag("tab_summary"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(id = R.string.reports_tab_summary),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                  textAlign = TextAlign.Center,
                ),
                color = if (isSummarySelected) OnboardingBrandBlue else DashboardTextSecondary,
              )
            }

            Box(
              modifier = Modifier
                .weight(1f)
                .height(35.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(if (isDetailedSelected) PureWhite else DashboardSoftBlueSurface)
                .clickable { selectedTab = 1 }
                .testTag("tab_detailed_records"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(id = R.string.reports_tab_detailed_records),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                  textAlign = TextAlign.Center,
                ),
                color = if (isDetailedSelected) OnboardingBrandBlue else DashboardTextSecondary,
              )
            }
          }

          val monthUpperLabel = AttendanceDateUtils.formatUpperMonthYear(selectedMonthKey)
          val loggedDurationHeadline = if (loggedMinutes <= 0) {
            "0 hours logged"
          } else {
            "${AttendanceDateUtils.formatDuration(loggedMinutes)} logged"
          }
          val summarySubtitle = when {
            monthRecords.isEmpty() -> stringResource(id = R.string.reports_no_records_month)
            returnedDays > 0 -> "$approvedDays verified · $pendingDays pending · $returnedDays returned"
            pendingDays > 0 -> "$approvedDays verified · $pendingDays pending review"
            else -> "$approvedDays days verified · 0 pending"
          }

          if (isSummarySelected) {
            // ==================== SUMMARY VIEW ====================
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 115.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(DashboardProgressCardBg)
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .testTag("reports_november_summary_card"),
              verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = monthUpperLabel,
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                  ),
                  color = DashboardProgressLabel,
                )

                Text(
                  text = stringResource(id = R.string.reports_detailed_change_month),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                  ),
                  color = PureWhite,
                  modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showMonthPickerDialog = true }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .testTag("reports_summary_change_month"),
                )
              }

              Text(
                text = loggedDurationHeadline,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 26.sp,
                  lineHeight = 36.sp,
                ),
                color = PureWhite,
              )

              Text(
                text = summarySubtitle,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = DashboardHoursTotal,
              )
            }

            // 3. Weekly OJT hours card (live normalized bar chart)
            val maxWeekMinutes = weeklyBuckets.maxOfOrNull { it.minutes }?.coerceAtLeast(1) ?: 1
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 194.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .testTag("reports_weekly_hours_card"),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Text(
                text = stringResource(id = R.string.reports_hours_by_week_title),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 15.sp,
                  lineHeight = 21.sp,
                ),
                color = DashboardTextPrimary,
              )

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(127.dp),
                horizontalArrangement = Arrangement.spacedBy(if (isCompactDevice) 8.dp else 14.dp),
                verticalAlignment = Alignment.Bottom,
              ) {
                weeklyBuckets.forEach { bucket ->
                  val ratio = (bucket.minutes.toFloat() / maxWeekMinutes.toFloat()).coerceIn(0f, 1f)
                  val heightDp = if (bucket.minutes <= 0) 8.dp else (16f + ratio * 68f).dp
                  val isPeak = bucket.minutes > 0 && bucket.minutes == maxWeekMinutes
                  WeeklyBarItem(
                    hoursText = bucket.hoursDisplay,
                    weekLabel = bucket.label,
                    barHeight = heightDp,
                    barColor = if (isPeak) OnboardingBrandBlue else ReportsBarLightBlue,
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }

            // 4. Live Overall performance card
            val hasEvaluation = attendanceState.evaluationCompleted && attendanceState.evaluationScore > 0f
            val perfKicker = if (hasEvaluation) {
              stringResource(id = R.string.reports_on_track_label)
            } else {
              stringResource(id = R.string.reports_performance_pending_label)
            }
            val perfHeadline = if (hasEvaluation) {
              "${String.format(Locale.US, "%.1f", attendanceState.evaluationScore)} / 5.0"
            } else if (attendanceState.attendanceRate > 0) {
              "${attendanceState.attendanceRate}% attendance"
            } else {
              stringResource(id = R.string.reports_performance_pending_title)
            }
            val perfDescription = if (hasEvaluation) {
              "Based on your Site Supervisor evaluation and ${attendanceState.attendanceRate}% verified attendance."
            } else {
              "${attendanceState.completedHours} verified OJT hours logged so far. Your supervisor rating will appear here once submitted."
            }

            Column(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 127.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(ReportsPerformanceBg)
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .testTag("reports_performance_card"),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = perfKicker,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 10.sp,
                  lineHeight = 14.sp,
                ),
                color = DashboardCheckInGreen,
              )

              Text(
                text = perfHeadline,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 22.sp,
                  lineHeight = 31.sp,
                ),
                color = DashboardTextPrimary,
              )

              Text(
                text = perfDescription,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = DashboardTextSecondary,
              )
            }

            // 5. Open printable report preview button
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(OnboardingBrandBlue)
                .clickable {
                  previewFocusDetailed = false
                  showPrintablePreview = true
                }
                .padding(horizontal = 16.dp, vertical = 15.dp)
                .testTag("download_report_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(id = R.string.reports_download_cta),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 14.sp,
                  lineHeight = 20.sp,
                  textAlign = TextAlign.Center,
                ),
                color = PureWhite,
              )
            }

            Text(
              text = stringResource(id = R.string.reports_pdf_caption),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 10.sp,
                lineHeight = 14.sp,
              ),
              color = DashboardTextSecondary,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("reports_pdf_caption"),
            )
          } else {
            // ==================== DETAILED RECORDS VIEW ====================
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 84.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(DashboardProgressCardBg)
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .testTag("reports_detailed_month_overview_card"),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = monthUpperLabel,
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                  ),
                  color = DashboardProgressLabel,
                )

                Text(
                  text = stringResource(id = R.string.reports_detailed_change_month),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                  ),
                  color = PureWhite,
                  modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showMonthPickerDialog = true }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .testTag("reports_change_month_button"),
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = loggedDurationHeadline,
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 28.sp,
                  ),
                  color = PureWhite,
                )

                Text(
                  text = "${monthRecords.size} records",
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                  ),
                  color = DashboardHoursTotal,
                )
              }
            }

            // 3. Live Attendance records card with dynamic status badge & pagination
            val (badgeLabel, badgeBg, badgeText) = when {
              monthRecords.isEmpty() -> Triple("No logs", DashboardSoftBlueSurface, OnboardingBrandBlue)
              returnedDays > 0 -> Triple("Action needed", AttendanceAbsentBadgeBg, AttendanceAbsentBadgeText)
              pendingDays > 0 -> Triple("Pending review", AttendancePendingBadgeBg, AttendancePendingBadgeText)
              else -> Triple("All verified", ReportsPerformanceBg, DashboardCheckInGreen)
            }

            Column(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 240.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .testTag("reports_detailed_records_card"),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 21.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = stringResource(id = R.string.reports_detailed_card_title),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                  ),
                  color = DashboardTextPrimary,
                )

                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(badgeBg)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = badgeLabel,
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 10.sp,
                      lineHeight = 14.sp,
                    ),
                    color = badgeText,
                  )
                }
              }

              if (pagedRecords.isEmpty()) {
                Text(
                  text = stringResource(id = R.string.reports_no_records_month),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                  ),
                  color = DashboardTextSecondary,
                  modifier = Modifier.padding(vertical = 14.dp),
                )
              } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                  pagedRecords.forEach { rec ->
                    DetailedRecordEntryRow(record = rec)
                  }
                }

                // Live pagination row
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 32.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "Showing ${pageStartIndex + 1}–$pageEndIndex of ${monthRecords.size}",
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.Normal,
                      fontSize = 10.sp,
                      lineHeight = 14.sp,
                    ),
                    color = DashboardTextSecondary,
                  )

                  Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    if (safePage > 0) {
                      Text(
                        text = stringResource(id = R.string.reports_pagination_prev),
                        style = TextStyle(
                          fontFamily = InterFontFamily,
                          fontWeight = FontWeight.SemiBold,
                          fontSize = 11.sp,
                          lineHeight = 15.sp,
                        ),
                        color = OnboardingBrandBlue,
                        modifier = Modifier
                          .clip(RoundedCornerShape(6.dp))
                          .clickable { currentPage = (safePage - 1).coerceAtLeast(0) }
                          .padding(horizontal = 4.dp, vertical = 4.dp)
                          .testTag("reports_pagination_prev_button"),
                      )
                    }
                    if (safePage < totalPages - 1) {
                      Text(
                        text = stringResource(id = R.string.reports_pagination_next),
                        style = TextStyle(
                          fontFamily = InterFontFamily,
                          fontWeight = FontWeight.SemiBold,
                          fontSize = 11.sp,
                          lineHeight = 15.sp,
                        ),
                        color = OnboardingBrandBlue,
                        modifier = Modifier
                          .clip(RoundedCornerShape(6.dp))
                          .clickable { currentPage = (safePage + 1).coerceAtMost(totalPages - 1) }
                          .padding(horizontal = 4.dp, vertical = 4.dp)
                          .testTag("reports_pagination_next_button"),
                      )
                    }
                  }
                }
              }
            }

            // 4. Open printable DTR preview CTA
            Column(
              modifier = Modifier.fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(OnboardingBrandBlue)
                  .clickable {
                    previewFocusDetailed = true
                    showPrintablePreview = true
                  }
                  .testTag("download_detailed_records_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(id = R.string.reports_detailed_download_cta),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                  ),
                  color = PureWhite,
                )
              }

              Text(
                text = stringResource(id = R.string.reports_pdf_caption),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 10.sp,
                  lineHeight = 14.sp,
                  textAlign = TextAlign.Center,
                ),
                color = DashboardTextSecondary,
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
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
        .testTag("reports_bottom_navigation")
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ReportsBottomNavItem(
          label = stringResource(id = R.string.nav_home),
          isSelected = false,
          onClick = onNavigateToHome,
          modifier = Modifier
            .weight(1f)
            .testTag("reports_nav_home"),
        ) {
          ReportsHomeVectorIcon(
            color = DashboardTextSecondary,
            modifier = Modifier.size(22.dp),
          )
        }

        ReportsBottomNavItem(
          label = stringResource(id = R.string.nav_attendance),
          isSelected = false,
          onClick = onNavigateToAttendance,
          modifier = Modifier
            .weight(1f)
            .testTag("reports_nav_attendance"),
        ) {
          ReportsCalendarVectorIcon(
            color = DashboardTextSecondary,
            modifier = Modifier.size(22.dp),
          )
        }

        ReportsBottomNavItem(
          label = stringResource(id = R.string.nav_reports),
          isSelected = true,
          onClick = {},
          modifier = Modifier
            .weight(1f)
            .testTag("reports_nav_reports"),
        ) {
          ReportsChartVectorIcon(
            color = OnboardingBrandBlue,
            modifier = Modifier.size(22.dp),
          )
        }

        ReportsBottomNavItem(
          label = stringResource(id = R.string.nav_profile),
          isSelected = false,
          onClick = onNavigateToProfile,
          modifier = Modifier
            .weight(1f)
            .testTag("reports_nav_profile"),
        ) {
          ReportsUserVectorIcon(
            color = DashboardTextSecondary,
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }

    if (showMonthPickerDialog) {
      ReportsMonthPickerDialog(
        months = availableMonths,
        selectedMonth = selectedMonthKey,
        onSelectMonth = { chosen ->
          selectedYear = chosen.year
          selectedMonth = chosen.monthZeroBased
          currentPage = 0
          showMonthPickerDialog = false
        },
        onDismiss = { showMonthPickerDialog = false },
      )
    }

    if (showPrintablePreview) {
      PrintableReportPreviewDialog(
        currentUser = currentUser,
        attendanceState = attendanceState,
        monthKey = selectedMonthKey,
        focusDetailedLog = previewFocusDetailed,
        onDismiss = { showPrintablePreview = false },
      )
    }
  }
}

@Composable
private fun ReportsMonthPickerDialog(
  months: List<YearMonthKey>,
  selectedMonth: YearMonthKey,
  onSelectMonth: (YearMonthKey) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("reports_month_picker_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = stringResource(id = R.string.reports_choose_month_title),
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            lineHeight = 24.sp,
          ),
          color = DashboardTextPrimary,
        )

        months.forEach { month ->
          val isSelected = month.storageKey == selectedMonth.storageKey
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(if (isSelected) DashboardSoftBlueSurface else DashboardBg)
              .clickable { onSelectMonth(month) }
              .padding(horizontal = 14.dp, vertical = 12.dp)
              .testTag("reports_month_option_${month.storageKey}"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = month.displayLabel(),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.sp,
              ),
              color = if (isSelected) OnboardingBrandBlue else DashboardTextPrimary,
            )
            if (isSelected) {
              Text(
                text = "Selected",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 11.sp,
                ),
                color = OnboardingBrandBlue,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DetailedRecordEntryRow(
  record: AttendanceRecordItem,
) {
  val dateText = AttendanceDateUtils.formatHistoryRowDate(record.dateKey)
  val statusLabel = when (record.status) {
    AttendanceStatuses.PRESENT -> "Verified"
    AttendanceStatuses.PENDING -> "Pending"
    AttendanceStatuses.CHECKED_IN -> "Checked in"
    AttendanceStatuses.REJECTED -> "Returned"
    else -> "Absent"
  }
  val hoursColor = when (record.status) {
    AttendanceStatuses.PRESENT -> OnboardingBrandBlue
    AttendanceStatuses.PENDING -> AttendancePendingBadgeText
    AttendanceStatuses.REJECTED -> AttendanceAbsentBadgeText
    else -> DashboardTextSecondary
  }
  val hoursText = if (record.creditedMinutes > 0) {
    "${record.durationDisplay} · $statusLabel"
  } else {
    statusLabel
  }
  val shiftText = "Time in ${record.timeInDisplay} · Time out ${record.timeOutDisplay}"

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 60.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = dateText,
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 17.sp,
          ),
          color = DashboardTextPrimary,
        )

        Text(
          text = hoursText,
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            lineHeight = 16.sp,
          ),
          color = hoursColor,
        )
      }

      Text(
        text = shiftText,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 10.sp,
          lineHeight = 14.sp,
        ),
        color = DashboardTextSecondary,
      )

      record.taskLog?.takeIf { it.isNotBlank() }?.let { task ->
        Text(
          text = "Tasks: $task",
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 10.sp,
            lineHeight = 14.sp,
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
        .height(1.dp)
        .background(DashboardBottomNavBorder)
    )
  }
}

@Composable
private fun WeeklyBarItem(
  hoursText: String,
  weekLabel: String,
  barHeight: Dp,
  barColor: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(7.dp),
  ) {
    Text(
      text = hoursText,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        textAlign = TextAlign.Center,
      ),
      color = DashboardTextPrimary,
    )

    Box(
      modifier = Modifier
        .width(38.dp)
        .height(barHeight)
        .clip(RoundedCornerShape(6.dp))
        .background(barColor)
    )

    Text(
      text = weekLabel,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        textAlign = TextAlign.Center,
      ),
      color = DashboardTextSecondary,
    )
  }
}

@Composable
private fun ReportsBottomNavItem(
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
private fun ReportsBellVectorIcon(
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

@Composable
private fun ReportsHomeVectorIcon(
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
private fun ReportsCalendarVectorIcon(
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
private fun ReportsChartVectorIcon(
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
private fun ReportsUserVectorIcon(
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
private fun ReportsScreenPreview() {
  MyApplicationTheme {
    ReportsScreen(
      onNavigateToHome = {},
      onNavigateToAttendance = {},
      onNavigateToProfile = {},
      onNavigateToNotifications = {},
      onBackClick = {},
    )
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ReportsDetailedRecordsPreview() {
  MyApplicationTheme {
    ReportsScreen(
      onNavigateToHome = {},
      onNavigateToAttendance = {},
      onNavigateToProfile = {},
      onNavigateToNotifications = {},
      onBackClick = {},
      initialTab = 1,
    )
  }
}
