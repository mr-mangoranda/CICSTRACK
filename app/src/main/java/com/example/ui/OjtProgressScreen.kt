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
import androidx.compose.foundation.layout.Spacer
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
import com.example.data.StudentAttendanceUiState
import com.example.ui.theme.AttendancePendingBadgeBg
import com.example.ui.theme.AttendancePendingBadgeText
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
import com.example.ui.theme.ReportsPerformanceBg

/**
 * 09 / OJT progress Screen
 * Live Room-backed OJT completion ring, completed/remaining/pending totals,
 * weekly pace & projected completion card, and dynamic milestones.
 */
@Composable
fun OjtProgressScreen(
  attendanceState: StudentAttendanceUiState = StudentAttendanceUiState(),
  onNavigateToHome: () -> Unit,
  onNavigateToAttendance: () -> Unit,
  onNavigateToReports: () -> Unit,
  onNavigateToProfile: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  val completedHours = attendanceState.completedHours
  val requiredHours = attendanceState.requiredHours.coerceAtLeast(1)
  val remainingHours = attendanceState.remainingHours
  val progressPercent = attendanceState.progressPercent
  val sweepAngle = (360f * progressPercent / 100f).coerceIn(0f, 360f)
  val isProgramComplete = completedHours >= requiredHours
  val paceSummary = attendanceState.paceSummary
  val halfwayTarget = requiredHours / 2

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
          // 0. Page header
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
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp))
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

          // 1. Live training hours completion chart card
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 265.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(PureWhite)
              .padding(horizontal = 18.dp, vertical = 16.dp)
              .testTag("ojt_progress_chart_card"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            val chartCd = "$progressPercent percent OJT completion"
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

                // Live progress arc
                if (sweepAngle > 0f) {
                  drawArc(
                    color = if (isProgramComplete) DashboardCheckInGreen else OnboardingBrandBlue,
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeftOffset,
                    size = arcSize,
                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round),
                  )
                }
              }

              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = "$progressPercent%",
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    lineHeight = 44.sp,
                    textAlign = TextAlign.Center,
                  ),
                  color = DashboardTextPrimary,
                  modifier = Modifier.testTag("ojt_progress_percent_text"),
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

            Text(
              text = "$completedHours / $requiredHours hours",
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 28.sp,
                textAlign = TextAlign.Center,
              ),
              color = DashboardTextPrimary,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("ojt_progress_hours_text"),
            )

            Text(
              text = if (isProgramComplete) {
                stringResource(id = R.string.ojt_progress_pace_completed_hint)
              } else {
                "$remainingHours more hours to your next chapter."
              },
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

            attendanceState.pendingHoursText?.let { pendingText ->
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(10.dp))
                  .background(AttendancePendingBadgeBg)
                  .padding(horizontal = 12.dp, vertical = 5.dp)
                  .testTag("ojt_progress_pending_badge"),
              ) {
                Text(
                  text = "$pendingText pending supervisor review",
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                  ),
                  color = AttendancePendingBadgeText,
                )
              }
            }
          }

          // 2. Progress totals row
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("ojt_progress_totals_row"),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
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
                text = "$completedHours hrs",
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
                text = "$remainingHours hrs",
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

          // 2b. Pace & projected completion card
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(20.dp))
              .background(if (isProgramComplete) ReportsPerformanceBg else PureWhite)
              .padding(horizontal = 18.dp, vertical = 15.dp)
              .testTag("ojt_progress_pace_card"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(id = R.string.ojt_progress_pace_title),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp,
                  lineHeight = 20.sp,
                ),
                color = DashboardTextPrimary,
              )

              if (!isProgramComplete) {
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(DashboardSoftBlueSurface)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                  Text(
                    text = "~${paceSummary.estimatedWeeksLeft} wks left",
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 10.sp,
                      lineHeight = 14.sp,
                    ),
                    color = OnboardingBrandBlue,
                  )
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Text(
                  text = stringResource(id = R.string.ojt_progress_pace_estimated_finish),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                  ),
                  color = DashboardTextSecondary,
                )
                Text(
                  text = paceSummary.projectedFinishDate,
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                  ),
                  color = if (isProgramComplete) DashboardCheckInGreen else DashboardTextPrimary,
                  modifier = Modifier.testTag("ojt_progress_projected_date"),
                )
              }

              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalAlignment = Alignment.End,
              ) {
                Text(
                  text = stringResource(id = R.string.ojt_progress_pace_weekly_rate),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                  ),
                  color = DashboardTextSecondary,
                )
                Text(
                  text = if (isProgramComplete) {
                    "100% done"
                  } else {
                    "${paceSummary.weeklyHoursPace.toInt()} hrs/wk"
                  },
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                  ),
                  color = OnboardingBrandBlue,
                )
              }
            }

            Text(
              text = when {
                isProgramComplete -> stringResource(id = R.string.ojt_progress_pace_completed_hint)
                paceSummary.isBaselineEstimate -> stringResource(id = R.string.ojt_progress_pace_baseline_hint)
                else -> stringResource(id = R.string.ojt_progress_pace_live_hint)
              },
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                lineHeight = 15.sp,
              ),
              color = DashboardTextSecondary,
            )
          }

          // 3. Your milestones heading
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

          // 4. Live OJT milestones card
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
            MilestoneRow(
              title = stringResource(id = R.string.ojt_progress_milestone_1_title),
              description = if (attendanceState.hasAnyLoggedShift) {
                stringResource(id = R.string.ojt_progress_milestone_1_desc)
              } else {
                "Record your first Time In on the Attendance tab to unlock."
              },
              isCompleted = attendanceState.hasAnyLoggedShift,
            )

            MilestoneRow(
              title = stringResource(id = R.string.ojt_progress_milestone_2_title),
              description = if (completedHours >= 100) {
                stringResource(id = R.string.ojt_progress_milestone_2_desc)
              } else {
                "${(100 - completedHours).coerceAtLeast(0)} more verified hours to reach 100 hours."
              },
              isCompleted = completedHours >= 100,
            )

            MilestoneRow(
              title = stringResource(id = R.string.ojt_progress_milestone_3_title),
              description = if (progressPercent >= 50) {
                "You’ve reached the halfway mark ($halfwayTarget hours)!"
              } else {
                "Reach $halfwayTarget verified hours to hit 50%."
              },
              isCompleted = progressPercent >= 50,
            )

            MilestoneRow(
              title = stringResource(id = R.string.ojt_progress_milestone_4_title),
              description = if (isProgramComplete) {
                "All $requiredHours required OJT hours verified."
              } else {
                stringResource(id = R.string.ojt_progress_milestone_4_desc)
              },
              isCompleted = isProgramComplete,
            )
          }

          // 5. View training reports CTA button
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

          Spacer(modifier = Modifier.height(4.dp))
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
