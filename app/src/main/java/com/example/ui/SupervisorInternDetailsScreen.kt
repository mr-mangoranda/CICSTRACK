package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.InternEvaluationItem
import com.example.data.SupervisorAttendanceRecordItem
import com.example.data.SupervisorInternItem
import com.example.data.local.AttendanceStatuses
import com.example.ui.theme.AttendanceAbsentBadgeBg
import com.example.ui.theme.AttendanceAbsentBadgeText
import com.example.ui.theme.AttendancePendingBadgeBg
import com.example.ui.theme.AttendancePendingBadgeText
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardProgressCardBg
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.DashboardTextSecondary
import com.example.ui.theme.HistoryPresentBadgeBg
import com.example.ui.theme.HistoryPresentBadgeText
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.InternDetailsProgressSummary
import com.example.ui.theme.InternDetailsTrackBg
import com.example.ui.theme.InternDetailsTrackFill
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBodyGray
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SignInInputBg
import com.example.ui.theme.SupervisorCompanyLabel

private enum class SupervisorInternDetailsTab {
  Overview,
  Attendance,
  Evaluations,
}

/**
 * SS 07 / Intern details Screen (Site Supervisor)
 * Live Room-backed intern view with inline Overview, Attendance (including daily task logs),
 * and Evaluations tabs plus direct review & evaluation actions.
 */
@Composable
fun SupervisorInternDetailsScreen(
  intern: SupervisorInternItem?,
  records: List<SupervisorAttendanceRecordItem> = emptyList(),
  onNavigateToHome: () -> Unit,
  onNavigateToAttendanceQueue: () -> Unit,
  onNavigateToReports: () -> Unit,
  onNavigateToProfile: () -> Unit,
  onReviewAttendanceRecord: (recordId: Long) -> Unit,
  onEvaluateInternClick: (studentUserId: Long) -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  var selectedTab by rememberSaveable(intern?.userId ?: -1L) {
    mutableStateOf(SupervisorInternDetailsTab.Overview)
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("supervisor_intern_details_root")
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
          // 0. Page title
          Text(
            text = stringResource(id = R.string.ss_intern_details_title),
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
              .testTag("ss_intern_details_title"),
          )

          if (intern == null) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(20.dp)
                .testTag("ss_intern_details_missing_card"),
              verticalArrangement = Arrangement.spacedBy(12.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = stringResource(id = R.string.ss_intern_details_missing),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 14.sp,
                ),
                color = OnboardingBodyGray,
              )
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(DashboardSoftBlueSurface)
                  .clickable(onClick = onBackClick),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(id = R.string.ss_interns_page_title),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                  ),
                  color = OnboardingBrandBlue,
                )
              }
            }
          } else {
            // 1. Live Intern identity card
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 89.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .testTag("ss_intern_details_identity_card"),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Image(
                painter = painterResource(id = R.drawable.juan_portrait),
                contentDescription = stringResource(id = R.string.cd_student_portrait),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(56.dp)
                  .clip(CircleShape)
                  .testTag("ss_intern_details_portrait"),
              )

              Spacer(modifier = Modifier.width(14.dp))

              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Text(
                  text = intern.fullName,
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 25.sp,
                  ),
                  color = DashboardTextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )

                Text(
                  text = "${intern.program} · ${intern.section}",
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                  ),
                  color = OnboardingBodyGray,
                )

                Text(
                  text = "Student ID · ${intern.studentId}",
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

            // 2. Inline 3-tab bar: Overview | Attendance | Evaluations
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(DashboardSoftBlueSurface)
                .padding(4.dp)
                .testTag("ss_intern_details_view_tabs"),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              InternDetailsTabButton(
                label = stringResource(id = R.string.ss_intern_details_tab_overview),
                isSelected = selectedTab == SupervisorInternDetailsTab.Overview,
                onClick = { selectedTab = SupervisorInternDetailsTab.Overview },
                modifier = Modifier
                  .weight(1f)
                  .testTag("ss_intern_details_tab_overview"),
              )
              InternDetailsTabButton(
                label = "${stringResource(id = R.string.ss_intern_details_tab_attendance)} (${records.size})",
                isSelected = selectedTab == SupervisorInternDetailsTab.Attendance,
                onClick = { selectedTab = SupervisorInternDetailsTab.Attendance },
                modifier = Modifier
                  .weight(1f)
                  .testTag("ss_intern_details_tab_attendance"),
              )
              InternDetailsTabButton(
                label = stringResource(id = R.string.ss_intern_details_tab_evaluations),
                isSelected = selectedTab == SupervisorInternDetailsTab.Evaluations,
                onClick = { selectedTab = SupervisorInternDetailsTab.Evaluations },
                modifier = Modifier
                  .weight(1f)
                  .testTag("ss_intern_details_tab_evaluations"),
              )
            }

            when (selectedTab) {
              SupervisorInternDetailsTab.Overview -> {
                InternOverviewTabContent(
                  intern = intern,
                  onReviewAttendanceRecord = onReviewAttendanceRecord,
                  onOpenAttendanceTab = { selectedTab = SupervisorInternDetailsTab.Attendance },
                  onOpenAttendanceQueue = onNavigateToAttendanceQueue,
                )
              }

              SupervisorInternDetailsTab.Attendance -> {
                InternAttendanceTabContent(
                  records = records,
                  onReviewAttendanceRecord = onReviewAttendanceRecord,
                )
              }

              SupervisorInternDetailsTab.Evaluations -> {
                InternEvaluationTabContent(
                  intern = intern,
                  onEvaluateClick = { onEvaluateInternClick(intern.userId) },
                )
              }
            }

            // Primary Evaluate / Resume Draft / Edit Evaluation CTA
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(OnboardingBrandBlue)
                .clickable { onEvaluateInternClick(intern.userId) }
                .padding(12.dp)
                .testTag("ss_intern_details_evaluate_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = intern.evaluateCtaLabel,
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
          }
        }
      }
    }

    SupervisorBottomNavigationBar(
      selectedTab = SupervisorBottomTab.Home,
      onHomeClick = onNavigateToHome,
      onAttendanceClick = onNavigateToAttendanceQueue,
      onReportsClick = onNavigateToReports,
      onProfileClick = onNavigateToProfile,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .testTag("ss_intern_details_bottom_navigation"),
    )
  }
}

