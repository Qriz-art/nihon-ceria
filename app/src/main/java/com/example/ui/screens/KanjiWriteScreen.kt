package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CardProgressEntity
import com.example.data.model.JlptLevel
import com.example.data.model.KanjiItem
import com.example.ui.components.KANJI_CHAPTER_SIZE
import com.example.ui.components.KanjiChapterSelectorRow
import com.example.ui.components.LevelBadge
import com.example.ui.components.SpeakAudioButton
import com.example.ui.components.ToyButton
import com.example.ui.components.ToyCard
import com.example.ui.components.TracingPadCanvas
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldDark
import com.example.ui.theme.SunnyGoldLight

@Composable
fun KanjiWriteScreen(
  level: JlptLevel,
  kanjiList: List<KanjiItem>,
  selectedIndex: Int,
  progressMap: Map<String, CardProgressEntity>,
  accentColor: Color,
  softBg: Color,
  darkText: Color,
  onSelectIndex: (Int) -> Unit,
  onStepKanji: (Int) -> Unit,
  onToggleMastered: (String, String, Boolean) -> Unit,
  onSpeak: (String) -> Unit,
  modifier: Modifier = Modifier,
  selectedChapterIndex: Int = 0,
  onSelectChapter: (Int) -> Unit = {},
) {
  if (kanjiList.isEmpty()) return
  val chapterCount =
    remember(kanjiList) { ((kanjiList.size + KANJI_CHAPTER_SIZE - 1) / KANJI_CHAPTER_SIZE).coerceAtLeast(1) }
  val safeChapter = selectedChapterIndex.coerceIn(0, chapterCount - 1)
  val chapterKanjiList =
    remember(kanjiList, safeChapter) {
      kanjiList.drop(safeChapter * KANJI_CHAPTER_SIZE).take(KANJI_CHAPTER_SIZE)
    }
  if (chapterKanjiList.isEmpty()) return

  val safeIndex = selectedIndex.coerceIn(0, chapterKanjiList.lastIndex)
  val current = chapterKanjiList[safeIndex]
  val isMastered = progressMap[current.id]?.isMastered == true
  val listState = rememberLazyListState()

  LaunchedEffect(safeIndex, safeChapter) {
    listState.animateScrollToItem((safeIndex - 2).coerceAtLeast(0))
  }

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Top Counter + Instruction
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Pilih & Tulis Kanji ${level.badgeText}",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
        LevelBadge(
          text = "${safeIndex + 1} / ${chapterKanjiList.size}",
          bgColor = softBg,
          textColor = darkText,
        )
      }

      KanjiChapterSelectorRow(
        totalKanjiCount = kanjiList.size,
        selectedChapterIndex = safeChapter,
        accentColor = accentColor,
        softBg = softBg,
        darkText = darkText,
        onSelectChapter = onSelectChapter,
      )

      // Horizontal Kanji Selector Strip
      LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp),
      ) {
        itemsIndexed(chapterKanjiList, key = { _, item -> item.id }) { idx, item ->
          val isSelected = idx == safeIndex
          val itemMastered = progressMap[item.id]?.isMastered == true
          Surface(
            modifier =
              Modifier.size(54.dp)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(16.dp))
                .clickable { onSelectIndex(idx) }
                .testTag("write_kanji_chip_${item.kanji}"),
            shape = RoundedCornerShape(16.dp),
            color =
              when {
                isSelected -> accentColor
                itemMastered -> SunnyGoldLight
                else -> MaterialTheme.colorScheme.surface
              },
            border =
              BorderStroke(
                width = if (isSelected) 2.5.dp else 1.5.dp,
                color =
                  when {
                    isSelected -> accentColor
                    itemMastered -> SunnyGold
                    else -> MaterialTheme.colorScheme.outline
                  },
              ),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = item.kanji,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
              )
              if (itemMastered && !isSelected) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint = MintPrimary,
                  modifier = Modifier.size(13.dp).align(Alignment.TopEnd).padding(2.dp),
                )
              }
            }
          }
        }
      }

      // Selected Kanji Info Card
      ToyCard(
        containerColor = MaterialTheme.colorScheme.surface,
        lipColor = softBg,
        cornerRadius = 24.dp,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier = Modifier.size(68.dp).clip(RoundedCornerShape(18.dp)).background(softBg),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = current.kanji,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = darkText,
              )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LevelBadge(text = "${current.strokeCount} goresan", bgColor = softBg, textColor = darkText)
              }
              Text(
                text = current.meaningId,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "On: ${current.onyomi}  â€¢  Kun: ${current.kunyomi}",
                style = MaterialTheme.typography.bodyMedium,
                color = accentColor,
              )
            }
            SpeakAudioButton(
              onClick = { onSpeak(current.exampleWord) },
              accentColor = accentColor,
              testTag = "write_kanji_speak_button",
            )
          }

          Surface(
            shape = RoundedCornerShape(14.dp),
            color = SunnyGoldLight,
          ) {
            Text(
              text = "ðŸ’¡ ${current.kidsTip} Contoh: ${current.exampleWord} (${current.exampleReading}) = ${current.exampleMeaningId}",
              style = MaterialTheme.typography.bodyMedium,
              color = Color(0xFF473100),
              modifier = Modifier.fillMaxWidth().padding(10.dp),
            )
          }
        }
      }

      // Big Interactive Tracing Pad with Stroke Order & Start Guides
      TracingPadCanvas(
        guideCharacter = current.kanji,
        strokePaths = current.strokePaths,
        accentColor = accentColor,
      )

      // Mastered Toggle Button
      ToyButton(
        text = if (isMastered) "Sudah Hafal (Ketuk untuk batal)" else "Tandai Sudah Hafal",
        onClick = { onToggleMastered(current.id, "Kanji ${level.badgeText}", isMastered) },
        containerColor = if (isMastered) MintPrimary else accentColor,
        icon = if (isMastered) Icons.Rounded.CheckCircle else Icons.Rounded.BookmarkAdd,
        modifier = Modifier.fillMaxWidth(),
        testTag = "write_kanji_master_button",
      )

      // Previous / Next Stepper Buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        ToyButton(
          text = "Sebelumnya",
          onClick = { onStepKanji(-1) },
          containerColor = darkText,
          icon = Icons.AutoMirrored.Rounded.ArrowBack,
          modifier = Modifier.weight(1f),
          testTag = "write_kanji_prev_button",
        )
        ToyButton(
          text = "Kanji Berikutnya",
          onClick = { onStepKanji(1) },
          containerColor = accentColor,
          icon = Icons.AutoMirrored.Rounded.ArrowForward,
          modifier = Modifier.weight(1f),
          testTag = "write_kanji_next_button",
        )
      }

      Spacer(Modifier.height(12.dp))
    }
  }
}
