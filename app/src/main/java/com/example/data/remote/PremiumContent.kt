package com.example.data.remote

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = false)
data class PremiumMeta(
  val version: Int = 0,
  val updatedAt: String? = null,
)

@JsonClass(generateAdapter = false)
data class PremiumContentPayload(
  val version: Int = 0,
  val updatedAt: String? = null,
  val vocab: List<RemoteVocab> = emptyList(),
  val kanji: List<RemoteKanji> = emptyList(),
  val particles: List<RemoteParticle> = emptyList(),
  val stories: List<RemoteStory> = emptyList(),
  val choukai: List<RemoteChoukai> = emptyList(),
  val exam: List<RemoteExamItem> = emptyList(),
  val dailyExam: List<RemoteDailyExamItem> = emptyList(),
)

@JsonClass(generateAdapter = false)
data class RemoteVocab(
  val id: String = "",
  val word: String = "",
  val reading: String = "",
  val romaji: String = "",
  val meaningId: String = "",
  val level: String = "",
  val category: String = "",
  val exampleSentence: String = "",
  val exampleMeaningId: String = "",
  val sortOrder: Int = 0,
)

@JsonClass(generateAdapter = false)
data class RemoteKanji(
  val id: String = "",
  val kanji: String = "",
  val level: String = "",
  val meaningId: String = "",
  val onyomi: String = "",
  val kunyomi: String = "",
  val strokeCount: Int = 0,
  val exampleWord: String = "",
  val exampleReading: String = "",
  val exampleMeaningId: String = "",
  val kidsTip: String = "",
  val strokePaths: List<String> = emptyList(),
  val sortOrder: Int = 0,
)

@JsonClass(generateAdapter = false)
data class RemoteParticle(
  val id: String = "",
  val particle: String = "",
  val romaji: String = "",
  val meaningId: String = "",
  val usageNoteId: String = "",
  val level: String = "",
  val blankSentenceJp: String = "",
  val fullSentenceJp: String = "",
  val sentenceMeaningId: String = "",
  val sortOrder: Int = 0,
)

@JsonClass(generateAdapter = false)
data class RemoteRubyToken(
  val text: String = "",
  val furigana: String? = null,
  val romaji: String? = null,
  val meaningId: String? = null,
)

@JsonClass(generateAdapter = false)
data class RemoteStorySentence(
  val tokens: List<RemoteRubyToken> = emptyList(),
  val indonesianMeaning: String = "",
  val romaji: String? = null,
)

@JsonClass(generateAdapter = false)
data class RemoteStoryChapter(
  val chapterLabelJp: String? = null,
  val chapterLabelId: String? = null,
  val subtitleTokens: List<RemoteRubyToken>? = null,
  val subtitleRomaji: String? = null,
  val subtitleIndonesian: String? = null,
  val sentences: List<RemoteStorySentence> = emptyList(),
)

@JsonClass(generateAdapter = false)
data class RemoteStory(
  val id: String = "",
  val level: String = "",
  val titleTokens: List<RemoteRubyToken> = emptyList(),
  val titleIndonesian: String = "",
  val summaryIndonesian: String = "",
  val moralIndonesian: String = "",
  val coverEmoji: String = "",
  val chapters: List<RemoteStoryChapter> = emptyList(),
  val sortOrder: Int = 0,
)

@JsonClass(generateAdapter = false)
data class RemoteChoukaiTurn(
  val speaker: String = "NARRATOR",
  val textJp: String = "",
)

@JsonClass(generateAdapter = false)
data class RemoteChoukai(
  val id: String = "",
  val level: String = "",
  val mode: String = "CONVERSATION",
  val situationJp: String = "",
  val turns: List<RemoteChoukaiTurn> = emptyList(),
  val questionJp: String = "",
  val options: List<String> = emptyList(),
  val correctIndex: Int = 0,
  val explanationJp: String = "",
  val sortOrder: Int = 0,
)

@JsonClass(generateAdapter = false)
data class RemoteExamItem(
  val id: String = "",
  val kind: String = "",
  val level: String = "",
  val format: String = "",
  val promptJp: String = "",
  val options: List<String> = emptyList(),
  val correctIndex: Int = 0,
  val explanationJp: String = "",
  val sortOrder: Int = 0,
)

@JsonClass(generateAdapter = false)
data class RemoteDailyExamItem(
  val id: String = "",
  val level: String = "",
  val section: String = "VOCAB",
  val kategori: String = "",
  val instructionJp: String = "",
  val passageJp: String = "",
  val promptJp: String = "",
  val options: List<String> = emptyList(),
  val correctIndex: Int = 0,
  val explanationJp: String = "",
  val situationJp: String = "",
  val turns: List<RemoteChoukaiTurn> = emptyList(),
  val sortOrder: Int = 0,
)
