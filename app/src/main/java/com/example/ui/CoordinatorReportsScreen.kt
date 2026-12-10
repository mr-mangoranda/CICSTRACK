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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AttendanceDateUtils
import com.example.data.AuthenticatedUser
import com.example.data.CoordinatorOverviewUiState
import com.example.data.CoordinatorProgramScope
import com.example.ui.theme.CoordinatorReportsBarLightBlue
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardProgressCardBg
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.InternDetailsProgressSummary
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBodyGray
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SignInInputBg
import com.example.ui.theme.SupervisorCompanyLabel
import java.util.Locale

/**
 * OC 10 / Reports Screen (OJT Coordinator - Program reports)
 * Computes real monthly and weekly (W1–W4) analytics directly from persisted Room
 * attendance logs and supervisor evaluations, with printable Program Report preview,
 * Copy summary, and native Android Share.
 */
@Composable
fun CoordinatorReportsScreen(
  currentUser: AuthenticatedUser? = null,
  overview: CoordinatorOverviewUiState = CoordinatorOverviewUiState(),
  onNavigateToHome: () -> Unit,
  onNavigateToAccounts: () -> Unit,
  onNavigateToProfile: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  val months = overview.availableMonths

  var selectedMonthStorageKey by rememberSaveable {
    mutableStateOf(months.first().storageKey)
  }
  val selectedMonth = months.firstOrNull { it.storageKey == selectedMonthStorageKey } ?: months.first()

  var selectedScope by rememberSaveable { mutableStateOf(CoordinatorProgramScope.All) }
  var showMonthPicker by rememberSaveable { mutableStateOf(false) }
  var showScopePicker by rememberSaveable { mutableStateOf(false) }
  var showReportPreview by rememberSaveable { mutableStateOf(false) }

  // Real Room aggregations for selected month and program scope
  val scopedStudents = overview.studentsForScope(selectedScope)
  val totalStudentsInScope = scopedStudents.size
  val loggedMinutes = overview.loggedMinutesForMonthAndScope(selectedMonth, selectedScope)
  val approvedMinutes = overview.approvedMinutesForMonthAndScope(selectedMonth, selectedScope)
  val avgMinutesPerStudent = if (totalStudentsInScope > 0) loggedMinutes / totalStudentsInScope else 0

  val weeklyBuckets = overview.weeklyBucketsForMonthAndScope(selectedMonth, selectedScope)
  val maxWeekMinutes = weeklyBuckets.maxOfOrNull { it.minutes } ?: 0
  val hasAnyMonthlyHours = maxWeekMinutes > 0

  val avgAttendanceRate = overview.averageAttendanceRateForScope(selectedScope)
  val avgEvaluation = overview.averageEvaluationScoreForScope(selectedScope)
  val (evalCompletedCount, evalTotalCount) = overview.evaluationsCompletedRatioForScope(selectedScope)

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("coordinator_reports_root")
  ) {
    val isCompactDevice = maxHeight < 780.dp || maxWidth < 360.dp
    val horizontalPad = if (maxWidth < 360.dp) 16.dp else 24.dp
    val topPad = if (isCompactDevice) 16.dp else 20.dp
    val sectionGapDp = if (isCompactDevice) 8.dp else 10.dp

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
          // 1. Report heading
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("oc_reports_heading"),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = stringResource(id = R.string.oc_reports_page_title),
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
                .testTag("oc_reports_title"),
            )

            Text(
              text = stringResource(id = R.string.oc_reports_page_subtitle),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 18.sp,
              ),
              color = OnboardingBodyGray,
              modifier = Modifier.fillMaxWidth(),
            )
          }

          // 2. Report filters pill (Month picker + Program scope picker)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(horizontal = 14.dp, vertical = 6.dp)
              .testTag("oc_reports_filters_bar"),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 36.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable { showMonthPicker = true }
                .padding(horizontal = 4.dp, vertical = 6.dp)
                .testTag("oc_reports_month_filter"),
              contentAlignment = Alignment.CenterStart,
            ) {
              Text(
                text = "${selectedMonth.displayLabel()}  ▾",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 18.sp,
                ),
                color = DashboardTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            Box(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 36.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable { showScopePicker = true }
                .padding(horizontal = 4.dp, vertical = 6.dp)
                .testTag("oc_reports_scope_filter"),
              contentAlignment = Alignment.CenterEnd,
            ) {
              Text(
                text = "${selectedScope.label}  ▾",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 18.sp,
                ),
                color = OnboardingBrandBlue,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          // 3. Live monthly program hours card
          val studentWord = if (totalStudentsInScope == 1) "student" else "students"
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 94.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(DashboardProgressCardBg)
              .padding(horizontal = 18.dp, vertical = 14.dp)
              .testTag("oc_reports_monthly_hours_card"),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = stringResource(id = R.string.oc_reports_monthly_label),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 14.sp,
              ),
              color = SupervisorCompanyLabel,
            )

            Text(
              text = AttendanceDateUtils.formatDuration(loggedMinutes),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 27.sp,
                lineHeight = 34.sp,
              ),
              color = PureWhite,
            )

            Text(
              text = "$totalStudentsInScope $studentWord · " +
                "${AttendanceDateUtils.formatDuration(approvedMinutes)} approved · " +
                "${AttendanceDateUtils.formatDuration(avgMinutesPerStudent)} avg",
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                lineHeight = 15.sp,
              ),
              color = InternDetailsProgressSummary,
            )
          }

          // 4. Real Hours by week chart card (W1–W4)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 160.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(horizontal = 18.dp, vertical = 16.dp)
              .testTag("oc_reports_weekly_chart_card"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = stringResource(id = R.string.oc_reports_weekly_heading),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
              ),
              color = DashboardTextPrimary,
            )

            if (!hasAnyMonthlyHours) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(SignInInputBg)
                  .padding(16.dp)
                  .testTag("oc_reports_weekly_empty"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(id = R.string.oc_reports_no_hours_month),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    textAlign = TextAlign.Center,
                  ),
                  color = OnboardingBodyGray,
                )
              }
            } else {
              val shortWeekLabels = listOf(
                stringResource(id = R.string.oc_reports_week_1_label),
                stringResource(id = R.string.oc_reports_week_2_label),
                stringResource(id = R.string.oc_reports_week_3_label),
                stringResource(id = R.string.oc_reports_week_4_label),
              )

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 104.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Bottom,
              ) {
                weeklyBuckets.forEachIndexed { index, bucket ->
                  val ratio = if (maxWeekMinutes > 0) {
                    bucket.minutes.toFloat() / maxWeekMinutes.toFloat()
                  } else {
                    0f
                  }
                  val barHeight = if (bucket.minutes <= 0) 6.dp else (14f + 50f * ratio).dp
                  val isPeak = bucket.minutes > 0 && bucket.minutes == maxWeekMinutes

                  Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom),
                  ) {
                    Text(
                      text = bucket.hoursDisplay,
                      style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        textAlign = TextAlign.Center,
                      ),
                      color = DashboardTextPrimary,
                    )

                    Box(
                      modifier = Modifier
                        .width(42.dp)
                        .height(barHeight)
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                          if (isPeak) OnboardingBrandBlue else CoordinatorReportsBarLightBlue
                        )
                    )

                    Text(
                      text = shortWeekLabels.getOrElse(index) { bucket.label },
                      style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        textAlign = TextAlign.Center,
                      ),
                      color = OnboardingBodyGray,
                    )
                  }
                }
              }
            }
          }

          // 5. Live Program performance card
          val attendanceValue = if (avgAttendanceRate > 0) "$avgAttendanceRate%" else "—"
          val evalAverageValue = avgEvaluation?.let {
            String.format(Locale.US, "%.1f / 5", it)
          } ?: "—"
          val evalCompletedValue = "$evalCompletedCount / $evalTotalCount"

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 90.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(horizontal = 18.dp, vertical = 12.dp)
              .testTag("oc_reports_performance_card"),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            CoordinatorReportMetricRow(
              label = stringResource(id = R.string.oc_reports_attendance_rate_label),
              value = attendanceValue,
            )

            CoordinatorReportMetricRow(
              label = stringResource(id = R.string.oc_reports_avg_eval_label),
              value = evalAverageValue,
            )

            CoordinatorReportMetricRow(
              label = stringResource(id = R.string.oc_reports_evals_completed_label),
              value = evalCompletedValue,
            )
          }

          // 6. Export program report CTA — opens Printable Preview with Copy + Share
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(OnboardingBrandBlue)
              .clickable { showReportPreview = true }
              .testTag("oc_reports_export_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.oc_reports_export_cta),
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

          // 7. Export details caption
          Text(
            text = stringResource(id = R.string.oc_reports_export_caption_live),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 11.sp,
              lineHeight = 15.sp,
            ),
            color = OnboardingBodyGray,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }

    CoordinatorBottomNavigationBar(
      selectedTab = CoordinatorBottomTab.Reports,
      onHomeClick = onNavigateToHome,
      onAccountsClick = onNavigateToAccounts,
      onReportsClick = {},
      onProfileClick = onNavigateToProfile,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .testTag("oc_reports_bottom_navigation"),
    )

    if (showMonthPicker) {
      CoordinatorMonthPickerDialog(
        months = months,
        selectedMonth = selectedMonth,
        onSelectMonth = { picked -> selectedMonthStorageKey = picked.storageKey },
        onDismiss = { showMonthPicker = false },
      )
    }

    if (showScopePicker) {
      CoordinatorProgramScopePickerDialog(
        selectedScope = selectedScope,
        overview = overview,
        onSelectScope = { picked -> selectedScope = picked },
        onDismiss = { showScopePicker = false },
      )
    }

    if (showReportPreview) {
      CoordinatorProgramReportPreviewDialog(
        currentUser = currentUser,
        overview = overview,
        selectedMonth = selectedMonth,
        selectedScope = selectedScope,
        onDismiss = { showReportPreview = false },
      )
    }
  }
}

@Composable
private fun CoordinatorReportMetricRow(
  label: String,
  value: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 18.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
      ),
      color = OnboardingBodyGray,
    )

    Text(
      text = value,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 18.sp,
      ),
      color = DashboardTextPrimary,
    )
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CoordinatorReportsScreenPreview() {
  MyApplicationTheme {
    CoordinatorReportsScreen(
      onNavigateToHome = {},
      onNavigateToAccounts = {},
      onNavigateToProfile = {},
      onBackClick = {},
    )
  }
}
