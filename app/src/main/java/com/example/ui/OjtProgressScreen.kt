package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardBottomNavBorder
import com.example.ui.theme.DashboardCheckInGreen
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.DashboardTextSecondary
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite

/**
 * 09 / OJT progress Screen
 * Matches the Figma CSS specification and visual mockup.
 * Responsive for both standard (390x844) and smaller devices with vertical scrolling in Screen body.
 */
@Composable
fun OjtProgressScreen(
  onNavigateToHome: () -> Unit,
  onNavigateToAttendance: () -> Unit,
  onNavigateToReports: () -> Unit,
  onNavigateToProfile: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("ojt_progress_screen_root")
  ) {
    val isCompactDevice = maxHeight < 780.dp || maxWidth < 360.dp
    val horizontalPad = if (maxWidth < 360.dp) 16.dp else 24.dp
    val topPad = if (isCompactDevice) 16.dp else 20.dp
    val sectionGapDp = if (isCompactDevice) 10.dp else 12.dp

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
          // 0. Page header (width: 342px; height: 31px; gap: 10px)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 31.dp)
              .testTag("ojt_progress_header"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onBackClick)
                .testTag("ojt_progress_back_button"),
              contentAlignment = Alignment.CenterStart,
            ) {
              OjtBackChevronIcon(
                contentDescription = stringResource(id = R.string.cd_back_button),
                modifier = Modifier.size(22.dp),
              )
            }

            Text(
              text = stringResource(id = R.string.ojt_progress_page_title),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 31.sp,
              ),
              color = DashboardTextPrimary,
              modifier = Modifier.weight(1f),
            )
          }

          // 1. Training hours milestone (width: 342px; height: 265px; padding: 14px 18px; gap: 14px; background: #FFFFFF; border-radius: 20px)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 265.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(horizontal = 18.dp, vertical = 14.dp)
              .testTag("ojt_progress_chart_card"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            // 25 percent completion chart (width: 164px; height: 164px)
            val chartCd = stringResource(id = R.string.cd_ojt_progress_chart)
            Box(
              modifier = Modifier
                .size(164.dp)
                .semantics { contentDescription = chartCd },
              contentAlignment = Alignment.Center,
            ) {
              Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidthPx = 12.dp.toPx()
                val diameter = size.minDimension - strokeWidthPx
                val topLeftOffset = Offset(strokeWidthPx / 2f, strokeWidthPx / 2f)
                val arcSize = Size(diameter, diameter)

                // Track ring: 12px solid #E8EFFF
                drawArc(
                  color = DashboardSoftBlueSurface,
                  startAngle = 0f,
                  sweepAngle = 360f,
                  useCenter = false,
                  topLeft = topLeftOffset,
                  size = arcSize,
                  style = Stroke(width = strokeWidthPx),
                )

                // 25 percent progress arc: 12px solid #245FF2 from top (-90°) to right (0°)
                drawArc(
                  color = OnboardingBrandBlue,
                  startAngle = -90f,
                  sweepAngle = 90f,
                  useCenter = false,
                  topLeft = topLeftOffset,
                  size = arcSize,
                  style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round),
                )
              }

              // Center labels inside ring (25% at top: 48px, COMPLETE at top: 100px)
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = stringResource(id = R.string.ojt_progress_percentage),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    lineHeight = 48.sp,
                    textAlign = TextAlign.Center,
                  ),
                  color = DashboardTextPrimary,
                )

                Text(
                  text = stringResource(id = R.string.ojt_progress_complete_label),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 9.sp,
                    lineHeight = 13.sp,
                    letterSpacing = 0.4.sp,
                    textAlign = TextAlign.Center,
                  ),
                  color = DashboardTextSecondary,
                )
              }
            }

            // 120 / 480 hours
            Text(
              text = stringResource(id = R.string.ojt_progress_hours_title),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 28.sp,
                textAlign = TextAlign.Center,
              ),
              color = DashboardTextPrimary,
              modifier = Modifier.fillMaxWidth(),
            )

            // 360 more hours to your next chapter.
            Text(
              text = stringResource(id = R.string.ojt_progress_hours_subtitle),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                textAlign = TextAlign.Center,
              ),
              color = DashboardTextSecondary,
              modifier = Modifier.fillMaxWidth(),
            )
          }

          // 2. Progress totals (width: 342px; height: 86px; gap: 12px)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("ojt_progress_totals_row"),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            // Completed card (width: 165px; height: 86px; padding: 18px; gap: 4px; background: #E8EFFF; border-radius: 20px)
            Column(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 86.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(DashboardSoftBlueSurface)
                .padding(18.dp)
                .testTag("ojt_progress_completed_card"),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = stringResource(id = R.string.ojt_progress_completed_hours),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 22.sp,
                  lineHeight = 31.sp,
                ),
                color = OnboardingBrandBlue,
              )

              Text(
                text = stringResource(id = R.string.ojt_progress_completed_label),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 11.sp,
                  lineHeight = 15.sp,
                ),
                color = DashboardTextSecondary,
              )
            }

            // Remaining card (width: 165px; height: 86px; padding: 18px; gap: 4px; background: #E8EFFF; border-radius: 20px)
            Column(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 86.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(DashboardSoftBlueSurface)
                .padding(18.dp)
                .testTag("ojt_progress_remaining_card"),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = stringResource(id = R.string.ojt_progress_remaining_hours),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 22.sp,
                  lineHeight = 31.sp,
                ),
                color = OnboardingBrandBlue,
              )

              Text(
                text = stringResource(id = R.string.ojt_progress_remaining_label),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 11.sp,
                  lineHeight = 15.sp,
                ),
                color = DashboardTextSecondary,
              )
            }
          }

          // 3. Your milestones heading (width: 342px; height: 22px; font-weight: 700; font-size: 16px)
          Text(
            text = stringResource(id = R.string.ojt_progress_milestones_heading),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp,
              lineHeight = 22.sp,
            ),
            color = DashboardTextPrimary,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 22.dp),
          )

          // 4. OJT milestones card (width: 342px; height: 160px; padding: 14px 18px; gap: 15px; background: #FFFFFF; border-radius: 20px)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 160.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(horizontal = 18.dp, vertical = 14.dp)
              .testTag("ojt_progress_milestones_card"),
            verticalArrangement = Arrangement.spacedBy(15.dp),
          ) {
            // Milestone 1: First day, done
            MilestoneRow(
              title = stringResource(id = R.string.ojt_progress_milestone_1_title),
              description = stringResource(id = R.string.ojt_progress_milestone_1_desc),
              isCompleted = true,
            )

            // Milestone 2: 100-hour milestone
            MilestoneRow(
              title = stringResource(id = R.string.ojt_progress_milestone_2_title),
              description = stringResource(id = R.string.ojt_progress_milestone_2_desc),
              isCompleted = true,
            )

            // Milestone 3: Halfway there
            MilestoneRow(
              title = stringResource(id = R.string.ojt_progress_milestone_3_title),
              description = stringResource(id = R.string.ojt_progress_milestone_3_desc),
              isCompleted = false,
            )
          }

          // 5. View training reports  → CTA button (width: 342px; height: 50px; background: #245FF2; border-radius: 14px)
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(OnboardingBrandBlue)
              .clickable(onClick = onNavigateToReports)
              .padding(horizontal = 16.dp, vertical = 15.dp)
              .testTag("ojt_progress_view_reports_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(id = R.string.ojt_progress_view_reports_cta),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
              ),
              color = PureWhite,
            )
          }
        }
      }
    }

    // Bottom navigation pinned at the bottom (Home tab active)
    Box(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .background(PureWhite)
        .border(width = 1.dp, color = DashboardBottomNavBorder)
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(vertical = 14.dp, horizontal = 18.dp)
        .testTag("ojt_progress_bottom_navigation")
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Home (active)
        OjtBottomNavItem(
          label = stringResource(id = R.string.nav_home),
          isSelected = true,
          onClick = onNavigateToHome,
          modifier = Modifier
            .weight(1f)
            .testTag("ojt_progress_nav_home"),
        ) {
          OjtHomeVectorIcon(
            color = OnboardingBrandBlue,
            modifier = Modifier.size(22.dp),
          )
        }

        // Attendance
        OjtBottomNavItem(
          label = stringResource(id = R.string.nav_attendance),
          isSelected = false,
          onClick = onNavigateToAttendance,
          modifier = Modifier
            .weight(1f)
            .testTag("ojt_progress_nav_attendance"),
        ) {
          OjtCalendarVectorIcon(
            color = DashboardTextSecondary,
            modifier = Modifier.size(22.dp),
          )
        }

        // Reports
        OjtBottomNavItem(
          label = stringResource(id = R.string.nav_reports),
          isSelected = false,
          onClick = onNavigateToReports,
          modifier = Modifier
            .weight(1f)
            .testTag("ojt_progress_nav_reports"),
        ) {
          OjtChartVectorIcon(
            color = DashboardTextSecondary,
            modifier = Modifier.size(22.dp),
          )
        }

        // Profile
        OjtBottomNavItem(
          label = stringResource(id = R.string.nav_profile),
          isSelected = false,
          onClick = onNavigateToProfile,
          modifier = Modifier
            .weight(1f)
            .testTag("ojt_progress_nav_profile"),
        ) {
          OjtUserVectorIcon(
            color = DashboardTextSecondary,
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun MilestoneRow(
  title: String,
  description: String,
  isCompleted: Boolean,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 34.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    if (isCompleted) {
      OjtVerifiedShieldIcon(modifier = Modifier.size(22.dp))
    } else {
      OjtPendingClockIcon(modifier = Modifier.size(22.dp))
    }

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = title,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.sp,
          lineHeight = 18.sp,
        ),
        color = DashboardTextPrimary,
      )

      Text(
        text = description,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 10.sp,
          lineHeight = 14.sp,
        ),
        color = DashboardTextSecondary,
      )
    }
  }
}

