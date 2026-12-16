package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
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
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.ChoukaiMode
import com.example.data.curriculum.ChoukaiQuestion
import com.example.data.curriculum.ChoukaiSpeakerRole
import com.example.data.model.JlptLevel
import com.example.ui.ChoukaiUiState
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
fun ChoukaiScreen(
  state: ChoukaiUiState,
  isAudioPlaying: Boolean,
  activeSegmentTag: String?,
  speechRate: Float,
  onBackToHome: () -> Unit,
  onSelectLevel: (JlptLevel) -> Unit,
  onSelectMode: (ChoukaiMode) -> Unit,
  onToggleTimer: (Boolean) -> Unit,
  onStartChoukai: () -> Unit,
  onSelectOption: (Int) -> Unit,
  onGoToQuestion: (Int) -> Unit,
  onStepQuestion: (Int) -> Unit,
  onFinishChoukai: () -> Unit,
  onExitToLobby: () -> Unit,
  onPlayFullQuestion: (ChoukaiQuestion) -> Unit,
  onPlayQuestionOnly: (ChoukaiQuestion) -> Unit,
  onPlaySingleChoice: (ChoukaiQuestion, Int) -> Unit,
  onStopAudio: () -> Unit,
  onChangeSpeed: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showExitConfirm by remember { mutableStateOf(false) }
  val (accentColor, softBg, darkText) = choukaiLevelColors(state.selectedLevel)

  DisposableEffect(Unit) {
    onDispose { onStopAudio() }
  }

  BackHandler {
    when {
      state.isActive && !state.isFinished -> showExitConfirm = true
      state.isFinished -> {
        onStopAudio()
        onExitToLobby()
      }
      else -> {
        onStopAudio()
        onBackToHome()
      }
    }
  }

  Column(modifier = modifier.fillMaxSize()) {
    // Minimal JLPT Choukai Top Bar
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
              state.isFinished -> {
                onStopAudio()
                onExitToLobby()
              }
              else -> {
                onStopAudio()
                onBackToHome()
              }
            }
          },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("choukai_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "もどる",
          )
        }
        Text(
          text =
            if (state.isActive) "${state.selectedLevel.badgeText} 聴解模擬試験" else "聴解模擬試験",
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
          ChoukaiLobbyView(
            state = state,
            accentColor = accentColor,
            softBg = softBg,
            darkText = darkText,
            onSelectLevel = onSelectLevel,
            onSelectMode = onSelectMode,
            onToggleTimer = onToggleTimer,
            onStartChoukai = onStartChoukai,
          )
        }
        state.isFinished -> {
          ChoukaiResultReviewView(
            state = state,
            accentColor = accentColor,
            softBg = softBg,
            darkText = darkText,
            isAudioPlaying = isAudioPlaying,
            onReplayQuestion = onPlayFullQuestion,
            onStopAudio = onStopAudio,
            onRetry = onStartChoukai,
            onBackToLobby = {
              onStopAudio()
              onExitToLobby()
            },
          )
        }
        else -> {
          ChoukaiAudioRunnerView(
            state = state,
            accentColor = accentColor,
            softBg = softBg,
            darkText = darkText,
            isAudioPlaying = isAudioPlaying,
            activeSegmentTag = activeSegmentTag,
            speechRate = speechRate,
            onSelectOption = onSelectOption,
            onGoToQuestion = { idx ->
              onStopAudio()
              onGoToQuestion(idx)
            },
            onStepQuestion = { delta ->
              onStopAudio()
              onStepQuestion(delta)
            },
            onFinishChoukai = {
              onStopAudio()
              onFinishChoukai()
            },
            onRequestExit = { showExitConfirm = true },
            onPlayFullQuestion = onPlayFullQuestion,
            onPlayQuestionOnly = onPlayQuestionOnly,
            onPlaySingleChoice = onPlaySingleChoice,
            onStopAudio = onStopAudio,
            onChangeSpeed = onChangeSpeed,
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
            onStopAudio()
            onExitToLobby()
          },
          modifier = Modifier.testTag("choukai_confirm_exit_button"),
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
private fun ChoukaiLobbyView(
  state: ChoukaiUiState,
  accentColor: Color,
  softBg: Color,
  darkText: Color,
  onSelectLevel: (JlptLevel) -> Unit,
  onSelectMode: (ChoukaiMode) -> Unit,
  onToggleTimer: (Boolean) -> Unit,
  onStartChoukai: () -> Unit,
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
          val (lvlAccent, _, _) = choukaiLevelColors(lvl)
          Surface(
            modifier =
              Modifier.weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { onSelectLevel(lvl) }
                .testTag("choukai_level_${lvl.name.lowercase()}"),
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

      // Listening Format Selector
      Text(
        text = "出題形式",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ChoukaiMode.entries.forEach { mode ->
          val isSelected = mode == state.selectedMode
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { onSelectMode(mode) }
                .testTag("choukai_mode_${mode.name.lowercase()}"),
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
                  text = mode.labelJp,
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = if (isSelected) darkText else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = mode.subtitleJp,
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
            modifier = Modifier.testTag("choukai_timer_switch"),
          )
        }
      }

      ToyButton(
        text = "試験開始",
        onClick = onStartChoukai,
        containerColor = accentColor,
        icon = Icons.Rounded.PlayArrow,
        modifier = Modifier.fillMaxWidth(),
        testTag = "choukai_start_button",
      )

      Spacer(Modifier.height(12.dp))
    }
  }
}

