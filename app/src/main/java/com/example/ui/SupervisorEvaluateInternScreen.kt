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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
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
import com.example.data.EvaluationSaveResult
import com.example.data.InternEvaluationItem
import com.example.data.SupervisorInternItem
import com.example.ui.theme.AttendancePendingBadgeBg
import com.example.ui.theme.AttendancePendingBadgeText
import com.example.ui.theme.DashboardBg
import com.example.ui.theme.DashboardCheckInGreen
import com.example.ui.theme.DashboardProgressCardBg
import com.example.ui.theme.DashboardProgressLabel
import com.example.ui.theme.DashboardSoftBlueSurface
import com.example.ui.theme.DashboardTextPrimary
import com.example.ui.theme.DashboardTextSecondary
import com.example.ui.theme.EvalStarGold
import com.example.ui.theme.EvalStarInactive
import com.example.ui.theme.HistoryPresentBadgeBg
import com.example.ui.theme.HistoryPresentBadgeText
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnboardingBrandBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SignInErrorRed
import com.example.ui.theme.SignInInputBg
import com.example.ui.theme.SignInInputBorder
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

private enum class CompetencyPickerTarget {
  Communication,
  Technical,
  Professionalism,
}

/**
 * SS 08 / Evaluate intern Screen (Site Supervisor)
 * Interactive Room-backed intern evaluation form supporting Draft saving, post-submission editing,
 * 1-5 star rating, competency tier pickers, written feedback, and automatic student notification.
 */
