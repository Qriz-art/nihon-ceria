package com.example.data.curriculum

import com.example.data.model.JlptLevel

data class CuratedExamGrammarItem(
  val level: JlptLevel,
  val promptJp: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanationJp: String,
)

object JapaneseExamGrammarN5N3 {
  val items: List<CuratedExamGrammarItem> =
    listOf(
      // ==================== N5 (15) ====================
      CuratedExamGrammarItem(
        JlptLevel.N5,
        "きのう 図書館（　　）本を 読みました。",
        listOf("で", "に", "へ", "を"),
        0,
        "動作をする場所には助詞「で」を使います。",
      ),
      CuratedExamGrammarItem(
        JlptLevel.N5,
        "まいにち ７時（　　）おきます。",
        listOf("に", "で", "を", "から"),
        0,
        "具体的な時刻のうしろには「に」をつけます。",
      ),
      CuratedExamGrammarItem(
        JlptLevel.N5,
        "バス（　　）学校へ 行きます。",
        listOf("で", "に", "を", "が"),
        0,
        "交通手段を表すときは「で」を使います。",
      ),
      CuratedExamGrammarItem(
        JlptLevel.N5,
        "テーブルの 上に りんご（　　）あります。",
        listOf("が", "を", "で", "へ"),
        0,
        "ものの存在を表す「あります」の前は「が」を使います。",
      ),
      CuratedExamGrammarItem(
        JlptLevel.N5,
        "あした ともだち（　　）映画を 見ます。",
        listOf("と", "に", "を", "で"),
        0,
        "いっしょに行動する相手には「と」を使います。",
      ),
      CuratedExamGrammarItem(
        JlptLevel.N5,
        "この りんごは とても（　　）です。",
        listOf("おいしい", "おいしく", "おいしくて", "おいしかったに"),
        0,
        "い形容詞＋「です」のときは辞書形のまま「おいしいです」にします。",
      ),
      CuratedExamGrammarItem(
        JlptLevel.N5,
        "いま、あめが（　　）います。",
        listOf("ふって", "ふり", "ふった", "ふる"),
        0,
        "進行中の状態は動詞のて形＋「います」で表します。",
      ),
      CuratedExamGrammarItem(
        JlptLevel.N5,
        "日曜日に どこ（　　）行きませんでした。",
        listOf("へも", "へ", "を", "が"),
        0,
        "全面否定「どこ〜ません」には「どこへも」を使います。",
      ),
      CuratedExamGrammarItem(
        JlptLevel.N5,
        "わたしは 日本語が すこし（　　）。",
        listOf("わかります", "しります", "できますか", "みます"),
        0,
        "能力や理解を表すときは「〜が わかります」を使います。",
      ),
      CuratedExamGrammarItem(
        JlptLevel.N5,
        "すみません、もう いちど（　　）ください。",
        listOf("いって", "いう", "いった", "いい"),
        0,
        "丁寧な依頼は動詞のて形＋「ください」を使います。",
      ),
      CuratedExamGrammarItem(
        JlptLevel.N5,
        "わたしの かばんは あの（　　）かばんです。",
        listOf("あおい", "あおく", "あおの", "あおだ"),
        0,
        "い形容詞が名詞を修飾するときは「あおい かばん」になります。",
      ),
      CuratedExamGrammarItem(
        JlptLevel.N5,
        "きのうの よる、テレビを（　　）ねました。",
        listOf("見てから", "見るから", "見たで", "見ながらに"),
        0,
        "動作の順番を表すときは「て形＋から」を使います。",
      ),
      CuratedExamGrammarItem(
        JlptLevel.N5,
        "この 部屋は（　　）静かです。",
        listOf("きれいで", "きれいな", "きれいくて", "きれいだ"),
        0,
        "な形容詞を並べるときは語幹＋「で」でつなぎます。",
      ),
      CuratedExamGrammarItem(
        JlptLevel.N5,
        "ノートに えんぴつ（　　）名前を 書きます。",
        listOf("で", "を", "に", "へ"),
        0,
        "道具や材料を表すときは助詞「で」を使います。",
      ),
      CuratedExamGrammarItem(
        JlptLevel.N5,
        "あした 一緒に 公園へ（　　）。",
        listOf("行きませんか", "行きますか", "行ったか", "行ってか"),
        0,
        "相手を誘う丁寧な表現は「〜ませんか」です。",
      ),
    )
}
