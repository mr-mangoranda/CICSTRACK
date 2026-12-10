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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBodyGray
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.OnboardingBrandDark
import com.example.ui.theme.OnboardingStatusDark
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SignInCheckboxBorder
import com.example.ui.theme.SignInErrorRed
import com.example.ui.theme.SignInHeroTintBottom
import com.example.ui.theme.SignInHeroTintMiddle
import com.example.ui.theme.SignInHeroTintTop
import com.example.ui.theme.SignInInputBg
import com.example.ui.theme.SignInInputBorder
import com.example.ui.theme.SignInInputIcon
import com.example.ui.theme.SignInTileShadow

/**
 * 04 / Sign in Screen
 * Built to match the Figma specification (390x844 reference frame with 246px top hero and 342x736 Screen body at top: 64px).
 * Supports both Student (Student ID + Password) and Site Supervisor (Email + Password) sign-in.
 */
@Composable
fun SignInScreen(
  onSignInClick: (
    identifier: String,
    password: String,
    onResult: (Boolean, String?) -> Unit,
  ) -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  var studentIdOrEmail by rememberSaveable { mutableStateOf("") }
  var password by rememberSaveable { mutableStateOf("") }
  var isPasswordVisible by rememberSaveable { mutableStateOf(false) }
  var rememberMe by rememberSaveable { mutableStateOf(false) }
  var isSupervisorEmailMode by rememberSaveable { mutableStateOf(false) }
  var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
  var showForgotDialog by rememberSaveable { mutableStateOf(false) }
  val showError = errorMessage != null

  val showEmailLabel = isSupervisorEmailMode ||
    studentIdOrEmail.contains("@") ||
    studentIdOrEmail.any { it.isLetter() }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(PureWhite)
      .testTag("sign_in_screen_root")
  ) {
    val vScale = (maxHeight.value / 844f).coerceIn(0.75f, 1.25f)
    val screenBodyTopDp = 64f * vScale
    val heroHeightDp = (246f * vScale).dp

    // 1. MSU campus hero background (width: 390px; height: 246px; left: 0px; top: 0px)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(heroHeightDp)
    ) {
      Image(
        painter = painterResource(id = R.drawable.hero_background),
        contentDescription = stringResource(id = R.string.cd_msu_campus),
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .fillMaxSize()
          .testTag("sign_in_hero_background"),
      )

      // Campus hero / blue tint:
      // linear-gradient(180deg, rgba(9, 36, 92, 0.65) 0%, rgba(23, 79, 210, 0.12) 50%, rgba(23, 79, 210, 0.65) 100%)
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            brush = Brush.verticalGradient(
              0.0f to SignInHeroTintTop,
              0.5f to SignInHeroTintMiddle,
              1.0f to SignInHeroTintBottom,
            )
          )
      )
    }

    // 2. Screen body (width: 342px; height: 736px; left: 24px; top: 64px)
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
        // Brand container (width: 342px; height: 126px; left: 0px; top: 144px)
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(126.dp)
            .offset(y = (screenBodyTopDp + 144f * vScale).dp)
            .testTag("sign_in_brand_section"),
        ) {
          // Brand / floating tile: width: 88px; height: 88px; left: 127px (centered); top: 0px
          // background: #FFFFFF; box-shadow: 0px 6px 20px rgba(9, 36, 92, 0.12); border-radius: 24px
          Box(
            modifier = Modifier
              .align(Alignment.TopCenter)
              .size(88.dp)
              .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = SignInTileShadow,
                spotColor = SignInTileShadow,
              )
              .clip(RoundedCornerShape(24.dp))
              .background(PureWhite)
              .testTag("sign_in_floating_tile"),
            contentAlignment = Alignment.Center,
          ) {
            // cap icon: width: 56px; height: 56px; border: 3.15px solid #245FF2
            SignInCapIcon(
              contentDescription = stringResource(id = R.string.cd_cap_icon),
              modifier = Modifier.size(56.dp),
            )
          }

          // CICSTrack: width: 342px; height: 36px; left: 0px; top: 100px
          // font-weight: 600; font-size: 28px; line-height: 36px; letter-spacing: -0.7px; color: #102650
          Text(
            text = stringResource(id = R.string.welcome_brand_title),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 28.sp,
              lineHeight = 36.sp,
              letterSpacing = (-0.7).sp,
            ),
            color = OnboardingBrandDark,
            textAlign = TextAlign.Center,
            modifier = Modifier
              .fillMaxWidth()
              .offset(y = 100.dp)
              .testTag("sign_in_brand_title"),
          )
        }

        // Welcome back. (width: 342px; height: 34px; left: 0px; top: 298px)
        // font-weight: 600; font-size: 26px; line-height: 34px; letter-spacing: -1px; color: #102650
        Text(
          text = stringResource(id = R.string.sign_in_welcome_back),
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 26.sp,
            lineHeight = 34.sp,
            letterSpacing = (-1).sp,
          ),
          color = OnboardingBrandDark,
          textAlign = TextAlign.Center,
          modifier = Modifier
            .fillMaxWidth()
            .offset(y = (screenBodyTopDp + 298f * vScale).dp)
            .testTag("sign_in_welcome_back_text"),
        )

        // Sign in to continue your OJT journey. (width: 342px; height: 20px; left: 0px; top: 342px)
        // font-weight: 400; font-size: 14px; line-height: 20px; color: #5D6D87
        Text(
          text = stringResource(id = R.string.sign_in_subtitle),
          style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
          ),
          color = OnboardingBodyGray,
          textAlign = TextAlign.Center,
          modifier = Modifier
            .fillMaxWidth()
            .offset(y = (screenBodyTopDp + 342f * vScale).dp)
            .testTag("sign_in_subtitle_text"),
        )

        // Student ID / Email section (width: 342px; height: 84px; left: 0px; top: 388px; gap: 8px)
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .offset(y = (screenBodyTopDp + 388f * vScale).dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(
                id = if (showEmailLabel) R.string.sign_in_email_label else R.string.sign_in_student_id_label
              ),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 20.sp,
              ),
              color = OnboardingBrandDark,
              modifier = Modifier.testTag("sign_in_identifier_label"),
            )

            Text(
              text = stringResource(
                id = if (showEmailLabel) R.string.sign_in_switch_to_student else R.string.sign_in_switch_to_supervisor
              ),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
              ),
              color = OnboardingBrandBlue,
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .clickable {
                  isSupervisorEmailMode = !showEmailLabel
                  errorMessage = null
                }
                .padding(horizontal = 2.dp, vertical = 2.dp)
                .testTag("sign_in_role_mode_toggle"),
            )
          }

          // Student ID / Email input: width: 342px; height: 56px; padding: 14px 16px; gap: 12px
          // background: #F7F9FD; border: 1px solid #D7E1F0; border-radius: 12px
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(56.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(SignInInputBg)
              .border(
                width = 1.dp,
                color = if (showError) SignInErrorRed else SignInInputBorder,
                shape = RoundedCornerShape(12.dp),
              )
              .padding(horizontal = 16.dp, vertical = 14.dp)
              .testTag("student_id_input"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            MailVectorIcon(
              contentDescription = stringResource(id = R.string.cd_mail_icon),
              modifier = Modifier.size(20.dp),
            )

            Spacer(modifier = Modifier.width(12.dp))

            BasicTextField(
              value = studentIdOrEmail,
              onValueChange = {
                studentIdOrEmail = it
                errorMessage = null
              },
              singleLine = true,
              textStyle = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = OnboardingBrandDark,
              ),
              cursorBrush = SolidColor(OnboardingBrandBlue),
              modifier = Modifier
                .weight(1f)
                .testTag("student_id_text_field"),
              decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                  if (studentIdOrEmail.isEmpty()) {
                    Text(
                      text = stringResource(
                        id = if (showEmailLabel) R.string.sign_in_email_placeholder else R.string.sign_in_student_id_placeholder
                      ),
                      style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = OnboardingBodyGray,
                      ),
                    )
                  }
                  innerTextField()
                }
              },
            )
          }
        }

        // Password section (width: 342px; height: 84px; left: 0px; top: 488px; gap: 8px)
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .offset(y = (screenBodyTopDp + 488f * vScale).dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = stringResource(id = R.string.sign_in_password_label),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 14.sp,
              lineHeight = 20.sp,
            ),
            color = OnboardingBrandDark,
          )

          // Password input: width: 342px; height: 56px; padding: 14px 16px; gap: 12px
          // background: #F7F9FD; border: 1px solid #D7E1F0; border-radius: 12px
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(56.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(SignInInputBg)
              .border(
                width = 1.dp,
                color = if (showError) SignInErrorRed else SignInInputBorder,
                shape = RoundedCornerShape(12.dp),
              )
              .padding(horizontal = 16.dp, vertical = 14.dp)
              .testTag("password_input"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            LockVectorIcon(
              contentDescription = stringResource(id = R.string.cd_lock_icon),
              modifier = Modifier.size(20.dp),
            )

            Spacer(modifier = Modifier.width(12.dp))

            BasicTextField(
              value = password,
              onValueChange = {
                password = it
                errorMessage = null
              },
              singleLine = true,
              visualTransformation = if (isPasswordVisible) {
                VisualTransformation.None
              } else {
                PasswordVisualTransformation()
              },
              textStyle = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = OnboardingBrandDark,
              ),
              cursorBrush = SolidColor(OnboardingBrandBlue),
              modifier = Modifier
                .weight(1f)
                .testTag("password_text_field"),
              decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                  if (password.isEmpty()) {
                    Text(
                      text = stringResource(id = R.string.sign_in_password_placeholder),
                      style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = OnboardingBodyGray,
                      ),
                    )
                  }
                  innerTextField()
                }
              },
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Show password button: font-weight: 500; font-size: 12px; line-height: 20px; color: #245FF2
            Text(
              text = stringResource(
                id = if (isPasswordVisible) R.string.sign_in_hide_password else R.string.sign_in_show_password
              ),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 20.sp,
              ),
              color = OnboardingBrandBlue,
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .clickable { isPasswordVisible = !isPasswordVisible }
                .padding(horizontal = 2.dp)
                .testTag("show_password_toggle"),
            )
          }
        }

        // Sign-in options (width: 342px; height: 44px; left: 0px; top: 580px)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .offset(y = (screenBodyTopDp + 580f * vScale).dp)
            .testTag("sign_in_options_row"),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier
              .clip(RoundedCornerShape(4.dp))
              .clickable { rememberMe = !rememberMe }
              .padding(vertical = 4.dp)
              .testTag("remember_me_checkbox"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            // Remember me / unchecked: width: 18px; height: 18px; background: #FFFFFF; border: 1px solid #B7C6DC; border-radius: 4px
            Box(
              modifier = Modifier
                .size(18.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (rememberMe) OnboardingBrandBlue else PureWhite)
                .border(
                  width = 1.dp,
                  color = if (rememberMe) OnboardingBrandBlue else SignInCheckboxBorder,
                  shape = RoundedCornerShape(4.dp),
                ),
            )

            Spacer(modifier = Modifier.width(10.dp))

            // Remember me: font-weight: 500; font-size: 12px; line-height: 16px; color: #5D6D87
            Text(
              text = stringResource(id = R.string.sign_in_remember_me),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
              ),
              color = OnboardingBodyGray,
            )
          }

          Spacer(modifier = Modifier.weight(1f))

          // Forgot password?: font-weight: 500; font-size: 12px; line-height: 16px; text-align: right; color: #245FF2
          Text(
            text = stringResource(id = R.string.sign_in_forgot_password),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 12.sp,
              lineHeight = 16.sp,
              textAlign = TextAlign.Right,
            ),
            color = OnboardingBrandBlue,
            modifier = Modifier
              .clip(RoundedCornerShape(4.dp))
              .clickable { showForgotDialog = true }
              .padding(vertical = 4.dp)
              .testTag("forgot_password_button"),
          )
        }

        // Sign in  → button (width: 342px; height: 56px; left: 0px; top: 636px)
        // background: #245FF2; box-shadow: 0px 4px 12px rgba(36, 95, 242, 0.16); border-radius: 12px
        Button(
          onClick = {
            onSignInClick(studentIdOrEmail, password) { success, message ->
              errorMessage = if (success) null else (message ?: "Invalid credentials.")
            }
          },
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = OnboardingBrandBlue,
            contentColor = PureWhite,
          ),
          contentPadding = PaddingValues(16.dp),
          elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 2.dp,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .offset(y = (screenBodyTopDp + 636f * vScale).dp)
            .shadow(
              elevation = 8.dp,
              shape = RoundedCornerShape(12.dp),
              ambientColor = OnboardingBrandBlue,
              spotColor = OnboardingBrandBlue,
            )
            .testTag("sign_in_submit_button"),
        ) {
          Text(
            text = stringResource(id = R.string.sign_in_cta),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 16.sp,
              lineHeight = 20.sp,
              textAlign = TextAlign.Center,
            ),
            color = PureWhite,
            modifier = Modifier.fillMaxWidth(),
          )
        }

        // Validation error or footer help (top: 702px / 714px)
        if (showError) {
          Text(
            text = errorMessage ?: stringResource(id = R.string.sign_in_error_invalid_credentials),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 11.sp,
              lineHeight = 16.sp,
              textAlign = TextAlign.Center,
            ),
            color = SignInErrorRed,
            modifier = Modifier
              .align(Alignment.TopCenter)
              .offset(y = (screenBodyTopDp + 700f * vScale).dp)
              .fillMaxWidth()
              .testTag("sign_in_error_text"),
          )
        } else {
          // Need access? Contact your OJT coordinator. (width: 318px; height: 32px; left: 12px; top: 714px)
          // font-weight: 500; font-size: 12px; line-height: 18px; text-align: center; color: #5D6D87
          Text(
            text = stringResource(id = R.string.sign_in_footer_help),
            style = TextStyle(
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 12.sp,
              lineHeight = 18.sp,
              textAlign = TextAlign.Center,
            ),
            color = OnboardingBodyGray,
            modifier = Modifier
              .align(Alignment.TopCenter)
              .offset(y = (screenBodyTopDp + 714f * vScale).dp)
              .width(318.dp)
              .testTag("sign_in_footer_text"),
          )
        }
      }
    }

    if (showForgotDialog) {
      ForgotPasswordInfoDialog(onDismiss = { showForgotDialog = false })
    }
  }
}


