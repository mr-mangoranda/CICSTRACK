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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AttendanceActionResult
import com.example.data.AttendanceDateUtils
import com.example.data.AttendanceRecordItem
import com.example.data.StudentAttendanceUiState
import com.example.data.TaskLogUpdateResult
import com.example.data.YearMonthKey
import com.example.data.local.AttendanceStatuses
import com.example.ui.theme.AttendanceAbsentBadgeBg
import com.example.ui.theme.AttendanceAbsentBadgeText
import com.example.ui.theme.AttendanceCheckedInBadgeBg
import com.example.ui.theme.AttendanceCheckedInBadgeText
import com.example.ui.theme.AttendancePendingBadgeBg
import com.example.ui.theme.AttendancePendingBadgeText
import com.example.ui.theme.AttendanceTodayOutline
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardBottomNavBorder
import com.example.ui.theme.DashboardCheckInGreen
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.DashboardTextSecondary
import com.example.ui.theme.HistoryPresentBadgeBg
import com.example.ui.theme.HistoryPresentBadgeText
import com.example.ui.theme.HistoryRecordDivider
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite

/**
 * 06 / Attendance Screen (Live Room-backed "This month" calendar & "History" views)
 * Supports interactive month switching, clickable calendar days, GPS-verified Time In / Time Out
 * with graceful fallback, and supervisor pending-review lifecycle.
 */
