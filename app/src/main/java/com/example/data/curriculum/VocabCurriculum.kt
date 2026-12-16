package com.example.data.curriculum

import com.example.data.model.JlptLevel
import com.example.data.model.VocabItem

object VocabCurriculum {
  val items: List<VocabItem> =
    listOf(
      // ======================== JLPT N5 ========================
      // Salam & Sapaan
      v5("おはようございます", "おはようございます", "ohayou gozaimasu", "Selamat pagi", "Salam", "先生、おはようございます！", "Selamat pagi, Bu/Pak Guru!"),
      v5("こんにちは", "こんにちは", "konnichiwa", "Selamat siang / Halo", "Salam", "ともだち、こんにちは！", "Halo, teman!"),
      v5("こんばんは", "こんばんは", "konbanwa", "Selamat malam", "Salam", "みなさん、こんばんは。", "Selamat malam semuanya."),
      v5("おやすみなさい", "おやすみなさい", "oyasuminasai", "Selamat tidur", "Salam", "おかあさん、おやすみなさい。", "Selamat tidur, Ibu."),
      v5("ありがとうございます", "ありがとうございます", "arigatou gozaimasu", "Terima kasih banyak", "Salam", "プレゼント、ありがとうございます！", "Terima kasih banyak atas hadiahnya!"),
      v5("すみません", "すみません", "sumimasen", "Permisi / Maaf", "Salam", "すみません、これはなんですか？", "Permisi, ini apa ya?"),
      v5("さようなら", "さようなら", "sayounara", "Selamat tinggal", "Salam", "またあした、さようなら！", "Sampai besok, dadah!"),
      // Keluarga & Orang
      v5("家族", "かぞく", "kazoku", "Keluarga", "Keluarga", "わたしの家族は五人です。", "Keluarga saya ada lima orang."),
      v5("お父さん", "おとうさん", "otousan", "Ayah", "Keluarga", "お父さんはやさしいです。", "Ayah sangat baik hati."),
      v5("お母さん", "おかあさん", "okaasan", "Ibu", "Keluarga", "お母さんのりょうりはおいしいです。", "Masakan Ibu sangat lezat."),
      v5("友達", "ともだち", "tomodachi", "Teman", "Keluarga", "学校で友達とあそびます。", "Bermain bersama teman di sekolah."),
      v5("先生", "せんせい", "sensei", "Guru", "Keluarga", "先生にききました。", "Saya bertanya kepada guru."),
      v5("子ども", "こども", "kodomo", "Anak-anak", "Keluarga", "子どもが公園で走っています。", "Anak-anak berlari di taman."),
      // Sekolah & Benda
      v5("学校", "がっこう", "gakkou", "Sekolah", "Sekolah", "毎日、学校へ行きます。", "Setiap hari pergi ke sekolah."),
      v5("本", "ほん", "hon", "Buku", "Sekolah", "おもしろい本を読みます。", "Membaca buku yang seru."),
      v5("鉛筆", "えんぴつ", "enpitsu", "Pensil", "Sekolah", "鉛筆で名前を書きます。", "Menulis nama dengan pensil."),
      v5("鞄", "かばん", "kaban", "Tas", "Sekolah", "赤い鞄を持っています。", "Membawa tas warna merah."),
      v5("時計", "とけい", "tokei", "Jam", "Sekolah", "時計を見てください。", "Tolong lihat jamnya."),
      v5("机", "つくえ", "tsukue", "Meja tulis", "Sekolah", "机の上に本があります。", "Ada buku di atas meja."),
      v5("椅子", "いす", "isu", "Kursi", "Sekolah", "椅子にすわります。", "Duduk di kursi."),
      // Hewan & Alam
      v5("猫", "ねこ", "neko", "Kucing", "Hewan & Alam", "白い猫がとてもかわいいです。", "Kucing putih itu sangat lucu."),
      v5("犬", "いぬ", "inu", "Anjing", "Hewan & Alam", "犬といっしょに散歩します。", "Jalan-jalan bersama anjing."),
      v5("魚", "さかな", "sakana", "Ikan", "Hewan & Alam", "青い魚がおよいでいます。", "Ikan biru sedang berenang."),
      v5("鳥", "とり", "tori", "Burung", "Hewan & Alam", "空に鳥がとんでいます。", "Burung terbang di langit."),
      v5("山", "やま", "yama", "Gunung", "Hewan & Alam", "大きい山が見えます。", "Terlihat gunung yang besar."),
      v5("川", "かわ", "kawa", "Sungai", "Hewan & Alam", "きれいな川です。", "Sungai yang jernih."),
      v5("花", "はな", "hana", "Bunga", "Hewan & Alam", "きれいな花がさきました。", "Bunga cantik telah mekar."),
      v5("雨", "あめ", "ame", "Hujan", "Hewan & Alam", "今日は雨がふっています。", "Hari ini sedang turun hujan."),
      // Makanan & Minuman
      v5("ご飯", "ごはん", "gohan", "Nasi / Makan", "Makanan", "朝ご飯を食べました。", "Sudah makan sarapan."),
      v5("水", "みず", "mizu", "Air putih", "Makanan", "つめたい水を飲みます。", "Minum air dingin."),
      v5("お茶", "おちゃ", "ocha", "Teh", "Makanan", "あたたかいお茶をどうぞ。", "Silakan teh hangatnya."),
      v5("パン", "ぱん", "pan", "Roti", "Makanan", "いちごジャムのパンが好きです。", "Suka roti selai stroberi."),
      v5("りんご", "りんご", "ringo", "Apel", "Makanan", "りんごを三つ買いました。", "Membeli tiga buah apel."),
      v5("卵", "たまご", "tamago", "Telur", "Makanan", "卵焼きがおいしいです。", "Telur dadar gulung rasanya enak."),
      // Kata Kerja & Sifat N5
      v5("食べる", "たべる", "taberu", "Makan", "Kata Kerja", "いっしょに食べましょう！", "Ayo makan bersama!"),
      v5("飲む", "のむ", "nomu", "Minum", "Kata Kerja", "牛乳を飲みます。", "Minum susu."),
      v5("見る", "みる", "miru", "Melihat", "Kata Kerja", "星を見ます。", "Melihat bintang."),
      v5("聞く", "きく", "kiku", "Mendengar / Bertanya", "Kata Kerja", "音楽を聞きます。", "Mendengarkan musik."),
      v5("読む", "よむ", "yomu", "Membaca", "Kata Kerja", "マンガを読みます。", "Membaca komik."),
      v5("書く", "かく", "kaku", "Menulis / Menggambar", "Kata Kerja", "ひらがなを書きます。", "Menulis hiragana."),
      v5("大きい", "おおきい", "ookii", "Besar", "Kata Sifat", "象はとても大きいです。", "Gajah sangat besar."),
      v5("小さい", "ちいさい", "chiisai", "Kecil", "Kata Sifat", "小さいアリが歩いています。", "Semut kecil sedang berjalan."),
      v5("おいしい", "おいしい", "oishii", "Enak / Lezat", "Kata Sifat", "このケーキはおいしい！", "Kue ini enak sekali!"),
      v5("元気", "げんき", "genki", "Sehat / Semangat", "Kata Sifat", "今日も元気いっぱいです！", "Hari ini juga penuh semangat!"),

    )

  private fun v5(
    word: String,
    reading: String,
    romaji: String,
    meaning: String,
    category: String,
    ex: String,
    exMean: String,
  ) =
    VocabItem(
      id = "vocab_n5_${romaji.replace(" ", "_")}",
      word = word,
      reading = reading,
      romaji = romaji,
      meaningId = meaning,
      level = JlptLevel.N5,
      category = category,
      exampleSentence = ex,
      exampleMeaningId = exMean,
    )
}
