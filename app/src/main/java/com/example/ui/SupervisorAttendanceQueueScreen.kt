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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.AttendanceDateUtils
import com.example.data.SupervisorAttendanceRecordItem
import com.example.data.SupervisorOverviewUiState
import com.example.data.local.AttendanceStatuses
import com.example.ui.theme.AttendancePendingBadgeBg
import com.example.ui.theme.AttendancePendingBadgeText
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardCheckInGreen
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.HistoryPresentBadgeBg
import com.example.ui.theme.HistoryPresentBadgeText
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBodyGray
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SignInInputBorder

/**
 * SS 04 / Attendance queue Screen (Site Supervisor)
 * Live Room-backed Pending & Approved tabs with optional date filtering across all interns
 * placed at the supervisor's establishment.
 */
@Composable
fun SupervisorAttendanceQueueScreen(
  overview: SupervisorOverviewUiState = SupervisorOverviewUiState(),
  feedbackBanner: String? = null,
  onDismissFeedback: () -> Unit = {},
  onNavigateToHome: () -> Unit,
  onNavigateToReviewRecord: (recordId: Long) -> Unit,
  onNavigateToReports: () -> Unit,
  onNavigateToProfile: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Pending, 1 = Approved
  var selectedDateKey by rememberSaveable { mutableStateOf<String?>(null) } // null = All dates
  var showDateFilterDialog by remember { mutableStateOf(false) }

  val filteredPending = remember(overview.pendingRecords, selectedDateKey) {
    val dateFilter = selectedDateKey
    if (dateFilter == null) overview.pendingRecords else overview.pendingRecords.filter { it.dateKey == dateFilter }
  }
  val filteredApproved = remember(overview.approvedRecords, selectedDateKey) {
    val dateFilter = selectedDateKey
    if (dateFilter == null) overview.approvedRecords else overview.approvedRecords.filter { it.dateKey == dateFilter }
  }
  val displayedRecords = if (selectedTab == 0) filteredPending else filteredApproved

  val dateFilterLabel = selectedDateKey?.let { key ->
    val todayKey = AttendanceDateUtils.todayDateKey()
    if (key == todayKey) {
      "Today · ${AttendanceDateUtils.formatShortMonthDay(key)}"
    } else {
      AttendanceDateUtils.formatHistoryRowDate(key)
    }
  } ?: stringResource(id = R.string.ss_queue_all_dates)

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("supervisor_attendance_queue_root")
  ) {
    val isCompactDevice = maxHeight < 780.dp || maxWidth < 360.dp
    val horizontalPad = if (maxWidth < 360.dp) 16.dp else 24.dp
    val topPad = if (isCompactDevice) 16.dp else 20.dp
    val sectionGapDp = if (isCompactDevice) 8.dp else 10.dp

    // Scrollable Screen body above the pinned Bottom Navigation Bar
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
            text = stringResource(id = R.string.ss_queue_page_title),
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
              .testTag("ss_queue_title"),
          )

          // 1. Subtitle
          Text(
            text = stringResource(id = R.string.ss_queue_page_subtitle),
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
              .testTag("ss_queue_subtitle"),
          )

          // Optional confirmation banner after approving or returning a record
          feedbackBanner?.let { banner ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(HistoryPresentBadgeBg)
                .clickable(onClick = onDismissFeedback)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("ss_queue_feedback_banner"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = banner,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 12.sp,
                  lineHeight = 16.sp,
                ),
                color = DashboardCheckInGreen,
                modifier = Modifier.weight(1f),
              )
            }
          }

          // 2. Working Pending / Approved segmented tabs
          val isPendingSelected = selectedTab == 0
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(DashboardSoftBlueSurface)
              .padding(4.dp)
              .testTag("ss_queue_filter_tabs"),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(if (isPendingSelected) PureWhite else DashboardSoftBlueSurface)
                .clickable { selectedTab = 0 }
                .padding(7.dp)
                .testTag("ss_queue_tab_pending"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "Pending (${filteredPending.size})",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                  textAlign = TextAlign.Center,
                ),
                color = if (isPendingSelected) OnboardingBrandBlue else OnboardingBodyGray,
              )
            }

            Box(
              modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(if (!isPendingSelected) PureWhite else DashboardSoftBlueSurface)
                .clickable { selectedTab = 1 }
                .padding(7.dp)
                .testTag("ss_queue_tab_approved"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "Approved (${filteredApproved.size})",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                  textAlign = TextAlign.Center,
                ),
                color = if (!isPendingSelected) OnboardingBrandBlue else OnboardingBodyGray,
              )
            }
          }

          // 3. Date filter bar (defaults to All dates, opens interactive picker on Change)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .clickable { showDateFilterDialog = true }
              .padding(horizontal = 16.dp, vertical = 12.dp)
              .testTag("ss_queue_date_filter_card"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = dateFilterLabel,
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                lineHeight = 18.sp,
              ),
              color = DashboardTextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )

            Text(
              text = stringResource(id = R.string.ss_queue_date_change),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 17.sp,
              ),
              color = OnboardingBrandBlue,
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { showDateFilterDialog = true }
                .padding(horizontal = 6.dp, vertical = 4.dp)
                .testTag("ss_queue_change_date_button"),
            )
          }

          // 4. Live attendance records list or empty state
          if (displayedRecords.isEmpty()) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(horizontal = 20.dp, vertical = 28.dp)
                .testTag("ss_queue_empty_card"),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = stringResource(
                  id = if (isPendingSelected) {
                    R.string.ss_queue_empty_pending
                  } else {
                    R.string.ss_queue_empty_approved
                  }
                ),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 13.sp,
                  lineHeight = 18.sp,
                  textAlign = TextAlign.Center,
                ),
                color = OnboardingBodyGray,
              )

              if (selectedDateKey != null) {
                Text(
                  text = stringResource(id = R.string.ss_queue_all_dates),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                  ),
                  color = OnboardingBrandBlue,
                  modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(DashboardSoftBlueSurface)
                    .clickable { selectedDateKey = null }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("ss_queue_clear_date_filter"),
                )
              }
            }
          } else {
            displayedRecords.forEach { record ->
              SupervisorAttendanceRecordCard(
                record = record,
                onReviewClick = { onNavigateToReviewRecord(record.recordId) },
              )
            }
          }
        }
      }
    }

    // Bottom navigation pinned at the bottom
    SupervisorBottomNavigationBar(
      selectedTab = SupervisorBottomTab.Attendance,
      onHomeClick = onNavigateToHome,
      onAttendanceClick = {},
      onReportsClick = onNavigateToReports,
      onProfileClick = onNavigateToProfile,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .testTag("ss_queue_bottom_navigation"),
    )

    if (showDateFilterDialog) {
      SupervisorDateFilterDialog(
        selectedDateKey = selectedDateKey,
        availableDateKeys = overview.availableDateKeys,
        allRecords = overview.allRecords,
        onSelectDateKey = { key ->
          selectedDateKey = key
          showDateFilterDialog = false
        },
        onDismiss = { showDateFilterDialog = false },
      )
    }
  }
}

