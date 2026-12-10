package com.example.ui

import android.content.Intent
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.ActivityLogItem
import com.example.data.AnnouncementSendResult
import com.example.data.AttendanceDateUtils
import com.example.data.AuthenticatedUser
import com.example.data.CoordinatorNotificationPrefs
import com.example.data.CoordinatorOverviewUiState
import com.example.data.CoordinatorProgramScope
import com.example.data.CoordinatorProgramSettings
import com.example.data.EstablishmentActionResult
import com.example.data.EstablishmentItem
import com.example.data.ProfileUpdateResult
import com.example.data.ProgramSettingsUpdateResult
import com.example.data.YearMonthKey
import com.example.ui.theme.DashboardBottomNavBorder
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
import java.util.Locale

/**
 * Scrollable Live Activity Feed modal showing up to 25 recent OJT program events.
 * Tapping any student-linked event navigates directly to that student's details screen.
 */
@Composable
fun CoordinatorActivityFeedDialog(
  activities: List<ActivityLogItem>,
  onOpenStudent: (Long) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("oc_activity_feed_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "PROGRAM ACTIVITY",
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 10.sp,
            ),
            color = OnboardingBrandBlue,
          )
          Text(
            text = stringResource(id = R.string.oc_activity_feed_title),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 19.sp,
              lineHeight = 25.sp,
            ),
            color = DashboardTextPrimary,
          )
          Text(
            text = stringResource(id = R.string.oc_activity_feed_subtitle),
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
            .heightIn(max = 340.dp)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (activities.isEmpty()) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(SignInInputBg)
                .padding(16.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(id = R.string.oc_activity_feed_empty),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 12.sp,
                ),
                color = OnboardingBodyGray,
              )
            }
          } else {
            activities.forEach { event ->
              val studentId = event.relatedStudentUserId
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (studentId != null) DashboardSoftBlueSurface else SignInInputBg)
                  .then(
                    if (studentId != null) {
                      Modifier.clickable {
                        onDismiss()
                        onOpenStudent(studentId)
                      }
                    } else {
                      Modifier
                    }
                  )
                  .padding(horizontal = 12.dp, vertical = 10.dp)
                  .testTag("oc_activity_feed_item_${event.id}"),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = event.timestampLabel,
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                  ),
                  color = OnboardingBodyGray,
                )
                Text(
                  text = event.message,
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                  ),
                  color = DashboardTextPrimary,
                )
                if (studentId != null) {
                  Text(
                    text = stringResource(id = R.string.oc_activity_feed_open_student),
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
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(OnboardingBrandBlue)
            .clickable(onClick = onDismiss)
            .testTag("oc_activity_feed_close_button"),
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
 * Announcement composer modal supporting broadcast by program scope or direct notice to a single student.
 */
@Composable
fun CoordinatorAnnouncementDialog(
  targetStudentUserId: Long? = null,
  targetStudentName: String? = null,
  onSendAnnouncement: (
    title: String,
    message: String,
    scope: CoordinatorProgramScope,
    targetStudentUserId: Long?,
    onResult: (AnnouncementSendResult) -> Unit,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  var selectedScope by rememberSaveable { mutableStateOf(CoordinatorProgramScope.All) }
  var title by rememberSaveable { mutableStateOf("") }
  var body by rememberSaveable { mutableStateOf("") }
  var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
  var successMessage by rememberSaveable { mutableStateOf<String?>(null) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("oc_announcement_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = if (targetStudentUserId != null) "DIRECT NOTICE" else "COORDINATOR BROADCAST",
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 10.sp,
            ),
            color = OnboardingBrandBlue,
          )
          Text(
            text = stringResource(
              id = if (targetStudentUserId != null) {
                R.string.oc_announcement_direct_title
              } else {
                R.string.oc_announcement_dialog_title
              }
            ),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 19.sp,
              lineHeight = 25.sp,
            ),
            color = DashboardTextPrimary,
          )
          Text(
            text = stringResource(id = R.string.oc_announcement_dialog_subtitle),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 12.sp,
              lineHeight = 17.sp,
            ),
            color = OnboardingBodyGray,
          )
        }

        if (successMessage != null) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(DashboardSoftBlueSurface)
              .padding(14.dp)
              .testTag("oc_announcement_success_banner"),
          ) {
            Text(
              text = successMessage.orEmpty(),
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
              .testTag("oc_announcement_done_button"),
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
          if (targetStudentUserId != null && !targetStudentName.isNullOrBlank()) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(DashboardSoftBlueSurface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = "RECIPIENT",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 10.sp,
                ),
                color = OnboardingBrandBlue,
              )
              Text(
                text = targetStudentName,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                ),
                color = DashboardTextPrimary,
              )
            }
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = stringResource(id = R.string.oc_announcement_audience_label),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 12.sp,
                ),
                color = DashboardTextPrimary,
              )
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  CoordinatorScopeChip(
                    label = "All students",
                    selected = selectedScope == CoordinatorProgramScope.All,
                    onClick = { selectedScope = CoordinatorProgramScope.All },
                    modifier = Modifier
                      .weight(1f)
                      .testTag("oc_announcement_scope_all"),
                  )
                  CoordinatorScopeChip(
                    label = "BSIT",
                    selected = selectedScope == CoordinatorProgramScope.Bsit,
                    onClick = { selectedScope = CoordinatorProgramScope.Bsit },
                    modifier = Modifier
                      .weight(1f)
                      .testTag("oc_announcement_scope_bsit"),
                  )
                }
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  CoordinatorScopeChip(
                    label = "BSCS",
                    selected = selectedScope == CoordinatorProgramScope.Bscs,
                    onClick = { selectedScope = CoordinatorProgramScope.Bscs },
                    modifier = Modifier
                      .weight(1f)
                      .testTag("oc_announcement_scope_bscs"),
                  )
                  CoordinatorScopeChip(
                    label = "BSIS",
                    selected = selectedScope == CoordinatorProgramScope.Bsis,
                    onClick = { selectedScope = CoordinatorProgramScope.Bsis },
                    modifier = Modifier
                      .weight(1f)
                      .testTag("oc_announcement_scope_bsis"),
                  )
                }
              }
            }
          }

          CoordinatorDialogTextField(
            label = stringResource(id = R.string.oc_announcement_title_label),
            placeholder = stringResource(id = R.string.oc_announcement_title_placeholder),
            value = title,
            onValueChange = {
              title = it
              errorMessage = null
            },
            testTag = "oc_announcement_title_input",
          )

          CoordinatorDialogMultilineField(
            label = stringResource(id = R.string.oc_announcement_body_label),
            placeholder = stringResource(id = R.string.oc_announcement_body_placeholder),
            value = body,
            onValueChange = {
              body = it
              errorMessage = null
            },
            testTag = "oc_announcement_body_input",
          )

          errorMessage?.let { err ->
            Text(
              text = err,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
              ),
              color = SignInErrorRed,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("oc_announcement_error_text"),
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
                .testTag("oc_announcement_cancel_button"),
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
                  onSendAnnouncement(
                    title,
                    body,
                    selectedScope,
                    targetStudentUserId,
                  ) { result ->
                    when (result) {
                      is AnnouncementSendResult.Success -> {
                        errorMessage = null
                        successMessage = result.message
                      }
                      is AnnouncementSendResult.Error -> {
                        errorMessage = result.message
                      }
                    }
                  }
                }
                .testTag("oc_announcement_send_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(id = R.string.oc_announcement_send_cta),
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

/**
 * Partner Host Training Establishment (HTE) directory + Add/Edit modal for Coordinators.
 */
@Composable
fun CoordinatorEstablishmentsDialog(
  establishments: List<EstablishmentItem>,
  onSaveEstablishment: (
    establishmentId: Long?,
    name: String,
    address: String,
    defaultDepartment: String,
    onResult: (EstablishmentActionResult) -> Unit,
  ) -> Unit,
  onEstablishmentSaved: (Long) -> Unit = {},
  onDismiss: () -> Unit,
) {
  var isFormOpen by rememberSaveable { mutableStateOf(false) }
  var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
  var name by rememberSaveable { mutableStateOf("") }
  var address by rememberSaveable { mutableStateOf("") }
  var department by rememberSaveable { mutableStateOf("") }
  var feedbackMessage by rememberSaveable { mutableStateOf<String?>(null) }
  var isError by rememberSaveable { mutableStateOf(false) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("oc_hte_manager_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "PARTNER ESTABLISHMENTS",
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 10.sp,
            ),
            color = OnboardingBrandBlue,
          )
          Text(
            text = stringResource(id = R.string.oc_hte_dialog_title),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 19.sp,
              lineHeight = 25.sp,
            ),
            color = DashboardTextPrimary,
          )
          Text(
            text = stringResource(id = R.string.oc_hte_dialog_subtitle),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 12.sp,
              lineHeight = 17.sp,
            ),
            color = OnboardingBodyGray,
          )
        }

        feedbackMessage?.let { msg ->
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(if (isError) SignInInputBg else DashboardSoftBlueSurface)
              .padding(horizontal = 12.dp, vertical = 10.dp)
              .testTag("oc_hte_feedback_banner"),
          ) {
            Text(
              text = msg,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
              ),
              color = if (isError) SignInErrorRed else OnboardingBrandBlue,
            )
          }
        }

        if (isFormOpen) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(SignInInputBg)
              .border(1.dp, DashboardBottomNavBorder, RoundedCornerShape(14.dp))
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = stringResource(
                id = if (editingId == null) R.string.oc_hte_add_heading else R.string.oc_hte_edit_heading
              ),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
              ),
              color = DashboardTextPrimary,
            )

            CoordinatorDialogTextField(
              label = stringResource(id = R.string.oc_hte_name_label),
              placeholder = stringResource(id = R.string.oc_hte_name_placeholder),
              value = name,
              onValueChange = {
                name = it
                feedbackMessage = null
              },
              testTag = "oc_hte_name_input",
            )

            CoordinatorDialogTextField(
              label = stringResource(id = R.string.oc_hte_address_label),
              placeholder = stringResource(id = R.string.oc_hte_address_placeholder),
              value = address,
              onValueChange = {
                address = it
                feedbackMessage = null
              },
              testTag = "oc_hte_address_input",
            )

            CoordinatorDialogTextField(
              label = stringResource(id = R.string.oc_hte_dept_label),
              placeholder = stringResource(id = R.string.oc_hte_dept_placeholder),
              value = department,
              onValueChange = {
                department = it
                feedbackMessage = null
              },
              testTag = "oc_hte_dept_input",
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(PureWhite)
                  .border(1.dp, SignInInputBorder, RoundedCornerShape(12.dp))
                  .clickable {
                    isFormOpen = false
                    editingId = null
                    feedbackMessage = null
                  }
                  .testTag("oc_hte_form_cancel_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(id = R.string.dialog_change_password_cancel),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                  ),
                  color = DashboardTextPrimary,
                )
              }

              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(OnboardingBrandBlue)
                  .clickable {
                    onSaveEstablishment(
                      editingId,
                      name,
                      address,
                      department,
                    ) { result ->
                      when (result) {
                        is EstablishmentActionResult.Success -> {
                          isError = false
                          feedbackMessage = result.message
                          isFormOpen = false
                          editingId = null
                          name = ""
                          address = ""
                          department = ""
                          onEstablishmentSaved(result.establishmentId)
                        }
                        is EstablishmentActionResult.Error -> {
                          isError = true
                          feedbackMessage = result.message
                        }
                      }
                    }
                  }
                  .testTag("oc_hte_form_save_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(id = R.string.oc_hte_save_cta),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                  ),
                  color = PureWhite,
                )
              }
            }
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            establishments.forEach { hte ->
              val internWord = if (hte.placedStudentCount == 1) "student" else "students"
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(SignInInputBg)
                  .padding(horizontal = 12.dp, vertical = 10.dp)
                  .testTag("oc_hte_item_${hte.id}"),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  Text(
                    text = hte.name,
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 13.sp,
                    ),
                    color = DashboardTextPrimary,
                  )
                  Text(
                    text = hte.address,
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.Normal,
                      fontSize = 11.sp,
                    ),
                    color = OnboardingBodyGray,
                  )
                  Text(
                    text = "${hte.defaultDepartment} · ${hte.placedStudentCount} $internWord",
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.Medium,
                      fontSize = 11.sp,
                    ),
                    color = OnboardingBrandBlue,
                  )
                }

                Box(
                  modifier = Modifier
                    .heightIn(min = 36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(DashboardSoftBlueSurface)
                    .clickable {
                      editingId = hte.id
                      name = hte.name
                      address = hte.address
                      department = hte.defaultDepartment
                      feedbackMessage = null
                      isFormOpen = true
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("oc_hte_edit_button_${hte.id}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "Edit",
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
              .clickable {
                editingId = null
                name = ""
                address = ""
                department = "IT & Development"
                feedbackMessage = null
                isFormOpen = true
              }
              .testTag("oc_hte_add_new_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.oc_hte_add_new_cta),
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
            .testTag("oc_hte_done_button"),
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
      }
    }
  }
}

/**
 * Month picker modal for Coordinator Program Reports.
 */
@Composable
fun CoordinatorMonthPickerDialog(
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
        .testTag("oc_reports_month_picker_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = stringResource(id = R.string.oc_reports_choose_month_title),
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
                .testTag("oc_reports_month_option_${month.storageKey}"),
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
            .testTag("oc_reports_month_picker_close"),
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
      }
    }
  }
}

