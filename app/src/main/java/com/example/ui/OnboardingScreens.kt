package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.IllusAccentMintAttendance
import com.example.ui.theme.IllusAccentMintMonitor
import com.example.ui.theme.IllusBackdropAttendance
import com.example.ui.theme.IllusBackdropMonitor
import com.example.ui.theme.IllusBadgeShadowAttendance
import com.example.ui.theme.IllusShadowAttendance
import com.example.ui.theme.IllusShadowMonitor
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBadgeBg
import com.example.ui.theme.OnboardingBadgeText
import com.example.ui.theme.OnboardingBodyGray
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.OnboardingBrandDark
import com.example.ui.theme.OnboardingCapBg
import com.example.ui.theme.OnboardingStatusDark
import com.example.ui.theme.OnboardingStepInactive
import com.example.ui.theme.OnboardingStrokeDark
import com.example.ui.theme.PureWhite

/**
 * 02 / Monitor your OJT
 * Built to match the Figma specification (390x844 reference frame with 342x736 Screen body at top: 64px).
 */
@Composable
fun MonitorOjtScreen(
  onContinueClick: () -> Unit,
  onSkipClick: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  OnboardingScaffold(
    badgeText = stringResource(id = R.string.monitor_ojt_badge),
    badgeWidthDp = 150,
    headlineText = stringResource(id = R.string.monitor_ojt_headline),
    subtitleText = stringResource(id = R.string.monitor_ojt_subtitle),
    activeStep = 1,
    primaryButtonText = stringResource(id = R.string.onboarding_continue),
    onPrimaryClick = onContinueClick,
    onSkipClick = onSkipClick,
    screenTag = "monitor_ojt_screen_root",
    primaryButtonTag = "monitor_ojt_continue_button",
    modifier = modifier,
  ) {
    OjtTimeTrackingIllustration(
      contentDescription = stringResource(id = R.string.cd_monitor_ojt_illustration),
      modifier = Modifier
        .size(310.dp)
        .testTag("monitor_ojt_illustration"),
    )
  }
}

/**
 * 03 / Verified attendance
 * Built to match the Figma specification (390x844 reference frame with 342x736 Screen body at top: 64px).
 */
@Composable
fun VerifiedAttendanceScreen(
  onGetStartedClick: () -> Unit,
  onSkipClick: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  OnboardingScaffold(
    badgeText = stringResource(id = R.string.verified_attendance_badge),
    badgeWidthDp = 169,
    headlineText = stringResource(id = R.string.verified_attendance_headline),
    subtitleText = stringResource(id = R.string.verified_attendance_subtitle),
    activeStep = 2,
    primaryButtonText = stringResource(id = R.string.welcome_cta_get_started),
    onPrimaryClick = onGetStartedClick,
    onSkipClick = onSkipClick,
    screenTag = "verified_attendance_screen_root",
    primaryButtonTag = "verified_attendance_get_started_button",
    modifier = modifier,
  ) {
    AttendanceVerificationIllustration(
      contentDescription = stringResource(id = R.string.cd_verified_attendance_illustration),
      modifier = Modifier
        .size(310.dp)
        .testTag("verified_attendance_illustration"),
    )
  }
}