@Composable
fun SupervisorEvaluateInternScreen(
  intern: SupervisorInternItem?,
  establishmentName: String = "Tech Solutions Inc.",
  onSaveEvaluation: (
    studentUserId: Long,
    overallRating: Int,
    communicationRating: String,
    technicalRating: String,
    professionalismRating: String,
    feedback: String,
    isDraft: Boolean,
    onResult: (EvaluationSaveResult) -> Unit,
  ) -> Unit = { _, _, _, _, _, _, _, _ -> },
  onBackClick: () -> Unit,
  onNavigateToHome: () -> Unit,
  onNavigateToAttendanceQueue: () -> Unit,
  onNavigateToReports: () -> Unit,
  onNavigateToProfile: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackClick)

  val scrollState = rememberScrollState()
  val internKey = intern?.userId ?: -1L
  val existingEval = intern?.evaluation

  var overallRating by rememberSaveable(internKey) {
    mutableIntStateOf(
      existingEval?.overallRating
        ?: intern?.effectiveEvaluationScore?.toInt()?.takeIf { it in 1..5 }
        ?: 4
    )
  }
  var communicationRating by rememberSaveable(internKey) {
    mutableStateOf(existingEval?.communicationRating ?: "Strong")
  }
  var technicalRating by rememberSaveable(internKey) {
    mutableStateOf(existingEval?.technicalRating ?: "Proficient")
  }
  var professionalismRating by rememberSaveable(internKey) {
    mutableStateOf(existingEval?.professionalismRating ?: "Consistent")
  }
  var feedbackText by rememberSaveable(internKey) {
    mutableStateOf(existingEval?.feedback.orEmpty())
  }
  var activePicker by rememberSaveable { mutableStateOf<CompetencyPickerTarget?>(null) }
  var isSaving by rememberSaveable(internKey) { mutableStateOf(false) }
  var statusMessage by rememberSaveable(internKey) { mutableStateOf<String?>(null) }
  var errorMessage by rememberSaveable(internKey) { mutableStateOf<String?>(null) }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(DashboardBg)
      .testTag("supervisor_evaluate_intern_root")
  ) {
    val isCompactDevice = maxHeight < 780.dp || maxWidth < 360.dp
    val horizontalPad = if (maxWidth < 360.dp) 16.dp else 24.dp
    val topPad = if (isCompactDevice) 16.dp else 20.dp
    val sectionGapDp = if (isCompactDevice) 12.dp else 14.dp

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
              .testTag("ss_evaluate_header"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onBackClick)
                .testTag("ss_evaluate_back_button"),
              contentAlignment = Alignment.CenterStart,
            ) {
              EvaluateBackChevronIcon(
                contentDescription = stringResource(id = R.string.cd_back_button),
                modifier = Modifier.size(22.dp),
              )
            }

            Text(
              text = stringResource(id = R.string.ss_evaluate_page_title),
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

          if (intern == null) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(20.dp)
                .testTag("ss_evaluate_missing_card"),
              verticalArrangement = Arrangement.spacedBy(12.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = stringResource(id = R.string.ss_evaluate_missing_intern),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 14.sp,
                  textAlign = TextAlign.Center,
                ),
                color = DashboardTextSecondary,
              )
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(DashboardSoftBlueSurface)
                  .clickable(onClick = onBackClick),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(id = R.string.ss_interns_page_title),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                  ),
                  color = OnboardingBrandBlue,
                )
              }
            }
          } else {
            val isSubmitted = intern.isEvaluated

            // 1. Evaluation subject card
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(18.dp)
                .testTag("ss_evaluate_subject_card"),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = intern.fullName,
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    lineHeight = 27.sp,
                  ),
                  color = DashboardTextPrimary,
                  modifier = Modifier.weight(1f),
                )

                val badgeBg = when {
                  isSubmitted -> HistoryPresentBadgeBg
                  intern.hasDraftEvaluation -> DashboardSoftBlueSurface
                  else -> AttendancePendingBadgeBg
                }
                val badgeText = when {
                  isSubmitted -> HistoryPresentBadgeText
                  intern.hasDraftEvaluation -> OnboardingBrandBlue
                  else -> AttendancePendingBadgeText
                }
                val badgeLabel = when {
                  isSubmitted -> stringResource(id = R.string.ss_intern_details_eval_submitted_badge)
                  intern.hasDraftEvaluation -> stringResource(id = R.string.ss_intern_details_eval_draft_badge)
                  else -> "New"
                }
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(badgeBg)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                  Text(
                    text = badgeLabel,
                    style = TextStyle(
                      fontFamily = InterFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 10.sp,
                    ),
                    color = badgeText,
                  )
                }
              }

              Text(
                text = "$establishmentName · ${intern.trainingPeriod}",
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = DashboardTextSecondary,
                modifier = Modifier.fillMaxWidth(),
              )
            }

            // 2. Interactive Performance rating card (1-5 stars)
            val descriptor = InternEvaluationItem.ratingDescriptor(overallRating)
            val scoreLabel = String.format(Locale.US, "%.1f / 5   ·   %s", overallRating.toFloat(), descriptor)
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(DashboardProgressCardBg)
                .padding(18.dp)
                .testTag("ss_evaluate_performance_card"),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = stringResource(id = R.string.ss_evaluate_overall_label),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 10.sp,
                  lineHeight = 14.sp,
                ),
                color = DashboardProgressLabel,
                modifier = Modifier.fillMaxWidth(),
              )

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("ss_evaluate_rating_stars"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                for (index in 1..5) {
                  val isSelected = index <= overallRating
                  Box(
                    modifier = Modifier
                      .size(48.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .clickable(enabled = !isSaving) {
                        overallRating = index
                        statusMessage = null
                        errorMessage = null
                      }
                      .semantics { contentDescription = "Rate $index out of 5 stars" }
                      .testTag("ss_evaluate_star_$index"),
                    contentAlignment = Alignment.Center,
                  ) {
                    EvaluationStarIcon(
                      color = if (isSelected) EvalStarGold else EvalStarInactive,
                      filled = isSelected,
                      modifier = Modifier.size(30.dp),
                    )
                  }
                }
              }

              Text(
                text = scoreLabel,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 14.sp,
                  lineHeight = 20.sp,
                ),
                color = PureWhite,
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("ss_evaluate_score_summary"),
              )
            }

            // 3. Inline editable Written feedback card
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(18.dp)
                .testTag("ss_evaluate_feedback_card"),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = stringResource(id = R.string.ss_intern_details_eval_feedback_heading),
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 14.sp,
                  lineHeight = 20.sp,
                ),
                color = DashboardTextPrimary,
                modifier = Modifier.fillMaxWidth(),
              )

              BasicTextField(
                value = feedbackText,
                onValueChange = {
                  feedbackText = it
                  statusMessage = null
                  errorMessage = null
                },
                enabled = !isSaving,
                textStyle = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Normal,
                  fontSize = 13.sp,
                  lineHeight = 19.sp,
                  color = DashboardTextPrimary,
                ),
                cursorBrush = SolidColor(OnboardingBrandBlue),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 96.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(SignInInputBg)
                  .border(1.dp, SignInInputBorder, RoundedCornerShape(12.dp))
                  .padding(12.dp)
                  .testTag("ss_evaluate_feedback_input"),
                decorationBox = { innerTextField ->
                  Box(contentAlignment = Alignment.TopStart) {
                    if (feedbackText.isEmpty()) {
                      Text(
                        text = stringResource(id = R.string.ss_evaluate_feedback_placeholder),
                        style = TextStyle(
                          fontFamily = InterFontFamily,
                          fontWeight = FontWeight.Normal,
                          fontSize = 13.sp,
                          lineHeight = 19.sp,
                          color = DashboardTextSecondary,
                        ),
                      )
                    }
                    innerTextField()
                  }
                },
              )
            }

            // 4. Skills demonstrated heading
            Text(
              text = stringResource(id = R.string.ss_evaluate_skills_heading),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
              ),
              color = DashboardTextPrimary,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 22.dp)
                .testTag("ss_evaluate_skills_heading"),
            )

            // 5. Interactive Competency assessment card
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .testTag("ss_evaluate_competency_card"),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              CompetencyAssessmentRow(
                label = stringResource(id = R.string.ss_evaluate_skill_communication_label),
                value = communicationRating,
                onClick = { activePicker = CompetencyPickerTarget.Communication },
                modifier = Modifier.testTag("ss_evaluate_row_communication"),
              )

              CompetencyAssessmentRow(
                label = stringResource(id = R.string.ss_evaluate_skill_technical_label),
                value = technicalRating,
                onClick = { activePicker = CompetencyPickerTarget.Technical },
                modifier = Modifier.testTag("ss_evaluate_row_technical"),
              )

              CompetencyAssessmentRow(
                label = stringResource(id = R.string.ss_evaluate_skill_professionalism_label),
                value = professionalismRating,
                onClick = { activePicker = CompetencyPickerTarget.Professionalism },
                modifier = Modifier.testTag("ss_evaluate_row_professionalism"),
              )
            }

            // Inline confirmation / error feedback banners
            statusMessage?.let { msg ->
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(HistoryPresentBadgeBg)
                  .padding(horizontal = 14.dp, vertical = 10.dp)
                  .testTag("ss_evaluate_status_banner"),
              ) {
                Text(
                  text = msg,
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                  ),
                  color = DashboardCheckInGreen,
                )
              }
            }

            errorMessage?.let { err ->
              Text(
                text = err,
                style = TextStyle(
                  fontFamily = InterFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                ),
                color = SignInErrorRed,
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("ss_evaluate_error_text"),
              )
            }

            // 6. Footer visibility caption
            Text(
              text = stringResource(
                id = if (isSubmitted) {
                  R.string.ss_evaluate_footer_submitted
                } else {
                  R.string.ss_evaluate_footer_draft
                }
              ),
              style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                lineHeight = 15.sp,
              ),
              color = DashboardTextSecondary,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("ss_evaluate_footer_caption"),
            )

            // 7. Action buttons: Save Draft (secondary) + Submit / Update Evaluation (primary)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier = Modifier
                  .weight(0.42f)
                  .height(50.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(DashboardSoftBlueSurface)
                  .clickable(enabled = !isSaving) {
                    isSaving = true
                    statusMessage = null
                    errorMessage = null
                    onSaveEvaluation(
                      intern.userId,
                      overallRating,
                      communicationRating,
                      technicalRating,
                      professionalismRating,
                      feedbackText,
                      true,
                    ) { result ->
                      isSaving = false
                      when (result) {
                        is EvaluationSaveResult.Success -> statusMessage = result.message
                        is EvaluationSaveResult.Error -> errorMessage = result.message
                      }
                    }
                  }
                  .padding(horizontal = 12.dp)
                  .testTag("ss_evaluate_save_draft_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(id = R.string.ss_evaluate_save_draft_cta),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                  ),
                  color = OnboardingBrandBlue,
                )
              }

              Box(
                modifier = Modifier
                  .weight(0.58f)
                  .height(50.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (!isSaving) OnboardingBrandBlue else SignInInputBorder)
                  .clickable(enabled = !isSaving) {
                    isSaving = true
                    statusMessage = null
                    errorMessage = null
                    onSaveEvaluation(
                      intern.userId,
                      overallRating,
                      communicationRating,
                      technicalRating,
                      professionalismRating,
                      feedbackText,
                      false,
                    ) { result ->
                      isSaving = false
                      when (result) {
                        is EvaluationSaveResult.Success -> statusMessage = result.message
                        is EvaluationSaveResult.Error -> errorMessage = result.message
                      }
                    }
                  }
                  .padding(horizontal = 14.dp)
                  .testTag("ss_evaluate_submit_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(
                    id = if (isSubmitted) {
                      R.string.ss_evaluate_update_cta
                    } else {
                      R.string.ss_evaluate_submit_cta
                    }
                  ),
                  style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                  ),
                  color = PureWhite,
                )
              }
            }
          }
        }
      }
    }

    SupervisorBottomNavigationBar(
      selectedTab = SupervisorBottomTab.Home,
      onHomeClick = onNavigateToHome,
      onAttendanceClick = onNavigateToAttendanceQueue,
      onReportsClick = onNavigateToReports,
      onProfileClick = onNavigateToProfile,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .testTag("ss_evaluate_bottom_navigation"),
    )

    activePicker?.let { target ->
      val (label, options, current) = when (target) {
        CompetencyPickerTarget.Communication -> Triple(
          stringResource(id = R.string.ss_evaluate_skill_communication_label),
          InternEvaluationItem.COMMUNICATION_OPTIONS,
          communicationRating,
        )
        CompetencyPickerTarget.Technical -> Triple(
          stringResource(id = R.string.ss_evaluate_skill_technical_label),
          InternEvaluationItem.TECHNICAL_OPTIONS,
          technicalRating,
        )
        CompetencyPickerTarget.Professionalism -> Triple(
          stringResource(id = R.string.ss_evaluate_skill_professionalism_label),
          InternEvaluationItem.PROFESSIONALISM_OPTIONS,
          professionalismRating,
        )
      }
      CompetencyPickerDialog(
        competencyLabel = label,
        options = options,
        selectedValue = current,
        onSelect = { chosen ->
          statusMessage = null
          errorMessage = null
          when (target) {
            CompetencyPickerTarget.Communication -> communicationRating = chosen
            CompetencyPickerTarget.Technical -> technicalRating = chosen
            CompetencyPickerTarget.Professionalism -> professionalismRating = chosen
          }
        },
        onDismiss = { activePicker = null },
      )
    }
  }
}

