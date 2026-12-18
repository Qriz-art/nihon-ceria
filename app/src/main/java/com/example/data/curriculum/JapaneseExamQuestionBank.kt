package com.example.data.curriculum

import com.example.data.model.JlptLevel
import com.example.data.model.KanjiItem
import com.example.data.model.VocabItem

enum class ExamCategory(val labelJp: String, val subtitleJp: String) {
  ALL("総合", "文字・語彙・文法"),
  KANJI("漢字", "漢字読み・表記・文脈"),
  VOCAB("語彙", "文脈・類義・用法"),
  GRAMMAR("文法", "文の文法・並べ替え"),
}

data class ExamQuestion(
  val format: ExamQuestionFormat,
  val sectionNumberJp: String,
  val categoryLabelJp: String,
  val instructionJp: String,
  val promptJp: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanationJp: String,
)

object JapaneseExamQuestionBank {
  const val EXAM_QUESTION_COUNT = 15
  const val EXAM_TIMER_SECONDS = 10 * 60

  private val latinRegex = Regex("[A-Za-z]")
  private val kanjiCharRegex = Regex("[\\u4E00-\\u9FFF]")

  fun buildExam(
    level: JlptLevel,
    category: ExamCategory,
    @Suppress("UNUSED_PARAMETER") levelKanji: List<KanjiItem>,
    levelVocab: List<VocabItem>,
    curated: List<CuratedJlptItem>,
    grammar: List<CuratedExamGrammarItem>,
  ): List<ExamQuestion> {
    val cleanVocab =
      levelVocab.filter {
        !latinRegex.containsMatchIn(it.word) &&
          !latinRegex.containsMatchIn(it.reading) &&
          !latinRegex.containsMatchIn(it.exampleSentence)
      }

    return when (category) {
      ExamCategory.ALL -> buildAllExam(level, cleanVocab, curated, grammar)
      ExamCategory.KANJI -> buildKanjiExam(level, cleanVocab, curated)
      ExamCategory.VOCAB -> buildVocabExam(level, cleanVocab, curated)
      ExamCategory.GRAMMAR -> buildGrammarExam(level, curated, grammar)
    }
  }

  private fun buildAllExam(
    level: JlptLevel,
    cleanVocab: List<VocabItem>,
    curated: List<CuratedJlptItem>,
    grammarPool: List<CuratedExamGrammarItem>,
  ): List<ExamQuestion> {
    val reading = takeKanjiReading(level, cleanVocab, 3, "問題１", curated)
    val writing = takeCurated(level, ExamQuestionFormat.KANJI_WRITING, 2, "問題２", "漢字", curated)
    val context = takeContextBlanks(level, cleanVocab, 3, "問題３", "語彙", curated)
    val paraphrase = takeCurated(level, ExamQuestionFormat.PARAPHRASE, 1, "問題４", "語彙", curated)
    val usage = takeCurated(level, ExamQuestionFormat.WORD_USAGE, 2, "問題５", "語彙", curated)
    val grammar = takeGrammarBlanks(level, 2, "問題６", grammarPool)
    val starOrder = takeCurated(level, ExamQuestionFormat.STAR_ORDER, 2, "問題７", "文法", curated)
    return reading + writing + context + paraphrase + usage + grammar + starOrder
  }

  private fun buildKanjiExam(
    level: JlptLevel,
    cleanVocab: List<VocabItem>,
    curated: List<CuratedJlptItem>,
  ): List<ExamQuestion> {
    val reading = takeKanjiReading(level, cleanVocab, 6, "問題１", curated)
    val writing = takeCurated(level, ExamQuestionFormat.KANJI_WRITING, 5, "問題２", "漢字", curated)
    val kanjiContext = takeKanjiContextBlanks(cleanVocab, 4, "問題３")
    return reading + writing + kanjiContext
  }

  private fun buildVocabExam(
    level: JlptLevel,
    cleanVocab: List<VocabItem>,
    curated: List<CuratedJlptItem>,
  ): List<ExamQuestion> {
    val context = takeContextBlanks(level, cleanVocab, 6, "問題１", "語彙", curated)
    val paraphrase = takeCurated(level, ExamQuestionFormat.PARAPHRASE, 3, "問題２", "語彙", curated)
    val usage = takeCurated(level, ExamQuestionFormat.WORD_USAGE, 3, "問題３", "語彙", curated)
    val reading = takeKanjiReading(level, cleanVocab, 3, "問題４", curated)
    return context + paraphrase + usage + reading
  }

  private fun buildGrammarExam(
    level: JlptLevel,
    curated: List<CuratedJlptItem>,
    grammarPool: List<CuratedExamGrammarItem>,
  ): List<ExamQuestion> {
    val blanks = takeGrammarBlanks(level, 11, "問題１", grammarPool)
    val starOrders = takeCurated(level, ExamQuestionFormat.STAR_ORDER, 4, "問題２", "文法", curated)
    return blanks + starOrders
  }

