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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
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

private val DetailedNovemberDates = listOf(
  R.string.reports_detailed_entry_1_date,
  R.string.reports_detailed_entry_2_date,
  R.string.reports_detailed_entry_3_date,
  R.string.reports_detailed_entry_4_date,
)

/**
 * 11 / Reports & 12 / Detailed records Screen
 * Built to match the Figma specification and mockup, with responsive vertical scrolling for smaller devices.
 */
@Composable
fun ReportsScreen(
  onNavigateToHome: () -> Unit,
  onNavigateToAttendance: () -> Unit,
  onNavigateToProfile: () -> Unit,
  onNavigateToNotifications: () -> Unit,
  onOpenUnfinishedScreen: (String) -> Unit,
  onBackClick: () -> Unit,
  initialTab: Int = 0,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  var selectedTab by rememberSaveable { mutableIntStateOf(initialTab) } // 0 = Summary, 1 = Detailed records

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
          // 0. Page header (width: 342px; minHeight: 34px; gap: 10px)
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
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onNavigateToNotifications),
              contentAlignment = Alignment.Center,
            ) {
              ReportsBellVectorIcon(
                contentDescription = notificationsTitle,
                modifier = Modifier
                  .size(22.dp)
                  .testTag("reports_bell_icon"),
              )
            }
          }

          // 1. Report tabs segmented toggle (width: 342px; height: 43px; padding: 4px; background: #E8EFFF; border-radius: 12px)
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
            // Summary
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

            // Detailed records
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

          if (isSummarySelected) {
            // ==================== SUMMARY VIEW ====================
            // 2. November hours summary card (width: 342px; minHeight: 115px; padding: 16px 18px; gap: 7px; background: #09245C; border-radius: 20px)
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
              Text(
                text = stringResource(id = R.string.reports_month_label),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 10.sp,
                  lineHeight = 14.sp,
                ),
                color = DashboardProgressLabel,
              )

              Text(
                text = stringResource(id = R.string.reports_hours_logged),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 27.sp,
                  lineHeight = 38.sp,
                ),
                color = PureWhite,
              )

              Text(
                text = stringResource(id = R.string.reports_attendance_summary),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = DashboardHoursTotal,
              )
            }

            // 3. Weekly OJT hours card (width: 342px; minHeight: 194px; padding: 16px 18px; gap: 14px; background: #FFFFFF; border-radius: 20px)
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

              // Weekly hours chart (width: 306px; height: 127px; gap: 14px; align-items: flex-end)
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(127.dp),
                horizontalArrangement = Arrangement.spacedBy(if (isCompactDevice) 8.dp else 14.dp),
                verticalAlignment = Alignment.Bottom,
              ) {
                WeeklyBarItem(
                  hoursText = stringResource(id = R.string.reports_week_1_hours),
                  weekLabel = stringResource(id = R.string.reports_week_1_label),
                  barHeight = 50.4.dp,
                  barColor = ReportsBarLightBlue,
                  modifier = Modifier.weight(1f),
                )
                WeeklyBarItem(
                  hoursText = stringResource(id = R.string.reports_week_2_hours),
                  weekLabel = stringResource(id = R.string.reports_week_2_label),
                  barHeight = 67.2.dp,
                  barColor = ReportsBarLightBlue,
                  modifier = Modifier.weight(1f),
                )
                WeeklyBarItem(
                  hoursText = stringResource(id = R.string.reports_week_3_hours),
                  weekLabel = stringResource(id = R.string.reports_week_3_label),
                  barHeight = 50.4.dp,
                  barColor = ReportsBarLightBlue,
                  modifier = Modifier.weight(1f),
                )
                WeeklyBarItem(
                  hoursText = stringResource(id = R.string.reports_week_4_hours),
                  weekLabel = stringResource(id = R.string.reports_week_4_label),
                  barHeight = 84.dp,
                  barColor = OnboardingBrandBlue,
                  modifier = Modifier.weight(1f),
                )
              }
            }

            // 4. Overall performance card (width: 342px; minHeight: 127px; padding: 16px 18px; gap: 8px; background: #E7F6EF; border-radius: 20px)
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
                text = stringResource(id = R.string.reports_on_track_label),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 10.sp,
                  lineHeight = 14.sp,
                ),
                color = DashboardCheckInGreen,
              )

              Text(
                text = stringResource(id = R.string.reports_performance_score),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 22.sp,
                  lineHeight = 31.sp,
                ),
                color = DashboardTextPrimary,
              )

              Text(
                text = stringResource(id = R.string.reports_performance_description),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = DashboardTextSecondary,
              )
            }

            // 5. Download report button (width: 342px; height: 50px; padding: 15px 16px; background: #245FF2; border-radius: 14px)
            val downloadReportTitle = stringResource(id = R.string.reports_download_cta)
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(OnboardingBrandBlue)
                .clickable { onOpenUnfinishedScreen(downloadReportTitle) }
                .padding(horizontal = 16.dp, vertical = 15.dp)
                .testTag("download_report_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = downloadReportTitle,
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

            // 6. PDF caption (width: 342px; minHeight: 14px)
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
            // 2. Month overview card (width: 342px; height: 84px; padding: 14px 18px; gap: 8px; background: #09245C; border-radius: 20px)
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
              // Month selector row
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = stringResource(id = R.string.reports_month_label),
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
                )
              }

              // Monthly totals row
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = stringResource(id = R.string.reports_hours_logged),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 28.sp,
                  ),
                  color = PureWhite,
                )

                Text(
                  text = stringResource(id = R.string.reports_detailed_records_count),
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

            // 3. Attendance records card (width: 342px; minHeight: 346px; padding: 16px 18px; gap: 12px; background: #FFFFFF; border-radius: 20px)
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 346.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .testTag("reports_detailed_records_card"),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              // Records heading row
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

                // All present badge (padding: 3px 8px; background: #E7F6EF; border-radius: 6px)
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(ReportsPerformanceBg)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = stringResource(id = R.string.reports_detailed_all_present_badge),
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 10.sp,
                      lineHeight = 14.sp,
                    ),
                    color = DashboardCheckInGreen,
                  )
                }
              }

              // Daily entries column
              Column(
                modifier = Modifier.fillMaxWidth(),
              ) {
                DetailedNovemberDates.forEach { dateResId ->
                  DetailedRecordEntryRow(
                    dateText = stringResource(id = dateResId),
                    hoursText = stringResource(id = R.string.reports_detailed_entry_hours),
                    shiftText = stringResource(id = R.string.reports_detailed_entry_shift),
                  )
                }
              }

              // Record pagination row
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 15.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = stringResource(id = R.string.reports_detailed_pagination_info),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                  ),
                  color = DashboardTextSecondary,
                )

                Text(
                  text = stringResource(id = R.string.reports_detailed_next_records),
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

            // 4. Export records section (gap: 8px)
            val downloadRecordsTitle = stringResource(id = R.string.reports_detailed_download_cta)
            Column(
              modifier = Modifier.fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(44.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(OnboardingBrandBlue)
                  .clickable { onOpenUnfinishedScreen(downloadRecordsTitle) }
                  .testTag("download_detailed_records_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = downloadRecordsTitle,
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
        // Home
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

        // Attendance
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

        // Reports (active)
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

        // Profile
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
  }
}

@Composable
private fun DetailedRecordEntryRow(
  dateText: String,
  hoursText: String,
  shiftText: String,
) {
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
            fontSize = 12.sp,
            lineHeight = 17.sp,
          ),
          color = OnboardingBrandBlue,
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
      onOpenUnfinishedScreen = {},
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
      onOpenUnfinishedScreen = {},
      onBackClick = {},
      initialTab = 1,
    )
  }
}
