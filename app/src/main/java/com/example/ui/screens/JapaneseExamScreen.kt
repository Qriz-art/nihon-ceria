package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.ExamCategory
import com.example.data.curriculum.ExamQuestionFormat
import com.example.data.model.JlptLevel
import com.example.ui.ExamUiState
import com.example.ui.components.ToyButton
import com.example.ui.theme.BerryDark
import com.example.ui.theme.BerryLight
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.CoralLight
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.IndigoDark
import com.example.ui.theme.IndigoLight
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.MintDark
import com.example.ui.theme.MintLight
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SkyDark
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary

@Composable
fun JapaneseExamScreen(
  state: ExamUiState,
  onBackToHome: () -> Unit,
  onSelectLevel: (JlptLevel) -> Unit,
  onSelectCategory: (ExamCategory) -> Unit,
  onToggleTimer: (Boolean) -> Unit,
  onStartExam: () -> Unit,
  onSelectOption: (Int) -> Unit,
  onGoToQuestion: (Int) -> Unit,
  onStepQuestion: (Int) -> Unit,
  onFinishExam: () -> Unit,
  onExitToLobby: () -> Unit,
  @Suppress("UNUSED_PARAMETER") onSpeak: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showExitConfirm by remember { mutableStateOf(false) }

  val (accentColor, softBg, darkText) = levelColors(state.selectedLevel)

  BackHandler {
    when {
      state.isActive && !state.isFinished -> showExitConfirm = true
      state.isFinished -> onExitToLobby()
      else -> onBackToHome()
    }
  }

  Column(modifier = modifier.fillMaxSize()) {
    // Minimal JLPT Top Bar (zero gamification / extra clutter)
    Surface(
      modifier = Modifier.fillMaxWidth(),
      color = MaterialTheme.colorScheme.surface,
      shadowElevation = 2.dp,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = {
            when {
              state.isActive && !state.isFinished -> showExitConfirm = true
              state.isFinished -> onExitToLobby()
              else -> onBackToHome()
            }
          },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("exam_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "もどる",
          )
        }
        Text(
          text =
            if (state.isActive) "${state.selectedLevel.badgeText} 日本語模擬試験" else "日本語模擬試験",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        if (state.isActive && !state.isFinished && state.timerEnabled) {
          val mins = state.remainingSeconds / 60
          val secs = state.remainingSeconds % 60
          val urgent = state.remainingSeconds <= 60
          Surface(
            shape = RoundedCornerShape(50),
            color = if (urgent) CoralLight else softBg,
            modifier = Modifier.padding(end = 6.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = "残り時間",
                tint = if (urgent) CoralPrimary else accentColor,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "%02d:%02d".format(mins, secs),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (urgent) CoralPrimary else darkText,
              )
            }
          }
        }
      }
    }

    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
      when {
        !state.isActive -> {
          ExamLobbyView(
            state = state,
            accentColor = accentColor,
            softBg = softBg,
            darkText = darkText,
            onSelectLevel = onSelectLevel,
            onSelectCategory = onSelectCategory,
            onToggleTimer = onToggleTimer,
            onStartExam = onStartExam,
          )
        }
        state.isFinished -> {
          ExamResultReviewView(
            state = state,
            accentColor = accentColor,
            softBg = softBg,
            darkText = darkText,
            onRetry = onStartExam,
            onBackToLobby = onExitToLobby,
          )
        }
        else -> {
          ExamRunnerView(
            state = state,
            accentColor = accentColor,
            softBg = softBg,
            darkText = darkText,
            onSelectOption = onSelectOption,
            onGoToQuestion = onGoToQuestion,
            onStepQuestion = onStepQuestion,
            onFinishExam = onFinishExam,
            onRequestExit = { showExitConfirm = true },
          )
        }
      }
    }
  }

  if (showExitConfirm) {
    AlertDialog(
      onDismissRequest = { showExitConfirm = false },
      title = { Text("試験をちゅうししますか？", style = MaterialTheme.typography.titleLarge) },
      text = {
        Text(
          "とちゅうまでの回答は保存されません。",
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            showExitConfirm = false
            onExitToLobby()
          },
          modifier = Modifier.testTag("exam_confirm_exit_button"),
        ) {
          Text("終了する", color = CoralPrimary, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showExitConfirm = false }) {
          Text("つづける", fontWeight = FontWeight.Bold)
        }
      },
    )
  }
}

