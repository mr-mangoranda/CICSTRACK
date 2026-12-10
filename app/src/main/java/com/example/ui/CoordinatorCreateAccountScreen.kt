package com.example.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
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
import com.example.data.AccountActionResult
import com.example.data.EstablishmentItem
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBodyGray
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SignInErrorRed
import com.example.ui.theme.SignInInputBg
import com.example.ui.theme.SignInInputBorder

enum class CoordinatorAccountType {
  Student,
  Supervisor,
}

/**
 * OC 05 / Create student account & OC 06 / Create supervisor account (OJT Coordinator)
 * Persists new accounts directly into local Room SQLite with an auto-generated temporary password.
 */
@Composable
fun CoordinatorCreateAccountScreen(
  initialAccountType: CoordinatorAccountType = CoordinatorAccountType.Student,
  establishments: List<EstablishmentItem> = emptyList(),
  onCreateStudentAccount: (
    fullName: String,
    email: String,
    studentId: String,
    program: String,
    section: String,
    onResult: (AccountActionResult) -> Unit,
  ) -> Unit,
  onCreateSupervisorAccount: (
    fullName: String,
    email: String,
    establishmentName: String,
    department: String,
    position: String,
    onResult: (AccountActionResult) -> Unit,
  ) -> Unit,
  onNavigateToHome: () -> Unit,
  onNavigateToAccounts: () -> Unit,
  onNavigateToReports: () -> Unit,
  onNavigateToProfile: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  var selectedAccountType by rememberSaveable(initialAccountType) {
    mutableStateOf(initialAccountType)
  }

  val defaultProgram = stringResource(id = R.string.oc_create_student_default_program)
  val programOptions = listOf(
    defaultProgram,
    stringResource(id = R.string.oc_create_student_program_cs),
    stringResource(id = R.string.oc_create_student_program_is),
  )
  val defaultSection = stringResource(id = R.string.oc_create_student_default_section)
  val sectionOptions = listOf(
    defaultSection,
    stringResource(id = R.string.oc_create_student_section_4b),
    stringResource(id = R.string.oc_create_student_section_4c),
  )

  var studentFullName by rememberSaveable { mutableStateOf("") }
  var studentEmail by rememberSaveable { mutableStateOf("") }
  var studentId by rememberSaveable { mutableStateOf("") }
  var selectedProgram by rememberSaveable { mutableStateOf(defaultProgram) }
  var selectedSection by rememberSaveable { mutableStateOf(defaultSection) }

  val fallbackHtes = listOf(
    stringResource(id = R.string.oc_create_supervisor_default_hte),
    stringResource(id = R.string.oc_create_supervisor_hte_2),
    stringResource(id = R.string.oc_create_supervisor_hte_3),
  )
  val hteOptions = remember(establishments, fallbackHtes) {
    val dbNames = establishments.map { it.name }
    if (dbNames.isNotEmpty()) dbNames else fallbackHtes
  }

  val defaultDept = stringResource(id = R.string.oc_create_supervisor_default_dept)
  val deptOptions = listOf(
    defaultDept,
    stringResource(id = R.string.oc_create_supervisor_dept_2),
    stringResource(id = R.string.oc_create_supervisor_dept_3),
  )

  var supervisorFullName by rememberSaveable { mutableStateOf("") }
  var supervisorEmail by rememberSaveable { mutableStateOf("") }
  var selectedHte by rememberSaveable { mutableStateOf(hteOptions.first()) }
  var selectedDept by rememberSaveable { mutableStateOf(defaultDept) }
  var supervisorPosition by rememberSaveable { mutableStateOf("") }

  var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("coordinator_create_account_root")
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
          // 1. Coordinator heading
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("oc_create_heading"),
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Text(
              text = stringResource(id = R.string.oc_create_role_label),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 16.sp,
              ),
              color = OnboardingBodyGray,
              modifier = Modifier.fillMaxWidth(),
            )

            Text(
              text = stringResource(id = R.string.oc_create_page_title),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 30.sp,
              ),
              color = DashboardTextPrimary,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 30.dp)
                .testTag("oc_create_title"),
            )

            Text(
              text = stringResource(id = R.string.oc_create_page_subtitle),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
              ),
              color = OnboardingBodyGray,
              modifier = Modifier.fillMaxWidth(),
            )
          }

          // 2. Account role selector
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("oc_create_account_role_section"),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = stringResource(id = R.string.oc_create_account_type_label),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
              ),
              color = DashboardTextPrimary,
              modifier = Modifier.fillMaxWidth(),
            )

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(DashboardSoftBlueSurface)
                .padding(4.dp)
                .testTag("oc_create_role_segmented"),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              val isStudentSelected = selectedAccountType == CoordinatorAccountType.Student
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(36.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(if (isStudentSelected) OnboardingBrandBlue else Color.Transparent)
                  .clickable {
                    selectedAccountType = CoordinatorAccountType.Student
                    errorMessage = null
                  }
                  .testTag("oc_create_type_student"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(id = R.string.oc_create_type_student),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Center,
                  ),
                  color = if (isStudentSelected) PureWhite else OnboardingBodyGray,
                )
              }

              val isSupervisorSelected = selectedAccountType == CoordinatorAccountType.Supervisor
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(36.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(if (isSupervisorSelected) OnboardingBrandBlue else Color.Transparent)
                  .clickable {
                    selectedAccountType = CoordinatorAccountType.Supervisor
                    errorMessage = null
                  }
                  .testTag("oc_create_type_supervisor"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(id = R.string.oc_create_type_supervisor),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = if (isSupervisorSelected) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 13.sp,
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Center,
                  ),
                  color = if (isSupervisorSelected) PureWhite else OnboardingBodyGray,
                )
              }
            }
          }

          // 3. Account details form
          if (selectedAccountType == CoordinatorAccountType.Student) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("oc_create_student_form"),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              CoordinatorLabeledTextField(
                label = stringResource(id = R.string.oc_create_full_name_label),
                placeholder = stringResource(id = R.string.oc_create_placeholder_student_name),
                value = studentFullName,
                onValueChange = {
                  studentFullName = it
                  errorMessage = null
                },
                fieldTestTag = "oc_create_student_full_name_input",
              )

              CoordinatorLabeledTextField(
                label = stringResource(id = R.string.oc_create_email_label),
                placeholder = stringResource(id = R.string.oc_create_placeholder_student_email),
                value = studentEmail,
                onValueChange = {
                  studentEmail = it
                  errorMessage = null
                },
                fieldTestTag = "oc_create_student_email_input",
              )

              CoordinatorLabeledTextField(
                label = stringResource(id = R.string.oc_create_student_id_label),
                placeholder = stringResource(id = R.string.oc_create_placeholder_student_id),
                value = studentId,
                onValueChange = {
                  studentId = it
                  errorMessage = null
                },
                fieldTestTag = "oc_create_student_id_input",
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                CoordinatorLabeledDropdownField(
                  label = stringResource(id = R.string.oc_create_program_label),
                  selectedValue = selectedProgram,
                  options = programOptions,
                  onOptionSelected = { selectedProgram = it },
                  modifier = Modifier.weight(1f),
                  fieldTestTag = "oc_create_student_program_dropdown",
                )

                CoordinatorLabeledDropdownField(
                  label = stringResource(id = R.string.oc_create_section_label),
                  selectedValue = selectedSection,
                  options = sectionOptions,
                  onOptionSelected = { selectedSection = it },
                  modifier = Modifier.weight(1f),
                  fieldTestTag = "oc_create_student_section_dropdown",
                )
              }
            }
          } else {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("oc_create_supervisor_form"),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              CoordinatorLabeledTextField(
                label = stringResource(id = R.string.oc_create_full_name_label),
                placeholder = stringResource(id = R.string.oc_create_placeholder_supervisor_name),
                value = supervisorFullName,
                onValueChange = {
                  supervisorFullName = it
                  errorMessage = null
                },
                fieldTestTag = "oc_create_supervisor_full_name_input",
              )

              CoordinatorLabeledTextField(
                label = stringResource(id = R.string.oc_create_email_label),
                placeholder = stringResource(id = R.string.oc_create_placeholder_supervisor_email),
                value = supervisorEmail,
                onValueChange = {
                  supervisorEmail = it
                  errorMessage = null
                },
                fieldTestTag = "oc_create_supervisor_email_input",
              )

              CoordinatorLabeledDropdownField(
                label = stringResource(id = R.string.oc_create_hte_label),
                selectedValue = selectedHte,
                options = hteOptions,
                onOptionSelected = { selectedHte = it },
                modifier = Modifier.fillMaxWidth(),
                fieldTestTag = "oc_create_supervisor_hte_dropdown",
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                CoordinatorLabeledDropdownField(
                  label = stringResource(id = R.string.oc_create_department_label),
                  selectedValue = selectedDept,
                  options = deptOptions,
                  onOptionSelected = { selectedDept = it },
                  modifier = Modifier.weight(1f),
                  fieldTestTag = "oc_create_supervisor_dept_dropdown",
                )

                CoordinatorLabeledTextField(
                  label = stringResource(id = R.string.oc_create_position_label),
                  placeholder = stringResource(id = R.string.oc_create_placeholder_position),
                  value = supervisorPosition,
                  onValueChange = {
                    supervisorPosition = it
                    errorMessage = null
                  },
                  modifier = Modifier.weight(1f),
                  fieldTestTag = "oc_create_supervisor_position_input",
                )
              }
            }
          }

          // 4. Temporary password activation notice
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 54.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(DashboardSoftBlueSurface)
              .padding(horizontal = 12.dp, vertical = 10.dp)
              .testTag("oc_create_activation_notice"),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = stringResource(id = R.string.oc_create_notice_temp_title),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                lineHeight = 16.sp,
              ),
              color = DashboardTextPrimary,
              modifier = Modifier.fillMaxWidth(),
            )

            Text(
              text = stringResource(id = R.string.oc_create_notice_temp_details),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                lineHeight = 16.sp,
              ),
              color = OnboardingBodyGray,
              modifier = Modifier.fillMaxWidth(),
            )
          }

          // 5. Create account CTA button
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(OnboardingBrandBlue)
              .clickable {
                errorMessage = null
                if (selectedAccountType == CoordinatorAccountType.Student) {
                  onCreateStudentAccount(
                    studentFullName,
                    studentEmail,
                    studentId,
                    selectedProgram,
                    selectedSection,
                  ) { result ->
                    when (result) {
                      is AccountActionResult.Success -> {
                        studentFullName = ""
                        studentEmail = ""
                        studentId = ""
                      }
                      is AccountActionResult.Error -> {
                        errorMessage = result.message
                      }
                    }
                  }
                } else {
                  onCreateSupervisorAccount(
                    supervisorFullName,
                    supervisorEmail,
                    selectedHte,
                    selectedDept,
                    supervisorPosition,
                  ) { result ->
                    when (result) {
                      is AccountActionResult.Success -> {
                        supervisorFullName = ""
                        supervisorEmail = ""
                        supervisorPosition = ""
                      }
                      is AccountActionResult.Error -> {
                        errorMessage = result.message
                      }
                    }
                  }
                }
              }
              .testTag("oc_create_submit_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.oc_create_submit_cta),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 17.sp,
                textAlign = TextAlign.Center,
              ),
              color = PureWhite,
            )
          }

          // Inline validation error feedback
          errorMessage?.let { message ->
            Text(
              text = message,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center,
              ),
              color = SignInErrorRed,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("oc_create_status_message"),
            )
          }
        }
      }
    }

    // Bottom navigation pinned at the bottom (no home indicator bar)
    CoordinatorBottomNavigationBar(
      selectedTab = CoordinatorBottomTab.Accounts,
      onHomeClick = onNavigateToHome,
      onAccountsClick = onNavigateToAccounts,
      onReportsClick = onNavigateToReports,
      onProfileClick = onNavigateToProfile,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .testTag("oc_create_bottom_navigation"),
    )
  }
}