@Composable
private fun OjtBottomNavItem(
  label: String,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  iconContent: @Composable () -> Unit,
) {
  Column(
    modifier = modifier
      .height(40.dp)
      .clip(RoundedCornerShape(8.dp))
      .clickable(onClick = onClick),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    iconContent()

    Text(
      text = label,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        textAlign = TextAlign.Center,
      ),
      color = if (isSelected) OnboardingBrandBlue else DashboardTextSecondary,
    )
  }
}

/**
 * 22dp Back Chevron icon (left: 29.17%; right: 41.67%; top: 20.83%; bottom: 20.83%; border: 1.8px solid #10254D).
 */
@Composable
internal fun OjtBackChevronIcon(
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  Canvas(
    modifier = modifier.semantics {
      this.contentDescription = contentDescription
    }
  ) {
    val w = size.width
    val h = size.height
    val stroke = Stroke(
      width = 1.8.dp.toPx(),
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
    )
    val chevronPath = Path().apply {
      moveTo(w * 0.5833f, h * 0.2083f)
      lineTo(w * 0.2917f, h * 0.50f)
      lineTo(w * 0.5833f, h * 0.7917f)
    }
    drawPath(path = chevronPath, color = DashboardTextPrimary, style = stroke)
  }
}

/**
 * 22dp Green Shield with Checkmark icon (border: 1.8px solid #168565).
 */
