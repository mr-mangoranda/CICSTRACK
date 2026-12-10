package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.AttendanceDateUtils
import com.example.data.AuthenticatedUser
import com.example.data.ProfileUpdateResult
import com.example.data.SupervisorInternItem
import com.example.data.SupervisorNotificationPrefs
import com.example.data.SupervisorOverviewUiState
import com.example.data.YearMonthKey
import com.example.ui.theme.DashboardBottomNavBorder
import com.example.ui.theme.DashboardCheckInGreen
import com.example.ui.theme.DashboardProgressCardBg
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.DashboardTextSecondary
import com.example.ui.theme.HistoryPresentBadgeBg
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.OnboardingBodyGray
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SignInErrorRed
import com.example.ui.theme.SignInInputBg
import com.example.ui.theme.SignInInputBorder
import com.example.ui.theme.SupervisorCompanyLabel
import java.util.Locale

/**
 * Picker modal for selecting a competency rating tier during intern evaluation.
 */
@Composable
fun CompetencyPickerDialog(
  competencyLabel: String,
  options: List<String>,
  selectedValue: String,
  onSelect: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("ss_competency_picker_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = competencyLabel.uppercase(),
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            lineHeight = 14.sp,
          ),
          color = OnboardingBrandBlue,
        )

        Text(
          text = stringResource(id = R.string.ss_evaluate_competency_dialog_title),
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            lineHeight = 24.sp,
          ),
          color = DashboardTextPrimary,
        )

        options.forEach { option ->
          val isSelected = option.equals(selectedValue, ignoreCase = true)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(if (isSelected) DashboardSoftBlueSurface else SignInInputBg)
              .border(
                width = 1.dp,
                color = if (isSelected) OnboardingBrandBlue else DashboardBottomNavBorder,
                shape = RoundedCornerShape(12.dp),
              )
              .clickable {
                onSelect(option)
                onDismiss()
              }
              .padding(horizontal = 14.dp, vertical = 12.dp)
              .testTag("ss_competency_option_${option.lowercase().replace(' ', '_')}"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = option,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 18.sp,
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

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(DashboardSoftBlueSurface)
            .clickable(onClick = onDismiss)
            .testTag("ss_competency_picker_close"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(id = R.string.attendance_verify_cancel),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
            ),
            color = OnboardingBrandBlue,
          )
        }
      }
    }
  }
}

/**
 * Month picker modal for Site Supervisor Team Reports.
 */
@Composable
fun SupervisorMonthPickerDialog(
  months: List<YearMonthKey>,
  selectedMonth: YearMonthKey,
  onSelectMonth: (YearMonthKey) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("ss_reports_month_picker_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = stringResource(id = R.string.ss_reports_choose_month_title),
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            lineHeight = 24.sp,
          ),
          color = DashboardTextPrimary,
        )

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 280.dp)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          months.forEach { month ->
            val isSelected = month.storageKey == selectedMonth.storageKey
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isSelected) DashboardSoftBlueSurface else SignInInputBg)
                .clickable {
                  onSelectMonth(month)
                  onDismiss()
                }
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("ss_reports_month_option_${month.storageKey}"),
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
                  text = "Active",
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

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(DashboardSoftBlueSurface)
            .clickable(onClick = onDismiss)
            .testTag("ss_reports_month_picker_close"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(id = R.string.ss_queue_filter_close),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
            ),
            color = OnboardingBrandBlue,
          )
        }
      }
    }
  }
}

/**
 * Intern scope picker modal for Site Supervisor Team Reports (All interns or a single intern).
 */
