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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import com.example.data.local.CardProgressEntity
import com.example.data.model.JlptLevel
import com.example.data.model.KanjiItem
import com.example.data.model.VocabItem
import com.example.ui.JlptTab
import com.example.ui.components.KANJI_CHAPTER_SIZE
import com.example.ui.components.KanjiChapterSelectorRow
import com.example.ui.components.LevelBadge
import com.example.ui.components.SpeakAudioButton
import com.example.ui.components.ToyButton
import com.example.ui.components.ToyCard
import com.example.ui.components.TracingPadCanvas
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JlptScreen(
  selectedLevel: JlptLevel,
  selectedTab: JlptTab,
  searchQuery: String,
  selectedVocabCategory: String,
  allKanji: List<KanjiItem>,
  allVocab: List<VocabItem>,
  progressMap: Map<String, CardProgressEntity>,
  onSelectLevel: (JlptLevel) -> Unit,
  onSelectTab: (JlptTab) -> Unit,
  onSearchChange: (String) -> Unit,
  onSelectVocabCategory: (String) -> Unit,
  onToggleMastered: (String, String, Boolean) -> Unit,
  onSpeak: (String) -> Unit,
  modifier: Modifier = Modifier,
  showLevelHeader: Boolean = true,
  selectedChapterIndex: Int = 0,
  onSelectChapter: (Int) -> Unit = {},
) {
  var activeKanji by remember { mutableStateOf<KanjiItem?>(null) }

  val (accentColor, softBg, darkText) =
    when (selectedLevel) {
      JlptLevel.N5 -> Triple(MintPrimary, MintLight, MintDark)
      JlptLevel.N4 -> Triple(SkyPrimary, SkyLight, SkyDark)
      JlptLevel.N3 -> Triple(BerryPrimary, BerryLight, BerryDark)
      JlptLevel.N2 -> Triple(IndigoPrimary, IndigoLight, IndigoDark)
      JlptLevel.N1 -> Triple(CrimsonPrimary, CrimsonLight, CrimsonDark)
    }

  val levelKanji = remember(allKanji, selectedLevel) { allKanji.filter { it.level == selectedLevel } }
  val levelVocab = remember(allVocab, selectedLevel) { allVocab.filter { it.level == selectedLevel } }

  val categories =
    remember(levelVocab) { listOf("Semua") + levelVocab.map { it.category }.distinct() }

  val chapterCount =
    remember(levelKanji) { ((levelKanji.size + KANJI_CHAPTER_SIZE - 1) / KANJI_CHAPTER_SIZE).coerceAtLeast(1) }
  val safeChapter = selectedChapterIndex.coerceIn(0, chapterCount - 1)

  val displayedKanji =
    remember(levelKanji, searchQuery, safeChapter) {
      if (searchQuery.isBlank()) {
        levelKanji.drop(safeChapter * KANJI_CHAPTER_SIZE).take(KANJI_CHAPTER_SIZE)
      } else {
        val q = searchQuery.trim().lowercase()
        levelKanji.filter {
          it.kanji.contains(q) ||
            it.meaningId.lowercase().contains(q) ||
            it.onyomi.lowercase().contains(q) ||
            it.kunyomi.lowercase().contains(q) ||
            it.exampleWord.contains(q) ||
            it.exampleReading.contains(q)
        }
      }
    }

  val filteredVocab =
    remember(levelVocab, searchQuery, selectedVocabCategory) {
      levelVocab.filter { item ->
        val matchesCategory =
          selectedVocabCategory == "Semua" || item.category == selectedVocabCategory
        val q = searchQuery.trim().lowercase()
        val matchesQuery =
          q.isBlank() ||
            item.word.contains(q) ||
            item.reading.contains(q) ||
            item.romaji.lowercase().contains(q) ||
            item.meaningId.lowercase().contains(q)
        matchesCategory && matchesQuery
      }
    }

  val totalLevelItems = levelKanji.size + levelVocab.size
  val masteredLevelItems =
    (levelKanji.map { it.id } + levelVocab.map { it.id }).count {
      progressMap[it]?.isMastered == true
    }
  val progress =
    if (totalLevelItems > 0) (masteredLevelItems.toFloat() / totalLevelItems).coerceIn(0f, 1f)
    else 0f

  Column(
    modifier = modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (showLevelHeader) {
        // Level Picker Pills (N5, N4, N3)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          JlptLevel.entries.forEach { level ->
            val isSelected = level == selectedLevel
            val pillColor =
              when (level) {
                JlptLevel.N5 -> MintPrimary
                JlptLevel.N4 -> SkyPrimary
                JlptLevel.N3 -> BerryPrimary
                JlptLevel.N2 -> IndigoPrimary
                JlptLevel.N1 -> CrimsonPrimary
              }
            Surface(
              modifier =
                Modifier.weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(16.dp))
                  .clickable { onSelectLevel(level) }
                  .testTag("jlpt_level_${level.name.lowercase()}"),
              shape = RoundedCornerShape(16.dp),
              color = if (isSelected) pillColor else MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.5.dp, if (isSelected) pillColor else MaterialTheme.colorScheme.outline),
            ) {
              Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
              ) {
                Text(
                  text = level.badgeText,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.ExtraBold,
                  color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }

        // Level Progress Summary
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${selectedLevel.label} â€¢ ${selectedLevel.subtitle}",
            style = MaterialTheme.typography.titleMedium,
            color = darkText,
          )
          Text(
            text = "$masteredLevelItems / $totalLevelItems hafal",
            style = MaterialTheme.typography.labelLarge,
            color = accentColor,
          )
        }
        LinearProgressIndicator(
          progress = { progress },
          modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
          color = accentColor,
          trackColor = softBg,
          strokeCap = StrokeCap.Round,
        )

        // Tab Switcher: Kanji vs Kosakata
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(18.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          JlptTab.entries.forEach { tab ->
            val isSelected = tab == selectedTab
            Surface(
              modifier =
                Modifier.weight(1f)
                  .height(46.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { onSelectTab(tab) }
                  .testTag("jlpt_tab_${tab.name.lowercase()}"),
              shape = RoundedCornerShape(14.dp),
              color = if (isSelected) accentColor else Color.Transparent,
            ) {
              Box(contentAlignment = Alignment.Center) {
                val count = if (tab == JlptTab.KANJI) levelKanji.size else levelVocab.size
                Text(
                  text = "${tab.label} ($count)",
                  style = MaterialTheme.typography.labelLarge,
                  color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      // Friendly Search Field
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchChange,
        modifier = Modifier.fillMaxWidth().testTag("jlpt_search_input"),
        placeholder = {
          Text(
            text =
              if (selectedTab == JlptTab.KANJI) "Cari kanji, arti, atau cara baca..."
              else "Cari kosakata, romaji, atau arti...",
            style = MaterialTheme.typography.bodyMedium,
          )
        },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Cari") },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchChange("") }) {
              Icon(Icons.Rounded.Clear, contentDescription = "Hapus pencarian")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accentColor,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
          ),
      )

      // Kanji Chapter Selector (50 kanji per chapter) when not searching
      if (selectedTab == JlptTab.KANJI) {
        if (searchQuery.isBlank()) {
          KanjiChapterSelectorRow(
            totalKanjiCount = levelKanji.size,
            selectedChapterIndex = safeChapter,
            accentColor = accentColor,
            softBg = softBg,
            darkText = darkText,
            onSelectChapter = onSelectChapter,
          )
        } else {
          Text(
            text = "Hasil pencarian di semua bab: ${displayedKanji.size} kanji",
            style = MaterialTheme.typography.labelLarge,
            color = darkText,
          )
        }
      }

      // Vocab Category Chips
      if (selectedTab == JlptTab.VOCAB) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(categories) { cat ->
            FilterChip(
              selected = cat == selectedVocabCategory,
              onClick = { onSelectVocabCategory(cat) },
              label = { Text(cat, style = MaterialTheme.typography.labelMedium) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = softBg,
                  selectedLabelColor = darkText,
                ),
            )
          }
        }
      }
    }

    // Content Area
    if (selectedTab == JlptTab.KANJI) {
      if (displayedKanji.isEmpty()) {
        EmptyFilterState(message = "Tidak ada Kanji yang cocok dengan pencarianmu.")
      } else {
        LazyVerticalGrid(
          columns = GridCells.Adaptive(minSize = 104.dp),
          modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(displayedKanji, key = { it.id }) { kanji ->
            val isMastered = progressMap[kanji.id]?.isMastered == true
            KanjiGridCard(
              kanji = kanji,
              isMastered = isMastered,
              accentColor = accentColor,
              softBg = softBg,
              darkText = darkText,
              onClick = {
                onSpeak(kanji.exampleWord)
                activeKanji = kanji
              },
            )
          }
        }
      }
    } else {
      if (filteredVocab.isEmpty()) {
        EmptyFilterState(message = "Tidak ada kosakata yang cocok dengan pencarianmu.")
      } else {
        LazyColumn(
          modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(filteredVocab, key = { it.id }) { vocab ->
            val isMastered = progressMap[vocab.id]?.isMastered == true
            VocabItemCard(
              vocab = vocab,
              isMastered = isMastered,
              accentColor = accentColor,
              softBg = softBg,
              darkText = darkText,
              onSpeak = { onSpeak(vocab.word) },
              onToggleMastered = { onToggleMastered(vocab.id, "Kosakata ${vocab.level.badgeText}", isMastered) },
            )
          }
        }
      }
    }
  }

  // Kanji Detail & Tracing Sheet
  activeKanji?.let { item ->
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isMastered = progressMap[item.id]?.isMastered == true

    ModalBottomSheet(
      onDismissRequest = { activeKanji = null },
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Box(
            modifier = Modifier.size(90.dp).clip(RoundedCornerShape(24.dp)).background(softBg),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = item.kanji,
              fontSize = 52.sp,
              fontWeight = FontWeight.Bold,
              color = darkText,
            )
          }
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              LevelBadge(text = item.level.badgeText, bgColor = accentColor, textColor = Color.White)
              LevelBadge(
                text = "${item.strokeCount} goresan",
                bgColor = softBg,
                textColor = darkText,
              )
            }
            Text(
              text = item.meaningId,
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          SpeakAudioButton(
            onClick = { onSpeak(item.exampleWord) },
            accentColor = accentColor,
          )
        }

        // Onyomi & Kunyomi
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            color = softBg.copy(alpha = 0.65f),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text("Onyomi (Bunyi Cina)", style = MaterialTheme.typography.labelMedium, color = darkText)
              Text(
                text = item.onyomi,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
          Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            color = softBg.copy(alpha = 0.65f),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text("Kunyomi (Asli Jepang)", style = MaterialTheme.typography.labelMedium, color = darkText)
              Text(
                text = item.kunyomi,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }

        // Kids Story Tip
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = SunnyGoldLight,
          border = BorderStroke(1.5.dp, SunnyGold),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Text(
              text = "ðŸŒŸ Cerita Kanji untuk Anak:",
              style = MaterialTheme.typography.labelLarge,
              color = SunnyGoldDark,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = item.kidsTip,
              style = MaterialTheme.typography.bodyLarge,
              color = Color(0xFF473100),
            )
          }
        }

        // Example Word
        ToyCard(containerColor = softBg.copy(alpha = 0.5f), lipColor = accentColor.copy(alpha = 0.5f)) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Contoh Pemakaian", style = MaterialTheme.typography.labelMedium, color = darkText)
              Text(
                text = "${item.exampleWord} (${item.exampleReading})",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Arti: ${item.exampleMeaningId}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            SpeakAudioButton(onClick = { onSpeak(item.exampleWord) }, accentColor = accentColor)
          }
        }

        // Tracing Pad with Stroke Order & Start Guides
        TracingPadCanvas(
          guideCharacter = item.kanji,
          strokePaths = item.strokePaths,
          accentColor = accentColor,
        )

        ToyButton(
          text = if (isMastered) "Sudah Hafal (Ketuk untuk batal)" else "Tandai Sudah Hafal",
          onClick = { onToggleMastered(item.id, "Kanji ${item.level.badgeText}", isMastered) },
          containerColor = if (isMastered) MintPrimary else accentColor,
          icon = if (isMastered) Icons.Rounded.CheckCircle else Icons.Rounded.BookmarkAdd,
          modifier = Modifier.fillMaxWidth(),
          testTag = "kanji_master_toggle_button",
        )

        Spacer(Modifier.height(20.dp))
      }
    }
  }
}

