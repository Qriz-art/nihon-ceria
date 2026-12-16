package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.JlptLevel
import com.example.data.model.KanjiItem
import com.example.ui.KanjiWriteTestQuestion
import com.example.ui.KanjiWriteTestUiState
import com.example.ui.components.KanjiStrokeEngine
import com.example.ui.components.LevelBadge
import com.example.ui.components.SpeakAudioButton
import com.example.ui.components.StrokePoint
import com.example.ui.components.ToyButton
import com.example.ui.components.ToyCard
import com.example.ui.theme.BerryDark
import com.example.ui.theme.BerryLight
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CoralLight
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.IndigoDark
import com.example.ui.theme.IndigoLight
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.MintDark
import com.example.ui.theme.MintLight
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SkyDark
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldDark
import com.example.ui.theme.SunnyGoldLight
import com.example.ui.theme.TangerineDark
import com.example.ui.theme.TangerineLight
import com.example.ui.theme.TangerinePrimary

private data class WriteTestPalette(
  val bg: Color,
  val accent: Color,
  val dark: Color,
)

private fun writeTestPalette(level: JlptLevel): WriteTestPalette =
  when (level) {
    JlptLevel.N5 -> WriteTestPalette(MintLight, MintPrimary, MintDark)
    JlptLevel.N4 -> WriteTestPalette(SkyLight, SkyPrimary, SkyDark)
    JlptLevel.N3 -> WriteTestPalette(BerryLight, BerryPrimary, BerryDark)
    JlptLevel.N2 -> WriteTestPalette(IndigoLight, IndigoPrimary, IndigoDark)
    JlptLevel.N1 -> WriteTestPalette(CrimsonLight, CrimsonPrimary, CrimsonDark)
  }

private data class DrawnStroke(
  val points: List<StrokePoint>,
  val color: Color,
)

@Composable
fun KanjiWriteTestScreen(
  state: KanjiWriteTestUiState,
  allKanji: List<KanjiItem>,
  onBackToHome: () -> Unit,
  onStartLevel: (JlptLevel) -> Unit,
  onSubmitAttempt: (List<List<StrokePoint>>) -> Unit,
  onToggleOverlay: (Boolean) -> Unit,
  onNextQuestion: () -> Unit,
  onExitSession: () -> Unit,
  onSpeak: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val selectedLevel = state.selectedLevel

  when {
    state.isActive && state.isFinished && selectedLevel != null -> {
      BackHandler { onExitSession() }
      KanjiWriteTestSummaryView(
        level = selectedLevel,
        state = state,
        onRetake = { onStartLevel(selectedLevel) },
        onChooseOtherLevel = onExitSession,
        modifier = modifier,
      )
    }
    state.isActive && selectedLevel != null -> {
      BackHandler { onExitSession() }
      ActiveKanjiWriteTestView(
        level = selectedLevel,
        state = state,
        onSubmitAttempt = onSubmitAttempt,
        onToggleOverlay = onToggleOverlay,
        onNextQuestion = onNextQuestion,
        onExitSession = onExitSession,
        onSpeak = onSpeak,
        modifier = modifier,
      )
    }
    else -> {
      BackHandler { onBackToHome() }
      KanjiWriteTestLevelPickerView(
        allKanji = allKanji,
        onBackToHome = onBackToHome,
        onStartLevel = onStartLevel,
        modifier = modifier,
      )
    }
  }
}

