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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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

private data class CalendarCell(
  val text: String,
  val isSelected: Boolean = false,
  val isBold: Boolean = false,
)

private val November2026Weeks: List<List<CalendarCell>> = listOf(
  // Week 0
  listOf(
    CalendarCell(""),
    CalendarCell(""),
    CalendarCell(""),
    CalendarCell(""),
    CalendarCell(""),
    CalendarCell(""),
    CalendarCell("1"),
  ),
  // Week 1
  listOf(
    CalendarCell("2"),
    CalendarCell("3"),
    CalendarCell("4"),
    CalendarCell("5"),
    CalendarCell("6"),
    CalendarCell("7"),
    CalendarCell("8"),
  ),
  // Week 2
  listOf(
    CalendarCell("9"),
    CalendarCell("10"),
    CalendarCell("11"),
    CalendarCell("12"),
    CalendarCell("13"),
    CalendarCell("14"),
    CalendarCell("15"),
  ),
  // Week 3
  listOf(
    CalendarCell("16"),
    CalendarCell("17"),
    CalendarCell("18"),
    CalendarCell("19"),
    CalendarCell("20"),
    CalendarCell("21"),
    CalendarCell("22"),
  ),
  // Week 4
  listOf(
    CalendarCell("23", isBold = true),
    CalendarCell("24", isSelected = true),
    CalendarCell("25"),
    CalendarCell("26"),
    CalendarCell("27"),
    CalendarCell("28"),
    CalendarCell("29"),
  ),
  // Week 5
  listOf(
    CalendarCell("30", isBold = true),
    CalendarCell(""),
    CalendarCell(""),
    CalendarCell(""),
    CalendarCell(""),
    CalendarCell(""),
    CalendarCell(""),
  ),
)

private data class HistoryDayEntry(
  val dateLabelRes: Int,
  val timeInRes: Int,
  val timeOutRes: Int,
)

private val OctoberHistoryEntries = listOf(
  HistoryDayEntry(
    dateLabelRes = R.string.attendance_history_day_1_date,
    timeInRes = R.string.attendance_history_day_1_in,
    timeOutRes = R.string.attendance_history_day_1_out,
  ),
  HistoryDayEntry(
    dateLabelRes = R.string.attendance_history_day_2_date,
    timeInRes = R.string.attendance_history_day_2_in,
    timeOutRes = R.string.attendance_history_day_2_out,
  ),
  HistoryDayEntry(
    dateLabelRes = R.string.attendance_history_day_3_date,
    timeInRes = R.string.attendance_history_day_3_in,
    timeOutRes = R.string.attendance_history_day_3_out,
  ),
  HistoryDayEntry(
    dateLabelRes = R.string.attendance_history_day_4_date,
    timeInRes = R.string.attendance_history_day_4_in,
    timeOutRes = R.string.attendance_history_day_4_out,
  ),
  HistoryDayEntry(
    dateLabelRes = R.string.attendance_history_day_5_date,
    timeInRes = R.string.attendance_history_day_5_in,
    timeOutRes = R.string.attendance_history_day_5_out,
  ),
)

/**
 * 06 / Attendance Screen (with both "This month" and "History" views)
 * Responsive for both standard (390x844) and smaller devices with smooth vertical scrolling in Screen body.
 */
