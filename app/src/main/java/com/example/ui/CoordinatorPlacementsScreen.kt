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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CoordinatorOverviewUiState
import com.example.data.EstablishmentActionResult
import com.example.data.PlacementAssignResult
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardProgressCardBg
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBodyGray
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SignInErrorRed
import com.example.ui.theme.SignInInputBorder
import com.example.ui.theme.SupervisorCompanyLabel

/**
 * OC 09 / Placements Screen (OJT Coordinator - Manage placements)
 * Live Room-backed student, HTE, and supervisor matching with Partner HTE management
 * and editable per-student required OJT hours.
 */
@Composable
fun CoordinatorPlacementsScreen(
  overview: CoordinatorOverviewUiState = CoordinatorOverviewUiState(),
  preselectedStudentUserId: Long? = null,
  onAssignPlacement: (
    studentUserId: Long,
    establishmentId: Long,
    supervisorUserId: Long?,
    startDate: String,
    endDate: String,
    requiredHours: Int?,
    onResult: (PlacementAssignResult) -> Unit,
  ) -> Unit,
  onSaveEstablishment: (
    establishmentId: Long?,
    name: String,
    address: String,
    defaultDepartment: String,
    onResult: (EstablishmentActionResult) -> Unit,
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

  // Sort unassigned students first so coordinators can place them quickly.
  val orderedStudents = remember(overview.students) {
    overview.students.sortedBy { it.isPlaced }
  }

  var selectedStudentId by rememberSaveable(preselectedStudentUserId) {
    mutableStateOf(
      preselectedStudentUserId
        ?: orderedStudents.firstOrNull { !it.isPlaced }?.userId
        ?: orderedStudents.firstOrNull()?.userId
    )
  }

  // Keep selected student valid if data loads asynchronously or after deletion.
  LaunchedEffect(orderedStudents) {
    if (orderedStudents.isNotEmpty() && orderedStudents.none { it.userId == selectedStudentId }) {
      selectedStudentId = orderedStudents.firstOrNull { !it.isPlaced }?.userId
        ?: orderedStudents.first().userId
    }
  }

  val selectedStudent = orderedStudents.firstOrNull { it.userId == selectedStudentId }
  val establishments = overview.establishments
  var selectedHteId by rememberSaveable { mutableStateOf<Long?>(null) }

  LaunchedEffect(establishments, selectedStudent?.establishmentId) {
    if (establishments.isNotEmpty()) {
      val preferred = selectedStudent?.establishmentId
      if (preferred != null && establishments.any { it.id == preferred }) {
        selectedHteId = preferred
      } else if (selectedHteId == null || establishments.none { it.id == selectedHteId }) {
        selectedHteId = establishments.first().id
      }
    }
  }

  val selectedHte = establishments.firstOrNull { it.id == selectedHteId } ?: establishments.firstOrNull()

  val matchingSupervisors = remember(overview.supervisors, selectedHte?.id) {
    val forHte = overview.supervisors.filter { it.establishmentId == selectedHte?.id }
    if (forHte.isNotEmpty()) forHte else overview.supervisors
  }

  var selectedSupervisorId by rememberSaveable { mutableStateOf<Long?>(null) }
  LaunchedEffect(matchingSupervisors, selectedStudent?.supervisorUserId) {
    val preferredSup = selectedStudent?.supervisorUserId
    selectedSupervisorId = when {
      preferredSup != null && matchingSupervisors.any { it.userId == preferredSup } -> preferredSup
      selectedSupervisorId != null && matchingSupervisors.any { it.userId == selectedSupervisorId } -> selectedSupervisorId
      else -> matchingSupervisors.firstOrNull()?.userId
    }
  }

  val selectedSupervisor = matchingSupervisors.firstOrNull { it.userId == selectedSupervisorId }

  val defaultStartDate = stringResource(id = R.string.oc_placements_start_date_default)
  val defaultEndDate = stringResource(id = R.string.oc_placements_end_date_default)
  var startDate by rememberSaveable(selectedStudent?.userId) {
    mutableStateOf(selectedStudent?.startDate ?: defaultStartDate)
  }
  var endDate by rememberSaveable(selectedStudent?.userId) {
    mutableStateOf(selectedStudent?.endDate ?: defaultEndDate)
  }
  var requiredHoursText by rememberSaveable(selectedStudent?.userId, selectedStudent?.requiredHours) {
    mutableStateOf(
      (selectedStudent?.requiredHours ?: overview.settings.defaultRequiredHours).toString()
    )
  }

  var studentMenuExpanded by remember { mutableStateOf(false) }
  var showEstablishmentsDialog by rememberSaveable { mutableStateOf(false) }
  var feedbackMessage by rememberSaveable { mutableStateOf<String?>(null) }
  var isErrorFeedback by rememberSaveable { mutableStateOf(false) }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("coordinator_placements_root")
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
          // 1. Placement heading
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("oc_placements_heading"),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = stringResource(id = R.string.oc_placements_page_title),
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
                .testTag("oc_placements_title"),
            )

            Text(
              text = stringResource(id = R.string.oc_placements_page_subtitle),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
              ),
              color = OnboardingBodyGray,
              modifier = Modifier.fillMaxWidth(),
            )
          }

          // 2. Live unassigned priority card
          val priorityTitle = if (overview.unassignedStudentsCount == 0) {
            stringResource(id = R.string.oc_placements_all_placed_title)
          } else if (overview.unassignedStudentsCount == 1) {
            "1 student needs a placement"
          } else {
            "${overview.unassignedStudentsCount} students need a placement"
          }
          val prioritySummary = if (overview.unassignedStudentsCount == 0) {
            stringResource(id = R.string.oc_placements_all_placed_summary)
          } else {
            "${overview.placedStudentsCount} of ${overview.totalStudents} students are already placed."
          }

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 70.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(DashboardProgressCardBg)
              .padding(horizontal = 18.dp, vertical = 14.dp)
              .testTag("oc_placements_priority_card"),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = priorityTitle,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                lineHeight = 20.sp,
              ),
              color = PureWhite,
            )

            Text(
              text = prioritySummary,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                lineHeight = 16.sp,
              ),
              color = SupervisorCompanyLabel,
            )
          }

          // 3. Interactive Student to assign selector card
          Box(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 76.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .clickable(enabled = orderedStudents.isNotEmpty()) { studentMenuExpanded = true }
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .testTag("oc_placements_selected_student_card"),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = selectedStudent?.fullName ?: "No students available",
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                  ),
                  color = DashboardTextPrimary,
                )

                Text(
                  text = selectedStudent?.let {
                    "${it.studentId} · ${it.program}"
                  } ?: "Create a student account first",
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                  ),
                  color = OnboardingBodyGray,
                )
              }

              Text(
                text = if (selectedStudent?.isPlaced == true) "Placed ▾" else "Selected ▾",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 11.sp,
                  lineHeight = 16.sp,
                ),
                color = OnboardingBrandBlue,
              )
            }

            DropdownMenu(
              expanded = studentMenuExpanded,
              onDismissRequest = { studentMenuExpanded = false },
              containerColor = PureWhite,
            ) {
              orderedStudents.forEach { student ->
                val tag = if (student.isPlaced) "Placed" else "Unassigned"
                DropdownMenuItem(
                  text = {
                    Column {
                      Text(
                        text = student.fullName,
                        style = TextStyle(
                          fontFamily = InterFontFamily,
                          fontWeight = if (student.userId == selectedStudent?.userId) FontWeight.SemiBold else FontWeight.Normal,
                          fontSize = 13.sp,
                        ),
                        color = if (student.userId == selectedStudent?.userId) OnboardingBrandBlue else DashboardTextPrimary,
                      )
                      Text(
                        text = "${student.studentId} · $tag",
                        style = TextStyle(
                          fontFamily = InterFontFamily,
                          fontWeight = FontWeight.Normal,
                          fontSize = 11.sp,
                        ),
                        color = OnboardingBodyGray,
                      )
                    }
                  },
                  onClick = {
                    selectedStudentId = student.userId
                    feedbackMessage = null
                    studentMenuExpanded = false
                  },
                )
              }
            }
          }

          // 4. Live Host training establishment select field + Manage Partner HTEs action
          PlacementSelectField(
            label = stringResource(id = R.string.oc_placements_hte_label),
            trailingActionLabel = stringResource(id = R.string.oc_hte_manage_cta),
            onTrailingActionClick = { showEstablishmentsDialog = true },
            trailingActionTestTag = "oc_placements_manage_htes_button",
            selectedValue = selectedHte?.name ?: "No establishments",
            options = establishments.map { it.name },
            onOptionSelected = { pickedName ->
              val found = establishments.firstOrNull { it.name == pickedName }
              if (found != null) {
                selectedHteId = found.id
                feedbackMessage = null
              }
            },
            fieldTestTag = "oc_placements_hte_dropdown",
          )

          // 5. Live Site supervisor select field
          PlacementSelectField(
            label = stringResource(id = R.string.oc_placements_supervisor_label),
            selectedValue = selectedSupervisor?.fullName ?: "No supervisors available",
            options = matchingSupervisors.map { it.fullName },
            onOptionSelected = { pickedName ->
              val found = matchingSupervisors.firstOrNull { it.fullName == pickedName }
              if (found != null) {
                selectedSupervisorId = found.userId
                feedbackMessage = null
              }
            },
            fieldTestTag = "oc_placements_supervisor_dropdown",
          )

          // 6. Training dates row
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("oc_placements_dates_row"),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            PlacementDateField(
              label = stringResource(id = R.string.oc_placements_start_date_label),
              value = startDate,
              onValueChange = {
                startDate = it
                feedbackMessage = null
              },
              modifier = Modifier.weight(1f),
              fieldTestTag = "oc_placements_start_date_input",
            )

            PlacementDateField(
              label = stringResource(id = R.string.oc_placements_end_date_label),
              value = endDate,
              onValueChange = {
                endDate = it
                feedbackMessage = null
              },
              modifier = Modifier.weight(1f),
              fieldTestTag = "oc_placements_end_date_input",
            )
          }

          // 7. Editable Required OJT hours field
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = stringResource(id = R.string.oc_placements_required_hours_label),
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
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(PureWhite)
                .border(
                  width = 1.dp,
                  color = SignInInputBorder,
                  shape = RoundedCornerShape(12.dp),
                )
                .padding(horizontal = 12.dp)
                .testTag("oc_placements_required_hours_input"),
              contentAlignment = Alignment.CenterStart,
            ) {
              BasicTextField(
                value = requiredHoursText,
                onValueChange = { raw ->
                  requiredHoursText = raw.filter { it.isDigit() }.take(4)
                  feedbackMessage = null
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 13.sp,
                  lineHeight = 18.sp,
                  color = DashboardTextPrimary,
                ),
                cursorBrush = SolidColor(OnboardingBrandBlue),
                modifier = Modifier.fillMaxWidth(),
              )
            }

            Text(
              text = stringResource(id = R.string.oc_placements_required_hours_hint),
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

          // 8. Assign placement CTA button
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(OnboardingBrandBlue)
              .clickable {
                val student = selectedStudent
                val hte = selectedHte
                val parsedHours = requiredHoursText.toIntOrNull()
                when {
                  student == null || hte == null -> {
                    isErrorFeedback = true
                    feedbackMessage = "Please select a student and establishment."
                  }
                  parsedHours == null || parsedHours !in 40..2000 -> {
                    isErrorFeedback = true
                    feedbackMessage = "Required OJT hours must be between 40 and 2000."
                  }
                  else -> {
                    onAssignPlacement(
                      student.userId,
                      hte.id,
                      selectedSupervisor?.userId,
                      startDate,
                      endDate,
                      parsedHours,
                    ) { result ->
                      when (result) {
                        is PlacementAssignResult.Success -> {
                          isErrorFeedback = false
                          feedbackMessage = result.confirmationMessage
                        }
                        is PlacementAssignResult.Error -> {
                          isErrorFeedback = true
                          feedbackMessage = result.message
                        }
                      }
                    }
                  }
                }
              }
              .testTag("oc_placements_assign_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.oc_placements_assign_cta),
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

          feedbackMessage?.let { message ->
            Text(
              text = message,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center,
              ),
              color = if (isErrorFeedback) SignInErrorRed else OnboardingBrandBlue,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("oc_placements_confirmation_text"),
            )
          }

          // 9. Supervisor access note
          Text(
            text = stringResource(id = R.string.oc_placements_supervisor_note),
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
        .testTag("oc_placements_bottom_navigation"),
    )

    if (showEstablishmentsDialog) {
      CoordinatorEstablishmentsDialog(
        establishments = establishments,
        onSaveEstablishment = onSaveEstablishment,
        onEstablishmentSaved = { savedId ->
          selectedHteId = savedId
          feedbackMessage = null
        },
        onDismiss = { showEstablishmentsDialog = false },
      )
    }
  }
}

