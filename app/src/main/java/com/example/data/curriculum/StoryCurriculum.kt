package com.example.data.curriculum

import com.example.data.model.JlptLevel
import com.example.data.model.RubyToken
import com.example.data.model.StoryItem
import com.example.data.model.StorySentence

object StoryCurriculum {

  private fun k(kanji: String, furigana: String) = RubyToken(text = kanji, furigana = furigana)

  private fun p(plain: String) = RubyToken(text = plain, furigana = null)

  val stories: List<StoryItem> =
    listOf(
      // ======================== JLPT N5 ========================
      MomotaroStoryChapter.momotaroBook,
      StoryItem(
        id = "story_n5_usagi_kame",
        level = JlptLevel.N5,
        titleTokens = listOf(p("うさぎと"), k("亀", "かめ")),
        titleIndonesian = "Kelinci dan Kura-kura",
        summaryIndonesian =
          "Perlombaan lari seru menuju puncak gunung antara Kelinci yang cepat dan Kura-kura yang tekun.",
        moralIndonesian =
          "Jangan sombong! Langkah pelan namun rajin pasti membawa kita sampai tujuan.",
        coverEmoji = "🐢",
        sentences =
          listOf(
            StorySentence(
              tokens =
                listOf(
                  k("森", "もり"), p("の"), k("中", "なか"), p("に"),
                  k("足", "あし"), p("が"),
                  k("速", "はや"), p("いうさぎがいました。"),
                ),
              indonesianMeaning =
                "Di dalam hutan ada seekor kelinci yang kakinya sangat cepat.",
            ),
            StorySentence(
              tokens =
                listOf(
                  p("うさぎと"), k("亀", "かめ"), p("は"),
                  k("山", "やま"), p("の"), k("上", "うえ"), p("まで"),
                  k("走", "はし"), p("ることにしました。"),
                ),
              indonesianMeaning =
                "Kelinci dan kura-kura memutuskan untuk berlomba lari sampai ke atas gunung.",
            ),
            StorySentence(
              tokens =
                listOf(
                  p("「よーい、どん！」で"),
                  p("うさぎは"), k("先", "さき"), p("に"),
                  k("飛", "と"), p("び"), k("出", "だ"), p("しました。"),
                ),
              indonesianMeaning =
                "Saat aba-aba 'Siap, mulai!', kelinci melompat lari duluan ke depan.",
            ),
            StorySentence(
              tokens =
                listOf(
                  p("うさぎは"), k("木", "き"), p("の"), k("下", "した"), p("で"),
                  p("少し"), k("休", "やす"), p("んで、"),
                  k("寝", "ね"), p("てしまいました。"),
                ),
              indonesianMeaning =
                "Kelinci beristirahat sebentar di bawah pohon, lalu malah tertidur pulas.",
            ),
            StorySentence(
              tokens =
                listOf(
                  k("亀", "かめ"), p("は"), k("休", "やす"), p("まないで、"),
                  p("一歩ずつ"), k("前", "まえ"), p("へ"),
                  k("歩", "ある"), p("きました。"),
                ),
              indonesianMeaning =
                "Kura-kura tidak beristirahat dan terus melangkah maju selangkah demi selangkah.",
            ),
            StorySentence(
              tokens =
                listOf(
                  k("最後", "さいご"), p("に"),
                  k("亀", "かめ"), p("が"), k("一番", "いちばん"), p("に"),
                  k("山", "やま"), p("へ"), k("着", "つ"), p("きました！"),
                ),
              indonesianMeaning =
                "Akhirnya kura-kuralah yang tiba paling pertama di puncak gunung!",
            ),
          ),
      ),

    )
}
