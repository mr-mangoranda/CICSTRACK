package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
 * 10 / Host training establishment Screen
 * Live Room-backed placement, office address, schedule, and Site Supervisor profile dialog.
 */
@Composable
fun HostTrainingEstablishmentScreen(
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
  var showSupervisorProfileDialog by rememberSaveable { mutableStateOf(false) }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("hte_screen_root")
  ) {
    val isCompactDevice = maxHeight < 780.dp || maxWidth < 360.dp
    val horizontalPad = if (maxWidth < 360.dp) 16.dp else 24.dp
    val topPad = if (isCompactDevice) 16.dp else 20.dp
    val sectionGapDp = if (isCompactDevice) 12.dp else 14.dp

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
              .testTag("hte_header"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onBackClick)
                .testTag("hte_back_button"),
              contentAlignment = Alignment.CenterStart,
            ) {
              OjtBackChevronIcon(
                contentDescription = stringResource(id = R.string.cd_back_button),
                modifier = Modifier.size(22.dp),
              )
            }

            Text(
              text = stringResource(id = R.string.hte_page_title),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 34.sp,
              ),
              color = DashboardTextPrimary,
              modifier = Modifier.weight(1f),
            )
          }

          // 1. Training establishment campus photo
          Image(
            painter = painterResource(id = R.drawable.training_establishment_campus),
            contentDescription = stringResource(id = R.string.cd_hte_campus_photo),
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .fillMaxWidth()
              .height(172.dp)
              .clip(RoundedCornerShape(20.dp))
              .testTag("hte_campus_image"),
          )

          if (!attendanceState.isPlaced) {
            // Clean Placement Pending state for newly created unassigned students
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(AttendancePendingBadgeBg)
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .testTag("hte_unassigned_card"),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = stringResource(id = R.string.hte_unassigned_title),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 18.sp,
                  lineHeight = 24.sp,
                ),
                color = AttendancePendingBadgeText,
              )
              Text(
                text = stringResource(id = R.string.hte_unassigned_body),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 12.sp,
                  lineHeight = 18.sp,
                ),
                color = DashboardTextPrimary,
              )
            }

            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(horizontal = 18.dp, vertical = 16.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              HteDetailRow(
                label = stringResource(id = R.string.hte_coordinator_contact_label),
                value = attendanceState.coordinatorName,
                icon = {
                  OjtUserVectorIcon(
                    color = OnboardingBrandBlue,
                    modifier = Modifier.size(22.dp),
                  )
                },
              )
              HteDetailRow(
                label = "Coordinator email",
                value = attendanceState.coordinatorEmail,
                icon = {
                  HtePhoneVectorIcon(
                    color = OnboardingBrandBlue,
                    modifier = Modifier.size(22.dp),
                  )
                },
              )
            }
          } else {
            // 2. Live Company identity
            val companyName = attendanceState.establishmentName ?: stringResource(id = R.string.hte_company_name)
            val departmentText = attendanceState.department?.takeIf { it.isNotBlank() } ?: "IT & Development"
            val companySubtitle = attendanceState.placementScheduleDisplay?.let { schedule ->
              "$departmentText · $schedule"
            } ?: departmentText

            Column(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 57.dp)
                .testTag("hte_company_identity"),
              verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Text(
                text = companyName,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 24.sp,
                  lineHeight = 32.sp,
                ),
                color = DashboardTextPrimary,
              )

              Text(
                text = companySubtitle,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = DashboardTextSecondary,
              )
            }

            // 3. Live Active placement card
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 96.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(ReportsPerformanceBg)
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .testTag("hte_active_placement_card"),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                OjtVerifiedShieldIcon(modifier = Modifier.size(22.dp))

                Text(
                  text = stringResource(id = R.string.hte_active_placement_title),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                  ),
                  color = DashboardCheckInGreen,
                )
              }

              Text(
                text = "${attendanceState.program} · ${attendanceState.requiredHours}-hour OJT program",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = DashboardTextPrimary,
              )
            }

            // 4. Live Company contact details card
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 187.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .testTag("hte_contact_details_card"),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              HteDetailRow(
                label = stringResource(id = R.string.hte_office_address_label),
                value = attendanceState.establishmentAddress?.takeIf { it.isNotBlank() }
                  ?: stringResource(id = R.string.hte_office_address_value),
                icon = {
                  HtePinVectorIcon(
                    color = OnboardingBrandBlue,
                    modifier = Modifier.size(22.dp),
                  )
                },
              )

              HteDetailRow(
                label = stringResource(id = R.string.hte_site_supervisor_label),
                value = attendanceState.supervisorName?.takeIf { it.isNotBlank() }
                  ?: "Pending supervisor assignment",
                icon = {
                  OjtUserVectorIcon(
                    color = OnboardingBrandBlue,
                    modifier = Modifier.size(22.dp),
                  )
                },
              )

              HteDetailRow(
                label = "Supervisor contact",
                value = attendanceState.supervisorEmail?.takeIf { it.isNotBlank() }
                  ?: attendanceState.coordinatorEmail,
                icon = {
                  HtePhoneVectorIcon(
                    color = OnboardingBrandBlue,
                    modifier = Modifier.size(22.dp),
                  )
                },
              )
            }

            // 5. View supervisor profile button (opens real modal dialog)
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(OnboardingBrandBlue)
                .clickable { showSupervisorProfileDialog = true }
                .padding(horizontal = 16.dp, vertical = 15.dp)
                .testTag("hte_view_supervisor_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(id = R.string.hte_view_supervisor_cta),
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

            // Coordinator quick-reference footer card
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DashboardSoftBlueSurface)
                .padding(horizontal = 16.dp, vertical = 12.dp),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Text(
                text = stringResource(id = R.string.hte_coordinator_contact_label).uppercase(),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 10.sp,
                  lineHeight = 14.sp,
                ),
                color = OnboardingBrandBlue,
              )
              Text(
                text = "${attendanceState.coordinatorName} · ${attendanceState.coordinatorEmail}",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = DashboardTextPrimary,
              )
            }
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
        .testTag("hte_bottom_navigation")
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        HteBottomNavItem(
          label = stringResource(id = R.string.nav_home),
          isSelected = true,
          onClick = onNavigateToHome,
          modifier = Modifier
            .weight(1f)
            .testTag("hte_nav_home"),
        ) {
          OjtHomeVectorIcon(
            color = OnboardingBrandBlue,
            modifier = Modifier.size(22.dp),
          )
        }

        HteBottomNavItem(
          label = stringResource(id = R.string.nav_attendance),
          isSelected = false,
          onClick = onNavigateToAttendance,
          modifier = Modifier
            .weight(1f)
            .testTag("hte_nav_attendance"),
        ) {
          OjtCalendarVectorIcon(
            color = DashboardTextSecondary,
            modifier = Modifier.size(22.dp),
          )
        }

        HteBottomNavItem(
          label = stringResource(id = R.string.nav_reports),
          isSelected = false,
          onClick = onNavigateToReports,
          modifier = Modifier
            .weight(1f)
            .testTag("hte_nav_reports"),
        ) {
          OjtChartVectorIcon(
            color = DashboardTextSecondary,
            modifier = Modifier.size(22.dp),
          )
        }

        HteBottomNavItem(
          label = stringResource(id = R.string.nav_profile),
          isSelected = false,
          onClick = onNavigateToProfile,
          modifier = Modifier
            .weight(1f)
            .testTag("hte_nav_profile"),
        ) {
          OjtUserVectorIcon(
            color = DashboardTextSecondary,
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }

    if (showSupervisorProfileDialog) {
      SupervisorProfileDialog(
        attendanceState = attendanceState,
        onDismiss = { showSupervisorProfileDialog = false },
      )
    }
  }
}