@Composable
private fun CompetencyAssessmentRow(
  label: String,
  value: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(10.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 4.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
      ),
      color = DashboardTextSecondary,
      modifier = Modifier.weight(1f),
    )

    Spacer(modifier = Modifier.width(10.dp))

    Text(
      text = "$value  ›",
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

@Composable
private fun EvaluateBackChevronIcon(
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
private fun EvaluationStarIcon(
  color: Color,
  filled: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w * 0.50f
    val cy = h * 0.52f
    val outerRadius = w * 0.4167f
    val innerRadius = outerRadius * 0.44f
    val stroke = Stroke(
      width = 1.8.dp.toPx(),
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
    )

    val starPath = Path().apply {
      for (i in 0 until 10) {
        val radius = if (i % 2 == 0) outerRadius else innerRadius
        val angleRad = Math.toRadians((-90.0 + i * 36.0))
        val x = cx + (radius * cos(angleRad)).toFloat()
        val y = cy + (radius * sin(angleRad)).toFloat()
        if (i == 0) {
          moveTo(x, y)
        } else {
          lineTo(x, y)
        }
      }
      close()
    }
    if (filled) {
      drawPath(path = starPath, color = color, style = Fill)
    }
    drawPath(path = starPath, color = color, style = stroke)
  }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SupervisorEvaluateInternScreenPreview() {
  MyApplicationTheme {
    SupervisorEvaluateInternScreen(
      intern = SupervisorInternItem(
        userId = 1L,
        fullName = "Juan Dela Cruz",
        email = "juan@msu.edu.ph",
        studentId = "202435917",
        program = "BS Information Technology",
        section = "4A",
        startDate = "Nov 2, 2026",
        endDate = "Jan 29, 2027",
      ),
      onBackClick = {},
      onNavigateToHome = {},
      onNavigateToAttendanceQueue = {},
      onNavigateToReports = {},
      onNavigateToProfile = {},
    )
  }
}
