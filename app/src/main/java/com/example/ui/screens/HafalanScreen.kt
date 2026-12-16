package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CardProgressEntity
import com.example.data.model.JlptLevel
import com.example.data.model.KanjiItem
import com.example.data.model.ParticleItem
import com.example.data.model.VocabItem
import com.example.ui.HafalanCategory
import com.example.ui.HafalanUiState
import com.example.ui.components.LevelBadge
import com.example.ui.components.SpeakAudioButton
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

private data class LevelPalette(
  val bg: Color,
  val accent: Color,
  val text: Color,
)

private fun levelPalette(level: JlptLevel): LevelPalette =
  when (level) {
    JlptLevel.N5 -> LevelPalette(MintLight, MintPrimary, MintDark)
    JlptLevel.N4 -> LevelPalette(SkyLight, SkyPrimary, SkyDark)
    JlptLevel.N3 -> LevelPalette(BerryLight, BerryPrimary, BerryDark)
    JlptLevel.N2 -> LevelPalette(IndigoLight, IndigoPrimary, IndigoDark)
    JlptLevel.N1 -> LevelPalette(CrimsonLight, CrimsonPrimary, CrimsonDark)
  }

@Composable
fun HafalanScreen(
  state: HafalanUiState,
  allKanji: List<KanjiItem>,
  allVocab: List<VocabItem>,
  allParticles: List<ParticleItem>,
  progressMap: Map<String, CardProgressEntity>,
  onSelectLevel: (JlptLevel?) -> Unit,
  onOpenChecklist: (HafalanCategory?) -> Unit,
  onStartSession: (JlptLevel, HafalanCategory, Boolean) -> Unit,
  onSelectOption: (Int) -> Unit,
  onNextQuestion: () -> Unit,
  onExitSession: () -> Unit,
  onToggleMastered: (String, String, Boolean) -> Unit,
  onSpeak: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val selectedLevel = state.selectedLevel

  when {
    state.isActive && state.isFinished && selectedLevel != null && state.selectedCategory != null -> {
      BackHandler { onExitSession() }
      HafalanResultView(
        level = selectedLevel,
        category = state.selectedCategory,
        state = state,
        allKanji = allKanji,
        allVocab = allVocab,
        allParticles = allParticles,
        progressMap = progressMap,
        onContinueRemaining = {
          onStartSession(selectedLevel, state.selectedCategory, false)
        },
        onPracticeAgain = {
          onStartSession(selectedLevel, state.selectedCategory, true)
        },
        onBackToCategories = onExitSession,
        modifier = modifier,
      )
    }
    state.isActive && selectedLevel != null && state.selectedCategory != null -> {
      BackHandler { onExitSession() }
      ActiveHafalanQuestionView(
        level = selectedLevel,
        category = state.selectedCategory,
        state = state,
        onSelectOption = onSelectOption,
        onNextQuestion = onNextQuestion,
        onExitSession = onExitSession,
        onSpeak = onSpeak,
        modifier = modifier,
      )
    }
    selectedLevel != null && state.viewingListCategory != null -> {
      BackHandler { onOpenChecklist(null) }
      HafalanChecklistView(
        level = selectedLevel,
        category = state.viewingListCategory,
        allKanji = allKanji,
        allVocab = allVocab,
        allParticles = allParticles,
        progressMap = progressMap,
        onBack = { onOpenChecklist(null) },
        onStartPractice = { onStartSession(selectedLevel, state.viewingListCategory, false) },
        onToggleMastered = onToggleMastered,
        onSpeak = onSpeak,
        modifier = modifier,
      )
    }
    selectedLevel != null -> {
      BackHandler { onSelectLevel(null) }
      HafalanCategoryHubView(
        level = selectedLevel,
        allKanji = allKanji,
        allVocab = allVocab,
        allParticles = allParticles,
        progressMap = progressMap,
        onBackToLevels = { onSelectLevel(null) },
        onStartCategory = { cat, reviewAll -> onStartSession(selectedLevel, cat, reviewAll) },
        onViewChecklist = { cat -> onOpenChecklist(cat) },
        modifier = modifier,
      )
    }
    else -> {
      HafalanLevelPickerView(
        allKanji = allKanji,
        allVocab = allVocab,
        allParticles = allParticles,
        progressMap = progressMap,
        onSelectLevel = { lvl -> onSelectLevel(lvl) },
        modifier = modifier,
      )
    }
  }
}

