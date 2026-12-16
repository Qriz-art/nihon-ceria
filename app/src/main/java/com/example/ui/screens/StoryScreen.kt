package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CardProgressEntity
import com.example.data.model.JlptLevel
import com.example.data.model.LevelFilter
import com.example.data.model.RubyToken
import com.example.data.model.StoryItem
import com.example.data.model.StorySentence
import com.example.ui.StoryUiState
import com.example.ui.components.LevelBadge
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

private sealed interface StoryLookupSelection {
  data class Word(
    val paragraphIndex: Int,
    val tokenIndex: Int,
    val token: RubyToken,
  ) : StoryLookupSelection

  data class Paragraph(
    val paragraphIndex: Int,
    val sentence: StorySentence,
  ) : StoryLookupSelection
}

@Composable
fun StoryScreen(
  storyState: StoryUiState,
  allStories: List<StoryItem>,
  progressMap: Map<String, CardProgressEntity>,
  onSelectLevelFilter: (LevelFilter) -> Unit,
  onOpenStory: (String) -> Unit,
  onSelectChapter: (Int) -> Unit,
  onCloseStory: () -> Unit,
  onToggleTranslation: () -> Unit,
  onToggleFurigana: () -> Unit,
  onCompleteStory: (String) -> Unit,
  onSpeak: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val activeStory = allStories.find { it.id == storyState.activeStoryId }

  if (activeStory == null) {
    StoryLibraryView(
      levelFilter = storyState.levelFilter,
      allStories = allStories,
      progressMap = progressMap,
      onSelectLevelFilter = onSelectLevelFilter,
      onOpenStory = onOpenStory,
      modifier = modifier,
    )
  } else {
    BackHandler { onCloseStory() }
    StoryReaderView(
      story = activeStory,
      activeChapterIndex = storyState.activeChapterIndex,
      showIndonesianMeaning = storyState.showIndonesianMeaning,
      showFurigana = storyState.showFurigana,
      isCompleted = progressMap[activeStory.id]?.isMastered == true,
      onBack = onCloseStory,
      onSelectChapter = onSelectChapter,
      onToggleTranslation = onToggleTranslation,
      onToggleFurigana = onToggleFurigana,
      onCompleteStory = { onCompleteStory(activeStory.id) },
      onSpeak = onSpeak,
      modifier = modifier,
    )
  }
}