@Composable
fun SupervisorInternPickerDialog(
  interns: List<SupervisorInternItem>,
  selectedInternId: Long?,
  onSelectIntern: (Long?) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("ss_reports_intern_picker_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = stringResource(id = R.string.ss_reports_choose_intern_title),
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            lineHeight = 24.sp,
          ),
          color = DashboardTextPrimary,
        )

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 280.dp)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          // All interns option
          val allSelected = selectedInternId == null
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(if (allSelected) DashboardSoftBlueSurface else SignInInputBg)
              .clickable {
                onSelectIntern(null)
                onDismiss()
              }
              .padding(horizontal = 14.dp, vertical = 12.dp)
              .testTag("ss_reports_intern_option_all"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${stringResource(id = R.string.ss_reports_all_interns)} (${interns.size})",
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = if (allSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.sp,
              ),
              color = if (allSelected) OnboardingBrandBlue else DashboardTextPrimary,
            )
            if (allSelected) {
              Text(
                text = "Active",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 11.sp,
                ),
                color = OnboardingBrandBlue,
              )
            }
          }

          interns.forEach { intern ->
            val isSelected = selectedInternId == intern.userId
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isSelected) DashboardSoftBlueSurface else SignInInputBg)
                .clickable {
                  onSelectIntern(intern.userId)
                  onDismiss()
                }
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("ss_reports_intern_option_${intern.userId}"),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = intern.fullName,
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp,
                  ),
                  color = if (isSelected) OnboardingBrandBlue else DashboardTextPrimary,
                )
                Text(
                  text = "${intern.program} · ${intern.hoursText}",
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                  ),
                  color = OnboardingBodyGray,
                )
              }
              if (isSelected) {
                Text(
                  text = "Active",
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

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(DashboardSoftBlueSurface)
            .clickable(onClick = onDismiss)
            .testTag("ss_reports_intern_picker_close"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(id = R.string.ss_queue_filter_close),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
            ),
            color = OnboardingBrandBlue,
          )
        }
      }
    }
  }
}

/**
 * In-app printable Team Report preview modal with Copy text summary button.
 */
@Composable
fun SupervisorTeamReportPreviewDialog(
  currentUser: AuthenticatedUser?,
  overview: SupervisorOverviewUiState,
  selectedMonth: YearMonthKey,
  selectedInternId: Long?,
  onDismiss: () -> Unit,
) {
  val clipboardManager = LocalClipboardManager.current
  var copied by remember { mutableStateOf(false) }

  val scopedInterns = overview.scopedInterns(selectedInternId)
  val scopeTitle = if (selectedInternId == null) {
    "All interns (${scopedInterns.size})"
  } else {
    scopedInterns.firstOrNull()?.fullName ?: "Selected intern"
  }
  val weeklyBuckets = overview.weeklyBucketsForMonthAndIntern(selectedMonth, selectedInternId)
  val totalMinutes = overview.loggedMinutesForMonthAndIntern(selectedMonth, selectedInternId)
  val approvedMinutes = overview.approvedMinutesForMonthAndIntern(selectedMonth, selectedInternId)
  val avgAttendance = overview.averageAttendanceRate(selectedInternId)
  val avgEval = overview.averageEvaluationScore(selectedInternId)
  val (evalDone, evalTotal) = overview.evaluationsCompletedRatio(selectedInternId)

  val plainTextSummary = remember(selectedMonth, selectedInternId, scopedInterns, totalMinutes, approvedMinutes) {
    buildString {
      appendLine("CICSTrack — Site Supervisor OJT Team Report")
      appendLine("============================================")
      appendLine("Establishment: ${overview.establishmentName}")
      appendLine("Address: ${overview.establishmentAddress}")
      appendLine("Site Supervisor: ${currentUser?.fullName ?: "Site Supervisor"}")
      appendLine("Period: ${selectedMonth.displayLabel()}")
      appendLine("Scope: $scopeTitle")
      appendLine()
      appendLine("Summary Metrics")
      appendLine("- Logged hours (month): ${AttendanceDateUtils.formatDuration(totalMinutes)}")
      appendLine("- Approved hours (month): ${AttendanceDateUtils.formatDuration(approvedMinutes)}")
      appendLine("- Average attendance rate: $avgAttendance%")
      appendLine(
        "- Average evaluation: " +
          (avgEval?.let { String.format(Locale.US, "%.1f / 5.0", it) } ?: "No ratings yet")
      )
      appendLine("- Evaluations completed: $evalDone / $evalTotal")
      appendLine()
      appendLine("Weekly Breakdown (${selectedMonth.displayLabel()})")
      weeklyBuckets.forEach { bucket ->
        appendLine("- ${bucket.label}: ${bucket.hoursDisplay}")
      }
      if (scopedInterns.isNotEmpty()) {
        appendLine()
        appendLine("Intern Progress Breakdown")
        scopedInterns.forEach { intern ->
          appendLine(
            "- ${intern.fullName} (${intern.studentId}): ${intern.hoursText} (${intern.progressPercent}%) | " +
              "Attendance: ${intern.attendanceRate}% | ${intern.evaluationStatusLabel}"
          )
        }
      }
    }.trim()
  }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("ss_reports_preview_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "CICSTRACK · TEAM OJT REPORT",
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 10.sp,
              lineHeight = 14.sp,
            ),
            color = OnboardingBrandBlue,
          )
          Text(
            text = stringResource(id = R.string.ss_reports_preview_dialog_title),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 18.sp,
              lineHeight = 24.sp,
            ),
            color = DashboardTextPrimary,
          )
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 360.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SignInInputBg)
            .border(1.dp, DashboardBottomNavBorder, RoundedCornerShape(14.dp))
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          // Printable header block
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(DashboardProgressCardBg)
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = overview.establishmentName.uppercase(),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
              ),
              color = SupervisorCompanyLabel,
            )
            Text(
              text = "${selectedMonth.displayLabel()} · $scopeTitle",
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
              ),
              color = PureWhite,
            )
            Text(
              text = "Supervisor: ${currentUser?.fullName ?: "Site Supervisor"}",
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
              ),
              color = SupervisorCompanyLabel,
            )
          }

          SupervisorDialogMetricRow("Logged hours", AttendanceDateUtils.formatDuration(totalMinutes))
          SupervisorDialogMetricRow("Approved hours", AttendanceDateUtils.formatDuration(approvedMinutes))
          SupervisorDialogMetricRow("Attendance rate", "$avgAttendance%")
          SupervisorDialogMetricRow(
            "Average evaluation",
            avgEval?.let { String.format(Locale.US, "%.1f / 5.0", it) } ?: "Not rated",
          )
          SupervisorDialogMetricRow("Evaluations completed", "$evalDone / $evalTotal")

          Text(
            text = "Weekly Hours",
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
            ),
            color = DashboardTextPrimary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            weeklyBuckets.forEach { bucket ->
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = bucket.hoursDisplay,
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                  ),
                  color = OnboardingBrandBlue,
                )
                Text(
                  text = bucket.label.replace("Week ", "W"),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                  ),
                  color = OnboardingBodyGray,
                )
              }
            }
          }

          if (scopedInterns.isNotEmpty()) {
            Text(
              text = "Intern Summary",
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
              ),
              color = DashboardTextPrimary,
            )
            scopedInterns.forEach { intern ->
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(10.dp))
                  .background(PureWhite)
                  .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = intern.fullName,
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 12.sp,
                    ),
                    color = DashboardTextPrimary,
                  )
                  Text(
                    text = intern.hoursText,
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 11.sp,
                    ),
                    color = OnboardingBrandBlue,
                  )
                }
                Text(
                  text = "${intern.program} · ${intern.attendanceRate}% attendance · ${intern.evaluationStatusLabel}",
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                  ),
                  color = DashboardTextSecondary,
                )
              }
            }
          }
        }

        if (copied) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(HistoryPresentBadgeBg)
              .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.ss_reports_preview_copied),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
              ),
              color = DashboardCheckInGreen,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(DashboardSoftBlueSurface)
              .clickable(onClick = onDismiss)
              .testTag("ss_reports_preview_close_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.ss_reports_preview_close),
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
              .weight(1f)
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(OnboardingBrandBlue)
              .clickable {
                clipboardManager.setText(AnnotatedString(plainTextSummary))
                copied = true
              }
              .testTag("ss_reports_preview_copy_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.ss_reports_preview_copy_cta),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
              ),
              color = PureWhite,
            )
          }
        }
      }
    }
  }
}