@Composable
private fun OnboardingScaffold(
  badgeText: String,
  badgeWidthDp: Int,
  headlineText: String,
  subtitleText: String,
  activeStep: Int,
  primaryButtonText: String,
  onPrimaryClick: () -> Unit,
  onSkipClick: () -> Unit,
  screenTag: String,
  primaryButtonTag: String,
  modifier: Modifier = Modifier,
  illustrationContent: @Composable () -> Unit,
) {
  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(PureWhite)
      .testTag(screenTag)
  ) {
    val vScale = (maxHeight.value / 844f).coerceIn(0.75f, 1.25f)
    val screenBodyTopDp = 64f * vScale

    // Screen body: left: 24px, top: 64px, width: 342px, height: 736px
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 24.dp),
      contentAlignment = Alignment.TopCenter,
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 342.dp)
      ) {
        // 1. Onboarding header (top: 0px, height: 40px, width: 342px)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .offset(y = screenBodyTopDp.dp)
            .testTag("onboarding_header"),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          // cap icon box: width: 32px; height: 32px; background: #EDF2FF; border-radius: 10px
          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(OnboardingCapBg),
            contentAlignment = Alignment.Center,
          ) {
            HeaderCapIcon(
              modifier = Modifier.size(20.dp)
            )
          }

          Spacer(modifier = Modifier.width(12.dp))

          // CICSTrack: font-weight: 600; font-size: 19px; line-height: 28px; letter-spacing: -0.5px; color: #102650
          Text(
            text = stringResource(id = R.string.welcome_brand_title),
            style = MaterialTheme.typography.titleLarge,
            color = OnboardingBrandDark,
            modifier = Modifier.weight(1f),
          )

          // Skip / Touch target (width: 56px; height: 44px; text-align: right; color: #5D6D87)
          Box(
            modifier = Modifier
              .size(width = 56.dp, height = 44.dp)
              .clip(RoundedCornerShape(8.dp))
              .clickable(onClick = onSkipClick)
              .testTag("onboarding_skip_button"),
            contentAlignment = Alignment.CenterEnd,
          ) {
            Text(
              text = stringResource(id = R.string.onboarding_skip),
              style = MaterialTheme.typography.labelLarge,
              color = OnboardingBodyGray,
              textAlign = TextAlign.End,
            )
          }
        }

        // 2. Illustration (width: 310px; height: 310px; left: 16px; top: 72px)
        Box(
          modifier = Modifier
            .align(Alignment.TopCenter)
            .offset(y = (screenBodyTopDp + 72f * vScale).dp)
            .size(310.dp),
          contentAlignment = Alignment.Center,
        ) {
          illustrationContent()
        }

        // 3. Pill label (top: 386px; height: 28px; padding: 6px 12px; background: #EDF3FF; border-radius: 20px)
        Box(
          modifier = Modifier
            .align(Alignment.TopCenter)
            .offset(y = (screenBodyTopDp + 386f * vScale).dp)
            .width(badgeWidthDp.dp)
            .height(28.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(OnboardingBadgeBg)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("onboarding_badge_pill"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = OnboardingBadgeText,
            textAlign = TextAlign.Center,
            maxLines = 1,
          )
        }

        // 4. Onboarding message (top: 424px; width: 342px; height: 168px; gap: 18px)
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .offset(y = (screenBodyTopDp + 424f * vScale).dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          // Headline: width: 342px; height: 78px; font-weight: 600; font-size: 34px; line-height: 39px; letter-spacing: -1.1px; color: #102650
          Text(
            text = headlineText,
            style = MaterialTheme.typography.headlineLarge,
            color = OnboardingBrandDark,
            textAlign = TextAlign.Center,
            modifier = Modifier
              .fillMaxWidth()
              .height(78.dp)
              .testTag("onboarding_headline_text"),
          )

          Spacer(modifier = Modifier.height((18f * vScale).dp))

          // Subtitle: width: 312px; height: 72px; font-weight: 400; font-size: 15px; line-height: 24px; color: #5D6D87
          Text(
            text = subtitleText,
            style = MaterialTheme.typography.bodyLarge,
            color = OnboardingBodyGray,
            textAlign = TextAlign.Center,
            modifier = Modifier
              .width(312.dp)
              .height(72.dp)
              .testTag("onboarding_subtitle_text"),
          )
        }

        // 5. Onboarding steps indicator (top: 636px; width: 342px; height: 8px; gap: 8px)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .offset(y = (screenBodyTopDp + 636f * vScale).dp)
            .testTag("onboarding_step_indicators"),
          horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          // Step 1
          Box(
            modifier = Modifier
              .width(if (activeStep == 1) 28.dp else 6.dp)
              .height(6.dp)
              .clip(RoundedCornerShape(3.dp))
              .background(if (activeStep == 1) OnboardingBrandBlue else OnboardingStepInactive)
          )
          // Step 2
          Box(
            modifier = Modifier
              .width(if (activeStep == 2) 28.dp else 6.dp)
              .height(6.dp)
              .clip(RoundedCornerShape(3.dp))
              .background(if (activeStep == 2) OnboardingBrandBlue else OnboardingStepInactive)
          )
        }

        // 6. Primary CTA button (top: 678px; width: 342px; height: 58px; background: #245FF2; border-radius: 12px)
        // box-shadow: 0px 6px 14px rgba(36, 95, 242, 0.18)
        Button(
          onClick = onPrimaryClick,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = OnboardingBrandBlue,
            contentColor = PureWhite,
          ),
          contentPadding = PaddingValues(16.dp),
          elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 6.dp,
            pressedElevation = 2.dp,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .offset(y = (screenBodyTopDp + 678f * vScale).dp)
            .shadow(
              elevation = 10.dp,
              shape = RoundedCornerShape(12.dp),
              ambientColor = OnboardingBrandBlue,
              spotColor = OnboardingBrandBlue,
            )
            .testTag(primaryButtonTag),
        ) {
          Text(
            text = primaryButtonText,
            style = MaterialTheme.typography.titleMedium,
            color = PureWhite,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }
  }
}