/**
 * Program scope picker modal for Coordinator Program Reports.
 */
@Composable
fun CoordinatorProgramScopePickerDialog(
  selectedScope: CoordinatorProgramScope,
  overview: CoordinatorOverviewUiState,
  onSelectScope: (CoordinatorProgramScope) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("oc_reports_scope_picker_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = stringResource(id = R.string.oc_reports_choose_scope_title),
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            lineHeight = 24.sp,
          ),
          color = DashboardTextPrimary,
        )

        CoordinatorProgramScope.entries.forEach { scope ->
          val isSelected = scope == selectedScope
          val count = overview.studentsForScope(scope).size
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(if (isSelected) DashboardSoftBlueSurface else SignInInputBg)
              .clickable {
                onSelectScope(scope)
                onDismiss()
              }
              .padding(horizontal = 14.dp, vertical = 12.dp)
              .testTag("oc_reports_scope_option_${scope.name.lowercase()}"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${scope.label} ($count)",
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

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(DashboardSoftBlueSurface)
            .clickable(onClick = onDismiss)
            .testTag("oc_reports_scope_picker_close"),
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
      }
    }
  }
}

/**
 * In-app printable Program Report preview modal with both Copy summary and native Share actions.
 */
@Composable
fun CoordinatorProgramReportPreviewDialog(
  currentUser: AuthenticatedUser?,
  overview: CoordinatorOverviewUiState,
  selectedMonth: YearMonthKey,
  selectedScope: CoordinatorProgramScope,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  var copied by remember { mutableStateOf(false) }

  val scopedStudents = overview.studentsForScope(selectedScope)
  val weeklyBuckets = overview.weeklyBucketsForMonthAndScope(selectedMonth, selectedScope)
  val totalMinutes = overview.loggedMinutesForMonthAndScope(selectedMonth, selectedScope)
  val approvedMinutes = overview.approvedMinutesForMonthAndScope(selectedMonth, selectedScope)
  val avgAttendance = overview.averageAttendanceRateForScope(selectedScope)
  val avgEval = overview.averageEvaluationScoreForScope(selectedScope)
  val (evalDone, evalTotal) = overview.evaluationsCompletedRatioForScope(selectedScope)
  val exportSubject = stringResource(id = R.string.oc_reports_export_subject)

  val plainTextSummary = remember(
    selectedMonth,
    selectedScope,
    scopedStudents,
    totalMinutes,
    approvedMinutes,
    overview.settings.academicTerm,
  ) {
    buildString {
      appendLine("CICSTrack — OJT Coordinator Program Report")
      appendLine("==========================================")
      appendLine("Term: ${overview.settings.academicTerm}")
      appendLine("Coordinator: ${currentUser?.fullName ?: "OJT Coordinator"}")
      appendLine("Department: ${overview.settings.department}")
      appendLine("Period: ${selectedMonth.displayLabel()}")
      appendLine("Program Scope: ${selectedScope.label} (${scopedStudents.size} students)")
      appendLine("Placed: ${scopedStudents.count { it.isPlaced }} | Unassigned: ${scopedStudents.count { !it.isPlaced }}")
      appendLine()
      appendLine("Summary Metrics")
      appendLine("- Logged hours (month): ${AttendanceDateUtils.formatDuration(totalMinutes)}")
      appendLine("- Approved hours (month): ${AttendanceDateUtils.formatDuration(approvedMinutes)}")
      appendLine("- Average attendance rate: ${if (avgAttendance > 0) "$avgAttendance%" else "—"}")
      appendLine(
        "- Average evaluation: " +
          (avgEval?.let { String.format(Locale.US, "%.1f / 5.0", it) } ?: "Not rated yet")
      )
      appendLine("- Evaluations completed: $evalDone / $evalTotal")
      appendLine()
      appendLine("Weekly Breakdown (${selectedMonth.displayLabel()})")
      weeklyBuckets.forEach { bucket ->
        appendLine("- ${bucket.label}: ${bucket.hoursDisplay}")
      }
      if (scopedStudents.isNotEmpty()) {
        appendLine()
        appendLine("Student Progress Breakdown")
        scopedStudents.forEach { student ->
          val hteLabel = student.establishmentName ?: "Unassigned"
          val evalLabel = if (student.evaluationCompleted && student.evaluationScore > 0f) {
            String.format(Locale.US, "%.1f/5", student.evaluationScore)
          } else {
            "Pending"
          }
          appendLine(
            "- ${student.fullName} (${student.studentId}) · $hteLabel: " +
              "${student.hoursText} (${student.progressPercent}%) | Eval: $evalLabel"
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
        .testTag("oc_reports_preview_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = overview.settings.termBannerUpper,
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 10.sp,
            ),
            color = OnboardingBrandBlue,
          )
          Text(
            text = stringResource(id = R.string.oc_reports_preview_dialog_title),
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
            .heightIn(max = 350.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SignInInputBg)
            .border(1.dp, DashboardBottomNavBorder, RoundedCornerShape(14.dp))
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(DashboardProgressCardBg)
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = overview.settings.department.uppercase(Locale.US),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
              ),
              color = SupervisorCompanyLabel,
            )
            Text(
              text = "${selectedMonth.displayLabel()} · ${selectedScope.label}",
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
              ),
              color = PureWhite,
            )
            Text(
              text = "Coordinator: ${currentUser?.fullName ?: "OJT Coordinator"}",
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
              ),
              color = SupervisorCompanyLabel,
            )
          }

          CoordinatorDialogMetricRow("Students in scope", "${scopedStudents.size} (${scopedStudents.count { it.isPlaced }} placed)")
          CoordinatorDialogMetricRow("Logged hours (month)", AttendanceDateUtils.formatDuration(totalMinutes))
          CoordinatorDialogMetricRow("Approved hours (month)", AttendanceDateUtils.formatDuration(approvedMinutes))
          CoordinatorDialogMetricRow("Attendance rate", if (avgAttendance > 0) "$avgAttendance%" else "—")
          CoordinatorDialogMetricRow(
            "Average evaluation",
            avgEval?.let { String.format(Locale.US, "%.1f / 5.0", it) } ?: "Not rated",
          )
          CoordinatorDialogMetricRow("Evaluations completed", "$evalDone / $evalTotal")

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
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            weeklyBuckets.forEachIndexed { idx, bucket ->
              Column(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(10.dp))
                  .background(PureWhite)
                  .padding(vertical = 8.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Text(
                  text = "W${idx + 1}",
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                  ),
                  color = OnboardingBodyGray,
                )
                Text(
                  text = bucket.hoursDisplay,
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                  ),
                  color = DashboardTextPrimary,
                )
              }
            }
          }

          if (scopedStudents.isNotEmpty()) {
            Text(
              text = "Student Progress",
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
              ),
              color = DashboardTextPrimary,
            )
            scopedStudents.forEach { student ->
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
                    text = student.fullName,
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 12.sp,
                    ),
                    color = DashboardTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "${student.progressPercent}%",
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 11.sp,
                    ),
                    color = OnboardingBrandBlue,
                  )
                }
                Text(
                  text = "${student.establishmentName ?: "Unassigned"} · ${student.hoursText}",
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                  ),
                  color = OnboardingBodyGray,
                )
              }
            }
          }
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
              .clickable {
                clipboardManager.setText(AnnotatedString(plainTextSummary))
                copied = true
              }
              .testTag("oc_reports_preview_copy_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(
                id = if (copied) R.string.oc_reports_preview_copied else R.string.oc_reports_preview_copy_cta
              ),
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
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                  type = "text/plain"
                  putExtra(Intent.EXTRA_SUBJECT, "$exportSubject (${selectedMonth.displayLabel()})")
                  putExtra(Intent.EXTRA_TEXT, plainTextSummary)
                }
                context.startActivity(Intent.createChooser(shareIntent, exportSubject))
              }
              .testTag("oc_reports_preview_share_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.oc_reports_preview_share_cta),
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

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SignInInputBg)
            .border(1.dp, SignInInputBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onDismiss)
            .testTag("oc_reports_preview_close_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(id = R.string.oc_reports_preview_close),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
            ),
            color = DashboardTextPrimary,
          )
        }
      }
    }
  }
}