@Composable
private fun ExamLobbyView(
  state: ExamUiState,
  accentColor: Color,
  softBg: Color,
  darkText: Color,
  onSelectLevel: (JlptLevel) -> Unit,
  onSelectCategory: (ExamCategory) -> Unit,
  onToggleTimer: (Boolean) -> Unit,
  onStartExam: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Level Selector (N5 - N1)
      Text(
        text = "レベル",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        JlptLevel.entries.forEach { lvl ->
          val selected = lvl == state.selectedLevel
          val (lvlAccent, _, _) = levelColors(lvl)
          Surface(
            modifier =
              Modifier.weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { onSelectLevel(lvl) }
                .testTag("exam_level_${lvl.name.lowercase()}"),
            shape = RoundedCornerShape(14.dp),
            color = if (selected) lvlAccent else MaterialTheme.colorScheme.surface,
            border =
              BorderStroke(
                1.5.dp,
                if (selected) lvlAccent else MaterialTheme.colorScheme.outline,
              ),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = lvl.badgeText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      // Section Selector
      Text(
        text = "科目",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ExamCategory.entries.forEach { category ->
          val isSelected = category == state.selectedCategory
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { onSelectCategory(category) }
                .testTag("exam_category_${category.name.lowercase()}"),
            shape = RoundedCornerShape(16.dp),
            color = if (isSelected) softBg else MaterialTheme.colorScheme.surface,
            border =
              BorderStroke(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant,
              ),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = category.labelJp,
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = if (isSelected) darkText else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = category.subtitleJp,
                  style = MaterialTheme.typography.bodyMedium,
                  color =
                    if (isSelected) darkText.copy(alpha = 0.85f)
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (isSelected) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = "選択中",
                  tint = accentColor,
                )
              }
            }
          }
        }
      }

      // Optional Timer Toggle
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Timer,
            contentDescription = null,
            tint = accentColor,
          )
          Text(
            text = "制限時間（10:00）",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
          )
          Switch(
            checked = state.timerEnabled,
            onCheckedChange = onToggleTimer,
            colors =
              SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accentColor,
              ),
            modifier = Modifier.testTag("exam_timer_switch"),
          )
        }
      }

      ToyButton(
        text = "試験開始",
        onClick = onStartExam,
        containerColor = accentColor,
        icon = Icons.Rounded.PlayArrow,
        modifier = Modifier.fillMaxWidth(),
        testTag = "exam_start_button",
      )

      Spacer(Modifier.height(12.dp))
    }
  }
}