@Composable
private fun HafalanLevelPickerView(
  allKanji: List<KanjiItem>,
  allVocab: List<VocabItem>,
  allParticles: List<ParticleItem>,
  progressMap: Map<String, CardProgressEntity>,
  onSelectLevel: (JlptLevel) -> Unit,
  modifier: Modifier = Modifier,
) {
  val totalAll = allKanji.size + allVocab.size + allParticles.size
  val masteredAll =
    allKanji.count { progressMap[it.id]?.isMastered == true } +
      allVocab.count { progressMap[it.id]?.isMastered == true } +
      allParticles.count { progressMap[it.id]?.isMastered == true }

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
        Text(
          text = "Hafalan JLPT",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text =
            "Pilih level N5–N1 lalu pilih hafalan Kanji, Kosakata, atau Partikel. Jawab benar untuk menandai sudah hafal!",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        ToyCard(
          containerColor = MaterialTheme.colorScheme.surface,
          lipColor = CoralLight,
          cornerRadius = 24.dp,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Box(
              modifier = Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(CoralLight),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Psychology,
                contentDescription = null,
                tint = CoralPrimary,
                modifier = Modifier.size(30.dp),
              )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Total Hafalan Kamu",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "$masteredAll / $totalAll hafal",
                  style = MaterialTheme.typography.labelLarge,
                  color = CoralPrimary,
                )
              }
              val frac = if (totalAll > 0) masteredAll.toFloat() / totalAll else 0f
              LinearProgressIndicator(
                progress = { frac.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)),
                color = MintPrimary,
                trackColor = MintLight,
                strokeCap = StrokeCap.Round,
              )
            }
          }
        }
      }
    }

    items(JlptLevel.entries) { level ->
      val palette = levelPalette(level)
      val kanjiList = allKanji.filter { it.level == level }
      val vocabList = allVocab.filter { it.level == level }
      val particleList = allParticles.filter { it.level == level }

      val kanjiMastered = kanjiList.count { progressMap[it.id]?.isMastered == true }
      val vocabMastered = vocabList.count { progressMap[it.id]?.isMastered == true }
      val particleMastered = particleList.count { progressMap[it.id]?.isMastered == true }

      val levelTotal = kanjiList.size + vocabList.size + particleList.size
      val levelMastered = kanjiMastered + vocabMastered + particleMastered
      val levelFraction =
        if (levelTotal > 0) (levelMastered.toFloat() / levelTotal).coerceIn(0f, 1f) else 0f

      Box(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
        ToyCard(
          containerColor = palette.bg,
          lipColor = palette.accent,
          cornerRadius = 24.dp,
          onClick = { onSelectLevel(level) },
          testTag = "hafalan_level_${level.name.lowercase()}",
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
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
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "${level.label} • ${level.subtitle}",
                  style = MaterialTheme.typography.titleMedium,
                  color = palette.text,
                )
                Text(
                  text = "$levelMastered / $levelTotal materi sudah hafal",
                  style = MaterialTheme.typography.bodyMedium,
                  color = palette.text.copy(alpha = 0.85f),
                )
              }
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Buka hafalan ${level.badgeText}",
                tint = palette.accent,
              )
            }

            LinearProgressIndicator(
              progress = { levelFraction },
              modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
              color = palette.accent,
              trackColor = Color.White.copy(alpha = 0.7f),
              strokeCap = StrokeCap.Round,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              MiniStatBadge("Kanji $kanjiMastered/${kanjiList.size}", palette.accent)
              MiniStatBadge("Kosakata $vocabMastered/${vocabList.size}", palette.accent)
              MiniStatBadge("Partikel $particleMastered/${particleList.size}", palette.accent)
            }
          }
        }
      }
    }

    item { Spacer(Modifier.height(12.dp)) }
  }
}