@Composable
private fun StoryLibraryView(
  levelFilter: LevelFilter,
  allStories: List<StoryItem>,
  progressMap: Map<String, CardProgressEntity>,
  onSelectLevelFilter: (LevelFilter) -> Unit,
  onOpenStory: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val filteredStories =
    allStories.filter { story ->
      when (levelFilter) {
        LevelFilter.ALL,
        LevelFilter.KANA -> true
        LevelFilter.N5 -> story.level == JlptLevel.N5
        LevelFilter.N4 -> story.level == JlptLevel.N4
        LevelFilter.N3 -> story.level == JlptLevel.N3
        LevelFilter.N2 -> story.level == JlptLevel.N2
        LevelFilter.N1 -> story.level == JlptLevel.N1
      }
    }

  val completedCount = allStories.count { progressMap[it.id]?.isMastered == true }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Column(
        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Buku Cerita Dongeng",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "Baca dongeng Jepang dengan Kanji + Furigana, ketuk kata untuk arti!",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Surface(shape = RoundedCornerShape(14.dp), color = MintLight) {
            Text(
              text = "$completedCount / ${allStories.size} selesai",
              style = MaterialTheme.typography.labelLarge,
              color = MintDark,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
          }
        }

        // Storybook Hero Banner
        ToyCard(
          containerColor = MaterialTheme.colorScheme.surface,
          lipColor = CoralLight,
          cornerRadius = 26.dp,
        ) {
          Box(modifier = Modifier.fillMaxWidth().height(152.dp)) {
            Image(
              painter = painterResource(id = R.drawable.img_storybook_banner),
              contentDescription = "Ilustrasi Buku Cerita Dongeng Jepang",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(
                    Brush.verticalGradient(
                      listOf(Color.Transparent, Color.Black.copy(alpha = 0.56f))
                    )
                  )
            )
            Column(
              modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              LevelBadge(
                text = "Kanji + Furigana • N5–N3",
                bgColor = SunnyGold,
                textColor = Color(0xFF3E2700),
              )
              Text(
                text = "Baca bab utuh, lalu ketuk kata Kanji atau paragraf jika perlu artinya!",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
              )
            }
          }
        }

        // Filter Chips (Semua, N5, N4, N3)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          val filters = listOf(LevelFilter.ALL, LevelFilter.N5, LevelFilter.N4, LevelFilter.N3)
          items(filters) { filter ->
            val selected = filter == levelFilter
            FilterChip(
              selected = selected,
              onClick = { onSelectLevelFilter(filter) },
              label = { Text(filter.label, style = MaterialTheme.typography.labelLarge) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = CoralPrimary,
                  selectedLabelColor = Color.White,
                ),
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .testTag("story_filter_${filter.name.lowercase()}"),
            )
          }
        }
      }
    }

    items(filteredStories, key = { it.id }) { story ->
      val isDone = progressMap[story.id]?.isMastered == true
      val (accent, softBg, darkText) = storyColors(story.level)
      val chapterTag =
        listOfNotNull(story.chapterLabelId, story.chapterLabelJp)
          .joinToString(" ")
          .ifBlank { "${story.sentences.size} paragraf" }

      Box(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
        ToyCard(
          containerColor = MaterialTheme.colorScheme.surface,
          lipColor = accent,
          cornerRadius = 24.dp,
          onClick = { onOpenStory(story.id) },
          testTag = "story_card_${story.id}",
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Box(
              modifier = Modifier.size(60.dp).clip(CircleShape).background(softBg),
              contentAlignment = Alignment.Center,
            ) {
              Text(text = story.coverEmoji, fontSize = 30.sp)
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                LevelBadge(text = story.level.badgeText, bgColor = accent, textColor = Color.White)
                LevelBadge(text = chapterTag, bgColor = softBg, textColor = darkText)
                if (isDone) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Sudah dibaca",
                    tint = MintPrimary,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }

              RubyTextFlow(
                tokens = story.titleTokens,
                showFurigana = true,
                accentColor = accent,
                baseFontSize = 19.sp,
                furiganaFontSize = 10.sp,
              )

              Text(
                text = story.titleIndonesian,
                style = MaterialTheme.typography.titleMedium,
                color = darkText,
              )

              Text(
                text = story.summaryIndonesian,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            Icon(
              imageVector = Icons.AutoMirrored.Rounded.MenuBook,
              contentDescription = "Baca ${story.titleIndonesian}",
              tint = accent,
              modifier = Modifier.size(28.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StoryReaderView(
  story: StoryItem,
  activeChapterIndex: Int,
  showIndonesianMeaning: Boolean,
  showFurigana: Boolean,
  isCompleted: Boolean,
  onBack: () -> Unit,
  onSelectChapter: (Int) -> Unit,
  onToggleTranslation: () -> Unit,
  onToggleFurigana: () -> Unit,
  onCompleteStory: () -> Unit,
  onSpeak: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val (accent, softBg, darkText) = storyColors(story.level)
  val chapters = story.resolvedChapters
  val safeChapterIndex = activeChapterIndex.coerceIn(0, chapters.lastIndex)
  val currentChapter = chapters[safeChapterIndex]
  val prevChapter = chapters.getOrNull(safeChapterIndex - 1)
  val nextChapter = chapters.getOrNull(safeChapterIndex + 1)
  val isFinalChapter = safeChapterIndex == chapters.lastIndex

  var activeLookup by remember(story.id, safeChapterIndex) {
    mutableStateOf<StoryLookupSelection?>(null)
  }
  val listState = rememberLazyListState()
  LaunchedEffect(story.id, safeChapterIndex) {
    activeLookup = null
    listState.scrollToItem(0)
  }

  val headerSubtitle =
    listOfNotNull(
      story.titleIndonesian,
      currentChapter.chapterLabelId,
      currentChapter.chapterLabelJp,
    ).joinToString(" • ")

  Column(
    modifier = modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Top Bar
    Surface(
      modifier = Modifier.fillMaxWidth(),
      color = MaterialTheme.colorScheme.surface,
      shadowElevation = 3.dp,
    ) {
      Column(
        modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("story_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Kembali ke daftar cerita",
            )
          }

          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(text = story.coverEmoji, fontSize = 18.sp)
              LevelBadge(text = story.level.badgeText, bgColor = accent, textColor = Color.White)
            }
            Text(
              text = headerSubtitle,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
            )
          }

          // Top-right Eye Toggle for showing all translations if needed
          Surface(
            onClick = onToggleTranslation,
            shape = RoundedCornerShape(16.dp),
            color = if (showIndonesianMeaning) MintLight else SunnyGoldLight,
            border =
              BorderStroke(
                width = 2.dp,
                color = if (showIndonesianMeaning) MintPrimary else SunnyGold,
              ),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("story_eye_toggle_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector =
                  if (showIndonesianMeaning) Icons.Rounded.Visibility
                  else Icons.Rounded.VisibilityOff,
                contentDescription =
                  if (showIndonesianMeaning) "Sembunyikan arti semua paragraf"
                  else "Tampilkan arti semua paragraf",
                tint = if (showIndonesianMeaning) MintDark else SunnyGoldDark,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = if (showIndonesianMeaning) "Arti: ON" else "Arti",
                style = MaterialTheme.typography.labelLarge,
                color = if (showIndonesianMeaning) MintDark else SunnyGoldDark,
              )
            }
          }
        }

        // Quick Controls Row: Furigana Switch + Tap Hint
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          FilterChip(
            selected = showFurigana,
            onClick = onToggleFurigana,
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.Translate,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            label = {
              Text(
                text = if (showFurigana) "Furigana: Aktif" else "Furigana: Mati",
                style = MaterialTheme.typography.labelMedium,
              )
            },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = softBg,
                selectedLabelColor = darkText,
              ),
            modifier = Modifier.testTag("story_furigana_switch"),
          )

          Text(
            text = "Ketuk kata Kanji / paragraf untuk arti",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    // Continuous Scrollable Storybook Page
    LazyColumn(
      state = listState,
      modifier = Modifier.weight(1f).widthIn(max = 680.dp).fillMaxWidth(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Chapter Paper Container (Title + Flowing Paragraphs without 1, 2, 3 numbering!)
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          tonalElevation = 1.dp,
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
          ) {
            // Chapter Heading (e.g. 桃太郎 / Momotarō / Bab I 第一章)
            Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(text = story.coverEmoji, fontSize = 36.sp)
              RubyTextFlow(
                tokens = story.titleTokens,
                showFurigana = showFurigana,
                accentColor = accent,
                baseFontSize = 26.sp,
                furiganaFontSize = 11.sp,
                centerAlign = true,
                onTokenClick = { tokenIndex, token ->
                  activeLookup = StoryLookupSelection.Word(-1, tokenIndex, token)
                },
                selectedTokenIndex =
                  (activeLookup as? StoryLookupSelection.Word)
                    ?.takeIf { it.paragraphIndex == -1 }
                    ?.tokenIndex,
                highlightBg = softBg,
              )
              Text(
                text = story.titleIndonesian,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
              if (!currentChapter.chapterLabelId.isNullOrBlank() || !currentChapter.chapterLabelJp.isNullOrBlank()) {
                Text(
                  text =
                    listOfNotNull(currentChapter.chapterLabelId, currentChapter.chapterLabelJp)
                      .joinToString("  "),
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = accent,
                )
              }
              val subtitleTokens = currentChapter.subtitleTokens
              if (!subtitleTokens.isNullOrEmpty()) {
                val subtitleSentence =
                  StorySentence(
                    tokens = subtitleTokens,
                    indonesianMeaning = currentChapter.subtitleIndonesian.orEmpty(),
                    romaji = currentChapter.subtitleRomaji,
                  )
                Column(
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(10.dp))
                      .clickable(enabled = !currentChapter.subtitleIndonesian.isNullOrBlank()) {
                        activeLookup = StoryLookupSelection.Paragraph(-2, subtitleSentence)
                      }
                      .padding(vertical = 4.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  RubyTextFlow(
                    tokens = subtitleTokens,
                    showFurigana = showFurigana,
                    accentColor = accent,
                    baseFontSize = 19.sp,
                    furiganaFontSize = 10.sp,
                    centerAlign = true,
                    onTokenClick = { tokenIndex, token ->
                      activeLookup = StoryLookupSelection.Word(-2, tokenIndex, token)
                    },
                    selectedTokenIndex =
                      (activeLookup as? StoryLookupSelection.Word)
                        ?.takeIf { it.paragraphIndex == -2 }
                        ?.tokenIndex,
                    highlightBg = softBg,
                  )
                  AnimatedVisibility(visible = showIndonesianMeaning && !currentChapter.subtitleIndonesian.isNullOrBlank()) {
                    Text(
                      text = currentChapter.subtitleIndonesian.orEmpty(),
                      style = MaterialTheme.typography.bodySmall,
                      color = Color(0xFF473100),
                      textAlign = TextAlign.Center,
                    )
                  }
                }
              }
              SpeakAudioButton(
                onClick = { onSpeak(story.plainTitleJapanese) },
                accentColor = accent,
              )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Continuous Paragraphs (NO 1, 2, 3 numbering; tap word OR tap paragraph)
            currentChapter.sentences.forEachIndexed { pIndex, sentence ->
              val isParagraphSelected =
                when (val sel = activeLookup) {
                  is StoryLookupSelection.Paragraph -> sel.paragraphIndex == pIndex
                  is StoryLookupSelection.Word -> sel.paragraphIndex == pIndex
                  null -> false
                }
              val selectedWordIdx =
                (activeLookup as? StoryLookupSelection.Word)
                  ?.takeIf { it.paragraphIndex == pIndex }
                  ?.tokenIndex

              Column(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                      if (isParagraphSelected) softBg.copy(alpha = 0.24f) else Color.Transparent
                    )
                    .clickable {
                      activeLookup = StoryLookupSelection.Paragraph(pIndex, sentence)
                    }
                    .padding(horizontal = 6.dp, vertical = 6.dp)
                    .testTag("story_paragraph_$pIndex"),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                RubyTextFlow(
                  tokens = sentence.tokens,
                  showFurigana = showFurigana,
                  accentColor = accent,
                  baseFontSize = 20.sp,
                  furiganaFontSize = 10.sp,
                  onTokenClick = { tokenIdx, token ->
                    activeLookup = StoryLookupSelection.Word(pIndex, tokenIdx, token)
                  },
                  selectedTokenIndex = selectedWordIdx,
                  highlightBg = softBg,
                )

                AnimatedVisibility(
                  visible = showIndonesianMeaning,
                  enter = fadeIn() + expandVertically(),
                  exit = fadeOut() + shrinkVertically(),
                ) {
                  Column(
                    modifier =
                      Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SunnyGoldLight.copy(alpha = 0.65f))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("story_translation_$pIndex"),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                  ) {
                    if (!sentence.romaji.isNullOrBlank()) {
                      Text(
                        text = sentence.romaji,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = Color(0xFF6B5210),
                      )
                    }
                    Text(
                      text = sentence.indonesianMeaning,
                      style = MaterialTheme.typography.bodyMedium,
                      color = Color(0xFF473100),
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Chapter Navigation (Previous / Next chapter buttons at the bottom)
      if (prevChapter != null || nextChapter != null) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (prevChapter != null) {
              ToyButton(
                text = prevChapter.chapterLabelId ?: "Sebelumnya",
                onClick = { onSelectChapter(safeChapterIndex - 1) },
                containerColor = softBg,
                contentColor = darkText,
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                modifier = Modifier.weight(1f),
                testTag = "story_prev_chapter_button",
              )
            }
            if (nextChapter != null) {
              val nextText =
                if (prevChapter == null) {
                  "Lanjut ke ${nextChapter.chapterLabelId ?: "Bab Selanjutnya"}"
                } else {
                  "Lanjut ${nextChapter.chapterLabelId ?: "Berikutnya"}"
                }
              ToyButton(
                text = nextText,
                onClick = { onSelectChapter(safeChapterIndex + 1) },
                containerColor = accent,
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                modifier = Modifier.weight(if (prevChapter == null) 1f else 1.25f),
                testTag = "story_next_chapter_button",
              )
            }
          }
        }
      }

      // Moral & Complete Story Card (only at the final chapter, e.g. Bab III for Momotarō)
      if (isFinalChapter) {
        item {
          ToyCard(
            containerColor = SunnyGoldLight,
            lipColor = SunnyGold,
            cornerRadius = 22.dp,
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = SunnyGoldDark,
                )
                Text(
                  text = "Pesan Cerita",
                  style = MaterialTheme.typography.titleMedium,
                  color = SunnyGoldDark,
                )
              }
              Text(
                text = story.moralIndonesian,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF473100),
              )
              ToyButton(
                text = if (isCompleted) "Cerita Sudah Selesai" else "Tandai Selesai Membaca",
                onClick = onCompleteStory,
                containerColor = if (isCompleted) MintPrimary else accent,
                icon = Icons.Rounded.CheckCircle,
                modifier = Modifier.fillMaxWidth(),
                testTag = "story_complete_button",
              )
            }
          }
        }
      }

      item { Spacer(Modifier.height(8.dp)) }
    }

    // Anchored Bottom Lookup Card (reveals small romaji & meaning ONLY when clicked!)
    AnimatedVisibility(
      visible = activeLookup != null,
      enter = fadeIn() + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      val lookup = activeLookup
      if (lookup != null) {
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .widthIn(max = 680.dp)
              .testTag("story_bottom_lookup_card"),
          color = MaterialTheme.colorScheme.surface,
          shadowElevation = 10.dp,
          border = BorderStroke(1.5.dp, accent),
          shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        ) {
          when (lookup) {
            is StoryLookupSelection.Word -> {
              val token = lookup.token
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Text(
                      text = token.text,
                      style = MaterialTheme.typography.titleLarge,
                      fontWeight = FontWeight.ExtraBold,
                      color = darkText,
                    )
                    if (!token.furigana.isNullOrBlank()) {
                      Text(
                        text = "(${token.furigana})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = accent,
                      )
                    }
                  }
                  if (!token.romaji.isNullOrBlank()) {
                    Text(
                      text = token.romaji,
                      fontSize = 12.sp,
                      lineHeight = 16.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Text(
                    text =
                      token.meaningId
                        ?: "Ketuk area paragraf untuk melihat terjemahan kalimat lengkap.",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }

                SpeakAudioButton(
                  onClick = { onSpeak(token.furigana ?: token.text) },
                  accentColor = accent,
                  testTag = "story_lookup_speak_button",
                )
                IconButton(
                  onClick = { activeLookup = null },
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("story_lookup_close_button"),
                ) {
                  Icon(Icons.Rounded.Close, contentDescription = "Tutup arti kata")
                }
              }
            }

            is StoryLookupSelection.Paragraph -> {
              val sentence = lookup.sentence
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(
                    text = sentence.indonesianMeaning,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  if (!sentence.romaji.isNullOrBlank()) {
                    Text(
                      text = sentence.romaji,
                      fontSize = 11.5.sp,
                      lineHeight = 16.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }

                SpeakAudioButton(
                  onClick = { onSpeak(sentence.plainJapanese) },
                  accentColor = accent,
                  testTag = "story_lookup_speak_button",
                )
                IconButton(
                  onClick = { activeLookup = null },
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("story_lookup_close_button"),
                ) {
                  Icon(Icons.Rounded.Close, contentDescription = "Tutup terjemahan paragraf")
                }
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RubyTextFlow(
  tokens: List<RubyToken>,
  showFurigana: Boolean,
  accentColor: Color,
  baseFontSize: TextUnit,
  furiganaFontSize: TextUnit,
  centerAlign: Boolean = false,
  onTokenClick: ((Int, RubyToken) -> Unit)? = null,
  selectedTokenIndex: Int? = null,
  highlightBg: Color = Color.Transparent,
) {
  FlowRow(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (centerAlign) Arrangement.Center else Arrangement.Start,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    tokens.forEachIndexed { idx, token ->
      val isInspectable =
        onTokenClick != null &&
          (!token.furigana.isNullOrBlank() || !token.meaningId.isNullOrBlank())
      val isSelected = selectedTokenIndex == idx

      if (!isInspectable && token.furigana.isNullOrBlank() && token.text.length > 1) {
        token.text.forEach { ch ->
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
          ) {
            if (showFurigana) {
              Spacer(modifier = Modifier.height((furiganaFontSize.value + 2).dp))
            }
            Text(
              text = ch.toString(),
              fontSize = baseFontSize,
              lineHeight = (baseFontSize.value + 6).sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      } else {
        Column(
          modifier =
            Modifier.clip(RoundedCornerShape(6.dp))
              .background(if (isSelected) highlightBg else Color.Transparent)
              .then(
                if (isInspectable) {
                  Modifier.clickable { onTokenClick(idx, token) }
                } else {
                  Modifier
                }
              )
              .padding(horizontal = if (isInspectable) 2.dp else 0.dp, vertical = 1.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Bottom,
        ) {
          if (showFurigana) {
            if (!token.furigana.isNullOrBlank()) {
              Text(
                text = token.furigana,
                fontSize = furiganaFontSize,
                lineHeight = (furiganaFontSize.value + 2).sp,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                textAlign = TextAlign.Center,
              )
            } else {
              Spacer(modifier = Modifier.height((furiganaFontSize.value + 2).dp))
            }
          }
          Text(
            text = token.text,
            fontSize = baseFontSize,
            lineHeight = (baseFontSize.value + 6).sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}

private fun storyColors(level: JlptLevel): Triple<Color, Color, Color> =
  when (level) {
    JlptLevel.N5 -> Triple(MintPrimary, MintLight, MintDark)
    JlptLevel.N4 -> Triple(SkyPrimary, SkyLight, SkyDark)
    JlptLevel.N3 -> Triple(BerryPrimary, BerryLight, BerryDark)
    JlptLevel.N2 -> Triple(IndigoPrimary, IndigoLight, IndigoDark)
    JlptLevel.N1 -> Triple(CrimsonPrimary, CrimsonLight, CrimsonDark)
  }