/**
 * 56dp graduation cap vector icon inside the 88dp floating tile (border: 3.15dp solid #245FF2).
 */
@Composable
private fun SignInCapIcon(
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
    val strokeWidthPx = 3.15.dp.toPx()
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
 * 20dp mail icon matching Figma vectors:
 * - Outer rect: left 12.5%, right 12.5%, top 20.83%, bottom 20.83% (1.8dp #61718C)
 * - Flap V: left 12.5%, right 12.5%, top 25%, bottom 45.83% (1.8dp #61718C)
 */
@Composable
private fun MailVectorIcon(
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

    val left = w * 0.125f
    val right = w * 0.875f
    val top = h * 0.2083f
    val bottom = h * 0.7917f

    drawRoundRect(
      color = SignInInputIcon,
      topLeft = Offset(left, top),
      size = Size(right - left, bottom - top),
      cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
      style = stroke,
    )

    val flapPath = Path().apply {
      moveTo(left, h * 0.25f)
      lineTo(w * 0.50f, h * 0.5417f)
      lineTo(right, h * 0.25f)
    }
    drawPath(
      path = flapPath,
      color = SignInInputIcon,
      style = stroke,
    )
  }
}

/**
 * 20dp lock icon matching Figma vectors:
 * - Body: left 20.83%, right 20.83%, top 41.67%, bottom 12.5% (1.8dp #61718C)
 * - Shackle: left 33.33%, right 33.33%, top 12.5%, bottom 58.33% (1.8dp #61718C)
 */
@Composable
private fun LockVectorIcon(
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

    // Body rounded rectangle
    val bodyLeft = w * 0.2083f
    val bodyRight = w * 0.7917f
    val bodyTop = h * 0.4167f
    val bodyBottom = h * 0.875f

    drawRoundRect(
      color = SignInInputIcon,
      topLeft = Offset(bodyLeft, bodyTop),
      size = Size(bodyRight - bodyLeft, bodyBottom - bodyTop),
      cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
      style = stroke,
    )

    // Shackle arch
    val shackleLeft = w * 0.3333f
    val shackleRight = w * 0.6667f
    val shackleTop = h * 0.125f
    val shackleBottom = h * 0.4167f
    val shackleWidth = shackleRight - shackleLeft

    val shacklePath = Path().apply {
      moveTo(shackleLeft, shackleBottom)
      lineTo(shackleLeft, shackleTop + shackleWidth / 2f)
      arcTo(
        rect = Rect(
          left = shackleLeft,
          top = shackleTop,
          right = shackleRight,
          bottom = shackleTop + shackleWidth,
        ),
        startAngleDegrees = 180f,
        sweepAngleDegrees = 180f,
        forceMoveTo = false,
      )
      lineTo(shackleRight, shackleBottom)
    }
    drawPath(
      path = shacklePath,
      color = SignInInputIcon,
      style = stroke,
    )
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SignInScreenPreview() {
  MyApplicationTheme {
    SignInScreen(
      onSignInClick = { _, _, onResult -> onResult(true, null) },
      onBackClick = {},
    )
  }
}