@Composable
private fun ExamRunnerView(
  state: ExamUiState,
  accentColor: Color,
  softBg: Color,
  darkText: Color,
  onSelectOption: (Int) -> Unit,
  onGoToQuestion: (Int) -> Unit,
  onStepQuestion: (Int) -> Unit,
  onFinishExam: () -> Unit,
  onRequestExit: () -> Unit,
) {
  val question = state.questions.getOrNull(state.currentIndex) ?: return
  val total = state.questions.size.coerceAtLeast(1)
  val answeredCount = state.selectedAnswers.size
  val selectedOption = state.selectedAnswers[state.currentIndex]
  val progress = (state.currentIndex + 1).toFloat() / total
  val stripState = rememberLazyListState()

  LaunchedEffect(state.currentIndex) {
    stripState.animateScrollToItem((state.currentIndex - 2).coerceAtLeast(0))
  }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Compact JLPT Progress Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(
          onClick = onRequestExit,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("exam_abort_button"),
        ) {
          Icon(Icons.Rounded.Close, contentDescription = "試験終了")
        }

        Text(
          text = "問 ${state.currentIndex + 1} / $total",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )

        Text(
          text = "解答 $answeredCount/$total",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(end = 8.dp),
        )
      }

      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
        color = accentColor,
        trackColor = softBg,
        strokeCap = StrokeCap.Round,
      )

      // Question Navigator Pills (1..15)
      LazyRow(
        state = stripState,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(vertical = 2.dp),
      ) {
        itemsIndexed(state.questions) { idx, _ ->
          val isCurrent = idx == state.currentIndex
          val isAnswered = state.selectedAnswers.containsKey(idx)
          Surface(
            modifier =
              Modifier.size(36.dp)
                .clip(CircleShape)
                .clickable { onGoToQuestion(idx) }
                .testTag("exam_nav_pill_$idx"),
            shape = CircleShape,
            color =
              when {
                isCurrent -> accentColor
                isAnswered -> softBg
                else -> MaterialTheme.colorScheme.surface
              },
            border =
              BorderStroke(
                width = if (isCurrent) 2.dp else 1.dp,
                color = if (isCurrent || isAnswered) accentColor else MaterialTheme.colorScheme.outlineVariant,
              ),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = "${idx + 1}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (isCurrent) Color.White else darkText,
              )
            }
          }
        }
      }

      // Clean JLPT Paper Question Sheet (no extra badges/audio hints)
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "${question.sectionNumberJp}　${question.instructionJp}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          if (question.format == ExamQuestionFormat.WORD_USAGE) {
            Box(
              modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
              contentAlignment = Alignment.Center,
            ) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = softBg.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
              ) {
                Text(
                  text = question.promptJp,
                  fontSize = 24.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                )
              }
            }
          } else {
            val annotatedPrompt =
              remember(question.promptJp, MaterialTheme.colorScheme.onSurface, accentColor) {
                buildUnderlinedPrompt(
                  raw = question.promptJp,
                  underlineColor = Color.Unspecified,
                  starColor = accentColor,
                )
              }
            Text(
              text = annotatedPrompt,
              fontSize = 20.sp,
              lineHeight = 32.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Start,
              modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            )
          }
        }
      }

      // 4 Options (1, 2, 3, 4)
      val isSentenceOptions = question.format == ExamQuestionFormat.WORD_USAGE
      question.options.forEachIndexed { index, optionText ->
        val isSelected = selectedOption == index
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .clickable { onSelectOption(index) }
              .testTag("exam_option_$index"),
          shape = RoundedCornerShape(14.dp),
          color = if (isSelected) softBg else MaterialTheme.colorScheme.surface,
          border =
            BorderStroke(
              width = if (isSelected) 2.dp else 1.dp,
              color = if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant,
            ),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(30.dp)
                  .clip(CircleShape)
                  .background(if (isSelected) accentColor else softBg),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "${index + 1}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else darkText,
              )
            }
            Text(
              text = optionText,
              style =
                if (isSentenceOptions) MaterialTheme.typography.bodyLarge
                else MaterialTheme.typography.titleMedium,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              lineHeight = if (isSentenceOptions) 24.sp else 26.sp,
              color = if (isSelected) darkText else MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Navigation / Submit Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (state.currentIndex > 0) {
          ToyButton(
            text = "まえへ",
            onClick = { onStepQuestion(-1) },
            containerColor = darkText,
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            modifier = Modifier.weight(1f),
            testTag = "exam_prev_button",
          )
        }
        if (state.currentIndex < total - 1) {
          ToyButton(
            text = "つぎへ",
            onClick = { onStepQuestion(1) },
            containerColor = accentColor,
            icon = Icons.AutoMirrored.Rounded.ArrowForward,
            modifier = Modifier.weight(1f),
            testTag = "exam_next_button",
          )
        } else {
          ToyButton(
            text = "採点する",
            onClick = onFinishExam,
            containerColor = MintPrimary,
            icon = Icons.Rounded.CheckCircle,
            modifier = Modifier.weight(1f),
            testTag = "exam_submit_button",
          )
        }
      }

      if (state.currentIndex < total - 1 && answeredCount == total) {
        ToyButton(
          text = "採点する",
          onClick = onFinishExam,
          containerColor = MintPrimary,
          icon = Icons.Rounded.CheckCircle,
          modifier = Modifier.fillMaxWidth(),
          testTag = "exam_submit_all_answered_button",
        )
      }
    }
  }
}