@Composable
private fun SupervisorAttendanceRecordCard(
  record: SupervisorAttendanceRecordItem,
  onReviewClick: () -> Unit,
) {
  val isPending = record.status == AttendanceStatuses.PENDING
  val statusBg = if (isPending) AttendancePendingBadgeBg else HistoryPresentBadgeBg
  val statusTextColor = if (isPending) AttendancePendingBadgeText else HistoryPresentBadgeText
  val statusLabel = if (isPending) {
    stringResource(id = R.string.ss_queue_status_pending)
  } else {
    stringResource(id = R.string.attendance_history_status_present)
  }
  val verificationTag = if (record.isGpsVerified) "GPS verified" else "Device fallback"
  val metadataText = "${record.shortDateDisplay} · ${record.durationDisplay} · $verificationTag"
  val ctaText = stringResource(
    id = if (isPending) {
      R.string.ss_queue_review_record_cta
    } else {
      R.string.ss_queue_view_record_cta
    }
  )

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 139.dp)
      .clip(RoundedCornerShape(20.dp))
      .background(PureWhite)
      .padding(horizontal = 18.dp, vertical = 14.dp)
      .testTag("ss_queue_record_${record.recordId}_card"),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    // Top row: Intern name & status pill
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 20.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = record.studentName,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 12.sp,
          lineHeight = 17.sp,
        ),
        color = OnboardingBodyGray,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )

      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(8.dp))
          .background(statusBg)
          .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = statusLabel,
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            lineHeight = 15.sp,
          ),
          color = statusTextColor,
        )
      }
    }

    // Shift time range
    Text(
      text = record.shiftRangeDisplay,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
      ),
      color = DashboardTextPrimary,
      modifier = Modifier.fillMaxWidth(),
    )

    // Metadata (date, duration, GPS vs fallback)
    Text(
      text = metadataText,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 15.sp,
      ),
      color = if (record.isGpsVerified) OnboardingBodyGray else AttendancePendingBadgeText,
      modifier = Modifier.fillMaxWidth(),
    )

    // Review / View button (min 48dp touch target height)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(DashboardSoftBlueSurface)
        .clickable(onClick = onReviewClick)
        .padding(12.dp)
        .testTag("ss_queue_record_${record.recordId}_review_button"),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = ctaText,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.sp,
          lineHeight = 18.sp,
          textAlign = TextAlign.Center,
        ),
        color = OnboardingBrandBlue,
      )
    }
  }
}

