package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.ChoukaiMode
import com.example.data.curriculum.ChoukaiQuestion
import com.example.data.curriculum.ChoukaiQuestionBank
import com.example.data.curriculum.ExamCategory
import com.example.data.curriculum.ExamQuestion
import com.example.data.curriculum.JapaneseExamQuestionBank
import com.example.data.local.AppThemeMode
import com.example.data.local.CardProgressEntity
import com.example.data.local.UserStatsEntity
import com.example.data.model.FlashcardDeckType
import com.example.data.model.FlashcardItem
import com.example.data.model.JlptLevel
import com.example.data.model.KanaGroup
import com.example.data.model.KanaItem
import com.example.data.model.KanaType
import com.example.data.model.KanjiItem
import com.example.data.model.LevelFilter
import com.example.data.model.ParticleItem
import com.example.data.model.StoryItem
import com.example.data.model.VocabItem
import com.example.data.repository.JapaneseLearningRepository
import com.example.ui.components.KANJI_CHAPTER_SIZE
import com.example.ui.components.KanjiStrokeMatcher
import com.example.ui.components.StrokeMatchResult
import com.example.ui.components.StrokePoint
import com.example.util.KanaRomajiConverter

import java.util.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class JlptTab(val label: String) {
  KANJI("Kanji (æ¼¢å­—)"),
  VOCAB("Kosakata (ã“ã¨ã°)"),
}

enum class QuizTopic(val label: String, val subtitle: String) {
  HIRAGANA("Hiragana", "Tebak huruf dasar ã‚ã„ã†"),
  KATAKANA("Katakana", "Tebak huruf serapan ã‚¢ã‚¤ã‚¦"),
  KANJI_N5("Kanji N5", "Kanji dasar pemula"),
  KANJI_N4("Kanji N4", "Kanji menengah awal"),
  KANJI_N3("Kanji N3", "Kanji tantangan N3"),
  KANJI_N2("Kanji N2", "Kanji menengah atas N2"),
  KANJI_N1("Kanji N1", "Kanji tingkat mahir N1"),
  VOCAB_ALL("Kosakata N5-N1", "Tebak arti kosakata seru"),
  MIXED("Campuran Semua", "Semua materi sekaligus!"),
}

data class QuizQuestion(
  val prompt: String,
  val subPrompt: String?,
  val speakText: String?,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String,
)

data class QuizUiState(
  val isActive: Boolean = false,
  val isFinished: Boolean = false,
  val topic: QuizTopic = QuizTopic.HIRAGANA,
  val questions: List<QuizQuestion> = emptyList(),
  val currentIndex: Int = 0,
  val selectedOptionIndex: Int? = null,
  val correctCount: Int = 0,
  val currentStreak: Int = 0,
  val bestStreakInRun: Int = 0,
)

data class FlashcardUiState(
  val deckType: FlashcardDeckType = FlashcardDeckType.KANJI,
  val levelFilter: LevelFilter = LevelFilter.N5,
  val onlyUnmastered: Boolean = false,
  val cards: List<FlashcardItem> = emptyList(),
  val currentIndex: Int = 0,
  val isFlipped: Boolean = false,
  val sessionCompleted: Boolean = false,
  val sessionMastered: Int = 0,
)

data class StoryUiState(
  val levelFilter: LevelFilter = LevelFilter.ALL,
  val activeStoryId: String? = null,
  val activeChapterIndex: Int = 0,
  val showIndonesianMeaning: Boolean = false,
  val showFurigana: Boolean = true,
)

data class DailyQuizUiState(
  val selectedLevel: JlptLevel = JlptLevel.N5,
  val isActive: Boolean = false,
  val isFinished: Boolean = false,
  val isPracticeReplay: Boolean = false,
  val questions: List<QuizQuestion> = emptyList(),
  val currentIndex: Int = 0,
  val selectedOptionIndex: Int? = null,
  val correctCount: Int = 0,
  val currentStreak: Int = 0,
  val todayDate: String = "",
)

enum class LevelWorkspaceTab(val label: String) {
  KANJI("Kanji"),
  VOCAB("Kosakata"),
  WRITE("Tulis"),
  FLASHCARD("Flashcard"),
  QUIZ("Kuis"),
}

enum class LevelQuizMode(val label: String, val subtitle: String) {
  KANJI("Kuis Kanji", "Tebak arti Kanji di level ini"),
  VOCAB("Kuis Kosakata", "Tebak arti Kosakata di level ini"),
  MIXED("Kuis Campuran", "Gabungan Kanji & Kosakata level ini"),
}

data class LevelWorkspaceUiState(
  val level: JlptLevel = JlptLevel.N5,
  val activeTab: LevelWorkspaceTab = LevelWorkspaceTab.KANJI,
  val searchQuery: String = "",
  val selectedVocabCategory: String = "Semua",
  val selectedKanjiChapterIndex: Int = 0,
  val writeKanjiIndex: Int = 0,
  val flashcardDeckType: FlashcardDeckType = FlashcardDeckType.ALL,
  val flashcardOnlyUnmastered: Boolean = false,
  val flashcards: List<FlashcardItem> = emptyList(),
  val flashcardIndex: Int = 0,
  val isFlashcardFlipped: Boolean = false,
  val flashcardSessionCompleted: Boolean = false,
  val flashcardSessionMastered: Int = 0,
  val activeQuizMode: LevelQuizMode = LevelQuizMode.MIXED,
  val quiz: QuizUiState = QuizUiState(),
)

data class ExamUiState(
  val selectedLevel: JlptLevel = JlptLevel.N5,
  val selectedCategory: ExamCategory = ExamCategory.ALL,
  val timerEnabled: Boolean = false,
  val durationSeconds: Int = JapaneseExamQuestionBank.EXAM_TIMER_SECONDS,
  val remainingSeconds: Int = JapaneseExamQuestionBank.EXAM_TIMER_SECONDS,
  val isActive: Boolean = false,
  val isFinished: Boolean = false,
  val timedOut: Boolean = false,
  val questions: List<ExamQuestion> = emptyList(),
  val currentIndex: Int = 0,
  val selectedAnswers: Map<Int, Int> = emptyMap(),
  val correctCount: Int = 0,
)

data class ChoukaiUiState(
  val selectedLevel: JlptLevel = JlptLevel.N5,
  val selectedMode: ChoukaiMode = ChoukaiMode.ALL,
  val timerEnabled: Boolean = false,
  val durationSeconds: Int = ChoukaiQuestionBank.CHOUKAI_TIMER_SECONDS,
  val remainingSeconds: Int = ChoukaiQuestionBank.CHOUKAI_TIMER_SECONDS,
  val isActive: Boolean = false,
  val isFinished: Boolean = false,
  val timedOut: Boolean = false,
  val questions: List<ChoukaiQuestion> = emptyList(),
  val currentIndex: Int = 0,
  val selectedAnswers: Map<Int, Int> = emptyMap(),
  val correctCount: Int = 0,
)

data class NihongoUiState(
  val stats: UserStatsEntity = UserStatsEntity(),
  val progressMap: Map<String, CardProgressEntity> = emptyMap(),
  val selectedKanaType: KanaType = KanaType.HIRAGANA,
  val selectedKanaGroup: KanaGroup = KanaGroup.GOJUON,
  val selectedJlptLevel: JlptLevel = JlptLevel.N5,
  val selectedJlptTab: JlptTab = JlptTab.KANJI,
  val jlptSearchQuery: String = "",
  val selectedVocabCategory: String = "Semua",
  val flashcard: FlashcardUiState = FlashcardUiState(),
  val quiz: QuizUiState = QuizUiState(),
  val story: StoryUiState = StoryUiState(),
  val dailyQuiz: DailyQuizUiState = DailyQuizUiState(),
  val levelWorkspace: LevelWorkspaceUiState = LevelWorkspaceUiState(),
  val exam: ExamUiState = ExamUiState(),
  val choukai: ChoukaiUiState = ChoukaiUiState(),
  val hafalan: HafalanUiState = HafalanUiState(),
  val kanjiWriteTest: KanjiWriteTestUiState = KanjiWriteTestUiState(),
)

