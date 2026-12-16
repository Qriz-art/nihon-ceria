package com.example.data.curriculum

import com.example.data.model.KanaGroup
import com.example.data.model.KanaItem
import com.example.data.model.KanaType

object KatakanaCurriculum {
  val items: List<KanaItem> =
    listOf(
      // Baris A
      k("ア", "a", "Baris A", "Seperti kapak tajam yang siap membelah kayu.", "アイス", "aisu", "Es krim"),
      k("イ", "i", "Baris A", "Seperti papan tulis berdiri yang miring sedikit.", "インク", "inku", "Tinta"),
      k("ウ", "u", "Baris A", "Seperti kotak atap terbuka menghadap bawah.", "ウサギ", "usagi", "Kelinci"),
      k("エ", "e", "Baris A", "Seperti lift atau huruf I kapital yang lebar!", "エレベーター", "erebeetaa", "Lift"),
      k("オ", "o", "Baris A", "Seperti robot menari dengan satu tangan terangkat!", "オレンジ", "orenji", "Jeruk"),
      // Baris KA
      k("カ", "ka", "Baris Ka", "Sama seperti hiragana か tapi lebih tajam tanpa titik!", "カメラ", "kamera", "Kamera"),
      k("キ", "ki", "Baris Ka", "Seperti kunci (key) bergerigi dua!", "キリン", "kirin", "Jerapah"),
      k("ク", "ku", "Baris Ka", "Seperti ekor burung layang-layang.", "クッキー", "kukkii", "Kue kering"),
      k("ケ", "ke", "Baris Ka", "Seperti huruf K yang miring ke kiri.", "ケーキ", "keeki", "Kue tart"),
      k("コ", "ko", "Baris Ka", "Seperti sudut kotak (corner) yang rapi!", "コップ", "koppu", "Gelas"),
      // Baris SA
      k("サ", "sa", "Baris Sa", "Seperti dua tiang jemuran yang sejajar.", "サッカー", "sakkaa", "Sepak bola"),
      k("シ", "shi", "Baris Sa", "Wajah tersenyum melihat ke atas! (Mata mendatar)", "シャツ", "shatsu", "Kemeja"),
      k("ス", "su", "Baris Sa", "Seperti orang meluncur di perosotan taman bermain!", "スイカ", "suika", "Semangka"),
      k("セ", "se", "Baris Sa", "Mirip hiragana せ dengan sudut tegas.", "セーター", "seetaa", "Sweter"),
      k("ソ", "so", "Baris Sa", "Satu titik dan satu garis meluncur ke bawah!", "ソファ", "sofa", "Sofa"),
      // Baris TA
      k("タ", "ta", "Baris Ta", "Seperti bintang jatuh dengan ekor pendek.", "タオル", "taoru", "Handuk"),
      k("チ", "chi", "Baris Ta", "Seperti pemandu sorak mengangkat tangan!", "チーズ", "chiizu", "Keju"),
      k("ツ", "tsu", "Baris Ta", "Wajah tersenyum melihat ke bawah! (Titik berdiri)", "ツアー", "tsuaa", "Wisata"),
      k("テ", "te", "Baris Ta", "Seperti tiang telepon di pinggir jalan.", "テレビ", "terebi", "Televisi"),
      k("ト", "to", "Baris Ta", "Seperti tiang lampu dengan satu ranting kecil.", "トマト", "tomato", "Tomat"),
      // Baris NA
      k("ナ", "na", "Baris Na", "Seperti tanda tambah (+) yang kakinya melengkung.", "ナイフ", "naifu", "Pisau"),
      k("ニ", "ni", "Baris Na", "Dua garis sejajar seperti angka dua (ni)!", "ニュース", "nyuusu", "Berita"),
      k("ヌ", "nu", "Baris Na", "Seperti angka 7 yang disilang garis kecil.", "ヌードル", "nuudoru", "Mi"),
      k("ネ", "ne", "Baris Na", "Seperti pohon natal dengan tiga cabang.", "ネクタイ", "nekutai", "Dasi"),
      k("ノ", "no", "Baris Na", "Satu garis miring seperti pedang mainan!", "ノート", "nooto", "Buku catatan"),
      // Baris HA
      k("ハ", "ha", "Baris Ha", "Seperti atap tenda kemah yang terbuka lebar!", "ハンバーガー", "hanbaagaa", "Burger"),
      k("ヒ", "hi", "Baris Ha", "Seperti huruf L dengan garis melintang.", "ヒーロー", "hiiroo", "Pahlawan"),
      k("フ", "fu", "Baris Ha", "Seperti sudut bendera yang tertiup angin.", "フルーツ", "furuutsu", "Buah-buahan"),
      k("ヘ", "he", "Baris Ha", "Kembar persis dengan hiragana へ!", "ヘリコプター", "herikoputaa", "Helikopter"),
      k("ホ", "ho", "Baris Ha", "Seperti salib dengan dua kaki kecil di bawah.", "ホテル", "hoteru", "Hotel"),
      // Baris MA
      k("マ", "ma", "Baris Ma", "Seperti angka 7 yang diberi kaki segitiga.", "ママ", "mama", "Mama"),
      k("ミ", "mi", "Baris Ma", "Tiga garis sejajar seperti kumis kucing!", "ミルク", "miruku", "Susu"),
      k("ム", "mu", "Baris Ma", "Seperti hidung sapi yang sedang tersenyum.", "ムード", "muudo", "Suasana"),
      k("メ", "me", "Baris Ma", "Seperti tanda silang (X) di peta harta karun!", "メロン", "meron", "Melon"),
      k("モ", "mo", "Baris Ma", "Mirip hiragana も dengan sudut kotak.", "モノレール", "monoreeru", "Monorel"),
      // Baris YA
      k("ヤ", "ya", "Baris Ya", "Mirip hiragana や tapi tanpa titik!", "ヤギ", "yagi", "Kambing"),
      k("ユ", "yu", "Baris Ya", "Seperti kapal selam dengan periskop.", "ユニフォーム", "yunifoomu", "Seragam"),
      k("ヨ", "yo", "Baris Ya", "Seperti huruf E terbalik!", "ヨーグルト", "yooguruto", "Yogurt"),
      // Baris RA
      k("ラ", "ra", "Baris Ra", "Seperti kursi goyang dengan atap kecil.", "ライオン", "raion", "Singa"),
      k("リ", "ri", "Baris Ra", "Kembar mirip dengan hiragana り!", "リボン", "ribon", "Pita"),
      k("ル", "ru", "Baris Ra", "Dua kaki yang siap berlari!", "ルール", "ruuru", "Aturan"),
      k("レ", "re", "Baris Ra", "Seperti tanda centang (✓) besar!", "レモン", "remon", "Lemon"),
      k("ロ", "ro", "Baris Ra", "Kotak persegi sempurna seperti jendela!", "ロボット", "robotto", "Robot"),
      // Baris WA & N
      k("ワ", "wa", "Baris Wa", "Seperti gelas anggur kosong.", "ワイン", "wain", "Anggur"),
      k("ヲ", "wo", "Baris Wa", "Seperti huruf F terbalik dengan garis tengah.", "ヲ", "wo", "Partikel objek"),
      k("ン", "n", "Baris Wa", "Satu titik di atas dan garis naik ke kanan atas!", "パン", "pan", "Roti"),
      // Dakuon & Handakuon
      d("ガ", "ga", "Baris Ga", "カ (ka) + tenten (\") jadi ga!", "ガラス", "garasu", "Kaca"),
      d("ギ", "gi", "Baris Ga", "キ (ki) + tenten (\") jadi gi!", "ギター", "gitaa", "Gitar"),
      d("グ", "gu", "Baris Ga", "ク (ku) + tenten (\") jadi gu!", "グラス", "gurasu", "Gelas kaca"),
      d("ゲ", "ge", "Baris Ga", "ケ (ke) + tenten (\") jadi ge!", "ゲーム", "geemu", "Permainan"),
      d("ゴ", "go", "Baris Ga", "コ (ko) + tenten (\") jadi go!", "ゴリラ", "gorira", "Gorila"),
      d("ザ", "za", "Baris Za", "サ (sa) + tenten (\") jadi za!", "ピザ", "piza", "Pizza"),
      d("ジ", "ji", "Baris Za", "シ (shi) + tenten (\") jadi ji!", "ジュース", "juusu", "Jus"),
      d("ズ", "zu", "Baris Za", "ス (su) + tenten (\") jadi zu!", "ズボン", "zubon", "Celana"),
      d("ゼ", "ze", "Baris Za", "セ (se) + tenten (\") jadi ze!", "ゼロ", "zero", "Nol"),
      d("ゾ", "zo", "Baris Za", "ソ (so) + tenten (\") jadi zo!", "ゾンビ", "zonbi", "Zombi lucu"),
      d("ダ", "da", "Baris Da", "タ (ta) + tenten (\") jadi da!", "ダンス", "dansu", "Menari"),
      d("ヂ", "ji (di)", "Baris Da", "チ (chi) + tenten (\") jadi ji/di.", "ヂ", "ji", "Bunyi ji/di"),
      d("ヅ", "zu (du)", "Baris Da", "ツ (tsu) + tenten (\") jadi zu/du.", "ヅ", "zu", "Bunyi zu/du"),
      d("デ", "de", "Baris Da", "テ (te) + tenten (\") jadi de!", "デザート", "dezaato", "Hidangan penutup"),
      d("ド", "do", "Baris Da", "ト (to) + tenten (\") jadi do!", "ドア", "doa", "Pintu"),
      d("バ", "ba", "Baris Ba", "ハ (ha) + tenten (\") jadi ba!", "バス", "basu", "Bus"),
      d("ビ", "bi", "Baris Ba", "ヒ (hi) + tenten (\") jadi bi!", "ビデオ", "bideo", "Video"),
      d("ブ", "bu", "Baris Ba", "フ (fu) + tenten (\") jadi bu!", "テーブル", "teeburu", "Meja"),
      d("ベ", "be", "Baris Ba", "ヘ (he) + tenten (\") jadi be!", "ベッド", "beddo", "Tempat tidur"),
      d("ボ", "bo", "Baris Ba", "ホ (ho) + tenten (\") jadi bo!", "ボール", "booru", "Bola"),
      d("パ", "pa", "Baris Pa", "ハ (ha) + maru (゜) jadi pa!", "パンダ", "panda", "Panda"),
      d("ピ", "pi", "Baris Pa", "ヒ (hi) + maru (゜) jadi pi!", "ピアノ", "piano", "Piano"),
      d("プ", "pu", "Baris Pa", "フ (fu) + maru (゜) jadi pu!", "プール", "puuru", "Kolam renang"),
      d("ペ", "pe", "Baris Pa", "ヘ (he) + maru (゜) jadi pe!", "ペンギン", "pengin", "Penguin"),
      d("ポ", "po", "Baris Pa", "ホ (ho) + maru (゜) jadi po!", "ポスト", "posuto", "Kotak pos"),
      // Yoon
      y("キャ", "kya", "Gabung K", "キ + ャ kecil = kya!", "キャンプ", "kyanpu", "Berkemah"),
      y("キュ", "kyu", "Gabung K", "キ + ュ kecil = kyu!", "キューブ", "kyuubu", "Kubus"),
      y("キョ", "kyo", "Gabung K", "キ + ョ kecil = kyo!", "キョリ", "kyori", "Jarak"),
      y("シャ", "sha", "Gabung S", "シ + ャ kecil = sha!", "シャワー", "shawaa", "Pancuran"),
      y("シュ", "shu", "Gabung S", "シ + ュ kecil = shu!", "シュークリーム", "shuukuriimu", "Kue sus"),
      y("ショ", "sho", "Gabung S", "シ + ョ kecil = sho!", "ショッピング", "shoppingu", "Belanja"),
      y("チャ", "cha", "Gabung C", "チ + ャ kecil = cha!", "チャンス", "chansu", "Kesempatan"),
      y("チュ", "chu", "Gabung C", "チ + ュ kecil = chu!", "チューリップ", "chuurippu", "Bunga tulip"),
      y("チョ", "cho", "Gabung C", "チ + ョ kecil = cho!", "チョコレート", "chokoreeto", "Cokelat"),
      y("ニャ", "nya", "Gabung N", "ニ + ャ kecil = nya!", "ニャー", "nyaa", "Meong"),
      y("ニュ", "nyu", "Gabung N", "ニ + ュ kecil = nyu!", "ニュース", "nyuusu", "Berita"),
      y("ニョ", "nyo", "Gabung N", "ニ + ョ kecil = nyo!", "ニョキ", "nyoki", "Tumbuh"),
      y("ヒャ", "hya", "Gabung H", "ヒ + ャ kecil = hya!", "ヒャク", "hyaku", "Seratus"),
      y("ヒュ", "hyu", "Gabung H", "ヒ + ュ kecil = hyu!", "ヒュッテ", "hyutte", "Pondok gunung"),
      y("ヒョ", "hyo", "Gabung H", "ヒ + ョ kecil = hyo!", "ヒョウ", "hyou", "Macan tutul"),
      y("ミャ", "mya", "Gabung M", "ミ + ャ kecil = mya!", "ミャンマー", "myanmaa", "Myanmar"),
      y("ミュ", "myu", "Gabung M", "ミ + ュ kecil = myu!", "ミュージック", "myuujikku", "Musik"),
      y("ミョ", "myo", "Gabung M", "ミ + ョ kecil = myo!", "ミョウ", "myou", "Unik"),
      y("リャ", "rya", "Gabung R", "リ + ャ kecil = rya!", "リャク", "ryaku", "Ringkas"),
      y("リュ", "ryu", "Gabung R", "リ + ュ kecil = ryu!", "リュック", "ryukku", "Tas ransel"),
      y("リョ", "ryo", "Gabung R", "リ + ョ kecil = ryo!", "リョコウ", "ryokou", "Wisata"),
      y("ジャ", "ja", "Gabung J", "ジ + ャ kecil = ja!", "ジャングル", "janguru", "Hutan rimba"),
      y("ジュ", "ju", "Gabung J", "ジ + ュ kecil = ju!", "ジュース", "juusu", "Jus buah"),
      y("ジョ", "jo", "Gabung J", "ジ + ョ kecil = jo!", "ジョギング", "jogingu", "Joging"),
      y("ビャ", "bya", "Gabung B", "ビ + ャ kecil = bya!", "ビャク", "byaku", "Putih"),
      y("ビュ", "byu", "Gabung B", "ビ + ュ kecil = byu!", "ビュー", "byuu", "Pemandangan"),
      y("ビョ", "byo", "Gabung B", "ビ + ョ kecil = byo!", "ビョウイン", "byouin", "Rumah sakit"),
      y("ピャ", "pya", "Gabung P", "ピ + ャ kecil = pya!", "ピャー", "pyaa", "Suara riang"),
      y("ピュ", "pyu", "Gabung P", "ピ + ュ kecil = pyu!", "ピューマ", "pyuuma", "Puma"),
      y("ピョ", "pyo", "Gabung P", "ピ + ョ kecil = pyo!", "ピョン", "pyon", "Lompat"),
    )

