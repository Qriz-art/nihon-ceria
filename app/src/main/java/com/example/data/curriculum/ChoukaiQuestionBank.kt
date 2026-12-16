package com.example.data.curriculum

import com.example.data.model.JlptLevel

enum class ChoukaiMode(val labelJp: String, val subtitleJp: String) {
  ALL("総合", "長い会話・お話"),
  CONVERSATION("会話", "長い会話のみ"),
  STORY("お話", "物語・説明のみ"),
}

enum class ChoukaiSpeakerRole(val labelJp: String, val pitch: Float) {
  NARRATOR("ナレーション", 1.0f),
  WOMAN("女", 1.10f),
  MAN("男", 0.90f),
}

data class ChoukaiTurn(
  val speaker: ChoukaiSpeakerRole,
  val textJp: String,
)

data class ChoukaiQuestion(
  val id: String,
  val level: JlptLevel,
  val mode: ChoukaiMode,
  val situationJp: String,
  val turns: List<ChoukaiTurn>,
  val questionJp: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanationJp: String,
)

object ChoukaiQuestionBank {
  const val CHOUKAI_TIMER_SECONDS = 10 * 60

  fun buildSession(
    level: JlptLevel,
    mode: ChoukaiMode,
    questions: List<ChoukaiQuestion>,
  ): List<ChoukaiQuestion> {
    val allForLevel = questions.filter { it.level == level }
    val filtered =
      when (mode) {
        ChoukaiMode.ALL -> allForLevel
        ChoukaiMode.CONVERSATION -> allForLevel.filter { it.mode == ChoukaiMode.CONVERSATION }
        ChoukaiMode.STORY -> allForLevel.filter { it.mode == ChoukaiMode.STORY }
      }
    return filtered.shuffled().map { q ->
      val correctText = q.options[q.correctIndex]
      val shuffledOptions = q.options.shuffled()
      q.copy(
        options = shuffledOptions,
        correctIndex = shuffledOptions.indexOf(correctText),
      )
    }
  }
}