enum class HafalanCategory(val label: String, val subtitle: String) {
  KANJI("Kanji", "Tebak arti Kanji di level ini"),
  VOCAB("Kosakata", "Tebak arti kosakata & bacaan"),
  PARTIKEL("Partikel", "Lengkapi kalimat dengan partikel tepat"),
}

data class HafalanQuestion(
  val itemId: String,
  val categoryLabel: String,
  val prompt: String,
  val subPrompt: String,
  val speakText: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String,
  val wasAlreadyMastered: Boolean,
)

data class HafalanUiState(
  val selectedLevel: JlptLevel? = null,
  val selectedCategory: HafalanCategory? = null,
  val viewingListCategory: HafalanCategory? = null,
  val isActive: Boolean = false,
  val isFinished: Boolean = false,
  val isReviewAllMode: Boolean = false,
  val questions: List<HafalanQuestion> = emptyList(),
  val currentIndex: Int = 0,
  val selectedOptionIndex: Int? = null,
  val correctCount: Int = 0,
  val newlyMasteredCount: Int = 0,
  val newlyMasteredIds: Set<String> = emptySet(),
)

data class KanjiWriteTestQuestion(
  val kanji: KanjiItem,
  val onyomiKana: String?,
  val onyomiRomaji: String?,
  val kunyomiKana: String?,
  val kunyomiRomaji: String?,
  val fallbackReadingKana: String,
  val fallbackReadingRomaji: String,
  val speakReading: String,
  val strokePaths: List<String>,
)

data class KanjiWriteTestAttempt(
  val question: KanjiWriteTestQuestion,
  val result: StrokeMatchResult,
)

data class KanjiWriteTestUiState(
  val selectedLevel: JlptLevel? = null,
  val isActive: Boolean = false,
  val isFinished: Boolean = false,
  val questions: List<KanjiWriteTestQuestion> = emptyList(),
  val currentIndex: Int = 0,
  val hasCheckedCurrent: Boolean = false,
  val showOverlay: Boolean = true,
  val currentResult: StrokeMatchResult? = null,
  val attempts: List<KanjiWriteTestAttempt> = emptyList(),
)

class NihongoViewModel(private val repository: JapaneseLearningRepository) : ViewModel() {

  private val _noticeMessage = MutableStateFlow<String?>(null)
  val noticeMessage: StateFlow<String?> = _noticeMessage.asStateFlow()

  private val _kanaType = MutableStateFlow(KanaType.HIRAGANA)
  private val _kanaGroup = MutableStateFlow(KanaGroup.GOJUON)
  private val _jlptLevel = MutableStateFlow(JlptLevel.N5)
  private val _jlptTab = MutableStateFlow(JlptTab.KANJI)
  private val _jlptSearch = MutableStateFlow("")
  private val _vocabCategory = MutableStateFlow("Semua")
  private val _flashcardState = MutableStateFlow(FlashcardUiState())
  private val _quizState = MutableStateFlow(QuizUiState())
  private val _storyState = MutableStateFlow(StoryUiState())
  private val _dailyQuizState =
    MutableStateFlow(DailyQuizUiState(todayDate = repository.getTodayDateString()))
  private val _levelWorkspaceState = MutableStateFlow(LevelWorkspaceUiState())
  private val _examState = MutableStateFlow(ExamUiState())
  private var examTimerJob: Job? = null
  private val _choukaiState = MutableStateFlow(ChoukaiUiState())
  private var choukaiTimerJob: Job? = null
  private val _hafalanState = MutableStateFlow(HafalanUiState())
  private val _kanjiWriteTestState = MutableStateFlow(KanjiWriteTestUiState())

  val hiraganaList: List<KanaItem> = repository.hiraganaList
  val katakanaList: List<KanaItem> = repository.katakanaList
  val allKanji: List<KanjiItem>
    get() = repository.allKanji
  val allVocab: List<VocabItem>
    get() = repository.allVocab
  val allParticles: List<ParticleItem>
    get() = repository.allParticles
  val allStories: List<StoryItem>
    get() = repository.allStories

