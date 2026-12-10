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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.AuthenticatedUser
import com.example.data.IssuedCredentials
import com.example.data.PasswordChangeResult
import com.example.data.StudentAccountItem
import com.example.data.SupervisorAccountItem
import com.example.data.local.AccountStatuses
import com.example.data.local.UserRoles
import com.example.ui.theme.DashboardProgressCardBg
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.OnboardingBodyGray
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SignInErrorRed
import com.example.ui.theme.SignInInputBg
import com.example.ui.theme.SignInInputBorder
import com.example.ui.theme.SupervisorCompanyLabel
import com.example.ui.theme.SupervisorLogoutBg
import com.example.ui.theme.SupervisorLogoutText

/**
 * Displays newly generated or reset temporary credentials with one-tap copy.
 */
@Composable
fun IssuedCredentialsDialog(
  credentials: IssuedCredentials,
  onDismiss: () -> Unit,
) {
  val clipboardManager = LocalClipboardManager.current
  var copied by remember { mutableStateOf(false) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("issued_credentials_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = credentials.roleLabel.uppercase(),
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            lineHeight = 14.sp,
          ),
          color = OnboardingBrandBlue,
        )

        Text(
          text = stringResource(
            id = if (credentials.isPasswordReset) {
              R.string.dialog_credentials_reset_title
            } else {
              R.string.dialog_credentials_created_title
            }
          ),
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 26.sp,
          ),
          color = DashboardTextPrimary,
        )

        Text(
          text = "${credentials.fullName} · ${stringResource(id = R.string.dialog_credentials_subtitle)}",
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 17.sp,
          ),
          color = OnboardingBodyGray,
        )

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DashboardProgressCardBg)
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = stringResource(id = R.string.dialog_credentials_login_label),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 14.sp,
              ),
              color = SupervisorCompanyLabel,
            )
            Text(
              text = credentials.loginIdentifier,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                lineHeight = 20.sp,
              ),
              color = PureWhite,
              modifier = Modifier.testTag("issued_credentials_identifier"),
            )
            if (!credentials.loginIdentifier.equals(credentials.email, ignoreCase = true)) {
              Text(
                text = credentials.email,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 11.sp,
                  lineHeight = 15.sp,
                ),
                color = SupervisorCompanyLabel,
              )
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = stringResource(id = R.string.dialog_credentials_password_label),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 14.sp,
              ),
              color = SupervisorCompanyLabel,
            )
            Text(
              text = credentials.temporaryPassword,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                letterSpacing = 1.sp,
              ),
              color = PureWhite,
              modifier = Modifier.testTag("issued_credentials_password"),
            )
          }
        }

        // Copy credentials button
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(DashboardSoftBlueSurface)
            .clickable {
              val text = buildString {
                append("CICSTrack Login (${credentials.roleLabel})\n")
                append("Name: ${credentials.fullName}\n")
                append("Login ID: ${credentials.loginIdentifier}\n")
                append("Temporary Password: ${credentials.temporaryPassword}")
              }
              clipboardManager.setText(AnnotatedString(text))
              copied = true
            }
            .testTag("issued_credentials_copy_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(
              id = if (copied) R.string.dialog_credentials_copied else R.string.dialog_credentials_copy_cta
            ),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
              lineHeight = 18.sp,
            ),
            color = OnboardingBrandBlue,
          )
        }

        // Done CTA
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(OnboardingBrandBlue)
            .clickable(onClick = onDismiss)
            .testTag("issued_credentials_done_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(id = R.string.dialog_credentials_done),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
              lineHeight = 18.sp,
            ),
            color = PureWhite,
          )
        }
      }
    }
  }
}

/**
 * Shared self-service Change Password dialog accessible from Profile & Settings across all roles.
 */
