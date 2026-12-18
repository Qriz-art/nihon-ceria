package com.example.ui.screens

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.model.DailyExamItem
import com.example.data.model.DailyExamSection
import com.example.data.model.JlptLevel
import com.example.ui.DAILY_EXAM_BREAK_SECONDS
import com.example.ui.DailyExamPhase
import com.example.ui.DailyExamUiState
import com.example.ui.components.LevelBadge
import com.example.ui.components.ToyButton
import com.example.ui.components.ToyCard
import com.example.ui.dailyExamSessionsFor
import com.example.ui.theme.BerryDark
import com.example.ui.theme.BerryLight
import com.example.ui.theme.BerryPrimary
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
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldDark
import com.example.ui.theme.SunnyGoldLight
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

private data class DailyExamPalette(val accent: Color, val soft: Color, val dark: Color)

private fun dailyExamPalette(level: JlptLevel): DailyExamPalette =
  when (level) {
    JlptLevel.N5 -> DailyExamPalette(MintPrimary, MintLight, MintDark)
    JlptLevel.N4 -> DailyExamPalette(SkyPrimary, SkyLight, SkyDark)
    JlptLevel.N3 -> DailyExamPalette(BerryPrimary, BerryLight, BerryDark)
    JlptLevel.N2 -> DailyExamPalette(IndigoPrimary, IndigoLight, IndigoDark)
    JlptLevel.N1 -> DailyExamPalette(CrimsonPrimary, CrimsonLight, CrimsonDark)
  }

private fun formatClock(totalSeconds: Int): String {
  val safe = totalSeconds.coerceAtLeast(0)
  return "%02d:%02d".format(safe / 60, safe % 60)
}