/**
 * Edit Coordinator Profile modal (display name and college/department).
 */
@Composable
fun EditCoordinatorProfileDialog(
  initialName: String,
  initialDepartment: String,
  onSaveProfile: (
    fullName: String,
    department: String,
    onResult: (ProfileUpdateResult) -> Unit,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  var fullName by rememberSaveable { mutableStateOf(initialName) }
  var department by rememberSaveable { mutableStateOf(initialDepartment) }
  var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("oc_edit_profile_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(id = R.string.oc_profile_edit_dialog_title),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 19.sp,
              lineHeight = 25.sp,
            ),
            color = DashboardTextPrimary,
          )
          Text(
            text = stringResource(id = R.string.oc_profile_edit_dialog_subtitle),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 12.sp,
              lineHeight = 17.sp,
            ),
            color = OnboardingBodyGray,
          )
        }

        CoordinatorDialogTextField(
          label = stringResource(id = R.string.oc_profile_edit_name_label),
          placeholder = "e.g. Prof. Ana Flores",
          value = fullName,
          onValueChange = {
            fullName = it
            errorMessage = null
          },
          testTag = "oc_edit_profile_name_input",
        )

        CoordinatorDialogTextField(
          label = stringResource(id = R.string.oc_profile_edit_dept_label),
          placeholder = "e.g. CICS · MSU Main Campus",
          value = department,
          onValueChange = {
            department = it
            errorMessage = null
          },
          testTag = "oc_edit_profile_dept_input",
        )

        errorMessage?.let { err ->
          Text(
            text = err,
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 12.sp,
            ),
            color = SignInErrorRed,
            modifier = Modifier.testTag("oc_edit_profile_error_text"),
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
              .testTag("oc_edit_profile_cancel_button"),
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
                onSaveProfile(fullName, department) { result ->
                  when (result) {
                    is ProfileUpdateResult.Success -> onDismiss()
                    is ProfileUpdateResult.Error -> errorMessage = result.message
                  }
                }
              }
              .testTag("oc_edit_profile_save_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.oc_profile_edit_save),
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
 * Persistent Notification Preferences modal for OJT Coordinators.
 */
@Composable
fun CoordinatorNotificationPrefsDialog(
  prefs: CoordinatorNotificationPrefs,
  onUpdatePrefs: (
    accountAndPlacement: Boolean,
    pendingEvaluations: Boolean,
    weeklyDigest: Boolean,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  var accountAndPlacement by rememberSaveable { mutableStateOf(prefs.accountAndPlacement) }
  var pendingEvaluations by rememberSaveable { mutableStateOf(prefs.pendingEvaluations) }
  var weeklyDigest by rememberSaveable { mutableStateOf(prefs.weeklyDigest) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("oc_notif_prefs_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(id = R.string.oc_profile_notif_dialog_title),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 19.sp,
              lineHeight = 25.sp,
            ),
            color = DashboardTextPrimary,
          )
          Text(
            text = stringResource(id = R.string.oc_profile_notif_dialog_subtitle),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 12.sp,
              lineHeight = 17.sp,
            ),
            color = OnboardingBodyGray,
          )
        }

        CoordinatorNotifToggleRow(
          title = stringResource(id = R.string.oc_profile_notif_account_title),
          description = stringResource(id = R.string.oc_profile_notif_account_desc),
          checked = accountAndPlacement,
          onCheckedChange = {
            accountAndPlacement = it
            onUpdatePrefs(accountAndPlacement, pendingEvaluations, weeklyDigest)
          },
          testTag = "oc_notif_toggle_account",
        )

        CoordinatorNotifToggleRow(
          title = stringResource(id = R.string.oc_profile_notif_eval_title),
          description = stringResource(id = R.string.oc_profile_notif_eval_desc),
          checked = pendingEvaluations,
          onCheckedChange = {
            pendingEvaluations = it
            onUpdatePrefs(accountAndPlacement, pendingEvaluations, weeklyDigest)
          },
          testTag = "oc_notif_toggle_eval",
        )

        CoordinatorNotifToggleRow(
          title = stringResource(id = R.string.oc_profile_notif_digest_title),
          description = stringResource(id = R.string.oc_profile_notif_digest_desc),
          checked = weeklyDigest,
          onCheckedChange = {
            weeklyDigest = it
            onUpdatePrefs(accountAndPlacement, pendingEvaluations, weeklyDigest)
          },
          testTag = "oc_notif_toggle_digest",
        )

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(OnboardingBrandBlue)
            .clickable(onClick = onDismiss)
            .testTag("oc_notif_prefs_done_button"),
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
      }
    }
  }
}