@Composable
private fun KanjiWriteTestLevelPickerView(
  allKanji: List<KanjiItem>,
  onBackToHome: () -> Unit,
  onStartLevel: (JlptLevel) -> Unit,
  modifier: Modifier = Modifier,
) {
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
          onClick = onBackToHome,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("write_test_back_home"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Kembali ke Beranda",
          )
        }
        Text(
          text = "Tes Menulis Kanji",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      item {
        Column(
          modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          ToyCard(
            containerColor = SunnyGoldLight,
            lipColor = SunnyGold,
            cornerRadius = 24.dp,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(SunnyGoldDark),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Draw,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(28.dp),
                )
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = "Uji Ingatan Menulis Kanji",
                  style = MaterialTheme.typography.titleMedium,
                  color = SunnyGoldDark,
                )
                Text(
                  text =
                    "Pilih level N5–N1. Kamu hanya diberi bacaan Kana & Romaji — tulis Kanjinya di kanvas kosong, lalu cocokkan dengan overlay asli!",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color(0xFF543C00),
                )
              }
            }
          }

          Text(
            text = "Pilih Level JLPT (10 Soal Acak)",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }
      }

      items(JlptLevel.entries) { level ->
        val palette = writeTestPalette(level)
        val count = allKanji.count { it.level == level }
        Box(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
          ToyCard(
            containerColor = palette.bg,
            lipColor = palette.accent,
            cornerRadius = 22.dp,
            onClick = { onStartLevel(level) },
            testTag = "write_test_level_${level.name.lowercase()}",
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(54.dp).clip(RoundedCornerShape(16.dp)).background(palette.accent),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = level.badgeText,
                  style = MaterialTheme.typography.headlineSmall,
                  fontWeight = FontWeight.ExtraBold,
                  color = Color.White,
                )
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = "${level.label} • ${level.subtitle}",
                  style = MaterialTheme.typography.titleMedium,
                  color = palette.dark,
                )
                Text(
                  text = "10 soal acak dari $count Kanji",
                  style = MaterialTheme.typography.bodyMedium,
                  color = palette.dark.copy(alpha = 0.85f),
                )
              }
              Box(
                modifier =
                  Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(palette.accent),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.PlayArrow,
                  contentDescription = "Mulai Tes Menulis ${level.badgeText}",
                  tint = Color.White,
                )
              }
            }
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun ActiveKanjiWriteTestView(
  level: JlptLevel,
  state: KanjiWriteTestUiState,
  onSubmitAttempt: (List<List<StrokePoint>>) -> Unit,
  onToggleOverlay: (Boolean) -> Unit,
  onNextQuestion: () -> Unit,
  onExitSession: () -> Unit,
  onSpeak: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val question = state.questions.getOrNull(state.currentIndex) ?: return
  val palette = writeTestPalette(level)
  val totalQ = state.questions.size.coerceAtLeast(1)
  val progress = (state.currentIndex + 1).toFloat() / totalQ

  val strokes = remember(state.questions, state.currentIndex) { mutableStateListOf<DrawnStroke>() }
  var currentPoints by remember(state.questions, state.currentIndex) { mutableStateOf<List<StrokePoint>>(emptyList()) }
  val inkPalette = listOf(InkDark, CoralPrimary, SkyPrimary, MintPrimary, BerryPrimary)
  var selectedColor by remember { mutableStateOf(InkDark) }

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Top Session Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(
          onClick = onExitSession,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("write_test_exit_button"),
        ) {
          Icon(Icons.Rounded.Close, contentDescription = "Keluar tes menulis")
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          LevelBadge(text = level.badgeText, bgColor = palette.accent, textColor = Color.White)
          Text(
            text = "Soal ${state.currentIndex + 1} / $totalQ",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }
        LevelBadge(
          text = "Lulus ${state.attempts.count { it.result.passed }}",
          bgColor = MintLight,
          textColor = MintDark,
        )
      }

      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)),
        color = palette.accent,
        trackColor = palette.bg,
        strokeCap = StrokeCap.Round,
      )

      // Kana + Romaji Prompt Card (NO Kanji character or meaning before checking!)
      KanaRomajiPromptCard(
        question = question,
        accentColor = palette.accent,
        bgColor = palette.bg,
        darkColor = palette.dark,
        onSpeak = onSpeak,
      )

      // Canvas Header / Controls
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (!state.hasCheckedCurrent) {
          Text(
            text = "Tulis Kanji di sini (${strokes.size} goresan)",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallCanvasActionButton(
              icon = Icons.AutoMirrored.Rounded.Undo,
              label = "Undo",
              bg = SkyLight,
              fg = SkyDark,
              enabled = strokes.isNotEmpty(),
              onClick = {
                if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex)
              },
              testTag = "write_test_undo_button",
            )
            SmallCanvasActionButton(
              icon = Icons.Rounded.DeleteSweep,
              label = "Hapus",
              bg = TangerineLight,
              fg = CoralPrimary,
              enabled = strokes.isNotEmpty(),
              onClick = {
                strokes.clear()
                currentPoints = emptyList()
              },
              testTag = "write_test_clear_button",
            )
          }
        } else {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Visibility,
              contentDescription = null,
              tint = MintDark,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = "Bandingkan dengan Kanji Asli",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (state.showOverlay) MintLight else MaterialTheme.colorScheme.surfaceVariant,
            border =
              BorderStroke(
                1.dp,
                if (state.showOverlay) MintPrimary else MaterialTheme.colorScheme.outline,
              ),
          ) {
            Row(
              modifier =
                Modifier.clickable { onToggleOverlay(!state.showOverlay) }
                  .padding(start = 10.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "Overlay",
                style = MaterialTheme.typography.labelMedium,
                color = if (state.showOverlay) MintDark else MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Switch(
                checked = state.showOverlay,
                onCheckedChange = onToggleOverlay,
                colors =
                  SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = MintPrimary,
                  ),
                modifier = Modifier.testTag("write_test_overlay_switch"),
              )
            }
          }
        }
      }

      // Blank Canvas + Post-Check Reference Overlay
      WriteTestDrawingCanvas(
        questionKey = "${question.kanji.id}_${state.currentIndex}",
        strokePaths = question.strokePaths,
        showReferenceOverlay = state.hasCheckedCurrent && state.showOverlay,
        isLocked = state.hasCheckedCurrent,
        strokes = strokes,
        currentPoints = currentPoints,
        selectedColor = selectedColor,
        onStartDraw = { pt -> currentPoints = listOf(pt) },
        onMoveDraw = { pt -> currentPoints = currentPoints + pt },
        onEndDraw = {
          if (currentPoints.isNotEmpty()) {
            strokes.add(DrawnStroke(currentPoints, selectedColor))
            currentPoints = emptyList()
          }
        },
        onCancelDraw = { currentPoints = emptyList() },
      )

      if (!state.hasCheckedCurrent) {
        // Ink Color Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        ) {
          inkPalette.forEachIndexed { idx, color ->
            val isSelected = selectedColor == color
            Box(
              modifier =
                Modifier.size(34.dp)
                  .minimumInteractiveComponentSize()
                  .clip(CircleShape)
                  .background(color)
                  .border(
                    width = if (isSelected) 3.dp else 1.5.dp,
                    color = if (isSelected) SunnyGold else Color.Transparent,
                    shape = CircleShape,
                  )
                  .clickable { selectedColor = color }
                  .testTag("write_test_ink_$idx")
            )
          }
        }

        ToyButton(
          text = "Cocokkan Tulisan",
          onClick = { onSubmitAttempt(strokes.map { it.points }) },
          containerColor = palette.accent,
          enabled = strokes.isNotEmpty(),
          icon = Icons.Rounded.CheckCircle,
          modifier = Modifier.fillMaxWidth(),
          testTag = "write_test_check_button",
        )
      } else {
        val result = state.currentResult
        if (result != null) {
          val (bannerBg, bannerBorder, bannerTitleColor) =
            when {
              result.scorePercent >= 85 -> Triple(MintLight, MintPrimary, MintDark)
              result.passed -> Triple(SkyLight, SkyPrimary, SkyDark)
              else -> Triple(SunnyGoldLight, SunnyGold, SunnyGoldDark)
            }

          Surface(
            shape = RoundedCornerShape(22.dp),
            color = bannerBg,
            border = BorderStroke(1.5.dp, bannerBorder),
            modifier = Modifier.testTag("write_test_result_banner"),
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
                  text = result.feedbackTitle,
                  style = MaterialTheme.typography.titleMedium,
                  color = bannerTitleColor,
                  modifier = Modifier.weight(1f),
                )
                LevelBadge(
                  text = "Skor ${result.scorePercent}%",
                  bgColor = bannerBorder,
                  textColor = Color.White,
                )
              }
              Text(
                text = result.feedbackDetail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LevelBadge(
                  text = "Kemiripan ${result.coveragePercent}%",
                  bgColor = Color.White.copy(alpha = 0.8f),
                  textColor = bannerTitleColor,
                )
                LevelBadge(
                  text = "Ketepatan ${result.precisionPercent}%",
                  bgColor = Color.White.copy(alpha = 0.8f),
                  textColor = bannerTitleColor,
                )
              }
            }
          }

          // Revealed Kanji Answer Card
          ToyCard(
            containerColor = MaterialTheme.colorScheme.surface,
            lipColor = palette.bg,
            cornerRadius = 22.dp,
            testTag = "write_test_answer_reveal_card",
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(72.dp).clip(RoundedCornerShape(18.dp)).background(palette.bg),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = question.kanji.kanji,
                  fontSize = 42.sp,
                  fontWeight = FontWeight.Bold,
                  color = palette.dark,
                )
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = question.kanji.meaningId,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  LevelBadge(
                    text = "${question.kanji.strokeCount} goresan",
                    bgColor = palette.bg,
                    textColor = palette.dark,
                  )
                }
                Text(
                  text =
                    "Contoh: ${question.kanji.exampleWord} (${question.kanji.exampleReading}) = ${question.kanji.exampleMeaningId}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              SpeakAudioButton(
                onClick = { onSpeak(question.kanji.exampleWord) },
                accentColor = palette.accent,
                testTag = "write_test_speak_answer_button",
              )
            }
          }
        }

        ToyButton(
          text =
            if (state.currentIndex + 1 >= totalQ) "Lihat Skor Akhir" else "Soal Berikutnya",
          onClick = onNextQuestion,
          containerColor = BerryPrimary,
          icon = Icons.AutoMirrored.Rounded.ArrowForward,
          modifier = Modifier.fillMaxWidth(),
          testTag = "write_test_next_button",
        )
      }

      Spacer(Modifier.height(16.dp))
    }
  }
}