@Composable
private fun ChoukaiAudioRunnerView(
  state: ChoukaiUiState,
  accentColor: Color,
  softBg: Color,
  darkText: Color,
  isAudioPlaying: Boolean,
  activeSegmentTag: String?,
  speechRate: Float,
  onSelectOption: (Int) -> Unit,
  onGoToQuestion: (Int) -> Unit,
  onStepQuestion: (Int) -> Unit,
  onFinishChoukai: () -> Unit,
  onRequestExit: () -> Unit,
  onPlayFullQuestion: (ChoukaiQuestion) -> Unit,
  onPlayQuestionOnly: (ChoukaiQuestion) -> Unit,
  onPlaySingleChoice: (ChoukaiQuestion, Int) -> Unit,
  onStopAudio: () -> Unit,
  onChangeSpeed: (Float) -> Unit,
) {
  val question = state.questions.getOrNull(state.currentIndex) ?: return
  val total = state.questions.size.coerceAtLeast(1)
  val answeredCount = state.selectedAnswers.size
  val selectedOption = state.selectedAnswers[state.currentIndex]
  val progress = (state.currentIndex + 1).toFloat() / total
  val stripState = rememberLazyListState()

  // Auto-play the question track when switching questions
  LaunchedEffect(state.currentIndex, question.id) {
    stripState.animateScrollToItem((state.currentIndex - 2).coerceAtLeast(0))
    onPlayFullQuestion(question)
  }

  val isPassagePhase =
    activeSegmentTag == "intro" || (activeSegmentTag?.startsWith("turn_") == true)
  val isQuestionPhase = activeSegmentTag == "question"
  val isOptionPhase = activeSegmentTag?.startsWith("option_") == true

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Compact Status Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(
          onClick = onRequestExit,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("choukai_abort_button"),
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

      // Question Navigator Pills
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
                .testTag("choukai_nav_pill_$idx"),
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

      // PURE AUDIO PLAYER CARD (Zero passage/question text shown!)
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          // Audio phase indicators (no transcript text!)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AudioPhasePill(
              label = if (question.mode == ChoukaiMode.CONVERSATION) "会話" else "お話",
              active = isPassagePhase,
              accentColor = accentColor,
              softBg = softBg,
              darkText = darkText,
              modifier = Modifier.weight(1f),
            )
            AudioPhasePill(
              label = "質問",
              active = isQuestionPhase,
              accentColor = accentColor,
              softBg = softBg,
              darkText = darkText,
              modifier = Modifier.weight(1f),
            )
            AudioPhasePill(
              label = "選択肢",
              active = isOptionPhase,
              accentColor = accentColor,
              softBg = softBg,
              darkText = darkText,
              modifier = Modifier.weight(1f),
            )
          }

          // Visualizer Icon + Audio Bars
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(vertical = 4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Headphones,
              contentDescription = "音声問題",
              tint = accentColor,
              modifier = Modifier.size(34.dp),
            )
            AudioEqualizerBars(isPlaying = isAudioPlaying, barColor = accentColor)
          }

          Text(
            text =
              when {
                isPassagePhase -> "音声をきいています..."
                isQuestionPhase -> "質問をきいています..."
                isOptionPhase -> "選択肢をきいています..."
                else -> "音声をきいて 1・2・3・4 からえらびなさい"
              },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )

          // Primary Play / Replay & Stop controls
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            ToyButton(
              text = if (isAudioPlaying) "はじめから" else "もう一度きく",
              onClick = { onPlayFullQuestion(question) },
              containerColor = accentColor,
              icon = Icons.Rounded.Replay,
              modifier = Modifier.weight(1f),
              testTag = "choukai_replay_all_button",
            )
            if (isAudioPlaying) {
              ToyButton(
                text = "停止",
                onClick = onStopAudio,
                containerColor = CoralPrimary,
                icon = Icons.Rounded.Stop,
                modifier = Modifier.weight(0.65f),
                testTag = "choukai_stop_button",
              )
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          // Question-only replay + Speed controls
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Surface(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onPlayQuestionOnly(question) }
                  .testTag("choukai_replay_question_button"),
              shape = RoundedCornerShape(12.dp),
              color = softBg,
              border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                  contentDescription = "質問をきく",
                  tint = darkText,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "質問のみ",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = darkText,
                )
              }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              listOf(0.8f to "遅め", 0.95f to "標準", 1.15f to "速め").forEach { (rate, label) ->
                val activeRate = kotlin.math.abs(speechRate - rate) < 0.06f
                Surface(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(10.dp))
                      .clickable { onChangeSpeed(rate) },
                  shape = RoundedCornerShape(10.dp),
                  color = if (activeRate) accentColor else MaterialTheme.colorScheme.surface,
                  border =
                    BorderStroke(
                      1.dp,
                      if (activeRate) accentColor else MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                  Box(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = label,
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = if (activeRate) Color.White else MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // 4 PURE AUDIO NUMBERED CHOICES (Zero choice text displayed during test!)
      for (index in 0 until 4) {
        val isSelected = selectedOption == index
        val isCurrentlySpoken = activeSegmentTag == "option_$index"
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .clickable { onSelectOption(index) }
              .testTag("choukai_option_$index"),
          shape = RoundedCornerShape(14.dp),
          color =
            when {
              isSelected -> softBg
              isCurrentlySpoken -> softBg.copy(alpha = 0.45f)
              else -> MaterialTheme.colorScheme.surface
            },
          border =
            BorderStroke(
              width = if (isSelected || isCurrentlySpoken) 2.dp else 1.dp,
              color =
                when {
                  isSelected -> accentColor
                  isCurrentlySpoken -> accentColor.copy(alpha = 0.7f)
                  else -> MaterialTheme.colorScheme.outlineVariant
                },
            ),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Box(
              modifier =
                Modifier.size(38.dp)
                  .clip(CircleShape)
                  .background(if (isSelected) accentColor else softBg),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "${index + 1}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (isSelected) Color.White else darkText,
              )
            }

            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              if (isCurrentlySpoken) {
                Icon(
                  imageVector = Icons.Rounded.GraphicEq,
                  contentDescription = null,
                  tint = accentColor,
                  modifier = Modifier.size(18.dp),
                )
              }
              Text(
                text = if (isCurrentlySpoken) "再生中..." else "選択肢 ${index + 1}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) darkText else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            IconButton(
              onClick = { onPlaySingleChoice(question, index) },
              modifier =
                Modifier.minimumInteractiveComponentSize().testTag("choukai_option_audio_$index"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "${index + 1}番の音声をきく",
                tint = accentColor,
              )
            }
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
            testTag = "choukai_prev_button",
          )
        }
        if (state.currentIndex < total - 1) {
          ToyButton(
            text = "つぎへ",
            onClick = { onStepQuestion(1) },
            containerColor = accentColor,
            icon = Icons.AutoMirrored.Rounded.ArrowForward,
            modifier = Modifier.weight(1f),
            testTag = "choukai_next_button",
          )
        } else {
          ToyButton(
            text = "採点する",
            onClick = onFinishChoukai,
            containerColor = MintPrimary,
            icon = Icons.Rounded.CheckCircle,
            modifier = Modifier.weight(1f),
            testTag = "choukai_submit_button",
          )
        }
      }

      if (state.currentIndex < total - 1 && answeredCount == total) {
        ToyButton(
          text = "採点する",
          onClick = onFinishChoukai,
          containerColor = MintPrimary,
          icon = Icons.Rounded.CheckCircle,
          modifier = Modifier.fillMaxWidth(),
          testTag = "choukai_submit_all_answered_button",
        )
      }
    }
  }
}

