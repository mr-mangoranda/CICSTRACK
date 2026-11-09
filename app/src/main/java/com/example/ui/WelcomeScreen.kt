package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CampusAtmosphereBottom
import com.example.ui.theme.CampusAtmosphereMiddle
import com.example.ui.theme.CampusAtmosphereTop
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PillTranslucentWhite
import com.example.ui.theme.PrimaryRoyalBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SealGoldBorder
import com.example.ui.theme.SoftIceBlue
import com.example.ui.theme.WelcomeGradientBottom
import com.example.ui.theme.WelcomeGradientTop

/**
 * 01 / Welcome Screen
 * Built to match the Figma specification (390x844 reference frame with 342x756 Screen body).
 */
@Composable
fun WelcomeScreen(
  onGetStartedClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(
        brush = Brush.verticalGradient(
          colors = listOf(WelcomeGradientTop, WelcomeGradientBottom)
        )
      )
      .testTag("welcome_screen_root")
  ) {
    // Scale vertical offsets proportionally against the 844dp reference height so all elements
    // preserve exact Figma coordinates on a 390x844 screen and never clip on shorter/taller screens.
    val vScale = (maxHeight.value / 844f).coerceIn(0.75f, 1.25f)
    val screenBodyTopDp = 48f * vScale

    // 1. MSU campus background image (top: 448px inside Screen body -> 496px from root top; height: 348px)
    val campusTopDp = (48f + 448f) * vScale
    val campusHeightDp = maxHeight - campusTopDp.dp

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(campusHeightDp)
        .offset(y = campusTopDp.dp)
    ) {
      Image(
        painter = painterResource(id = R.drawable.hero_background),
        contentDescription = stringResource(id = R.string.cd_msu_campus),
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .fillMaxSize()
          .testTag("msu_campus_background"),
      )

      // Campus / blue atmosphere overlay:
      // linear-gradient(180deg, #1852D0 0%, rgba(19, 77, 198, 0.64) 40%, rgba(5, 31, 99, 0.97) 100%)
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            brush = Brush.verticalGradient(
              0.0f to CampusAtmosphereTop,
              0.4f to CampusAtmosphereMiddle,
              1.0f to CampusAtmosphereBottom,
            )
          )
      )
    }

    // 2. Screen body (width: 342px on 390px screen, left: 24px, top: 48px, height: 756px)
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
        // MSU / institutional seal
        // width: 100px; height: 100px; left: 123px (centered + 2dp); top: 30px; border: 1.5px solid #FFE6A3
        Image(
          painter = painterResource(id = R.drawable.cics_seal),
          contentDescription = stringResource(id = R.string.cd_msu_seal),
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .align(Alignment.TopCenter)
            .offset(x = 2.dp, y = (screenBodyTopDp + 30f * vScale).dp)
            .size(100.dp)
            .clip(CircleShape)
            .border(width = 1.5.dp, color = SealGoldBorder, shape = CircleShape)
            .testTag("msu_institutional_seal"),
        )

        // CICSTrack identity container
        // width: 342px; height: 178px; left: 0px; top: 152px
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(178.dp)
            .offset(y = (screenBodyTopDp + 152f * vScale).dp)
            .testTag("cicstrack_identity_section"),
        ) {
          // cap icon: width: 103.7px; height: 103.7px; left: 119.15px (centered); top: 0px
          GraduationCapIcon(
            contentDescription = stringResource(id = R.string.cd_cap_icon),
            modifier = Modifier
              .align(Alignment.TopCenter)
              .size(103.7.dp)
              .testTag("cap_icon"),
          )

          // CICSTrack title: width: 342px; height: 48px; left: 0px; top: 112px
          Text(
            text = stringResource(id = R.string.welcome_brand_title),
            style = MaterialTheme.typography.displayLarge,
            color = PureWhite,
            textAlign = TextAlign.Center,
            modifier = Modifier
              .fillMaxWidth()
              .offset(y = 112.dp)
              .testTag("cicstrack_title"),
          )
        }

        // YOUR OJT COMPANION pill badge
        // width: 200px; height: 28px; left: 71px (centered); top: 336px
        // padding: 6px 12px; gap: 10px; background: rgba(255, 255, 255, 0.13); border-radius: 999px
        Row(
          modifier = Modifier
            .align(Alignment.TopCenter)
            .offset(y = (screenBodyTopDp + 336f * vScale).dp)
            .width(200.dp)
            .height(28.dp)
            .clip(CircleShape)
            .background(PillTranslucentWhite)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("ojt_companion_badge"),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(id = R.string.welcome_badge_ojt),
            style = MaterialTheme.typography.labelSmall,
            color = PureWhite,
            textAlign = TextAlign.Center,
            maxLines = 1,
          )
        }

        // Track. Verify. Grow.
        // width: 342px; height: 42px; left: 0px; top: 386px
        // font-weight: 600; font-size: 29px; line-height: 38px; letter-spacing: -1.6px; color: #FFFFFF
        Text(
          text = stringResource(id = R.string.welcome_headline),
          style = MaterialTheme.typography.headlineMedium,
          color = PureWhite,
          textAlign = TextAlign.Center,
          maxLines = 1,
          modifier = Modifier
            .fillMaxWidth()
            .offset(y = (screenBodyTopDp + 386f * vScale).dp)
            .testTag("welcome_headline_text"),
        )

        // A clearer path from your first day of training...
        // width: 308px; height: 60px; left: 17px (centered); top: 438px
        // font-weight: 400; font-size: 14px; line-height: 22px; text-align: center; color: #D9E8FF
        Text(
          text = stringResource(id = R.string.welcome_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = SoftIceBlue,
          textAlign = TextAlign.Center,
          modifier = Modifier
            .align(Alignment.TopCenter)
            .offset(y = (screenBodyTopDp + 438f * vScale).dp)
            .width(308.dp)
            .height(60.dp)
            .testTag("welcome_subtitle_text"),
        )

        // Get started  →
        // width: 342px; height: 56px; left: 0px; top: 660px
        // padding: 16px; gap: 8px; background: #FFFFFF; border-radius: 12px
        Button(
          onClick = onGetStartedClick,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = PureWhite,
            contentColor = PrimaryRoyalBlue,
          ),
          contentPadding = PaddingValues(16.dp),
          elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 2.dp,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .offset(y = (screenBodyTopDp + 660f * vScale).dp)
            .testTag("get_started_button"),
        ) {
          Text(
            text = stringResource(id = R.string.welcome_cta_get_started),
            style = MaterialTheme.typography.titleMedium,
            color = PrimaryRoyalBlue,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
          )
        }

        // MSU · Main Campus · CICS
        // width: 342px; height: 16px; left: 0px; top: 732px
        // font-weight: 500; font-size: 12px; line-height: 16px; text-align: center; color: #D9E8FF
        Text(
          text = stringResource(id = R.string.welcome_footer_institution),
          style = MaterialTheme.typography.labelMedium,
          color = SoftIceBlue,
          textAlign = TextAlign.Center,
          modifier = Modifier
            .fillMaxWidth()
            .offset(y = (screenBodyTopDp + 732f * vScale).dp)
            .testTag("welcome_footer_text"),
        )
      }
    }
  }
}