@Composable
private fun CoordinatorLabeledTextField(
  label: String,
  placeholder: String,
  value: String,
  onValueChange: (String) -> Unit,
  fieldTestTag: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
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
      modifier = Modifier.fillMaxWidth(),
    )

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(40.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(SignInInputBg)
        .border(
          width = 1.dp,
          color = SignInInputBorder,
          shape = RoundedCornerShape(12.dp),
        )
        .padding(horizontal = 12.dp)
        .testTag(fieldTestTag),
      contentAlignment = Alignment.CenterStart,
    ) {
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 13.sp,
          lineHeight = 20.sp,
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
                  lineHeight = 20.sp,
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
private fun CoordinatorLabeledDropdownField(
  label: String,
  selectedValue: String,
  options: List<String>,
  onOptionSelected: (String) -> Unit,
  fieldTestTag: String,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }

  Column(
    modifier = modifier.fillMaxWidth(),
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
      modifier = Modifier.fillMaxWidth(),
    )

    Box(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(40.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(SignInInputBg)
          .border(
            width = 1.dp,
            color = SignInInputBorder,
            shape = RoundedCornerShape(12.dp),
          )
          .clickable { expanded = true }
          .padding(horizontal = 12.dp)
          .testTag(fieldTestTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = "$selectedValue  ▾",
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 20.sp,
          ),
          color = DashboardTextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
      }

      DropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
        containerColor = PureWhite,
      ) {
        options.forEach { option ->
          DropdownMenuItem(
            text = {
              Text(
                text = option,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = if (option == selectedValue) FontWeight.SemiBold else FontWeight.Normal,
                  fontSize = 13.sp,
                  lineHeight = 18.sp,
                ),
                color = if (option == selectedValue) OnboardingBrandBlue else DashboardTextPrimary,
              )
            },
            onClick = {
              onOptionSelected(option)
              expanded = false
            },
          )
        }
      }
    }
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CoordinatorCreateStudentPreview() {
  MyApplicationTheme {
    CoordinatorCreateAccountScreen(
      initialAccountType = CoordinatorAccountType.Student,
      onCreateStudentAccount = { _, _, _, _, _, _ -> },
      onCreateSupervisorAccount = { _, _, _, _, _, _ -> },
      onNavigateToHome = {},
      onNavigateToAccounts = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
      onBackClick = {},
    )
  }
}