@Composable
fun AttendanceScreen(
  onNavigateToHome: () -> Unit,
  onNavigateToReports: () -> Unit,
  onNavigateToProfile: () -> Unit,
  onNavigateToNotifications: () -> Unit,
  onOpenUnfinishedScreen: (String) -> Unit,
  onBackClick: () -> Unit,
  initialTab: Int = 0,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  var selectedTab by rememberSaveable { mutableIntStateOf(initialTab) } // 0 = This month, 1 = History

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
          // 0. Page header (width: 342px; minHeight: 34px; gap: 10px)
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
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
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

          // 1. Attendance views segmented toggle (width: 342px; height: 43px; padding: 4px; background: #E8EFFF; border-radius: 12px)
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
            // This month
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

            // History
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
            // ==================== THIS MONTH VIEW ====================
            // 2. November 2026 calendar card (width: 342px; minHeight: 272px; padding: 18px; gap: 5px; background: #FFFFFF; border-radius: 20px)
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 272.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(18.dp)
                .testTag("attendance_calendar_card"),
              verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              // Calendar month header (width: 306px; height: 25px; gap: 10px)
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 25.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = stringResource(id = R.string.attendance_calendar_month),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                  ),
                  color = DashboardTextPrimary,
                  modifier = Modifier.weight(1f),
                )

                Text(
                  text = stringResource(id = R.string.attendance_calendar_nav),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp,
                    lineHeight = 25.sp,
                    textAlign = TextAlign.End,
                  ),
                  color = OnboardingBrandBlue,
                  modifier = Modifier.width(36.dp),
                )
              }

              // Weekday labels (width: 306px; height: 14px; gap: 2px)
              val weekdays = listOf("M", "T", "W", "T", "F", "S", "S")
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(14.dp),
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

              // 6 Calendar week rows (height: 27px; gap: 2px each)
              November2026Weeks.forEach { week ->
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(27.dp),
                  horizontalArrangement = Arrangement.spacedBy(2.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  week.forEach { cell ->
                    Box(
                      modifier = Modifier
                        .weight(1f)
                        .height(27.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (cell.isSelected) OnboardingBrandBlue else Color.Transparent),
                      contentAlignment = Alignment.Center,
                    ) {
                      if (cell.text.isNotEmpty()) {
                        Text(
                          text = cell.text,
                          style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = if (cell.isBold) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            textAlign = TextAlign.Center,
                          ),
                          color = if (cell.isSelected) PureWhite else DashboardTextPrimary,
                        )
                      }
                    }
                  }
                }
              }
            }

            // 3. Monthly totals (width: 342px; minHeight: 84px; gap: 12px)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("attendance_monthly_totals_row"),
              horizontalArrangement = Arrangement.spacedBy(if (isCompactDevice) 8.dp else 12.dp),
            ) {
              MonthlyTotalCard(
                count = stringResource(id = R.string.attendance_present_count),
                label = stringResource(id = R.string.attendance_present_label),
                modifier = Modifier
                  .weight(1f)
                  .testTag("total_card_present"),
              )
              MonthlyTotalCard(
                count = stringResource(id = R.string.attendance_absent_count),
                label = stringResource(id = R.string.attendance_absent_label),
                modifier = Modifier
                  .weight(1f)
                  .testTag("total_card_absent"),
              )
              MonthlyTotalCard(
                count = stringResource(id = R.string.attendance_pending_count),
                label = stringResource(id = R.string.attendance_pending_label),
                modifier = Modifier
                  .weight(1f)
                  .testTag("total_card_pending"),
              )
            }

            // 4. Today’s record card (width: 342px; minHeight: 130px; padding: 18px; gap: 8px; background: #FFFFFF; border-radius: 20px)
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
              // Current day row (height: 22px; gap: 10px)
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                VerifiedShieldCheckIcon(
                  contentDescription = stringResource(id = R.string.cd_verified_shield),
                  modifier = Modifier.size(22.dp),
                )

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                  text = stringResource(id = R.string.attendance_today_heading),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                  ),
                  color = DashboardTextPrimary,
                )
              }

              // Time in row (height: 17px; gap: 10px)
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
                  text = stringResource(id = R.string.dashboard_time_in_value),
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

              // Time out row (height: 17px; gap: 10px)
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
                  text = stringResource(id = R.string.attendance_time_out_value),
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

              // ●  Location verified · Tech Solutions Inc. (height: 14px)
              Text(
                text = stringResource(id = R.string.attendance_location_verified),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 10.sp,
                  lineHeight = 14.sp,
                ),
                color = DashboardCheckInGreen,
              )
            }

            // 5. Record time out  → button (width: 342px; height: 50px; padding: 15px 16px; background: #245FF2; border-radius: 14px)
            val recordTimeOutTitle = stringResource(id = R.string.attendance_record_time_out_cta)
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(OnboardingBrandBlue)
                .clickable { onOpenUnfinishedScreen(recordTimeOutTitle) }
                .padding(horizontal = 16.dp, vertical = 15.dp)
                .testTag("record_time_out_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = recordTimeOutTitle,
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
          } else {
            // ==================== HISTORY VIEW ====================
            // 2. History month selector bar (width: 342px; height: 48px; padding: 10px 16px; gap: 12px; background: #FFFFFF; border-radius: 12px)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(PureWhite)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("attendance_history_month_bar"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text(
                text = stringResource(id = R.string.attendance_history_prev_month),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 20.sp,
                  lineHeight = 28.sp,
                ),
                color = OnboardingBrandBlue,
                modifier = Modifier.width(18.dp),
              )

              Text(
                text = stringResource(id = R.string.attendance_history_month),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 15.sp,
                  lineHeight = 21.sp,
                  textAlign = TextAlign.Center,
                ),
                color = DashboardTextPrimary,
                modifier = Modifier.weight(1f),
              )

              Text(
                text = stringResource(id = R.string.attendance_history_next_month),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 20.sp,
                  lineHeight = 28.sp,
                  textAlign = TextAlign.End,
                ),
                color = OnboardingBrandBlue,
                modifier = Modifier.width(18.dp),
              )
            }

            // 3. Monthly overview row (width: 342px; height: 77px; gap: 12px)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("attendance_history_overview_row"),
              horizontalArrangement = Arrangement.spacedBy(if (isCompactDevice) 8.dp else 12.dp),
            ) {
              HistoryOverviewCard(
                totalText = stringResource(id = R.string.attendance_history_present_total),
                labelText = stringResource(id = R.string.attendance_present_label),
                totalColor = DashboardTextPrimary,
                modifier = Modifier
                  .weight(1f)
                  .testTag("history_card_present"),
              )
              HistoryOverviewCard(
                totalText = stringResource(id = R.string.attendance_history_absent_total),
                labelText = stringResource(id = R.string.attendance_absent_label),
                totalColor = DashboardTextPrimary,
                modifier = Modifier
                  .weight(1f)
                  .testTag("history_card_absent"),
              )
              HistoryOverviewCard(
                totalText = stringResource(id = R.string.attendance_history_rate_total),
                labelText = stringResource(id = R.string.attendance_history_rate_label),
                totalColor = OnboardingBrandBlue,
                modifier = Modifier
                  .weight(1f)
                  .testTag("history_card_rate"),
              )
            }

            // 4. Attendance records (Daily records) card (width: 342px; minHeight: 392px; padding: 16px 18px 12px; background: #FFFFFF; border-radius: 20px)
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 392.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 12.dp)
                .testTag("attendance_history_records_card"),
            ) {
              // Records heading (height: 30px; padding-bottom: 8px)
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

                Text(
                  text = stringResource(id = R.string.attendance_history_records_count),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                  ),
                  color = DashboardTextSecondary,
                )
              }

              // 5 Daily record entries with 1dp #EBF0F8 dividers
              OctoberHistoryEntries.forEachIndexed { index, entry ->
                HistoryDailyRecordRow(
                  dateText = stringResource(id = entry.dateLabelRes),
                  statusText = stringResource(id = R.string.attendance_history_status_present),
                  timeInText = stringResource(id = entry.timeInRes),
                  timeOutText = stringResource(id = entry.timeOutRes),
                )

                if (index < OctoberHistoryEntries.lastIndex) {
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
        // Home (inactive -> navigates back to StudentDashboard)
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

        // Attendance (active)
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

        // Reports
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

        // Profile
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
  }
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
  dateText: String,
  statusText: String,
  timeInText: String,
  timeOutText: String,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 66.dp)
      .padding(vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(7.dp),
  ) {
    // Date and status row (height: 20px)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 20.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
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
        modifier = Modifier.weight(1f),
      )

      Box(
        modifier = Modifier
          .width(60.dp)
          .height(20.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(HistoryPresentBadgeBg),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = statusText,
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = 14.sp,
            textAlign = TextAlign.Center,
          ),
          color = HistoryPresentBadgeText,
        )
      }
    }

    // Recorded times row (height: 15px; gap: 12px)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 15.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = timeInText,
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
        text = timeOutText,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 11.sp,
          lineHeight = 15.sp,
        ),
        color = DashboardTextSecondary,
        modifier = Modifier.weight(1f),
      )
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