@Composable
fun DailyExamScreen(
  state: DailyExamUiState,
  nickname: String,
  isPremium: Boolean,
  availableQuestions: Int,
  streakDays: Int,
  lastScore: Int,
  isDoneToday: Boolean,
  onSelectLevel: (JlptLevel) -> Unit,
  onStartExam: () -> Unit,
  onSelectOption: (Int) -> Unit,
  onGoToQuestion: (Int) -> Unit,
  onStepQuestion: (Int) -> Unit,
  onFinishSession: () -> Unit,
  onSkipBreak: () -> Unit,
  onExitExam: () -> Unit,
  onPlayListeningFull: (DailyExamItem) -> Unit,
  onPlayListeningQuestion: (DailyExamItem) -> Unit,
  onPlayListeningOption: (DailyExamItem, Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  when (state.phase) {
    DailyExamPhase.LOBBY ->
      DailyExamLobby(
        state = state,
        isPremium = isPremium,
        availableQuestions = availableQuestions,
        streakDays = streakDays,
        lastScore = lastScore,
        isDoneToday = isDoneToday,
        onSelectLevel = onSelectLevel,
        onStartExam = onStartExam,
        modifier = modifier,
      )
    DailyExamPhase.EXAM ->
      DailyExamActive(
        state = state,
        onSelectOption = onSelectOption,
        onGoToQuestion = onGoToQuestion,
        onStepQuestion = onStepQuestion,
        onFinishSession = onFinishSession,
        onExitExam = onExitExam,
        onPlayListeningFull = onPlayListeningFull,
        onPlayListeningQuestion = onPlayListeningQuestion,
        onPlayListeningOption = onPlayListeningOption,
        modifier = modifier,
      )
    DailyExamPhase.BREAK ->
      DailyExamBreak(state = state, onSkip = onSkipBreak, modifier = modifier)
    DailyExamPhase.CERTIFICATE ->
      DailyExamCertificate(
        state = state,
        nickname = nickname,
        onExit = onExitExam,
        modifier = modifier,
      )
  }
}

@Composable
private fun DailyExamLobby(
  state: DailyExamUiState,
  isPremium: Boolean,
  availableQuestions: Int,
  streakDays: Int,
  lastScore: Int,
  isDoneToday: Boolean,
  onSelectLevel: (JlptLevel) -> Unit,
  onStartExam: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val level = state.selectedLevel
  val palette = dailyExamPalette(level)
  val sessions = remember(level) { dailyExamSessionsFor(level) }

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(BerryPrimary),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Timer,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(28.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Ujian Harian",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Simulasi JLPT penuh • pilih level N5-N1",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (streakDays > 0 || isDoneToday) {
        ToyCard(containerColor = SunnyGoldLight, lipColor = SunnyGold, cornerRadius = 20.dp) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = if (isDoneToday) "Ujian hari ini sudah selesai" else "Streak harian aktif",
              style = MaterialTheme.typography.titleMedium,
              color = SunnyGoldDark,
              modifier = Modifier.weight(1f),
            )
            Text(
              text = "$streakDays hari • skor terakhir $lastScore%",
              style = MaterialTheme.typography.labelLarge,
              color = SunnyGoldDark,
            )
          }
        }
      }

      if (!isPremium) {
        ToyCard(containerColor = BerryLight, lipColor = BerryPrimary, cornerRadius = 24.dp) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Lock,
              contentDescription = null,
              tint = BerryPrimary,
              modifier = Modifier.size(44.dp),
            )
            Text(
              text = "Ujian Harian adalah materi premium",
              style = MaterialTheme.typography.titleLarge,
              color = BerryDark,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "Aktifkan akun premium untuk membuka ujian N5-N1.",
              style = MaterialTheme.typography.bodyMedium,
              color = BerryDark,
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      Text(
        text = "Pilih Level",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        JlptLevel.entries.forEach { lvl ->
          val isSelected = lvl == level
          val chipPalette = dailyExamPalette(lvl)
          FilterChip(
            selected = isSelected,
            onClick = { onSelectLevel(lvl) },
            label = { Text(lvl.badgeText, style = MaterialTheme.typography.labelLarge) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = chipPalette.accent,
                selectedLabelColor = Color.White,
              ),
            modifier = Modifier.testTag("daily_exam_level_${lvl.name.lowercase()}"),
          )
        }
      }

      ToyCard(
        containerColor = palette.soft,
        lipColor = palette.accent,
        cornerRadius = 24.dp,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            LevelBadge(
              text = level.badgeText,
              bgColor = palette.accent,
              textColor = Color.White,
            )
            Text(
              text = "Struktur Ujian ${level.badgeText}",
              style = MaterialTheme.typography.titleMedium,
              color = palette.dark,
            )
          }
          sessions.forEachIndexed { index, session ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Sesi ${index + 1}: ${session.title}",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.dark,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = "${session.durationMinutes} menit • ±${session.questionCount} soal",
                style = MaterialTheme.typography.labelMedium,
                color = palette.dark,
              )
            }
          }
          Text(
            text = "Jeda ${DAILY_EXAM_BREAK_SECONDS} detik antar sesi. Waktu berjalan otomatis.",
            style = MaterialTheme.typography.labelMedium,
            color = palette.dark.copy(alpha = 0.8f),
          )
        }
      }

      Text(
        text =
          if (availableQuestions > 0) "$availableQuestions soal ${level.badgeText} tersedia"
          else "Soal ${level.badgeText} belum termuat - tarik materi premium dulu",
        style = MaterialTheme.typography.labelLarge,
        color = if (availableQuestions > 0) palette.dark else SunnyGoldDark,
      )

      ToyButton(
        text =
          if (isDoneToday) "Ulangi Ujian ${level.badgeText} (Latihan)" else "Mulai Ujian ${level.badgeText}",
        onClick = onStartExam,
        enabled = isPremium,
        containerColor = palette.accent,
        icon = Icons.Rounded.PlayArrow,
        modifier = Modifier.fillMaxWidth(),
        testTag = "daily_exam_start",
      )
    }
  }
}