@Composable
private fun MiniStatBadge(text: String, accent: Color) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = Color.White.copy(alpha = 0.78f),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = accent,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@Composable
private fun HafalanCategoryHubView(
  level: JlptLevel,
  allKanji: List<KanjiItem>,
  allVocab: List<VocabItem>,
  allParticles: List<ParticleItem>,
  progressMap: Map<String, CardProgressEntity>,
  onBackToLevels: () -> Unit,
  onStartCategory: (HafalanCategory, Boolean) -> Unit,
  onViewChecklist: (HafalanCategory) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = levelPalette(level)
  val kanjiList = allKanji.filter { it.level == level }
  val vocabList = allVocab.filter { it.level == level }
  val particleList = allParticles.filter { it.level == level }

  val kanjiMastered = kanjiList.count { progressMap[it.id]?.isMastered == true }
  val vocabMastered = vocabList.count { progressMap[it.id]?.isMastered == true }
  val particleMastered = particleList.count { progressMap[it.id]?.isMastered == true }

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
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IconButton(
            onClick = onBackToLevels,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("hafalan_back_levels"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Kembali ke daftar level",
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              LevelBadge(text = level.badgeText, bgColor = palette.accent, textColor = Color.White)
              Text(
                text = "Pilih Kategori Hafalan",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
              )
            }
            Text(
              text = "Jawab soal dengan benar untuk otomatis menandai materi sudah hafal",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    item {
      Box(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
        HafalanCategoryChoiceCard(
          symbol = "漢",
          category = HafalanCategory.KANJI,
          mastered = kanjiMastered,
          total = kanjiList.size,
          bgColor = MintLight,
          accentColor = MintPrimary,
          textColor = MintDark,
          onStart = { onStartCategory(HafalanCategory.KANJI, false) },
          onPracticeAll = { onStartCategory(HafalanCategory.KANJI, true) },
          onViewList = { onViewChecklist(HafalanCategory.KANJI) },
          testTag = "hafalan_cat_kanji",
        )
      }
    }

    item {
      Box(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
        HafalanCategoryChoiceCard(
          symbol = "語",
          category = HafalanCategory.VOCAB,
          mastered = vocabMastered,
          total = vocabList.size,
          bgColor = SkyLight,
          accentColor = SkyPrimary,
          textColor = SkyDark,
          onStart = { onStartCategory(HafalanCategory.VOCAB, false) },
          onPracticeAll = { onStartCategory(HafalanCategory.VOCAB, true) },
          onViewList = { onViewChecklist(HafalanCategory.VOCAB) },
          testTag = "hafalan_cat_vocab",
        )
      }
    }

    item {
      Box(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
        HafalanCategoryChoiceCard(
          symbol = "は",
          category = HafalanCategory.PARTIKEL,
          mastered = particleMastered,
          total = particleList.size,
          bgColor = TangerineLight,
          accentColor = TangerinePrimary,
          textColor = TangerineDark,
          onStart = { onStartCategory(HafalanCategory.PARTIKEL, false) },
          onPracticeAll = { onStartCategory(HafalanCategory.PARTIKEL, true) },
          onViewList = { onViewChecklist(HafalanCategory.PARTIKEL) },
          testTag = "hafalan_cat_partikel",
        )
      }
    }

    item { Spacer(Modifier.height(12.dp)) }
  }
}

@Composable
private fun HafalanCategoryChoiceCard(
  symbol: String,
  category: HafalanCategory,
  mastered: Int,
  total: Int,
  bgColor: Color,
  accentColor: Color,
  textColor: Color,
  onStart: () -> Unit,
  onPracticeAll: () -> Unit,
  onViewList: () -> Unit,
  testTag: String,
) {
  val allDone = total > 0 && mastered >= total
  val fraction = if (total > 0) (mastered.toFloat() / total).coerceIn(0f, 1f) else 0f

  ToyCard(
    containerColor = bgColor,
    lipColor = accentColor,
    cornerRadius = 24.dp,
    onClick = onStart,
    testTag = testTag,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier = Modifier.size(58.dp).clip(RoundedCornerShape(18.dp)).background(accentColor),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = symbol,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = category.label,
              style = MaterialTheme.typography.titleLarge,
              color = textColor,
            )
            if (allDone) {
              LevelBadge(text = "HAFAL SEMUA ✓", bgColor = MintPrimary, textColor = Color.White)
            }
          }
          Text(
            text = category.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = textColor.copy(alpha = 0.85f),
          )
          Text(
            text = "$mastered / $total sudah hafal",
            style = MaterialTheme.typography.labelLarge,
            color = accentColor,
          )
        }
      }

      LinearProgressIndicator(
        progress = { fraction },
        modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(50)),
        color = accentColor,
        trackColor = Color.White.copy(alpha = 0.75f),
        strokeCap = StrokeCap.Round,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        ToyButton(
          text = if (allDone) "Latih Ulang" else "Mulai Hafalan",
          onClick = if (allDone) onPracticeAll else onStart,
          containerColor = accentColor,
          icon = Icons.Rounded.PlayArrow,
          modifier = Modifier.weight(1f),
          testTag = "${testTag}_start",
        )
        OutlinedButton(
          onClick = onViewList,
          modifier = Modifier.height(52.dp).minimumInteractiveComponentSize().testTag("${testTag}_list"),
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(1.5.dp, accentColor),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.List,
            contentDescription = "Lihat daftar ${category.label}",
            tint = textColor,
            modifier = Modifier.size(20.dp),
          )
          Spacer(Modifier.size(6.dp))
          Text(
            text = "Daftar",
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
          )
        }
      }
    }
  }
}