  private fun takeCurated(
    level: JlptLevel,
    format: ExamQuestionFormat,
    count: Int,
    sectionNumberJp: String,
    categoryLabelJp: String,
    curated: List<CuratedJlptItem>,
  ): List<ExamQuestion> {
    return curated
      .filter { it.level == level && it.format == format }
      .shuffled()
      .take(count)
      .map { item ->
        val correctOpt = item.options[0]
        val shuffledOpts = item.options.distinct().take(4).shuffled()
        ExamQuestion(
          format = format,
          sectionNumberJp = sectionNumberJp,
          categoryLabelJp = categoryLabelJp,
          instructionJp = instructionFor(format),
          promptJp = item.promptJp,
          options = shuffledOpts,
          correctIndex = shuffledOpts.indexOf(correctOpt),
          explanationJp = item.explanationJp,
        )
      }
  }

  private fun takeKanjiReading(
    level: JlptLevel,
    cleanVocab: List<VocabItem>,
    count: Int,
    sectionNumberJp: String,
    curatedPool: List<CuratedJlptItem>,
  ): List<ExamQuestion> {
    val curated = takeCurated(level, ExamQuestionFormat.KANJI_READING, count, sectionNumberJp, "漢字", curatedPool)
    val usedPrompts = curated.mapTo(mutableSetOf()) { stripMarkers(it.promptJp) }

    val kanjiVocab =
      cleanVocab.filter {
        it.word != it.reading &&
          kanjiCharRegex.containsMatchIn(it.word) &&
          it.exampleSentence.contains(it.word)
      }

    val dynamicCandidates =
      kanjiVocab
        .shuffled()
        .mapNotNull { item ->
          val sentence = item.exampleSentence.replaceFirst(item.word, "[[${item.word}]]")
          if (usedPrompts.contains(stripMarkers(sentence))) return@mapNotNull null

          val distractors =
            kanjiVocab
              .asSequence()
              .filter { it.reading != item.reading && it.reading.isNotBlank() }
              .sortedBy { kotlin.math.abs(it.reading.length - item.reading.length) }
              .map { it.reading }
              .distinct()
              .take(8)
              .shuffled()
              .take(3)
              .toList()
          if (distractors.size < 3) return@mapNotNull null

          val options = (distractors + item.reading).shuffled()
          usedPrompts.add(stripMarkers(sentence))
          ExamQuestion(
            format = ExamQuestionFormat.KANJI_READING,
            sectionNumberJp = sectionNumberJp,
            categoryLabelJp = "漢字",
            instructionJp = instructionFor(ExamQuestionFormat.KANJI_READING),
            promptJp = sentence,
            options = options,
            correctIndex = options.indexOf(item.reading),
            explanationJp = "「${item.word}」は「${item.reading}」と読みます。",
          )
        }

    return (curated + dynamicCandidates).shuffled().take(count)
  }

  private fun takeContextBlanks(
    level: JlptLevel,
    cleanVocab: List<VocabItem>,
    count: Int,
    sectionNumberJp: String,
    categoryLabelJp: String,
    curatedPool: List<CuratedJlptItem>,
    usedPrompts: MutableSet<String> = mutableSetOf(),
  ): List<ExamQuestion> {
    val curated = takeCurated(level, ExamQuestionFormat.CONTEXT_BLANK, count, sectionNumberJp, categoryLabelJp, curatedPool)
    curated.forEach { usedPrompts.add(it.promptJp) }
    val remaining = (count - curated.size).coerceAtLeast(0)
    if (remaining == 0) return curated

    val dynamic =
      cleanVocab
        .filter { it.exampleSentence.contains(it.word) }
        .shuffled()
        .mapNotNull { item ->
          val masked = item.exampleSentence.replaceFirst(item.word, "（　　）")
          if (usedPrompts.contains(masked)) return@mapNotNull null
          val distractors =
            cleanVocab
              .asSequence()
              .filter { it.word != item.word }
              .map { it.word }
              .distinct()
              .shuffled()
              .take(3)
              .toList()
          if (distractors.size < 3) return@mapNotNull null
          val options = (distractors + item.word).shuffled()
          usedPrompts.add(masked)
          ExamQuestion(
            format = ExamQuestionFormat.CONTEXT_BLANK,
            sectionNumberJp = sectionNumberJp,
            categoryLabelJp = categoryLabelJp,
            instructionJp = instructionFor(ExamQuestionFormat.CONTEXT_BLANK),
            promptJp = masked,
            options = options,
            correctIndex = options.indexOf(item.word),
            explanationJp = "正しくは「${item.exampleSentence}」です。",
          )
        }
        .take(remaining)

    val filled = curated + dynamic
    val shortage = (count - filled.size).coerceAtLeast(0)
    return filled + takeReadingFallback(cleanVocab, shortage, sectionNumberJp, categoryLabelJp)
  }