@Composable
private fun DailyExamActive(
  state: DailyExamUiState,
  onSelectOption: (Int) -> Unit,
  onGoToQuestion: (Int) -> Unit,
  onStepQuestion: (Int) -> Unit,
  onFinishSession: () -> Unit,
  onExitExam: () -> Unit,
  onPlayListeningFull: (DailyExamItem) -> Unit,
  onPlayListeningQuestion: (DailyExamItem) -> Unit,
  onPlayListeningOption: (DailyExamItem, Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val session = state.currentSession ?: return
  val question = state.currentQuestion ?: return
  val palette = dailyExamPalette(state.selectedLevel)
  var showExitDialog by remember { mutableStateOf(false) }
  val selected = state.selectedAnswers[state.currentIndex]

  BackHandler { showExitDialog = true }

  if (showExitDialog) {
    AlertDialog(
      onDismissRequest = { showExitDialog = false },
      title = { Text("Keluar dari ujian?") },
      text = { Text("Jawaban dan waktu sesi ini akan hilang. Ujian bisa dimulai ulang dari awal.") },
      confirmButton = {
        TextButton(
          onClick = {
            showExitDialog = false
            onExitExam()
          }
        ) {
          Text("Keluar")
        }
      },
      dismissButton = {
        TextButton(onClick = { showExitDialog = false }) { Text("Lanjut Ujian") }
      },
    )
  }

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        IconButton(
          onClick = { showExitDialog = true },
          modifier = Modifier.testTag("daily_exam_exit"),
        ) {
          Icon(Icons.Rounded.Close, contentDescription = "Keluar ujian")
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Sesi ${state.sessionIndex + 1}/${state.sessions.size}: ${session.spec.title}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
          )
          Text(
            text = "Soal ${state.currentIndex + 1} / ${session.questions.size}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Surface(shape = RoundedCornerShape(14.dp), color = palette.soft) {
          Text(
            text = formatClock(state.remainingSeconds),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = palette.dark,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }

      LinearProgressIndicator(
        progress = { (state.currentIndex + 1f) / session.questions.size.coerceAtLeast(1) },
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
        color = palette.accent,
        trackColor = palette.soft,
      )

      ToyCard(
        containerColor = MaterialTheme.colorScheme.surface,
        lipColor = palette.accent,
        cornerRadius = 24.dp,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (question.instructionJp.isNotBlank()) {
            Text(
              text = question.instructionJp,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          if (question.passageJp.isNotBlank()) {
            Surface(shape = RoundedCornerShape(14.dp), color = palette.soft) {
              Text(
                text = question.passageJp,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.dark,
                modifier = Modifier.fillMaxWidth().padding(12.dp),
              )
            }
          }
          Text(
            text = question.promptJp,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )

          if (question.section == DailyExamSection.LISTENING) {
            Surface(shape = RoundedCornerShape(14.dp), color = palette.soft) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = "Audio soal mendengarkan",
                  style = MaterialTheme.typography.labelLarge,
                  color = palette.dark,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  ToyButton(
                    text = "Putar Semua",
                    onClick = { onPlayListeningFull(question) },
                    containerColor = palette.accent,
                    icon = Icons.Rounded.PlayArrow,
                    testTag = "daily_exam_play_full",
                  )
                  ToyButton(
                    text = "Pertanyaan",
                    onClick = { onPlayListeningQuestion(question) },
                    containerColor = SkyPrimary,
                    testTag = "daily_exam_play_question",
                  )
                }
              }
            }
          }

          question.options.forEachIndexed { index, optionText ->
            val isSelected = selected == index
            val letter = listOf("A", "B", "C", "D").getOrElse(index) { "${index + 1}" }
            ToyCard(
              containerColor =
                if (isSelected) palette.soft else MaterialTheme.colorScheme.surface,
              lipColor = if (isSelected) palette.accent else SkyLight,
              cornerRadius = 18.dp,
              onClick = { onSelectOption(index) },
              testTag = "daily_exam_option_$index",
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(30.dp)
                      .clip(RoundedCornerShape(9.dp))
                      .background(if (isSelected) palette.accent else palette.soft),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = letter,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isSelected) Color.White else palette.dark,
                  )
                }
                Text(
                  text = optionText,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f),
                )
                if (question.section == DailyExamSection.LISTENING) {
                  IconButton(onClick = { onPlayListeningOption(question, index) }) {
                    Icon(
                      imageVector = Icons.Rounded.PlayArrow,
                      contentDescription = "Putar pilihan ${letter}",
                      tint = palette.accent,
                    )
                  }
                }
              }
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        ToyButton(
          text = "Sebelumnya",
          onClick = { onStepQuestion(-1) },
          containerColor = SkyPrimary,
          icon = Icons.AutoMirrored.Rounded.ArrowBack,
          modifier = Modifier.weight(1f),
          testTag = "daily_exam_prev",
        )
        ToyButton(
          text = "Berikutnya",
          onClick = { onStepQuestion(1) },
          containerColor = SkyPrimary,
          icon = Icons.AutoMirrored.Rounded.ArrowForward,
          modifier = Modifier.weight(1f),
          testTag = "daily_exam_next",
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        session.questions.indices.forEach { idx ->
          val answered = state.selectedAnswers.containsKey(idx)
          val isCurrent = idx == state.currentIndex
          Surface(
            shape = RoundedCornerShape(10.dp),
            color =
              when {
                isCurrent -> palette.accent
                answered -> palette.soft
                else -> MaterialTheme.colorScheme.surface
              },
            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.6f)),
            onClick = { onGoToQuestion(idx) },
            modifier = Modifier.size(36.dp).testTag("daily_exam_nav_$idx"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = "${idx + 1}",
                style = MaterialTheme.typography.labelMedium,
                color = if (isCurrent) Color.White else palette.dark,
              )
            }
          }
        }
      }

      ToyButton(
        text = if (state.sessionIndex >= state.sessions.lastIndex) "Selesai & Lihat Skor" else "Selesai Sesi Ini",
        onClick = onFinishSession,
        containerColor = BerryPrimary,
        icon = Icons.AutoMirrored.Rounded.ArrowForward,
        modifier = Modifier.fillMaxWidth(),
        testTag = "daily_exam_finish_session",
      )
    }
  }
}

