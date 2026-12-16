package com.example.data.curriculum

import com.example.data.model.JlptLevel

object ChoukaiN5N3Curriculum {
  val items: List<ChoukaiQuestion> =
    listOf(
      // ================================================================
      // JLPT N5 (4 Long Conversations + 4 Audio Stories)
      // ================================================================
      ChoukaiQuestion(
        id = "ck_n5_c1",
        level = JlptLevel.N5,
        mode = ChoukaiMode.CONVERSATION,
        situationJp = "うちで、男の人と女の人が日曜日の予定について話しています。",
        turns =
          listOf(
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "あしたの日曜日、どこかへ行きますか。"),
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "ええ。あさ、友達と大きい公園へ行きます。"),
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "いいですね。公園で何をしますか。"),
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "いっしょにサッカーをします。それから、ひるごはんを食べます。"),
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "ごごも公園にいますか。"),
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "いいえ。ごごは図書館へ行って、日本語の勉強をします。"),
          ),
        questionJp = "男の人は、あしたのごご何をしますか。",
        options =
          listOf(
            "図書館で勉強します",
            "公園でサッカーをします",
            "友達と映画を見ます",
            "うちでひるごはんを食べます",
          ),
        correctIndex = 0,
        explanationJp = "男の人は「ごごは図書館へ行って、日本語の勉強をします」と言っています。",
      ),
      ChoukaiQuestion(
        id = "ck_n5_c2",
        level = JlptLevel.N5,
        mode = ChoukaiMode.CONVERSATION,
        situationJp = "デパートで、女の人と店の人がかばんについて話しています。",
        turns =
          listOf(
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "すみません、あのかばんを見せてください。"),
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "はい。黒いのと白いのと、どちらがいいですか。"),
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "白いのはきれいですが、よごれやすいですね。黒いのにします。"),
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "かしこまりました。大きいサイズと小さいサイズがあります。"),
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "ノートと本をたくさん入れたいですから、大きいほうをください。"),
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "はい、三千円です。ありがとうございます。"),
          ),
        questionJp = "女の人は、どのかばんを買いましたか。",
        options =
          listOf(
            "黒くて大きいかばん",
            "黒くて小さいかばん",
            "白くて大きいかばん",
            "白くて小さいかばん",
          ),
        correctIndex = 0,
        explanationJp = "女の人は「黒いの」で「大きいほう」を選びました。",
      ),
      ChoukaiQuestion(
        id = "ck_n5_c3",
        level = JlptLevel.N5,
        mode = ChoukaiMode.CONVERSATION,
        situationJp = "学校で、先生と学生がパーティーの時間について話しています。",
        turns =
          listOf(
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "先生、あしたのパーティーは何時からですか。"),
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "えっと、四時からです。でも、じゅんびがありますから、三時半に来てください。"),
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "わかりました。教室は二階ですか。"),
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "いいえ、二階の教室は小さいですから、三階の大きい部屋でします。"),
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "何か持って行きますか。"),
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "飲み物はわたしが買いますから、コップだけお願いします。"),
          ),
        questionJp = "学生は、あした何時にどこへ行きますか。",
        options =
          listOf(
            "三時半に三階の部屋へ行きます",
            "四時に三階の部屋へ行きます",
            "三時半に二階の教室へ行きます",
            "四時に二階の教室へ行きます",
          ),
        correctIndex = 0,
        explanationJp = "先生は「三時半に来てください」「三階の大きい部屋でします」と言っています。",
      ),
      ChoukaiQuestion(
        id = "ck_n5_c4",
        level = JlptLevel.N5,
        mode = ChoukaiMode.CONVERSATION,
        situationJp = "駅の前で、男の人と女の人が電話で話しています。",
        turns =
          listOf(
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "もしもし、今、駅につきました。どこにいますか。"),
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "今、駅の前の花屋にいます。これから本屋の前へ歩きます。"),
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "じゃあ、わたしも本屋の前へ行きますね。"),
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "あ、ちょっと待ってください。さきにパンを買いたいです。"),
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "わかりました。では、パン屋の前で待っています。"),
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "すみません、五分ぐらいで着きます。"),
          ),
        questionJp = "二人は、どこで会いますか。",
        options =
          listOf(
            "パン屋の前",
            "花屋の前",
            "本屋の前",
            "駅の改札の中",
          ),
        correctIndex = 0,
        explanationJp = "男の人は「パン屋の前で待っています」と言い、女の人もそこへ向かいます。",
      ),
      ChoukaiQuestion(
        id = "ck_n5_s1",
        level = JlptLevel.N5,
        mode = ChoukaiMode.STORY,
        situationJp = "女の人が、昨日の休みについて話しています。",
        turns =
          listOf(
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "昨日は休みでしたから、母といっしょに海へ行きました。"),
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "朝は少し雨が降っていましたが、十時ごろとてもいい天気になりました。"),
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "わたしたちは電車で行くつもりでしたが、荷物が多いので車で行きました。"),
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "海で写真をたくさんとって、おいしい魚を食べました。"),
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "夕方六時に帰りました。とても楽しい一日でした。"),
          ),
        questionJp = "女の人は、どうやって海へ行きましたか。",
        options =
          listOf(
            "お母さんと車で行きました",
            "お母さんと電車で行きました",
            "友達とバスで行きました",
            "ひとりで自転車で行きました",
          ),
        correctIndex = 0,
        explanationJp = "「母といっしょに」「荷物が多いので車で行きました」と話しています。",
      ),
      ChoukaiQuestion(
        id = "ck_n5_s2",
        level = JlptLevel.N5,
        mode = ChoukaiMode.STORY,
        situationJp = "男の人が、自分の家族について話しています。",
        turns =
          listOf(
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "わたしの家族は四人です。父と母と姉とわたしです。"),
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "父は毎日会社へ行って、夜七時に帰ります。"),
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "母は小学校の先生です。料理がとても上手です。"),
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "姉は大学生で、今、京都に住んでいます。"),
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "わたしは高校生です。毎日自転車で学校へ通っています。"),
          ),
        questionJp = "男の人の姉は、どこに住んでいますか。",
        options =
          listOf(
            "京都に住んでいます",
            "東京に住んでいます",
            "両親といっしょに住んでいます",
            "会社の近くに住んでいます",
          ),
        correctIndex = 0,
        explanationJp = "「姉は大学生で、今、京都に住んでいます」と話しています。",
      ),
      ChoukaiQuestion(
        id = "ck_n5_s3",
        level = JlptLevel.N5,
        mode = ChoukaiMode.STORY,
        situationJp = "男の人が、飼っている犬について話しています。",
        turns =
          listOf(
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "わたしは白い小さい犬を飼っています。名前はポチです。"),
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "ポチは毎朝六時に起きて、わたしの部屋へ来ます。"),
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "それから、いっしょに三十分ぐらいさんぽをします。"),
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "ポチは肉が大好きですが、魚はあまり食べません。"),
            ChoukaiTurn(ChoukaiSpeakerRole.MAN, "休みの日は、いつもボールで遊んでいます。"),
          ),
        questionJp = "犬は、毎朝何をしますか。",
        options =
          listOf(
            "男の人の部屋へ来て、いっしょにさんぽをします",
            "庭で魚をたくさん食べます",
            "七時までゆっくり寝ています",
            "ひとりで公園へ走って行きます",
          ),
        correctIndex = 0,
        explanationJp = "「毎朝六時に起きて、わたしの部屋へ来ます」「いっしょにさんぽをします」と話しています。",
      ),
      ChoukaiQuestion(
        id = "ck_n5_s4",
        level = JlptLevel.N5,
        mode = ChoukaiMode.STORY,
        situationJp = "女の人が、日本語の勉強について話しています。",
        turns =
          listOf(
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "わたしは去年の四月から日本語を勉強しています。"),
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "最初はひらがなとカタカナが難しかったですが、今はよく読めます。"),
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "毎晩寝る前に、新しい漢字を五つノートに書きます。"),
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "週末には日本のアニメを見て、聞く練習もしています。"),
            ChoukaiTurn(ChoukaiSpeakerRole.WOMAN, "来年の夏、日本へ旅行に行くのが夢です。"),
          ),
        questionJp = "女の人は、毎晩寝る前に何をしていますか。",
        options =
          listOf(
            "漢字を五つノートに書きます",
            "日本のアニメを見ます",
            "ひらがなの本を読みます",
            "日本の友達に電話をかけます",
          ),
        correctIndex = 0,
        explanationJp = "「毎晩寝る前に、新しい漢字を五つノートに書きます」と言っています。",
      ),

    )
}