  val uiState: StateFlow<NihongoUiState> =
    combine(
        repository.statsFlow,
        repository.progressMapFlow,
        _kanaType,
        _kanaGroup,
        _jlptLevel,
        _jlptTab,
        _jlptSearch,
        _vocabCategory,
        _flashcardState,
        _quizState,
        _storyState,
        _dailyQuizState,
        _levelWorkspaceState,
        _examState,
        _choukaiState,
        _hafalanState,
        _kanjiWriteTestState,
        repository.contentVersion,
      ) { values ->
        @Suppress("UNCHECKED_CAST")
        NihongoUiState(
          stats = values[0] as UserStatsEntity,
          progressMap = values[1] as Map<String, CardProgressEntity>,
          selectedKanaType = values[2] as KanaType,
          selectedKanaGroup = values[3] as KanaGroup,
          selectedJlptLevel = values[4] as JlptLevel,
          selectedJlptTab = values[5] as JlptTab,
          jlptSearchQuery = values[6] as String,
          selectedVocabCategory = values[7] as String,
          flashcard = values[8] as FlashcardUiState,
          quiz = values[9] as QuizUiState,
          story = values[10] as StoryUiState,
          dailyQuiz = values[11] as DailyQuizUiState,
          levelWorkspace = values[12] as LevelWorkspaceUiState,
          exam = values[13] as ExamUiState,
          choukai = values[14] as ChoukaiUiState,
          hafalan = values[15] as HafalanUiState,
          kanjiWriteTest = values[16] as KanjiWriteTestUiState,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NihongoUiState(),
      )

  init {
    refreshFlashcards(
      deckType = FlashcardDeckType.KANJI,
      levelFilter = LevelFilter.N5,
      onlyUnmastered = false,
      shuffle = false,
    )
    repository.loadCachedPremiumContent()
    viewModelScope.launch {
      repository.syncPremiumContent(force = false).onFailure { /* offline / belum premium */ }
    }
  }

  fun refreshPremiumContent(force: Boolean = true) {
    viewModelScope.launch {
      repository
        .syncPremiumContent(force = force)
        .onSuccess { _noticeMessage.value = null }
        .onFailure {
          _noticeMessage.value =
            "Materi premium gagal dimuat. Periksa koneksi internet lalu coba lagi."
        }
    }
  }

  fun clearNoticeMessage() {
    _noticeMessage.value = null
  }

  fun clearPremiumContent() {
    repository.clearPremiumContent()
  }

  fun setKanaType(type: KanaType) {
    _kanaType.value = type
  }

  fun setKanaGroup(group: KanaGroup) {
    _kanaGroup.value = group
  }

  fun setJlptLevel(level: JlptLevel) {
    _jlptLevel.value = level
    _vocabCategory.value = "Semua"
  }

  fun setJlptTab(tab: JlptTab) {
    _jlptTab.value = tab
  }

  fun setJlptSearchQuery(query: String) {
    _jlptSearch.value = query
  }

  fun setVocabCategory(category: String) {
    _vocabCategory.value = category
  }

  fun toggleMastery(cardId: String, category: String, currentlyMastered: Boolean) {
    viewModelScope.launch {
      repository.markCardReviewed(
        cardId = cardId,
        category = category,
        mastered = !currentlyMastered,
      )
    }
  }

  fun updateFlashcardFilter(
    deckType: FlashcardDeckType = _flashcardState.value.deckType,
    levelFilter: LevelFilter = _flashcardState.value.levelFilter,
    onlyUnmastered: Boolean = _flashcardState.value.onlyUnmastered,
    shuffle: Boolean = false,
  ) {
    refreshFlashcards(deckType, levelFilter, onlyUnmastered, shuffle)
  }

  private fun refreshFlashcards(
    deckType: FlashcardDeckType,
    levelFilter: LevelFilter,
    onlyUnmastered: Boolean,
    shuffle: Boolean,
  ) {
    val adjustedLevel =
      when {
        (deckType == FlashcardDeckType.HIRAGANA || deckType == FlashcardDeckType.KATAKANA) ->
          LevelFilter.KANA
        (deckType == FlashcardDeckType.KANJI || deckType == FlashcardDeckType.VOCAB) &&
          levelFilter == LevelFilter.KANA -> LevelFilter.N5
        else -> levelFilter
      }

    val progress = uiState.value.progressMap
    val raw = repository.getFlashcards(deckType, adjustedLevel)
    val filtered =
      if (onlyUnmastered) {
        raw.filter { progress[it.id]?.isMastered != true }
      } else {
        raw
      }
    val finalCards = if (shuffle) filtered.shuffled() else filtered

    _flashcardState.value =
      FlashcardUiState(
        deckType = deckType,
        levelFilter = adjustedLevel,
        onlyUnmastered = onlyUnmastered,
        cards = finalCards,
        currentIndex = 0,
        isFlipped = false,
        sessionCompleted = false,
        sessionMastered = 0,
      )
  }

  fun flipFlashcard() {
    _flashcardState.update { it.copy(isFlipped = !it.isFlipped) }
  }

  fun answerFlashcard(mastered: Boolean) {
    val state = _flashcardState.value
    val card = state.cards.getOrNull(state.currentIndex) ?: return

    viewModelScope.launch {
      repository.markCardReviewed(cardId = card.id, category = card.sourceLabel, mastered = mastered)
    }

    val nextIndex = state.currentIndex + 1
    val completed = nextIndex >= state.cards.size
    _flashcardState.update {
      it.copy(
        currentIndex = if (completed) it.currentIndex else nextIndex,
        isFlipped = false,
        sessionCompleted = completed,
        sessionMastered = it.sessionMastered + if (mastered) 1 else 0,
      )
    }
  }

  fun restartFlashcardDeck(shuffle: Boolean = false) {
    val state = _flashcardState.value
    refreshFlashcards(state.deckType, state.levelFilter, state.onlyUnmastered, shuffle)
  }

  fun startQuiz(topic: QuizTopic) {
    val questions = buildQuizQuestions(topic)
    _quizState.value =
      QuizUiState(
        isActive = true,
        isFinished = false,
        topic = topic,
        questions = questions,
        currentIndex = 0,
        selectedOptionIndex = null,
        correctCount = 0,
        currentStreak = 0,
        bestStreakInRun = 0,
      )
  }

  fun selectQuizOption(optionIndex: Int) {
    val state = _quizState.value
    if (state.selectedOptionIndex != null) return
    val currentQ = state.questions.getOrNull(state.currentIndex) ?: return
    val isCorrect = optionIndex == currentQ.correctIndex
    val newStreak = if (isCorrect) state.currentStreak + 1 else 0
    _quizState.update {
      it.copy(
        selectedOptionIndex = optionIndex,
        correctCount = it.correctCount + if (isCorrect) 1 else 0,
        currentStreak = newStreak,
        bestStreakInRun = maxOf(it.bestStreakInRun, newStreak),
      )
    }
  }

  fun nextQuizQuestion() {
    val state = _quizState.value
    val nextIdx = state.currentIndex + 1
    if (nextIdx >= state.questions.size) {
      viewModelScope.launch {
        repository.recordQuizCompletion(state.correctCount, state.questions.size)
      }
      _quizState.update { it.copy(isFinished = true) }
    } else {
      _quizState.update { it.copy(currentIndex = nextIdx, selectedOptionIndex = null) }
    }
  }

  fun exitQuiz() {
    _quizState.value = QuizUiState(isActive = false)
  }

  fun setStoryLevelFilter(filter: LevelFilter) {
    _storyState.update { it.copy(levelFilter = filter) }
  }

  fun openStory(storyId: String) {
    _storyState.update {
      it.copy(
        activeStoryId = storyId,
        activeChapterIndex = 0,
        showIndonesianMeaning = false,
      )
    }
  }

  fun selectStoryChapter(chapterIndex: Int) {
    val activeStory = allStories.find { it.id == _storyState.value.activeStoryId } ?: return
    val maxIndex = (activeStory.resolvedChapters.size - 1).coerceAtLeast(0)
    _storyState.update {
      it.copy(
        activeChapterIndex = chapterIndex.coerceIn(0, maxIndex),
        showIndonesianMeaning = false,
      )
    }
  }

  fun closeStory() {
    _storyState.update {
      it.copy(
        activeStoryId = null,
        activeChapterIndex = 0,
        showIndonesianMeaning = false,
      )
    }
  }

  fun toggleStoryTranslation() {
    _storyState.update { it.copy(showIndonesianMeaning = !it.showIndonesianMeaning) }
  }

  fun toggleStoryFurigana() {
    _storyState.update { it.copy(showFurigana = !it.showFurigana) }
  }

  fun completeStory(storyId: String) {
    viewModelScope.launch { repository.markStoryCompleted(storyId) }
  }

  fun setThemeMode(mode: AppThemeMode) {
    viewModelScope.launch { repository.setThemeMode(mode) }
  }

  fun setDailyQuizLevel(level: JlptLevel) {
    _dailyQuizState.update { it.copy(selectedLevel = level) }
  }

  fun startDailyQuiz(level: JlptLevel = _dailyQuizState.value.selectedLevel) {
    val today = repository.getTodayDateString()
    val alreadyDone = uiState.value.stats.lastDailyQuizDate == today
    val questions = buildDailyQuizQuestions(today, level)
    _dailyQuizState.value =
      DailyQuizUiState(
        selectedLevel = level,
        isActive = true,
        isFinished = false,
        isPracticeReplay = alreadyDone,
        questions = questions,
        currentIndex = 0,
        selectedOptionIndex = null,
        correctCount = 0,
        currentStreak = 0,
        todayDate = today,
      )
  }

  fun selectDailyQuizOption(optionIndex: Int) {
    val state = _dailyQuizState.value
    if (state.selectedOptionIndex != null) return
    val currentQ = state.questions.getOrNull(state.currentIndex) ?: return
    val isCorrect = optionIndex == currentQ.correctIndex
    if (isCorrect && !state.isPracticeReplay) {
      viewModelScope.launch { repository.addStars(1) }
    }
    _dailyQuizState.update {
      it.copy(
        selectedOptionIndex = optionIndex,
        correctCount = it.correctCount + if (isCorrect) 1 else 0,
        currentStreak = if (isCorrect) it.currentStreak + 1 else 0,
      )
    }
  }

  fun nextDailyQuizQuestion() {
    val state = _dailyQuizState.value
    val nextIdx = state.currentIndex + 1
    if (nextIdx >= state.questions.size) {
      val today = repository.getTodayDateString()
      val yesterday = repository.getYesterdayDateString()
      viewModelScope.launch {
        repository.recordDailyQuizCompletion(
          correctCount = state.correctCount,
          totalCount = state.questions.size,
          todayDate = today,
          yesterdayDate = yesterday,
        )
      }
      _dailyQuizState.update { it.copy(isFinished = true) }
    } else {
      _dailyQuizState.update { it.copy(currentIndex = nextIdx, selectedOptionIndex = null) }
    }
  }

  fun exitDailyQuiz() {
    _dailyQuizState.update {
      DailyQuizUiState(
        selectedLevel = it.selectedLevel,
        todayDate = repository.getTodayDateString(),
      )
    }
  }

  // ==================== LEVEL WORKSPACE (N5 / N4 / N3 / N2 / N1) ====================

  fun openLevelWorkspace(level: JlptLevel) {
    val cards =
      buildLevelScopedFlashcards(
        level = level,
        chapterIndex = 0,
        deckType = FlashcardDeckType.ALL,
        onlyUnmastered = false,
        shuffle = false,
      )
    _levelWorkspaceState.value =
      LevelWorkspaceUiState(
        level = level,
        activeTab = LevelWorkspaceTab.KANJI,
        searchQuery = "",
        selectedVocabCategory = "Semua",
        selectedKanjiChapterIndex = 0,
        writeKanjiIndex = 0,
        flashcardDeckType = FlashcardDeckType.ALL,
        flashcardOnlyUnmastered = false,
        flashcards = cards,
        flashcardIndex = 0,
        isFlashcardFlipped = false,
        flashcardSessionCompleted = false,
        flashcardSessionMastered = 0,
        quiz = QuizUiState(isActive = false),
      )
  }

  fun setLevelWorkspaceTab(tab: LevelWorkspaceTab) {
    _levelWorkspaceState.update { it.copy(activeTab = tab) }
  }

  fun setLevelSearchQuery(query: String) {
    _levelWorkspaceState.update { it.copy(searchQuery = query) }
  }

  fun setLevelVocabCategory(category: String) {
    _levelWorkspaceState.update { it.copy(selectedVocabCategory = category) }
  }

  fun selectLevelKanjiChapter(chapterIndex: Int) {
    val state = _levelWorkspaceState.value
    val totalKanji = repository.getKanjiByLevel(state.level).size
    val chapterCount = ((totalKanji + KANJI_CHAPTER_SIZE - 1) / KANJI_CHAPTER_SIZE).coerceAtLeast(1)
    val safeChapter = chapterIndex.coerceIn(0, chapterCount - 1)
    val refreshedCards =
      if (state.flashcardDeckType != FlashcardDeckType.VOCAB) {
        buildLevelScopedFlashcards(
          level = state.level,
          chapterIndex = safeChapter,
          deckType = state.flashcardDeckType,
          onlyUnmastered = state.flashcardOnlyUnmastered,
          shuffle = false,
        )
      } else {
        state.flashcards
      }
    _levelWorkspaceState.update {
      it.copy(
        selectedKanjiChapterIndex = safeChapter,
        writeKanjiIndex = 0,
        flashcards = refreshedCards,
        flashcardIndex = 0,
        isFlashcardFlipped = false,
        flashcardSessionCompleted = false,
        flashcardSessionMastered = 0,
      )
    }
  }

  private fun getChapterKanjiSize(level: JlptLevel, chapterIndex: Int): Int {
    val levelKanji = repository.getKanjiByLevel(level)
    if (levelKanji.isEmpty()) return 0
    val chapterCount = (levelKanji.size + KANJI_CHAPTER_SIZE - 1) / KANJI_CHAPTER_SIZE
    val safeChapter = chapterIndex.coerceIn(0, chapterCount - 1)
    val start = safeChapter * KANJI_CHAPTER_SIZE
    val end = ((safeChapter + 1) * KANJI_CHAPTER_SIZE).coerceAtMost(levelKanji.size)
    return (end - start).coerceAtLeast(0)
  }

  fun selectWriteKanjiIndex(index: Int) {
    val state = _levelWorkspaceState.value
    val size = getChapterKanjiSize(state.level, state.selectedKanjiChapterIndex)
    if (size > 0) {
      _levelWorkspaceState.update { it.copy(writeKanjiIndex = index.coerceIn(0, size - 1)) }
    }
  }

  fun stepWriteKanji(delta: Int) {
    val state = _levelWorkspaceState.value
    val size = getChapterKanjiSize(state.level, state.selectedKanjiChapterIndex)
    if (size > 0) {
      _levelWorkspaceState.update { cur ->
        val next = (cur.writeKanjiIndex + delta + size) % size
        cur.copy(writeKanjiIndex = next)
      }
    }
  }

  private fun buildLevelScopedFlashcards(
    level: JlptLevel,
    chapterIndex: Int,
    deckType: FlashcardDeckType,
    onlyUnmastered: Boolean,
    shuffle: Boolean,
  ): List<FlashcardItem> {
    val levelFilter = level.toLevelFilter()
    val chapterKanjiIds =
      repository
        .getKanjiByLevel(level)
        .drop(chapterIndex * KANJI_CHAPTER_SIZE)
        .take(KANJI_CHAPTER_SIZE)
        .map { it.id }
        .toSet()

    val raw =
      repository.getFlashcards(deckType, levelFilter).filter { card ->
        if (card.id.startsWith("kanji_")) card.id in chapterKanjiIds else true
      }
    val progress = uiState.value.progressMap
    val filtered =
      if (onlyUnmastered) raw.filter { progress[it.id]?.isMastered != true } else raw
    return if (shuffle) filtered.shuffled() else filtered
  }

  fun updateLevelFlashcardFilter(
    deckType: FlashcardDeckType = _levelWorkspaceState.value.flashcardDeckType,
    onlyUnmastered: Boolean = _levelWorkspaceState.value.flashcardOnlyUnmastered,
    shuffle: Boolean = false,
  ) {
    val state = _levelWorkspaceState.value
    val allowedDeck =
      when (deckType) {
        FlashcardDeckType.KANJI,
        FlashcardDeckType.VOCAB,
        FlashcardDeckType.ALL -> deckType
        else -> FlashcardDeckType.ALL
      }
    val finalCards =
      buildLevelScopedFlashcards(
        level = state.level,
        chapterIndex = state.selectedKanjiChapterIndex,
        deckType = allowedDeck,
        onlyUnmastered = onlyUnmastered,
        shuffle = shuffle,
      )
    _levelWorkspaceState.update {
      it.copy(
        flashcardDeckType = allowedDeck,
        flashcardOnlyUnmastered = onlyUnmastered,
        flashcards = finalCards,
        flashcardIndex = 0,
        isFlashcardFlipped = false,
        flashcardSessionCompleted = false,
        flashcardSessionMastered = 0,
      )
    }
  }

  fun flipLevelFlashcard() {
    _levelWorkspaceState.update { it.copy(isFlashcardFlipped = !it.isFlashcardFlipped) }
  }

  fun answerLevelFlashcard(mastered: Boolean) {
    val state = _levelWorkspaceState.value
    val card = state.flashcards.getOrNull(state.flashcardIndex) ?: return
    viewModelScope.launch {
      repository.markCardReviewed(cardId = card.id, category = card.sourceLabel, mastered = mastered)
    }
    val nextIndex = state.flashcardIndex + 1
    val completed = nextIndex >= state.flashcards.size
    _levelWorkspaceState.update {
      it.copy(
        flashcardIndex = if (completed) it.flashcardIndex else nextIndex,
        isFlashcardFlipped = false,
        flashcardSessionCompleted = completed,
        flashcardSessionMastered = it.flashcardSessionMastered + if (mastered) 1 else 0,
      )
    }
  }

  fun restartLevelFlashcard(shuffle: Boolean) {
    updateLevelFlashcardFilter(
      deckType = _levelWorkspaceState.value.flashcardDeckType,
      onlyUnmastered = _levelWorkspaceState.value.flashcardOnlyUnmastered,
      shuffle = shuffle,
    )
  }

  fun startLevelQuiz(mode: LevelQuizMode) {
    val state = _levelWorkspaceState.value
    val questions =
      buildLevelScopedQuizQuestions(state.level, mode, state.selectedKanjiChapterIndex)
    _levelWorkspaceState.update {
      it.copy(
        activeQuizMode = mode,
        quiz =
          QuizUiState(
            isActive = true,
            isFinished = false,
            questions = questions,
            currentIndex = 0,
            selectedOptionIndex = null,
            correctCount = 0,
            currentStreak = 0,
            bestStreakInRun = 0,
          ),
      )
    }
  }

  fun selectLevelQuizOption(optionIndex: Int) {
    val qState = _levelWorkspaceState.value.quiz
    if (qState.selectedOptionIndex != null) return
    val currentQ = qState.questions.getOrNull(qState.currentIndex) ?: return
    val isCorrect = optionIndex == currentQ.correctIndex
    val newStreak = if (isCorrect) qState.currentStreak + 1 else 0
    _levelWorkspaceState.update { state ->
      state.copy(
        quiz =
          qState.copy(
            selectedOptionIndex = optionIndex,
            correctCount = qState.correctCount + if (isCorrect) 1 else 0,
            currentStreak = newStreak,
            bestStreakInRun = maxOf(qState.bestStreakInRun, newStreak),
          )
      )
    }
  }

  fun nextLevelQuizQuestion() {
    val qState = _levelWorkspaceState.value.quiz
    val nextIdx = qState.currentIndex + 1
    if (nextIdx >= qState.questions.size) {
      viewModelScope.launch {
        repository.recordQuizCompletion(qState.correctCount, qState.questions.size)
      }
      _levelWorkspaceState.update { it.copy(quiz = qState.copy(isFinished = true)) }
    } else {
      _levelWorkspaceState.update {
        it.copy(quiz = qState.copy(currentIndex = nextIdx, selectedOptionIndex = null))
      }
    }
  }

  fun exitLevelQuiz() {
    _levelWorkspaceState.update { it.copy(quiz = QuizUiState(isActive = false)) }
  }

  private fun JlptLevel.toLevelFilter(): LevelFilter =
    when (this) {
      JlptLevel.N5 -> LevelFilter.N5
      JlptLevel.N4 -> LevelFilter.N4
      JlptLevel.N3 -> LevelFilter.N3
      JlptLevel.N2 -> LevelFilter.N2
      JlptLevel.N1 -> LevelFilter.N1
    }

  private fun buildLevelScopedQuizQuestions(
    level: JlptLevel,
    mode: LevelQuizMode,
    chapterIndex: Int,
  ): List<QuizQuestion> {
    val levelKanji = repository.getKanjiByLevel(level)
    val chapterKanji =
      levelKanji.drop(chapterIndex * KANJI_CHAPTER_SIZE).take(KANJI_CHAPTER_SIZE).ifEmpty {
        levelKanji
      }
    val levelVocab = repository.getVocabByLevel(level)

    fun kanjiQuestions(count: Int): List<QuizQuestion> =
      chapterKanji.shuffled().take(count).map { item ->
        val distractorPool = if (chapterKanji.size >= 4) chapterKanji else levelKanji
        val distractors =
          distractorPool
            .filter { it.meaningId != item.meaningId }
            .shuffled()
            .take(3)
            .map { it.meaningId }
        val options = (distractors + item.meaningId).shuffled()
        QuizQuestion(
          prompt = item.kanji,
          subPrompt = "Kanji ${level.badgeText} Bab ${chapterIndex + 1} â€¢ Apa artinya?",
          speakText = item.exampleWord,
          options = options,
          correctIndex = options.indexOf(item.meaningId),
          explanation =
            "${item.kanji} artinya '${item.meaningId}'. Contoh: ${item.exampleWord} (${item.exampleReading}).",
        )
      }

    fun vocabQuestions(count: Int): List<QuizQuestion> =
      levelVocab.shuffled().take(count).map { item ->
        val distractors =
          levelVocab
            .filter { it.meaningId != item.meaningId }
            .shuffled()
            .take(3)
            .map { it.meaningId }
        val options = (distractors + item.meaningId).shuffled()
        QuizQuestion(
          prompt = item.word,
          subPrompt = "${item.reading} (${level.badgeText}) â€¢ Apa artinya?",
          speakText = item.word,
          options = options,
          correctIndex = options.indexOf(item.meaningId),
          explanation = "${item.word} (${item.romaji}) berarti '${item.meaningId}'.",
        )
      }

    return when (mode) {
      LevelQuizMode.KANJI -> kanjiQuestions(10)
      LevelQuizMode.VOCAB -> vocabQuestions(10)
      LevelQuizMode.MIXED -> (kanjiQuestions(5) + vocabQuestions(5)).shuffled()
    }
  }

  // ==================== JAPANESE MOCK EXAM (FULL JAPANESE) ====================

  fun setExamLevel(level: JlptLevel) {
    if (_examState.value.isActive) return
    _examState.update { it.copy(selectedLevel = level) }
  }

  fun setExamCategory(category: ExamCategory) {
    if (_examState.value.isActive) return
    _examState.update { it.copy(selectedCategory = category) }
  }

  fun setExamTimerEnabled(enabled: Boolean) {
    if (_examState.value.isActive) return
    _examState.update { it.copy(timerEnabled = enabled) }
  }

  fun startExam() {
    examTimerJob?.cancel()
    val state = _examState.value
    val questions =
      JapaneseExamQuestionBank.buildExam(
        level = state.selectedLevel,
        category = state.selectedCategory,
        levelKanji = repository.getKanjiByLevel(state.selectedLevel),
        levelVocab = repository.getVocabByLevel(state.selectedLevel),
        curated = repository.getExamCuratedByLevel(state.selectedLevel),
        grammar = repository.getExamGrammarByLevel(state.selectedLevel),
      )
    _examState.update {
      it.copy(
        isActive = true,
        isFinished = false,
        timedOut = false,
        questions = questions,
        currentIndex = 0,
        selectedAnswers = emptyMap(),
        correctCount = 0,
        remainingSeconds = it.durationSeconds,
      )
    }

    if (state.timerEnabled) {
      examTimerJob =
        viewModelScope.launch {
          while (true) {
            delay(1000L)
            val cur = _examState.value
            if (!cur.isActive || cur.isFinished) break
            val nextSec = (cur.remainingSeconds - 1).coerceAtLeast(0)
            _examState.update { it.copy(remainingSeconds = nextSec) }
            if (nextSec == 0) {
              finishExam(timedOut = true)
              break
            }
          }
        }
    }
  }

  fun selectExamOption(optionIndex: Int) {
    val state = _examState.value
    if (!state.isActive || state.isFinished) return
    _examState.update {
      it.copy(selectedAnswers = it.selectedAnswers + (it.currentIndex to optionIndex))
    }
  }

  fun goToExamQuestion(index: Int) {
    val state = _examState.value
    if (!state.isActive || state.isFinished || state.questions.isEmpty()) return
    _examState.update { it.copy(currentIndex = index.coerceIn(0, state.questions.lastIndex)) }
  }

  fun stepExamQuestion(delta: Int) {
    val state = _examState.value
    if (!state.isActive || state.isFinished || state.questions.isEmpty()) return
    val next = (state.currentIndex + delta).coerceIn(0, state.questions.lastIndex)
    _examState.update { it.copy(currentIndex = next) }
  }

  fun finishExam(timedOut: Boolean = false) {
    examTimerJob?.cancel()
    val state = _examState.value
    if (!state.isActive || state.isFinished) return
    val correctCount =
      state.questions.indices.count { idx ->
        state.selectedAnswers[idx] == state.questions[idx].correctIndex
      }
    viewModelScope.launch {
      repository.recordQuizCompletion(correctCount, state.questions.size)
    }
    _examState.update {
      it.copy(
        isFinished = true,
        timedOut = timedOut,
        correctCount = correctCount,
      )
    }
  }

  fun exitExamToLobby() {
    examTimerJob?.cancel()
    _examState.update {
      it.copy(
        isActive = false,
        isFinished = false,
        timedOut = false,
        questions = emptyList(),
        currentIndex = 0,
        selectedAnswers = emptyMap(),
        correctCount = 0,
        remainingSeconds = it.durationSeconds,
      )
    }
  }

  // ==================== JAPANESE CHOUKAI LISTENING TEST ====================

  fun setChoukaiLevel(level: JlptLevel) {
    if (_choukaiState.value.isActive) return
    _choukaiState.update { it.copy(selectedLevel = level) }
  }

  fun setChoukaiMode(mode: ChoukaiMode) {
    if (_choukaiState.value.isActive) return
    _choukaiState.update { it.copy(selectedMode = mode) }
  }

  fun setChoukaiTimerEnabled(enabled: Boolean) {
    if (_choukaiState.value.isActive) return
    _choukaiState.update { it.copy(timerEnabled = enabled) }
  }

  fun startChoukai() {
    choukaiTimerJob?.cancel()
    val state = _choukaiState.value
    val questions =
      ChoukaiQuestionBank.buildSession(
        level = state.selectedLevel,
        mode = state.selectedMode,
        questions = repository.getChoukaiByLevel(state.selectedLevel),
      )
    _choukaiState.update {
      it.copy(
        isActive = true,
        isFinished = false,
        timedOut = false,
        questions = questions,
        currentIndex = 0,
        selectedAnswers = emptyMap(),
        correctCount = 0,
        remainingSeconds = it.durationSeconds,
      )
    }

    if (state.timerEnabled) {
      choukaiTimerJob =
        viewModelScope.launch {
          while (true) {
            delay(1000L)
            val cur = _choukaiState.value
            if (!cur.isActive || cur.isFinished) break
            val nextSec = (cur.remainingSeconds - 1).coerceAtLeast(0)
            _choukaiState.update { it.copy(remainingSeconds = nextSec) }
            if (nextSec == 0) {
              finishChoukai(timedOut = true)
              break
            }
          }
        }
    }
  }

  fun selectChoukaiOption(optionIndex: Int) {
    val state = _choukaiState.value
    if (!state.isActive || state.isFinished) return
    _choukaiState.update {
      it.copy(selectedAnswers = it.selectedAnswers + (it.currentIndex to optionIndex))
    }
  }

  fun goToChoukaiQuestion(index: Int) {
    val state = _choukaiState.value
    if (!state.isActive || state.isFinished || state.questions.isEmpty()) return
    _choukaiState.update { it.copy(currentIndex = index.coerceIn(0, state.questions.lastIndex)) }
  }

  fun stepChoukaiQuestion(delta: Int) {
    val state = _choukaiState.value
    if (!state.isActive || state.isFinished || state.questions.isEmpty()) return
    val next = (state.currentIndex + delta).coerceIn(0, state.questions.lastIndex)
    _choukaiState.update { it.copy(currentIndex = next) }
  }

  fun finishChoukai(timedOut: Boolean = false) {
    choukaiTimerJob?.cancel()
    val state = _choukaiState.value
    if (!state.isActive || state.isFinished) return
    val correctCount =
      state.questions.indices.count { idx ->
        state.selectedAnswers[idx] == state.questions[idx].correctIndex
      }
    viewModelScope.launch {
      repository.recordQuizCompletion(correctCount, state.questions.size)
    }
    _choukaiState.update {
      it.copy(
        isFinished = true,
        timedOut = timedOut,
        correctCount = correctCount,
      )
    }
  }

  fun exitChoukaiToLobby() {
    choukaiTimerJob?.cancel()
    _choukaiState.update {
      it.copy(
        isActive = false,
        isFinished = false,
        timedOut = false,
        questions = emptyList(),
        currentIndex = 0,
        selectedAnswers = emptyMap(),
        correctCount = 0,
        remainingSeconds = it.durationSeconds,
      )
    }
  }

  override fun onCleared() {
    super.onCleared()
    examTimerJob?.cancel()
    choukaiTimerJob?.cancel()
  }

  fun resetAllProgress() {
    viewModelScope.launch { repository.resetProgress() }
  }

  private fun buildDailyQuizQuestions(dateSeed: String, level: JlptLevel): List<QuizQuestion> {
    val rng = Random("${dateSeed}_${level.name}".hashCode().toLong())
    val questions = mutableListOf<QuizQuestion>()

    val levelKanji = repository.getKanjiByLevel(level)
    val levelVocab = allVocab.filter { it.level == level }
    val levelParticles = allParticles.filter { it.level == level }

    // 4 Kanji from selected level
    val selectedKanji = levelKanji.shuffled(rng).take(4)
    selectedKanji.forEach { item ->
      val distractors =
        levelKanji
          .filter { it.meaningId != item.meaningId }
          .map { it.meaningId }
          .distinct()
          .shuffled(rng)
          .take(3)
      val options = (distractors + item.meaningId).shuffled(rng)
      questions.add(
        QuizQuestion(
          prompt = item.kanji,
          subPrompt = "Kanji ${level.badgeText} â€¢ Apa artinya?",
          speakText = item.exampleWord,
          options = options,
          correctIndex = options.indexOf(item.meaningId),
          explanation =
            "${item.kanji} artinya '${item.meaningId}'. Contoh: ${item.exampleWord} (${item.exampleReading}).",
        )
      )
    }

    // 4 Vocab from selected level
    levelVocab.shuffled(rng).take(4).forEach { item ->
      val distractorPool =
        levelVocab.filter { it.meaningId != item.meaningId }.ifEmpty {
          allVocab.filter { it.meaningId != item.meaningId }
        }
      val distractors =
        distractorPool.map { it.meaningId }.distinct().shuffled(rng).take(3)
      val options = (distractors + item.meaningId).shuffled(rng)
      questions.add(
        QuizQuestion(
          prompt = item.word,
          subPrompt = "${item.reading} (${level.badgeText}) â€¢ Apa artinya?",
          speakText = item.word,
          options = options,
          correctIndex = options.indexOf(item.meaningId),
          explanation = "${item.word} (${item.romaji}) berarti '${item.meaningId}'.",
        )
      )
    }

    // 2 Particles from selected level
    levelParticles.shuffled(rng).take(2).forEach { item ->
      val distractors =
        levelParticles
          .filter { it.particle != item.particle }
          .map { it.particle }
          .distinct()
          .shuffled(rng)
          .take(3)
      val options = (distractors + item.particle).shuffled(rng)
      questions.add(
        QuizQuestion(
          prompt = item.blankSentenceJp,
          subPrompt = "Partikel ${level.badgeText} â€¢ Pilih partikel yang tepat",
          speakText = item.fullSentenceJp,
          options = options,
          correctIndex = options.indexOf(item.particle),
          explanation =
            "${item.fullSentenceJp} â€” '${item.particle}' berarti ${item.meaningId}. (${item.sentenceMeaningId})",
        )
      )
    }

    // Ensure 10 questions even if a secondary pool was small
    if (questions.size < 10) {
      val remainingNeeded = 10 - questions.size
      val usedPrompts = questions.map { it.prompt }.toSet()
      levelKanji
        .filter { it.kanji !in usedPrompts }
        .shuffled(rng)
        .take(remainingNeeded)
        .forEach { item ->
          val distractors =
            levelKanji
              .filter { it.meaningId != item.meaningId }
              .map { it.meaningId }
              .distinct()
              .shuffled(rng)
              .take(3)
          val options = (distractors + item.meaningId).shuffled(rng)
          questions.add(
            QuizQuestion(
              prompt = item.kanji,
              subPrompt = "Kanji ${level.badgeText} â€¢ Apa artinya?",
              speakText = item.exampleWord,
              options = options,
              correctIndex = options.indexOf(item.meaningId),
              explanation =
                "${item.kanji} artinya '${item.meaningId}'. Contoh: ${item.exampleWord} (${item.exampleReading}).",
            )
          )
        }
    }

    return questions.shuffled(rng)
  }

  private fun buildQuizQuestions(topic: QuizTopic): List<QuizQuestion> {
    val questionCount = 10
    val questions = mutableListOf<QuizQuestion>()

    when (topic) {
      QuizTopic.HIRAGANA -> {
        val pool = hiraganaList.shuffled().take(questionCount)
        pool.forEach { item ->
          val distractors =
            hiraganaList.filter { it.romaji != item.romaji }.shuffled().take(3).map { it.romaji }
          val options = (distractors + item.romaji).shuffled()
          questions.add(
            QuizQuestion(
              prompt = item.character,
              subPrompt = "Apa bunyi huruf Hiragana ini?",
              speakText = item.character,
              options = options,
              correctIndex = options.indexOf(item.romaji),
              explanation = "${item.character} dibaca '${item.romaji}' (${item.mnemonic})",
            )
          )
        }
      }
      QuizTopic.KATAKANA -> {
        val pool = katakanaList.shuffled().take(questionCount)
        pool.forEach { item ->
          val distractors =
            katakanaList.filter { it.romaji != item.romaji }.shuffled().take(3).map { it.romaji }
          val options = (distractors + item.romaji).shuffled()
          questions.add(
            QuizQuestion(
              prompt = item.character,
              subPrompt = "Apa bunyi huruf Katakana ini?",
              speakText = item.character,
              options = options,
              correctIndex = options.indexOf(item.romaji),
              explanation = "${item.character} dibaca '${item.romaji}' (${item.mnemonic})",
            )
          )
        }
      }
      QuizTopic.KANJI_N5,
      QuizTopic.KANJI_N4,
      QuizTopic.KANJI_N3,
      QuizTopic.KANJI_N2,
      QuizTopic.KANJI_N1 -> {
        val level =
          when (topic) {
            QuizTopic.KANJI_N5 -> JlptLevel.N5
            QuizTopic.KANJI_N4 -> JlptLevel.N4
            QuizTopic.KANJI_N3 -> JlptLevel.N3
            QuizTopic.KANJI_N2 -> JlptLevel.N2
            else -> JlptLevel.N1
          }
        val levelKanji = repository.getKanjiByLevel(level)
        val pool = levelKanji.shuffled().take(questionCount)
        pool.forEach { item ->
          val distractors =
            levelKanji
              .filter { it.meaningId != item.meaningId }
              .shuffled()
              .take(3)
              .map { it.meaningId }
          val options = (distractors + item.meaningId).shuffled()
          questions.add(
            QuizQuestion(
              prompt = item.kanji,
              subPrompt = "Apa arti Kanji ${level.badgeText} ini?",
              speakText = item.exampleWord,
              options = options,
              correctIndex = options.indexOf(item.meaningId),
              explanation =
                "${item.kanji} artinya '${item.meaningId}'. Contoh: ${item.exampleWord} (${item.exampleReading}).",
            )
          )
        }
      }
      QuizTopic.VOCAB_ALL -> {
        val pool = allVocab.shuffled().take(questionCount)
        pool.forEach { item ->
          val distractors =
            allVocab
              .filter { it.meaningId != item.meaningId }
              .shuffled()
              .take(3)
              .map { it.meaningId }
          val options = (distractors + item.meaningId).shuffled()
          questions.add(
            QuizQuestion(
              prompt = item.word,
              subPrompt = "${item.reading} (${item.level.badgeText}) â€” Apa artinya?",
              speakText = item.word,
              options = options,
              correctIndex = options.indexOf(item.meaningId),
              explanation = "${item.word} (${item.romaji}) berarti '${item.meaningId}'.",
            )
          )
        }
      }
      QuizTopic.MIXED -> {
        val mixedPool =
          (buildQuizQuestions(QuizTopic.HIRAGANA).take(2) +
              buildQuizQuestions(QuizTopic.KATAKANA).take(2) +
              buildQuizQuestions(QuizTopic.KANJI_N5).take(2) +
              buildQuizQuestions(QuizTopic.KANJI_N4).take(2) +
              buildQuizQuestions(QuizTopic.VOCAB_ALL).take(2))
            .shuffled()
        questions.addAll(mixedPool)
      }
    }

    return questions
  }

  // ==================== HAFALAN (KANJI, KOSAKATA, PARTIKEL) ====================

  fun selectHafalanLevel(level: JlptLevel?) {
    _hafalanState.value = HafalanUiState(selectedLevel = level)
  }

  fun openHafalanChecklist(category: HafalanCategory?) {
    _hafalanState.update { it.copy(viewingListCategory = category) }
  }

  fun startHafalanSession(
    level: JlptLevel,
    category: HafalanCategory,
    reviewAll: Boolean = false,
  ) {
    val progress = uiState.value.progressMap
    val batchSize = 10
    val questions = buildHafalanQuestions(level, category, progress, batchSize, reviewAll)
    if (questions.isEmpty()) return

    val hasUnmastered =
      when (category) {
        HafalanCategory.KANJI ->
          repository.getKanjiByLevel(level).any { progress[it.id]?.isMastered != true }
        HafalanCategory.VOCAB ->
          repository.getVocabByLevel(level).any { progress[it.id]?.isMastered != true }
        HafalanCategory.PARTIKEL ->
          repository.getParticlesByLevel(level).any { progress[it.id]?.isMastered != true }
      }

    _hafalanState.value =
      HafalanUiState(
        selectedLevel = level,
        selectedCategory = category,
        viewingListCategory = null,
        isActive = true,
        isFinished = false,
        isReviewAllMode = reviewAll || !hasUnmastered,
        questions = questions,
        currentIndex = 0,
        selectedOptionIndex = null,
        correctCount = 0,
        newlyMasteredCount = 0,
        newlyMasteredIds = emptySet(),
      )
  }

  fun selectHafalanOption(optionIndex: Int) {
    val state = _hafalanState.value
    if (!state.isActive || state.isFinished || state.selectedOptionIndex != null) return
    val currentQ = state.questions.getOrNull(state.currentIndex) ?: return
    val isCorrect = optionIndex == currentQ.correctIndex

    if (isCorrect) {
      viewModelScope.launch {
        repository.markCardReviewed(
          cardId = currentQ.itemId,
          category = currentQ.categoryLabel,
          mastered = true,
        )
      }
    }

    val isNewlyMastered =
      isCorrect && !currentQ.wasAlreadyMastered && currentQ.itemId !in state.newlyMasteredIds
    _hafalanState.update {
      it.copy(
        selectedOptionIndex = optionIndex,
        correctCount = it.correctCount + if (isCorrect) 1 else 0,
        newlyMasteredCount = it.newlyMasteredCount + if (isNewlyMastered) 1 else 0,
        newlyMasteredIds =
          if (isNewlyMastered) it.newlyMasteredIds + currentQ.itemId else it.newlyMasteredIds,
      )
    }
  }

  fun nextHafalanQuestion() {
    val state = _hafalanState.value
    if (!state.isActive || state.isFinished) return
    val nextIdx = state.currentIndex + 1
    if (nextIdx >= state.questions.size) {
      _hafalanState.update { it.copy(isFinished = true) }
    } else {
      _hafalanState.update { it.copy(currentIndex = nextIdx, selectedOptionIndex = null) }
    }
  }

  fun exitHafalanSession() {
    val curLevel = _hafalanState.value.selectedLevel
    _hafalanState.value = HafalanUiState(selectedLevel = curLevel)
  }

  private fun buildHafalanQuestions(
    level: JlptLevel,
    category: HafalanCategory,
    progressMap: Map<String, CardProgressEntity>,
    batchSize: Int,
    reviewAll: Boolean,
  ): List<HafalanQuestion> {
    return when (category) {
      HafalanCategory.KANJI -> {
        val levelItems = repository.getKanjiByLevel(level)
        val unmastered = levelItems.filter { progressMap[it.id]?.isMastered != true }
        val chosen =
          if (!reviewAll && unmastered.isNotEmpty()) {
            unmastered.take(batchSize)
          } else {
            levelItems.shuffled().take(batchSize)
          }
        val pool = if (levelItems.size >= 4) levelItems else allKanji
        chosen.map { item ->
          val distractors =
            pool
              .filter { it.meaningId != item.meaningId }
              .distinctBy { it.meaningId }
              .shuffled()
              .take(3)
              .map { it.meaningId }
          val options = (distractors + item.meaningId).shuffled()
          HafalanQuestion(
            itemId = item.id,
            categoryLabel = "Kanji ${level.badgeText}",
            prompt = item.kanji,
            subPrompt =
              "Kanji ${level.badgeText} (${item.strokeCount} goresan) â€¢ Apa artinya?",
            speakText = item.exampleWord,
            options = options,
            correctIndex = options.indexOf(item.meaningId),
            explanation =
              "${item.kanji} artinya '${item.meaningId}'. On: ${item.onyomi} â€¢ Kun: ${item.kunyomi}. Contoh: ${item.exampleWord} (${item.exampleReading}).",
            wasAlreadyMastered = progressMap[item.id]?.isMastered == true,
          )
        }
      }
      HafalanCategory.VOCAB -> {
        val levelItems = repository.getVocabByLevel(level)
        val unmastered = levelItems.filter { progressMap[it.id]?.isMastered != true }
        val chosen =
          if (!reviewAll && unmastered.isNotEmpty()) {
            unmastered.take(batchSize)
          } else {
            levelItems.shuffled().take(batchSize)
          }
        val pool = if (levelItems.size >= 4) levelItems else allVocab
        chosen.map { item ->
          val distractors =
            pool
              .filter { it.meaningId != item.meaningId }
              .distinctBy { it.meaningId }
              .shuffled()
              .take(3)
              .map { it.meaningId }
          val options = (distractors + item.meaningId).shuffled()
          HafalanQuestion(
            itemId = item.id,
            categoryLabel = "Kosakata ${level.badgeText}",
            prompt = item.word,
            subPrompt = "${item.reading} (${item.romaji}) â€¢ Apa artinya?",
            speakText = item.word,
            options = options,
            correctIndex = options.indexOf(item.meaningId),
            explanation =
              "${item.word} (${item.romaji}) berarti '${item.meaningId}'. Contoh: ${item.exampleSentence} (${item.exampleMeaningId}).",
            wasAlreadyMastered = progressMap[item.id]?.isMastered == true,
          )
        }
      }
      HafalanCategory.PARTIKEL -> {
        val levelItems = repository.getParticlesByLevel(level)
        val unmastered = levelItems.filter { progressMap[it.id]?.isMastered != true }
        val chosen =
          if (!reviewAll && unmastered.isNotEmpty()) {
            unmastered.take(batchSize)
          } else {
            levelItems.shuffled().take(batchSize)
          }
        val pool = if (levelItems.size >= 4) levelItems else allParticles
        chosen.map { item ->
          val distractors =
            pool
              .filter { it.particle != item.particle }
              .distinctBy { it.particle }
              .shuffled()
              .take(3)
              .map { it.particle }
          val options = (distractors + item.particle).shuffled()
          HafalanQuestion(
            itemId = item.id,
            categoryLabel = "Partikel ${level.badgeText}",
            prompt = item.blankSentenceJp,
            subPrompt = "Arti: \"${item.sentenceMeaningId}\" â€¢ Pilih partikel tepat:",
            speakText = item.fullSentenceJp,
            options = options,
            correctIndex = options.indexOf(item.particle),
            explanation =
              "${item.particle} (${item.romaji}): ${item.meaningId}. ${item.usageNoteId} Kalimat: ${item.fullSentenceJp}",
            wasAlreadyMastered = progressMap[item.id]?.isMastered == true,
          )
        }
      }
    }
  }

  // ==================== TES MENULIS KANJI (N5â€“N1) ====================

  fun startKanjiWriteTest(level: JlptLevel) {
    val levelPool =
      repository
        .getKanjiByLevel(level)
        .filter { it.strokePaths.isNotEmpty() }
        .shuffled()
        .take(10)

    if (levelPool.isEmpty()) {
      _noticeMessage.value =
        "Belum ada Kanji ${level.badgeText} untuk diuji. Buka materi premium sekali agar data tersinkron."
      return
    }

    val questions =
      levelPool.map { item ->
        val onyomiKana = item.onyomi.trim().takeIf { it.isNotEmpty() && it != "-" }
        val kunyomiKana = item.kunyomi.trim().takeIf { it.isNotEmpty() && it != "-" }
        val fallbackKana = item.exampleReading.trim()
        val firstSpeakRaw =
          (kunyomiKana ?: onyomiKana ?: fallbackKana)
            .split("/")
            .firstOrNull()
            ?.replace("(", "")
            ?.replace(")", "")
            ?.trim()
            .orEmpty()
            .ifEmpty { fallbackKana }

        KanjiWriteTestQuestion(
          kanji = item,
          onyomiKana = onyomiKana,
          onyomiRomaji = onyomiKana?.let { KanaRomajiConverter.toRomaji(it) },
          kunyomiKana = kunyomiKana,
          kunyomiRomaji = kunyomiKana?.let { KanaRomajiConverter.toRomaji(it) },
          fallbackReadingKana = fallbackKana,
          fallbackReadingRomaji = KanaRomajiConverter.toRomaji(fallbackKana),
          speakReading = firstSpeakRaw,
          strokePaths = item.strokePaths,
        )
      }

    _kanjiWriteTestState.value =
      KanjiWriteTestUiState(
        selectedLevel = level,
        isActive = true,
        isFinished = false,
        questions = questions,
        currentIndex = 0,
        hasCheckedCurrent = false,
        showOverlay = true,
        currentResult = null,
        attempts = emptyList(),
      )
  }

  fun submitKanjiWriteAttempt(userStrokes: List<List<StrokePoint>>) {
    val state = _kanjiWriteTestState.value
    if (!state.isActive || state.isFinished || state.hasCheckedCurrent) return
    val currentQ = state.questions.getOrNull(state.currentIndex) ?: return

    val result = KanjiStrokeMatcher.evaluate(userStrokes, currentQ.strokePaths)
    if (result.passed) {
      viewModelScope.launch {
        repository.markCardReviewed(
          cardId = currentQ.kanji.id,
          category = "Kanji ${currentQ.kanji.level.badgeText}",
          mastered = true,
        )
      }
    }

    _kanjiWriteTestState.update {
      it.copy(
        hasCheckedCurrent = true,
        showOverlay = true,
        currentResult = result,
        attempts = it.attempts + KanjiWriteTestAttempt(currentQ, result),
      )
    }
  }

  fun toggleKanjiWriteOverlay(show: Boolean) {
    _kanjiWriteTestState.update { it.copy(showOverlay = show) }
  }

  fun nextKanjiWriteQuestion() {
    val state = _kanjiWriteTestState.value
    if (!state.isActive || state.isFinished) return
    val nextIdx = state.currentIndex + 1
    if (nextIdx >= state.questions.size) {
      _kanjiWriteTestState.update { it.copy(isFinished = true) }
    } else {
      _kanjiWriteTestState.update {
        it.copy(
          currentIndex = nextIdx,
          hasCheckedCurrent = false,
          showOverlay = true,
          currentResult = null,
        )
      }
    }
  }

  fun exitKanjiWriteTest() {
    _kanjiWriteTestState.value = KanjiWriteTestUiState()
  }

  class Factory(private val repository: JapaneseLearningRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return NihongoViewModel(repository) as T
    }
  }
}