@Composable
private fun ExamResultReviewView(
  state: ExamUiState,
  accentColor: Color,
  softBg: Color,
  darkText: Color,
  onRetry: () -> Unit,
  onBackToLobby: () -> Unit,
) {
  val total = state.questions.size.coerceAtLeast(1)
  val percent = (state.correctCount * 100) / total
  val passed = percent >= 60
  var onlyMistakes by remember { mutableStateOf(false) }

  val reviewItems =
    remember(state.questions, state.selectedAnswers, onlyMistakes) {
      state.questions.mapIndexedNotNull { idx, q ->
        val picked = state.selectedAnswers[idx]
        val isCorrect = picked == q.correctIndex
        if (onlyMistakes && isCorrect) null else Triple(idx, q, picked)
      }
    }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Column(
        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = if (passed) MintLight else CoralLight,
          border = BorderStroke(1.5.dp, if (passed) MintPrimary else CoralPrimary),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text =
                when {
                  state.timedOut && passed -> "時間終了・合格"
                  state.timedOut -> "時間終了・不合格"
                  passed -> "合格"
                  else -> "不合格"
                },
              style = MaterialTheme.typography.headlineMedium,
              fontWeight = FontWeight.ExtraBold,
              color = if (passed) MintDark else CoralPrimary,
            )
            Text(
              text = "${state.correctCount} / $total 問正解（$percent%）",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ToyButton(
            text = "もう一度",
            onClick = onRetry,
            containerColor = accentColor,
            icon = Icons.Rounded.Refresh,
            modifier = Modifier.weight(1f),
            testTag = "exam_retry_button",
          )
          ToyButton(
            text = "もどる",
            onClick = onBackToLobby,
            containerColor = darkText,
            modifier = Modifier.weight(1f),
            testTag = "exam_back_lobby_button",
          )
        }

        // Review Filter Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "解答・解説",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
              selected = !onlyMistakes,
              onClick = { onlyMistakes = false },
              label = { Text("すべて") },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = accentColor,
                  selectedLabelColor = Color.White,
                ),
            )
            FilterChip(
              selected = onlyMistakes,
              onClick = { onlyMistakes = true },
              label = { Text("まちがいのみ") },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = CoralPrimary,
                  selectedLabelColor = Color.White,
                ),
            )
          }
        }
      }
    }

    if (reviewItems.isEmpty()) {
      item {
        Box(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(20.dp)) {
          Text(
            text = "全問正解です。",
            style = MaterialTheme.typography.titleMedium,
            color = MintDark,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    } else {
      itemsIndexed(reviewItems, key = { _, item -> item.first }) { _, (idx, q, picked) ->
        val isCorrect = picked == q.correctIndex
        val pickedText = if (picked != null) q.options.getOrNull(picked) ?: "未解答" else "未解答"
        val correctText = q.options.getOrNull(q.correctIndex).orEmpty()
        val annotatedPrompt =
          remember(q.promptJp, accentColor) {
            buildUnderlinedPrompt(
              raw = q.promptJp,
              underlineColor = Color.Unspecified,
              starColor = accentColor,
            )
          }

        Box(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
          Surface(
            modifier = Modifier.fillMaxWidth().testTag("exam_review_item_$idx"),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, if (isCorrect) MintPrimary else CoralPrimary),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "問 ${idx + 1}",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = darkText,
                )
                Text(
                  text = if (isCorrect) "正解" else "不正解",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = if (isCorrect) MintDark else CoralPrimary,
                )
              }

              Text(
                text = annotatedPrompt,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "あなたの答え：$pickedText",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isCorrect) MintDark else CoralPrimary,
              )
              if (!isCorrect) {
                Text(
                  text = "正しい答え：$correctText",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Bold,
                  color = MintDark,
                )
              }
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = softBg.copy(alpha = 0.45f),
              ) {
                Text(
                  text = "解説：${q.explanationJp}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.fillMaxWidth().padding(10.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

private fun buildUnderlinedPrompt(
  raw: String,
  underlineColor: Color,
  starColor: Color,
): AnnotatedString = buildAnnotatedString {
  var cursor = 0
  while (cursor < raw.length) {
    val start = raw.indexOf("[[", cursor)
    if (start == -1) {
      appendWithStar(raw.substring(cursor), starColor)
      break
    }
    if (start > cursor) {
      appendWithStar(raw.substring(cursor, start), starColor)
    }
    val end = raw.indexOf("]]", start + 2)
    if (end == -1) {
      appendWithStar(raw.substring(start + 2), starColor)
      break
    }
    val target = raw.substring(start + 2, end)
    withStyle(
      SpanStyle(
        color = underlineColor,
        fontWeight = FontWeight.ExtraBold,
        textDecoration = TextDecoration.Underline,
      )
    ) {
      append(target)
    }
    cursor = end + 2
  }
}

private fun AnnotatedString.Builder.appendWithStar(segment: String, starColor: Color) {
  var pos = 0
  while (pos < segment.length) {
    val starIdx = segment.indexOf('★', pos)
    if (starIdx == -1) {
      append(segment.substring(pos))
      break
    }
    if (starIdx > pos) {
      append(segment.substring(pos, starIdx))
    }
    withStyle(SpanStyle(color = starColor, fontWeight = FontWeight.ExtraBold)) {
      append('★')
    }
    pos = starIdx + 1
  }
}

private fun levelColors(level: JlptLevel): Triple<Color, Color, Color> =
  when (level) {
    JlptLevel.N5 -> Triple(MintPrimary, MintLight, MintDark)
    JlptLevel.N4 -> Triple(SkyPrimary, SkyLight, SkyDark)
    JlptLevel.N3 -> Triple(BerryPrimary, BerryLight, BerryDark)
    JlptLevel.N2 -> Triple(IndigoPrimary, IndigoLight, IndigoDark)
    JlptLevel.N1 -> Triple(CrimsonPrimary, CrimsonLight, CrimsonDark)
  }