@Composable
private fun DailyExamBreak(
  state: DailyExamUiState,
  onSkip: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val nextSession = state.sessions.getOrNull(state.sessionIndex + 1)
  Column(
    modifier = modifier.fillMaxSize().padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    ToyCard(
      modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
      containerColor = SkyLight,
      lipColor = SkyPrimary,
      cornerRadius = 28.dp,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Jeda Sebentar",
          style = MaterialTheme.typography.headlineSmall,
          color = SkyDark,
        )
        Text(
          text = formatClock(state.breakRemainingSeconds),
          fontSize = 56.sp,
          fontWeight = FontWeight.ExtraBold,
          color = SkyPrimary,
        )
        if (nextSession != null) {
          Text(
            text = "Berikutnya: ${nextSession.spec.title} (${nextSession.spec.durationMinutes} menit)",
            style = MaterialTheme.typography.bodyLarge,
            color = SkyDark,
            textAlign = TextAlign.Center,
          )
        }
        ToyButton(
          text = "Lewati Jeda",
          onClick = onSkip,
          containerColor = SkyPrimary,
          icon = Icons.Rounded.PlayArrow,
          modifier = Modifier.fillMaxWidth(),
          testTag = "daily_exam_skip_break",
        )
      }
    }
  }
}

@Composable
private fun DailyExamCertificate(
  state: DailyExamUiState,
  nickname: String,
  onExit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val graphicsLayer = rememberGraphicsLayer()
  val palette = dailyExamPalette(state.selectedLevel)
  val totalCorrect = state.totalCorrect
  val totalQuestions = state.totalQuestions
  val percent = if (totalQuestions > 0) totalCorrect * 100 / totalQuestions else 0
  val finishedLabel =
    remember(state.finishedAtMillis) {
      SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id", "ID"))
        .format(Date(if (state.finishedAtMillis > 0) state.finishedAtMillis else System.currentTimeMillis()))
    }

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Box(
      modifier =
        Modifier.widthIn(max = 560.dp)
          .fillMaxWidth()
          .drawWithContent {
            graphicsLayer.record { this@drawWithContent.drawContent() }
            drawLayer(graphicsLayer)
          }
    ) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(3.dp, palette.accent),
        shadowElevation = 6.dp,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(22.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "SERTIFIKAT",
            style = MaterialTheme.typography.labelLarge,
            letterSpacing = 4.sp,
            color = palette.accent,
          )
          Text(
            text = "Ujian Harian JLPT ${state.selectedLevel.badgeText}",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF2B2B2B),
            textAlign = TextAlign.Center,
          )
          Text(
            text = "Diberikan kepada",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF666666),
          )
          Text(
            text = nickname.ifBlank { "Pengguna" },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = palette.dark,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "atas penyelesaian simulasi ujian harian bahasa Jepang",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF666666),
            textAlign = TextAlign.Center,
          )

          Surface(shape = RoundedCornerShape(14.dp), color = palette.soft) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              state.sessionResults.forEach { result ->
                Row(modifier = Modifier.fillMaxWidth()) {
                  Text(
                    text = result.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.dark,
                    modifier = Modifier.weight(1f),
                  )
                  Text(
                    text = "${result.correct}/${result.total}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.dark,
                  )
                }
              }
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = palette.accent,
              modifier = Modifier.size(28.dp),
            )
            Text(
              text = "Skor Total: $totalCorrect/$totalQuestions ($percent%)",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF2B2B2B),
            )
          }

          Text(
            text = "Diselesaikan: $finishedLabel",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF666666),
          )
          Text(
            text = "Nihongo Ceria • Aplikasi Belajar Bahasa Jepang",
            style = MaterialTheme.typography.labelMedium,
            color = palette.accent,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }

    Row(
      modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      ToyButton(
        text = "Simpan",
        onClick = {
          scope.launch {
            val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
            val message = saveCertificate(context, bitmap)
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
          }
        },
        containerColor = MintPrimary,
        icon = Icons.Rounded.Save,
        modifier = Modifier.weight(1f),
        testTag = "daily_exam_save",
      )
      ToyButton(
        text = "Bagikan",
        onClick = {
          scope.launch {
            val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
            shareCertificate(context, bitmap)
          }
        },
        containerColor = SkyPrimary,
        icon = Icons.Rounded.Share,
        modifier = Modifier.weight(1f),
        testTag = "daily_exam_share",
      )
    }

    ToyButton(
      text = "Selesai",
      onClick = onExit,
      containerColor = BerryPrimary,
      modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
      testTag = "daily_exam_close",
    )
  }
}