@Composable
fun ChangePasswordDialog(
  onSubmitPasswordChange: (
    currentPassword: String,
    newPassword: String,
    confirmPassword: String,
    onResult: (PasswordChangeResult) -> Unit,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  var currentPassword by rememberSaveable { mutableStateOf("") }
  var newPassword by rememberSaveable { mutableStateOf("") }
  var confirmPassword by rememberSaveable { mutableStateOf("") }
  var showPasswords by rememberSaveable { mutableStateOf(false) }
  var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
  var isSuccess by rememberSaveable { mutableStateOf(false) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("change_password_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(id = R.string.dialog_change_password_title),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp,
              lineHeight = 26.sp,
            ),
            color = DashboardTextPrimary,
          )
          Text(
            text = stringResource(id = R.string.dialog_change_password_subtitle),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 12.sp,
              lineHeight = 17.sp,
            ),
            color = OnboardingBodyGray,
          )
        }

        if (isSuccess) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(DashboardSoftBlueSurface)
              .padding(14.dp)
              .testTag("change_password_success_banner"),
          ) {
            Text(
              text = stringResource(id = R.string.dialog_change_password_success),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 17.sp,
              ),
              color = OnboardingBrandBlue,
            )
          }

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(OnboardingBrandBlue)
              .clickable(onClick = onDismiss)
              .testTag("change_password_done_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.dialog_credentials_done),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
              ),
              color = PureWhite,
            )
          }
        } else {
          DialogPasswordField(
            label = stringResource(id = R.string.dialog_change_password_current_label),
            placeholder = stringResource(id = R.string.dialog_change_password_current_placeholder),
            value = currentPassword,
            onValueChange = {
              currentPassword = it
              errorMessage = null
            },
            showPassword = showPasswords,
            testTag = "change_password_current_input",
          )

          DialogPasswordField(
            label = stringResource(id = R.string.dialog_change_password_new_label),
            placeholder = stringResource(id = R.string.dialog_change_password_new_placeholder),
            value = newPassword,
            onValueChange = {
              newPassword = it
              errorMessage = null
            },
            showPassword = showPasswords,
            testTag = "change_password_new_input",
          )

          DialogPasswordField(
            label = stringResource(id = R.string.dialog_change_password_confirm_label),
            placeholder = stringResource(id = R.string.dialog_change_password_confirm_placeholder),
            value = confirmPassword,
            onValueChange = {
              confirmPassword = it
              errorMessage = null
            },
            showPassword = showPasswords,
            testTag = "change_password_confirm_input",
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
          ) {
            Text(
              text = stringResource(
                id = if (showPasswords) R.string.sign_in_hide_password else R.string.sign_in_show_password
              ),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
              ),
              color = OnboardingBrandBlue,
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .clickable { showPasswords = !showPasswords }
                .padding(horizontal = 4.dp, vertical = 4.dp)
                .testTag("change_password_toggle_visibility"),
            )
          }

          errorMessage?.let { error ->
            Text(
              text = error,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
              ),
              color = SignInErrorRed,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("change_password_error_text"),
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
                .clickable(onClick = onDismiss)
                .testTag("change_password_cancel_button"),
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
                .clickable {
                  onSubmitPasswordChange(currentPassword, newPassword, confirmPassword) { result ->
                    when (result) {
                      PasswordChangeResult.Success -> {
                        errorMessage = null
                        isSuccess = true
                      }
                      is PasswordChangeResult.Error -> {
                        errorMessage = result.message
                      }
                    }
                  }
                }
                .testTag("change_password_submit_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(id = R.string.dialog_change_password_submit),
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
}

@Composable
fun AccountInfoDialog(
  user: AuthenticatedUser,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("account_info_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = stringResource(id = R.string.dialog_account_info_title),
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 26.sp,
          ),
          color = DashboardTextPrimary,
        )

        DialogInfoRow(label = "Full name", value = user.fullName)
        DialogInfoRow(label = "Role", value = user.roleDisplayName)
        DialogInfoRow(label = "Email", value = user.email)
        if (user.contactPhone.isNotBlank()) {
          DialogInfoRow(label = "Contact phone", value = user.contactPhone)
        }
        if (!user.studentId.isNullOrBlank()) {
          DialogInfoRow(label = "Student ID", value = user.studentId)
        }
        if (!user.program.isNullOrBlank()) {
          val sectionSuffix = user.section?.let { " · $it" } ?: ""
          DialogInfoRow(label = "Program", value = "${user.program}$sectionSuffix")
        }
        if (!user.establishmentName.isNullOrBlank()) {
          DialogInfoRow(label = "Establishment", value = user.establishmentName)
        }
        if (!user.department.isNullOrBlank()) {
          DialogInfoRow(label = "Department", value = user.department)
        }
        if (user.role == UserRoles.SUPERVISOR && !user.position.isNullOrBlank()) {
          DialogInfoRow(label = "Position", value = user.position)
        }
        DialogInfoRow(
          label = "Account status",
          value = if (user.accountStatus == AccountStatuses.ACTIVE) "Active" else "Invited",
        )

        Spacer(modifier = Modifier.height(4.dp))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(OnboardingBrandBlue)
            .clickable(onClick = onDismiss)
            .testTag("account_info_close_button"),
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

@Composable
fun CoordinatorAccountManageDialog(
  student: StudentAccountItem? = null,
  supervisor: SupervisorAccountItem? = null,
  onResetTemporaryPassword: (Long) -> Unit,
  onAssignPlacement: ((StudentAccountItem) -> Unit)? = null,
  onDeleteAccount: (Long) -> Unit,
  onDismiss: () -> Unit,
) {
  val userId = student?.userId ?: supervisor?.userId ?: return
  val name = student?.fullName ?: supervisor?.fullName.orEmpty()
  val roleTag = if (student != null) "STUDENT INTERN" else "SITE SUPERVISOR"
  val email = student?.email ?: supervisor?.email.orEmpty()
  val status = student?.accountStatus ?: supervisor?.accountStatus.orEmpty()

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("coordinator_manage_account_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = roleTag,
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            lineHeight = 14.sp,
          ),
          color = OnboardingBrandBlue,
        )

        Text(
          text = name,
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 26.sp,
          ),
          color = DashboardTextPrimary,
        )

        DialogInfoRow(label = "Email", value = email)
        if (student != null) {
          DialogInfoRow(label = "Student ID", value = student.studentId)
          DialogInfoRow(label = "Program", value = "${student.program} · ${student.section}")
          DialogInfoRow(
            label = "Placement",
            value = student.establishmentName ?: "Unassigned",
          )
        } else if (supervisor != null) {
          DialogInfoRow(label = "Establishment", value = supervisor.establishmentName)
          DialogInfoRow(label = "Department", value = "${supervisor.department} · ${supervisor.position}")
          DialogInfoRow(label = "Assigned interns", value = "${supervisor.assignedInternCount}")
        }
        DialogInfoRow(
          label = "Status",
          value = if (status == AccountStatuses.ACTIVE) "Active" else "Invited (awaiting login)",
        )

        Spacer(modifier = Modifier.height(2.dp))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(OnboardingBrandBlue)
            .clickable {
              onDismiss()
              onResetTemporaryPassword(userId)
            }
            .testTag("manage_account_reset_password_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(id = R.string.dialog_manage_account_reset_cta),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
            ),
            color = PureWhite,
          )
        }

        if (student != null && onAssignPlacement != null) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(DashboardSoftBlueSurface)
              .clickable {
                onDismiss()
                onAssignPlacement(student)
              }
              .testTag("manage_account_assign_placement_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.dialog_manage_account_assign_cta),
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
            .background(SupervisorLogoutBg)
            .clickable {
              onDismiss()
              onDeleteAccount(userId)
            }
            .testTag("manage_account_delete_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(id = R.string.dialog_manage_account_delete_cta),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
            ),
            color = SupervisorLogoutText,
          )
        }
      }
    }
  }
}