@Composable
fun AttendanceScreen(
  attendanceState: StudentAttendanceUiState = StudentAttendanceUiState(),
  onRecordTimeIn: (
    verificationMode: String,
    latitude: Double?,
    longitude: Double?,
    note: String?,
    onResult: (AttendanceActionResult) -> Unit,
  ) -> Unit = { _, _, _, _, _ -> },
  onRecordTimeOut: (
    verificationMode: String,
    latitude: Double?,
    longitude: Double?,
    note: String?,
    taskLog: String?,
    onResult: (AttendanceActionResult) -> Unit,
  ) -> Unit = { _, _, _, _, _, _ -> },
  onResubmitReturnedAttendance: (
    recordId: Long,
    verificationMode: String,
    latitude: Double?,
    longitude: Double?,
    note: String?,
    taskLog: String?,
    onResult: (AttendanceActionResult) -> Unit,
  ) -> Unit = { _, _, _, _, _, _, _ -> },
  onUpdateTaskLog: (
    recordId: Long,
    taskLog: String,
    onResult: (TaskLogUpdateResult) -> Unit,
  ) -> Unit = { _, _, _ -> },
  onNavigateToHome: () -> Unit,
  onNavigateToReports: () -> Unit,
  onNavigateToProfile: () -> Unit,
  onNavigateToNotifications: () -> Unit,
  onBackClick: () -> Unit,
  initialTab: Int = 0,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  var selectedTab by rememberSaveable { mutableIntStateOf(initialTab) } // 0 = This month, 1 = History

  val initialCurrentMonth = remember { AttendanceDateUtils.currentYearMonth() }
  val initialPrevMonth = remember(initialCurrentMonth) { initialCurrentMonth.plusMonths(-1) }

  var calendarYear by rememberSaveable { mutableIntStateOf(initialCurrentMonth.year) }
  var calendarMonth by rememberSaveable { mutableIntStateOf(initialCurrentMonth.monthZeroBased) }
  var selectedDateKey by rememberSaveable { mutableStateOf(attendanceState.todayDateKey) }

  var historyYear by rememberSaveable { mutableIntStateOf(initialPrevMonth.year) }
  var historyMonth by rememberSaveable { mutableIntStateOf(initialPrevMonth.monthZeroBased) }

  var activeVerifyMode by remember { mutableStateOf<AttendanceCheckMode?>(null) }
  var resubmitRecordTarget by remember { mutableStateOf<AttendanceRecordItem?>(null) }
  var editTaskLogTarget by remember { mutableStateOf<AttendanceRecordItem?>(null) }
  var feedbackBanner by rememberSaveable { mutableStateOf<String?>(null) }

  val displayedCalendarMonth = YearMonthKey(calendarYear, calendarMonth)
  val displayedHistoryMonth = YearMonthKey(historyYear, historyMonth)
  val todayKey = attendanceState.todayDateKey
  val recordsByDate = attendanceState.recordsByDate

  val calendarWeeks = remember(displayedCalendarMonth) {
    AttendanceDateUtils.buildMonthGrid(displayedCalendarMonth)
  }
  val calendarMonthRecords = remember(attendanceState.records, displayedCalendarMonth) {
    attendanceState.recordsForMonth(displayedCalendarMonth)
  }
  val monthPresentCount = calendarMonthRecords.count { it.status == AttendanceStatuses.PRESENT }
  val monthAbsentCount = calendarMonthRecords.count { it.status == AttendanceStatuses.ABSENT }
  val monthPendingCount = calendarMonthRecords.count {
    it.status == AttendanceStatuses.PENDING || it.status == AttendanceStatuses.CHECKED_IN
  }

  val historyMonthRecords = remember(attendanceState.records, displayedHistoryMonth) {
    attendanceState.recordsForMonth(displayedHistoryMonth)
  }
  val historyPresentCount = historyMonthRecords.count { it.status == AttendanceStatuses.PRESENT }
  val historyAbsentCount = historyMonthRecords.count { it.status == AttendanceStatuses.ABSENT }
  val historyRateText = if (historyPresentCount + historyAbsentCount > 0) {
    val pct = ((historyPresentCount * 100f) / (historyPresentCount + historyAbsentCount)).toInt()
    "$pct%"
  } else {
    "—"
  }

  val selectedDayRecord = recordsByDate[selectedDateKey]
  val todayRecord = attendanceState.todayRecord

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("attendance_screen_root")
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
          // 0. Page header
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 34.dp)
              .testTag("attendance_header"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(id = R.string.attendance_page_title),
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
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onNavigateToNotifications),
              contentAlignment = Alignment.Center,
            ) {
              AttendanceBellVectorIcon(
                contentDescription = notificationsTitle,
                modifier = Modifier
                  .size(22.dp)
                  .testTag("attendance_bell_icon"),
              )
            }
          }

          // 1. Attendance views segmented toggle
          val isThisMonthSelected = selectedTab == 0
          val isHistorySelected = selectedTab == 1
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(43.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(DashboardSoftBlueSurface)
              .padding(4.dp)
              .testTag("attendance_views_toggle"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .weight(1f)
                .height(35.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(if (isThisMonthSelected) PureWhite else DashboardSoftBlueSurface)
                .clickable { selectedTab = 0 }
                .testTag("tab_this_month"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(id = R.string.attendance_tab_this_month),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                  textAlign = TextAlign.Center,
                ),
                color = if (isThisMonthSelected) OnboardingBrandBlue else DashboardTextSecondary,
              )
            }

            Box(
              modifier = Modifier
                .weight(1f)
                .height(35.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(if (isHistorySelected) PureWhite else DashboardSoftBlueSurface)
                .clickable { selectedTab = 1 }
                .testTag("tab_history"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(id = R.string.attendance_tab_history),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                  textAlign = TextAlign.Center,
                ),
                color = if (isHistorySelected) OnboardingBrandBlue else DashboardTextSecondary,
              )
            }
          }

          if (isThisMonthSelected) {
            // ==================== LIVE THIS MONTH VIEW ====================
            // 2. Interactive calendar card
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 272.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(18.dp)
                .testTag("attendance_calendar_card"),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              // Calendar month header with interactive < and > navigation
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 32.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = displayedCalendarMonth.displayLabel(),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                  ),
                  color = DashboardTextPrimary,
                  modifier = Modifier
                    .weight(1f)
                    .testTag("attendance_calendar_month_label"),
                )

                val isViewingTodayMonth = displayedCalendarMonth == initialCurrentMonth
                if (!isViewingTodayMonth || selectedDateKey != todayKey) {
                  Text(
                    text = stringResource(id = R.string.attendance_jump_today),
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 11.sp,
                      lineHeight = 15.sp,
                    ),
                    color = OnboardingBrandBlue,
                    modifier = Modifier
                      .clip(RoundedCornerShape(8.dp))
                      .background(DashboardSoftBlueSurface)
                      .clickable {
                        calendarYear = initialCurrentMonth.year
                        calendarMonth = initialCurrentMonth.monthZeroBased
                        selectedDateKey = todayKey
                      }
                      .padding(horizontal = 8.dp, vertical = 4.dp)
                      .testTag("attendance_jump_today_button"),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                }

                val prevCd = stringResource(id = R.string.attendance_prev_month_cd)
                val nextCd = stringResource(id = R.string.attendance_next_month_cd)
                Row(
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Box(
                    modifier = Modifier
                      .size(34.dp)
                      .clip(RoundedCornerShape(8.dp))
                      .clickable {
                        val prev = displayedCalendarMonth.plusMonths(-1)
                        calendarYear = prev.year
                        calendarMonth = prev.monthZeroBased
                      }
                      .semantics { contentDescription = prevCd }
                      .testTag("attendance_calendar_prev_month"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = stringResource(id = R.string.attendance_history_prev_month),
                      style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 19.sp,
                        lineHeight = 22.sp,
                      ),
                      color = OnboardingBrandBlue,
                    )
                  }

                  Box(
                    modifier = Modifier
                      .size(34.dp)
                      .clip(RoundedCornerShape(8.dp))
                      .clickable {
                        val next = displayedCalendarMonth.plusMonths(1)
                        calendarYear = next.year
                        calendarMonth = next.monthZeroBased
                      }
                      .semantics { contentDescription = nextCd }
                      .testTag("attendance_calendar_next_month"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = stringResource(id = R.string.attendance_history_next_month),
                      style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 19.sp,
                        lineHeight = 22.sp,
                      ),
                      color = OnboardingBrandBlue,
                    )
                  }
                }
              }

              // Weekday labels
              val weekdays = listOf("M", "T", "W", "T", "F", "S", "S")
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(16.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                weekdays.forEach { dayLabel ->
                  Text(
                    text = dayLabel,
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.Medium,
                      fontSize = 10.sp,
                      lineHeight = 14.sp,
                      textAlign = TextAlign.Center,
                    ),
                    color = DashboardTextSecondary,
                    modifier = Modifier.weight(1f),
                  )
                }
              }

              // Interactive Calendar week rows
              calendarWeeks.forEach { week ->
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp),
                  horizontalArrangement = Arrangement.spacedBy(2.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  week.forEach { cell ->
                    val cellDateKey = cell.dateKey
                    val isSelected = cellDateKey != null && cellDateKey == selectedDateKey
                    val cellRecord = cellDateKey?.let { recordsByDate[it] }
                    val dotColor = when (cellRecord?.status) {
                      AttendanceStatuses.PRESENT ->
                        if (isSelected) PureWhite else DashboardCheckInGreen
                      AttendanceStatuses.PENDING ->
                        if (isSelected) PureWhite else AttendancePendingBadgeText
                      AttendanceStatuses.CHECKED_IN ->
                        if (isSelected) PureWhite else OnboardingBrandBlue
                      AttendanceStatuses.ABSENT, AttendanceStatuses.REJECTED ->
                        if (isSelected) PureWhite else AttendanceAbsentBadgeText
                      else -> null
                    }

                    Box(
                      modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) OnboardingBrandBlue else Color.Transparent)
                        .then(
                          if (cell.isToday && !isSelected) {
                            Modifier.border(1.2.dp, AttendanceTodayOutline, RoundedCornerShape(10.dp))
                          } else {
                            Modifier
                          }
                        )
                        .then(
                          if (cellDateKey != null) {
                            Modifier
                              .clickable { selectedDateKey = cellDateKey }
                              .testTag("calendar_day_$cellDateKey")
                          } else {
                            Modifier
                          }
                        ),
                      contentAlignment = Alignment.Center,
                    ) {
                      if (cell.dayOfMonth != null) {
                        Column(
                          horizontalAlignment = Alignment.CenterHorizontally,
                          verticalArrangement = Arrangement.Center,
                        ) {
                          Text(
                            text = cell.dayOfMonth.toString(),
                            style = TextStyle(
                              fontFamily = InterFontFamily,
                              fontWeight = if (isSelected || cell.isToday || cellRecord != null) {
                                FontWeight.Bold
                              } else {
                                FontWeight.Normal
                              },
                              fontSize = 12.sp,
                              lineHeight = 15.sp,
                              textAlign = TextAlign.Center,
                            ),
                            color = when {
                              isSelected -> PureWhite
                              cell.isToday -> OnboardingBrandBlue
                              else -> DashboardTextPrimary
                            },
                          )

                          if (dotColor != null) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                              modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                            )
                          }
                        }
                      }
                    }
                  }
                }
              }
            }

            // 3. Monthly totals (live counts for displayed calendar month)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("attendance_monthly_totals_row"),
              horizontalArrangement = Arrangement.spacedBy(if (isCompactDevice) 8.dp else 12.dp),
            ) {
              MonthlyTotalCard(
                count = monthPresentCount.toString(),
                label = stringResource(id = R.string.attendance_present_label),
                modifier = Modifier
                  .weight(1f)
                  .testTag("total_card_present"),
              )
              MonthlyTotalCard(
                count = monthAbsentCount.toString(),
                label = stringResource(id = R.string.attendance_absent_label),
                modifier = Modifier
                  .weight(1f)
                  .testTag("total_card_absent"),
              )
              MonthlyTotalCard(
                count = monthPendingCount.toString(),
                label = stringResource(id = R.string.attendance_pending_label),
                modifier = Modifier
                  .weight(1f)
                  .testTag("total_card_pending"),
              )
            }

            // Optional confirmation banner after a real check-in or check-out
            feedbackBanner?.let { banner ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(HistoryPresentBadgeBg)
                  .padding(horizontal = 14.dp, vertical = 10.dp)
                  .testTag("attendance_action_feedback_banner"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = banner,
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                  ),
                  color = DashboardCheckInGreen,
                  modifier = Modifier.weight(1f),
                )
              }
            }

            // 4. Selected day's record card (updates live when tapping any calendar day or recording attendance)
            SelectedDayRecordCard(
              selectedDateKey = selectedDateKey,
              todayDateKey = todayKey,
              record = selectedDayRecord,
              establishmentName = attendanceState.establishmentName,
              onEditTaskLog = { rec ->
                feedbackBanner = null
                editTaskLogTarget = rec
              },
            )

            // 4b. If the selected day's record was Returned by the supervisor, show Re-submit CTA right here
            if (selectedDayRecord != null && selectedDayRecord.status == AttendanceStatuses.REJECTED) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(50.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(OnboardingBrandBlue)
                  .clickable {
                    feedbackBanner = null
                    resubmitRecordTarget = selectedDayRecord
                  }
                  .padding(horizontal = 16.dp, vertical = 15.dp)
                  .testTag("resubmit_attendance_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(id = R.string.attendance_resubmit_cta),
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
            }

            // 5. Primary live Time In / Time Out CTA for Today (skip duplicate if today is selected & already showing Re-submit)
            val suppressDuplicateTodayResubmit =
              todayRecord != null &&
                todayRecord.status == AttendanceStatuses.REJECTED &&
                selectedDayRecord?.id == todayRecord.id

            if (!suppressDuplicateTodayResubmit) {
              TodayAttendanceActionCta(
                todayRecord = todayRecord,
                onStartTimeIn = {
                  feedbackBanner = null
                  activeVerifyMode = AttendanceCheckMode.TimeIn
                },
                onStartTimeOut = {
                  feedbackBanner = null
                  activeVerifyMode = AttendanceCheckMode.TimeOut
                },
                onStartResubmitToday = { record ->
                  feedbackBanner = null
                  resubmitRecordTarget = record
                },
              )
            }
          } else {
            // ==================== LIVE HISTORY VIEW ====================
            // 2. Interactive history month selector bar
            val prevCd = stringResource(id = R.string.attendance_prev_month_cd)
            val nextCd = stringResource(id = R.string.attendance_next_month_cd)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(PureWhite)
                .padding(horizontal = 8.dp)
                .testTag("attendance_history_month_bar"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable {
                    val prev = displayedHistoryMonth.plusMonths(-1)
                    historyYear = prev.year
                    historyMonth = prev.monthZeroBased
                  }
                  .semantics { contentDescription = prevCd }
                  .testTag("history_prev_month"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(id = R.string.attendance_history_prev_month),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 20.sp,
                    lineHeight = 24.sp,
                  ),
                  color = OnboardingBrandBlue,
                )
              }

              Text(
                text = displayedHistoryMonth.displayLabel(),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 15.sp,
                  lineHeight = 21.sp,
                  textAlign = TextAlign.Center,
                ),
                color = DashboardTextPrimary,
                modifier = Modifier
                  .weight(1f)
                  .testTag("history_month_label"),
              )

              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable {
                    val next = displayedHistoryMonth.plusMonths(1)
                    historyYear = next.year
                    historyMonth = next.monthZeroBased
                  }
                  .semantics { contentDescription = nextCd }
                  .testTag("history_next_month"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(id = R.string.attendance_history_next_month),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 20.sp,
                    lineHeight = 24.sp,
                    textAlign = TextAlign.End,
                  ),
                  color = OnboardingBrandBlue,
                )
              }
            }

            // 3. Monthly overview row (live for selected history month)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("attendance_history_overview_row"),
              horizontalArrangement = Arrangement.spacedBy(if (isCompactDevice) 8.dp else 12.dp),
            ) {
              HistoryOverviewCard(
                totalText = historyPresentCount.toString(),
                labelText = stringResource(id = R.string.attendance_present_label),
                totalColor = DashboardTextPrimary,
                modifier = Modifier
                  .weight(1f)
                  .testTag("history_card_present"),
              )
              HistoryOverviewCard(
                totalText = historyAbsentCount.toString(),
                labelText = stringResource(id = R.string.attendance_absent_label),
                totalColor = DashboardTextPrimary,
                modifier = Modifier
                  .weight(1f)
                  .testTag("history_card_absent"),
              )
              HistoryOverviewCard(
                totalText = historyRateText,
                labelText = stringResource(id = R.string.attendance_history_rate_label),
                totalColor = OnboardingBrandBlue,
                modifier = Modifier
                  .weight(1f)
                  .testTag("history_card_rate"),
              )
            }

            // 4. Daily records card (live records for selected history month)
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 240.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 12.dp)
                .testTag("attendance_history_records_card"),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 30.dp)
                  .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = stringResource(id = R.string.attendance_history_records_title),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                  ),
                  color = DashboardTextPrimary,
                  modifier = Modifier.weight(1f),
                )

                val entryCountLabel = if (historyMonthRecords.size == 1) {
                  "1 entry"
                } else {
                  "${historyMonthRecords.size} entries"
                }
                Text(
                  text = entryCountLabel,
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                  ),
                  color = DashboardTextSecondary,
                )
              }

              if (historyMonthRecords.isEmpty()) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp)
                    .testTag("attendance_history_empty_state"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = stringResource(id = R.string.attendance_no_history_for_month),
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.Normal,
                      fontSize = 12.sp,
                      lineHeight = 17.sp,
                      textAlign = TextAlign.Center,
                    ),
                    color = DashboardTextSecondary,
                  )
                }
              } else {
                historyMonthRecords.forEachIndexed { index, record ->
                  HistoryDailyRecordRow(record = record)
                  if (index < historyMonthRecords.lastIndex) {
                    Box(
                      modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(HistoryRecordDivider)
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // Bottom navigation pinned at the bottom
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
        .testTag("attendance_bottom_navigation")
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AttendanceBottomNavItem(
          label = stringResource(id = R.string.nav_home),
          isSelected = false,
          onClick = onNavigateToHome,
          modifier = Modifier
            .weight(1f)
            .testTag("attendance_nav_home"),
        ) {
          AttendanceHomeVectorIcon(
            color = DashboardTextSecondary,
            modifier = Modifier.size(22.dp),
          )
        }

        AttendanceBottomNavItem(
          label = stringResource(id = R.string.nav_attendance),
          isSelected = true,
          onClick = {},
          modifier = Modifier
            .weight(1f)
            .testTag("attendance_nav_attendance"),
        ) {
          AttendanceCalendarVectorIcon(
            color = OnboardingBrandBlue,
            modifier = Modifier.size(22.dp),
          )
        }

        AttendanceBottomNavItem(
          label = navReportsLabel,
          isSelected = false,
          onClick = onNavigateToReports,
          modifier = Modifier
            .weight(1f)
            .testTag("attendance_nav_reports"),
        ) {
          AttendanceChartVectorIcon(
            color = DashboardTextSecondary,
            modifier = Modifier.size(22.dp),
          )
        }

        AttendanceBottomNavItem(
          label = navProfileLabel,
          isSelected = false,
          onClick = onNavigateToProfile,
          modifier = Modifier
            .weight(1f)
            .testTag("attendance_nav_profile"),
        ) {
          AttendanceUserVectorIcon(
            color = DashboardTextSecondary,
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }

    // GPS verification dialog for live Time In / Time Out
    activeVerifyMode?.let { mode ->
      AttendanceVerifyDialog(
        mode = mode,
        establishmentName = attendanceState.establishmentName,
        initialTaskLog = todayRecord?.taskLog.orEmpty(),
        onConfirmRecord = { verificationMode, lat, lng, note, taskLog, onResult ->
          if (mode == AttendanceCheckMode.TimeIn) {
            onRecordTimeIn(verificationMode, lat, lng, note, onResult)
          } else {
            onRecordTimeOut(verificationMode, lat, lng, note, taskLog, onResult)
          }
        },
        onSuccessMessage = { message ->
          feedbackBanner = message
          selectedDateKey = todayKey
          calendarYear = initialCurrentMonth.year
          calendarMonth = initialCurrentMonth.monthZeroBased
        },
        onDismiss = { activeVerifyMode = null },
      )
    }

    // GPS verification dialog for re-submitting a Returned attendance record
    resubmitRecordTarget?.let { target ->
      AttendanceVerifyDialog(
        mode = AttendanceCheckMode.Resubmit,
        establishmentName = attendanceState.establishmentName,
        initialNote = target.note.orEmpty(),
        initialTaskLog = target.taskLog.orEmpty(),
        onConfirmRecord = { verificationMode, lat, lng, note, taskLog, onResult ->
          onResubmitReturnedAttendance(target.id, verificationMode, lat, lng, note, taskLog, onResult)
        },
        onSuccessMessage = { message ->
          feedbackBanner = message
          selectedDateKey = target.dateKey
        },
        onDismiss = { resubmitRecordTarget = null },
      )
    }

    // Daily accomplishment / task log editor dialog
    editTaskLogTarget?.let { target ->
      DailyTaskLogDialog(
        record = target,
        onSaveTaskLog = onUpdateTaskLog,
        onSuccessMessage = { message -> feedbackBanner = message },
        onDismiss = { editTaskLogTarget = null },
      )
    }
  }
}

@Composable
private fun SelectedDayRecordCard(
  selectedDateKey: String,
  todayDateKey: String,
  record: AttendanceRecordItem?,
  establishmentName: String?,
  onEditTaskLog: (AttendanceRecordItem) -> Unit = {},
) {
  val isToday = selectedDateKey == todayDateKey
  val headingText = if (isToday) {
    "${stringResource(id = R.string.attendance_today_prefix)} · ${AttendanceDateUtils.formatShortMonthDay(selectedDateKey)}"
  } else {
    AttendanceDateUtils.formatFullDate(selectedDateKey)
  }

  val statusBadge = attendanceStatusBadge(record?.status)

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 130.dp)
      .clip(RoundedCornerShape(20.dp))
      .background(PureWhite)
      .padding(18.dp)
      .testTag("attendance_todays_record_card"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 24.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      VerifiedShieldCheckIcon(
        color = statusBadge.iconTint,
        contentDescription = stringResource(id = R.string.cd_verified_shield),
        modifier = Modifier.size(22.dp),
      )

      Spacer(modifier = Modifier.width(10.dp))

      Text(
        text = headingText,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 15.sp,
          lineHeight = 21.sp,
        ),
        color = DashboardTextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )

      Spacer(modifier = Modifier.width(8.dp))

      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(8.dp))
          .background(statusBadge.bgColor)
          .padding(horizontal = 8.dp, vertical = 3.dp)
          .testTag("attendance_selected_status_pill"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = statusBadge.label,
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            lineHeight = 14.sp,
          ),
          color = statusBadge.textColor,
        )
      }
    }

    if (record == null) {
      Text(
        text = stringResource(id = R.string.attendance_no_record_for_day),
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 12.sp,
          lineHeight = 17.sp,
        ),
        color = DashboardTextSecondary,
      )

      if (isToday) {
        val siteText = establishmentName ?: stringResource(id = R.string.dashboard_placement_pending)
        Text(
          text = "●  $siteText",
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = 14.sp,
          ),
          color = DashboardTextSecondary,
        )
      }
    } else {
      DetailMetricRow(
        label = stringResource(id = R.string.dashboard_time_in_label),
        value = record.timeInDisplay,
      )

      DetailMetricRow(
        label = stringResource(id = R.string.attendance_time_out_label),
        value = if (record.timeOutMillis != null) {
          record.timeOutDisplay
        } else if (record.status == AttendanceStatuses.CHECKED_IN) {
          stringResource(id = R.string.attendance_time_out_value)
        } else {
          "—"
        },
      )

      if (record.creditedMinutes > 0) {
        val durationSuffix = if (record.status == AttendanceStatuses.PENDING) {
          " (Pending)"
        } else {
          ""
        }
        DetailMetricRow(
          label = stringResource(id = R.string.attendance_duration_label),
          value = "${record.durationDisplay}$durationSuffix",
        )
      }

      record.note?.takeIf { it.isNotBlank() }?.let { note ->
        DetailMetricRow(
          label = stringResource(id = R.string.attendance_note_label),
          value = note,
        )
      }

      // Daily task / accomplishment log box + edit button
      if (record.status != AttendanceStatuses.ABSENT) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DashboardSoftBlueSurface)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("attendance_task_log_box"),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(id = R.string.attendance_task_log_label),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                lineHeight = 15.sp,
              ),
              color = OnboardingBrandBlue,
            )

            Text(
              text = stringResource(
                id = if (record.taskLog.isNullOrBlank()) {
                  R.string.attendance_add_task_log_cta
                } else {
                  R.string.attendance_edit_task_log_cta
                }
              ),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                lineHeight = 15.sp,
              ),
              color = OnboardingBrandBlue,
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .clickable { onEditTaskLog(record) }
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .testTag("attendance_edit_task_log_button"),
            )
          }

          Text(
            text = record.taskLog?.takeIf { it.isNotBlank() }
              ?: stringResource(id = R.string.attendance_task_log_placeholder),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 12.sp,
              lineHeight = 17.sp,
            ),
            color = if (record.taskLog.isNullOrBlank()) DashboardTextSecondary else DashboardTextPrimary,
          )
        }
      }

      record.supervisorNote?.takeIf { it.isNotBlank() }?.let { supNote ->
        val isReturned = record.status == AttendanceStatuses.REJECTED
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isReturned) AttendanceAbsentBadgeBg else DashboardSoftBlueSurface)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("attendance_supervisor_note_box"),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = stringResource(id = R.string.attendance_supervisor_note_label),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 11.sp,
              lineHeight = 15.sp,
            ),
            color = if (isReturned) AttendanceAbsentBadgeText else OnboardingBrandBlue,
          )
          Text(
            text = supNote,
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 12.sp,
              lineHeight = 17.sp,
            ),
            color = DashboardTextPrimary,
          )
        }
      }

      val verificationLine = if (record.isGpsVerified) {
        val coordsSuffix = record.coordinatesDisplay?.let { " ($it)" } ?: ""
        "●  Location verified · ${record.locationLabel.ifBlank { establishmentName ?: "On site" }}$coordsSuffix"
      } else {
        "●  ${record.locationLabel.ifBlank { "Recorded on device (GPS fallback)" }}"
      }
      Text(
        text = verificationLine,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 10.sp,
          lineHeight = 14.sp,
        ),
        color = if (record.isGpsVerified) DashboardCheckInGreen else AttendancePendingBadgeText,
      )
    }
  }
}