@Composable
private fun ActiveHafalanQuestionView(
  level: JlptLevel,
  category: HafalanCategory,
  state: HafalanUiState,
  onSelectOption: (Int) -> Unit,
  onNextQuestion: () -> Unit,
  onExitSession: () -> Unit,
  onSpeak: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val question = state.questions.getOrNull(state.currentIndex) ?: return
  val progress = (state.currentIndex + 1).toFloat() / state.questions.size.coerceAtLeast(1)
  val hasAnswered = state.selectedOptionIndex != null

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(
          onClick = onExitSession,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("hafalan_exit_button"),
        ) {
          Icon(Icons.Rounded.Close, contentDescription = "Keluar sesi hafalan")
        }
        Text(
          text = "${category.label} ${level.badgeText} • ${state.currentIndex + 1}/${state.questions.size}",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        LevelBadge(
          text = "Hafal +${state.newlyMasteredCount}",
          bgColor = MintLight,
          textColor = MintDark,
        )
      }

      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)),
        color = MintPrimary,
        trackColor = MintLight,
        strokeCap = StrokeCap.Round,
      )

      ToyCard(
        containerColor = MaterialTheme.colorScheme.surface,
        lipColor = BerryLight,
        cornerRadius = 28.dp,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(22.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (question.wasAlreadyMastered) {
            LevelBadge(
              text = "Sudah Pernah Hafal ✓",
              bgColor = MintLight,
              textColor = MintDark,
            )
          } else {
            LevelBadge(
              text = "Target Hafal Baru",
              bgColor = SunnyGoldLight,
              textColor = SunnyGoldDark,
            )
          }

          Text(
            text = question.prompt,
            fontSize =
              when {
                category == HafalanCategory.PARTIKEL -> 24.sp
                question.prompt.length <= 2 -> 64.sp
                else -> 36.sp
              },
            lineHeight = if (category == HafalanCategory.PARTIKEL) 34.sp else 44.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )

          Text(
            text = question.subPrompt,
            style = MaterialTheme.typography.titleMedium,
            color = BerryPrimary,
            textAlign = TextAlign.Center,
          )

          if (question.speakText.isNotBlank()) {
            SpeakAudioButton(
              onClick = { onSpeak(question.speakText) },
              accentColor = BerryPrimary,
            )
          }
        }
      }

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
            isSelected -> Triple(CoralLight, CoralPrimary, CoralDark)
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
          cornerRadius = 20.dp,
          onClick = if (!hasAnswered) ({ onSelectOption(index) }) else null,
          testTag = "hafalan_option_$index",
        ) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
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
                if (wasCorrect) "✓ Benar! Materi ini otomatis ditandai Sudah Hafal"
                else "Belum tepat — yuk ingat lagi nanti ya!",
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
            if (state.currentIndex + 1 >= state.questions.size) "Lihat Ringkasan Hafalan"
            else "Lanjut Berikutnya",
          onClick = onNextQuestion,
          containerColor = BerryPrimary,
          icon = Icons.AutoMirrored.Rounded.ArrowForward,
          modifier = Modifier.fillMaxWidth(),
          testTag = "hafalan_next_button",
        )
      }

      Spacer(Modifier.height(16.dp))
    }
  }
}