private fun saveCertificate(context: Context, bitmap: Bitmap): String {
  val fileName = "sertifikat_ujian_${System.currentTimeMillis()}.png"
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
    val values =
      ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        put(
          MediaStore.Images.Media.RELATIVE_PATH,
          "${Environment.DIRECTORY_PICTURES}/Nihongo Ceria",
        )
      }
    val resolver = context.contentResolver
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
    if (uri != null) {
      resolver.openOutputStream(uri)?.use { stream ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
      }
      return "Sertifikat disimpan ke Galeri"
    }
  }
  val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.cacheDir, "Sertifikat")
  dir.mkdirs()
  val file = File(dir, fileName)
  file.outputStream().use { stream -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream) }
  return "Sertifikat disimpan: ${file.absolutePath}"
}

private fun shareCertificate(context: Context, bitmap: Bitmap) {
  val dir = File(context.cacheDir, "certificates").apply { mkdirs() }
  val file = File(dir, "sertifikat_ujian_${System.currentTimeMillis()}.png")
  file.outputStream().use { stream -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream) }
  val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
  val intent =
    Intent(Intent.ACTION_SEND).apply {
      type = "image/png"
      putExtra(Intent.EXTRA_STREAM, uri)
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
  context.startActivity(Intent.createChooser(intent, "Bagikan sertifikat"))
}
