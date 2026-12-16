package com.example.data.curriculum

import com.example.data.model.JlptLevel

enum class ExamQuestionFormat {
  KANJI_READING,
  KANJI_WRITING,
  CONTEXT_BLANK,
  PARAPHRASE,
  WORD_USAGE,
  GRAMMAR_BLANK,
  STAR_ORDER,
}

data class CuratedJlptItem(
  val level: JlptLevel,
  val format: ExamQuestionFormat,
  val promptJp: String,
  val options: List<String>, // index 0 is ALWAYS the correct answer
  val explanationJp: String,
)

object JapaneseExamAuthenticN5N3 {
  val items: List<CuratedJlptItem> =
    listOf(
      // ================================================================
      // JLPT N5 (25 curated questions across 6 formats)
      // ================================================================
      // --- N5 漢字読み (6) ---
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.KANJI_READING,
        "わたしと [[友達]]は 公園へ 行きました。",
        listOf("ともだち", "ともたち", "ゆうだち", "ともだつ"),
        "「友達」は「ともだち」と読みます。",
      ),
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.KANJI_READING,
        "まいにち 七時に [[学校]]へ 行きます。",
        listOf("がっこう", "がくこう", "かっこう", "がこ"),
        "「学校」は「がっこう」と読みます。",
      ),
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.KANJI_READING,
        "あした [[電車]]で 東京へ 行きます。",
        listOf("でんしゃ", "てんしゃ", "でんじゃ", "でんさ"),
        "「電車」は「でんしゃ」と読みます。",
      ),
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.KANJI_READING,
        "きのう [[白い]] くつを 買いました。",
        listOf("しろい", "くろい", "あかい", "あおい"),
        "「白い」は「しろい」と読みます。",
      ),
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.KANJI_READING,
        "つくえの うえに [[時計]]が あります。",
        listOf("とけい", "じけい", "とぎ", "とき"),
        "「時計」は「とけい」と読みます。",
      ),
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.KANJI_READING,
        "あの ひとは わたしの [[先生]]です。",
        listOf("せんせい", "せんせ", "さきせい", "ぜんせい"),
        "「先生」は「せんせい」と読みます。",
      ),

      // --- N5 表記 (5) ---
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.KANJI_WRITING,
        "あした [[ともだち]]と えいがを 見ます。",
        listOf("友達", "友立", "共達", "友遠"),
        "「ともだち」の漢字は「友達」です。",
      ),
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.KANJI_WRITING,
        "ちちは [[しんぶん]]を 読んでいます。",
        listOf("新聞", "新文", "親聞", "伸聞"),
        "「しんぶん」の漢字は「新聞」です。",
      ),
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.KANJI_WRITING,
        "ノートに [[なまえ]]を 書きました。",
        listOf("名前", "名後", "明前", "名中"),
        "「なまえ」の漢字は「名前」です。",
      ),
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.KANJI_WRITING,
        "きのう スーパーで [[かいもの]]を しました。",
        listOf("買い物", "売物", "貝物", "会物"),
        "「かいもの」の漢字は「買い物」です。",
      ),
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.KANJI_WRITING,
        "きょうは [[てんき]]が とても いいですね。",
        listOf("天気", "天木", "電気", "大気"),
        "「てんき」の漢字は「天気」です。",
      ),

      // --- N5 文脈規定 (4) ---
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.CONTEXT_BLANK,
        "あついので、まどを（　　）ください。",
        listOf("あけて", "しめて", "けして", "おきて"),
        "暑いときに窓を開くので「あけて」が自然です。",
      ),
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.CONTEXT_BLANK,
        "まいあさ ７時に うちを（　　）。",
        listOf("出ます", "入ります", "おきます", "ねます"),
        "家から出発するときは「うちを出ます」と言います。",
      ),
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.CONTEXT_BLANK,
        "おなかが すいたので、（　　）を 食べましょう。",
        listOf("ごはん", "みず", "でんわ", "かさ"),
        "食べるものとして「ごはん」が入ります。",
      ),
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.CONTEXT_BLANK,
        "へやが くらいですから、でんきを（　　）ください。",
        listOf("つけて", "けして", "ぬいで", "とって"),
        "暗い部屋を明るくするには「でんきをつけて」を使います。",
      ),

      // --- N5 言い換え類義 (3) ---
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.PARAPHRASE,
        "きょうの テストは [[かんたん]]でした。",
        listOf("やさしかった", "むずかしかった", "おもかった", "ながかった"),
        "「かんたん」は「やさしい（易しい）」と同じ意味です。",
      ),
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.PARAPHRASE,
        "わたしは [[まいにち]] 日本語を 勉強します。",
        listOf("いつも", "きのう", "ときどき", "らいしゅう"),
        "「まいにち」に最も近いのは「いつも」です。",
      ),
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.PARAPHRASE,
        "わたしの うちは えきから [[ちかい]]です。",
        listOf("とおくない", "ひろくない", "たかくない", "ふるくない"),
        "「ちかい」は「とおくない（遠くない）」と同じ意味です。",
      ),

      // --- N5 用法 (3) ---
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.WORD_USAGE,
        "じょうず",
        listOf(
          "あねは ピアノが とても じょうずです。",
          "この りんごは じょうずで おいしいです。",
          "きのう じょうずな 本を 買いました。",
          "７時に じょうずに 起きました。",
        ),
        "「じょうず」は人の技術や能力がすぐれている様子に使います。",
      ),
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.WORD_USAGE,
        "ゆっくり",
        listOf(
          "つかれたので、きょうは いえで ゆっくり 休みます。",
          "この くるまは とても ゆっくりです。",
          "テストの 時間が ゆっくり ありません。",
          "ゆっくりな コーヒーを ください。",
        ),
        "「ゆっくり」は時間をかけて休む・話す・歩く動作を修飾する副詞です。",
      ),
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.WORD_USAGE,
        "かりる",
        listOf(
          "としょかんで 日本語の 本を かりました。",
          "ともだちに おかねを かりて あげました。",
          "えきで あたらしい くつを かりました。",
          "きょうしつで テストを かりました。",
        ),
        "「かりる」は図書館や人から一時的にものを借りる動作に使います。",
      ),

      // --- N5 ★並び替え (4) ---
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.STAR_ORDER,
        "テーブルの 上に ＿＿＿　＿＿＿　★　＿＿＿。",
        listOf("おいて", "りんごが", "みっつ", "あります"),
        "正しい文は「テーブルの 上に りんごが みっつ おいて あります。」です。",
      ),
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.STAR_ORDER,
        "きょうは ＿＿＿　＿＿＿　★　＿＿＿。",
        listOf("とても", "てんきが", "よくて", "あたたかいです"),
        "正しい文は「きょうは てんきが よくて とても あたたかいです。」です。",
      ),
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.STAR_ORDER,
        "わたしは ＿＿＿　＿＿＿　★　＿＿＿。",
        listOf("いくのが", "うみへ", "なつに", "すきです"),
        "正しい文は「わたしは なつに うみへ いくのが すきです。」です。",
      ),
      CuratedJlptItem(
        JlptLevel.N5,
        ExamQuestionFormat.STAR_ORDER,
        "これは ＿＿＿　＿＿＿　★　＿＿＿。",
        listOf("かった", "きのう", "デパートで", "とけいです"),
        "正しい文は「これは きのう デパートで かった とけいです。」です。",
      ),
    )
}
