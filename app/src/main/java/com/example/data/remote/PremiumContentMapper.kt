package com.example.data.remote

import com.example.data.curriculum.ChoukaiMode
import com.example.data.curriculum.ChoukaiQuestion
import com.example.data.curriculum.ChoukaiSpeakerRole
import com.example.data.curriculum.ChoukaiTurn
import com.example.data.curriculum.CuratedExamGrammarItem
import com.example.data.curriculum.CuratedJlptItem
import com.example.data.curriculum.ExamQuestionFormat
import com.example.data.model.DailyExamItem
import com.example.data.model.DailyExamSection
import com.example.data.model.JlptLevel
import com.example.data.model.KanjiItem
import com.example.data.model.ParticleItem
import com.example.data.model.RubyToken
import com.example.data.model.StoryChapter
import com.example.data.model.StoryItem
import com.example.data.model.StorySentence
import com.example.data.model.VocabItem

data class MappedPremiumContent(
  val kanji: List<KanjiItem> = emptyList(),
  val vocab: List<VocabItem> = emptyList(),
  val particles: List<ParticleItem> = emptyList(),
  val stories: List<StoryItem> = emptyList(),
  val choukai: List<ChoukaiQuestion> = emptyList(),
  val examCurated: List<CuratedJlptItem> = emptyList(),
  val examGrammar: List<CuratedExamGrammarItem> = emptyList(),
  val dailyExam: List<DailyExamItem> = emptyList(),
)

private fun parseLevel(raw: String): JlptLevel? =
  runCatching { JlptLevel.valueOf(raw.trim().uppercase()) }.getOrNull()

private fun RemoteRubyToken.toRubyToken(): RubyToken =
  RubyToken(text = text, furigana = furigana, romaji = romaji, meaningId = meaningId)

private fun RemoteStorySentence.toStorySentence(): StorySentence =
  StorySentence(
    tokens = tokens.map { it.toRubyToken() },
    indonesianMeaning = indonesianMeaning,
    romaji = romaji,
  )

private fun RemoteStoryChapter.toStoryChapter(): StoryChapter =
  StoryChapter(
    chapterLabelJp = chapterLabelJp,
    chapterLabelId = chapterLabelId,
    subtitleTokens = subtitleTokens?.map { it.toRubyToken() },
    subtitleRomaji = subtitleRomaji,
    subtitleIndonesian = subtitleIndonesian,
    sentences = sentences.map { it.toStorySentence() },
  )

private fun RemoteExamItem.toCuratedJlpt(level: JlptLevel): CuratedJlptItem? {
  val format = runCatching { ExamQuestionFormat.valueOf(format.trim().uppercase()) }.getOrNull()
    ?: return null
  if (format == ExamQuestionFormat.GRAMMAR_BLANK) return null
  val correct = options.getOrNull(correctIndex) ?: return null
  val rest = options.filterIndexed { index, _ -> index != correctIndex }.filter { it != correct }
  return CuratedJlptItem(
    level = level,
    format = format,
    promptJp = promptJp,
    options = listOf(correct) + rest,
    explanationJp = explanationJp,
  )
}

private fun RemoteExamItem.toCuratedGrammar(level: JlptLevel): CuratedExamGrammarItem? {
  val format = runCatching { ExamQuestionFormat.valueOf(format.trim().uppercase()) }.getOrNull()
    ?: return null
  if (format != ExamQuestionFormat.GRAMMAR_BLANK) return null
  return CuratedExamGrammarItem(
    level = level,
    promptJp = promptJp,
    options = options,
    correctIndex = correctIndex.coerceIn(0, (options.size - 1).coerceAtLeast(0)),
    explanationJp = explanationJp,
  )
}

