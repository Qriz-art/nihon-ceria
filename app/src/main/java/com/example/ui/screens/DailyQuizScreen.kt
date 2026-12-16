package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.data.model.JlptLevel
import com.example.ui.DailyQuizUiState
import com.example.ui.components.LevelBadge
import com.example.ui.components.StarCounterChip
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
fun DailyQuizScreen(
  state: DailyQuizUiState,
  stats: UserStatsEntity,
  onSelectLevel: (JlptLevel) -> Unit,
  onStartDailyQuiz: () -> Unit,
  onSelectOption: (Int) -> Unit,
  onNextQuestion: () -> Unit,
  onExitDailyQuiz: () -> Unit,
  modifier: Modifier = Modifier,
) {
  when {
    !state.isActive -> {
      DailyQuizLobby(
        selectedLevel = state.selectedLevel,
        todayDate = state.todayDate,
        stats = stats,
        onSelectLevel = onSelectLevel,
        onStart = onStartDailyQuiz,
        modifier = modifier,
      )
    }
    state.isFinished -> {
      DailyQuizResult(
        state = state,
        stats = stats,
        onPlayAgain = onStartDailyQuiz,
        onBackToLobby = onExitDailyQuiz,
        modifier = modifier,
      )
    }
    else -> {
      DailyQuizActive(
        state = state,
        totalStars = stats.totalStars,
        onSelectOption = onSelectOption,
        onNextQuestion = onNextQuestion,
        onExit = onExitDailyQuiz,
        modifier = modifier,
      )
    }
  }
}

@Composable
private fun DailyQuizLobby(
  selectedLevel: JlptLevel,
  todayDate: String,
  stats: UserStatsEntity,
  onSelectLevel: (JlptLevel) -> Unit,
  onStart: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDoneToday = stats.lastDailyQuizDate == todayDate && todayDate.isNotBlank()

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Kuis Harian",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Pilih level N5–N1 untuk tantangan kuis harianmu!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        StarCounterChip(stars = stats.totalStars)
      }

      // Daily Streak Hero Card
      ToyCard(
        containerColor = if (isDoneToday) MintLight else SunnyGoldLight,
        lipColor = if (isDoneToday) MintPrimary else SunnyGold,
        cornerRadius = 28.dp,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Image(
            painter =
              painterResource(
                id = if (isDoneToday) R.drawable.img_trophy_star else R.drawable.img_mascot_daruma
              ),
            contentDescription = "Maskot Kuis Harian",
            modifier = Modifier.height(148.dp).clip(RoundedCornerShape(22.dp)),
            contentScale = ContentScale.Crop,
          )

          Surface(
            shape = RoundedCornerShape(50),
            color = TangerineLight,
            border = BorderStroke(2.dp, TangerinePrimary),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = "Streak Harian",
                tint = TangerinePrimary,
                modifier = Modifier.size(24.dp),
              )
              Text(
                text = "Streak Harian: ${stats.dailyStreak} Hari",
                style = MaterialTheme.typography.titleMedium,
                color = TangerineDark,
              )
            }
          }

          if (isDoneToday) {
            LevelBadge(
              text = "Tantangan Hari Ini Selesai! (${stats.lastDailyQuizScore}%)",
              bgColor = MintPrimary,
              textColor = Color.White,
            )
            Text(
              text =
                "Hebat! Kamu sudah menyelesaikan Kuis Harian tanggal $todayDate. Datang lagi besok untuk memperpanjang streak & meraih bintang baru, atau main ulang untuk latihan!",
              style = MaterialTheme.typography.bodyMedium,
              color = MintDark,
              textAlign = TextAlign.Center,
            )
          } else {
            LevelBadge(
              text = "Tantangan $todayDate Siap!",
              bgColor = SunnyGoldDark,
              textColor = Color.White,
            )
            Text(
              text =
                "Setiap jawaban benar di Kuis Harian memberimu +1 bintang! Selesaikan 10 soal hari ini untuk menjaga streak.",
              style = MaterialTheme.typography.bodyLarge,
              color = Color(0xFF473100),
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      // Level Picker Card (N5 - N1)
      ToyCard(
        containerColor = MaterialTheme.colorScheme.surface,
        lipColor = BerryLight,
        cornerRadius = 24.dp,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.School,
              contentDescription = null,
              tint = BerryPrimary,
            )
            Text(
              text = "Pilih Level Kuis (N5 – N1)",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            JlptLevel.entries.forEach { level ->
              val isSelected = level == selectedLevel
              val accentColor =
                when (level) {
                  JlptLevel.N5 -> MintPrimary
                  JlptLevel.N4 -> SkyPrimary
                  JlptLevel.N3 -> BerryPrimary
                  JlptLevel.N2 -> IndigoPrimary
                  JlptLevel.N1 -> CrimsonPrimary
                }
              val softColor =
                when (level) {
                  JlptLevel.N5 -> MintLight
                  JlptLevel.N4 -> SkyLight
                  JlptLevel.N3 -> BerryLight
                  JlptLevel.N2 -> IndigoLight
                  JlptLevel.N1 -> CrimsonLight
                }
              Surface(
                modifier =
                  Modifier.weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelectLevel(level) }
                    .testTag("daily_quiz_level_${level.badgeText}"),
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) accentColor else softColor,
                border =
                  BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) accentColor else accentColor.copy(alpha = 0.35f),
                  ),
              ) {
                Box(
                  modifier = Modifier.padding(vertical = 12.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = level.badgeText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else accentColor,
                  )
                }
              }
            }
          }

          Text(
            text = "Level terpilih: ${selectedLevel.label} (${selectedLevel.subtitle})",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      ToyButton(
        text =
          if (isDoneToday) "Latihan Ulang ${selectedLevel.badgeText}"
          else "Mulai Kuis ${selectedLevel.badgeText}!",
        onClick = onStart,
        containerColor = if (isDoneToday) SkyPrimary else BerryPrimary,
        icon = if (isDoneToday) Icons.Rounded.Refresh else Icons.Rounded.PlayArrow,
        modifier = Modifier.fillMaxWidth(),
        testTag = "daily_quiz_start_button",
      )

      Spacer(Modifier.height(12.dp))
    }
  }
}