@Composable
private fun KanaRomajiPromptCard(
  question: KanjiWriteTestQuestion,
  accentColor: Color,
  bgColor: Color,
  darkColor: Color,
  onSpeak: (String) -> Unit,
) {
  ToyCard(
    containerColor = MaterialTheme.colorScheme.surface,
    lipColor = bgColor,
    cornerRadius = 24.dp,
    testTag = "write_test_prompt_card",
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Tulis Kanji dari bacaan Kana & Romaji berikut:",
          style = MaterialTheme.typography.labelLarge,
          color = accentColor,
        )

        if (!question.onyomiKana.isNullOrBlank()) {
          ReadingPillRow(
            tag = "On'yomi",
            kana = question.onyomiKana,
            romaji = question.onyomiRomaji.orEmpty(),
            bgColor = bgColor,
            darkColor = darkColor,
          )
        }
        if (!question.kunyomiKana.isNullOrBlank()) {
          ReadingPillRow(
            tag = "Kun'yomi",
            kana = question.kunyomiKana,
            romaji = question.kunyomiRomaji.orEmpty(),
            bgColor = SunnyGoldLight,
            darkColor = SunnyGoldDark,
          )
        }
        if (question.onyomiKana.isNullOrBlank() && question.kunyomiKana.isNullOrBlank()) {
          ReadingPillRow(
            tag = "Bacaan",
            kana = question.fallbackReadingKana,
            romaji = question.fallbackReadingRomaji,
            bgColor = bgColor,
            darkColor = darkColor,
          )
        }
      }

      SpeakAudioButton(
        onClick = { onSpeak(question.speakReading) },
        accentColor = accentColor,
        testTag = "write_test_speak_prompt_button",
      )
    }
  }
}

