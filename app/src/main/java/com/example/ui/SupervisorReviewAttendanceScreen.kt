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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AttendanceActionResult
import com.example.data.SupervisorAttendanceRecordItem
import com.example.data.local.AttendanceStatuses
import com.example.data.local.VerificationModes
import com.example.ui.theme.AttendanceAbsentBadgeBg
import com.example.ui.theme.AttendanceAbsentBadgeText
import com.example.ui.theme.AttendancePendingBadgeBg
import com.example.ui.theme.AttendancePendingBadgeText
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardCheckInGreen
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.DashboardTextSecondary
import com.example.ui.theme.HistoryPresentBadgeBg
import com.example.ui.theme.HistoryPresentBadgeText
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.ReportsPerformanceBg
import com.example.ui.theme.SignInErrorRed
import com.example.ui.theme.SignInInputBorder

/**
 * SS 05 / Review attendance Screen (Site Supervisor)
 * Live Room-backed record review allowing the supervisor to confirm or adjust credited hours (1..12h),
 * inspect GPS verification or device fallback status, add a note, and Approve or Request correction.
 */
@Composable
fun SupervisorReviewAttendanceScreen(
  record: SupervisorAttendanceRecordItem?,
  establishmentName: String = "Tech Solutions Inc.",
  establishmentAddress: String = "123 Business Avenue, Iligan City",
  onApproveAttendance: (
    recordId: Long,
    creditedHours: Int,
    supervisorNote: String?,
    onResult: (AttendanceActionResult) -> Unit,
  ) -> Unit = { _, _, _, _ -> },
  onRequestCorrection: (
    recordId: Long,
    supervisorNote: String?,
    onResult: (AttendanceActionResult) -> Unit,
  ) -> Unit = { _, _, _ -> },
  onBackToQueue: () -> Unit,
  onNavigateToHome: () -> Unit,
  onNavigateToAttendanceQueue: () -> Unit,
  onNavigateToReports: () -> Unit,
  onNavigateToProfile: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackToQueue)

  val scrollState = rememberScrollState()
  val recordKey = record?.recordId ?: -1L
  var creditedHours by rememberSaveable(recordKey) {
    mutableIntStateOf(record?.suggestedHours ?: 8)
  }
  var supervisorNote by rememberSaveable(recordKey) {
    mutableStateOf(record?.supervisorNote.orEmpty())
  }
  var isSubmitting by rememberSaveable(recordKey) { mutableStateOf(false) }
  var errorText by rememberSaveable(recordKey) { mutableStateOf<String?>(null) }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("supervisor_review_attendance_root")
  ) {
    val isCompactDevice = maxHeight < 780.dp || maxWidth < 360.dp
    val horizontalPad = if (maxWidth < 360.dp) 16.dp else 24.dp
    val topPad = if (isCompactDevice) 16.dp else 20.dp
    val sectionGapDp = if (isCompactDevice) 11.dp else 14.dp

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
              .heightIn(min = 36.dp)
              .testTag("ss_review_header"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onBackToQueue)
                .testTag("ss_review_back_button"),
              contentAlignment = Alignment.CenterStart,
            ) {
              BackChevronIcon(
                contentDescription = stringResource(id = R.string.cd_back_button),
                modifier = Modifier.size(22.dp),
              )
            }

            Text(
              text = stringResource(id = R.string.ss_review_page_title),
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

          if (record == null) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(20.dp)
                .testTag("ss_review_missing_card"),
              verticalArrangement = Arrangement.spacedBy(12.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = stringResource(id = R.string.ss_review_missing_record),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 14.sp,
                  lineHeight = 20.sp,
                  textAlign = TextAlign.Center,
                ),
                color = DashboardTextSecondary,
              )
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(DashboardSoftBlueSurface)
                  .clickable(onClick = onBackToQueue)
                  .padding(12.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(id = R.string.ss_queue_page_title),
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
          } else {
            val isPending = record.status == AttendanceStatuses.PENDING
            val isApproved = record.status == AttendanceStatuses.PRESENT

            // 1. Subtitle
            Text(
              text = stringResource(id = R.string.ss_review_page_subtitle),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
              ),
              color = DashboardTextSecondary,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 36.dp)
                .testTag("ss_review_subtitle"),
            )

            // 2. Student attendance record card
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .testTag("ss_review_student_record_card"),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = record.studentName,
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 28.sp,
                  ),
                  color = DashboardTextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f),
                )

                Spacer(modifier = Modifier.width(8.dp))

                val badgeBg = when (record.status) {
                  AttendanceStatuses.PRESENT -> HistoryPresentBadgeBg
                  AttendanceStatuses.REJECTED -> AttendanceAbsentBadgeBg
                  else -> AttendancePendingBadgeBg
                }
                val badgeText = when (record.status) {
                  AttendanceStatuses.PRESENT -> HistoryPresentBadgeText
                  AttendanceStatuses.REJECTED -> AttendanceAbsentBadgeText
                  else -> AttendancePendingBadgeText
                }
                val badgeLabel = when (record.status) {
                  AttendanceStatuses.PRESENT -> stringResource(id = R.string.attendance_history_status_present)
                  AttendanceStatuses.REJECTED -> stringResource(id = R.string.attendance_rejected_status)
                  else -> stringResource(id = R.string.ss_queue_status_pending)
                }
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(badgeBg)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = badgeLabel,
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 11.sp,
                      lineHeight = 15.sp,
                    ),
                    color = badgeText,
                  )
                }
              }

              Text(
                text = record.courseAndId,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 11.sp,
                  lineHeight = 15.sp,
                ),
                color = DashboardTextSecondary,
                modifier = Modifier.fillMaxWidth(),
              )

              AttendanceDetailRow(
                label = stringResource(id = R.string.ss_review_date_label),
                value = record.formattedDate,
              )

              AttendanceDetailRow(
                label = stringResource(id = R.string.ss_review_time_in_label),
                value = record.timeInDisplay,
              )

              AttendanceDetailRow(
                label = stringResource(id = R.string.ss_review_time_out_label),
                value = record.timeOutDisplay,
              )

              AttendanceDetailRow(
                label = stringResource(id = R.string.ss_review_total_credited_label),
                value = if (isPending) {
                  "${record.durationDisplay} logged"
                } else {
                  record.durationDisplay
                },
              )

              record.studentNote?.takeIf { it.isNotBlank() }?.let { note ->
                AttendanceDetailRow(
                  label = stringResource(id = R.string.ss_review_student_note_label),
                  value = note,
                )
              }
            }

            // 2b. Student Daily Task / Accomplishment Log card (enhancement)
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .testTag("ss_review_task_log_card"),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = stringResource(id = R.string.ss_review_task_log_label),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = DashboardTextPrimary,
              )

              val taskText = record.taskLog?.trim().orEmpty()
              Text(
                text = taskText.ifEmpty { stringResource(id = R.string.ss_review_task_log_empty) },
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 13.sp,
                  lineHeight = 18.sp,
                ),
                color = if (taskText.isNotEmpty()) DashboardTextPrimary else DashboardTextSecondary,
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("ss_review_task_log_text"),
              )
            }

            // 3. Editable Credited Hours Stepper (shown when Pending so supervisor can confirm/adjust hours)
            if (isPending) {
              val decreaseCd = stringResource(id = R.string.ss_review_decrease_hours_cd)
              val increaseCd = stringResource(id = R.string.ss_review_increase_hours_cd)
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(20.dp))
                  .background(PureWhite)
                  .padding(horizontal = 18.dp, vertical = 14.dp)
                  .testTag("ss_review_credited_hours_card"),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = stringResource(id = R.string.ss_review_credited_hours_label),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                  ),
                  color = DashboardTextPrimary,
                )

                Text(
                  text = stringResource(id = R.string.ss_review_credited_hours_hint),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                  ),
                  color = DashboardTextSecondary,
                )

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Box(
                    modifier = Modifier
                      .size(48.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(DashboardSoftBlueSurface)
                      .clickable(enabled = creditedHours > 1 && !isSubmitting) {
                        creditedHours = (creditedHours - 1).coerceAtLeast(1)
                      }
                      .semantics { contentDescription = decreaseCd }
                      .testTag("ss_review_hours_decrease_button"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = "−",
                      style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 24.sp,
                      ),
                      color = if (creditedHours > 1) OnboardingBrandBlue else DashboardTextSecondary,
                    )
                  }

                  Text(
                    text = if (creditedHours == 1) "1 hour" else "$creditedHours hours",
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 18.sp,
                      lineHeight = 24.sp,
                      textAlign = TextAlign.Center,
                    ),
                    color = DashboardTextPrimary,
                    modifier = Modifier
                      .weight(1f)
                      .testTag("ss_review_hours_value"),
                  )

                  Box(
                    modifier = Modifier
                      .size(48.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(DashboardSoftBlueSurface)
                      .clickable(enabled = creditedHours < 12 && !isSubmitting) {
                        creditedHours = (creditedHours + 1).coerceAtMost(12)
                      }
                      .semantics { contentDescription = increaseCd }
                      .testTag("ss_review_hours_increase_button"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = "+",
                      style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 24.sp,
                      ),
                      color = if (creditedHours < 12) OnboardingBrandBlue else DashboardTextSecondary,
                    )
                  }
                }
              }
            }

            // 4. Dynamic Verified Location / Fallback card
            val locationCardBg = if (record.isGpsVerified) ReportsPerformanceBg else AttendancePendingBadgeBg
            val locationTint = if (record.isGpsVerified) DashboardCheckInGreen else AttendancePendingBadgeText
            val locationTitle = stringResource(
              id = if (record.isGpsVerified) {
                R.string.ss_review_location_matched_title
              } else {
                R.string.ss_review_fallback_title
              }
            )
            val locationBody = if (record.isGpsVerified) {
              val coordsLine = record.coordinatesDisplay?.let { "\nGPS: $it" } ?: ""
              "$establishmentName\n$establishmentAddress$coordsLine"
            } else {
              "${record.locationLabel}\n${stringResource(id = R.string.ss_review_fallback_body)}"
            }

            Column(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 92.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(locationCardBg)
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .testTag("ss_review_verified_location_card"),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                LocationPinVectorIcon(
                  color = locationTint,
                  contentDescription = stringResource(id = R.string.cd_location_pin_icon),
                  modifier = Modifier.size(22.dp),
                )

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                  text = locationTitle,
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                  ),
                  color = locationTint,
                  modifier = Modifier.weight(1f),
                )
              }

              Text(
                text = locationBody,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = DashboardTextPrimary,
                modifier = Modifier.fillMaxWidth(),
              )
            }

            // 5. Supervisor note card (editable if Pending, read-only if already reviewed and non-blank)
            if (isPending || !record.supervisorNote.isNullOrBlank()) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 71.dp)
                  .clip(RoundedCornerShape(20.dp))
                  .background(PureWhite)
                  .padding(horizontal = 18.dp, vertical = 14.dp)
                  .testTag("ss_review_supervisor_note_card"),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = stringResource(id = R.string.ss_review_note_label),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                  ),
                  color = DashboardTextPrimary,
                  modifier = Modifier.fillMaxWidth(),
                )

                if (isPending) {
                  BasicTextField(
                    value = supervisorNote,
                    onValueChange = { supervisorNote = it },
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
                      .heightIn(min = 44.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .border(1.dp, SignInInputBorder, RoundedCornerShape(10.dp))
                      .padding(horizontal = 12.dp, vertical = 10.dp)
                      .testTag("ss_review_note_input"),
                    decorationBox = { innerTextField ->
                      Box(contentAlignment = Alignment.CenterStart) {
                        if (supervisorNote.isEmpty()) {
                          Text(
                            text = stringResource(id = R.string.ss_review_note_placeholder),
                            style = TextStyle(
                              fontFamily = InterFontFamily,
                              fontWeight = FontWeight.Normal,
                              fontSize = 13.sp,
                              lineHeight = 18.sp,
                              color = DashboardTextSecondary,
                            ),
                          )
                        }
                        innerTextField()
                      }
                    },
                  )
                } else {
                  Text(
                    text = record.supervisorNote.orEmpty(),
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.Normal,
                      fontSize = 13.sp,
                      lineHeight = 18.sp,
                    ),
                    color = DashboardTextSecondary,
                    modifier = Modifier.fillMaxWidth(),
                  )
                }
              }
            }

            errorText?.let { err ->
              Text(
                text = err,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 12.sp,
                  lineHeight = 16.sp,
                ),
                color = SignInErrorRed,
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("ss_review_error_text"),
              )
            }

            // 6. Action buttons (Pending) or status summary banner (Approved / Returned)
            if (isPending) {
              Text(
                text = stringResource(id = R.string.ss_review_confirmation_caption),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 11.sp,
                  lineHeight = 15.sp,
                ),
                color = DashboardTextSecondary,
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 30.dp)
                  .testTag("ss_review_confirmation_caption"),
              )

              // Approve attendance button
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(50.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (!isSubmitting) OnboardingBrandBlue else SignInInputBorder)
                  .clickable(enabled = !isSubmitting) {
                    isSubmitting = true
                    errorText = null
                    onApproveAttendance(record.recordId, creditedHours, supervisorNote) { result ->
                      isSubmitting = false
                      if (result is AttendanceActionResult.Error) {
                        errorText = result.message
                      }
                    }
                  }
                  .padding(horizontal = 16.dp, vertical = 15.dp)
                  .testTag("ss_review_approve_button"),
                contentAlignment = Alignment.Center,
              ) {
                val hoursSuffix = if (creditedHours == 1) "1h" else "${creditedHours}h"
                Text(
                  text = "${stringResource(id = R.string.ss_review_approve_cta)} ($hoursSuffix)",
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                  ),
                  color = PureWhite,
                  modifier = Modifier.fillMaxWidth(),
                )
              }

              // Request correction button
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(50.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(DashboardSoftBlueSurface)
                  .clickable(enabled = !isSubmitting) {
                    isSubmitting = true
                    errorText = null
                    onRequestCorrection(record.recordId, supervisorNote) { result ->
                      isSubmitting = false
                      if (result is AttendanceActionResult.Error) {
                        errorText = result.message
                      }
                    }
                  }
                  .padding(horizontal = 16.dp, vertical = 15.dp)
                  .testTag("ss_review_request_correction_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(id = R.string.ss_review_request_correction_cta),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                  ),
                  color = OnboardingBrandBlue,
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            } else {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (isApproved) HistoryPresentBadgeBg else AttendanceAbsentBadgeBg)
                  .padding(horizontal = 16.dp, vertical = 14.dp)
                  .testTag("ss_review_readonly_banner"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(
                    id = if (isApproved) {
                      R.string.ss_review_approved_banner
                    } else {
                      R.string.ss_review_returned_banner
                    }
                  ),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center,
                  ),
                  color = if (isApproved) HistoryPresentBadgeText else AttendanceAbsentBadgeText,
                )
              }
            }
          }
        }
      }
    }

    // Bottom navigation pinned at the bottom
    SupervisorBottomNavigationBar(
      selectedTab = SupervisorBottomTab.Attendance,
      onHomeClick = onNavigateToHome,
      onAttendanceClick = onNavigateToAttendanceQueue,
      onReportsClick = onNavigateToReports,
      onProfileClick = onNavigateToProfile,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .testTag("ss_review_bottom_navigation"),
    )
  }
}