@Composable
private fun DetailMetricRow(
  label: String,
  value: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 17.dp),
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
      color = DashboardTextSecondary,
      modifier = Modifier.weight(140f),
    )

    Spacer(modifier = Modifier.width(10.dp))

    Text(
      text = value,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 17.sp,
      ),
      color = DashboardTextPrimary,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(166f),
    )
  }
}

@Composable
private fun TodayAttendanceActionCta(
  todayRecord: AttendanceRecordItem?,
  onStartTimeIn: () -> Unit,
  onStartTimeOut: () -> Unit,
  onStartResubmitToday: (AttendanceRecordItem) -> Unit,
) {
  when {
    todayRecord == null || todayRecord.timeInMillis == null -> {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(OnboardingBrandBlue)
          .clickable(onClick = onStartTimeIn)
          .padding(horizontal = 16.dp, vertical = 15.dp)
          .testTag("record_time_in_button"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(id = R.string.attendance_record_time_in_cta),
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
    }

    todayRecord.timeOutMillis == null -> {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(OnboardingBrandBlue)
          .clickable(onClick = onStartTimeOut)
          .padding(horizontal = 16.dp, vertical = 15.dp)
          .testTag("record_time_out_button"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(id = R.string.attendance_record_time_out_cta),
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
    }

    todayRecord.status == AttendanceStatuses.REJECTED -> {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(OnboardingBrandBlue)
          .clickable { onStartResubmitToday(todayRecord) }
          .padding(horizontal = 16.dp, vertical = 15.dp)
          .testTag("resubmit_today_attendance_button"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(id = R.string.attendance_resubmit_cta),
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
    }

    todayRecord.status == AttendanceStatuses.PRESENT -> {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(HistoryPresentBadgeBg)
          .padding(horizontal = 16.dp, vertical = 15.dp)
          .testTag("attendance_today_verified_pill"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(id = R.string.attendance_verified_cta),
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
          ),
          color = HistoryPresentBadgeText,
        )
      }
    }

    else -> {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(AttendancePendingBadgeBg)
          .padding(horizontal = 16.dp, vertical = 15.dp)
          .testTag("attendance_today_submitted_pill"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(id = R.string.attendance_submitted_cta),
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
          ),
          color = AttendancePendingBadgeText,
        )
      }
    }
  }
}