@Composable
private fun InternDetailsTabButton(
  label: String,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .height(36.dp)
      .clip(RoundedCornerShape(9.dp))
      .background(if (isSelected) PureWhite else DashboardSoftBlueSurface)
      .clickable(onClick = onClick)
      .padding(horizontal = 4.dp, vertical = 6.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        textAlign = TextAlign.Center,
      ),
      color = if (isSelected) OnboardingBrandBlue else OnboardingBodyGray,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun InternOverviewTabContent(
  intern: SupervisorInternItem,
  onReviewAttendanceRecord: (Long) -> Unit,
  onOpenAttendanceTab: () -> Unit,
  onOpenAttendanceQueue: () -> Unit,
) {
  // Training progress card
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 125.dp)
      .clip(RoundedCornerShape(20.dp))
      .background(DashboardProgressCardBg)
      .padding(horizontal = 18.dp, vertical = 14.dp)
      .testTag("ss_intern_details_progress_card"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = stringResource(id = R.string.ss_intern_details_progress_label),
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
      ),
      color = SupervisorCompanyLabel,
    )

    Text(
      text = intern.hoursText,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 27.sp,
        lineHeight = 38.sp,
      ),
      color = PureWhite,
      modifier = Modifier.fillMaxWidth(),
    )

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(6.dp)
        .clip(RoundedCornerShape(20.dp))
        .background(InternDetailsTrackBg),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth(intern.progressFraction.coerceIn(0.03f, 1f))
          .height(6.dp)
          .clip(RoundedCornerShape(3.dp))
          .background(InternDetailsTrackFill),
      )
    }

    Text(
      text = intern.progressSummary,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 15.sp,
      ),
      color = InternDetailsProgressSummary,
    )
  }

  // Training assignment & contact card
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .background(PureWhite)
      .padding(horizontal = 18.dp, vertical = 14.dp)
      .testTag("ss_intern_details_assignment_card"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = stringResource(id = R.string.ss_intern_details_hte_heading),
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
      ),
      color = DashboardTextPrimary,
    )

    Text(
      text = intern.establishmentName,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 24.sp,
      ),
      color = DashboardTextPrimary,
    )

    InternDetailInfoRow(
      label = stringResource(id = R.string.ss_intern_details_department_label),
      value = intern.department,
    )

    InternDetailInfoRow(
      label = stringResource(id = R.string.ss_intern_details_period_label),
      value = intern.trainingPeriod,
    )

    InternDetailInfoRow(
      label = stringResource(id = R.string.ss_intern_details_email_label),
      value = intern.email,
    )

    if (intern.contactPhone.isNotBlank()) {
      InternDetailInfoRow(
        label = stringResource(id = R.string.ss_intern_details_contact_label),
        value = intern.contactPhone,
      )
    }
  }

  // Latest attendance card (live)
  val latest = intern.latestAttendance
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .background(PureWhite)
      .padding(horizontal = 18.dp, vertical = 14.dp)
      .testTag("ss_intern_details_latest_attendance_card"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    if (latest == null) {
      Text(
        text = stringResource(id = R.string.ss_intern_details_no_attendance),
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 12.sp,
          lineHeight = 17.sp,
        ),
        color = OnboardingBodyGray,
      )
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(DashboardSoftBlueSurface)
          .clickable(onClick = onOpenAttendanceQueue)
          .padding(12.dp)
          .testTag("ss_intern_details_review_attendance_button"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(id = R.string.ss_queue_page_title),
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
          ),
          color = OnboardingBrandBlue,
        )
      }
    } else {
      val statusLabel = when (latest.status) {
        AttendanceStatuses.PRESENT -> stringResource(id = R.string.attendance_history_status_present)
        AttendanceStatuses.REJECTED -> stringResource(id = R.string.attendance_rejected_status)
        AttendanceStatuses.ABSENT -> stringResource(id = R.string.attendance_absent_status)
        AttendanceStatuses.CHECKED_IN -> stringResource(id = R.string.attendance_checked_in_status)
        else -> stringResource(id = R.string.ss_queue_status_pending)
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${latest.shortDateDisplay} · ${latest.durationDisplay}",
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 17.sp,
          ),
          color = DashboardTextPrimary,
        )
        Text(
          text = statusLabel,
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 17.sp,
          ),
          color = OnboardingBrandBlue,
        )
      }

      val verificationText = if (latest.isGpsVerified) "Location matched" else "Device fallback"
      Text(
        text = "${latest.shiftRangeDisplay} · $verificationText",
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 11.sp,
          lineHeight = 15.sp,
        ),
        color = OnboardingBodyGray,
      )

      latest.taskLog?.takeIf { it.isNotBlank() }?.let { task ->
        Text(
          text = "Task log: $task",
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 11.sp,
            lineHeight = 16.sp,
          ),
          color = DashboardTextPrimary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(DashboardSoftBlueSurface)
            .clickable { onReviewAttendanceRecord(latest.recordId) }
            .padding(10.dp)
            .testTag("ss_intern_details_review_attendance_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(id = R.string.ss_intern_details_review_attendance_cta),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 12.sp,
              textAlign = TextAlign.Center,
            ),
            color = OnboardingBrandBlue,
          )
        }

        Box(
          modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SignInInputBg)
            .clickable(onClick = onOpenAttendanceTab)
            .padding(horizontal = 14.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "All logs",
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 12.sp,
            ),
            color = DashboardTextPrimary,
          )
        }
      }
    }
  }
}

