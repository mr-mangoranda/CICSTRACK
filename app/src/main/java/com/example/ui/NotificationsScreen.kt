package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.DashboardTextSecondary
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite

/**
 * Notifications Screen
 * Matches the Figma CSS specification and visual mockup.
 * Clicking the back button returns directly to the Student Dashboard screen.
 */
@Composable
fun NotificationsScreen(
  onBackToStudentDashboard: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackToStudentDashboard)

  val scrollState = rememberScrollState()
  var selectedFilterTab by rememberSaveable { mutableIntStateOf(0) } // 0 = All, 1 = Unread (3)
  var allMarkedRead by rememberSaveable { mutableStateOf(false) }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("notifications_screen_root")
  ) {
    val isCompactDevice = maxHeight < 780.dp || maxWidth < 360.dp
    val horizontalPad = if (maxWidth < 360.dp) 16.dp else 24.dp
    val topPad = if (isCompactDevice) 16.dp else 20.dp
    val sectionGapDp = if (isCompactDevice) 14.dp else 16.dp

    Box(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.statusBars)
        .windowInsetsPadding(WindowInsets.navigationBars),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .verticalScroll(scrollState)
          .padding(horizontal = horizontalPad)
          .padding(top = topPad, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 342.dp),
          verticalArrangement = Arrangement.spacedBy(sectionGapDp),
        ) {
          // 0. Page header (width: 342px; height: 34px; justify-content: space-between; align-items: center)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 34.dp)
              .testTag("notifications_header"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(26.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .clickable(onClick = onBackToStudentDashboard)
                  .testTag("notifications_back_button"),
                contentAlignment = Alignment.CenterStart,
              ) {
                OjtBackChevronIcon(
                  contentDescription = stringResource(id = R.string.cd_back_button),
                  modifier = Modifier.size(22.dp),
                )
              }

              Text(
                text = stringResource(id = R.string.notifications_page_title),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 24.sp,
                  lineHeight = 34.sp,
                ),
                color = DashboardTextPrimary,
              )
            }

            if (!allMarkedRead) {
              Text(
                text = stringResource(id = R.string.notifications_new_count),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 18.sp,
                ),
                color = OnboardingBrandBlue,
                modifier = Modifier.testTag("notifications_new_badge"),
              )
            }
          }

          // 1. Notification filters (width: 342px; height: 44px; padding: 4px; background: #E8EFFF; border-radius: 12px)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(DashboardSoftBlueSurface)
              .padding(4.dp)
              .testTag("notifications_filter_tabs"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            // All tab
            val isAllSelected = selectedFilterTab == 0
            Box(
              modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(if (isAllSelected) PureWhite else DashboardSoftBlueSurface)
                .clickable { selectedFilterTab = 0 }
                .testTag("notifications_tab_all"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(id = R.string.notifications_filter_all),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 18.sp,
                  textAlign = TextAlign.Center,
                ),
                color = if (isAllSelected) OnboardingBrandBlue else DashboardTextSecondary,
              )
            }

            // Unread (3) tab
            val isUnreadSelected = selectedFilterTab == 1
            Box(
              modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(if (isUnreadSelected) PureWhite else DashboardSoftBlueSurface)
                .clickable { selectedFilterTab = 1 }
                .testTag("notifications_tab_unread"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(id = R.string.notifications_filter_unread),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 18.sp,
                  textAlign = TextAlign.Center,
                ),
                color = if (isUnreadSelected) OnboardingBrandBlue else DashboardTextSecondary,
              )
            }
          }

          // 2. Today notifications (width: 342px; gap: 10px)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("notifications_today_section"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            // Today actions header (height: 20px; justify-content: space-between)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 20.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(id = R.string.notifications_section_today),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 14.sp,
                  lineHeight = 20.sp,
                ),
                color = DashboardTextPrimary,
              )

              Text(
                text = stringResource(id = R.string.notifications_mark_all_read),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 11.sp,
                  lineHeight = 17.sp,
                ),
                color = OnboardingBrandBlue,
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .clickable { allMarkedRead = true }
                  .testTag("notifications_mark_all_read_button"),
              )
            }

            // Item 1: Time in recorded (minHeight: 91px)
            NotificationCardItem(
              title = stringResource(id = R.string.notifications_item_1_title),
              body = stringResource(id = R.string.notifications_item_1_body),
              timestamp = stringResource(id = R.string.notifications_item_1_time),
              showUnreadDot = !allMarkedRead,
              minHeightDp = 91,
              modifier = Modifier.testTag("notification_item_1"),
            )

            // Item 2: Attendance verified (minHeight: 109px)
            NotificationCardItem(
              title = stringResource(id = R.string.notifications_item_2_title),
              body = stringResource(id = R.string.notifications_item_2_body),
              timestamp = stringResource(id = R.string.notifications_item_2_time),
              showUnreadDot = !allMarkedRead,
              minHeightDp = 109,
              modifier = Modifier.testTag("notification_item_2"),
            )

            // Item 3: Weekly report reminder (minHeight: 91px)
            NotificationCardItem(
              title = stringResource(id = R.string.notifications_item_3_title),
              body = stringResource(id = R.string.notifications_item_3_body),
              timestamp = stringResource(id = R.string.notifications_item_3_time),
              showUnreadDot = !allMarkedRead,
              minHeightDp = 91,
              modifier = Modifier.testTag("notification_item_3"),
            )
          }

          // 3. Earlier notifications (shown in All tab; width: 342px; gap: 10px)
          if (selectedFilterTab == 0) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("notifications_earlier_section"),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = stringResource(id = R.string.notifications_section_earlier),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 14.sp,
                  lineHeight = 20.sp,
                ),
                color = DashboardTextPrimary,
              )

              // Item 4: Evaluation available (minHeight: 109px, read)
              NotificationCardItem(
                title = stringResource(id = R.string.notifications_item_4_title),
                body = stringResource(id = R.string.notifications_item_4_body),
                timestamp = stringResource(id = R.string.notifications_item_4_time),
                showUnreadDot = false,
                minHeightDp = 109,
                modifier = Modifier.testTag("notification_item_4"),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun NotificationCardItem(
  title: String,
  body: String,
  timestamp: String,
  showUnreadDot: Boolean,
  minHeightDp: Int,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = minHeightDp.dp)
      .clip(RoundedCornerShape(18.dp))
      .background(PureWhite)
      .padding(horizontal = 14.dp, vertical = 15.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.Top,
  ) {
    // Notification icon tile (38px x 38px; padding: 8px; background: #E8EFFF; border-radius: 12px)
    Box(
      modifier = Modifier
        .size(38.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(DashboardSoftBlueSurface)
        .padding(8.dp),
      contentAlignment = Alignment.Center,
    ) {
      NotificationBellIcon(modifier = Modifier.size(22.dp))
    }

    // Update details (gap: 4px)
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = title,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.sp,
          lineHeight = 19.sp,
        ),
        color = DashboardTextPrimary,
      )

      Text(
        text = body,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 12.sp,
          lineHeight = 18.sp,
        ),
        color = DashboardTextSecondary,
      )

      Text(
        text = timestamp,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 10.sp,
          lineHeight = 16.sp,
        ),
        color = DashboardTextSecondary,
      )
    }

    // Unread indicator (6px x 6px blue dot)
    if (showUnreadDot) {
      Box(
        modifier = Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(OnboardingBrandBlue)
      )
    }
  }
}

@Composable
private fun NotificationBellIcon(
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val stroke = Stroke(
      width = 1.8.dp.toPx(),
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
    )

    val bellPath = Path().apply {
      moveTo(w * 0.25f, h * 0.44f)
      arcTo(
        rect = Rect(w * 0.25f, h * 0.1667f, w * 0.75f, h * 0.66f),
        startAngleDegrees = 180f,
        sweepAngleDegrees = 180f,
        forceMoveTo = false,
      )
      lineTo(w * 0.75f, h * 0.60f)
      lineTo(w * 0.82f, h * 0.72f)
      lineTo(w * 0.18f, h * 0.72f)
      lineTo(w * 0.25f, h * 0.60f)
      close()
    }
    drawPath(path = bellPath, color = DashboardTextPrimary, style = stroke)

    drawArc(
      color = DashboardTextPrimary,
      startAngle = 20f,
      sweepAngle = 140f,
      useCenter = false,
      topLeft = Offset(w * 0.41f, h * 0.72f),
      size = Size(w * 0.18f, h * 0.14f),
      style = stroke,
    )
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun NotificationsScreenPreview() {
  MyApplicationTheme {
    NotificationsScreen(
      onBackToStudentDashboard = {},
    )
  }
}