@Composable
private fun DailyQuizActive(
  state: DailyQuizUiState,
  totalStars: Int,
  onSelectOption: (Int) -> Unit,
  onNextQuestion: () -> Unit,
  onExit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val question = state.questions.getOrNull(state.currentIndex) ?: return
  val progress = (state.currentIndex + 1).toFloat() / state.questions.size
  val hasAnswered = state.selectedOptionIndex != null

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 640.dp)
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IconButton(onClick = onExit, modifier = Modifier.testTag("daily_quiz_exit_button")) {
            Icon(Icons.Rounded.Close, contentDescription = "Keluar kuis harian")
          }
          Text(
            text =
              "Kuis Harian ${state.selectedLevel.badgeText} • ${state.currentIndex + 1}/${state.questions.size}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.weight(1f),
          )
          StarCounterChip(stars = totalStars)
        }

        LinearProgressIndicator(
          progress = { progress },
          modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)),
          color = BerryPrimary,
          trackColor = BerryLight,
          strokeCap = StrokeCap.Round,
        )
      }

      val (promptFontSize, promptLineHeight) =
        when {
          question.prompt.length <= 2 -> 60.sp to 68.sp
          question.prompt.length <= 6 -> 34.sp to 42.sp
          else -> 24.sp to 34.sp
        }

      ToyCard(
        containerColor = MaterialTheme.colorScheme.surface,
        lipColor = BerryLight,
        cornerRadius = 26.dp,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 22.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (!question.subPrompt.isNullOrBlank()) {
            Text(
              text = question.subPrompt,
              style = MaterialTheme.typography.labelLarge,
              color = BerryPrimary,
              textAlign = TextAlign.Center,
            )
          }
          Text(
            text = question.prompt,
            fontSize = promptFontSize,
            lineHeight = promptLineHeight,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        question.options.forEachIndexed { index, optionText ->
          val isSelected = state.selectedOptionIndex == index
          val isCorrect = index == question.correctIndex

          val (bgColor, lipColor, textColor) =
            when {
              !hasAnswered ->
                Triple(
                  MaterialTheme.colorScheme.surface,
                  SkyLight,
                  MaterialTheme.colorScheme.onSurface,
                )
              isCorrect -> Triple(MintLight, MintPrimary, MintDark)
              isSelected -> Triple(CoralLight, CoralPrimary, CoralPrimary)
              else ->
                Triple(
                  MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                  MaterialTheme.colorScheme.outline,
                  MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

          ToyCard(
            containerColor = bgColor,
            lipColor = lipColor,
            cornerRadius = 18.dp,
            onClick = if (!hasAnswered) ({ onSelectOption(index) }) else null,
            testTag = "daily_quiz_option_$index",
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
                style = MaterialTheme.typography.titleMedium,
                color = textColor,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      if (hasAnswered) {
        val wasCorrect = state.selectedOptionIndex == question.correctIndex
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
              text =
                when {
                  wasCorrect && !state.isPracticeReplay -> "🎉 Sugoi! Jawabanmu Benar! (+1 ⭐)"
                  wasCorrect -> "🎉 Jawabanmu Benar! (Mode latihan)"
                  else -> "💪 Hampir tepat! Yuk ingat bersama:"
                },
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
            if (state.currentIndex + 1 == state.questions.size) "Lihat Hasil"
            else "Soal Berikutnya",
          onClick = onNextQuestion,
          containerColor = BerryPrimary,
          icon = Icons.AutoMirrored.Rounded.ArrowForward,
          modifier = Modifier.fillMaxWidth(),
          testTag = "daily_quiz_next_button",
        )
      }

      Spacer(Modifier.height(12.dp))
    }
  }
}

@Composable
private fun DailyQuizResult(
  state: DailyQuizUiState,
  stats: UserStatsEntity,
  onPlayAgain: () -> Unit,
  onBackToLobby: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val total = state.questions.size.coerceAtLeast(1)
  val percent = (state.correctCount * 100) / total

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
          contentDescription = "Piala Kuis Harian",
          modifier = Modifier.height(170.dp).clip(RoundedCornerShape(22.dp)),
          contentScale = ContentScale.Crop,
        )
        Text(
          text =
            if (state.isPracticeReplay) "Latihan ${state.selectedLevel.badgeText} Selesai! 🌟"
            else "Kuis ${state.selectedLevel.badgeText} Tuntas! 🎉",
          style = MaterialTheme.typography.headlineLarge,
          color = SunnyGoldDark,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "Skor: ${state.correctCount} / $total benar ($percent%)",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        StarCounterChip(stars = stats.totalStars)
        Text(
          text = "🔥 Streak Harian: ${stats.dailyStreak} Hari Berturut-turut!",
          style = MaterialTheme.typography.titleMedium,
          color = TangerineDark,
          textAlign = TextAlign.Center,
        )
        Text(
          text =
            when {
              state.isPracticeReplay -> "Mode latihan selesai — bintang harian hari ini sudah terkumpul."
              state.correctCount > 0 ->
                "+${state.correctCount} Bintang didapat dari jawaban benarmu! ⭐"
              else -> "Belum ada bintang tambahan kali ini. Coba lagi besok ya!"
            },
          style = MaterialTheme.typography.bodyLarge,
          color = if (!state.isPracticeReplay && state.correctCount > 0) MintDark else MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(4.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ToyButton(
            text = "Latihan Lagi",
            onClick = onPlayAgain,
            containerColor = SkyPrimary,
            icon = Icons.Rounded.Refresh,
            modifier = Modifier.weight(1f),
          )
          ToyButton(
            text = "Selesai",
            onClick = onBackToLobby,
            containerColor = MintPrimary,
            icon = Icons.Rounded.CheckCircle,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}
