package com.example.data.model

import com.example.data.curriculum.ChoukaiTurn

enum class DailyExamSection(val labelId: String) {
  VOCAB("Kosakata"),
  LANGUAGE_READING("Tata Bahasa & Membaca"),
  LISTENING("Mendengarkan"),
}

data class DailyExamItem(
  val id: String,
  val level: JlptLevel,
  val section: DailyExamSection,
  val instructionJp: String,
  val passageJp: String,
  val promptJp: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanationJp: String,
  val situationJp: String,
  val turns: List<ChoukaiTurn>,
)