/**
 * Small 1.8dp blue graduation cap icon for the 32x32 header badge.
 */
@Composable
private fun HeaderCapIcon(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val strokeWidthPx = 1.8.dp.toPx()
    val stroke = Stroke(
      width = strokeWidthPx,
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
    )

    val diamondPath = Path().apply {
      moveTo(w * 0.50f, h * 0.125f)
      lineTo(w * 0.9167f, h * 0.375f)
      lineTo(w * 0.50f, h * 0.625f)
      lineTo(w * 0.0833f, h * 0.375f)
      close()
    }
    drawPath(path = diamondPath, color = OnboardingBrandBlue, style = stroke)

    drawLine(
      color = OnboardingBrandBlue,
      start = Offset(w * 0.9167f, h * 0.375f),
      end = Offset(w * 0.9167f, h * 0.6667f),
      strokeWidth = strokeWidthPx,
      cap = StrokeCap.Round,
    )

    val basePath = Path().apply {
      moveTo(w * 0.25f, h * 0.479f)
      lineTo(w * 0.25f, h * 0.6875f)
      quadraticTo(w * 0.50f, h * 0.855f, w * 0.75f, h * 0.6875f)
      lineTo(w * 0.75f, h * 0.479f)
    }
    drawPath(path = basePath, color = OnboardingBrandBlue, style = stroke)
  }
}

/**
 * OJT time tracking illustration (310dp x 310dp) for 02 / Monitor your OJT
 * Replicates all Figma vector layers, colors, and -6deg rotated time-log card + clock badge.
 */