fun PremiumContentPayload.toMapped(): MappedPremiumContent {
  val mappedKanji =
    kanji.mapNotNull { row ->
      val level = parseLevel(row.level) ?: return@mapNotNull null
      if (row.kanji.isBlank()) return@mapNotNull null
      KanjiItem(
        id = row.id,
        kanji = row.kanji,
        level = level,
        meaningId = row.meaningId,
        onyomi = row.onyomi,
        kunyomi = row.kunyomi,
        strokeCount = row.strokeCount,
        exampleWord = row.exampleWord,
        exampleReading = row.exampleReading,
        exampleMeaningId = row.exampleMeaningId,
        kidsTip = row.kidsTip,
        strokePaths = row.strokePaths,
      )
    }

  val mappedVocab =
    vocab.mapNotNull { row ->
      val level = parseLevel(row.level) ?: return@mapNotNull null
      if (row.word.isBlank()) return@mapNotNull null
      VocabItem(
        id = row.id,
        word = row.word,
        reading = row.reading,
        romaji = row.romaji,
        meaningId = row.meaningId,
        level = level,
        category = row.category,
        exampleSentence = row.exampleSentence,
        exampleMeaningId = row.exampleMeaningId,
      )
    }

  val mappedParticles =
    particles.mapNotNull { row ->
      val level = parseLevel(row.level) ?: return@mapNotNull null
      if (row.particle.isBlank()) return@mapNotNull null
      ParticleItem(
        id = row.id,
        particle = row.particle,
        romaji = row.romaji,
        meaningId = row.meaningId,
        usageNoteId = row.usageNoteId,
        level = level,
        blankSentenceJp = row.blankSentenceJp,
        fullSentenceJp = row.fullSentenceJp,
        sentenceMeaningId = row.sentenceMeaningId,
      )
    }

  val mappedStories =
    stories.mapNotNull { row ->
      val level = parseLevel(row.level) ?: return@mapNotNull null
      if (row.id.isBlank()) return@mapNotNull null
      val chapters = row.chapters.map { it.toStoryChapter() }
      StoryItem(
        id = row.id,
        level = level,
        titleTokens = row.titleTokens.map { it.toRubyToken() },
        titleIndonesian = row.titleIndonesian,
        summaryIndonesian = row.summaryIndonesian,
        moralIndonesian = row.moralIndonesian,
        coverEmoji = row.coverEmoji,
        chapters = chapters,
      )
    }

  val mappedChoukai =
    choukai.mapNotNull { row ->
      val level = parseLevel(row.level) ?: return@mapNotNull null
      val mode = runCatching { ChoukaiMode.valueOf(row.mode.trim().uppercase()) }.getOrNull()
        ?: ChoukaiMode.CONVERSATION
      if (mode == ChoukaiMode.ALL) return@mapNotNull null
      if (row.options.size < 2 || row.correctIndex !in row.options.indices) {
        return@mapNotNull null
      }
      ChoukaiQuestion(
        id = row.id,
        level = level,
        mode = mode,
        situationJp = row.situationJp,
        turns =
          row.turns.map { turn ->
            val role =
              runCatching { ChoukaiSpeakerRole.valueOf(turn.speaker.trim().uppercase()) }
                .getOrDefault(ChoukaiSpeakerRole.NARRATOR)
            ChoukaiTurn(speaker = role, textJp = turn.textJp)
          },
        questionJp = row.questionJp,
        options = row.options,
        correctIndex = row.correctIndex,
        explanationJp = row.explanationJp,
      )
    }

  val curated = mutableListOf<CuratedJlptItem>()
  val grammar = mutableListOf<CuratedExamGrammarItem>()
  exam.forEach { row ->
    val level = parseLevel(row.level) ?: return@forEach
    row.toCuratedJlpt(level)?.let(curated::add)
    row.toCuratedGrammar(level)?.let(grammar::add)
  }

  val mappedDailyExam =
    dailyExam.mapNotNull { row ->
      val level = parseLevel(row.level) ?: return@mapNotNull null
      val section =
        runCatching { DailyExamSection.valueOf(row.section.trim().uppercase()) }.getOrNull()
          ?: return@mapNotNull null
      if (row.promptJp.isBlank()) return@mapNotNull null
      if (row.options.size < 2 || row.correctIndex !in row.options.indices) {
        return@mapNotNull null
      }
      DailyExamItem(
        id = row.id,
        level = level,
        section = section,
        instructionJp = row.instructionJp,
        passageJp = row.passageJp,
        promptJp = row.promptJp,
        options = row.options,
        correctIndex = row.correctIndex,
        explanationJp = row.explanationJp,
        situationJp = row.situationJp,
        turns =
          row.turns.map { turn ->
            val role =
              runCatching { ChoukaiSpeakerRole.valueOf(turn.speaker.trim().uppercase()) }
                .getOrDefault(ChoukaiSpeakerRole.NARRATOR)
            ChoukaiTurn(speaker = role, textJp = turn.textJp)
          },
      )
    }

  return MappedPremiumContent(
    kanji = mappedKanji,
    vocab = mappedVocab,
    particles = mappedParticles,
    stories = mappedStories,
    choukai = mappedChoukai,
    examCurated = curated,
    examGrammar = grammar,
    dailyExam = mappedDailyExam,
  )
}
