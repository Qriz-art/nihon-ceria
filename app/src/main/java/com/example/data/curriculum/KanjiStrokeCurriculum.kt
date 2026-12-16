package com.example.data.curriculum

object KanjiStrokeCurriculum {
  private val allStrokes: Map<String, List<String>> by lazy { KanjiStrokesN5.strokes }

  fun getStrokes(kanji: String): List<String> = allStrokes[kanji].orEmpty()
}
