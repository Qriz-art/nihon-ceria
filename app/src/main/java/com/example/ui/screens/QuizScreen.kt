package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.UserStatsEntity
import com.example.ui.QuizTopic
import com.example.ui.QuizUiState
import com.example.ui.components.SpeakAudioButton
import com.example.ui.components.ToyButton
import com.example.ui.components.ToyCard
import com.example.ui.theme.BerryLight
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.CoralLight
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.IndigoLight
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.MintDark
import com.example.ui.theme.MintLight
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldDark
import com.example.ui.theme.SunnyGoldLight
import com.example.ui.theme.TangerineDark
import com.example.ui.theme.TangerineLight
import com.example.ui.theme.TangerinePrimary

@Composable
fun QuizScreen(
  quizState: QuizUiState,
  stats: UserStatsEntity,
  onStartQuiz: (QuizTopic) -> Unit,
  onSelectOption: (Int) -> Unit,
  onNextQuestion: () -> Unit,
  onExitQuiz: () -> Unit,
  onSpeak: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  when {
    !quizState.isActive -> {
      QuizLobbyView(
        stats = stats,
        onStartQuiz = onStartQuiz,
        modifier = modifier,
      )
    }
    quizState.isFinished -> {
      QuizResultView(
        quizState = quizState,
        onPlayAgain = { onStartQuiz(quizState.topic) },
        onBackToLobby = onExitQuiz,
        modifier = modifier,
      )
    }
    else -> {
      ActiveQuizView(
        quizState = quizState,
        onSelectOption = onSelectOption,
        onNextQuestion = onNextQuestion,
        onExitQuiz = onExitQuiz,
        onSpeak = onSpeak,
        modifier = modifier,
      )
    }
  }
}

@Composable
private fun QuizLobbyView(
  stats: UserStatsEntity,
  onStartQuiz: (QuizTopic) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Column(
        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Kuis Seru Nihongo!",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = "Pilih topik kuis untuk menguji pemahamanmu!",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // Score Summary Banner
        ToyCard(containerColor = SunnyGoldLight, lipColor = SunnyGold, cornerRadius = 24.dp) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_mascot_daruma),
              contentDescription = "Maskot Kuis",
              modifier = Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)),
              contentScale = ContentScale.Crop,
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Rekor Kuis Kamu",
                style = MaterialTheme.typography.titleMedium,
                color = SunnyGoldDark,
              )
              Text(
                text = "${stats.quizzesCompleted} kuis selesai • Skor terbaik: ${stats.bestQuizScore}%",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF543C00),
              )
            }
            Icon(
              imageVector = Icons.Rounded.EmojiEvents,
              contentDescription = null,
              tint = SunnyGoldDark,
              modifier = Modifier.size(32.dp),
            )
          }
        }
      }
    }

    items(QuizTopic.entries) { topic ->
      val (bgColor, accent) =
        when (topic) {
          QuizTopic.HIRAGANA -> CoralLight to CoralPrimary
          QuizTopic.KATAKANA -> TangerineLight to TangerinePrimary
          QuizTopic.KANJI_N5 -> MintLight to MintPrimary
          QuizTopic.KANJI_N4 -> SkyLight to SkyPrimary
          QuizTopic.KANJI_N3 -> BerryLight to BerryPrimary
          QuizTopic.KANJI_N2 -> IndigoLight to IndigoPrimary
          QuizTopic.KANJI_N1 -> CrimsonLight to CrimsonPrimary
          QuizTopic.VOCAB_ALL -> SunnyGoldLight to SunnyGoldDark
          QuizTopic.MIXED -> CoralLight to BerryPrimary
        }

      Box(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
        ToyCard(
          containerColor = bgColor,
          lipColor = accent,
          cornerRadius = 22.dp,
          onClick = { onStartQuiz(topic) },
          testTag = "quiz_topic_${topic.name.lowercase()}",
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = topic.label,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = topic.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Box(
              modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(accent),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = "Mulai Kuis ${topic.label}",
                tint = Color.White,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ActiveQuizView(
  quizState: QuizUiState,
  onSelectOption: (Int) -> Unit,
  onNextQuestion: () -> Unit,
  onExitQuiz: () -> Unit,
  onSpeak: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val question = quizState.questions.getOrNull(quizState.currentIndex) ?: return
  val progress = (quizState.currentIndex + 1).toFloat() / quizState.questions.size
  val hasAnswered = quizState.selectedOptionIndex != null

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(onClick = onExitQuiz, modifier = Modifier.testTag("quiz_exit_button")) {
          Icon(Icons.Rounded.Close, contentDescription = "Keluar kuis")
        }
        Text(
          text = "Soal ${quizState.currentIndex + 1} / ${quizState.questions.size}",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Surface(
          shape = RoundedCornerShape(50),
          color = TangerineLight,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.LocalFireDepartment,
              contentDescription = null,
              tint = TangerinePrimary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "${quizState.currentStreak}",
              style = MaterialTheme.typography.labelLarge,
              color = TangerineDark,
            )
          }
        }
      }

      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)),
        color = TangerinePrimary,
        trackColor = TangerineLight,
        strokeCap = StrokeCap.Round,
      )

      // Question Card
      ToyCard(
        containerColor = MaterialTheme.colorScheme.surface,
        lipColor = BerryLight,
        cornerRadius = 28.dp,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (!question.subPrompt.isNullOrBlank()) {
            Text(
              text = question.subPrompt,
              style = MaterialTheme.typography.titleMedium,
              color = BerryPrimary,
              textAlign = TextAlign.Center,
            )
          }
          Text(
            text = question.prompt,
            fontSize = if (question.prompt.length <= 2) 68.sp else 38.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
          if (!question.speakText.isNullOrBlank()) {
            SpeakAudioButton(
              onClick = { onSpeak(question.speakText) },
              accentColor = BerryPrimary,
            )
          }
        }
      }

      // 4 Options
      question.options.forEachIndexed { index, optionText ->
        val isSelected = quizState.selectedOptionIndex == index
        val isCorrect = index == question.correctIndex

        val (bgColor, lipColor, textColor) =
          when {
            !hasAnswered -> Triple(MaterialTheme.colorScheme.surface, SkyLight, MaterialTheme.colorScheme.onSurface)
            isCorrect -> Triple(MintLight, MintPrimary, MintDark)
            isSelected -> Triple(CoralLight, CoralPrimary, CoralPrimary)
            else -> Triple(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f), MaterialTheme.colorScheme.outline, MaterialTheme.colorScheme.onSurfaceVariant)
          }

        ToyCard(
          containerColor = bgColor,
          lipColor = lipColor,
          cornerRadius = 20.dp,
          onClick = if (!hasAnswered) ({ onSelectOption(index) }) else null,
          testTag = "quiz_option_$index",
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            val letter = listOf("A", "B", "C", "D").getOrElse(index) { "${index + 1}" }
            Box(
              modifier =
                Modifier.size(34.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(lipColor.copy(alpha = 0.35f)),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = letter,
                style = MaterialTheme.typography.titleMedium,
                color = textColor,
              )
            }
            Text(
              text = optionText,
              style = MaterialTheme.typography.titleLarge,
              color = textColor,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Instant Feedback Banner + Next Button
      if (hasAnswered) {
        val wasCorrect = quizState.selectedOptionIndex == question.correctIndex
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = if (wasCorrect) MintLight else SunnyGoldLight,
          border = BorderStroke(1.5.dp, if (wasCorrect) MintPrimary else SunnyGold),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = if (wasCorrect) "🎉 Sugoi! Jawabanmu Benar!" else "💪 Hampir tepat! Yuk ingat bersama:",
              style = MaterialTheme.typography.titleMedium,
              color = if (wasCorrect) MintDark else SunnyGoldDark,
            )
            Text(
              text = question.explanation,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        ToyButton(
          text =
            if (quizState.currentIndex + 1 == quizState.questions.size) "Lihat Hasil"
            else "Soal Berikutnya",
          onClick = onNextQuestion,
          containerColor = BerryPrimary,
          icon = Icons.AutoMirrored.Rounded.ArrowForward,
          modifier = Modifier.fillMaxWidth(),
          testTag = "quiz_next_button",
        )
      }

      Spacer(Modifier.height(16.dp))
    }
  }
}