@Composable
private fun HafalanResultView(
  level: JlptLevel,
  category: HafalanCategory,
  state: HafalanUiState,
  allKanji: List<KanjiItem>,
  allVocab: List<VocabItem>,
  allParticles: List<ParticleItem>,
  progressMap: Map<String, CardProgressEntity>,
  onContinueRemaining: () -> Unit,
  onPracticeAgain: () -> Unit,
  onBackToCategories: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val totalInCategory =
    when (category) {
      HafalanCategory.KANJI -> allKanji.count { it.level == level }
      HafalanCategory.VOCAB -> allVocab.count { it.level == level }
      HafalanCategory.PARTIKEL -> allParticles.count { it.level == level }
    }
  val masteredInCategory =
    when (category) {
      HafalanCategory.KANJI ->
        allKanji.count { it.level == level && progressMap[it.id]?.isMastered == true }
      HafalanCategory.VOCAB ->
        allVocab.count { it.level == level && progressMap[it.id]?.isMastered == true }
      HafalanCategory.PARTIKEL ->
        allParticles.count { it.level == level && progressMap[it.id]?.isMastered == true }
    }
  val remainingCount = (totalInCategory - masteredInCategory).coerceAtLeast(0)
  val totalQ = state.questions.size.coerceAtLeast(1)

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    ToyCard(
      modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
      containerColor = MintLight,
      lipColor = MintPrimary,
      cornerRadius = 28.dp,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.CheckCircle,
          contentDescription = null,
          tint = MintDark,
          modifier = Modifier.size(64.dp),
        )
        LevelBadge(
          text = "${category.label} ${level.badgeText}",
          bgColor = MintPrimary,
          textColor = Color.White,
        )
        Text(
          text =
            if (state.newlyMasteredCount > 0) "${state.newlyMasteredCount} Hafalan Baru Tersimpan!"
            else "Sesi Latihan Selesai!",
          style = MaterialTheme.typography.headlineMedium,
          color = MintDark,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "Jawaban benar: ${state.correctCount} dari $totalQ soal",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "Total hafal ${category.label} ${level.badgeText}: $masteredInCategory / $totalInCategory",
          style = MaterialTheme.typography.bodyLarge,
          color = MintDark,
          textAlign = TextAlign.Center,
        )

        val frac =
          if (totalInCategory > 0) (masteredInCategory.toFloat() / totalInCategory).coerceIn(0f, 1f)
          else 0f
        LinearProgressIndicator(
          progress = { frac },
          modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)),
          color = MintPrimary,
          trackColor = Color.White,
          strokeCap = StrokeCap.Round,
        )

        Spacer(Modifier.height(4.dp))

        if (remainingCount > 0) {
          ToyButton(
            text = "Hafal Sisa Materi ($remainingCount belum hafal)",
            onClick = onContinueRemaining,
            containerColor = MintPrimary,
            icon = Icons.Rounded.PlayArrow,
            modifier = Modifier.fillMaxWidth(),
            testTag = "hafalan_continue_remaining",
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ToyButton(
            text = "Latih Ulang",
            onClick = onPracticeAgain,
            containerColor = SkyPrimary,
            icon = Icons.Rounded.Refresh,
            modifier = Modifier.weight(1f),
            testTag = "hafalan_practice_again",
          )
          ToyButton(
            text = "Kategori",
            onClick = onBackToCategories,
            containerColor = BerryPrimary,
            modifier = Modifier.weight(1f),
            testTag = "hafalan_back_categories",
          )
        }
      }
    }
  }
}

