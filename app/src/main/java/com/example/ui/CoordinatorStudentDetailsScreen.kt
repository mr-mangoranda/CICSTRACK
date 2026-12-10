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
import com.example.data.AnnouncementSendResult
import com.example.data.AttendanceDateUtils
import com.example.data.AttendanceRecordItem
import com.example.data.CoordinatorProgramScope
import com.example.data.InternEvaluationItem
import com.example.data.StudentAccountItem
import com.example.data.local.AttendanceStatuses
import com.example.ui.theme.AttendanceAbsentBadgeBg
import com.example.ui.theme.AttendanceAbsentBadgeText
import com.example.ui.theme.AttendancePendingBadgeBg
import com.example.ui.theme.AttendancePendingBadgeText
import com.example.ui.theme.AvatarCircleBg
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
import java.util.Locale

private enum class CoordinatorStudentDetailsTab {
  Overview,
  Attendance,
  Evaluations,
}

/**
 * OC 08 / Student details Screen (OJT Coordinator)
 * Live Room-backed student inspection with inline Overview, Attendance (including daily task logs),
 * and Evaluations tabs plus direct notice & placement actions.
 */
@Composable
fun CoordinatorStudentDetailsScreen(
  student: StudentAccountItem?,
  records: List<AttendanceRecordItem> = emptyList(),
  evaluation: InternEvaluationItem? = null,
  onAssignOrUpdatePlacement: (Long) -> Unit,
  onSendNotice: (
    title: String,
    message: String,
    scope: CoordinatorProgramScope,
    targetStudentUserId: Long?,
    onResult: (AnnouncementSendResult) -> Unit,
  ) -> Unit = { _, _, _, _, _ -> },
  onNavigateToHome: () -> Unit,
  onNavigateToAccounts: () -> Unit,
  onNavigateToReports: () -> Unit,
  onNavigateToProfile: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  var selectedTab by rememberSaveable(student?.userId ?: -1L) {
    mutableStateOf(CoordinatorStudentDetailsTab.Overview)
  }
  var showDirectNoticeDialog by rememberSaveable { mutableStateOf(false) }

  val displayName = student?.fullName ?: stringResource(id = R.string.oc_student_details_name)
  val displayCourse = student?.let { "${it.program} · ${it.section}" }
    ?: stringResource(id = R.string.oc_student_details_course)
  val displayStudentId = student?.let { "Student ID · ${it.studentId}" }
    ?: stringResource(id = R.string.oc_student_details_student_id)

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("coordinator_student_details_root")
  ) {
    val isCompactDevice = maxHeight < 780.dp || maxWidth < 360.dp
    val horizontalPad = if (maxWidth < 360.dp) 16.dp else 24.dp
    val topPad = if (isCompactDevice) 16.dp else 20.dp
    val sectionGapDp = if (isCompactDevice) 10.dp else 12.dp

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
          // 1. Page title
          Text(
            text = stringResource(id = R.string.oc_student_details_title),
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
              .testTag("oc_student_details_title"),
          )

          // 2. Student identity card
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 89.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(horizontal = 18.dp, vertical = 14.dp)
              .testTag("oc_student_details_identity_card"),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Image(
              painter = painterResource(id = R.drawable.juan_portrait),
              contentDescription = stringResource(id = R.string.cd_student_portrait),
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(AvatarCircleBg)
                .testTag("oc_student_details_portrait"),
            )

            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Text(
                text = displayName,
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
                text = displayCourse,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 11.sp,
                  lineHeight = 15.sp,
                ),
                color = OnboardingBodyGray,
              )

              Text(
                text = displayStudentId,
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

          // 3. Inline 3-tab bar: Overview | Attendance | Evaluations
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(DashboardSoftBlueSurface)
              .padding(4.dp)
              .testTag("oc_student_details_view_tabs"),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            CoordinatorDetailsTabButton(
              label = stringResource(id = R.string.oc_student_details_tab_overview),
              isSelected = selectedTab == CoordinatorStudentDetailsTab.Overview,
              onClick = { selectedTab = CoordinatorStudentDetailsTab.Overview },
              modifier = Modifier
                .weight(1f)
                .testTag("oc_student_details_tab_overview"),
            )
            CoordinatorDetailsTabButton(
              label = "${stringResource(id = R.string.oc_student_details_tab_attendance)} (${records.size})",
              isSelected = selectedTab == CoordinatorStudentDetailsTab.Attendance,
              onClick = { selectedTab = CoordinatorStudentDetailsTab.Attendance },
              modifier = Modifier
                .weight(1f)
                .testTag("oc_student_details_tab_attendance"),
            )
            CoordinatorDetailsTabButton(
              label = stringResource(id = R.string.oc_student_details_tab_evaluations),
              isSelected = selectedTab == CoordinatorStudentDetailsTab.Evaluations,
              onClick = { selectedTab = CoordinatorStudentDetailsTab.Evaluations },
              modifier = Modifier
                .weight(1f)
                .testTag("oc_student_details_tab_evaluations"),
            )
          }

          when (selectedTab) {
            CoordinatorStudentDetailsTab.Overview -> {
              CoordinatorStudentOverviewTab(
                student = student,
                recordsCount = records.size,
                onAssignOrUpdatePlacement = onAssignOrUpdatePlacement,
                onOpenAttendanceTab = { selectedTab = CoordinatorStudentDetailsTab.Attendance },
              )
            }

            CoordinatorStudentDetailsTab.Attendance -> {
              CoordinatorStudentAttendanceTab(records = records)
            }

            CoordinatorStudentDetailsTab.Evaluations -> {
              CoordinatorStudentEvaluationTab(
                student = student,
                evaluation = evaluation,
              )
            }
          }

          // Send direct notice CTA
          if (student != null) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(OnboardingBrandBlue)
                .clickable { showDirectNoticeDialog = true }
                .testTag("oc_student_details_send_notice_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(id = R.string.oc_student_details_send_notice_cta),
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
          }
        }
      }
    }

    CoordinatorBottomNavigationBar(
      selectedTab = CoordinatorBottomTab.Home,
      onHomeClick = onNavigateToHome,
      onAccountsClick = onNavigateToAccounts,
      onReportsClick = onNavigateToReports,
      onProfileClick = onNavigateToProfile,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .testTag("oc_student_details_bottom_navigation"),
    )

    if (showDirectNoticeDialog && student != null) {
      CoordinatorAnnouncementDialog(
        targetStudentUserId = student.userId,
        targetStudentName = student.fullName,
        onSendAnnouncement = onSendNotice,
        onDismiss = { showDirectNoticeDialog = false },
      )
    }
  }
}