@Composable
internal fun OjtVerifiedShieldIcon(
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

    val shieldPath = Path().apply {
      moveTo(w * 0.50f, h * 0.0833f)
      lineTo(w * 0.8333f, h * 0.22f)
      lineTo(w * 0.8333f, h * 0.48f)
      cubicTo(
        w * 0.8333f, h * 0.70f,
        w * 0.68f, h * 0.84f,
        w * 0.50f, h * 0.9167f,
      )
      cubicTo(
        w * 0.32f, h * 0.84f,
        w * 0.1667f, h * 0.70f,
        w * 0.1667f, h * 0.48f,
      )
      lineTo(w * 0.1667f, h * 0.22f)
      close()
    }
    drawPath(path = shieldPath, color = DashboardCheckInGreen, style = stroke)

    val checkPath = Path().apply {
      moveTo(w * 0.33f, h * 0.50f)
      lineTo(w * 0.45f, h * 0.625f)
      lineTo(w * 0.69f, h * 0.375f)
    }
    drawPath(path = checkPath, color = DashboardCheckInGreen, style = stroke)
  }
}

/**
 * 22dp Slate Gray Clock icon (border: 1.8px solid #61718C).
 */
@Composable
private fun OjtPendingClockIcon(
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

    drawCircle(
      color = DashboardTextSecondary,
      radius = w * 0.375f,
      center = Offset(w * 0.5f, h * 0.5f),
      style = stroke,
    )

    val handsPath = Path().apply {
      moveTo(w * 0.50f, h * 0.2917f)
      lineTo(w * 0.50f, h * 0.50f)
      lineTo(w * 0.625f, h * 0.5833f)
    }
    drawPath(path = handsPath, color = DashboardTextSecondary, style = stroke)
  }
}

