package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import com.example.data.SupervisorInternItem
import com.example.data.SupervisorOverviewUiState
import com.example.ui.theme.AttendancePendingBadgeBg
import com.example.ui.theme.AttendancePendingBadgeText
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.HistoryPresentBadgeBg
import com.example.ui.theme.HistoryPresentBadgeText
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBodyGray
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite

private enum class SupervisorInternTab {
  Active,
  Completed,
}

/**
 * SS 06 / Interns Screen (Site Supervisor)
 * Live Room-backed directory of all interns placed at the supervisor's establishment,
 * featuring real-time search and Active / Completed tab filtering.
 */
@Composable
fun SupervisorInternsScreen(
  overview: SupervisorOverviewUiState = SupervisorOverviewUiState(),
  onNavigateToHome: () -> Unit,
  onNavigateToAttendanceQueue: () -> Unit,
  onNavigateToInternDetails: (studentUserId: Long) -> Unit,
  onNavigateToReports: () -> Unit,
  onNavigateToProfile: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedTab by rememberSaveable { mutableStateOf(SupervisorInternTab.Active) }

  val activeList = overview.activeInterns
  val completedList = overview.completedInterns
  val baseList = if (selectedTab == SupervisorInternTab.Active) activeList else completedList
  val trimmedQuery = searchQuery.trim()
  val filteredInterns = if (trimmedQuery.isEmpty()) {
    baseList
  } else {
    baseList.filter { intern ->
      intern.fullName.contains(trimmedQuery, ignoreCase = true) ||
        intern.studentId.contains(trimmedQuery, ignoreCase = true) ||
        intern.program.contains(trimmedQuery, ignoreCase = true)
    }
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("supervisor_interns_root")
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
          // 0. Page title
          Text(
            text = stringResource(id = R.string.ss_interns_page_title),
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
              .testTag("ss_interns_title"),
          )

          // 1. Subtitle
          Text(
            text = "${overview.establishmentName} · ${stringResource(id = R.string.ss_interns_page_subtitle)}",
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 12.sp,
              lineHeight = 17.sp,
            ),
            color = OnboardingBodyGray,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 17.dp)
              .testTag("ss_interns_subtitle"),
          )

          // 2. Live search interns box
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(horizontal = 15.dp)
              .testTag("ss_interns_search_box"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                .weight(1f)
                .testTag("ss_interns_search_input"),
              decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                  if (searchQuery.isEmpty()) {
                    Text(
                      text = stringResource(id = R.string.ss_interns_search_placeholder),
                      style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = OnboardingBodyGray,
                      ),
                    )
                  }
                  innerTextField()
                }
              },
            )

            if (searchQuery.isNotEmpty()) {
              Text(
                text = "Clear",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                ),
                color = OnboardingBrandBlue,
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .clickable { searchQuery = "" }
                  .padding(horizontal = 6.dp, vertical = 4.dp)
                  .testTag("ss_interns_clear_search_button"),
              )
            }
          }

          // 3. Active / Completed tabs with live counts
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(DashboardSoftBlueSurface)
              .padding(4.dp)
              .testTag("ss_interns_filter_tabs"),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            val isActiveTab = selectedTab == SupervisorInternTab.Active
            Box(
              modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(if (isActiveTab) PureWhite else DashboardSoftBlueSurface)
                .clickable { selectedTab = SupervisorInternTab.Active }
                .padding(7.dp)
                .testTag("ss_interns_tab_active"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "Active (${activeList.size})",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                  textAlign = TextAlign.Center,
                ),
                color = if (isActiveTab) OnboardingBrandBlue else OnboardingBodyGray,
              )
            }

            val isCompletedTab = selectedTab == SupervisorInternTab.Completed
            Box(
              modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(if (isCompletedTab) PureWhite else DashboardSoftBlueSurface)
                .clickable { selectedTab = SupervisorInternTab.Completed }
                .padding(7.dp)
                .testTag("ss_interns_tab_completed"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "Completed (${completedList.size})",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                  textAlign = TextAlign.Center,
                ),
                color = if (isCompletedTab) OnboardingBrandBlue else OnboardingBodyGray,
              )
            }
          }

          // 4. Live intern cards or clean empty state
          if (filteredInterns.isEmpty()) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(20.dp)
                .testTag("ss_interns_empty_card"),
              verticalArrangement = Arrangement.spacedBy(10.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              val emptyMessage = when {
                overview.interns.isEmpty() -> stringResource(id = R.string.ss_interns_empty_none)
                trimmedQuery.isNotEmpty() -> stringResource(id = R.string.ss_interns_empty_active)
                selectedTab == SupervisorInternTab.Completed ->
                  stringResource(id = R.string.ss_interns_empty_completed)
                else -> stringResource(id = R.string.ss_interns_empty_active)
              }
              Text(
                text = emptyMessage,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 13.sp,
                  lineHeight = 19.sp,
                  textAlign = TextAlign.Center,
                ),
                color = OnboardingBodyGray,
              )
              if (trimmedQuery.isNotEmpty()) {
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(DashboardSoftBlueSurface)
                    .clickable { searchQuery = "" }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("ss_interns_empty_clear_button"),
                ) {
                  Text(
                    text = stringResource(id = R.string.ss_interns_clear_search),
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 12.sp,
                    ),
                    color = OnboardingBrandBlue,
                  )
                }
              }
            }
          } else {
            filteredInterns.forEach { intern ->
              InternProgressCard(
                intern = intern,
                progressLabel = stringResource(id = R.string.ss_interns_ojt_progress_label),
                onClick = { onNavigateToInternDetails(intern.userId) },
                testTag = "ss_intern_card_${intern.userId}",
              )
            }

            // Live summary footer
            Text(
              text = "Showing ${filteredInterns.size} of ${baseList.size} " +
                (if (selectedTab == SupervisorInternTab.Active) "active" else "completed") +
                if (baseList.size == 1) " intern" else " interns",
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 17.sp,
              ),
              color = OnboardingBodyGray,
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp)
                .testTag("ss_interns_count_footer"),
            )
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
        .testTag("ss_interns_bottom_navigation"),
    )
  }
}