@Composable
private fun QuizResultView(
  quizState: QuizUiState,
  onPlayAgain: () -> Unit,
  onBackToLobby: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val total = quizState.questions.size.coerceAtLeast(1)
  val percent = (quizState.correctCount * 100) / total
  val rankTitle =
    when {
      percent >= 90 -> "Master Sakura! 🌸"
      percent >= 70 -> "Hebat Sekali! ✨"
      percent >= 50 -> "Petualang Hebat! 🚀"
      else -> "Terus Semangat! 💪"
    }

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    ToyCard(
      modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
      containerColor = SunnyGoldLight,
      lipColor = SunnyGold,
      cornerRadius = 28.dp,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_trophy_star),
          contentDescription = "Piala Kuis",
          modifier = Modifier.height(170.dp).clip(RoundedCornerShape(22.dp)),
          contentScale = ContentScale.Crop,
        )
        Text(
          text = rankTitle,
          style = MaterialTheme.typography.headlineLarge,
          color = SunnyGoldDark,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "Benar ${quizState.correctCount} dari $total soal ($percent%)",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "Terus berlatih agar kemampuanmu makin lancar!",
          style = MaterialTheme.typography.bodyLarge,
          color = MintDark,
          textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(4.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ToyButton(
            text = "Main Lagi",
            onClick = onPlayAgain,
            containerColor = MintPrimary,
            icon = Icons.Rounded.Refresh,
            modifier = Modifier.weight(1f),
            testTag = "quiz_play_again_button",
          )
          ToyButton(
            text = "Pilih Topik",
            onClick = onBackToLobby,
            containerColor = BerryPrimary,
            modifier = Modifier.weight(1f),
            testTag = "quiz_back_lobby_button",
          )
        }
      }
    }
  }
}