/**
 * Configure active semester, program scope label, and default required OJT hours.
 */
@Composable
fun EditCoordinatorProgramSettingsDialog(
  settings: CoordinatorProgramSettings,
  onSaveSettings: (
    academicTerm: String,
    programScope: String,
    defaultRequiredHours: Int,
    onResult: (ProgramSettingsUpdateResult) -> Unit,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  var academicTerm by rememberSaveable { mutableStateOf(settings.academicTerm) }
  var programScope by rememberSaveable { mutableStateOf(settings.programScope) }
  var defaultHoursText by rememberSaveable { mutableStateOf(settings.defaultRequiredHours.toString()) }
  var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("oc_program_settings_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(id = R.string.oc_profile_program_dialog_title),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 19.sp,
              lineHeight = 25.sp,
            ),
            color = DashboardTextPrimary,
          )
          Text(
            text = stringResource(id = R.string.oc_profile_program_dialog_subtitle),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 12.sp,
              lineHeight = 17.sp,
            ),
            color = OnboardingBodyGray,
          )
        }

        CoordinatorDialogTextField(
          label = stringResource(id = R.string.oc_profile_program_term_label),
          placeholder = "e.g. 1st Semester 2026–2027",
          value = academicTerm,
          onValueChange = {
            academicTerm = it
            errorMessage = null
          },
          testTag = "oc_program_term_input",
        )

        CoordinatorDialogTextField(
          label = stringResource(id = R.string.oc_profile_program_scope_label),
          placeholder = "e.g. BSIT, BSCS & BSIS",
          value = programScope,
          onValueChange = {
            programScope = it
            errorMessage = null
          },
          testTag = "oc_program_scope_input",
        )

        CoordinatorDialogTextField(
          label = stringResource(id = R.string.oc_profile_program_hours_label),
          placeholder = "e.g. 480",
          value = defaultHoursText,
          onValueChange = { raw ->
            defaultHoursText = raw.filter { it.isDigit() }.take(4)
            errorMessage = null
          },
          keyboardType = KeyboardType.Number,
          testTag = "oc_program_hours_input",
        )

        errorMessage?.let { err ->
          Text(
            text = err,
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 12.sp,
            ),
            color = SignInErrorRed,
            modifier = Modifier.testTag("oc_program_settings_error_text"),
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
              .testTag("oc_program_settings_cancel_button"),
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
                val parsedHours = defaultHoursText.toIntOrNull()
                if (parsedHours == null) {
                  errorMessage = "Please enter a valid number of required OJT hours."
                } else {
                  onSaveSettings(academicTerm, programScope, parsedHours) { result ->
                    when (result) {
                      is ProgramSettingsUpdateResult.Success -> onDismiss()
                      is ProgramSettingsUpdateResult.Error -> errorMessage = result.message
                    }
                  }
                }
              }
              .testTag("oc_program_settings_save_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.oc_profile_program_save),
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
private fun CoordinatorScopeChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .heightIn(min = 40.dp)
      .clip(RoundedCornerShape(10.dp))
      .background(if (selected) OnboardingBrandBlue else DashboardSoftBlueSurface)
      .clickable(onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
      ),
      color = if (selected) PureWhite else OnboardingBrandBlue,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun CoordinatorNotifToggleRow(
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
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = title,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.sp,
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
        color = OnboardingBodyGray,
      )
    }

    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(
        checkedThumbColor = PureWhite,
        checkedTrackColor = OnboardingBrandBlue,
        uncheckedThumbColor = PureWhite,
        uncheckedTrackColor = SignInInputBorder,
      ),
      modifier = Modifier.testTag(testTag),
    )
  }
}

