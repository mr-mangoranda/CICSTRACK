package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.ui.theme.OnboardingBadgeBg
import com.example.ui.theme.OnboardingBadgeText
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite

/**
 * Empty / In-Progress screen shown when clicking any unfinished screen or feature.
 */
@Composable
fun EmptyStateScreen(
  featureName: String = "",
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .padding(horizontal = 24.dp)
      .testTag("empty_state_screen_root"),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 342.dp),
      shape = RoundedCornerShape(24.dp),
      color = PureWhite,
      shadowElevation = 2.dp,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Box(
          modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(DashboardSoftBlueSurface),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Outlined.HourglassEmpty,
            contentDescription = stringResource(id = R.string.empty_screen_title),
            tint = OnboardingBrandBlue,
            modifier = Modifier.size(34.dp),
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(OnboardingBadgeBg)
            .padding(horizontal = 12.dp, vertical = 6.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(id = R.string.empty_screen_badge),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 11.sp,
              lineHeight = 16.sp,
              letterSpacing = 1.sp,
            ),
            color = OnboardingBadgeText,
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = if (featureName.isNotBlank()) {
            featureName
          } else {
            stringResource(id = R.string.empty_screen_title)
          },
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            lineHeight = 32.sp,
            textAlign = TextAlign.Center,
          ),
          color = DashboardTextPrimary,
          modifier = Modifier.testTag("empty_state_title"),
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = stringResource(id = R.string.empty_screen_subtitle),
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center,
          ),
          color = DashboardTextSecondary,
          modifier = Modifier.testTag("empty_state_subtitle"),
        )

        Spacer(modifier = Modifier.height(28.dp))

        Button(
          onClick = onBackClick,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = OnboardingBrandBlue,
            contentColor = PureWhite,
          ),
          contentPadding = PaddingValues(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("back_to_previous_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(8.dp))
          Text(
            text = stringResource(id = R.string.empty_screen_back_to_welcome),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 15.sp,
              lineHeight = 20.sp,
            ),
            color = PureWhite,
          )
        }
      }
    }
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun EmptyStateScreenPreview() {
  MyApplicationTheme {
    EmptyStateScreen(
      featureName = "Attendance",
      onBackClick = {},
    )
  }
}
