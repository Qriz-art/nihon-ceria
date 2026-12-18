package com.example.data.repository

import com.example.data.curriculum.ChoukaiN5N3Curriculum
import com.example.data.curriculum.ChoukaiQuestion
import com.example.data.curriculum.CuratedExamGrammarItem
import com.example.data.curriculum.CuratedJlptItem
import com.example.data.curriculum.HiraganaCurriculum
import com.example.data.curriculum.JapaneseExamAuthenticN5N3
import com.example.data.curriculum.JapaneseExamGrammarN5N3
import com.example.data.curriculum.KanjiN5N4Curriculum
import com.example.data.curriculum.KanjiStrokesN5
import com.example.data.curriculum.KatakanaCurriculum
import com.example.data.curriculum.ParticleCurriculum
import com.example.data.curriculum.StoryCurriculum
import com.example.data.curriculum.VocabCurriculum
import com.example.data.local.AppThemeMode
import com.example.data.local.CardProgressEntity
import com.example.data.local.StudyDao
import com.example.data.local.UserStatsEntity
import com.example.data.model.DailyExamItem
import com.example.data.model.FlashcardDeckType
import com.example.data.model.FlashcardItem
import com.example.data.model.JlptLevel
import com.example.data.model.KanaItem
import com.example.data.model.KanaType
import com.example.data.model.KanjiItem
import com.example.data.model.LevelFilter
import com.example.data.model.ParticleItem
import com.example.data.model.StoryItem
import com.example.data.model.VocabItem
import com.example.data.remote.MappedPremiumContent
import com.example.data.remote.PremiumContentPayload
import com.example.data.remote.PremiumContentRepository
import com.example.data.remote.toMapped
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class JapaneseLearningRepository(
  private val studyDao: StudyDao,
  private val premiumContentRepository: PremiumContentRepository? = null,
) {

  val hiraganaList: List<KanaItem> = HiraganaCurriculum.items
  val katakanaList: List<KanaItem> = KatakanaCurriculum.items

  // Materi N5 tetap dibundel agar aplikasi bisa dipakai luring sejak awal.
  // Materi N4–N1 (premium) hanya berasal dari Cloudflare Worker.
  private val bundledN5Kanji: List<KanjiItem> =
    KanjiN5N4Curriculum.n5Kanji.map { item ->
      item.copy(strokePaths = KanjiStrokesN5.strokes[item.kanji].orEmpty())
    }
  private val bundledN5Vocab: List<VocabItem> =
    VocabCurriculum.items.filter { it.level == JlptLevel.N5 }
  private val bundledN5Particles: List<ParticleItem> =
    ParticleCurriculum.items.filter { it.level == JlptLevel.N5 }
  private val bundledN5Stories: List<StoryItem> =
    StoryCurriculum.stories.filter { it.level == JlptLevel.N5 }
  private val bundledN5Choukai: List<ChoukaiQuestion> =
    ChoukaiN5N3Curriculum.items.filter { it.level == JlptLevel.N5 }
  private val bundledN5Exam: List<CuratedJlptItem> =
    JapaneseExamAuthenticN5N3.items.filter { it.level == JlptLevel.N5 }
  private val bundledN5Grammar: List<CuratedExamGrammarItem> =
    JapaneseExamGrammarN5N3.items.filter { it.level == JlptLevel.N5 }

  @Volatile private var premiumContent: MappedPremiumContent? = null

  private val _contentVersion = MutableStateFlow(0)
  val contentVersion: StateFlow<Int> = _contentVersion.asStateFlow()

  val allKanji: List<KanjiItem>
    get() = bundledN5Kanji + (premiumContent?.kanji ?: emptyList())

  val allVocab: List<VocabItem>
    get() = bundledN5Vocab + (premiumContent?.vocab ?: emptyList())

  val allParticles: List<ParticleItem>
    get() = bundledN5Particles + (premiumContent?.particles ?: emptyList())

  val allStories: List<StoryItem>
    get() = bundledN5Stories + (premiumContent?.stories ?: emptyList())

  fun getChoukaiByLevel(level: JlptLevel): List<ChoukaiQuestion> =
    bundledN5Choukai.filter { it.level == level } +
      (premiumContent?.choukai?.filter { it.level == level } ?: emptyList())

  fun getExamCuratedByLevel(level: JlptLevel): List<CuratedJlptItem> =
    bundledN5Exam.filter { it.level == level } +
      (premiumContent?.examCurated?.filter { it.level == level } ?: emptyList())

  fun getExamGrammarByLevel(level: JlptLevel): List<CuratedExamGrammarItem> =
    bundledN5Grammar.filter { it.level == level } +
      (premiumContent?.examGrammar?.filter { it.level == level } ?: emptyList())

  fun loadCachedPremiumContent() {
    val repo = premiumContentRepository ?: return
    if (premiumContent != null) return
    repo.loadCached()?.let(::applyPremiumContent)
  }

  suspend fun syncPremiumContent(force: Boolean = false): Result<Boolean> {
    val repo = premiumContentRepository ?: return Result.success(false)
    return repo.refresh(force).map { payload ->
      applyPremiumContent(payload)
      true
    }
  }

  fun clearPremiumContent() {
    premiumContentRepository?.clearCache()
    if (premiumContent != null) {
      premiumContent = null
      _contentVersion.value = _contentVersion.value + 1
    }
  }

  private fun applyPremiumContent(payload: PremiumContentPayload) {
    val mapped = payload.toMapped()
    premiumContent =
      MappedPremiumContent(
        kanji = mapped.kanji.filter { it.level != JlptLevel.N5 },
        vocab = mapped.vocab.filter { it.level != JlptLevel.N5 },
        particles = mapped.particles.filter { it.level != JlptLevel.N5 },
        stories = mapped.stories.filter { it.level != JlptLevel.N5 },
        choukai = mapped.choukai.filter { it.level != JlptLevel.N5 },
        examCurated = mapped.examCurated.filter { it.level != JlptLevel.N5 },
        examGrammar = mapped.examGrammar.filter { it.level != JlptLevel.N5 },
        dailyExam = mapped.dailyExam,
      )
    _contentVersion.value = _contentVersion.value + 1
  }

  val progressMapFlow: Flow<Map<String, CardProgressEntity>> =
    studyDao.getAllProgress().map { list -> list.associateBy { it.cardId } }

  val statsFlow: Flow<UserStatsEntity> =
    studyDao.getStats().map { it ?: UserStatsEntity() }

  fun getKanjiByLevel(level: JlptLevel): List<KanjiItem> =
    allKanji.filter { it.level == level }

  fun getVocabByLevel(level: JlptLevel): List<VocabItem> =
    allVocab.filter { it.level == level }

  fun getParticlesByLevel(level: JlptLevel): List<ParticleItem> =
    allParticles.filter { it.level == level }

  fun getDailyExamByLevel(level: JlptLevel): List<DailyExamItem> =
    premiumContent?.dailyExam?.filter { it.level == level } ?: emptyList()

  fun getFlashcards(
    deckType: FlashcardDeckType,
    levelFilter: LevelFilter,
  ): List<FlashcardItem> {
    val kanjiCards =
      if (deckType == FlashcardDeckType.ALL || deckType == FlashcardDeckType.KANJI) {
        allKanji
          .filter {
            when (levelFilter) {
              LevelFilter.ALL -> true
              LevelFilter.N5 -> it.level == JlptLevel.N5
              LevelFilter.N4 -> it.level == JlptLevel.N4
              LevelFilter.N3 -> it.level == JlptLevel.N3
              LevelFilter.N2 -> it.level == JlptLevel.N2
              LevelFilter.N1 -> it.level == JlptLevel.N1
              LevelFilter.KANA -> false
            }
          }
          .map { kanji ->
            FlashcardItem(
              id = kanji.id,
              frontTitle = kanji.kanji,
              frontSub = "${kanji.strokeCount} goresan",
              badge = kanji.level.badgeText,
              sourceLabel = "Kanji ${kanji.level.badgeText}",
              reading = "On: ${kanji.onyomi}  •  Kun: ${kanji.kunyomi}",
              romaji = kanji.exampleReading,
              meaning = kanji.meaningId,
              detailLabel = kanji.kidsTip,
              example = "${kanji.exampleWord} (${kanji.exampleReading}) = ${kanji.exampleMeaningId}",
              speakText = kanji.exampleWord,
              accentKey = kanji.level.name,
            )
          }
      } else {
        emptyList()
      }

    val vocabCards =
      if (deckType == FlashcardDeckType.ALL || deckType == FlashcardDeckType.VOCAB) {
        allVocab
          .filter {
            when (levelFilter) {
              LevelFilter.ALL -> true
              LevelFilter.N5 -> it.level == JlptLevel.N5
              LevelFilter.N4 -> it.level == JlptLevel.N4
              LevelFilter.N3 -> it.level == JlptLevel.N3
              LevelFilter.N2 -> it.level == JlptLevel.N2
              LevelFilter.N1 -> it.level == JlptLevel.N1
              LevelFilter.KANA -> false
            }
          }
          .map { vocab ->
            FlashcardItem(
              id = vocab.id,
              frontTitle = vocab.word,
              frontSub = vocab.category,
              badge = vocab.level.badgeText,
              sourceLabel = "Kosakata ${vocab.level.badgeText}",
              reading = vocab.reading,
              romaji = vocab.romaji,
              meaning = vocab.meaningId,
              detailLabel = vocab.exampleMeaningId,
              example = vocab.exampleSentence,
              speakText = vocab.word,
              accentKey = vocab.level.name,
            )
          }
      } else {
        emptyList()
      }

    val hiraCards =
      if (
        (deckType == FlashcardDeckType.ALL && levelFilter == LevelFilter.KANA) ||
          deckType == FlashcardDeckType.HIRAGANA
      ) {
        hiraganaList.map { it.toFlashcard() }
      } else {
        emptyList()
      }

    val kataCards =
      if (
        (deckType == FlashcardDeckType.ALL && levelFilter == LevelFilter.KANA) ||
          deckType == FlashcardDeckType.KATAKANA
      ) {
        katakanaList.map { it.toFlashcard() }
      } else {
        emptyList()
      }

    return kanjiCards + vocabCards + hiraCards + kataCards
  }

  private fun KanaItem.toFlashcard(): FlashcardItem =
    FlashcardItem(
      id = id,
      frontTitle = character,
      frontSub = rowLabel,
      badge = if (type == KanaType.HIRAGANA) "あ" else "ア",
      sourceLabel = type.label,
      reading = character,
      romaji = romaji,
      meaning = "Bunyi: $romaji",
      detailLabel = mnemonic,
      example = "$exampleWord ($exampleReading) = $exampleMeaning",
      speakText = character,
      accentKey = type.name,
    )

  suspend fun markCardReviewed(cardId: String, category: String, mastered: Boolean) {
    val existing = studyDao.getProgressById(cardId)
    val updated =
      CardProgressEntity(
        cardId = cardId,
        category = category,
        isMastered = mastered,
        reviewCount = (existing?.reviewCount ?: 0) + 1,
        lastReviewedAt = System.currentTimeMillis(),
        hafalanWeight = existing?.hafalanWeight ?: 100f,
      )
    studyDao.upsertProgress(updated)
  }

  suspend fun updateHafalanWeight(cardId: String, category: String, weight: Float) {
    val existing = studyDao.getProgressById(cardId)
    if (existing == null) {
      studyDao.upsertProgress(
        CardProgressEntity(
          cardId = cardId,
          category = category,
          isMastered = false,
          reviewCount = 0,
          hafalanWeight = weight,
        )
      )
    } else {
      studyDao.updateHafalanWeight(cardId, weight)
    }
  }

  suspend fun markStoryCompleted(storyId: String) {
    val existing = studyDao.getProgressById(storyId)
    studyDao.upsertProgress(
      CardProgressEntity(
        cardId = storyId,
        category = "Cerita Dongeng",
        isMastered = true,
        reviewCount = (existing?.reviewCount ?: 0) + 1,
        lastReviewedAt = System.currentTimeMillis(),
        hafalanWeight = existing?.hafalanWeight ?: 100f,
      )
    )
  }

  suspend fun recordQuizCompletion(correctCount: Int, totalCount: Int) {
    val current = studyDao.getStatsOnce() ?: UserStatsEntity()
    val scorePercent = if (totalCount > 0) (correctCount * 100) / totalCount else 0
    studyDao.upsertStats(
      current.copy(
        quizzesCompleted = current.quizzesCompleted + 1,
        bestQuizScore = maxOf(current.bestQuizScore, scorePercent),
        currentStreak = current.currentStreak + 1,
      )
    )
  }

  suspend fun recordDailyExamCompletion(
    correctCount: Int,
    totalCount: Int,
    todayDate: String,
    yesterdayDate: String,
  ) {
    val current = studyDao.getStatsOnce() ?: UserStatsEntity()
    val scorePercent = if (totalCount > 0) (correctCount * 100) / totalCount else 0
    val alreadyDoneToday = current.lastDailyQuizDate == todayDate

    if (alreadyDoneToday) {
      studyDao.upsertStats(
        current.copy(
          bestQuizScore = maxOf(current.bestQuizScore, scorePercent),
          lastDailyQuizScore = maxOf(current.lastDailyQuizScore, scorePercent),
        )
      )
    } else {
      val newStreak =
        if (current.lastDailyQuizDate == yesterdayDate) current.dailyStreak + 1 else 1
      studyDao.upsertStats(
        current.copy(
          quizzesCompleted = current.quizzesCompleted + 1,
          bestQuizScore = maxOf(current.bestQuizScore, scorePercent),
          dailyStreak = newStreak,
          lastDailyQuizDate = todayDate,
          lastDailyQuizScore = scorePercent,
        )
      )
    }
  }

  suspend fun setThemeMode(mode: AppThemeMode) {
    val current = studyDao.getStatsOnce() ?: UserStatsEntity()
    studyDao.upsertStats(current.copy(themeMode = mode.name))
  }

  suspend fun addStars(stars: Int) {
    val current = studyDao.getStatsOnce() ?: UserStatsEntity()
    studyDao.upsertStats(current.copy(totalStars = current.totalStars + stars))
  }

  suspend fun resetProgress() {
    val currentTheme = (studyDao.getStatsOnce() ?: UserStatsEntity()).themeMode
    studyDao.clearProgress()
    studyDao.clearStats()
    studyDao.upsertStats(UserStatsEntity(themeMode = currentTheme))
  }

  fun getTodayDateString(): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return fmt.format(Calendar.getInstance().time)
  }

  fun getYesterdayDateString(): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    return fmt.format(cal.time)
  }
}