@Composable
fun OjtTimeTrackingIllustration(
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
    val stroke15 = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val cardCorner = CornerRadius(12.dp.toPx(), 12.dp.toPx())

    // 1. Backdrop circle: left 13.55%, right 13.55%, top 13.55%, bottom 13.55% (#E9EFFF)
    drawCircle(
      color = IllusBackdropMonitor,
      radius = w * (1f - 0.1355f * 2f) / 2f,
      center = Offset(w * 0.5f, h * 0.5f),
    )

    // 2. Accents
    // Top-right mint circle: left 74.19%, right 16.13%, top 20.97%, bottom 69.35% (#AFE9DB)
    val mintLeft = w * 0.7419f
    val mintTop = h * 0.2097f
    val mintSize = w * (1f - 0.7419f - 0.1613f)
    drawCircle(
      color = IllusAccentMintMonitor,
      radius = mintSize / 2f,
      center = Offset(mintLeft + mintSize / 2f, mintTop + mintSize / 2f),
    )

    // Bottom-left blue dot: left 18.39%, right 79.03%, top 71.94%, bottom 25.48% (#245FF2)
    val dotLeft = w * 0.1839f
    val dotTop = h * 0.7194f
    val dotSize = w * (1f - 0.1839f - 0.7903f)
    drawCircle(
      color = OnboardingBrandBlue,
      radius = dotSize / 2f,
      center = Offset(dotLeft + dotSize / 2f, dotTop + dotSize / 2f),
    )

    // 3. Time-log-card (rotated -6deg around its center)
    val cardPivot = Offset(w * 0.4567f, h * 0.4958f)
    withTransform({
      rotate(degrees = -6f, pivot = cardPivot)
    }) {
      // Drop shadow: left 24.26%, right 29.29%, top 23.28%, bottom 20.59% (#DCE4F4)
      val shadowLeft = w * 0.2426f
      val shadowTop = h * 0.2328f
      val shadowW = w * (1f - 0.2426f - 0.2929f)
      val shadowH = h * (1f - 0.2328f - 0.2059f)
      drawRoundRect(
        color = IllusShadowMonitor,
        topLeft = Offset(shadowLeft, shadowTop),
        size = Size(shadowW, shadowH),
        cornerRadius = cardCorner,
      )

      // Main card body: left 22.45%, right 31.1%, top 21.52%, bottom 22.35% (#FFFFFF, border 1.5px #14284C)
      val cardLeft = w * 0.2245f
      val cardTop = h * 0.2152f
      val cardW = w * (1f - 0.2245f - 0.3110f)
      val cardH = h * (1f - 0.2152f - 0.2235f)
      val cardRect = Rect(cardLeft, cardTop, cardLeft + cardW, cardTop + cardH)
      val cardPath = Path().apply {
        addRoundRect(RoundRect(cardRect, cardCorner))
      }

      drawPath(path = cardPath, color = PureWhite)

      // Top blue header inside card: top 21.52%, bottom 67.19% (#245FF2)
      val headerH = h * (1f - 0.2152f - 0.6719f)
      clipPath(cardPath) {
        drawRect(
          color = OnboardingBrandBlue,
          topLeft = Offset(cardLeft, cardTop),
          size = Size(cardW, headerH),
        )
        drawLine(
          color = OnboardingStrokeDark,
          start = Offset(cardLeft, cardTop + headerH),
          end = Offset(cardLeft + cardW, cardTop + headerH),
          strokeWidth = 1.5.dp.toPx(),
        )
      }

      // Card outer border
      drawPath(path = cardPath, color = OnboardingStrokeDark, style = stroke15)

      // Progress-rows inside rotated card (3 rows)
      val rowTops = listOf(0.415f, 0.534f, 0.653f)
      val barFillRatios = listOf(0.74f, 0.53f, 0.34f)
      val boxSize = w * 0.0742f
      val boxLeft = cardLeft + w * 0.072f
      val trackLeft = boxLeft + boxSize + w * 0.037f
      val trackW = w * 0.245f
      val trackH = h * 0.029f
      val boxCorner = CornerRadius(6.dp.toPx(), 6.dp.toPx())
      val pillCorner = CornerRadius(trackH / 2f, trackH / 2f)

      rowTops.forEachIndexed { index, rowTopRatio ->
        val rowY = h * rowTopRatio
        // Left square badge (#E9EFFF)
        drawRoundRect(
          color = IllusBackdropMonitor,
          topLeft = Offset(boxLeft, rowY),
          size = Size(boxSize, boxSize),
          cornerRadius = boxCorner,
        )
        // Inner blue dot (#245FF2)
        drawCircle(
          color = OnboardingBrandBlue,
          radius = boxSize * 0.18f,
          center = Offset(boxLeft + boxSize / 2f, rowY + boxSize / 2f),
        )
        // Progress bar track (#E9EFFF)
        val barY = rowY + (boxSize - trackH) / 2f
        drawRoundRect(
          color = IllusBackdropMonitor,
          topLeft = Offset(trackLeft, barY),
          size = Size(trackW, trackH),
          cornerRadius = pillCorner,
        )
        // Progress bar active fill (#245FF2)
        drawRoundRect(
          color = OnboardingBrandBlue,
          topLeft = Offset(trackLeft, barY),
          size = Size(trackW * barFillRatios[index], trackH),
          cornerRadius = pillCorner,
        )
      }
    }

    // 4. Clock badge (bottom-right overlapping circle)
    // Shadow circle: left 60.32%, right 16.45%, top 59.68%, bottom 17.1% (#DCE4F4)
    val clockDiameter = w * (1f - 0.5935f - 0.1742f)
    val clockRadius = clockDiameter / 2f
    val shadowCenter = Offset(
      x = w * 0.6032f + clockRadius,
      y = h * 0.5968f + clockRadius,
    )
    drawCircle(
      color = IllusShadowMonitor,
      radius = clockRadius,
      center = shadowCenter,
    )

    // Main blue clock circle: left 59.35%, right 17.42%, top 58.39%, bottom 18.39% (#245FF2)
    val clockCenter = Offset(
      x = w * 0.5935f + clockRadius,
      y = h * 0.5839f + clockRadius,
    )
    drawCircle(
      color = OnboardingBrandBlue,
      radius = clockRadius,
      center = clockCenter,
    )

    // White inner clock face: left 61.94%, right 20%, top 60.97%, bottom 20.97% (#FFFFFF)
    val faceRadius = w * (1f - 0.6194f - 0.20f) / 2f
    drawCircle(
      color = PureWhite,
      radius = faceRadius,
      center = clockCenter,
    )

    // Inner dark ring border: left 63.23%, right 21.29%, top 62.26%, bottom 22.26% (1.5px #14284C)
    val ringRadius = w * (1f - 0.6323f - 0.2129f) / 2f
    drawCircle(
      color = OnboardingStrokeDark,
      radius = ringRadius,
      center = clockCenter,
      style = stroke15,
    )

    // Clock hour hand (up-left, 3.5px #14284C)
    drawLine(
      color = OnboardingStrokeDark,
      start = clockCenter,
      end = Offset(clockCenter.x - ringRadius * 0.34f, clockCenter.y - ringRadius * 0.32f),
      strokeWidth = 3.5.dp.toPx(),
      cap = StrokeCap.Round,
    )

    // Clock minute hand (up-right, 3.5px #245FF2)
    drawLine(
      color = OnboardingBrandBlue,
      start = clockCenter,
      end = Offset(clockCenter.x + ringRadius * 0.44f, clockCenter.y - ringRadius * 0.52f),
      strokeWidth = 3.5.dp.toPx(),
      cap = StrokeCap.Round,
    )

    // Clock center dot (#245FF2)
    drawCircle(
      color = OnboardingBrandBlue,
      radius = 3.2.dp.toPx(),
      center = clockCenter,
    )
  }
}