@Composable
private fun KanjiGridCard(
  kanji: KanjiItem,
  isMastered: Boolean,
  accentColor: Color,
  softBg: Color,
  darkText: Color,
  onClick: () -> Unit,
) {
  ToyCard(
    containerColor = if (isMastered) SunnyGoldLight else MaterialTheme.colorScheme.surface,
    lipColor = if (isMastered) SunnyGold else softBg,
    cornerRadius = 20.dp,
    onClick = onClick,
    testTag = "kanji_card_${kanji.id}",
  ) {
    Box(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
      if (isMastered) {
        Icon(
          imageVector = Icons.Rounded.CheckCircle,
          contentDescription = "Sudah hafal",
          tint = MintPrimary,
          modifier = Modifier.size(18.dp).align(Alignment.TopEnd),
        )
      }
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = kanji.kanji,
          fontSize = 36.sp,
          fontWeight = FontWeight.Bold,
          color = darkText,
        )
        Text(
          text = kanji.meaningId,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          textAlign = TextAlign.Center,
        )
        Text(
          text = kanji.kunyomi.takeIf { it != "-" } ?: kanji.onyomi,
          style = MaterialTheme.typography.labelSmall,
          color = accentColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun VocabItemCard(
  vocab: VocabItem,
  isMastered: Boolean,
  accentColor: Color,
  softBg: Color,
  darkText: Color,
  onSpeak: () -> Unit,
  onToggleMastered: () -> Unit,
) {
  ToyCard(
    containerColor = if (isMastered) SunnyGoldLight.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
    lipColor = if (isMastered) SunnyGold else softBg,
    cornerRadius = 22.dp,
    onClick = onSpeak,
    testTag = "vocab_card_${vocab.id}",
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            LevelBadge(text = vocab.category, bgColor = softBg, textColor = darkText)
            Text(
              text = vocab.romaji,
              style = MaterialTheme.typography.labelMedium,
              color = accentColor,
            )
          }
          Text(
            text = vocab.word,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (vocab.word != vocab.reading) {
            Text(
              text = vocab.reading,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Text(
            text = "Arti: ${vocab.meaningId}",
            style = MaterialTheme.typography.titleMedium,
            color = darkText,
          )
        }

        IconButton(
          onClick = onToggleMastered,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("vocab_star_${vocab.id}"),
        ) {
          Icon(
            imageVector =
              if (isMastered) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = if (isMastered) "Sudah hafal" else "Tandai hafal",
            tint = if (isMastered) MintPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(28.dp),
          )
        }

        SpeakAudioButton(onClick = onSpeak, accentColor = accentColor)
      }

      if (vocab.exampleSentence.isNotBlank() || vocab.exampleMeaningId.isNotBlank()) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = softBg.copy(alpha = 0.55f),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
            Text(
              text = vocab.exampleSentence,
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = vocab.exampleMeaningId,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun EmptyFilterState(message: String) {
  Box(
    modifier = Modifier.fillMaxSize().padding(32.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = message,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
  }
}