/**
 * Custom Graduation Cap Vector Icon matching the Figma specification:
 * - Outer container: 103.7dp x 103.7dp
 * - Vector inset bounds: left: 8.33%, right: 8.33%, top: 12.5%, bottom: 19.79%
 * - Stroke: 5.49dp solid #FFFFFF
 */
@Composable
fun GraduationCapIcon(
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
    val strokeWidthPx = 5.49.dp.toPx()
    val stroke = Stroke(
      width = strokeWidthPx,
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
    )

    // Mortarboard top diamond:
    // left = 8.33% (2/24), right = 91.67% (22/24), top = 12.5% (3/24), midY = 37.5% (9/24), bottom = 62.5% (15/24)
    val diamondPath = Path().apply {
      moveTo(w * 0.50f, h * 0.125f)     // Top vertex (12, 3)
      lineTo(w * 0.9167f, h * 0.375f)   // Right vertex (22, 9)
      lineTo(w * 0.50f, h * 0.625f)     // Bottom vertex (12, 15)
      lineTo(w * 0.0833f, h * 0.375f)   // Left vertex (2, 9)
      close()
    }
    drawPath(
      path = diamondPath,
      color = PureWhite,
      style = stroke,
    )

    // Tassel drop on right vertex: from (22/24, 9/24) down to (22/24, 16/24)
    drawLine(
      color = PureWhite,
      start = Offset(w * 0.9167f, h * 0.375f),
      end = Offset(w * 0.9167f, h * 0.6667f),
      strokeWidth = strokeWidthPx,
      cap = StrokeCap.Round,
    )

    // Cap skull base: from (6/24, 11.5/24) down to (6/24, 16.5/24), curving through (12/24, 19.25/24 -> 80.21% = 1 - 19.79%) to (18/24, 16.5/24)
    val basePath = Path().apply {
      moveTo(w * 0.25f, h * 0.479f)
      lineTo(w * 0.25f, h * 0.6875f)
      quadraticTo(
        w * 0.50f,
        h * 0.855f,
        w * 0.75f,
        h * 0.6875f,
      )
      lineTo(w * 0.75f, h * 0.479f)
    }
    drawPath(
      path = basePath,
      color = PureWhite,
      style = stroke,
    )
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun WelcomeScreenPreview() {
  MyApplicationTheme {
    WelcomeScreen(onGetStartedClick = {})
  }
}