@Composable
internal fun OjtHomeVectorIcon(
  color: Color,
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

    val housePath = Path().apply {
      moveTo(w * 0.125f, h * 0.44f)
      lineTo(w * 0.50f, h * 0.125f)
      lineTo(w * 0.875f, h * 0.44f)
      lineTo(w * 0.875f, h * 0.8333f)
      lineTo(w * 0.125f, h * 0.8333f)
      close()
    }
    drawPath(path = housePath, color = color, style = stroke)

    val doorPath = Path().apply {
      moveTo(w * 0.39f, h * 0.8333f)
      lineTo(w * 0.39f, h * 0.54f)
      lineTo(w * 0.61f, h * 0.54f)
      lineTo(w * 0.61f, h * 0.8333f)
    }
    drawPath(path = doorPath, color = color, style = stroke)
  }
}

@Composable
internal fun OjtCalendarVectorIcon(
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val strokeWidthPx = 1.8.dp.toPx()
    val stroke = Stroke(
      width = strokeWidthPx,
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
    )

    drawRoundRect(
      color = color,
      topLeft = Offset(w * 0.125f, h * 0.2083f),
      size = Size(w * 0.75f, h * 0.6667f),
      cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
      style = stroke,
    )

    drawLine(
      color = color,
      start = Offset(w * 0.3333f, h * 0.125f),
      end = Offset(w * 0.3333f, h * 0.28f),
      strokeWidth = strokeWidthPx,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = color,
      start = Offset(w * 0.6667f, h * 0.125f),
      end = Offset(w * 0.6667f, h * 0.28f),
      strokeWidth = strokeWidthPx,
      cap = StrokeCap.Round,
    )

    drawLine(
      color = color,
      start = Offset(w * 0.125f, h * 0.44f),
      end = Offset(w * 0.875f, h * 0.44f),
      strokeWidth = strokeWidthPx,
      cap = StrokeCap.Round,
    )

    drawCircle(
      color = color,
      radius = 1.3.dp.toPx(),
      center = Offset(w * 0.36f, h * 0.64f),
    )
    drawCircle(
      color = color,
      radius = 1.3.dp.toPx(),
      center = Offset(w * 0.64f, h * 0.64f),
    )
  }
}

@Composable
internal fun OjtChartVectorIcon(
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val strokeWidthPx = 1.8.dp.toPx()
    val stroke = Stroke(
      width = strokeWidthPx,
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
    )

    val axisPath = Path().apply {
      moveTo(w * 0.1667f, h * 0.125f)
      lineTo(w * 0.1667f, h * 0.875f)
      lineTo(w * 0.875f, h * 0.875f)
    }
    drawPath(path = axisPath, color = color, style = stroke)

    drawLine(
      color = color,
      start = Offset(w * 0.36f, h * 0.72f),
      end = Offset(w * 0.36f, h * 0.48f),
      strokeWidth = strokeWidthPx,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = color,
      start = Offset(w * 0.55f, h * 0.72f),
      end = Offset(w * 0.55f, h * 0.30f),
      strokeWidth = strokeWidthPx,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = color,
      start = Offset(w * 0.74f, h * 0.72f),
      end = Offset(w * 0.74f, h * 0.18f),
      strokeWidth = strokeWidthPx,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
internal fun OjtUserVectorIcon(
  color: Color,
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

    drawCircle(
      color = color,
      radius = w * 0.1667f,
      center = Offset(w * 0.50f, h * 0.3333f),
      style = stroke,
    )

    val shouldersPath = Path().apply {
      moveTo(w * 0.1667f, h * 0.875f)
      lineTo(w * 0.1667f, h * 0.74f)
      arcTo(
        rect = Rect(w * 0.1667f, h * 0.5417f, w * 0.8333f, h * 0.94f),
        startAngleDegrees = 180f,
        sweepAngleDegrees = 180f,
        forceMoveTo = false,
      )
      lineTo(w * 0.8333f, h * 0.875f)
    }
    drawPath(path = shouldersPath, color = color, style = stroke)
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun OjtProgressScreenPreview() {
  MyApplicationTheme {
    OjtProgressScreen(
      onNavigateToHome = {},
      onNavigateToAttendance = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
      onBackClick = {},
    )
  }
}
