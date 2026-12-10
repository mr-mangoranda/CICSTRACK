package com.example.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.AttendanceActionResult
import com.example.data.AttendanceDateUtils
import com.example.data.AttendanceLocationHelper
import com.example.data.LocationCaptureResult
import com.example.data.local.VerificationModes
import com.example.ui.theme.AttendancePendingBadgeBg
import com.example.ui.theme.AttendancePendingBadgeText
import com.example.ui.theme.DashboardCheckInGreen
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.DashboardTextSecondary
import com.example.ui.theme.HistoryPresentBadgeBg
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SignInErrorRed
import com.example.ui.theme.SignInInputBg
import com.example.ui.theme.SignInInputBorder
import java.util.Locale

enum class AttendanceCheckMode {
  TimeIn,
  TimeOut,
  Resubmit,
}

/**
 * Real foreground GPS location verification dialog for Student Time In / Time Out / Re-submit,
 * with automatic fallback to on-device timestamp recording when permission is denied
 * or no live GPS fix is available on the device/emulator.
 */
@Composable
fun AttendanceVerifyDialog(
  mode: AttendanceCheckMode,
  establishmentName: String?,
  initialNote: String = "",
  initialTaskLog: String = "",
  onConfirmRecord: (
    verificationMode: String,
    latitude: Double?,
    longitude: Double?,
    note: String?,
    taskLog: String?,
    onResult: (AttendanceActionResult) -> Unit,
  ) -> Unit,
  onSuccessMessage: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scrollState = rememberScrollState()
  var isCheckingGps by remember { mutableStateOf(true) }
  var captureResult by remember { mutableStateOf<LocationCaptureResult?>(null) }
  var retryCounter by remember { mutableIntStateOf(0) }
  var hasRequestedPermissionOnce by remember { mutableStateOf(false) }
  var noteText by remember(initialNote) { mutableStateOf(initialNote) }
  var taskLogText by remember(initialTaskLog) { mutableStateOf(initialTaskLog) }
  var isSubmitting by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions(),
  ) { grants ->
    val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
      grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    if (granted) {
      retryCounter++
    } else {
      isCheckingGps = false
      captureResult = LocationCaptureResult.PermissionDenied
    }
  }

  LaunchedEffect(retryCounter) {
    isCheckingGps = true
    errorText = null
    if (!AttendanceLocationHelper.hasLocationPermission(context)) {
      if (!hasRequestedPermissionOnce) {
        hasRequestedPermissionOnce = true
        permissionLauncher.launch(
          arrayOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
          )
        )
      } else {
        isCheckingGps = false
        captureResult = LocationCaptureResult.PermissionDenied
      }
      return@LaunchedEffect
    }
    captureResult = AttendanceLocationHelper.captureCurrentLocation(context)
    isCheckingGps = false
  }

  val verifiedLocation = captureResult as? LocationCaptureResult.Verified
  val isPermissionDenied = captureResult is LocationCaptureResult.PermissionDenied
  val isFallback = !isCheckingGps && verifiedLocation == null
  val currentTimePreview = remember(retryCounter) {
    AttendanceDateUtils.formatTime(System.currentTimeMillis())
  }

  Dialog(onDismissRequest = { if (!isSubmitting) onDismiss() }) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("attendance_verify_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Title & Subtitle
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(
              id = when (mode) {
                AttendanceCheckMode.TimeIn -> R.string.attendance_verify_title_in
                AttendanceCheckMode.TimeOut -> R.string.attendance_verify_title_out
                AttendanceCheckMode.Resubmit -> R.string.attendance_verify_title_resubmit
              }
            ),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 18.sp,
              lineHeight = 24.sp,
            ),
            color = DashboardTextPrimary,
          )

          Text(
            text = stringResource(
              id = when (mode) {
                AttendanceCheckMode.TimeIn -> R.string.attendance_verify_subtitle_in
                AttendanceCheckMode.TimeOut -> R.string.attendance_verify_subtitle_out
                AttendanceCheckMode.Resubmit -> R.string.attendance_verify_subtitle_resubmit
              }
            ),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Normal,
              fontSize = 12.sp,
              lineHeight = 17.sp,
            ),
            color = DashboardTextSecondary,
          )
        }

        // Timestamp + Site summary chip
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DashboardSoftBlueSurface)
            .padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = establishmentName ?: stringResource(id = R.string.dashboard_placement_pending),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 12.sp,
              lineHeight = 16.sp,
            ),
            color = DashboardTextPrimary,
            modifier = Modifier.weight(1f),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = currentTimePreview,
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              lineHeight = 16.sp,
            ),
            color = OnboardingBrandBlue,
          )
        }

        // GPS verification status panel
        when {
          isCheckingGps -> {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(SignInInputBg)
                .border(1.dp, SignInInputBorder, RoundedCornerShape(14.dp))
                .padding(14.dp)
                .testTag("attendance_verify_loading_box"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = OnboardingBrandBlue,
              )
              Text(
                text = stringResource(id = R.string.attendance_verify_checking),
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

          verifiedLocation != null -> {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(HistoryPresentBadgeBg)
                .padding(14.dp)
                .testTag("attendance_verify_gps_success_box"),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "●  ${stringResource(id = R.string.attendance_verify_gps_ready)}",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = DashboardCheckInGreen,
              )
              val coords = String.format(
                Locale.US,
                "Coordinates: %.4f, %.4f",
                verifiedLocation.latitude,
                verifiedLocation.longitude,
              )
              val accuracy = verifiedLocation.accuracyMeters?.let { " (±${it.toInt()}m)" } ?: ""
              Text(
                text = "$coords$accuracy",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 11.sp,
                  lineHeight = 15.sp,
                ),
                color = DashboardTextSecondary,
              )
            }
          }

          else -> {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(AttendancePendingBadgeBg)
                .padding(14.dp)
                .testTag("attendance_verify_fallback_box"),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "●  ${stringResource(id = R.string.attendance_verify_fallback_ready)}",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = AttendancePendingBadgeText,
              )
              Text(
                text = stringResource(
                  id = if (isPermissionDenied) {
                    R.string.attendance_verify_fallback_permission_note
                  } else {
                    R.string.attendance_verify_fallback_signal_note
                  }
                ),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 11.sp,
                  lineHeight = 16.sp,
                ),
                color = DashboardTextPrimary,
              )
              Text(
                text = stringResource(
                  id = if (isPermissionDenied) {
                    R.string.attendance_verify_grant_permission
                  } else {
                    R.string.attendance_verify_retry_gps
                  }
                ),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.sp,
                  lineHeight = 16.sp,
                ),
                color = OnboardingBrandBlue,
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .clickable {
                    if (isPermissionDenied) {
                      permissionLauncher.launch(
                        arrayOf(
                          Manifest.permission.ACCESS_COARSE_LOCATION,
                          Manifest.permission.ACCESS_FINE_LOCATION,
                        )
                      )
                    } else {
                      retryCounter++
                    }
                  }
                  .padding(vertical = 4.dp)
                  .testTag("attendance_verify_retry_button"),
              )
            }
          }
        }

        // Daily task / accomplishment log field for Time Out & Re-submit
        if (mode == AttendanceCheckMode.TimeOut || mode == AttendanceCheckMode.Resubmit) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = stringResource(id = R.string.attendance_task_log_label),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 15.sp,
              ),
              color = DashboardTextSecondary,
            )
            OutlinedTextField(
              value = taskLogText,
              onValueChange = { taskLogText = it },
              placeholder = {
                Text(
                  text = stringResource(id = R.string.attendance_task_log_placeholder),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                  ),
                  color = DashboardTextSecondary,
                )
              },
              minLines = 2,
              maxLines = 4,
              shape = RoundedCornerShape(12.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SignInInputBg,
                unfocusedContainerColor = SignInInputBg,
                focusedBorderColor = OnboardingBrandBlue,
                unfocusedBorderColor = SignInInputBorder,
                focusedTextColor = DashboardTextPrimary,
                unfocusedTextColor = DashboardTextPrimary,
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("attendance_verify_task_log_input"),
            )
          }
        }

        // Optional work note field
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(id = R.string.attendance_verify_note_label),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 11.sp,
              lineHeight = 15.sp,
            ),
            color = DashboardTextSecondary,
          )
          OutlinedTextField(
            value = noteText,
            onValueChange = { noteText = it },
            placeholder = {
              Text(
                text = stringResource(id = R.string.attendance_verify_note_placeholder),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontSize = 12.sp,
                ),
                color = DashboardTextSecondary,
              )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = SignInInputBg,
              unfocusedContainerColor = SignInInputBg,
              focusedBorderColor = OnboardingBrandBlue,
              unfocusedBorderColor = SignInInputBorder,
              focusedTextColor = DashboardTextPrimary,
              unfocusedTextColor = DashboardTextPrimary,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("attendance_verify_note_input"),
          )
        }

        errorText?.let { err ->
          Text(
            text = err,
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 11.sp,
              lineHeight = 15.sp,
            ),
            color = SignInErrorRed,
            modifier = Modifier.testTag("attendance_verify_error_text"),
          )
        }

        // Action Buttons
        val confirmButtonLabel = when {
          mode == AttendanceCheckMode.TimeIn && isFallback ->
            stringResource(id = R.string.attendance_verify_confirm_fallback_in)
          mode == AttendanceCheckMode.TimeOut && isFallback ->
            stringResource(id = R.string.attendance_verify_confirm_fallback_out)
          mode == AttendanceCheckMode.Resubmit && isFallback ->
            stringResource(id = R.string.attendance_verify_confirm_fallback_resubmit)
          mode == AttendanceCheckMode.TimeIn ->
            stringResource(id = R.string.attendance_verify_confirm_in)
          mode == AttendanceCheckMode.TimeOut ->
            stringResource(id = R.string.attendance_verify_confirm_out)
          else ->
            stringResource(id = R.string.attendance_verify_confirm_resubmit)
        }

        val canSubmit = !isCheckingGps && !isSubmitting
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (canSubmit) OnboardingBrandBlue else SignInInputBorder)
            .clickable(enabled = canSubmit) {
              isSubmitting = true
              errorText = null
              val verificationMode = if (verifiedLocation != null) {
                VerificationModes.GPS_VERIFIED
              } else {
                VerificationModes.FALLBACK_UNVERIFIED
              }
              onConfirmRecord(
                verificationMode,
                verifiedLocation?.latitude,
                verifiedLocation?.longitude,
                noteText,
                taskLogText.takeIf { mode != AttendanceCheckMode.TimeIn },
              ) { result ->
                isSubmitting = false
                when (result) {
                  is AttendanceActionResult.Success -> {
                    onSuccessMessage(result.message)
                    onDismiss()
                  }
                  is AttendanceActionResult.Error -> {
                    errorText = result.message
                  }
                }
              }
            }
            .padding(horizontal = 16.dp, vertical = 13.dp)
            .testTag("attendance_verify_confirm_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = confirmButtonLabel,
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

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = !isSubmitting, onClick = onDismiss)
            .testTag("attendance_verify_cancel_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(id = R.string.attendance_verify_cancel),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
              lineHeight = 18.sp,
            ),
            color = DashboardTextSecondary,
          )
        }
      }
    }
  }
}