@Composable
private fun ReadingPillRow(
  tag: String,
  kana: String,
  romaji: String,
  bgColor: Color,
  darkColor: Color,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = bgColor.copy(alpha = 0.72f),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = tag,
        style = MaterialTheme.typography.labelSmall,
        color = darkColor.copy(alpha = 0.8f),
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = kana,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = darkColor,
      )
      Text(
        text = romaji,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun SmallCanvasActionButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  bg: Color,
  fg: Color,
  enabled: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = if (enabled) bg else MaterialTheme.colorScheme.surfaceVariant,
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(14.dp))
        .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (enabled) fg else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = if (enabled) fg else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
      )
    }
  }
}

@Composable
private fun WriteTestDrawingCanvas(
  questionKey: String,
  strokePaths: List<String>,
  showReferenceOverlay: Boolean,
  isLocked: Boolean,
  strokes: List<DrawnStroke>,
  currentPoints: List<StrokePoint>,
  selectedColor: Color,
  onStartDraw: (StrokePoint) -> Unit,
  onMoveDraw: (StrokePoint) -> Unit,
  onEndDraw: () -> Unit,
  onCancelDraw: () -> Unit,
) {
  var canvasSize by remember { mutableStateOf(IntSize.Zero) }
  val textMeasurer = rememberTextMeasurer()
  val guideFraction = 0.84f

  val sidePx =
    if (canvasSize.width > 0 && canvasSize.height > 0) {
      minOf(canvasSize.width, canvasSize.height) * guideFraction
    } else 0f
  val boxLeft = (canvasSize.width - sidePx) / 2f
  val boxTop = (canvasSize.height - sidePx) / 2f

  val parsedReferenceStrokes =
    remember(strokePaths, canvasSize, showReferenceOverlay) {
      if (!showReferenceOverlay || strokePaths.isEmpty() || sidePx <= 0f) {
        emptyList()
      } else {
        KanjiStrokeEngine.buildScaledStrokes(strokePaths, Offset(boxLeft, boxTop), sidePx)
      }
    }

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .aspectRatio(1.1f)
        .clip(RoundedCornerShape(24.dp))
        .background(Brush.verticalGradient(listOf(Color(0xFFFFFBF0), Color(0xFFFFF4DC))))
        .border(2.dp, SunnyGold, RoundedCornerShape(24.dp))
        .onSizeChanged { canvasSize = it }
        .testTag("write_test_canvas"),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(
      modifier =
        Modifier.fillMaxSize().pointerInput(questionKey, isLocked, sidePx, boxLeft, boxTop) {
          if (isLocked || sidePx <= 0f) return@pointerInput
          fun toNorm(p: Offset): StrokePoint =
            StrokePoint(((p.x - boxLeft) / sidePx) * 100f, ((p.y - boxTop) / sidePx) * 100f)

          detectDragGestures(
            onDragStart = { offset -> onStartDraw(toNorm(offset)) },
            onDrag = { change, _ ->
              change.consume()
              onMoveDraw(toNorm(change.position))
            },
            onDragEnd = onEndDraw,
            onDragCancel = onCancelDraw,
          )
        }
    ) {
      val w = size.width
      val h = size.height
      val side = minOf(w, h) * guideFraction
      val left = (w - side) / 2f
      val top = (h - side) / 2f

      val gridColor = SunnyGoldDark.copy(alpha = 0.28f)
      val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
      drawLine(
        color = gridColor,
        start = Offset(w / 2f, 12f),
        end = Offset(w / 2f, h - 12f),
        strokeWidth = 2.5f,
        pathEffect = dash,
      )
      drawLine(
        color = gridColor,
        start = Offset(12f, h / 2f),
        end = Offset(w - 12f, h / 2f),
        strokeWidth = 2.5f,
        pathEffect = dash,
      )
      drawRect(
        color = gridColor.copy(alpha = 0.22f),
        topLeft = Offset(left, top),
        size = Size(side, side),
        style = Stroke(width = 2f, pathEffect = dash),
      )

      // Overlay of original reference Kanji strokes (shown ONLY after checking!)
      if (showReferenceOverlay && parsedReferenceStrokes.isNotEmpty()) {
        val refStrokeW = (side * 0.048f).coerceIn(10.dp.toPx(), 16.dp.toPx())
        parsedReferenceStrokes.forEach { refStroke ->
          drawPath(
            path = refStroke.path,
            color = MintPrimary.copy(alpha = 0.38f),
            style = Stroke(width = refStrokeW, cap = StrokeCap.Round, join = StrokeJoin.Round),
          )
        }
        val many = parsedReferenceStrokes.size > 10
        parsedReferenceStrokes.forEachIndexed { idx, refStroke ->
          val badgeR = if (many) 7.dp.toPx() else 8.5.dp.toPx()
          drawCircle(
            color = Color.White.copy(alpha = 0.9f),
            radius = badgeR + 1.5.dp.toPx(),
            center = refStroke.startPoint,
          )
          drawCircle(
            color = MintDark.copy(alpha = 0.85f),
            radius = badgeR,
            center = refStroke.startPoint,
          )
          val measured =
            textMeasurer.measure(
              text = "${idx + 1}",
              style =
                TextStyle(
                  color = Color.White,
                  fontSize = if (many) 8.sp else 9.5.sp,
                  fontWeight = FontWeight.ExtraBold,
                ),
            )
          drawText(
            textLayoutResult = measured,
            topLeft =
              Offset(
                refStroke.startPoint.x - measured.size.width / 2f,
                refStroke.startPoint.y - measured.size.height / 2f,
              ),
          )
        }
      }

      // Render User Strokes
      fun fromNorm(pt: StrokePoint): Offset =
        Offset(left + (pt.x / 100f) * side, top + (pt.y / 100f) * side)

      val userStrokeWidth = (side * 0.056f).coerceIn(12.dp.toPx(), 20.dp.toPx())
      val allDrawn =
        if (currentPoints.isNotEmpty()) strokes + DrawnStroke(currentPoints, selectedColor)
        else strokes

      allDrawn.forEach { stroke ->
        if (stroke.points.size == 1) {
          drawCircle(
            color = stroke.color,
            radius = userStrokeWidth / 2f,
            center = fromNorm(stroke.points.first()),
          )
        } else if (stroke.points.size > 1) {
          val path =
            Path().apply {
              val first = fromNorm(stroke.points.first())
              moveTo(first.x, first.y)
              for (i in 1 until stroke.points.size) {
                val pt = fromNorm(stroke.points[i])
                lineTo(pt.x, pt.y)
              }
            }
          drawPath(
            path = path,
            color = stroke.color,
            style =
              Stroke(width = userStrokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
          )
        }
      }
    }
  }
}