/**
 * Dialog allowing a Site Supervisor to update their display name, position, and department.
 */
@Composable
fun EditSupervisorProfileDialog(
  currentUser: AuthenticatedUser,
  onSaveProfile: (
    fullName: String,
    position: String,
    department: String,
    onResult: (ProfileUpdateResult) -> Unit,
  ) -> Unit,
  onSuccessMessage: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var fullName by rememberSaveable(currentUser.userId) { mutableStateOf(currentUser.fullName) }
  var position by rememberSaveable(currentUser.userId) { mutableStateOf(currentUser.position.orEmpty()) }
  var department by rememberSaveable(currentUser.userId) { mutableStateOf(currentUser.department.orEmpty()) }
  var isSaving by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  Dialog(onDismissRequest = { if (!isSaving) onDismiss() }) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("ss_edit_profile_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(id = R.string.ss_profile_edit_dialog_title),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 19.sp,
              lineHeight = 25.sp,
            ),
            color = DashboardTextPrimary,
          )
          Text(
            text = stringResource(id = R.string.ss_profile_edit_dialog_subtitle),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 12.sp,
              lineHeight = 17.sp,
            ),
            color = DashboardTextSecondary,
          )
        }

        val fieldColors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = SignInInputBg,
          unfocusedContainerColor = SignInInputBg,
          focusedBorderColor = OnboardingBrandBlue,
          unfocusedBorderColor = SignInInputBorder,
          focusedTextColor = DashboardTextPrimary,
          unfocusedTextColor = DashboardTextPrimary,
        )

        OutlinedTextField(
          value = fullName,
          onValueChange = {
            fullName = it
            errorText = null
          },
          label = { Text(stringResource(id = R.string.ss_profile_edit_name_label)) },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = fieldColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("ss_edit_profile_name_input"),
        )

        OutlinedTextField(
          value = position,
          onValueChange = {
            position = it
            errorText = null
          },
          label = { Text(stringResource(id = R.string.ss_profile_edit_position_label)) },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = fieldColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("ss_edit_profile_position_input"),
        )

        OutlinedTextField(
          value = department,
          onValueChange = {
            department = it
            errorText = null
          },
          label = { Text(stringResource(id = R.string.ss_profile_edit_department_label)) },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = fieldColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("ss_edit_profile_department_input"),
        )

        errorText?.let { err ->
          Text(
            text = err,
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 12.sp,
            ),
            color = SignInErrorRed,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(DashboardSoftBlueSurface)
              .clickable(enabled = !isSaving, onClick = onDismiss)
              .testTag("ss_edit_profile_cancel_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.attendance_verify_cancel),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
              ),
              color = OnboardingBrandBlue,
            )
          }

          Box(
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(OnboardingBrandBlue)
              .clickable(enabled = !isSaving) {
                isSaving = true
                errorText = null
                onSaveProfile(fullName, position, department) { result ->
                  isSaving = false
                  when (result) {
                    is ProfileUpdateResult.Success -> {
                      onSuccessMessage(result.message)
                      onDismiss()
                    }
                    is ProfileUpdateResult.Error -> {
                      errorText = result.message
                    }
                  }
                }
              }
              .testTag("ss_edit_profile_save_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.ss_profile_edit_save),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
              ),
              color = PureWhite,
            )
          }
        }
      }
    }
  }
}