/**
 * Attendance verification illustration (310dp x 310dp) for 03 / Verified attendance
 * Replicates all Figma vector layers, colors, and -6deg rotated attendance calendar card + verification badge.
 */
@Composable
fun AttendanceVerificationIllustration(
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
    val stroke15 = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val cardCorner = CornerRadius(12.dp.toPx(), 12.dp.toPx())

    // 1. Backdrop circle: left 12.9%, right 14.19%, top 12.9%, bottom 14.19% (#EAF0FF)
    val backdropRadius = w * (1f - 0.129f - 0.1419f) / 2f
    val backdropCenter = Offset(w * 0.129f + backdropRadius, h * 0.129f + backdropRadius)
    drawCircle(
      color = IllusBackdropAttendance,
      radius = backdropRadius,
      center = backdropCenter,
    )

    // 2. Accents
    // Top-right mint circle: left 74.19%, right 16.13%, top 20.97%, bottom 69.35% (#B6EAD8)
    val mintLeft = w * 0.7419f
    val mintTop = h * 0.2097f
    val mintSize = w * (1f - 0.7419f - 0.1613f)
    drawCircle(
      color = IllusAccentMintAttendance,
      radius = mintSize / 2f,
      center = Offset(mintLeft + mintSize / 2f, mintTop + mintSize / 2f),
    )

    // Bottom-left blue dot: left 18.39%, right 79.03%, top 71.94%, bottom 25.48% (#245FF2)
    val dotLeft = w * 0.1839f
    val dotTop = h * 0.7194f
    val dotSize = w * (1f - 0.1839f - 0.7903f)
    drawCircle(
      color = OnboardingBrandBlue,
      radius = dotSize / 2f,
      center = Offset(dotLeft + dotSize / 2f, dotTop + dotSize / 2f),
    )

    // 3. Attendance-card (rotated -6deg around its center)
    val cardPivot = Offset(w * 0.4556f, h * 0.4872f)
    withTransform({
      rotate(degrees = -6f, pivot = cardPivot)
    }) {
      // Drop shadow: left 24.01%, right 29.21%, top 22.41%, bottom 20.82% (rgba(16, 38, 80, 0.08))
      val shadowLeft = w * 0.2401f
      val shadowTop = h * 0.2241f
      val shadowW = w * (1f - 0.2401f - 0.2921f)
      val shadowH = h * (1f - 0.2241f - 0.2082f)
      drawRoundRect(
        color = IllusShadowAttendance,
        topLeft = Offset(shadowLeft, shadowTop),
        size = Size(shadowW, shadowH),
        cornerRadius = cardCorner,
      )

      // Main white card: left 22.17%, right 31.06%, top 20.33%, bottom 22.89% (#FFFFFF, border 1.5px #102650)
      val cardLeft = w * 0.2217f
      val cardTop = h * 0.2033f
      val cardW = w * (1f - 0.2217f - 0.3106f)
      val cardH = h * (1f - 0.2033f - 0.2289f)
      val cardRect = Rect(cardLeft, cardTop, cardLeft + cardW, cardTop + cardH)
      val cardPath = Path().apply {
        addRoundRect(RoundRect(cardRect, cardCorner))
      }

      drawPath(path = cardPath, color = PureWhite)

      // Top blue header inside card: top 20.33%, bottom 68.38% (#245FF2)
      val headerH = h * (1f - 0.2033f - 0.6838f)
      clipPath(cardPath) {
        drawRect(
          color = OnboardingBrandBlue,
          topLeft = Offset(cardLeft, cardTop),
          size = Size(cardW, headerH),
        )
        drawLine(
          color = OnboardingBrandDark,
          start = Offset(cardLeft, cardTop + headerH),
          end = Offset(cardLeft + cardW, cardTop + headerH),
          strokeWidth = 1.5.dp.toPx(),
        )
      }

      // Card outer border
      drawPath(path = cardPath, color = OnboardingBrandDark, style = stroke15)

      // Binder-loops (2 vertical pill loops across the top edge of the card)
      val loopW = w * 0.0291f
      val loopH = h * 0.0774f
      val loopCorner = CornerRadius(loopW / 2f, loopW / 2f)
      val loopY = cardTop - loopH * 0.36f
      val leftLoopX = cardLeft + cardW * 0.22f
      val rightLoopX = cardLeft + cardW * 0.78f - loopW

      listOf(leftLoopX, rightLoopX).forEach { loopX ->
        drawRoundRect(
          color = PureWhite,
          topLeft = Offset(loopX, loopY),
          size = Size(loopW, loopH),
          cornerRadius = loopCorner,
        )
        drawRoundRect(
          color = OnboardingBrandDark,
          topLeft = Offset(loopX, loopY),
          size = Size(loopW, loopH),
          cornerRadius = loopCorner,
          style = stroke15,
        )
      }

      // Attendance-grid (3 x 3 rounded squares inside the card)
      val cellSize = w * 0.0838f
      val cellCorner = CornerRadius(6.dp.toPx(), 6.dp.toPx())
      val gridStartX = cardLeft + (cardW - cellSize * 3f) / 2f - w * 0.024f
      val colGap = w * 0.050f
      val rowGap = h * 0.035f
      val gridStartY = cardTop + headerH + h * 0.068f

      for (row in 0..2) {
        for (col in 0..2) {
          val cellX = gridStartX + col * (cellSize + colGap)
          val cellY = gridStartY + row * (cellSize + rowGap)
          drawRoundRect(
            color = IllusBackdropAttendance,
            topLeft = Offset(cellX, cellY),
            size = Size(cellSize, cellSize),
            cornerRadius = cellCorner,
          )
        }
      }

      // Blue verification checkmark / trajectory path across the attendance grid (border: 3px solid #245FF2)
      val checkGridPath = Path().apply {
        moveTo(gridStartX + cellSize * 0.35f, gridStartY + cellSize * 1.65f)
        lineTo(gridStartX + cellSize * 1.45f, gridStartY + cellSize * 2.65f)
        lineTo(gridStartX + cellSize * 3f + colGap * 1.65f, gridStartY + cellSize * 0.35f)
      }
      drawPath(
        path = checkGridPath,
        color = OnboardingBrandBlue,
        style = Stroke(
          width = 3.dp.toPx(),
          cap = StrokeCap.Round,
          join = StrokeJoin.Round,
        ),
      )
    }

    // 4. Verification-badge (bottom-right overlapping circle badge)
    val badgeDiameter = w * (1f - 0.5968f - 0.1774f)
    val badgeRadius = badgeDiameter / 2f

    // Shadow circle: left 60.32%, right 17.1%, top 60.32%, bottom 17.1% (rgba(16, 38, 80, 0.1))
    val shadowCenter = Offset(
      x = w * 0.6032f + badgeRadius,
      y = h * 0.6032f + badgeRadius,
    )
    drawCircle(
      color = IllusBadgeShadowAttendance,
      radius = badgeRadius,
      center = shadowCenter,
    )

    // Blue badge circle: left 59.68%, right 17.74%, top 58.71%, bottom 18.71% (#245FF2)
    val badgeCenter = Offset(
      x = w * 0.5968f + badgeRadius,
      y = h * 0.5871f + badgeRadius,
    )
    drawCircle(
      color = OnboardingBrandBlue,
      radius = badgeRadius,
      center = badgeCenter,
    )

    // Bold white checkmark inside badge: left 66.13%, right 23.87%, top 66.77%, bottom 26.77% (border: 5.5px solid #FFFFFF)
    val checkLeft = w * 0.6613f
    val checkRight = w * (1f - 0.2387f)
    val checkTop = h * 0.6677f
    val checkBottom = h * (1f - 0.2677f)
    val checkPath = Path().apply {
      moveTo(checkLeft, checkTop + (checkBottom - checkTop) * 0.48f)
      lineTo(checkLeft + (checkRight - checkLeft) * 0.36f, checkBottom)
      lineTo(checkRight, checkTop)
    }
    drawPath(
      path = checkPath,
      color = PureWhite,
      style = Stroke(
        width = 5.5.dp.toPx(),
        cap = StrokeCap.Round,
        join = StrokeJoin.Round,
      ),
    )
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun MonitorOjtScreenPreview() {
  MyApplicationTheme {
    MonitorOjtScreen(
      onContinueClick = {},
      onSkipClick = {},
      onBackClick = {},
    )
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun VerifiedAttendanceScreenPreview() {
  MyApplicationTheme {
    VerifiedAttendanceScreen(
      onGetStartedClick = {},
      onSkipClick = {},
      onBackClick = {},
    )
  }
}