private data class ChecklistRowModel(
  val id: String,
  val categoryLabel: String,
  val title: String,
  val subtitle: String,
  val meaning: String,
  val speakText: String,
)

@Composable
private fun HafalanChecklistView(
  level: JlptLevel,
  category: HafalanCategory,
  allKanji: List<KanjiItem>,
  allVocab: List<VocabItem>,
  allParticles: List<ParticleItem>,
  progressMap: Map<String, CardProgressEntity>,
  onBack: () -> Unit,
  onStartPractice: () -> Unit,
  onToggleMastered: (String, String, Boolean) -> Unit,
  onSpeak: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val rows: List<ChecklistRowModel> =
    when (category) {
      HafalanCategory.KANJI ->
        allKanji
          .filter { it.level == level }
          .map {
            ChecklistRowModel(
              id = it.id,
              categoryLabel = "Kanji ${level.badgeText}",
              title = it.kanji,
              subtitle = "On: ${it.onyomi} • Kun: ${it.kunyomi}",
              meaning = it.meaningId,
              speakText = it.exampleWord,
            )
          }
      HafalanCategory.VOCAB ->
        allVocab
          .filter { it.level == level }
          .map {
            ChecklistRowModel(
              id = it.id,
              categoryLabel = "Kosakata ${level.badgeText}",
              title = it.word,
              subtitle = "${it.reading} (${it.romaji})",
              meaning = it.meaningId,
              speakText = it.word,
            )
          }
      HafalanCategory.PARTIKEL ->
        allParticles
          .filter { it.level == level }
          .map {
            ChecklistRowModel(
              id = it.id,
              categoryLabel = "Partikel ${level.badgeText}",
              title = it.particle,
              subtitle = "${it.romaji} • ${it.fullSentenceJp}",
              meaning = it.meaningId,
              speakText = it.fullSentenceJp,
            )
          }
    }

  val masteredCount = rows.count { progressMap[it.id]?.isMastered == true }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Column(
        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("hafalan_list_back"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Kembali ke kategori",
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Daftar ${category.label} ${level.badgeText}",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "$masteredCount / ${rows.size} sudah hafal",
              style = MaterialTheme.typography.bodyMedium,
              color = MintDark,
            )
          }
          ToyButton(
            text = "Hafalkan",
            onClick = onStartPractice,
            containerColor = MintPrimary,
            icon = Icons.Rounded.PlayArrow,
            testTag = "hafalan_list_start_button",
          )
        }
      }
    }

    items(rows, key = { it.id }) { row ->
      val isMastered = progressMap[row.id]?.isMastered == true
      Box(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
        ToyCard(
          containerColor = if (isMastered) MintLight else MaterialTheme.colorScheme.surface,
          lipColor = if (isMastered) MintPrimary else MaterialTheme.colorScheme.outline,
          cornerRadius = 18.dp,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            SpeakAudioButton(onClick = { onSpeak(row.speakText) }, accentColor = BerryPrimary)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "${row.title} — ${row.meaning}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = row.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = { onToggleMastered(row.id, row.categoryLabel, isMastered) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("toggle_${row.id}"),
            ) {
              Icon(
                imageVector =
                  if (isMastered) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (isMastered) "Sudah hafal" else "Tandai sudah hafal",
                tint = if (isMastered) MintDark else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }

    item { Spacer(Modifier.height(12.dp)) }
  }
}