@Composable
private fun AttendanceDetailRow(
  label: String,
  value: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 17.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
      ),
      color = DashboardTextSecondary,
      modifier = Modifier.weight(145f),
    )

    Spacer(modifier = Modifier.width(10.dp))

    Text(
      text = value,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 17.sp,
      ),
      color = DashboardTextPrimary,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(161f),
    )
  }
}

@Composable
private fun BackChevronIcon(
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

@Composable
private fun LocationPinVectorIcon(
  color: Color = DashboardCheckInGreen,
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

    val pinPath = Path().apply {
      moveTo(w * 0.50f, h * 0.875f)
      cubicTo(
        w * 0.28f,
        h * 0.66f,
        w * 0.2083f,
        h * 0.52f,
        w * 0.2083f,
        h * 0.40f,
      )
      cubicTo(
        w * 0.2083f,
        h * 0.23f,
        w * 0.338f,
        h * 0.125f,
        w * 0.50f,
        h * 0.125f,
      )
      cubicTo(
        w * 0.662f,
        h * 0.125f,
        w * 0.7917f,
        h * 0.23f,
        w * 0.7917f,
        h * 0.40f,
      )
      cubicTo(
        w * 0.7917f,
        h * 0.52f,
        w * 0.72f,
        h * 0.66f,
        w * 0.50f,
        h * 0.875f,
      )
      close()
    }
    drawPath(path = pinPath, color = color, style = stroke)

    drawCircle(
      color = color,
      radius = w * 0.088f,
      center = Offset(w * 0.50f, h * 0.40f),
      style = stroke,
    )
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SupervisorReviewAttendanceScreenPreview() {
  MyApplicationTheme {
    SupervisorReviewAttendanceScreen(
      record = SupervisorAttendanceRecordItem(
        recordId = 1L,
        studentUserId = 1L,
        studentName = "Juan Dela Cruz",
        studentProgram = "BS Information Technology",
        studentId = "202435917",
        dateKey = "2026-11-23",
        timeInMillis = null,
        timeOutMillis = null,
        creditedMinutes = 480,
        status = AttendanceStatuses.PENDING,
        verificationMode = VerificationModes.GPS_VERIFIED,
        latitude = 8.2280,
        longitude = 124.2452,
        locationLabel = "Tech Solutions Inc.",
        studentNote = "Completed daily OJT tasks",
        taskLog = "Assisted IT helpdesk tickets and documented network patch logs",
        supervisorNote = null,
      ),
      onBackToQueue = {},
      onNavigateToHome = {},
      onNavigateToAttendanceQueue = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
    )
  }
}
