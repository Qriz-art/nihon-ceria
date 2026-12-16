package com.example.data.model

enum class KanaType(val label: String) {
  HIRAGANA("Hiragana"),
  KATAKANA("Katakana"),
}

enum class KanaGroup(val label: String) {
  GOJUON("Dasar (46)"),
  DAKUON("Tenten & Maru"),
  YOON("Bunyi Gabung"),
}

data class KanaItem(
  val id: String,
  val character: String,
  val romaji: String,
  val rowLabel: String,
  val type: KanaType,
  val group: KanaGroup,
  val mnemonic: String,
  val exampleWord: String,
  val exampleReading: String,
  val exampleMeaning: String,
)

enum class JlptLevel(val label: String, val subtitle: String, val badgeText: String) {
  N5("JLPT N5", "Pemula Dasar", "N5"),
  N4("JLPT N4", "Menengah Awal", "N4"),
  N3("JLPT N3", "Menengah", "N3"),
  N2("JLPT N2", "Menengah Atas", "N2"),
  N1("JLPT N1", "Mahir", "N1"),
}

data class KanjiItem(
  val id: String,
  val kanji: String,
  val level: JlptLevel,
  val meaningId: String,
  val onyomi: String,
  val kunyomi: String,
  val strokeCount: Int,
  val exampleWord: String,
  val exampleReading: String,
  val exampleMeaningId: String,
  val kidsTip: String,
  val strokePaths: List<String> = emptyList(),
)

data class VocabItem(
  val id: String,
  val word: String,
  val reading: String,
  val romaji: String,
  val meaningId: String,
  val level: JlptLevel,
  val category: String,
  val exampleSentence: String,
  val exampleMeaningId: String,
)

data class ParticleItem(
  val id: String,
  val particle: String,
  val romaji: String,
  val meaningId: String,
  val usageNoteId: String,
  val level: JlptLevel,
  val blankSentenceJp: String,
  val fullSentenceJp: String,
  val sentenceMeaningId: String,
)

enum class FlashcardDeckType(val label: String) {
  ALL("Semua"),
  KANJI("Kanji"),
  VOCAB("Kosakata"),
  HIRAGANA("Hiragana"),
  KATAKANA("Katakana"),
}

enum class LevelFilter(val label: String) {
  ALL("Semua"),
  KANA("Kana"),
  N5("N5"),
  N4("N4"),
  N3("N3"),
  N2("N2"),
  N1("N1"),
}

data class FlashcardItem(
  val id: String,
  val frontTitle: String,
  val frontSub: String?,
  val badge: String,
  val sourceLabel: String,
  val reading: String,
  val romaji: String,
  val meaning: String,
  val detailLabel: String,
  val example: String,
  val speakText: String,
  val accentKey: String,
)

data class RubyToken(
  val text: String,
  val furigana: String? = null,
  val romaji: String? = null,
  val meaningId: String? = null,
)

data class StorySentence(
  val tokens: List<RubyToken>,
  val indonesianMeaning: String,
  val romaji: String? = null,
) {
  val plainJapanese: String
    get() = tokens.joinToString(separator = "") { it.text }
}

data class StoryChapter(
  val chapterLabelJp: String? = null,
  val chapterLabelId: String? = null,
  val subtitleTokens: List<RubyToken>? = null,
  val subtitleRomaji: String? = null,
  val subtitleIndonesian: String? = null,
  val sentences: List<StorySentence>,
)

data class StoryItem(
  val id: String,
  val level: JlptLevel,
  val titleTokens: List<RubyToken>,
  val titleIndonesian: String,
  val summaryIndonesian: String,
  val moralIndonesian: String,
  val coverEmoji: String,
  val sentences: List<StorySentence> = emptyList(),
  val chapterLabelJp: String? = null,
  val chapterLabelId: String? = null,
  val chapters: List<StoryChapter> = emptyList(),
) {
  val plainTitleJapanese: String
    get() = titleTokens.joinToString(separator = "") { it.text }

  val resolvedChapters: List<StoryChapter>
    get() =
      chapters.ifEmpty {
        listOf(
          StoryChapter(
            chapterLabelJp = chapterLabelJp,
            chapterLabelId = chapterLabelId,
            sentences = sentences,
          )
        )
      }
}