@Composable
private fun KanjiWriteTestSummaryView(
  level: JlptLevel,
  state: KanjiWriteTestUiState,
  onRetake: () -> Unit,
  onChooseOtherLevel: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = writeTestPalette(level)
  val total = state.attempts.size.coerceAtLeast(1)
  val passedCount = state.attempts.count { it.result.passed }
  val avgPercent = state.attempts.sumOf { it.result.scorePercent } / total

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Box(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
        ToyCard(
          containerColor = palette.bg,
          lipColor = palette.accent,
          cornerRadius = 28.dp,
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.EmojiEvents,
              contentDescription = null,
              tint = palette.accent,
              modifier = Modifier.size(56.dp),
            )
            LevelBadge(
              text = "HASIL TES MENULIS ${level.badgeText}",
              bgColor = palette.accent,
              textColor = Color.White,
            )
            Text(
              text = "Skor Rata-Rata: $avgPercent%",
              style = MaterialTheme.typography.headlineMedium,
              color = palette.dark,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "$passedCount dari ${state.attempts.size} Kanji lulus pencocokan (≥ 60%)",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
            )
            if (passedCount > 0) {
              Text(
                text = "Kanji yang lulus otomatis ditandai Sudah Hafal ✓",
                style = MaterialTheme.typography.bodyMedium,
                color = MintDark,
                textAlign = TextAlign.Center,
              )
            }

            Spacer(Modifier.height(4.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              ToyButton(
                text = "Tes Ulang",
                onClick = onRetake,
                containerColor = palette.accent,
                icon = Icons.Rounded.Refresh,
                modifier = Modifier.weight(1f),
                testTag = "write_test_retake_button",
              )
              ToyButton(
                text = "Pilih Level",
                onClick = onChooseOtherLevel,
                containerColor = BerryPrimary,
                modifier = Modifier.weight(1f),
                testTag = "write_test_choose_level_button",
              )
            }
          }
        }
      }
    }

    item {
      Box(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
        Text(
          text = "Rincian 10 Kanji yang Diuji",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }
    }

    items(state.attempts) { attempt ->
      val item = attempt.question.kanji
      val res = attempt.result
      Box(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
        ToyCard(
          containerColor = if (res.passed) MintLight else CoralLight,
          lipColor = if (res.passed) MintPrimary else CoralPrimary,
          cornerRadius = 18.dp,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(48.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(Color.White.copy(alpha = 0.85f)),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = item.kanji,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = InkDark,
              )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "${item.meaningId} • ${attempt.question.speakReading}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Goresan: ${res.userStrokeCount}/${res.referenceStrokeCount}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            LevelBadge(
              text = "${res.scorePercent}%",
              bgColor = if (res.passed) MintPrimary else CoralPrimary,
              textColor = Color.White,
            )
          }
        }
      }
    }

    item { Spacer(Modifier.height(12.dp)) }
  }
}