  private fun takeKanjiContextBlanks(
    cleanVocab: List<VocabItem>,
    count: Int,
    sectionNumberJp: String,
  ): List<ExamQuestion> {
    val kanjiVocab =
      cleanVocab.filter {
        kanjiCharRegex.containsMatchIn(it.word) && it.exampleSentence.contains(it.word)
      }
    val fromExamples =
      kanjiVocab
        .shuffled()
        .mapNotNull { item ->
          val masked = item.exampleSentence.replaceFirst(item.word, "（　　）")
          val distractors =
            kanjiVocab
              .asSequence()
              .filter { it.word != item.word }
              .map { it.word }
              .distinct()
              .shuffled()
              .take(3)
              .toList()
          if (distractors.size < 3) return@mapNotNull null
          val options = (distractors + item.word).shuffled()
          ExamQuestion(
            format = ExamQuestionFormat.CONTEXT_BLANK,
            sectionNumberJp = sectionNumberJp,
            categoryLabelJp = "漢字",
            instructionJp = instructionFor(ExamQuestionFormat.CONTEXT_BLANK),
            promptJp = masked,
            options = options,
            correctIndex = options.indexOf(item.word),
            explanationJp = "正しくは「${item.exampleSentence}」です。（${item.word}：${item.reading}）",
          )
        }
        .take(count)

    if (fromExamples.size >= count) return fromExamples
    val kanjiPool = cleanVocab.filter { kanjiCharRegex.containsMatchIn(it.word) }
    return fromExamples +
      takeReadingFallback(kanjiPool, count - fromExamples.size, sectionNumberJp, "漢字")
  }

  private fun takeReadingFallback(
    pool: List<VocabItem>,
    count: Int,
    sectionNumberJp: String,
    categoryLabelJp: String,
  ): List<ExamQuestion> {
    if (count <= 0) return emptyList()
    val allReadings = pool.map { it.reading }.filter { it.isNotBlank() }.distinct()
    return pool
      .filter { it.word != it.reading && it.reading.isNotBlank() }
      .distinctBy { it.word }
      .shuffled()
      .mapNotNull { item ->
        val distractors =
          allReadings
            .filter { it != item.reading }
            .shuffled()
            .take(3)
        if (distractors.size < 3) return@mapNotNull null
        val options = (distractors + item.reading).shuffled()
        ExamQuestion(
          format = ExamQuestionFormat.KANJI_READING,
          sectionNumberJp = sectionNumberJp,
          categoryLabelJp = categoryLabelJp,
          instructionJp = instructionFor(ExamQuestionFormat.KANJI_READING),
          promptJp = "「[[${item.word}]]」の 読み方は 何ですか。",
          options = options,
          correctIndex = options.indexOf(item.reading),
          explanationJp = "「${item.word}」は「${item.reading}」と読みます。",
        )
      }
      .take(count)
  }

  private fun takeGrammarBlanks(
    level: JlptLevel,
    count: Int,
    sectionNumberJp: String,
    curatedPool: List<CuratedExamGrammarItem>,
  ): List<ExamQuestion> {
    return curatedPool
      .filter { it.level == level }
      .shuffled()
      .take(count)
      .map { item ->
        val correctOpt = item.options[item.correctIndex]
        val shuffledOpts = item.options.distinct().take(4).shuffled()
        ExamQuestion(
          format = ExamQuestionFormat.GRAMMAR_BLANK,
          sectionNumberJp = sectionNumberJp,
          categoryLabelJp = "文法",
          instructionJp = instructionFor(ExamQuestionFormat.GRAMMAR_BLANK),
          promptJp = item.promptJp,
          options = shuffledOpts,
          correctIndex = shuffledOpts.indexOf(correctOpt),
          explanationJp = "正しくは「${item.promptJp.replace("（　　）", correctOpt)}」です。${item.explanationJp}",
        )
      }
  }

  fun stripMarkers(text: String): String = text.replace("[[", "").replace("]]", "")

  private fun instructionFor(format: ExamQuestionFormat): String =
    when (format) {
      ExamQuestionFormat.KANJI_READING ->
        "＿＿＿のことばの 読み方として 最もよいものを、1・2・3・4から 一つえらびなさい。"
      ExamQuestionFormat.KANJI_WRITING ->
        "＿＿＿のことばを 漢字で 書くとき、最もよいものを 1・2・3・4から 一つえらびなさい。"
      ExamQuestionFormat.CONTEXT_BLANK ->
        "（　　）に入れるのに 最もよいものを、1・2・3・4から 一つえらびなさい。"
      ExamQuestionFormat.PARAPHRASE ->
        "＿＿＿のことばに 意味が 最も近いものを、1・2・3・4から 一つえらびなさい。"
      ExamQuestionFormat.WORD_USAGE ->
        "つぎのことばの 使い方として 最もよいものを、1・2・3・4から 一つえらびなさい。"
      ExamQuestionFormat.GRAMMAR_BLANK ->
        "つぎの文の（　　）に入れるのに 最もよいものを、1・2・3・4から 一つえらびなさい。"
      ExamQuestionFormat.STAR_ORDER ->
        "つぎの文の ★ に入る 最もよいものを、1・2・3・4から 一つえらびなさい。"
    }
}
