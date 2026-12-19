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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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

      if (streakDays > 0 || isDoneToday) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          color = SunnyGoldLight,
          border = BorderStroke(1.dp, SunnyGold.copy(alpha = 0.55f)),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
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
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          color = BerryLight,
          border = BorderStroke(1.dp, BerryPrimary.copy(alpha = 0.45f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Lock,
              contentDescription = null,
              tint = BerryPrimary,
              modifier = Modifier.size(36.dp),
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
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        JlptLevel.entries.forEach { lvl ->
          val isSelected = lvl == level
          val chipPalette = dailyExamPalette(lvl)
          Surface(
            modifier =
              Modifier.weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { onSelectLevel(lvl) }
                .testTag("daily_exam_level_${lvl.name.lowercase()}"),
            shape = RoundedCornerShape(14.dp),
            color = if (isSelected) chipPalette.accent else MaterialTheme.colorScheme.surface,
            border =
              BorderStroke(
                1.5.dp,
                if (isSelected) chipPalette.accent else MaterialTheme.colorScheme.outline,
              ),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = lvl.badgeText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
              color = MaterialTheme.colorScheme.onSurface,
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
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = "${session.durationMinutes} menit • ±${session.questionCount} soal",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Text(
            text = "Jeda ${DAILY_EXAM_BREAK_SECONDS} detik antar sesi. Waktu berjalan otomatis.",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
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
  val total = session.questions.size.coerceAtLeast(1)
  val answeredCount = state.selectedAnswers.size
  val progress = (state.currentIndex + 1).toFloat() / total
  val stripState = rememberLazyListState()

  LaunchedEffect(state.currentIndex) {
    stripState.animateScrollToItem((state.currentIndex - 2).coerceAtLeast(0))
  }

  BackHandler { showExitDialog = true }

  if (showExitDialog) {
    AlertDialog(
      onDismissRequest = { showExitDialog = false },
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
            showExitDialog = false
            onExitExam()
          },
          modifier = Modifier.testTag("daily_exam_exit_confirm"),
        ) {
          Text("終了する", color = CrimsonPrimary, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showExitDialog = false }) {
          Text("つづける", fontWeight = FontWeight.Bold)
        }
      },
    )
  }

  Column(modifier = modifier.fillMaxSize()) {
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
          onClick = { showExitDialog = true },
          modifier = Modifier.testTag("daily_exam_exit"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Keluar ujian",
          )
        }
        Text(
          text = "${state.selectedLevel.badgeText} 日本語模擬試験",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        val urgent = state.remainingSeconds <= 60
        Surface(
          shape = RoundedCornerShape(50),
          color = if (urgent) CrimsonLight else palette.soft,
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
              tint = if (urgent) CrimsonPrimary else palette.accent,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = formatClock(state.remainingSeconds),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = if (urgent) CrimsonPrimary else palette.dark,
            )
          }
        }
      }
    }

    Column(
      modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "問 ${state.currentIndex + 1} / $total",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Sesi ${state.sessionIndex + 1}/${state.sessions.size}: ${session.spec.title}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Text(
            text = "解答 $answeredCount/$total",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        LinearProgressIndicator(
          progress = { progress },
          modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
          color = palette.accent,
          trackColor = palette.soft,
          strokeCap = StrokeCap.Round,
        )

        LazyRow(
          state = stripState,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          contentPadding = PaddingValues(vertical = 2.dp),
        ) {
          itemsIndexed(session.questions) { idx, _ ->
            val isCurrent = idx == state.currentIndex
            val isAnswered = state.selectedAnswers.containsKey(idx)
            Surface(
              modifier =
                Modifier.size(36.dp)
                  .clip(CircleShape)
                  .clickable { onGoToQuestion(idx) }
                  .testTag("daily_exam_nav_$idx"),
              shape = CircleShape,
              color =
                when {
                  isCurrent -> palette.accent
                  isAnswered -> palette.soft
                  else -> MaterialTheme.colorScheme.surface
                },
              border =
                BorderStroke(
                  width = if (isCurrent) 2.dp else 1.dp,
                  color =
                    if (isCurrent || isAnswered) palette.accent
                    else MaterialTheme.colorScheme.outlineVariant,
                ),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = "${idx + 1}",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = if (isCurrent) Color.White else palette.dark,
                )
              }
            }
          }
        }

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
            if (question.instructionJp.isNotBlank()) {
              Text(
                text = question.instructionJp,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            if (question.passageJp.isNotBlank()) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.soft.copy(alpha = 0.45f),
              ) {
                Text(
                  text = question.passageJp,
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.fillMaxWidth().padding(12.dp),
                )
              }
            }

            Text(
              text = question.promptJp,
              fontSize = 20.sp,
              lineHeight = 32.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            )

            if (question.section == DailyExamSection.LISTENING) {
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                  onClick = { onPlayListeningFull(question) },
                  shape = RoundedCornerShape(50),
                  color = palette.soft,
                  contentColor = palette.dark,
                  modifier = Modifier.testTag("daily_exam_play_full"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.PlayArrow,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                    Text("全再生", style = MaterialTheme.typography.labelLarge)
                  }
                }
                Surface(
                  onClick = { onPlayListeningQuestion(question) },
                  shape = RoundedCornerShape(50),
                  color = palette.soft,
                  contentColor = palette.dark,
                  modifier = Modifier.testTag("daily_exam_play_question"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.PlayArrow,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                    Text("質問", style = MaterialTheme.typography.labelLarge)
                  }
                }
              }
            }
          }
        }

        question.options.forEachIndexed { index, optionText ->
          val isSelected = selected == index
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onSelectOption(index) }
                .testTag("daily_exam_option_$index"),
            shape = RoundedCornerShape(14.dp),
            color = if (isSelected) palette.soft else MaterialTheme.colorScheme.surface,
            border =
              BorderStroke(
                width = if (isSelected) 2.dp else 1.dp,
                color =
                  if (isSelected) palette.accent else MaterialTheme.colorScheme.outlineVariant,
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
                    .background(if (isSelected) palette.accent else palette.soft),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "${index + 1}",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = if (isSelected) Color.White else palette.dark,
                )
              }
              Text(
                text = optionText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                lineHeight = 26.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
              )
              if (question.section == DailyExamSection.LISTENING) {
                IconButton(onClick = { onPlayListeningOption(question, index) }) {
                  Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Putar pilihan ${index + 1}",
                    tint = palette.accent,
                  )
                }
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (state.currentIndex > 0) {
            ToyButton(
              text = "まえへ",
              onClick = { onStepQuestion(-1) },
              containerColor = palette.dark,
              icon = Icons.AutoMirrored.Rounded.ArrowBack,
              modifier = Modifier.weight(1f),
              testTag = "daily_exam_prev",
            )
          }
          if (state.currentIndex < total - 1) {
            ToyButton(
              text = "つぎへ",
              onClick = { onStepQuestion(1) },
              containerColor = palette.accent,
              icon = Icons.AutoMirrored.Rounded.ArrowForward,
              modifier = Modifier.weight(1f),
              testTag = "daily_exam_next",
            )
          } else {
            ToyButton(
              text = "終了",
              onClick = onFinishSession,
              containerColor = MintPrimary,
              icon = Icons.Rounded.CheckCircle,
              modifier = Modifier.weight(1f),
              testTag = "daily_exam_finish_session",
            )
          }
        }

        if (state.currentIndex < total - 1 && answeredCount == total) {
          ToyButton(
            text = "終了",
            onClick = onFinishSession,
            containerColor = MintPrimary,
            icon = Icons.Rounded.CheckCircle,
            modifier = Modifier.fillMaxWidth(),
            testTag = "daily_exam_finish_session",
          )
        }

        Spacer(Modifier.height(8.dp))
      }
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
    Surface(
      modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Jeda Sebentar",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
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
            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
