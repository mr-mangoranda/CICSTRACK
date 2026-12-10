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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AttendanceDateUtils
import com.example.data.AuthenticatedUser
import com.example.data.SupervisorOverviewUiState
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardProgressCardBg
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.InternDetailsProgressSummary
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBodyGray
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SupervisorAttendanceRateGreen
import com.example.ui.theme.SupervisorCompanyLabel
import com.example.ui.theme.SupervisorReportsBarLightBlue
import java.util.Locale

/**
 * SS 09 / Reports Screen (Site Supervisor)
 * Live Room-backed Team Reports with interactive Month and Intern filters,
 * proportional weekly hours chart, team performance metrics, and printable report preview.
 */
@Composable
fun SupervisorReportsScreen(
  currentUser: AuthenticatedUser? = null,
  overview: SupervisorOverviewUiState = SupervisorOverviewUiState(),
  onNavigateToHome: () -> Unit,
  onNavigateToAttendanceQueue: () -> Unit,
  onNavigateToProfile: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  val availableMonths = overview.availableMonths
  var selectedMonthStorageKey by rememberSaveable {
    mutableStateOf(availableMonths.firstOrNull()?.storageKey ?: AttendanceDateUtils.currentYearMonth().storageKey)
  }
  val selectedMonth = availableMonths.firstOrNull { it.storageKey == selectedMonthStorageKey }
    ?: availableMonths.firstOrNull()
    ?: AttendanceDateUtils.currentYearMonth()

  var selectedInternId by rememberSaveable { mutableStateOf<Long?>(null) }
  // Clear stale intern filter if intern was removed or changed establishment
  val activeInternFilterId = selectedInternId?.takeIf { id -> overview.interns.any { it.userId == id } }
  val selectedIntern = overview.findInternById(activeInternFilterId)

  var showMonthPicker by rememberSaveable { mutableStateOf(false) }
  var showInternPicker by rememberSaveable { mutableStateOf(false) }
  var showReportPreview by rememberSaveable { mutableStateOf(false) }

  val scopedInterns = overview.scopedInterns(activeInternFilterId)
  val totalLoggedMinutes = overview.loggedMinutesForMonthAndIntern(selectedMonth, activeInternFilterId)
  val totalLoggedHours = totalLoggedMinutes / 60
  val avgHoursPerIntern = if (scopedInterns.isNotEmpty()) totalLoggedHours / scopedInterns.size else 0
  val weeklyBuckets = overview.weeklyBucketsForMonthAndIntern(selectedMonth, activeInternFilterId)
  val maxBucketMinutes = weeklyBuckets.maxOfOrNull { it.minutes }?.coerceAtLeast(60) ?: 60
  val peakBucketIndex = weeklyBuckets.indices.maxByOrNull { weeklyBuckets[it].minutes } ?: -1

  val avgAttendanceRate = overview.averageAttendanceRate(activeInternFilterId)
  val avgEvaluationScore = overview.averageEvaluationScore(activeInternFilterId)
  val (evalCompleted, evalTotal) = overview.evaluationsCompletedRatio(activeInternFilterId)

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("supervisor_reports_root")
  ) {
    val isCompactDevice = maxHeight < 780.dp || maxWidth < 360.dp
    val horizontalPad = if (maxWidth < 360.dp) 16.dp else 24.dp
    val topPad = if (isCompactDevice) 16.dp else 20.dp
    val sectionGapDp = if (isCompactDevice) 8.dp else 10.dp
    val barWidthDp = if (maxWidth < 360.dp) 36.dp else 44.dp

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
          // 0. Page title
          Text(
            text = stringResource(id = R.string.ss_reports_page_title),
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
              .testTag("ss_reports_title"),
          )

          // 1. Subtitle
          Text(
            text = "${overview.establishmentName} · ${stringResource(id = R.string.ss_reports_page_subtitle)}",
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 12.sp,
              lineHeight = 17.sp,
            ),
            color = OnboardingBodyGray,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 17.dp)
              .testTag("ss_reports_subtitle"),
          )

          // 2. Interactive Report filters card (Month picker + Intern scope picker)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(horizontal = 10.dp, vertical = 6.dp)
              .testTag("ss_reports_filter_card"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 40.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { showMonthPicker = true }
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .testTag("ss_reports_month_filter_button"),
              contentAlignment = Alignment.CenterStart,
            ) {
              Text(
                text = "${selectedMonth.displayLabel()} ▾",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 13.sp,
                  lineHeight = 18.sp,
                ),
                color = DashboardTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            Box(
              modifier = Modifier
                .heightIn(min = 40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(DashboardSoftBlueSurface)
                .clickable { showInternPicker = true }
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("ss_reports_intern_filter_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = (selectedIntern?.firstName ?: stringResource(id = R.string.ss_reports_all_interns)) + " ▾",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = OnboardingBrandBlue,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          // 3. Monthly hours card (live)
          val totalHoursDisplay = if (totalLoggedMinutes <= 0) {
            "0 hours"
          } else {
            AttendanceDateUtils.formatDuration(totalLoggedMinutes)
          }
          val contextSummary = if (selectedIntern != null) {
            "${selectedIntern.fullName} · ${selectedIntern.hoursText} overall"
          } else {
            val internWord = if (scopedInterns.size == 1) "intern" else "interns"
            "${scopedInterns.size} active $internWord · ~$avgHoursPerIntern hrs per intern"
          }

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 121.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(DashboardProgressCardBg)
              .padding(horizontal = 18.dp, vertical = 16.dp)
              .testTag("ss_reports_monthly_hours_card"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "${selectedMonth.displayLabel().uppercase()} · TEAM HOURS",
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 14.sp,
              ),
              color = SupervisorCompanyLabel,
            )

            Text(
              text = totalHoursDisplay,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                lineHeight = 42.sp,
              ),
              color = PureWhite,
            )

            Text(
              text = contextSummary,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 17.sp,
              ),
              color = InternDetailsProgressSummary,
            )
          }

          // 4. Weekly hours card (live proportional W1-W4 bar chart)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 205.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(horizontal = 18.dp, vertical = 16.dp)
              .testTag("ss_reports_weekly_hours_card"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = stringResource(id = R.string.ss_reports_weekly_heading),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                lineHeight = 21.sp,
              ),
              color = DashboardTextPrimary,
            )

            if (totalLoggedMinutes <= 0) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(136.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(id = R.string.ss_reports_no_hours_month),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center,
                  ),
                  color = OnboardingBodyGray,
                )
              }
            } else {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(144.dp),
                horizontalArrangement = Arrangement.spacedBy(if (isCompactDevice) 8.dp else 14.dp),
                verticalAlignment = Alignment.Bottom,
              ) {
                weeklyBuckets.forEachIndexed { idx, bucket ->
                  val ratio = if (bucket.minutes <= 0) {
                    0.06f
                  } else {
                    (bucket.minutes.toFloat() / maxBucketMinutes.toFloat()).coerceIn(0.14f, 1f)
                  }
                  val barHeightDp = (92f * ratio).dp
                  val isPeak = idx == peakBucketIndex && bucket.minutes > 0
                  SupervisorWeeklyBarColumn(
                    hoursText = bucket.hoursDisplay,
                    weekLabel = bucket.label,
                    barWidth = barWidthDp,
                    barHeight = barHeightDp,
                    barColor = if (isPeak) OnboardingBrandBlue else SupervisorReportsBarLightBlue,
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }
          }

          // 5. Team performance card (live)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 99.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(horizontal = 18.dp, vertical = 16.dp)
              .testTag("ss_reports_team_performance_card"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SupervisorPerformanceRow(
              label = stringResource(id = R.string.ss_reports_attendance_rate_label),
              value = "$avgAttendanceRate%",
              valueColor = SupervisorAttendanceRateGreen,
            )

            SupervisorPerformanceRow(
              label = stringResource(id = R.string.ss_reports_avg_eval_label),
              value = avgEvaluationScore?.let { String.format(Locale.US, "%.1f / 5.0", it) } ?: "Not rated",
              valueColor = DashboardTextPrimary,
            )

            SupervisorPerformanceRow(
              label = stringResource(id = R.string.ss_reports_evals_completed_label),
              value = "$evalCompleted / $evalTotal",
              valueColor = DashboardTextPrimary,
            )
          }

          // 6. Export team report preview button
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(OnboardingBrandBlue)
              .clickable { showReportPreview = true }
              .padding(12.dp)
              .testTag("ss_reports_export_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.ss_reports_export_cta),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
              ),
              color = PureWhite,
            )
          }

          // 7. Caption
          Text(
            text = stringResource(id = R.string.ss_reports_pdf_caption_live),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 11.sp,
              lineHeight = 15.sp,
            ),
            color = OnboardingBodyGray,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 15.dp)
              .testTag("ss_reports_pdf_caption"),
          )
        }
      }
    }

    SupervisorBottomNavigationBar(
      selectedTab = SupervisorBottomTab.Reports,
      onHomeClick = onNavigateToHome,
      onAttendanceClick = onNavigateToAttendanceQueue,
      onReportsClick = {},
      onProfileClick = onNavigateToProfile,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .testTag("ss_reports_bottom_navigation"),
    )

    if (showMonthPicker) {
      SupervisorMonthPickerDialog(
        months = availableMonths,
        selectedMonth = selectedMonth,
        onSelectMonth = { selectedMonthStorageKey = it.storageKey },
        onDismiss = { showMonthPicker = false },
      )
    }

    if (showInternPicker) {
      SupervisorInternPickerDialog(
        interns = overview.interns,
        selectedInternId = activeInternFilterId,
        onSelectIntern = { selectedInternId = it },
        onDismiss = { showInternPicker = false },
      )
    }

    if (showReportPreview) {
      SupervisorTeamReportPreviewDialog(
        currentUser = currentUser,
        overview = overview,
        selectedMonth = selectedMonth,
        selectedInternId = activeInternFilterId,
        onDismiss = { showReportPreview = false },
      )
    }
  }
}

@Composable
private fun SupervisorWeeklyBarColumn(
  hoursText: String,
  weekLabel: String,
  barWidth: Dp,
  barHeight: Dp,
  barColor: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(5.dp),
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
        .width(barWidth)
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
      color = OnboardingBodyGray,
    )
  }
}

@Composable
private fun SupervisorPerformanceRow(
  label: String,
  value: String,
  valueColor: Color,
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
      color = OnboardingBodyGray,
    )

    Text(
      text = value,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 17.sp,
      ),
      color = valueColor,
    )
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SupervisorReportsScreenPreview() {
  MyApplicationTheme {
    SupervisorReportsScreen(
      overview = SupervisorOverviewUiState(
        establishmentName = "Tech Solutions Inc.",
      ),
      onNavigateToHome = {},
      onNavigateToAttendanceQueue = {},
      onNavigateToProfile = {},
      onBackClick = {},
    )
  }
}
