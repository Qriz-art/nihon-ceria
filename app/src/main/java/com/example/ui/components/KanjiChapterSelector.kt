package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

const val KANJI_CHAPTER_SIZE = 50

@Composable
fun KanjiChapterSelectorRow(
  totalKanjiCount: Int,
  selectedChapterIndex: Int,
  accentColor: Color,
  softBg: Color,
  darkText: Color,
  onSelectChapter: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (totalKanjiCount <= KANJI_CHAPTER_SIZE) return

  val chapterCount = (totalKanjiCount + KANJI_CHAPTER_SIZE - 1) / KANJI_CHAPTER_SIZE
  val safeChapter = selectedChapterIndex.coerceIn(0, chapterCount - 1)
  val startNum = safeChapter * KANJI_CHAPTER_SIZE + 1
  val endNum = ((safeChapter + 1) * KANJI_CHAPTER_SIZE).coerceAtMost(totalKanjiCount)
  val rowState = rememberLazyListState()

  LaunchedEffect(safeChapter) {
    rowState.animateScrollToItem((safeChapter - 1).coerceAtLeast(0))
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Bab ${safeChapter + 1} / $chapterCount ($startNum–$endNum)",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = darkText,
      )
      Text(
        text = "Total $totalKanjiCount kanji",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    LazyRow(
      state = rowState,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      contentPadding = PaddingValues(vertical = 2.dp),
    ) {
      items(chapterCount, key = { it }) { idx ->
        val isSelected = idx == safeChapter
        val chStart = idx * KANJI_CHAPTER_SIZE + 1
        val chEnd = ((idx + 1) * KANJI_CHAPTER_SIZE).coerceAtMost(totalKanjiCount)
        FilterChip(
          selected = isSelected,
          onClick = { onSelectChapter(idx) },
          label = {
            Text(
              text = "Bab ${idx + 1} ($chStart–$chEnd)",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            )
          },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = accentColor,
              selectedLabelColor = Color.White,
              containerColor = softBg.copy(alpha = 0.55f),
              labelColor = darkText,
            ),
          border =
            FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = isSelected,
              borderColor = accentColor.copy(alpha = 0.35f),
              selectedBorderColor = accentColor,
            ),
          modifier =
            Modifier.minimumInteractiveComponentSize().testTag("kanji_chapter_chip_$idx"),
        )
      }
    }
  }
}