@Composable
private fun InternProgressCard(
  intern: SupervisorInternItem,
  progressLabel: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 139.dp)
      .clip(RoundedCornerShape(20.dp))
      .background(PureWhite)
      .clickable(onClick = onClick)
      .padding(horizontal = 18.dp, vertical = 16.dp)
      .testTag(testTag),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "${intern.fullName}  →",
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 16.sp,
          lineHeight = 22.sp,
        ),
        color = DashboardTextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )

      val badgeBg = when {
        intern.isEvaluated -> HistoryPresentBadgeBg
        intern.hasDraftEvaluation -> DashboardSoftBlueSurface
        else -> AttendancePendingBadgeBg
      }
      val badgeText = when {
        intern.isEvaluated -> HistoryPresentBadgeText
        intern.hasDraftEvaluation -> OnboardingBrandBlue
        else -> AttendancePendingBadgeText
      }
      val badgeLabel = when {
        intern.isEvaluated -> "Evaluated"
        intern.hasDraftEvaluation -> "Draft"
        else -> "Eval due"
      }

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
            lineHeight = 14.sp,
          ),
          color = badgeText,
        )
      }
    }

    Text(
      text = "${intern.program} · ID ${intern.studentId}",
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 15.sp,
      ),
      color = OnboardingBodyGray,
      modifier = Modifier.fillMaxWidth(),
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 17.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = progressLabel,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 12.sp,
          lineHeight = 17.sp,
        ),
        color = OnboardingBodyGray,
      )

      Text(
        text = intern.hoursText,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.sp,
          lineHeight = 17.sp,
        ),
        color = DashboardTextPrimary,
      )
    }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(6.dp)
        .clip(RoundedCornerShape(3.dp))
        .background(DashboardSoftBlueSurface),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth(intern.progressFraction.coerceIn(0.03f, 1f))
          .height(6.dp)
          .clip(RoundedCornerShape(3.dp))
          .background(OnboardingBrandBlue),
      )
    }

    Text(
      text = intern.cardStatusLine,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
      ),
      color = OnboardingBrandBlue,
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SupervisorInternsScreenPreview() {
  MyApplicationTheme {
    SupervisorInternsScreen(
      overview = SupervisorOverviewUiState(
        establishmentName = "Tech Solutions Inc.",
        interns = listOf(
          SupervisorInternItem(
            userId = 1L,
            fullName = "Juan Dela Cruz",
            email = "juan@msu.edu.ph",
            studentId = "202435917",
            program = "BS Information Technology",
            section = "4A",
            completedHours = 120,
            requiredHours = 480,
            pendingAttendanceCount = 1,
            evaluationCompleted = true,
            evaluationScore = 4.7f,
          ),
        ),
      ),
      onNavigateToHome = {},
      onNavigateToAttendanceQueue = {},
      onNavigateToInternDetails = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
      onBackClick = {},
    )
  }
}