@Composable
fun CoordinatorStudentRecordsDialog(
  student: StudentAccountItem,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("student_records_summary_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "ATTENDANCE & EVALUATIONS",
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
          ),
          color = OnboardingBrandBlue,
        )

        Text(
          text = student.fullName,
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
          ),
          color = DashboardTextPrimary,
        )

        DialogInfoRow(label = "Credited hours", value = student.hoursText)
        DialogInfoRow(
          label = "Attendance rate",
          value = if (student.attendanceRate > 0) "${student.attendanceRate}%" else "No logs yet",
        )
        DialogInfoRow(
          label = "Evaluation rating",
          value = if (student.evaluationScore > 0f) {
            String.format("%.1f / 5", student.evaluationScore)
          } else {
            "Pending"
          },
        )
        DialogInfoRow(
          label = "Evaluation status",
          value = if (student.evaluationCompleted) "Completed" else "Pending supervisor review",
        )
        DialogInfoRow(
          label = "Supervisor",
          value = student.supervisorName ?: "Unassigned",
        )

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DashboardSoftBlueSurface)
            .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = student.latestAttendanceTitle,
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 12.sp,
            ),
            color = DashboardTextPrimary,
          )
          Text(
            text = student.latestAttendanceStatus,
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 11.sp,
            ),
            color = OnboardingBodyGray,
          )
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(OnboardingBrandBlue)
            .clickable(onClick = onDismiss)
            .testTag("student_records_close_button"),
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

@Composable
fun ForgotPasswordInfoDialog(
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("forgot_password_info_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = stringResource(id = R.string.dialog_forgot_password_title),
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            lineHeight = 25.sp,
          ),
          color = DashboardTextPrimary,
        )

        Text(
          text = stringResource(id = R.string.dialog_forgot_password_body),
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 19.sp,
          ),
          color = OnboardingBodyGray,
        )

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(OnboardingBrandBlue)
            .clickable(onClick = onDismiss)
            .testTag("forgot_password_ok_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(id = R.string.dialog_forgot_password_ok),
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
private fun DialogPasswordField(
  label: String,
  placeholder: String,
  value: String,
  onValueChange: (String) -> Unit,
  showPassword: Boolean,
  testTag: String,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(
      text = label,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
      ),
      color = DashboardTextPrimary,
    )

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(44.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(SignInInputBg)
        .border(width = 1.dp, color = SignInInputBorder, shape = RoundedCornerShape(12.dp))
        .padding(horizontal = 12.dp)
        .testTag(testTag),
      contentAlignment = Alignment.CenterStart,
    ) {
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
        textStyle = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 13.sp,
          lineHeight = 18.sp,
          color = DashboardTextPrimary,
        ),
        cursorBrush = SolidColor(OnboardingBrandBlue),
        modifier = Modifier.fillMaxWidth(),
        decorationBox = { innerTextField ->
          Box(contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
              Text(
                text = placeholder,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 13.sp,
                  lineHeight = 18.sp,
                ),
                color = OnboardingBodyGray,
              )
            }
            innerTextField()
          }
        },
      )
    }
  }
}

@Composable
private fun DialogInfoRow(
  label: String,
  value: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 20.dp),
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

    Spacer(modifier = Modifier.width(12.dp))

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
      modifier = Modifier.weight(1f),
    )
  }
}