@Composable
private fun AudioPhasePill(
  label: String,
  active: Boolean,
  accentColor: Color,
  softBg: Color,
  darkText: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(10.dp),
    color = if (active) accentColor else softBg.copy(alpha = 0.55f),
  ) {
    Box(
      modifier = Modifier.padding(vertical = 6.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = if (active) Color.White else darkText,
      )
    }
  }
}

@Composable
private fun AudioEqualizerBars(isPlaying: Boolean, barColor: Color) {
  val transition = rememberInfiniteTransition(label = "audio_eq")
  val barScales =
    listOf(0.45f, 0.9f, 0.6f, 1.0f, 0.5f).mapIndexed { idx, base ->
      val anim by
        transition.animateFloat(
          initialValue = 0.28f,
          targetValue = base,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 360 + idx * 90),
              repeatMode = RepeatMode.Reverse,
            ),
          label = "eq_$idx",
        )
      if (isPlaying) anim else 0.25f
    }

  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    modifier = Modifier.height(28.dp),
  ) {
    barScales.forEach { scale ->
      Box(
        modifier =
          Modifier.width(5.dp)
            .height((26.dp * scale).coerceAtLeast(6.dp))
            .clip(RoundedCornerShape(50))
            .background(barColor),
      )
    }
  }
}