private data class AttendanceStatusVisual(
  val label: String,
  val bgColor: Color,
  val textColor: Color,
  val iconTint: Color,
)

@Composable
private fun attendanceStatusBadge(status: String?): AttendanceStatusVisual = when (status) {
  AttendanceStatuses.PRESENT -> AttendanceStatusVisual(
    label = stringResource(id = R.string.attendance_history_status_present),
    bgColor = HistoryPresentBadgeBg,
    textColor = HistoryPresentBadgeText,
    iconTint = DashboardCheckInGreen,
  )
  AttendanceStatuses.PENDING -> AttendanceStatusVisual(
    label = stringResource(id = R.string.attendance_pending_review_status),
    bgColor = AttendancePendingBadgeBg,
    textColor = AttendancePendingBadgeText,
    iconTint = AttendancePendingBadgeText,
  )
  AttendanceStatuses.CHECKED_IN -> AttendanceStatusVisual(
    label = stringResource(id = R.string.attendance_checked_in_status),
    bgColor = AttendanceCheckedInBadgeBg,
    textColor = AttendanceCheckedInBadgeText,
    iconTint = OnboardingBrandBlue,
  )
  AttendanceStatuses.ABSENT -> AttendanceStatusVisual(
    label = stringResource(id = R.string.attendance_absent_status),
    bgColor = AttendanceAbsentBadgeBg,
    textColor = AttendanceAbsentBadgeText,
    iconTint = AttendanceAbsentBadgeText,
  )
  AttendanceStatuses.REJECTED -> AttendanceStatusVisual(
    label = stringResource(id = R.string.attendance_rejected_status),
    bgColor = AttendanceAbsentBadgeBg,
    textColor = AttendanceAbsentBadgeText,
    iconTint = AttendanceAbsentBadgeText,
  )
  else -> AttendanceStatusVisual(
    label = stringResource(id = R.string.attendance_not_checked_in_status),
    bgColor = DashboardSoftBlueSurface,
    textColor = DashboardTextSecondary,
    iconTint = DashboardTextSecondary,
  )
}