/**
 * Persistent notification preference toggles modal for Site Supervisors.
 */
@Composable
fun SupervisorNotificationPrefsDialog(
  prefs: SupervisorNotificationPrefs,
  onUpdatePrefs: (
    pendingAttendance: Boolean,
    evaluationReminders: Boolean,
    coordinatorUpdates: Boolean,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  var pendingAttendance by remember(prefs) { mutableStateOf(prefs.pendingAttendance) }
  var evalReminders by remember(prefs) { mutableStateOf(prefs.evaluationReminders) }
  var coordinatorUpdates by remember(prefs) { mutableStateOf(prefs.coordinatorUpdates) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("ss_notif_prefs_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(id = R.string.ss_profile_notif_dialog_title),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 19.sp,
              lineHeight = 25.sp,
            ),
            color = DashboardTextPrimary,
          )
          Text(
            text = stringResource(id = R.string.ss_profile_notif_dialog_subtitle),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 12.sp,
              lineHeight = 17.sp,
            ),
            color = DashboardTextSecondary,
          )
        }

        SupervisorToggleRow(
          title = stringResource(id = R.string.ss_profile_notif_pending_title),
          description = stringResource(id = R.string.ss_profile_notif_pending_desc),
          checked = pendingAttendance,
          onCheckedChange = { checked ->
            pendingAttendance = checked
            onUpdatePrefs(pendingAttendance, evalReminders, coordinatorUpdates)
          },
          testTag = "ss_notif_toggle_pending",
        )

        SupervisorToggleRow(
          title = stringResource(id = R.string.ss_profile_notif_eval_title),
          description = stringResource(id = R.string.ss_profile_notif_eval_desc),
          checked = evalReminders,
          onCheckedChange = { checked ->
            evalReminders = checked
            onUpdatePrefs(pendingAttendance, evalReminders, coordinatorUpdates)
          },
          testTag = "ss_notif_toggle_evals",
        )

        SupervisorToggleRow(
          title = stringResource(id = R.string.ss_profile_notif_coord_title),
          description = stringResource(id = R.string.ss_profile_notif_coord_desc),
          checked = coordinatorUpdates,
          onCheckedChange = { checked ->
            coordinatorUpdates = checked
            onUpdatePrefs(pendingAttendance, evalReminders, coordinatorUpdates)
          },
          testTag = "ss_notif_toggle_coordinator",
        )

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(OnboardingBrandBlue)
            .clickable(onClick = onDismiss)
            .testTag("ss_notif_prefs_done_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(id = R.string.ss_profile_notif_done),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
            ),
            color = PureWhite,
          )
        }
      }
    }
  }
}

