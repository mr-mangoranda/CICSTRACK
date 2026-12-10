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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CoordinatorOverviewUiState
import com.example.data.StudentAccountItem
import com.example.data.SupervisorAccountItem
import com.example.data.local.AccountStatuses
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBodyGray
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SignInInputBorder

private enum class CoordinatorDirectoryRole {
  Students,
  Supervisors,
}

/**
 * OC 04 / Accounts Screen (OJT Coordinator)
 * Live Room-backed student and supervisor directory with instant search and account management actions.
 */
@Composable
fun CoordinatorAccountsScreen(
  overview: CoordinatorOverviewUiState = CoordinatorOverviewUiState(),
  onNavigateToHome: () -> Unit,
  onNavigateToCreateAccount: (CoordinatorAccountType) -> Unit,
  onNavigateToPlacements: (Long) -> Unit,
  onResetTemporaryPassword: (Long) -> Unit,
  onDeleteAccount: (Long) -> Unit,
  onNavigateToReports: () -> Unit,
  onNavigateToProfile: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  var selectedRole by rememberSaveable { mutableStateOf(CoordinatorDirectoryRole.Students) }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedStudentForManage by remember { mutableStateOf<StudentAccountItem?>(null) }
  var selectedSupervisorForManage by remember { mutableStateOf<SupervisorAccountItem?>(null) }

  val statusActive = stringResource(id = R.string.oc_accounts_status_active)
  val statusInvited = stringResource(id = R.string.oc_accounts_status_invited)

  val query = searchQuery.trim()
  val filteredStudents = if (query.isBlank()) {
    overview.students
  } else {
    overview.students.filter { student ->
      student.fullName.contains(query, ignoreCase = true) ||
        student.studentId.contains(query, ignoreCase = true) ||
        student.email.contains(query, ignoreCase = true) ||
        student.program.contains(query, ignoreCase = true)
    }
  }

  val filteredSupervisors = if (query.isBlank()) {
    overview.supervisors
  } else {
    overview.supervisors.filter { sup ->
      sup.fullName.contains(query, ignoreCase = true) ||
        sup.email.contains(query, ignoreCase = true) ||
        sup.establishmentName.contains(query, ignoreCase = true) ||
        sup.department.contains(query, ignoreCase = true)
    }
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("coordinator_accounts_root")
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
          // 1. Accounts heading
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("oc_accounts_heading"),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = stringResource(id = R.string.oc_accounts_page_title),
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
                .testTag("oc_accounts_title"),
            )

            Text(
              text = stringResource(id = R.string.oc_accounts_page_subtitle),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
              ),
              color = OnboardingBodyGray,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("oc_accounts_subtitle"),
            )
          }

          // 2. Live account totals bar
          val activeLabel = if (overview.activeAccountCount == 1) {
            "1 active account"
          } else {
            "${overview.activeAccountCount} active accounts"
          }
          val invitedLabel = if (overview.invitedAccountCount == 1) {
            "1 invitation pending"
          } else {
            "${overview.invitedAccountCount} invitations pending"
          }
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 46.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(PureWhite)
              .padding(14.dp)
              .testTag("oc_accounts_totals_bar"),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = activeLabel,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 18.sp,
              ),
              color = DashboardTextPrimary,
              modifier = Modifier.weight(1f),
            )

            Text(
              text = invitedLabel,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 18.sp,
              ),
              color = OnboardingBrandBlue,
              modifier = Modifier.weight(1f),
            )
          }

          // 3. Directory roles segmented tabs with live counts
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(DashboardSoftBlueSurface)
              .padding(4.dp)
              .testTag("oc_accounts_role_tabs"),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            val isStudentsSelected = selectedRole == CoordinatorDirectoryRole.Students
            Box(
              modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (isStudentsSelected) OnboardingBrandBlue else Color.Transparent)
                .clickable { selectedRole = CoordinatorDirectoryRole.Students }
                .testTag("oc_accounts_tab_students"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "Students · ${overview.totalStudents}",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 15.sp,
                  textAlign = TextAlign.Center,
                ),
                color = if (isStudentsSelected) PureWhite else OnboardingBodyGray,
              )
            }

            val isSupervisorsSelected = selectedRole == CoordinatorDirectoryRole.Supervisors
            Box(
              modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (isSupervisorsSelected) OnboardingBrandBlue else Color.Transparent)
                .clickable { selectedRole = CoordinatorDirectoryRole.Supervisors }
                .testTag("oc_accounts_tab_supervisors"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "Supervisors · ${overview.totalSupervisors}",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 15.sp,
                  textAlign = TextAlign.Center,
                ),
                color = if (isSupervisorsSelected) PureWhite else OnboardingBodyGray,
              )
            }
          }

          // 4. Search accounts input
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
              .padding(horizontal = 14.dp)
              .testTag("oc_accounts_search_input"),
            contentAlignment = Alignment.CenterStart,
          ) {
            BasicTextField(
              value = searchQuery,
              onValueChange = { searchQuery = it },
              singleLine = true,
              textStyle = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = DashboardTextPrimary,
              ),
              cursorBrush = SolidColor(OnboardingBrandBlue),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("oc_accounts_search_text_field"),
              decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                  if (searchQuery.isEmpty()) {
                    Text(
                      text = stringResource(
                        id = if (selectedRole == CoordinatorDirectoryRole.Students) {
                          R.string.oc_accounts_search_placeholder
                        } else {
                          R.string.oc_accounts_search_supervisor_placeholder
                        }
                      ),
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

          // 5. Live directory rows
          if (selectedRole == CoordinatorDirectoryRole.Students) {
            if (filteredStudents.isEmpty()) {
              AccountsEmptySearchCard()
            } else {
              filteredStudents.forEach { student ->
                CoordinatorDirectoryAccountRow(
                  name = student.fullName,
                  detail = "${student.studentId} · ${student.program}",
                  statusLabel = if (student.accountStatus == AccountStatuses.ACTIVE) statusActive else statusInvited,
                  onClick = { selectedStudentForManage = student },
                  modifier = Modifier.testTag("oc_account_row_student_${student.userId}"),
                )
              }
            }
          } else {
            if (filteredSupervisors.isEmpty()) {
              AccountsEmptySearchCard()
            } else {
              filteredSupervisors.forEach { supervisor ->
                val internWord = if (supervisor.assignedInternCount == 1) "intern" else "interns"
                CoordinatorDirectoryAccountRow(
                  name = supervisor.fullName,
                  detail = "${supervisor.establishmentName} · ${supervisor.assignedInternCount} $internWord",
                  statusLabel = if (supervisor.accountStatus == AccountStatuses.ACTIVE) statusActive else statusInvited,
                  onClick = { selectedSupervisorForManage = supervisor },
                  modifier = Modifier.testTag("oc_account_row_supervisor_${supervisor.userId}"),
                )
              }
            }
          }

          // 6. Create account action button
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(OnboardingBrandBlue)
              .clickable {
                val targetRole = if (selectedRole == CoordinatorDirectoryRole.Supervisors) {
                  CoordinatorAccountType.Supervisor
                } else {
                  CoordinatorAccountType.Student
                }
                onNavigateToCreateAccount(targetRole)
              }
              .testTag("oc_accounts_create_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.oc_accounts_create_cta),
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

    // Bottom navigation pinned at the bottom (no home indicator bar)
    CoordinatorBottomNavigationBar(
      selectedTab = CoordinatorBottomTab.Accounts,
      onHomeClick = onNavigateToHome,
      onAccountsClick = {},
      onReportsClick = onNavigateToReports,
      onProfileClick = onNavigateToProfile,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .testTag("oc_accounts_bottom_navigation"),
    )

    selectedStudentForManage?.let { student ->
      CoordinatorAccountManageDialog(
        student = student,
        onResetTemporaryPassword = onResetTemporaryPassword,
        onAssignPlacement = { onNavigateToPlacements(it.userId) },
        onDeleteAccount = onDeleteAccount,
        onDismiss = { selectedStudentForManage = null },
      )
    }

    selectedSupervisorForManage?.let { supervisor ->
      CoordinatorAccountManageDialog(
        supervisor = supervisor,
        onResetTemporaryPassword = onResetTemporaryPassword,
        onDeleteAccount = onDeleteAccount,
        onDismiss = { selectedSupervisorForManage = null },
      )
    }
  }
}

@Composable
private fun AccountsEmptySearchCard() {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 76.dp)
      .clip(RoundedCornerShape(20.dp))
      .background(PureWhite)
      .padding(horizontal = 16.dp, vertical = 18.dp)
      .testTag("oc_accounts_empty_state"),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = stringResource(id = R.string.oc_accounts_empty_search),
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        textAlign = TextAlign.Center,
      ),
      color = OnboardingBodyGray,
    )
  }
}

@Composable
private fun CoordinatorDirectoryAccountRow(
  name: String,
  detail: String,
  statusLabel: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 76.dp)
      .clip(RoundedCornerShape(20.dp))
      .background(PureWhite)
      .clickable(onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = name,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
          lineHeight = 20.sp,
        ),
        color = DashboardTextPrimary,
        modifier = Modifier.fillMaxWidth(),
      )

      Text(
        text = detail,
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

    Text(
      text = statusLabel,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 16.sp,
      ),
      color = OnboardingBrandBlue,
    )
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CoordinatorAccountsScreenPreview() {
  MyApplicationTheme {
    CoordinatorAccountsScreen(
      onNavigateToHome = {},
      onNavigateToCreateAccount = {},
      onNavigateToPlacements = {},
      onResetTemporaryPassword = {},
      onDeleteAccount = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
      onBackClick = {},
    )
  }
}
