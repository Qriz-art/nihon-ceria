package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CardProgressEntity
import com.example.data.model.FlashcardDeckType
import com.example.data.model.JlptLevel
import com.example.data.model.KanjiItem
import com.example.data.model.LevelFilter
import com.example.data.model.ParticleItem
import com.example.data.model.VocabItem
import com.example.ui.JlptTab
import com.example.ui.LevelWorkspaceTab
import com.example.ui.LevelWorkspaceUiState
import com.example.ui.components.KanjiChapterSelectorRow
import com.example.ui.components.PlayfulBackground
import com.example.ui.components.SpeakAudioButton
import com.example.ui.components.ToyButton
import com.example.ui.components.ToyCard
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
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldDark
import com.example.ui.theme.SunnyGoldLight
import com.example.ui.theme.TangerineDark
import com.example.ui.theme.TangerineLight
import com.example.ui.theme.TangerinePrimary

private data class LevelNavDest(
  val tab: LevelWorkspaceTab,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

private val levelNavDests =
  listOf(
    LevelNavDest(LevelWorkspaceTab.KANJI, Icons.Rounded.GridView, Icons.Outlined.GridView),
    LevelNavDest(LevelWorkspaceTab.VOCAB, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    LevelNavDest(LevelWorkspaceTab.PARTIKEL, Icons.Rounded.Link, Icons.Outlined.Link),
    LevelNavDest(LevelWorkspaceTab.WRITE, Icons.Rounded.Draw, Icons.Outlined.Draw),
    LevelNavDest(LevelWorkspaceTab.FLASHCARD, Icons.Rounded.Style, Icons.Outlined.Style),
  )

@Composable
fun LevelWorkspaceScreen(
  workspaceState: LevelWorkspaceUiState,
  allKanji: List<KanjiItem>,
  allVocab: List<VocabItem>,
  allParticles: List<ParticleItem>,
  progressMap: Map<String, CardProgressEntity>,
  onBackToHome: () -> Unit,
  onSelectTab: (LevelWorkspaceTab) -> Unit,
  onSearchChange: (String) -> Unit,
  onSelectVocabCategory: (String) -> Unit,
  onSelectKanjiChapter: (Int) -> Unit,
  onToggleMastered: (String, String, Boolean) -> Unit,
  onSelectWriteKanjiIndex: (Int) -> Unit,
  onStepWriteKanji: (Int) -> Unit,
  onSelectFlashcardDeck: (FlashcardDeckType) -> Unit,
  onToggleFlashcardUnmastered: () -> Unit,
  onFlipFlashcard: () -> Unit,
  onAnswerFlashcard: (Boolean) -> Unit,
  onRestartFlashcard: (Boolean) -> Unit,
  onSpeak: (String) -> Unit,
) {
  BackHandler { onBackToHome() }

  val level = workspaceState.level
  val (accentColor, softBg, darkText) =
    when (level) {
      JlptLevel.N5 -> Triple(MintPrimary, MintLight, MintDark)
      JlptLevel.N4 -> Triple(SkyPrimary, SkyLight, SkyDark)
      JlptLevel.N3 -> Triple(BerryPrimary, BerryLight, BerryDark)
      JlptLevel.N2 -> Triple(IndigoPrimary, IndigoLight, IndigoDark)
      JlptLevel.N1 -> Triple(CrimsonPrimary, CrimsonLight, CrimsonDark)
    }

  val levelKanji = allKanji.filter { it.level == level }
  val levelVocab = allVocab.filter { it.level == level }
  val levelParticles = allParticles.filter { it.level == level }
  val masteredCount =
    (levelKanji.map { it.id } + levelVocab.map { it.id } + levelParticles.map { it.id }).count {
      progressMap[it]?.isMastered == true
    }
  val totalCount = levelKanji.size + levelVocab.size + levelParticles.size

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      bottomBar = {
        if (!useRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            windowInsets = WindowInsets(0, 0, 0, 0),
          ) {
            levelNavDests.forEach { dest ->
              val selected = workspaceState.activeTab == dest.tab
              NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(dest.tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = dest.tab.label,
                  )
                },
                label = {
                  Text(
                    text = dest.tab.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = accentColor,
                    selectedTextColor = accentColor,
                    indicatorColor = softBg,
                  ),
                modifier = Modifier.testTag("level_nav_${dest.tab.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      PlayfulBackground(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        Row(modifier = Modifier.fillMaxSize()) {
          if (useRail) {
            NavigationRail(
              containerColor = MaterialTheme.colorScheme.surface,
              modifier = Modifier.fillMaxHeight(),
            ) {
              levelNavDests.forEach { dest ->
                val selected = workspaceState.activeTab == dest.tab
                NavigationRailItem(
                  selected = selected,
                  onClick = { onSelectTab(dest.tab) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = dest.tab.label,
                    )
                  },
                  label = { Text(dest.tab.label, style = MaterialTheme.typography.labelSmall) },
                  colors =
                    NavigationRailItemDefaults.colors(
                      selectedIconColor = accentColor,
                      selectedTextColor = accentColor,
                      indicatorColor = softBg,
                    ),
                  modifier = Modifier.testTag("level_nav_${dest.tab.name.lowercase()}"),
                )
              }
            }
          }

          Column(modifier = Modifier.weight(1f).fillMaxSize()) {
            // Dedicated Level Top Bar
            Surface(
              modifier = Modifier.fillMaxWidth(),
              color = MaterialTheme.colorScheme.surface,
              shadowElevation = 2.dp,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                IconButton(
                  onClick = onBackToHome,
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("level_back_button"),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali ke Beranda",
                  )
                }
                Box(
                  modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(accentColor),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = level.badgeText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Ruang ${level.label}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                  )
                  Text(
                    text = "$masteredCount / $totalCount materi hafal",
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                  )
                }
              }
            }

            // Tab Body
            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
              when (workspaceState.activeTab) {
                LevelWorkspaceTab.KANJI -> {
                  JlptScreen(
                    selectedLevel = level,
                    selectedTab = JlptTab.KANJI,
                    searchQuery = workspaceState.searchQuery,
                    selectedVocabCategory = workspaceState.selectedVocabCategory,
                    allKanji = allKanji,
                    allVocab = allVocab,
                    progressMap = progressMap,
                    onSelectLevel = {},
                    onSelectTab = {},
                    onSearchChange = onSearchChange,
                    onSelectVocabCategory = onSelectVocabCategory,
                    onToggleMastered = onToggleMastered,
                    onSpeak = onSpeak,
                    showLevelHeader = false,
                    selectedChapterIndex = workspaceState.selectedKanjiChapterIndex,
                    onSelectChapter = onSelectKanjiChapter,
                  )
                }
                LevelWorkspaceTab.VOCAB -> {
                  JlptScreen(
                    selectedLevel = level,
                    selectedTab = JlptTab.VOCAB,
                    searchQuery = workspaceState.searchQuery,
                    selectedVocabCategory = workspaceState.selectedVocabCategory,
                    allKanji = allKanji,
                    allVocab = allVocab,
                    progressMap = progressMap,
                    onSelectLevel = {},
                    onSelectTab = {},
                    onSearchChange = onSearchChange,
                    onSelectVocabCategory = onSelectVocabCategory,
                    onToggleMastered = onToggleMastered,
                    onSpeak = onSpeak,
                    showLevelHeader = false,
                  )
                }
                LevelWorkspaceTab.PARTIKEL -> {
                  ParticleListScreen(
                    level = level,
                    particles = levelParticles,
                    searchQuery = workspaceState.searchQuery,
                    progressMap = progressMap,
                    accentColor = accentColor,
                    softBg = softBg,
                    darkText = darkText,
                    onSearchChange = onSearchChange,
                    onToggleMastered = onToggleMastered,
                    onSpeak = onSpeak,
                  )
                }
                LevelWorkspaceTab.WRITE -> {
                  KanjiWriteScreen(
                    level = level,
                    kanjiList = levelKanji,
                    selectedIndex = workspaceState.writeKanjiIndex,
                    progressMap = progressMap,
                    accentColor = accentColor,
                    softBg = softBg,
                    darkText = darkText,
                    onSelectIndex = onSelectWriteKanjiIndex,
                    onStepKanji = onStepWriteKanji,
                    onToggleMastered = onToggleMastered,
                    onSpeak = onSpeak,
                    selectedChapterIndex = workspaceState.selectedKanjiChapterIndex,
                    onSelectChapter = onSelectKanjiChapter,
                  )
                }
                LevelWorkspaceTab.FLASHCARD -> {
                  val flashState =
                    com.example.ui.FlashcardUiState(
                      deckType = workspaceState.flashcardDeckType,
                      levelFilter =
                        when (level) {
                          JlptLevel.N5 -> LevelFilter.N5
                          JlptLevel.N4 -> LevelFilter.N4
                          JlptLevel.N3 -> LevelFilter.N3
                          JlptLevel.N2 -> LevelFilter.N2
                          JlptLevel.N1 -> LevelFilter.N1
                        },
                      onlyUnmastered = workspaceState.flashcardOnlyUnmastered,
                      cards = workspaceState.flashcards,
                      currentIndex = workspaceState.flashcardIndex,
                      isFlipped = workspaceState.isFlashcardFlipped,
                      sessionCompleted = workspaceState.flashcardSessionCompleted,
                      sessionMastered = workspaceState.flashcardSessionMastered,
                    )
                  LevelScopedFlashcardView(
                    level = level,
                    state = flashState,
                    totalKanjiCount = levelKanji.size,
                    selectedChapterIndex = workspaceState.selectedKanjiChapterIndex,
                    accentColor = accentColor,
                    softBg = softBg,
                    darkText = darkText,
                    onSelectChapter = onSelectKanjiChapter,
                    onSelectDeck = onSelectFlashcardDeck,
                    onToggleUnmastered = onToggleFlashcardUnmastered,
                    onShuffle = { onRestartFlashcard(true) },
                    onFlip = onFlipFlashcard,
                    onAnswer = onAnswerFlashcard,
                    onRestart = onRestartFlashcard,
                    onSpeak = onSpeak,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LevelScopedFlashcardView(
  level: JlptLevel,
  state: com.example.ui.FlashcardUiState,
  totalKanjiCount: Int,
  selectedChapterIndex: Int,
  accentColor: Color,
  softBg: Color,
  darkText: Color,
  onSelectChapter: (Int) -> Unit,
  onSelectDeck: (FlashcardDeckType) -> Unit,
  onToggleUnmastered: () -> Unit,
  onShuffle: () -> Unit,
  onFlip: () -> Unit,
  onAnswer: (Boolean) -> Unit,
  onRestart: (Boolean) -> Unit,
  onSpeak: (String) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Scoped filter header (only Kanji, Kosakata, Semua for this level!)
    Column(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Flashcard Khusus ${level.badgeText}",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Surface(shape = RoundedCornerShape(14.dp), color = softBg) {
          IconButton(onClick = onShuffle, modifier = Modifier.testTag("level_flashcard_shuffle")) {
            Icon(Icons.Rounded.Shuffle, contentDescription = "Acak kartu", tint = accentColor)
          }
        }
      }

      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val deckChoices = listOf(FlashcardDeckType.ALL, FlashcardDeckType.KANJI, FlashcardDeckType.VOCAB)
        items(deckChoices) { deck ->
          FilterChip(
            selected = state.deckType == deck,
            onClick = { onSelectDeck(deck) },
            label = {
              Text(
                text = if (deck == FlashcardDeckType.ALL) "Semua ${level.badgeText}" else deck.label,
                style = MaterialTheme.typography.labelLarge,
              )
            },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = accentColor,
                selectedLabelColor = Color.White,
              ),
          )
        }
        item {
          FilterChip(
            selected = state.onlyUnmastered,
            onClick = onToggleUnmastered,
            label = { Text("Belum Hafal Saja", style = MaterialTheme.typography.labelMedium) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = SunnyGoldLight,
                selectedLabelColor = SunnyGoldDark,
              ),
          )
        }
      }

      if (state.deckType != FlashcardDeckType.VOCAB) {
        KanjiChapterSelectorRow(
          totalKanjiCount = totalKanjiCount,
          selectedChapterIndex = selectedChapterIndex,
          accentColor = accentColor,
          softBg = softBg,
          darkText = darkText,
          onSelectChapter = onSelectChapter,
        )
      }
    }

    // Reuse FlashcardScreen card body without cross-level chips
    FlashcardScreen(
      state = state,
      onSelectDeckType = onSelectDeck,
      onSelectLevelFilter = {},
      onToggleUnmasteredOnly = onToggleUnmastered,
      onShuffle = onShuffle,
      onFlip = onFlip,
      onAnswer = onAnswer,
      onRestart = onRestart,
      onSpeak = onSpeak,
      showHeaderFilters = false,
      modifier = Modifier.weight(1f),
    )
  }
}