@Composable
private fun SupervisorToggleRow(
  title: String,
  description: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(SignInInputBg)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = title,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.sp,
          lineHeight = 18.sp,
        ),
        color = DashboardTextPrimary,
      )
      Text(
        text = description,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 11.sp,
          lineHeight = 15.sp,
        ),
        color = DashboardTextSecondary,
      )
    }

    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(
        checkedThumbColor = PureWhite,
        checkedTrackColor = OnboardingBrandBlue,
      ),
      modifier = Modifier.testTag(testTag),
    )
  }
}

/**
 * Site Supervisor help and workflow guide dialog.
 */
@Composable
fun SupervisorHelpSupportDialog(
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("ss_help_support_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(id = R.string.ss_profile_help_dialog_title),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 19.sp,
            ),
            color = DashboardTextPrimary,
          )
          Text(
            text = stringResource(id = R.string.ss_profile_help_dialog_subtitle),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 12.sp,
              lineHeight = 17.sp,
            ),
            color = DashboardTextSecondary,
          )
        }

        SupervisorGuideItem(
          title = "1. Approving & adjusting shift hours",
          body = "Open Attendance to review pending shifts. Check each intern’s GPS verification and daily task log, adjust credited hours (1–12h) if needed, and tap Approve or Request correction.",
        )
        SupervisorGuideItem(
          title = "2. Drafting & submitting evaluations",
          body = "Open any intern from My interns to view their Attendance and Evaluations tabs. Save a local draft while preparing feedback, or submit to immediately publish the score and notify the student.",
        )
        SupervisorGuideItem(
          title = "3. Exporting team reports",
          body = "Use Team reports to filter by month or individual intern, review weekly hours, and preview or copy a formatted team report summary for CICS documentation.",
        )

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(OnboardingBrandBlue)
            .clickable(onClick = onDismiss)
            .testTag("ss_help_support_close_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(id = R.string.dialog_help_support_close),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
            ),
            color = PureWhite,
          )
        }
      }
    }
  }
}

@Composable
private fun SupervisorGuideItem(
  title: String,
  body: String,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(SignInInputBg)
      .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Text(
      text = title,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
      ),
      color = DashboardTextPrimary,
    )
    Text(
      text = body,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
      ),
      color = DashboardTextSecondary,
    )
  }
}

/**
 * Contact OJT Coordinator dialog showing live Coordinator details with one-tap Copy email.
 */
@Composable
fun ContactCoordinatorDialog(
  coordinatorName: String,
  coordinatorEmail: String,
  establishmentName: String,
  onDismiss: () -> Unit,
) {
  val clipboardManager = LocalClipboardManager.current
  var copied by remember { mutableStateOf(false) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("ss_contact_coordinator_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "OJT COORDINATOR",
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 10.sp,
            ),
            color = OnboardingBrandBlue,
          )
          Text(
            text = stringResource(id = R.string.ss_profile_coordinator_dialog_title),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 19.sp,
            ),
            color = DashboardTextPrimary,
          )
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SignInInputBg)
            .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SupervisorDialogMetricRow("Coordinator", coordinatorName)
          SupervisorDialogMetricRow("Office", "CICS · MSU Main Campus")
          SupervisorDialogMetricRow("Email", coordinatorEmail)
          SupervisorDialogMetricRow("Partner HTE", establishmentName)
        }

        if (copied) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(HistoryPresentBadgeBg)
              .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.ss_profile_coordinator_email_copied),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
              ),
              color = DashboardCheckInGreen,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(DashboardSoftBlueSurface)
              .clickable(onClick = onDismiss)
              .testTag("ss_contact_coordinator_close_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.dialog_account_info_close),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
              ),
              color = OnboardingBrandBlue,
            )
          }

          Box(
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(OnboardingBrandBlue)
              .clickable {
                clipboardManager.setText(AnnotatedString(coordinatorEmail))
                copied = true
              }
              .testTag("ss_contact_coordinator_copy_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.ss_profile_coordinator_copy_email),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
              ),
              color = PureWhite,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SupervisorDialogMetricRow(
  label: String,
  value: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
      ),
      color = OnboardingBodyGray,
    )
    Text(
      text = value,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
      ),
      color = DashboardTextPrimary,
    )
  }
}
