package com.example

import com.example.data.curriculum.ChoukaiMode
import com.example.data.curriculum.ChoukaiN5N3Curriculum
import com.example.data.curriculum.ChoukaiQuestionBank
import com.example.data.curriculum.ExamCategory
import com.example.data.curriculum.HiraganaCurriculum
import com.example.data.curriculum.JapaneseExamAuthenticN5N3
import com.example.data.curriculum.JapaneseExamGrammarN5N3
import com.example.data.curriculum.JapaneseExamQuestionBank
import com.example.data.curriculum.KanjiN5N4Curriculum
import com.example.data.curriculum.KanjiStrokeCurriculum
import com.example.data.curriculum.KatakanaCurriculum
import com.example.data.curriculum.ParticleCurriculum
import com.example.data.curriculum.StoryCurriculum
import com.example.data.curriculum.VocabCurriculum
import com.example.data.model.DailyExamSection
import com.example.data.model.JlptLevel
import com.example.data.model.KanaGroup
import com.example.ui.components.KanjiStrokeEngine
import com.example.ui.components.KanjiStrokeMatcher
import com.example.ui.components.StrokePoint
import com.example.ui.dailyExamSessionsFor
import com.example.ui.nextHafalanWeight
import com.example.ui.pickWeightedHafalanId
import com.example.util.KanaRomajiConverter
import java.util.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun curriculum_hasCompleteKanaN5KanjiVocabStories_andUniqueIds() {
    val hiraGojuon = HiraganaCurriculum.items.filter { it.group == KanaGroup.GOJUON }
    val kataGojuon = KatakanaCurriculum.items.filter { it.group == KanaGroup.GOJUON }
    assertEquals(46, hiraGojuon.size)
    assertEquals(46, kataGojuon.size)

    val n5 = KanjiN5N4Curriculum.n5Kanji
    assertEquals(80, n5.size)
    assertEquals("N5 kanji characters must be unique", 80, n5.map { it.kanji }.toSet().size)

    assertTrue(VocabCurriculum.items.all { it.level == JlptLevel.N5 })
    assertTrue(ParticleCurriculum.items.all { it.level == JlptLevel.N5 })

    val stories = StoryCurriculum.stories
    assertTrue(stories.all { it.level == JlptLevel.N5 })
    stories.forEach { story ->
      assertTrue(story.sentences.isNotEmpty())
      assertTrue(
        "Story ${story.id} must include furigana tokens",
        story.sentences.any { s -> s.tokens.any { !it.furigana.isNullOrBlank() } },
      )
      story.sentences.forEach { s ->
        assertTrue(s.indonesianMeaning.isNotBlank())
        assertTrue(s.plainJapanese.isNotBlank())
      }
    }

    val allIds =
      HiraganaCurriculum.items.map { it.id } +
        KatakanaCurriculum.items.map { it.id } +
        n5.map { it.id } +
        VocabCurriculum.items.map { it.id } +
        ParticleCurriculum.items.map { it.id } +
        stories.map { it.id }

    assertEquals("All curriculum IDs must be unique", allIds.size, allIds.toSet().size)
  }

  @Test
  fun kanjiStrokeCurriculum_coversAllN5KanjiWithMatchingStrokeCounts() {
    val n5 = KanjiN5N4Curriculum.n5Kanji
    assertEquals(80, n5.size)
    val errors = mutableListOf<String>()
    n5.forEach { item ->
      val strokes = KanjiStrokeCurriculum.getStrokes(item.kanji)
      if (strokes.isEmpty()) {
        errors.add("${item.id}: missing strokes (expected ${item.strokeCount})")
      } else if (strokes.size != item.strokeCount) {
        errors.add("${item.id}: expected ${item.strokeCount}, got ${strokes.size}")
      }
      strokes.forEachIndexed { idx, path ->
        if (!path.trim().startsWith("M")) {
          errors.add("${item.id} stroke #${idx + 1}: invalid start '$path'")
        }
      }
    }
    assertTrue("Stroke parity errors:\n${errors.joinToString("\n")}", errors.isEmpty())
  }

  @Test
  fun japaneseExamQuestionBank_generates15FourChoiceJapaneseQuestionsForN5() {
    val latinRegex = Regex("[A-Za-z]")

    JlptLevel.entries.forEach { level ->
      if (level != JlptLevel.N5) return@forEach
      val levelKanji = KanjiN5N4Curriculum.n5Kanji
      val levelVocab = VocabCurriculum.items.filter { it.level == level }
      ExamCategory.entries.forEach { category ->
        val questions =
          JapaneseExamQuestionBank.buildExam(
            level = level,
            category = category,
            levelKanji = levelKanji,
            levelVocab = levelVocab,
            curated = JapaneseExamAuthenticN5N3.items,
            grammar = JapaneseExamGrammarN5N3.items,
          )
        assertEquals("Expected 15 questions for $level $category", 15, questions.size)
        if (category == ExamCategory.ALL) {
          val distinctFormats = questions.map { it.format }.toSet()
          assertTrue(
            "Expected varied JLPT formats in ALL exam for $level, got $distinctFormats",
            distinctFormats.size >= 5,
          )
        }
        questions.forEach { q ->
          assertEquals("Expected 4 options", 4, q.options.size)
          assertEquals("Options must be distinct", 4, q.options.distinct().size)
          assertTrue("Valid correctIndex", q.correctIndex in 0..3)
          assertTrue(q.instructionJp.isNotBlank() && q.promptJp.isNotBlank() && q.explanationJp.isNotBlank())
          val stripped = JapaneseExamQuestionBank.stripMarkers(q.promptJp)
          assertTrue(
            "No unmatched brackets in $level $category: ${q.promptJp}",
            !stripped.contains("[[") && !stripped.contains("]]"),
          )
          when (q.format) {
            com.example.data.curriculum.ExamQuestionFormat.KANJI_READING,
            com.example.data.curriculum.ExamQuestionFormat.KANJI_WRITING,
            com.example.data.curriculum.ExamQuestionFormat.PARAPHRASE -> {
              val match = Regex("\\[\\[(.+?)]]").find(q.promptJp)
              assertTrue("Expected [[target]] underline in ${q.promptJp}", match != null && match.groupValues[1].isNotBlank())
            }
            com.example.data.curriculum.ExamQuestionFormat.WORD_USAGE -> {
              assertTrue("Expected full sentences in WORD_USAGE options", q.options.all { it.length >= 6 })
            }
            com.example.data.curriculum.ExamQuestionFormat.STAR_ORDER -> {
              assertTrue("Expected ★ marker in STAR_ORDER", q.promptJp.contains("★"))
            }
            else -> Unit
          }
          assertTrue(
            "No Latin/Indonesian text allowed in $level $category: ${q.promptJp}",
            !latinRegex.containsMatchIn(q.instructionJp) &&
              !latinRegex.containsMatchIn(q.promptJp) &&
              !latinRegex.containsMatchIn(q.explanationJp) &&
              q.options.none { latinRegex.containsMatchIn(it) },
          )
        }
      }
    }
  }

  @Test
  fun choukaiQuestionBank_hasLongConversationsAndStoriesForN5() {
    val latinRegex = Regex("[A-Za-z]")
    val allChoukai = ChoukaiN5N3Curriculum.items
    val level = JlptLevel.N5
    val allSession = ChoukaiQuestionBank.buildSession(level, ChoukaiMode.ALL, allChoukai)
    val convSession = ChoukaiQuestionBank.buildSession(level, ChoukaiMode.CONVERSATION, allChoukai)
    val storySession = ChoukaiQuestionBank.buildSession(level, ChoukaiMode.STORY, allChoukai)

    assertEquals("Expected 8 Choukai items in ALL for $level", 8, allSession.size)
    assertEquals("Expected 4 long conversations for $level", 4, convSession.size)
    assertEquals("Expected 4 audio stories for $level", 4, storySession.size)

    allSession.forEach { q ->
      assertTrue("Expected multi-turn/sentence passage in ${q.id}", q.turns.size >= 5)
      assertEquals("Expected 4 spoken options in ${q.id}", 4, q.options.size)
      assertEquals("Options must be distinct in ${q.id}", 4, q.options.distinct().size)
      assertTrue("Valid correctIndex in ${q.id}", q.correctIndex in 0..3)
      assertTrue(q.situationJp.isNotBlank() && q.questionJp.isNotBlank() && q.explanationJp.isNotBlank())
      assertTrue(
        "No Latin/Indonesian text allowed in Choukai ${q.id}",
        !latinRegex.containsMatchIn(q.situationJp) &&
          !latinRegex.containsMatchIn(q.questionJp) &&
          !latinRegex.containsMatchIn(q.explanationJp) &&
          q.turns.none { latinRegex.containsMatchIn(it.textJp) } &&
          q.options.none { latinRegex.containsMatchIn(it) },
      )
    }
  }

  @Test
  fun momotaroBook_hasSingleLibraryEntryWithThreeChaptersAndTokenLookupMetadata() {
    val momotaroEntries = StoryCurriculum.stories.filter { it.id.startsWith("story_n5_momotaro") }
    assertEquals("Momotaro must be a single library story", 1, momotaroEntries.size)

    val momotaro = momotaroEntries.first()
    val chapters = momotaro.resolvedChapters
    assertEquals(3, chapters.size)

    val bab1 = chapters[0]
    val bab2 = chapters[1]
    val bab3 = chapters[2]

    assertEquals("第一章", bab1.chapterLabelJp)
    assertEquals("Bab I", bab1.chapterLabelId)
    assertEquals(10, bab1.sentences.size)

    assertEquals("第二章", bab2.chapterLabelJp)
    assertEquals("Bab II", bab2.chapterLabelId)
    assertEquals(9, bab2.sentences.size)
    assertTrue(!bab2.subtitleTokens.isNullOrEmpty())
    assertTrue(!bab2.subtitleRomaji.isNullOrBlank())
    assertTrue(!bab2.subtitleIndonesian.isNullOrBlank())

    assertEquals("第三章", bab3.chapterLabelJp)
    assertEquals("Bab III", bab3.chapterLabelId)
    assertEquals(8, bab3.sentences.size)
    assertTrue(!bab3.subtitleTokens.isNullOrEmpty())
    assertTrue(!bab3.subtitleRomaji.isNullOrBlank())
    assertTrue(!bab3.subtitleIndonesian.isNullOrBlank())

    chapters.forEach { chapter ->
      chapter.sentences.forEach { paragraph ->
        assertTrue(!paragraph.romaji.isNullOrBlank())
        assertTrue(paragraph.indonesianMeaning.isNotBlank())
        val kanjiTokens = paragraph.tokens.filter { !it.furigana.isNullOrBlank() }
        assertTrue(kanjiTokens.isNotEmpty())
        kanjiTokens.forEach { token ->
          assertTrue("Missing romaji for ${token.text}", !token.romaji.isNullOrBlank())
          assertTrue("Missing meaningId for ${token.text}", !token.meaningId.isNullOrBlank())
        }
      }
    }
  }

  @Test
  fun particleCurriculum_coversN5WithBlanksAndAtLeastTenDistinctParticles() {
    val levelParticles = ParticleCurriculum.items.filter { it.level == JlptLevel.N5 }
    assertTrue("Expected >= 10 particles for N5", levelParticles.size >= 10)
    assertTrue(
      "Expected >= 10 distinct particles for N5 distractor generation",
      levelParticles.map { it.particle }.distinct().size >= 10,
    )
    assertEquals(
      "Particle IDs must be unique",
      levelParticles.size,
      levelParticles.map { it.id }.toSet().size,
    )
    levelParticles.forEach { item ->
      assertTrue(item.meaningId.isNotBlank())
      assertTrue(item.usageNoteId.isNotBlank())
      assertTrue(item.fullSentenceJp.isNotBlank())
      assertTrue(item.sentenceMeaningId.isNotBlank())
      assertTrue(
        "Blank sentence must contain placeholder for ${item.id}",
        item.blankSentenceJp.contains("（　）"),
      )
    }
  }

  @Test
  fun kanaRomajiConverter_handlesKatakanaHiraganaDigraphsAndSeparators() {
    assertEquals("nichi / jitsu", KanaRomajiConverter.toRomaji("ニチ / ジツ"))
    assertEquals("hito(tsu)", KanaRomajiConverter.toRomaji("ひと(つ)"))
    assertEquals("kyou", KanaRomajiConverter.toRomaji("きょう"))
    assertEquals("gakkou", KanaRomajiConverter.toRomaji("がっこう"))
    assertEquals("shuu", KanaRomajiConverter.toRomaji("シュー"))
    assertEquals("-", KanaRomajiConverter.toRomaji("-"))
  }

  @Test
  fun kanjiStrokeMatcher_evaluatesAccurateEmptyAndMismatchedStrokes() {
    val refStrokes = KanjiStrokeCurriculum.getStrokes("山")
    assertEquals(3, refStrokes.size)

    val exactUserStrokes = refStrokes.map { KanjiStrokeEngine.sampleNormalizedPathPoints(it, 20) }
    val exactResult = KanjiStrokeMatcher.evaluate(exactUserStrokes, refStrokes)
    assertTrue("Exact strokes should pass (${exactResult.scorePercent}%)", exactResult.passed)
    assertTrue("Exact strokes should score >= 95", exactResult.scorePercent >= 95)

    val emptyResult = KanjiStrokeMatcher.evaluate(emptyList(), refStrokes)
    assertFalse(emptyResult.passed)
    assertEquals(0, emptyResult.scorePercent)

    val wrongStrokes = listOf(listOf(StrokePoint(5f, 5f), StrokePoint(10f, 5f)))
    val wrongResult = KanjiStrokeMatcher.evaluate(wrongStrokes, KanjiStrokeCurriculum.getStrokes("国"))
    assertFalse("Single tiny corner stroke for 国 should not pass", wrongResult.passed)
    assertTrue(wrongResult.scorePercent < 60)
  }

  @Test
  fun hafalanWeight_decreasesOnCorrectRisesOnWrong_andStaysInBounds() {
    assertEquals(65.0, nextHafalanWeight(100f, true).toDouble(), 0.001)
    assertEquals(32.5, nextHafalanWeight(50f, true).toDouble(), 0.001)
    assertEquals(5.0, nextHafalanWeight(5f, true).toDouble(), 0.001)
    assertEquals(55.0, nextHafalanWeight(30f, false).toDouble(), 0.001)
    assertEquals(100.0, nextHafalanWeight(90f, false).toDouble(), 0.001)
    assertEquals(100.0, nextHafalanWeight(100f, false).toDouble(), 0.001)
  }

  @Test
  fun weightedHafalanPick_prefersHigherWeightAndHandlesEmptyPool() {
    val ids = listOf("a", "b")
    val weights = mapOf("a" to 100f, "b" to 5f)
    val rng = Random(42)
    var aCount = 0
    repeat(2000) {
      if (pickWeightedHafalanId(ids, weights, rng) == "a") aCount++
    }
    assertTrue("Expected 'a' to dominate (got $aCount)", aCount > 1800)
    assertTrue(pickWeightedHafalanId(emptyList(), weights, rng) == null)
  }

  @Test
  fun dailyExamSessions_matchJlptDurationsPerLevel() {
    val n5 = dailyExamSessionsFor(JlptLevel.N5)
    assertEquals(3, n5.size)
    assertEquals(90, n5.sumOf { it.durationMinutes })
    assertEquals(listOf(DailyExamSection.VOCAB), n5[0].sections)

    val n2 = dailyExamSessionsFor(JlptLevel.N2)
    assertEquals(2, n2.size)
    assertEquals(listOf(DailyExamSection.VOCAB, DailyExamSection.LANGUAGE_READING), n2[0].sections)
    assertEquals(155, n2.sumOf { it.durationMinutes })

    assertEquals(115, dailyExamSessionsFor(JlptLevel.N4).sumOf { it.durationMinutes })
    assertEquals(140, dailyExamSessionsFor(JlptLevel.N3).sumOf { it.durationMinutes })
    assertEquals(165, dailyExamSessionsFor(JlptLevel.N1).sumOf { it.durationMinutes })
  }
}
