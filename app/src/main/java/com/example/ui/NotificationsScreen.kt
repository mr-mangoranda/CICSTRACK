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
import com.example.data.StudentNotificationItem
import com.example.data.local.NotificationSections
import com.example.data.local.NotificationTargets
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
 * Persistent local notification feed with All / Unread filter, persistent Mark all read,
 * and tap-to-navigate deep linking directly into Attendance, Reports, OJT Progress, or HTE.
 */
@Composable
fun NotificationsScreen(
  notifications: List<StudentNotificationItem> = emptyList(),
  onNotificationClick: (StudentNotificationItem) -> Unit = {},
  onMarkAllRead: () -> Unit = {},
  onBackToStudentDashboard: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackToStudentDashboard)

  val scrollState = rememberScrollState()
  var selectedFilterTab by rememberSaveable { mutableIntStateOf(0) } // 0 = All, 1 = Unread

  val unreadCount = notifications.count { !it.isRead }
  val visibleItems = if (selectedFilterTab == 1) {
    notifications.filter { !it.isRead }
  } else {
    notifications
  }
  val todayItems = visibleItems.filter { it.sectionGroup == NotificationSections.TODAY }
  val earlierItems = visibleItems.filter { it.sectionGroup != NotificationSections.TODAY }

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
          // 0. Page header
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
                  .size(48.dp)
                  .clip(RoundedCornerShape(10.dp))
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

            if (unreadCount > 0) {
              Text(
                text = "$unreadCount new",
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

          // 1. Notification filters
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
                text = "Unread ($unreadCount)",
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

          if (visibleItems.isEmpty()) {
            // Clean empty state
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(horizontal = 20.dp, vertical = 28.dp)
                .testTag("notifications_empty_state"),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(DashboardSoftBlueSurface),
                contentAlignment = Alignment.Center,
              ) {
                NotificationBellIcon(modifier = Modifier.size(22.dp))
              }
              Text(
                text = stringResource(
                  id = if (selectedFilterTab == 1) {
                    R.string.notifications_empty_unread
                  } else {
                    R.string.notifications_empty_all
                  }
                ),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 13.sp,
                  lineHeight = 19.sp,
                  textAlign = TextAlign.Center,
                ),
                color = DashboardTextSecondary,
              )
            }
          } else {
            // 2. Today notifications
            if (todayItems.isNotEmpty()) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("notifications_today_section"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 24.dp),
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

                  if (unreadCount > 0) {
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
                        .clickable(onClick = onMarkAllRead)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                        .testTag("notifications_mark_all_read_button"),
                    )
                  }
                }

                todayItems.forEach { item ->
                  NotificationCardItem(
                    item = item,
                    onClick = { onNotificationClick(item) },
                    modifier = Modifier.testTag("notification_item_${item.id}"),
                  )
                }
              }
            }

            // 3. Earlier notifications
            if (earlierItems.isNotEmpty()) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("notifications_earlier_section"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 24.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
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

                  if (todayItems.isEmpty() && unreadCount > 0) {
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
                        .clickable(onClick = onMarkAllRead)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                        .testTag("notifications_mark_all_read_button"),
                    )
                  }
                }

                earlierItems.forEach { item ->
                  NotificationCardItem(
                    item = item,
                    onClick = { onNotificationClick(item) },
                    modifier = Modifier.testTag("notification_item_${item.id}"),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun NotificationCardItem(
  item: StudentNotificationItem,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val actionDestinationLabel = when (item.targetRoute) {
    NotificationTargets.REPORTS -> "Open Reports →"
    NotificationTargets.OJT_PROGRESS -> "Open OJT Progress →"
    NotificationTargets.HTE -> "Open Company →"
    else -> "Open Attendance →"
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 91.dp)
      .clip(RoundedCornerShape(18.dp))
      .background(PureWhite)
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 15.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.Top,
  ) {
    // Notification icon tile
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

    // Update details
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = item.title,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.sp,
          lineHeight = 19.sp,
        ),
        color = DashboardTextPrimary,
      )

      Text(
        text = item.body,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 12.sp,
          lineHeight = 18.sp,
        ),
        color = DashboardTextSecondary,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = item.timestampLabel,
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = 16.sp,
          ),
          color = DashboardTextSecondary,
        )

        Text(
          text = actionDestinationLabel,
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            lineHeight = 16.sp,
          ),
          color = OnboardingBrandBlue,
        )
      }
    }

    // Unread indicator dot
    if (!item.isRead) {
      Box(
        modifier = Modifier
          .padding(top = 4.dp)
          .size(7.dp)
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
      notifications = listOf(
        StudentNotificationItem(
          id = 1L,
          title = "Attendance verified",
          body = "Your site supervisor verified your OJT shift and credited 8 hours.",
          timestampLabel = "Today · 5:02 PM",
          sectionGroup = NotificationSections.TODAY,
          targetRoute = NotificationTargets.ATTENDANCE,
          isRead = false,
        ),
        StudentNotificationItem(
          id = 2L,
          title = "Monthly report ready",
          body = "Preview your monthly summary and detailed DTR records.",
          timestampLabel = "Earlier",
          sectionGroup = NotificationSections.EARLIER,
          targetRoute = NotificationTargets.REPORTS,
          isRead = true,
        ),
      ),
      onBackToStudentDashboard = {},
    )
  }
}