@Composable
private fun HteDetailRow(
  label: String,
  value: String,
  icon: @Composable () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    icon()

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Text(
        text = label,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 10.sp,
          lineHeight = 14.sp,
        ),
        color = DashboardTextSecondary,
      )

      Text(
        text = value,
        style = TextStyle(
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.sp,
          lineHeight = 18.sp,
        ),
        color = DashboardTextPrimary,
      )
    }
  }
}

@Composable
private fun HteBottomNavItem(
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
 * 22dp Map Pin icon (left: 20.83%; right: 20.83%; top: 12.5%; bottom: 12.5%; border: 1.8px solid #245FF2).
 */
@Composable
private fun HtePinVectorIcon(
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

    // Pin teardrop outline
    val pinPath = Path().apply {
      moveTo(w * 0.50f, h * 0.875f)
      cubicTo(
        w * 0.34f, h * 0.72f,
        w * 0.2083f, h * 0.56f,
        w * 0.2083f, h * 0.4167f,
      )
      cubicTo(
        w * 0.2083f, h * 0.255f,
        w * 0.339f, h * 0.125f,
        w * 0.50f, h * 0.125f,
      )
      cubicTo(
        w * 0.661f, h * 0.125f,
        w * 0.7917f, h * 0.255f,
        w * 0.7917f, h * 0.4167f,
      )
      cubicTo(
        w * 0.7917f, h * 0.56f,
        w * 0.66f, h * 0.72f,
        w * 0.50f, h * 0.875f,
      )
      close()
    }
    drawPath(path = pinPath, color = color, style = stroke)

    // Inner dot circle (left: 41.67%; right: 41.67%; top: 33.33%; bottom: 50%)
    drawCircle(
      color = color,
      radius = w * 0.095f,
      center = Offset(w * 0.50f, h * 0.4167f),
      style = stroke,
    )
  }
}

/**
 * 22dp Phone Handset icon (left: 12.1%; right: 12.5%; top: 12.5%; bottom: 9.92%; border: 1.8px solid #245FF2).
 */
@Composable
private fun HtePhoneVectorIcon(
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

    val phonePath = Path().apply {
      moveTo(w * 0.68f, h * 0.62f)
      lineTo(w * 0.58f, h * 0.70f)
      cubicTo(
        w * 0.44f, h * 0.63f,
        w * 0.36f, h * 0.55f,
        w * 0.29f, h * 0.41f,
      )
      lineTo(w * 0.37f, h * 0.31f)
      lineTo(w * 0.28f, h * 0.14f)
      lineTo(w * 0.15f, h * 0.20f)
      cubicTo(
        w * 0.11f, h * 0.44f,
        w * 0.55f, h * 0.88f,
        w * 0.79f, h * 0.84f,
      )
      lineTo(w * 0.85f, h * 0.71f)
      close()
    }
    drawPath(path = phonePath, color = color, style = stroke)
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HostTrainingEstablishmentScreenPreview() {
  MyApplicationTheme {
    HostTrainingEstablishmentScreen(
      onNavigateToHome = {},
      onNavigateToAttendance = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
      onBackClick = {},
    )
  }
}