@Composable
private fun ChoukaiResultReviewView(
  state: ChoukaiUiState,
  accentColor: Color,
  softBg: Color,
  darkText: Color,
  isAudioPlaying: Boolean,
  onReplayQuestion: (ChoukaiQuestion) -> Unit,
  onStopAudio: () -> Unit,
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
            onClick = {
              onStopAudio()
              onRetry()
            },
            containerColor = accentColor,
            icon = Icons.Rounded.Refresh,
            modifier = Modifier.weight(1f),
            testTag = "choukai_retry_button",
          )
          ToyButton(
            text = "もどる",
            onClick = onBackToLobby,
            containerColor = darkText,
            modifier = Modifier.weight(1f),
            testTag = "choukai_back_lobby_button",
          )
        }

        // Filter Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "解答・スクリプト",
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

        Box(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
          Surface(
            modifier = Modifier.fillMaxWidth().testTag("choukai_review_item_$idx"),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, if (isCorrect) MintPrimary else CoralPrimary),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                IconButton(
                  onClick = {
                    if (isAudioPlaying) onStopAudio() else onReplayQuestion(q)
                  },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    imageVector =
                      if (isAudioPlaying) Icons.Rounded.Stop
                      else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "音声をきく",
                    tint = accentColor,
                  )
                }
              }

              // Revealed Full Script
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = softBg.copy(alpha = 0.35f),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(12.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = q.situationJp,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = darkText,
                  )
                  HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                  q.turns.forEach { turn ->
                    val line =
                      if (turn.speaker == ChoukaiSpeakerRole.NARRATOR) {
                        turn.textJp
                      } else {
                        "${turn.speaker.labelJp}：${turn.textJp}"
                      }
                    Text(
                      text = line,
                      style = MaterialTheme.typography.bodyMedium,
                      lineHeight = 22.sp,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }

              // Revealed Question Text
              Text(
                text = "質問：${q.questionJp}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )

              // Revealed 4 Choices
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                q.options.forEachIndexed { optIdx, optText ->
                  val isRightOpt = optIdx == q.correctIndex
                  val isUserPick = optIdx == picked
                  val textColor =
                    when {
                      isRightOpt -> MintDark
                      isUserPick -> CoralPrimary
                      else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                  val prefix =
                    when {
                      isRightOpt -> "○ "
                      isUserPick -> "× "
                      else -> ""
                    }
                  Text(
                    text = "$prefix${optIdx + 1}. $optText",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isRightOpt || isUserPick) FontWeight.Bold else FontWeight.Normal,
                    color = textColor,
                  )
                }
              }

              if (picked == null) {
                Text(
                  text = "あなたの答え：未解答",
                  style = MaterialTheme.typography.bodySmall,
                  color = CoralPrimary,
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

private fun choukaiLevelColors(level: JlptLevel): Triple<Color, Color, Color> =
  when (level) {
    JlptLevel.N5 -> Triple(MintPrimary, MintLight, MintDark)
    JlptLevel.N4 -> Triple(SkyPrimary, SkyLight, SkyDark)
    JlptLevel.N3 -> Triple(BerryPrimary, BerryLight, BerryDark)
    JlptLevel.N2 -> Triple(IndigoPrimary, IndigoLight, IndigoDark)
    JlptLevel.N1 -> Triple(CrimsonPrimary, CrimsonLight, CrimsonDark)
  }