@Composable
private fun SupervisorDateFilterDialog(
  selectedDateKey: String?,
  availableDateKeys: List<String>,
  allRecords: List<SupervisorAttendanceRecordItem>,
  onSelectDateKey: (String?) -> Unit,
  onDismiss: () -> Unit,
) {
  val todayKey = remember { AttendanceDateUtils.todayDateKey() }
  val dateOptions = remember(availableDateKeys, todayKey) {
    (listOf(todayKey) + availableDateKeys).distinct()
  }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("ss_queue_date_filter_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = stringResource(id = R.string.ss_queue_filter_dialog_title),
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
            .heightIn(max = 320.dp)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          DateFilterOptionRow(
            label = stringResource(id = R.string.ss_queue_all_dates),
            countText = "${allRecords.count { it.status == AttendanceStatuses.PENDING }} pending",
            isSelected = selectedDateKey == null,
            onClick = { onSelectDateKey(null) },
            testTag = "ss_queue_filter_option_all",
          )

          dateOptions.forEach { key ->
            val pendingForDay = allRecords.count { it.dateKey == key && it.status == AttendanceStatuses.PENDING }
            val approvedForDay = allRecords.count { it.dateKey == key && it.status == AttendanceStatuses.PRESENT }
            val label = if (key == todayKey) {
              "Today · ${AttendanceDateUtils.formatShortMonthDay(key)}"
            } else {
              AttendanceDateUtils.formatHistoryRowDate(key)
            }
            val summary = "$pendingForDay pending · $approvedForDay approved"
            DateFilterOptionRow(
              label = label,
              countText = summary,
              isSelected = selectedDateKey == key,
              onClick = { onSelectDateKey(key) },
              testTag = "ss_queue_filter_option_$key",
            )
          }
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(DashboardSoftBlueSurface)
            .clickable(onClick = onDismiss)
            .padding(12.dp)
            .testTag("ss_queue_filter_close_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(id = R.string.ss_queue_filter_close),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
              lineHeight = 18.sp,
            ),
            color = OnboardingBrandBlue,
          )
        }
      }
    }
  }
}

@Composable
private fun DateFilterOptionRow(
  label: String,
  countText: String,
  isSelected: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(12.dp))
      .background(if (isSelected) DashboardSoftBlueSurface else PureWhite)
      .border(
        width = 1.dp,
        color = if (isSelected) OnboardingBrandBlue else SignInInputBorder,
        shape = RoundedCornerShape(12.dp),
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 10.dp)
      .testTag(testTag),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
      ),
      color = if (isSelected) OnboardingBrandBlue else DashboardTextPrimary,
      modifier = Modifier.weight(1f),
    )

    Text(
      text = countText,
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

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SupervisorAttendanceQueueScreenPreview() {
  MyApplicationTheme {
    SupervisorAttendanceQueueScreen(
      onNavigateToHome = {},
      onNavigateToReviewRecord = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
      onBackClick = {},
    )
  }
}