@Composable
private fun InternAttendanceTabContent(
  records: List<SupervisorAttendanceRecordItem>,
  onReviewAttendanceRecord: (Long) -> Unit,
) {
  if (records.isEmpty()) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(PureWhite)
        .padding(20.dp)
        .testTag("ss_intern_details_attendance_empty"),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = stringResource(id = R.string.ss_intern_details_no_attendance),
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 13.sp,
          textAlign = TextAlign.Center,
        ),
        color = OnboardingBodyGray,
      )
    }
    return
  }

  records.forEach { record ->
    val badgeBg = when (record.status) {
      AttendanceStatuses.PRESENT -> HistoryPresentBadgeBg
      AttendanceStatuses.REJECTED, AttendanceStatuses.ABSENT -> AttendanceAbsentBadgeBg
      else -> AttendancePendingBadgeBg
    }
    val badgeText = when (record.status) {
      AttendanceStatuses.PRESENT -> HistoryPresentBadgeText
      AttendanceStatuses.REJECTED, AttendanceStatuses.ABSENT -> AttendanceAbsentBadgeText
      else -> AttendancePendingBadgeText
    }
    val badgeLabel = when (record.status) {
      AttendanceStatuses.PRESENT -> stringResource(id = R.string.attendance_history_status_present)
      AttendanceStatuses.REJECTED -> stringResource(id = R.string.attendance_rejected_status)
      AttendanceStatuses.ABSENT -> stringResource(id = R.string.attendance_absent_status)
      AttendanceStatuses.CHECKED_IN -> stringResource(id = R.string.attendance_checked_in_status)
      else -> stringResource(id = R.string.ss_queue_status_pending)
    }

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .background(PureWhite)
        .clickable { onReviewAttendanceRecord(record.recordId) }
        .padding(horizontal = 16.dp, vertical = 14.dp)
        .testTag("ss_intern_attendance_record_${record.recordId}"),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = record.formattedDate,
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
          ),
          color = DashboardTextPrimary,
        )
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(badgeBg)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
          Text(
            text = badgeLabel,
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 10.sp,
            ),
            color = badgeText,
          )
        }
      }

      Text(
        text = "${record.shiftRangeDisplay} · ${record.durationDisplay} · " +
          if (record.isGpsVerified) "GPS verified" else "Device fallback",
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 11.sp,
        ),
        color = OnboardingBodyGray,
      )

      record.taskLog?.takeIf { it.isNotBlank() }?.let { task ->
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(SignInInputBg)
            .padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = stringResource(id = R.string.ss_review_task_log_label),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 10.sp,
            ),
            color = OnboardingBrandBlue,
          )
          Text(
            text = task,
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 12.sp,
              lineHeight = 16.sp,
            ),
            color = DashboardTextPrimary,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Text(
        text = stringResource(id = R.string.ss_intern_details_tap_to_review),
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

@Composable
private fun InternEvaluationTabContent(
  intern: SupervisorInternItem,
  onEvaluateClick: () -> Unit,
) {
  val eval = intern.evaluation
  if (eval == null && !intern.isEvaluated) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(PureWhite)
        .padding(20.dp)
        .testTag("ss_intern_details_eval_empty_card"),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = stringResource(id = R.string.ss_intern_details_eval_empty_title),
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
        ),
        color = DashboardTextPrimary,
      )
      Text(
        text = stringResource(id = R.string.ss_intern_details_eval_empty_body),
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 12.sp,
          lineHeight = 18.sp,
        ),
        color = OnboardingBodyGray,
      )
    }
    return
  }

  val isDraft = eval?.isDraft == true
  val scoreSummary = eval?.scoreSummary ?: String.format(
    java.util.Locale.US,
    "%.1f / 5 · %s",
    intern.effectiveEvaluationScore,
    InternEvaluationItem.ratingDescriptor(intern.effectiveEvaluationScore.toInt().coerceIn(1, 5)),
  )

  // Summary dark card
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .background(DashboardProgressCardBg)
      .padding(18.dp)
      .testTag("ss_intern_details_eval_summary_card"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = stringResource(id = R.string.ss_evaluate_overall_label),
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 10.sp,
        ),
        color = SupervisorCompanyLabel,
      )
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(8.dp))
          .background(if (isDraft) AttendancePendingBadgeBg else HistoryPresentBadgeBg)
          .padding(horizontal = 8.dp, vertical = 3.dp),
      ) {
        Text(
          text = stringResource(
            id = if (isDraft) {
              R.string.ss_intern_details_eval_draft_badge
            } else {
              R.string.ss_intern_details_eval_submitted_badge
            }
          ),
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
          ),
          color = if (isDraft) AttendancePendingBadgeText else HistoryPresentBadgeText,
        )
      }
    }

    Text(
      text = scoreSummary,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
      ),
      color = PureWhite,
    )

    Text(
      text = "Evaluated by ${eval?.supervisorName ?: "Site Supervisor"}",
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
      ),
      color = InternDetailsProgressSummary,
    )
  }

  // Competencies & written feedback card
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .background(PureWhite)
      .clickable(onClick = onEvaluateClick)
      .padding(18.dp)
      .testTag("ss_intern_details_eval_breakdown_card"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = stringResource(id = R.string.ss_intern_details_eval_competencies_heading),
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
      ),
      color = DashboardTextPrimary,
    )
    InternDetailInfoRow(
      label = stringResource(id = R.string.ss_evaluate_skill_communication_label),
      value = eval?.communicationRating ?: "Strong",
    )
    InternDetailInfoRow(
      label = stringResource(id = R.string.ss_evaluate_skill_technical_label),
      value = eval?.technicalRating ?: "Proficient",
    )
    InternDetailInfoRow(
      label = stringResource(id = R.string.ss_evaluate_skill_professionalism_label),
      value = eval?.professionalismRating ?: "Consistent",
    )

    if (!eval?.feedback.isNullOrBlank()) {
      Text(
        text = stringResource(id = R.string.ss_intern_details_eval_feedback_heading),
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
        ),
        color = DashboardTextPrimary,
        modifier = Modifier.padding(top = 4.dp),
      )
      Text(
        text = eval?.feedback.orEmpty(),
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 12.sp,
          lineHeight = 18.sp,
        ),
        color = DashboardTextSecondary,
      )
    }
  }
}

@Composable
private fun InternDetailInfoRow(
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
      color = OnboardingBodyGray,
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = value,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        textAlign = TextAlign.End,
      ),
      color = DashboardTextPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SupervisorInternDetailsScreenPreview() {
  MyApplicationTheme {
    SupervisorInternDetailsScreen(
      intern = SupervisorInternItem(
        userId = 1L,
        fullName = "Juan Dela Cruz",
        email = "juan.delacruz@msu.edu.ph",
        studentId = "202435917",
        program = "BS Information Technology",
        section = "4A",
        contactPhone = "+63 917 482 3109",
        completedHours = 120,
        requiredHours = 480,
        establishmentName = "Tech Solutions Inc.",
        department = "IT & Development",
        startDate = "Nov 2, 2026",
        endDate = "Jan 29, 2027",
      ),
      onNavigateToHome = {},
      onNavigateToAttendanceQueue = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
      onReviewAttendanceRecord = {},
      onEvaluateInternClick = {},
      onBackClick = {},
    )
  }
}