/**
 * 22dp Verified Shield + Checkmark icon matching Figma specification:
 * - Checkmark: left 29.17%, right 29.17%, top 33.33%, bottom 37.5% (1.8dp #168565)
 * - Shield outline: left 16.67%, right 16.67%, top 8.33%, bottom 8.33% (1.8dp #168565)
 */
@Composable
private fun VerifiedShieldCheckIcon(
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
    drawPath(path = shieldPath, color = DashboardCheckInGreen, style = stroke)

    val checkPath = Path().apply {
      moveTo(w * 0.31f, h * 0.49f)
      lineTo(w * 0.45f, h * 0.625f)
      lineTo(w * 0.7083f, h * 0.35f)
    }
    drawPath(path = checkPath, color = DashboardCheckInGreen, style = stroke)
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
private fun AttendanceScreenPreview() {
  MyApplicationTheme {
    AttendanceScreen(
      onNavigateToHome = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
      onNavigateToNotifications = {},
      onOpenUnfinishedScreen = {},
      onBackClick = {},
    )
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun AttendanceHistoryScreenPreview() {
  MyApplicationTheme {
    AttendanceScreen(
      onNavigateToHome = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
      onNavigateToNotifications = {},
      onOpenUnfinishedScreen = {},
      onBackClick = {},
      initialTab = 1,
    )
  }
}