  private fun k(
    ch: String,
    romaji: String,
    row: String,
    mnemonic: String,
    ex: String,
    exRead: String,
    exMean: String,
  ) =
    KanaItem(
      id = "kata_$romaji",
      character = ch,
      romaji = romaji,
      rowLabel = row,
      type = KanaType.KATAKANA,
      group = KanaGroup.GOJUON,
      mnemonic = mnemonic,
      exampleWord = ex,
      exampleReading = exRead,
      exampleMeaning = exMean,
    )

  private fun d(
    ch: String,
    romaji: String,
    row: String,
    mnemonic: String,
    ex: String,
    exRead: String,
    exMean: String,
  ) =
    KanaItem(
      id = "kata_dak_$ch",
      character = ch,
      romaji = romaji,
      rowLabel = row,
      type = KanaType.KATAKANA,
      group = KanaGroup.DAKUON,
      mnemonic = mnemonic,
      exampleWord = ex,
      exampleReading = exRead,
      exampleMeaning = exMean,
    )

  private fun y(
    ch: String,
    romaji: String,
    row: String,
    mnemonic: String,
    ex: String,
    exRead: String,
    exMean: String,
  ) =
    KanaItem(
      id = "kata_yoon_$romaji",
      character = ch,
      romaji = romaji,
      rowLabel = row,
      type = KanaType.KATAKANA,
      group = KanaGroup.YOON,
      mnemonic = mnemonic,
      exampleWord = ex,
      exampleReading = exRead,
      exampleMeaning = exMean,
    )
}
