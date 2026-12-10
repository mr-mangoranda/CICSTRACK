package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import com.example.data.AttendanceRecordItem
import com.example.data.AuthenticatedUser
import com.example.data.ProfileUpdateResult
import com.example.data.StudentAttendanceUiState
import com.example.data.TaskLogUpdateResult
import com.example.data.YearMonthKey
import com.example.data.local.AttendanceStatuses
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

/**
 * Dialog for adding or editing a student's daily task/accomplishment log on an attendance record.
 */
@Composable
fun DailyTaskLogDialog(
  record: AttendanceRecordItem,
  onSaveTaskLog: (recordId: Long, taskLog: String, onResult: (TaskLogUpdateResult) -> Unit) -> Unit,
  onSuccessMessage: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var taskText by rememberSaveable(record.id) { mutableStateOf(record.taskLog.orEmpty()) }
  var isSaving by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  Dialog(onDismissRequest = { if (!isSaving) onDismiss() }) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("daily_task_log_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = AttendanceDateUtils.formatFullDate(record.dateKey).uppercase(),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 10.sp,
              lineHeight = 14.sp,
            ),
            color = OnboardingBrandBlue,
          )
          Text(
            text = stringResource(id = R.string.attendance_task_log_dialog_title),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 19.sp,
              lineHeight = 25.sp,
            ),
            color = DashboardTextPrimary,
          )
          Text(
            text = stringResource(id = R.string.attendance_task_log_dialog_subtitle),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 12.sp,
              lineHeight = 17.sp,
            ),
            color = DashboardTextSecondary,
          )
        }

        OutlinedTextField(
          value = taskText,
          onValueChange = {
            taskText = it
            errorText = null
          },
          placeholder = {
            Text(
              text = stringResource(id = R.string.attendance_task_log_placeholder),
              style = TextStyle(fontFamily = InterFontFamily, fontSize = 12.sp),
              color = DashboardTextSecondary,
            )
          },
          minLines = 3,
          maxLines = 5,
          shape = RoundedCornerShape(12.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = SignInInputBg,
            unfocusedContainerColor = SignInInputBg,
            focusedBorderColor = OnboardingBrandBlue,
            unfocusedBorderColor = SignInInputBorder,
            focusedTextColor = DashboardTextPrimary,
            unfocusedTextColor = DashboardTextPrimary,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_task_log_input"),
        )

        errorText?.let { err ->
          Text(
            text = err,
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 12.sp,
              lineHeight = 16.sp,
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
              .testTag("daily_task_log_cancel_button"),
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
                onSaveTaskLog(record.id, taskText) { result ->
                  isSaving = false
                  when (result) {
                    is TaskLogUpdateResult.Success -> {
                      onSuccessMessage(result.message)
                      onDismiss()
                    }
                    is TaskLogUpdateResult.Error -> {
                      errorText = result.message
                    }
                  }
                }
              }
              .testTag("daily_task_log_save_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.attendance_task_log_save),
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
 * Displays live Site Supervisor profile and contact information from Room.
 */
@Composable
fun SupervisorProfileDialog(
  attendanceState: StudentAttendanceUiState,
  onDismiss: () -> Unit,
) {
  val clipboardManager = LocalClipboardManager.current
  var copied by remember { mutableStateOf(false) }

  val supervisorName = attendanceState.supervisorName ?: "Not assigned yet"
  val supervisorEmail = attendanceState.supervisorEmail
  val position = attendanceState.supervisorPosition ?: "Site Supervisor"
  val department = attendanceState.supervisorDepartment ?: attendanceState.department ?: "IT & Development"
  val establishmentName = attendanceState.establishmentName ?: "Not assigned"
  val establishmentAddress = attendanceState.establishmentAddress ?: "Iligan City"

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("supervisor_profile_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(id = R.string.hte_site_supervisor_label).uppercase(),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 10.sp,
              lineHeight = 14.sp,
            ),
            color = OnboardingBrandBlue,
          )
          Text(
            text = supervisorName,
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp,
              lineHeight = 26.sp,
            ),
            color = DashboardTextPrimary,
          )
          Text(
            text = "$position · $department",
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 12.sp,
              lineHeight = 17.sp,
            ),
            color = DashboardTextSecondary,
          )
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(DashboardSoftBlueSurface)
            .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          StudentDialogInfoRow(label = "Establishment", value = establishmentName)
          StudentDialogInfoRow(label = "Office address", value = establishmentAddress)
          StudentDialogInfoRow(
            label = "Email",
            value = supervisorEmail ?: "Contact OJT Coordinator",
          )
          attendanceState.placementScheduleDisplay?.let { schedule ->
            StudentDialogInfoRow(label = "OJT schedule", value = schedule)
          }
        }

        if (!supervisorEmail.isNullOrBlank()) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(DashboardSoftBlueSurface)
              .clickable {
                clipboardManager.setText(AnnotatedString(supervisorEmail))
                copied = true
              }
              .testTag("supervisor_profile_copy_email_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(
                id = if (copied) R.string.hte_supervisor_email_copied else R.string.hte_supervisor_copy_email
              ),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
              ),
              color = OnboardingBrandBlue,
            )
          }
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(OnboardingBrandBlue)
            .clickable(onClick = onDismiss)
            .testTag("supervisor_profile_close_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(id = R.string.dialog_account_info_close),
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

/**
 * Formal in-app printable Daily Time Record (DTR) & Monthly OJT Report preview modal.
 */
@Composable
fun PrintableReportPreviewDialog(
  currentUser: AuthenticatedUser?,
  attendanceState: StudentAttendanceUiState,
  monthKey: YearMonthKey,
  focusDetailedLog: Boolean,
  onDismiss: () -> Unit,
) {
  val clipboardManager = LocalClipboardManager.current
  val scrollState = rememberScrollState()
  var copied by remember { mutableStateOf(false) }

  val monthLabel = monthKey.displayLabel()
  val monthRecords = attendanceState.recordsForMonth(monthKey)
  val loggedMinutes = attendanceState.loggedMinutesForMonth(monthKey)
  val approvedMinutes = attendanceState.approvedMinutesForMonth(monthKey)
  val weeklyBuckets = attendanceState.weeklyBucketsForMonth(monthKey)
  val studentName = currentUser?.fullName ?: "Juan Dela Cruz"
  val studentId = currentUser?.studentId ?: "202435917"
  val program = attendanceState.program
  val establishment = attendanceState.establishmentName ?: "Unassigned"
  val supervisor = attendanceState.supervisorName ?: "Pending assignment"

  val plainTextSummary = remember(monthKey, monthRecords, studentName, establishment, attendanceState.completedHours) {
    buildString {
      appendLine("CICSTrack — Official OJT Daily Time Record Preview")
      appendLine("Month: $monthLabel")
      appendLine("Student: $studentName ($studentId)")
      appendLine("Program: $program · Section ${attendanceState.section}")
      appendLine("Host Training Establishment: $establishment")
      appendLine("Site Supervisor: $supervisor")
      appendLine("Monthly Logged: ${AttendanceDateUtils.formatDuration(loggedMinutes)} (Approved: ${AttendanceDateUtils.formatDuration(approvedMinutes)})")
      appendLine("Overall OJT Progress: ${attendanceState.completedHours} / ${attendanceState.requiredHours} hours (${attendanceState.progressPercent}%)")
      appendLine()
      appendLine("Daily Records:")
      if (monthRecords.isEmpty()) {
        appendLine("- No attendance logs recorded for $monthLabel.")
      } else {
        monthRecords.forEach { rec ->
          val statusLabel = when (rec.status) {
            AttendanceStatuses.PRESENT -> "Verified"
            AttendanceStatuses.PENDING -> "Pending"
            AttendanceStatuses.CHECKED_IN -> "Checked in"
            AttendanceStatuses.REJECTED -> "Returned"
            else -> "Absent"
          }
          appendLine("- ${AttendanceDateUtils.formatHistoryRowDate(rec.dateKey)} | ${rec.timeInDisplay} – ${rec.timeOutDisplay} | ${rec.durationDisplay} | $statusLabel")
          rec.taskLog?.takeIf { it.isNotBlank() }?.let { task ->
            appendLine("  Tasks: $task")
          }
        }
      }
    }
  }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("printable_report_preview_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Formal navy document header
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DashboardProgressCardBg)
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = if (focusDetailedLog) {
              "DAILY TIME RECORD · ${monthLabel.uppercase()}"
            } else {
              "MONTHLY OJT SUMMARY · ${monthLabel.uppercase()}"
            },
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 10.sp,
              lineHeight = 14.sp,
            ),
            color = SupervisorCompanyLabel,
          )
          Text(
            text = studentName,
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 18.sp,
              lineHeight = 24.sp,
            ),
            color = PureWhite,
          )
          Text(
            text = "$program · ID $studentId",
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 11.sp,
              lineHeight = 16.sp,
            ),
            color = SupervisorCompanyLabel,
          )
        }

        // Scrollable printable document body
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 360.dp)
            .verticalScroll(scrollState),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .border(1.dp, DashboardBottomNavBorder, RoundedCornerShape(14.dp))
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            StudentDialogInfoRow(label = "Establishment", value = establishment)
            StudentDialogInfoRow(label = "Site Supervisor", value = supervisor)
            StudentDialogInfoRow(
              label = "Month total",
              value = AttendanceDateUtils.formatDuration(loggedMinutes),
            )
            StudentDialogInfoRow(
              label = "Verified this month",
              value = AttendanceDateUtils.formatDuration(approvedMinutes),
            )
            StudentDialogInfoRow(
              label = "Cumulative OJT",
              value = "${attendanceState.completedHours} / ${attendanceState.requiredHours} hrs (${attendanceState.progressPercent}%)",
            )
          }

          // Weekly breakdown mini-grid
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(DashboardSoftBlueSurface)
              .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            weeklyBuckets.forEach { bucket ->
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = bucket.label,
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                  ),
                  color = DashboardTextSecondary,
                )
                Text(
                  text = bucket.hoursDisplay,
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                  ),
                  color = OnboardingBrandBlue,
                )
              }
            }
          }

          Text(
            text = "Daily attendance & accomplishment log (${monthRecords.size})",
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 12.sp,
              lineHeight = 17.sp,
            ),
            color = DashboardTextPrimary,
          )

          if (monthRecords.isEmpty()) {
            Text(
              text = stringResource(id = R.string.reports_no_records_month),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 17.sp,
              ),
              color = DashboardTextSecondary,
            )
          } else {
            monthRecords.forEach { rec ->
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(SignInInputBg)
                  .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = AttendanceDateUtils.formatHistoryRowDate(rec.dateKey),
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 11.sp,
                    ),
                    color = DashboardTextPrimary,
                  )
                  Text(
                    text = if (rec.creditedMinutes > 0) rec.durationDisplay else rec.status,
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 11.sp,
                    ),
                    color = if (rec.status == AttendanceStatuses.PRESENT) {
                      DashboardCheckInGreen
                    } else {
                      OnboardingBrandBlue
                    },
                  )
                }
                Text(
                  text = "In: ${rec.timeInDisplay} · Out: ${rec.timeOutDisplay}",
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 10.sp,
                  ),
                  color = DashboardTextSecondary,
                )
                rec.taskLog?.takeIf { it.isNotBlank() }?.let { task ->
                  Text(
                    text = "Tasks: $task",
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.Normal,
                      fontSize = 10.sp,
                      lineHeight = 14.sp,
                    ),
                    color = DashboardTextPrimary,
                  )
                }
              }
            }
          }
        }

        // Copy summary & close buttons
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (copied) HistoryPresentBadgeBg else DashboardSoftBlueSurface)
            .clickable {
              clipboardManager.setText(AnnotatedString(plainTextSummary))
              copied = true
            }
            .testTag("printable_report_copy_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(
              id = if (copied) R.string.reports_preview_copied else R.string.reports_preview_copy_cta
            ),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
            ),
            color = if (copied) DashboardCheckInGreen else OnboardingBrandBlue,
          )
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(OnboardingBrandBlue)
            .clickable(onClick = onDismiss)
            .testTag("printable_report_close_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(id = R.string.reports_preview_close),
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

/**
 * Self-service student profile editor: updates display name and contact phone only,
 * keeping academic fields (Student ID, email, program, section) coordinator-managed.
 */
@Composable
fun EditStudentProfileDialog(
  currentUser: AuthenticatedUser,
  onSaveProfile: (
    fullName: String,
    contactPhone: String,
    onResult: (ProfileUpdateResult) -> Unit,
  ) -> Unit,
  onSuccessMessage: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var fullName by rememberSaveable(currentUser.userId) { mutableStateOf(currentUser.fullName) }
  var contactPhone by rememberSaveable(currentUser.userId) { mutableStateOf(currentUser.contactPhone) }
  var isSaving by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  Dialog(onDismissRequest = { if (!isSaving) onDismiss() }) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("edit_student_profile_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(id = R.string.dialog_edit_profile_title),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 19.sp,
              lineHeight = 25.sp,
            ),
            color = DashboardTextPrimary,
          )
          Text(
            text = stringResource(id = R.string.dialog_edit_profile_subtitle),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 12.sp,
              lineHeight = 17.sp,
            ),
            color = OnboardingBodyGray,
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(id = R.string.dialog_edit_profile_name_label),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 12.sp,
            ),
            color = DashboardTextPrimary,
          )
          OutlinedTextField(
            value = fullName,
            onValueChange = {
              fullName = it
              errorText = null
            },
            placeholder = {
              Text(
                text = stringResource(id = R.string.dialog_edit_profile_name_placeholder),
                style = TextStyle(fontFamily = InterFontFamily, fontSize = 12.sp),
                color = DashboardTextSecondary,
              )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = SignInInputBg,
              unfocusedContainerColor = SignInInputBg,
              focusedBorderColor = OnboardingBrandBlue,
              unfocusedBorderColor = SignInInputBorder,
              focusedTextColor = DashboardTextPrimary,
              unfocusedTextColor = DashboardTextPrimary,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("edit_profile_name_input"),
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(id = R.string.dialog_edit_profile_phone_label),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 12.sp,
            ),
            color = DashboardTextPrimary,
          )
          OutlinedTextField(
            value = contactPhone,
            onValueChange = {
              contactPhone = it
              errorText = null
            },
            placeholder = {
              Text(
                text = stringResource(id = R.string.dialog_edit_profile_phone_placeholder),
                style = TextStyle(fontFamily = InterFontFamily, fontSize = 12.sp),
                color = DashboardTextSecondary,
              )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = SignInInputBg,
              unfocusedContainerColor = SignInInputBg,
              focusedBorderColor = OnboardingBrandBlue,
              unfocusedBorderColor = SignInInputBorder,
              focusedTextColor = DashboardTextPrimary,
              unfocusedTextColor = DashboardTextPrimary,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("edit_profile_phone_input"),
          )
        }

        // Read-only academic summary box
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DashboardSoftBlueSurface)
            .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          StudentDialogInfoRow(label = "Student ID", value = currentUser.studentId ?: "N/A")
          StudentDialogInfoRow(label = "Email", value = currentUser.email)
          StudentDialogInfoRow(
            label = "Program",
            value = "${currentUser.program ?: "BS Information Technology"} · ${currentUser.section ?: "4A"}",
          )
        }

        errorText?.let { err ->
          Text(
            text = err,
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 12.sp,
              lineHeight = 16.sp,
            ),
            color = SignInErrorRed,
            modifier = Modifier.testTag("edit_profile_error_text"),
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
              .testTag("edit_profile_cancel_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.dialog_change_password_cancel),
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
                onSaveProfile(fullName, contactPhone) { result ->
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
              .testTag("edit_profile_save_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.dialog_edit_profile_save),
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
 * Help & OJT guidelines dialog replacing the unfinished placeholder on Student Profile & Settings.
 */
@Composable
fun StudentHelpSupportDialog(
  attendanceState: StudentAttendanceUiState,
  onDismiss: () -> Unit,
) {
  val scrollState = rememberScrollState()

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("student_help_support_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(id = R.string.dialog_help_support_title),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 19.sp,
              lineHeight = 25.sp,
            ),
            color = DashboardTextPrimary,
          )
          Text(
            text = stringResource(id = R.string.dialog_help_support_subtitle),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 12.sp,
              lineHeight = 17.sp,
            ),
            color = OnboardingBodyGray,
          )
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 320.dp)
            .verticalScroll(scrollState),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HelpGuideItem(
            title = "1. Daily Time In & Time Out",
            body = "Record Time In when your OJT shift starts and Time Out before leaving. If GPS signal is unavailable, CICSTrack falls back to on-device verification for your supervisor to confirm.",
          )
          HelpGuideItem(
            title = "2. Supervisor Approval & Corrections",
            body = "Submitted shifts stay Pending until your Site Supervisor approves and credits your hours. If a log is Returned, check the supervisor note on Attendance and tap Re-submit.",
          )
          HelpGuideItem(
            title = "3. Daily Task / Accomplishment Log",
            body = "Add a short summary of your daily tasks when clocking out or anytime from Attendance. Your logs automatically appear in Detailed Records and Printable DTR Previews.",
          )

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(DashboardSoftBlueSurface)
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "DIRECT CONTACTS",
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
              ),
              color = OnboardingBrandBlue,
            )
            StudentDialogInfoRow(
              label = "OJT Coordinator",
              value = attendanceState.coordinatorName,
            )
            StudentDialogInfoRow(
              label = "Coordinator email",
              value = attendanceState.coordinatorEmail,
            )
            attendanceState.supervisorName?.let { supName ->
              StudentDialogInfoRow(label = "Site Supervisor", value = supName)
            }
            attendanceState.supervisorEmail?.let { supEmail ->
              StudentDialogInfoRow(label = "Supervisor email", value = supEmail)
            }
          }
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(OnboardingBrandBlue)
            .clickable(onClick = onDismiss)
            .testTag("help_support_close_button"),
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
private fun HelpGuideItem(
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
        fontSize = 12.sp,
        lineHeight = 17.sp,
      ),
      color = DashboardTextPrimary,
    )
    Text(
      text = body,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 16.sp,
      ),
      color = DashboardTextSecondary,
    )
  }
}

@Composable
private fun StudentDialogInfoRow(
  label: String,
  value: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 19.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 16.sp,
      ),
      color = OnboardingBodyGray,
    )
    Spacer(modifier = Modifier.width(10.dp))
    Text(
      text = value,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        textAlign = TextAlign.End,
      ),
      color = DashboardTextPrimary,
      modifier = Modifier.weight(1f),
    )
  }
}