@Composable
private fun MonthlyTotalCard(
  count: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .heightIn(min = 84.dp)
      .clip(RoundedCornerShape(20.dp))
      .background(PureWhite)
      .padding(horizontal = 16.dp, vertical = 18.dp),
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Text(
      text = count,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 23.sp,
        lineHeight = 32.sp,
      ),
      color = DashboardTextPrimary,
    )

    Text(
      text = label,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
      ),
      color = DashboardTextSecondary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun HistoryOverviewCard(
  totalText: String,
  labelText: String,
  totalColor: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .heightIn(min = 77.dp)
      .clip(RoundedCornerShape(20.dp))
      .background(PureWhite)
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Text(
      text = totalText,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 29.sp,
      ),
      color = totalColor,
    )

    Text(
      text = labelText,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 14.sp,
      ),
      color = DashboardTextSecondary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun HistoryDailyRecordRow(
  record: AttendanceRecordItem,
) {
  val badge = attendanceStatusBadge(record.status)
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 66.dp)
      .padding(vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(7.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 20.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = AttendanceDateUtils.formatHistoryRowDate(record.dateKey),
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.sp,
          lineHeight = 17.sp,
        ),
        color = DashboardTextPrimary,
        modifier = Modifier.weight(1f),
      )

      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(6.dp))
          .background(badge.bgColor)
          .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = badge.label,
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = 14.sp,
            textAlign = TextAlign.Center,
          ),
          color = badge.textColor,
        )
      }
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 15.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "In: ${record.timeInDisplay}",
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 11.sp,
          lineHeight = 15.sp,
        ),
        color = DashboardTextSecondary,
        modifier = Modifier.weight(1f),
      )

      Text(
        text = "Out: ${record.timeOutDisplay}",
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 11.sp,
          lineHeight = 15.sp,
        ),
        color = DashboardTextSecondary,
        modifier = Modifier.weight(1f),
      )

      if (record.creditedMinutes > 0) {
        Text(
          text = record.durationDisplay,
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            lineHeight = 15.sp,
          ),
          color = DashboardTextPrimary,
        )
      }
    }
  }
}

@Composable
private fun AttendanceBottomNavItem(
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
private fun VerifiedShieldCheckIcon(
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

@Composable
private fun AttendanceBellVectorIcon(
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
private fun AttendanceHomeVectorIcon(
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
private fun AttendanceCalendarVectorIcon(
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
private fun AttendanceChartVectorIcon(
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
private fun AttendanceUserVectorIcon(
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
private fun AttendanceScreenThisMonthPreview() {
  MyApplicationTheme {
    AttendanceScreen(
      onNavigateToHome = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
      onNavigateToNotifications = {},
      onBackClick = {},
      initialTab = 0,
    )
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun AttendanceScreenHistoryPreview() {
  MyApplicationTheme {
    AttendanceScreen(
      onNavigateToHome = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
      onNavigateToNotifications = {},
      onBackClick = {},
      initialTab = 1,
    )
  }
}