@Composable
private fun CoordinatorDialogTextField(
  label: String,
  placeholder: String,
  value: String,
  onValueChange: (String) -> Unit,
  testTag: String,
  keyboardType: KeyboardType = KeyboardType.Text,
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
      ),
      color = DashboardTextPrimary,
    )
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(44.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(PureWhite)
        .border(1.dp, SignInInputBorder, RoundedCornerShape(12.dp))
        .padding(horizontal = 12.dp)
        .testTag(testTag),
      contentAlignment = Alignment.CenterStart,
    ) {
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        textStyle = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 13.sp,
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
                ),
                color = OnboardingBodyGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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
private fun CoordinatorDialogMultilineField(
  label: String,
  placeholder: String,
  value: String,
  onValueChange: (String) -> Unit,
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
      ),
      color = DashboardTextPrimary,
    )
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 90.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(PureWhite)
        .border(1.dp, SignInInputBorder, RoundedCornerShape(12.dp))
        .padding(12.dp)
        .testTag(testTag),
    ) {
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 13.sp,
          lineHeight = 19.sp,
          color = DashboardTextPrimary,
        ),
        cursorBrush = SolidColor(OnboardingBrandBlue),
        modifier = Modifier.fillMaxWidth(),
        decorationBox = { innerTextField ->
          Box {
            if (value.isEmpty()) {
              Text(
                text = placeholder,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 13.sp,
                  lineHeight = 19.sp,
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
private fun CoordinatorDialogMetricRow(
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
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = value,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        textAlign = TextAlign.End,
      ),
      color = DashboardTextPrimary,
    )
  }
}