@Composable
private fun CoordinatorDetailsTabButton(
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
private fun CoordinatorStudentOverviewTab(
  student: StudentAccountItem?,
  recordsCount: Int,
  onAssignOrUpdatePlacement: (Long) -> Unit,
  onOpenAttendanceTab: () -> Unit,
) {
  val displayHours = student?.hoursText ?: stringResource(id = R.string.oc_student_details_hours)
  val displayFraction = student?.progressFraction ?: 0.05f
  val displaySummary = student?.progressSummary ?: stringResource(id = R.string.oc_student_details_summary)
  val displayEstablishment = student?.establishmentName ?: "Unassigned"
  val displayDepartment = student?.department ?: "Not assigned yet"
  val displaySupervisor = student?.supervisorName ?: "Unassigned"
  val displayPeriod = student?.trainingPeriod ?: "Not scheduled yet"
  val displayAttendanceTitle = student?.latestAttendanceTitle
    ?: stringResource(id = R.string.oc_student_details_attendance_title)
  val displayAttendanceStatus = student?.latestAttendanceStatus
    ?: stringResource(id = R.string.oc_student_details_attendance_status)

  // Training progress card
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 125.dp)
      .clip(RoundedCornerShape(20.dp))
      .background(DashboardProgressCardBg)
      .padding(horizontal = 18.dp, vertical = 14.dp)
      .testTag("oc_student_details_progress_card"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = stringResource(id = R.string.oc_student_details_progress_label),
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
      ),
      color = SupervisorCompanyLabel,
    )

    Text(
      text = displayHours,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 27.sp,
        lineHeight = 38.sp,
      ),
      color = PureWhite,
    )

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(6.dp)
        .clip(RoundedCornerShape(20.dp))
        .background(InternDetailsTrackBg)
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth(displayFraction.coerceIn(0.03f, 1f))
          .height(6.dp)
          .clip(RoundedCornerShape(3.dp))
          .background(InternDetailsTrackFill)
      )
    }

    Text(
      text = displaySummary,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 15.sp,
      ),
      color = InternDetailsProgressSummary,
    )
  }

  // Training assignment card
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 130.dp)
      .clip(RoundedCornerShape(20.dp))
      .background(PureWhite)
      .padding(horizontal = 18.dp, vertical = 14.dp)
      .testTag("oc_student_details_assignment_card"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = stringResource(id = R.string.oc_student_details_hte_heading),
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
      ),
      color = DashboardTextPrimary,
    )

    Text(
      text = displayEstablishment,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 24.sp,
      ),
      color = DashboardTextPrimary,
    )

    CoordinatorDetailsMetaRow(
      label = stringResource(id = R.string.oc_student_details_department_label),
      value = displayDepartment,
    )

    CoordinatorDetailsMetaRow(
      label = stringResource(id = R.string.oc_placements_supervisor_label),
      value = displaySupervisor,
    )

    CoordinatorDetailsMetaRow(
      label = stringResource(id = R.string.oc_student_details_period_label),
      value = displayPeriod,
    )

    if (student != null) {
      Text(
        text = stringResource(id = R.string.oc_student_details_update_placement_cta),
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.sp,
          lineHeight = 16.sp,
        ),
        color = OnboardingBrandBlue,
        modifier = Modifier
          .clip(RoundedCornerShape(6.dp))
          .clickable { onAssignOrUpdatePlacement(student.userId) }
          .padding(vertical = 4.dp)
          .testTag("oc_student_details_update_placement_link"),
      )
    }
  }

  // Latest attendance summary card — taps into Attendance tab
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 68.dp)
      .clip(RoundedCornerShape(20.dp))
      .background(DashboardSoftBlueSurface)
      .clickable(onClick = onOpenAttendanceTab)
      .padding(horizontal = 16.dp, vertical = 14.dp)
      .testTag("oc_student_details_attendance_card"),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Text(
      text = displayAttendanceTitle,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 18.sp,
      ),
      color = DashboardTextPrimary,
    )

    Text(
      text = displayAttendanceStatus,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
      ),
      color = OnboardingBodyGray,
    )

    val logNoun = if (recordsCount == 1) "record" else "records"
    Text(
      text = "View $recordsCount attendance $logNoun  ›",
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

@Composable
private fun CoordinatorStudentAttendanceTab(
  records: List<AttendanceRecordItem>,
) {
  if (records.isEmpty()) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(PureWhite)
        .padding(20.dp)
        .testTag("oc_student_details_attendance_empty"),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = stringResource(id = R.string.oc_student_details_no_attendance),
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
        .padding(horizontal = 16.dp, vertical = 14.dp)
        .testTag("oc_student_attendance_record_${record.id}"),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = AttendanceDateUtils.formatHistoryRowDate(record.dateKey),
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
        text = "${record.timeInDisplay} – ${record.timeOutDisplay} · ${record.durationDisplay} · " +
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
          )
        }
      }

      record.supervisorNote?.takeIf { it.isNotBlank() }?.let { supNote ->
        Text(
          text = "Supervisor note: $supNote",
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 16.sp,
          ),
          color = OnboardingBrandBlue,
        )
      }
    }
  }
}

