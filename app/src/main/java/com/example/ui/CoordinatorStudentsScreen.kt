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
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardProgressCardBg
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBodyGray
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SignInInputBorder
import com.example.ui.theme.SupervisorCompanyLabel

private enum class CoordinatorStudentFilter {
  AllStudents,
  NeedsAttention,
}

/**
 * OC 07 / Students Screen (OJT Coordinator - Student monitoring)
 * Live Room-backed student directory with placement totals, search, and attention filters.
 */
@Composable
fun CoordinatorStudentsScreen(
  overview: CoordinatorOverviewUiState = CoordinatorOverviewUiState(),
  onNavigateToHome: () -> Unit,
  onNavigateToAccounts: () -> Unit,
  onNavigateToStudentDetails: (studentUserId: Long) -> Unit,
  onNavigateToPlacements: (studentUserId: Long?) -> Unit,
  onNavigateToReports: () -> Unit,
  onNavigateToProfile: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  var selectedFilter by rememberSaveable { mutableStateOf(CoordinatorStudentFilter.AllStudents) }
  var searchQuery by rememberSaveable { mutableStateOf("") }

  val roleFiltered = when (selectedFilter) {
    CoordinatorStudentFilter.AllStudents -> overview.students
    CoordinatorStudentFilter.NeedsAttention -> overview.students.filter { !it.isPlaced || it.progressPercent < 25 }
  }

  val query = searchQuery.trim()
  val filteredStudents = if (query.isBlank()) {
    roleFiltered
  } else {
    roleFiltered.filter { student ->
      student.fullName.contains(query, ignoreCase = true) ||
        student.studentId.contains(query, ignoreCase = true) ||
        student.program.contains(query, ignoreCase = true) ||
        (student.establishmentName?.contains(query, ignoreCase = true) == true)
    }
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("coordinator_students_root")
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
          // 1. Students heading
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("oc_students_heading"),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = stringResource(id = R.string.oc_students_page_title),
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
                .testTag("oc_students_title"),
            )

            Text(
              text = stringResource(id = R.string.oc_students_page_subtitle),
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

          // 2. Live placement totals card
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 86.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(DashboardProgressCardBg)
              .padding(horizontal = 18.dp, vertical = 16.dp)
              .testTag("oc_students_placement_totals_card"),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            PlacementStatMetric(
              count = overview.totalStudents.toString(),
              label = stringResource(id = R.string.oc_students_total_label),
              modifier = Modifier.weight(1f),
            )

            PlacementStatMetric(
              count = overview.placedStudentsCount.toString(),
              label = stringResource(id = R.string.oc_students_placed_label),
              modifier = Modifier.weight(1f),
            )

            PlacementStatMetric(
              count = overview.unassignedStudentsCount.toString(),
              label = stringResource(id = R.string.oc_students_unassigned_label),
              modifier = Modifier.weight(1f),
            )
          }

          // 3. Student filters segmented tabs
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(DashboardSoftBlueSurface)
              .padding(4.dp)
              .testTag("oc_students_filter_tabs"),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            val isAllSelected = selectedFilter == CoordinatorStudentFilter.AllStudents
            Box(
              modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (isAllSelected) PureWhite else Color.Transparent)
                .clickable { selectedFilter = CoordinatorStudentFilter.AllStudents }
                .testTag("oc_students_tab_all"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(id = R.string.oc_students_filter_all),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 15.sp,
                  textAlign = TextAlign.Center,
                ),
                color = if (isAllSelected) OnboardingBrandBlue else OnboardingBodyGray,
              )
            }

            val isAttentionSelected = selectedFilter == CoordinatorStudentFilter.NeedsAttention
            Box(
              modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (isAttentionSelected) PureWhite else Color.Transparent)
                .clickable { selectedFilter = CoordinatorStudentFilter.NeedsAttention }
                .testTag("oc_students_tab_attention"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(id = R.string.oc_students_filter_attention),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 15.sp,
                  textAlign = TextAlign.Center,
                ),
                color = if (isAttentionSelected) OnboardingBrandBlue else OnboardingBodyGray,
              )
            }
          }

          // 4. Search students input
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
              .testTag("oc_students_search_input"),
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
                .testTag("oc_students_search_text_field"),
              decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                  if (searchQuery.isEmpty()) {
                    Text(
                      text = stringResource(id = R.string.oc_students_search_placeholder),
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

          // 5. Live student monitoring cards
          if (filteredStudents.isEmpty()) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 76.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(horizontal = 16.dp, vertical = 18.dp)
                .testTag("oc_students_empty_state"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(id = R.string.oc_students_empty_search),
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
          } else {
            filteredStudents.forEach { student ->
              CoordinatorStudentRow(
                student = student,
                onClick = {
                  if (!student.isPlaced) {
                    onNavigateToPlacements(student.userId)
                  } else {
                    onNavigateToStudentDetails(student.userId)
                  }
                },
                modifier = Modifier.testTag("oc_student_row_${student.userId}"),
              )
            }
          }

          // 6. Manage placements link
          Text(
            text = stringResource(id = R.string.oc_students_manage_placements),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
              lineHeight = 18.sp,
            ),
            color = OnboardingBrandBlue,
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .clickable {
                val firstUnassigned = overview.students.firstOrNull { !it.isPlaced }
                onNavigateToPlacements(firstUnassigned?.userId ?: overview.students.firstOrNull()?.userId)
              }
              .padding(vertical = 4.dp)
              .testTag("oc_students_manage_placements_link"),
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
        .testTag("oc_students_bottom_navigation"),
    )
  }
}

@Composable
private fun PlacementStatMetric(
  count: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Text(
      text = count,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 34.sp,
      ),
      color = PureWhite,
    )

    Text(
      text = label,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 18.sp,
      ),
      color = SupervisorCompanyLabel,
    )
  }
}

@Composable
private fun CoordinatorStudentRow(
  student: StudentAccountItem,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val detailText = if (student.isPlaced) {
    "${student.establishmentName} · ${student.completedHours} / ${student.requiredHours} h"
  } else {
    "No establishment assigned"
  }
  val statusText = if (student.isPlaced) "${student.progressPercent}% ›" else "Assign ›"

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
        text = student.fullName,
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
        text = detailText,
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
      text = statusText,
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
private fun CoordinatorStudentsScreenPreview() {
  MyApplicationTheme {
    CoordinatorStudentsScreen(
      onNavigateToHome = {},
      onNavigateToAccounts = {},
      onNavigateToStudentDetails = {},
      onNavigateToPlacements = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
      onBackClick = {},
    )
  }
}