@Composable
private fun PlacementSelectField(
  label: String,
  selectedValue: String,
  options: List<String>,
  onOptionSelected: (String) -> Unit,
  fieldTestTag: String,
  modifier: Modifier = Modifier,
  trailingActionLabel: String? = null,
  onTrailingActionClick: (() -> Unit)? = null,
  trailingActionTestTag: String? = null,
) {
  var expanded by remember { mutableStateOf(false) }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(6.dp),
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
          fontWeight = FontWeight.Medium,
          fontSize = 12.sp,
          lineHeight = 16.sp,
        ),
        color = DashboardTextPrimary,
      )

      if (trailingActionLabel != null && onTrailingActionClick != null) {
        Text(
          text = trailingActionLabel,
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            lineHeight = 16.sp,
          ),
          color = OnboardingBrandBlue,
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onTrailingActionClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .then(
              if (trailingActionTestTag != null) Modifier.testTag(trailingActionTestTag) else Modifier
            ),
        )
      }
    }

    Box(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(44.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(PureWhite)
          .border(
            width = 1.dp,
            color = SignInInputBorder,
            shape = RoundedCornerShape(12.dp),
          )
          .clickable(enabled = options.isNotEmpty()) { expanded = true }
          .padding(horizontal = 12.dp)
          .testTag(fieldTestTag),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "$selectedValue  ▾",
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 18.sp,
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

@Composable
private fun PlacementDateField(
  label: String,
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
        .height(44.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(PureWhite)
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
          lineHeight = 18.sp,
          color = DashboardTextPrimary,
        ),
        cursorBrush = SolidColor(OnboardingBrandBlue),
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CoordinatorPlacementsScreenPreview() {
  MyApplicationTheme {
    CoordinatorPlacementsScreen(
      onAssignPlacement = { _, _, _, _, _, _, _ -> },
      onNavigateToHome = {},
      onNavigateToAccounts = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
      onBackClick = {},
    )
  }
}