@Composable
private fun CoordinatorStudentEvaluationTab(
  student: StudentAccountItem?,
  evaluation: InternEvaluationItem?,
) {
  val hasSubmittedSummaryOnly = evaluation == null && student?.evaluationCompleted == true && (student.evaluationScore > 0f)
  if (evaluation == null && !hasSubmittedSummaryOnly) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(PureWhite)
        .padding(20.dp)
        .testTag("oc_student_details_eval_empty_card"),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = stringResource(id = R.string.oc_student_details_no_evaluation_title),
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
        ),
        color = DashboardTextPrimary,
      )
      Text(
        text = stringResource(id = R.string.oc_student_details_no_evaluation_body),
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

  val isDraft = evaluation?.isDraft == true
  val fallbackScore = student?.evaluationScore ?: 4f
  val scoreSummary = evaluation?.scoreSummary ?: String.format(
    Locale.US,
    "%.1f / 5 · %s",
    fallbackScore,
    InternEvaluationItem.ratingDescriptor(fallbackScore.toInt().coerceIn(1, 5)),
  )

  // Summary dark card
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .background(DashboardProgressCardBg)
      .padding(18.dp)
      .testTag("oc_student_details_eval_summary_card"),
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
      text = "Evaluated by ${evaluation?.supervisorName ?: student?.supervisorName ?: "Site Supervisor"}",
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
      .padding(18.dp)
      .testTag("oc_student_details_eval_breakdown_card"),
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
    CoordinatorDetailsMetaRow(
      label = stringResource(id = R.string.ss_evaluate_skill_communication_label),
      value = evaluation?.communicationRating ?: "Strong",
    )
    CoordinatorDetailsMetaRow(
      label = stringResource(id = R.string.ss_evaluate_skill_technical_label),
      value = evaluation?.technicalRating ?: "Proficient",
    )
    CoordinatorDetailsMetaRow(
      label = stringResource(id = R.string.ss_evaluate_skill_professionalism_label),
      value = evaluation?.professionalismRating ?: "Consistent",
    )

    if (!evaluation?.feedback.isNullOrBlank()) {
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
        text = evaluation?.feedback.orEmpty(),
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
private fun CoordinatorDetailsMetaRow(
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
private fun CoordinatorStudentDetailsScreenPreview() {
  MyApplicationTheme {
    CoordinatorStudentDetailsScreen(
      student = null,
      onAssignOrUpdatePlacement = {},
      onNavigateToHome = {},
      onNavigateToAccounts = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
      onBackClick = {},
    )
  }
}
