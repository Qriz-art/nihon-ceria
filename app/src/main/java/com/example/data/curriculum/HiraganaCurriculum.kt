package com.example.data.curriculum

import com.example.data.model.KanaGroup
import com.example.data.model.KanaItem
import com.example.data.model.KanaType

object HiraganaCurriculum {
  val items: List<KanaItem> =
    listOf(
      // Baris A
      h("あ", "a", "Baris A", "Seperti apel bertangkai yang manis!", "あめ", "ame", "Permen / Hujan"),
      h("い", "i", "Baris A", "Dua garis berjajar seperti huruf i kembar.", "いぬ", "inu", "Anjing"),
      h("う", "u", "Baris A", "Seperti telinga kelinci yang melengkung.", "うみ", "umi", "Laut"),
      h("え", "e", "Baris A", "Seperti burung yang sedang menari.", "えき", "eki", "Stasiun"),
      h("お", "o", "Baris A", "Seperti bola golf dengan bendera di atasnya!", "おに", "oni", "Raksasa lucu"),
      // Baris KA
      h("か", "ka", "Baris Ka", "Seperti gunting yang siap memotong kertas.", "かさ", "kasa", "Payung"),
      h("き", "ki", "Baris Ka", "Mirip kunci emas untuk membuka harta karun!", "き", "ki", "Pohon"),
      h("く", "ku", "Baris Ka", "Seperti paruh burung yang terbuka: ku-ku!", "くも", "kumo", "Awan"),
      h("け", "ke", "Baris Ka", "Seperti tong kayu minuman yang kokoh.", "けしごむ", "keshigomu", "Penghapus"),
      h("こ", "ko", "Baris Ka", "Dua cacing kecil yang tersenyum.", "こども", "kodomo", "Anak-anak"),
      // Baris SA
      h("さ", "sa", "Baris Sa", "Seperti wajah yang sedang tersenyum miring.", "さかな", "sakana", "Ikan"),
      h("し", "shi", "Baris Sa", "Seperti kail pancing ikan di kolam!", "しろ", "shiro", "Putih"),
      h("す", "su", "Baris Sa", "Seperti tali ayunan yang berputar.", "すし", "sushi", "Sushi"),
      h("せ", "se", "Baris Sa", "Seperti orang sedang duduk santai di kursi.", "せんせい", "sensei", "Guru"),
      h("そ", "so", "Baris Sa", "Seperti jahitan zig-zag benang warna-warni.", "そら", "sora", "Langit"),
      // Baris TA
      h("た", "ta", "Baris Ta", "Huruf 't' dan 'a' kecil yang bergandengan!", "たまご", "tamago", "Telur"),
      h("ち", "chi", "Baris Ta", "Mirip angka 5 yang pakai topi!", "ちず", "chizu", "Peta"),
      h("つ", "tsu", "Baris Ta", "Seperti ombak laut yang meluncur seru!", "つき", "tsuki", "Bulan"),
      h("て", "te", "Baris Ta", "Seperti telapak tangan yang melambai.", "てがみ", "tegami", "Surat"),
      h("と", "to", "Baris Ta", "Seperti jari kaki yang tersandung batu kecil.", "とり", "tori", "Burung"),
      // Baris NA
      h("な", "na", "Baris Na", "Seperti simpul pita hadiah yang cantik.", "なつ", "natsu", "Musim panas"),
      h("に", "ni", "Baris Na", "Seperti lutut (knee) yang ditekuk di samping garis.", "にじ", "niji", "Pelangi"),
      h("ぬ", "nu", "Baris Na", "Seperti mi panjang yang digulung garpu!", "ぬの", "nuno", "Kain"),
      h("ね", "ne", "Baris Na", "Seperti kucing (neko) yang buntutnya melingkar.", "ねこ", "neko", "Kucing"),
      h("の", "no", "Baris Na", "Satu putaran penuh seperti tanda dilarang berputar.", "のり", "nori", "Rumput laut"),
      // Baris HA
      h("は", "ha", "Baris Ha", "Seperti huruf H yang tertawa 'ha-ha!'", "はな", "hana", "Bunga"),
      h("ひ", "hi", "Baris Ha", "Seperti mulut tersenyum lebar: hihihi!", "ひこうき", "hikouki", "Pesawat"),
      h("ふ", "fu", "Baris Ha", "Seperti Gunung Fuji yang gagah!", "ふね", "fune", "Kapal"),
      h("へ", "he", "Baris Ha", "Bentuk gunung kecil yang mudah diingat!", "へや", "heya", "Kamar"),
      h("ほ", "ho", "Baris Ha", "Seperti tiang rumah dengan atap bertingkat.", "ほし", "hoshi", "Bintang"),
      // Baris MA
      h("ま", "ma", "Baris Ma", "Seperti topi penyihir dengan dua garis.", "まど", "mado", "Jendela"),
      h("み", "mi", "Baris Ma", "Seperti angka 21 yang bergaya keren!", "みみ", "mimi", "Telinga"),
      h("む", "mu", "Baris Ma", "Seperti wajah sapi yang bersuara 'muuu!'", "むし", "mushi", "Serangga"),
      h("め", "me", "Baris Ma", "Seperti mata (me) yang berbinar cerah.", "めがね", "megane", "Kacamata"),
      h("も", "mo", "Baris Ma", "Seperti kail pancing dengan dua umpan cacing!", "もも", "momo", "Buah persik"),
      // Baris YA
      h("や", "ya", "Baris Ya", "Seperti kepala rusa dengan tanduk kecil.", "やま", "yama", "Gunung"),
      h("ゆ", "yu", "Baris Ya", "Seperti ikan berenang di kolam bulat!", "ゆき", "yuki", "Salju"),
      h("よ", "yo", "Baris Ya", "Seperti mainan yoyo yang berputar naik turun.", "よる", "yoru", "Malam"),
      // Baris RA
      h("ら", "ra", "Baris Ra", "Mirip angka 5 yang sedang melompat riang!", "らいおん", "raion", "Singa"),
      h("り", "ri", "Baris Ra", "Dua helai pita yang berkibar lembut.", "りんご", "ringo", "Apel"),
      h("る", "ru", "Baris Ra", "Mirip angka 3 yang ujungnya melingkar.", "るす", "rusu", "Tidak di rumah"),
      h("れ", "re", "Baris Ra", "Seperti orang berlari cepat ke kanan.", "れもん", "remon", "Lemon"),
      h("ろ", "ro", "Baris Ra", "Mirip angka 3 tanpa lingkaran di bawah.", "ろうそく", "rousoku", "Lilin"),
      // Baris WA & N
      h("わ", "wa", "Baris Wa", "Seperti tongkat dengan perut bundar di kanan.", "わに", "wani", "Buaya"),
      h("を", "wo", "Baris Wa", "Dipakai sebagai partikel penghubung kalimat.", "ほんをよむ", "hon wo yomu", "Membaca buku"),
      h("ん", "n", "Baris Wa", "Persis seperti huruf 'n' miring!", "みかん", "mikan", "Jeruk"),
      // Dakuon & Handakuon (Tenten & Maru)
      d("が", "ga", "Baris Ga", "Huruf か (ka) ditambah tenten (\") menjadi ga!", "がっこう", "gakkou", "Sekolah"),
      d("ぎ", "gi", "Baris Ga", "Huruf き (ki) ditambah tenten (\") menjadi gi!", "ぎんこう", "ginkou", "Bank"),
      d("ぐ", "gu", "Baris Ga", "Huruf く (ku) ditambah tenten (\") menjadi gu!", "ぐんて", "gunte", "Sarung tangan"),
      d("げ", "ge", "Baris Ga", "Huruf け (ke) ditambah tenten (\") menjadi ge!", "げんき", "genki", "Sehat / Semangat"),
      d("ご", "go", "Baris Ga", "Huruf こ (ko) ditambah tenten (\") menjadi go!", "ごはん", "gohan", "Nasi"),
      d("ざ", "za", "Baris Za", "Huruf さ (sa) ditambah tenten (\") menjadi za!", "ざっし", "zasshi", "Majalah"),
      d("じ", "ji", "Baris Za", "Huruf し (shi) ditambah tenten (\") menjadi ji!", "じかん", "jikan", "Waktu"),
      d("ず", "zu", "Baris Za", "Huruf す (su) ditambah tenten (\") menjadi zu!", "ちず", "chizu", "Peta"),
      d("ぜ", "ze", "Baris Za", "Huruf せ (se) ditambah tenten (\") menjadi ze!", "かぜ", "kaze", "Angin"),
      d("ぞ", "zo", "Baris Za", "Huruf そ (so) ditambah tenten (\") menjadi zo!", "ぞう", "zou", "Gajah"),
      d("だ", "da", "Baris Da", "Huruf た (ta) ditambah tenten (\") menjadi da!", "ともだち", "tomodachi", "Teman"),
      d("ぢ", "ji (di)", "Baris Da", "Huruf ち (chi) ditambah tenten (\") menjadi ji/di.", "はなぢ", "hanaji", "Mimisan"),
      d("づ", "zu (du)", "Baris Da", "Huruf つ (tsu) ditambah tenten (\") menjadi zu/du.", "つづく", "tsuzuku", "Berlanjut"),
      d("で", "de", "Baris Da", "Huruf て (te) ditambah tenten (\") menjadi de!", "でんしゃ", "densha", "Kereta listrik"),
      d("ど", "do", "Baris Da", "Huruf と (to) ditambah tenten (\") menjadi do!", "ドア", "doa", "Pintu"),
      d("ば", "ba", "Baris Ba", "Huruf は (ha) ditambah tenten (\") menjadi ba!", "バナナ", "banana", "Pisang"),
      d("び", "bi", "Baris Ba", "Huruf ひ (hi) ditambah tenten (\") menjadi bi!", "びょういん", "byouin", "Rumah sakit"),
      d("ぶ", "bu", "Baris Ba", "Huruf ふ (fu) ditambah tenten (\") menjadi bu!", "ぶた", "buta", "Babi"),
      d("べ", "be", "Baris Ba", "Huruf へ (he) ditambah tenten (\") menjadi be!", "べんきょう", "benkyou", "Belajar"),
      d("ぼ", "bo", "Baris Ba", "Huruf ほ (ho) ditambah tenten (\") menjadi bo!", "ぼうし", "boushi", "Topi"),
      d("ぱ", "pa", "Baris Pa", "Huruf は (ha) ditambah maru (゜) bulat jadi pa!", "ぱん", "pan", "Roti"),
      d("ぴ", "pi", "Baris Pa", "Huruf ひ (hi) ditambah maru (゜) jadi pi!", "ぴかぴか", "pikapika", "Berkilau"),
      d("ぷ", "pu", "Baris Pa", "Huruf ふ (fu) ditambah maru (゜) jadi pu!", "ぷりん", "purin", "Puding"),
      d("ぺ", "pe", "Baris Pa", "Huruf へ (he) ditambah maru (゜) jadi pe!", "ぺん", "pen", "Pena"),
      d("ぽ", "po", "Baris Pa", "Huruf ほ (ho) ditambah maru (゜) jadi po!", "たんぽぽ", "tanpopo", "Bunga dandelion"),
      // Yoon (Bunyi Gabung)
      y("きゃ", "kya", "Gabung K", "Gabungan き (ki) + ゃ kecil = kya!", "きゃく", "kyaku", "Tamu"),
      y("きゅ", "kyu", "Gabung K", "Gabungan き (ki) + ゅ kecil = kyu!", "きゅうり", "kyuuri", "Timun"),
      y("きょ", "kyo", "Gabung K", "Gabungan き (ki) + ょ kecil = kyo!", "きょう", "kyou", "Hari ini"),
      y("しゃ", "sha", "Gabung S", "Gabungan し (shi) + ゃ kecil = sha!", "しゃしん", "shashin", "Foto"),
      y("しゅ", "shu", "Gabung S", "Gabungan し (shi) + ゅ kecil = shu!", "しゅくだい", "shukudai", "PR / Tugas"),
      y("しょ", "sho", "Gabung S", "Gabungan し (shi) + ょ kecil = sho!", "しょうがっこう", "shougakkou", "Sekolah dasar"),
      y("ちゃ", "cha", "Gabung C", "Gabungan ち (chi) + ゃ kecil = cha!", "おちゃ", "ocha", "Teh"),
      y("ちゅ", "chu", "Gabung C", "Gabungan ち (chi) + ゅ kecil = chu!", "ちゅうい", "chuui", "Hati-hati"),
      y("ちょ", "cho", "Gabung C", "Gabungan ち (chi) + ょ kecil = cho!", "ちょうちょ", "choucho", "Kupu-kupu"),
      y("にゃ", "nya", "Gabung N", "Gabungan に (ni) + ゃ kecil = nya! Seperti suara kucing!", "にゃんこ", "nyanko", "Meong"),
      y("にゅ", "nyu", "Gabung N", "Gabungan に (ni) + ゅ kecil = nyu!", "ぎゅうにゅう", "gyuunyuu", "Susu sapi"),
      y("にょ", "nyo", "Gabung N", "Gabungan に (ni) + ょ kecil = nyo!", "にょろにょろ", "nyoronyoro", "Melata"),
      y("ひゃ", "hya", "Gabung H", "Gabungan ひ (hi) + ゃ kecil = hya!", "ひゃく", "hyaku", "Seratus"),
      y("ひゅ", "hyu", "Gabung H", "Gabungan ひ (hi) + ゅ kecil = hyu!", "ひゅー", "hyuu", "Suara angin"),
      y("ひょ", "hyo", "Gabung H", "Gabungan ひ (hi) + ょ kecil = hyo!", "ひょう", "hyou", "Macan tutul"),
      y("みゃ", "mya", "Gabung M", "Gabungan み (mi) + ゃ kecil = mya!", "みゃく", "myaku", "Denyut nadi"),
      y("みゅ", "myu", "Gabung M", "Gabungan み (mi) + ゅ kecil = myu!", "みゅーじっく", "myuujikku", "Musik"),
      y("みょ", "myo", "Gabung M", "Gabungan み (mi) + ょ kecil = myo!", "みょうじ", "myouji", "Nama keluarga"),
      y("りゃ", "rya", "Gabung R", "Gabungan り (ri) + ゃ kecil = rya!", "りゃくご", "ryakugo", "Singkatan"),
      y("りゅ", "ryu", "Gabung R", "Gabungan り (ri) + ゅ kecil = ryu!", "りゅう", "ryuu", "Naga"),
      y("りょ", "ryo", "Gabung R", "Gabungan り (ri) + ょ kecil = ryo!", "りょこう", "ryokou", "Jalan-jalan"),
      y("ぎゃ", "gya", "Gabung G", "Gabungan ぎ (gi) + ゃ kecil = gya!", "ぎゃく", "gyaku", "Kebalikan"),
      y("ぎゅ", "gyu", "Gabung G", "Gabungan ぎ (gi) + ゅ kecil = gyu!", "ぎゅうにく", "gyuuniku", "Daging sapi"),
      y("ぎょ", "gyo", "Gabung G", "Gabungan ぎ (gi) + ょ kecil = gyo!", "きんぎょ", "kingyo", "Ikan mas koki"),
      y("じゃ", "ja", "Gabung J", "Gabungan じ (ji) + ゃ kecil = ja!", "じゃあね", "jaane", "Sampai jumpa!"),
      y("じゅ", "ju", "Gabung J", "Gabungan じ (ji) + ゅ kecil = ju!", "じゅう", "juu", "Sepuluh"),
      y("じょ", "jo", "Gabung J", "Gabungan じ (ji) + ょ kecil = jo!", "じょうず", "jouzu", "Pintar / Mahir"),
      y("びゃ", "bya", "Gabung B", "Gabungan び (bi) + ゃ kecil = bya!", "さんびゃく", "sanbyaku", "Tiga ratus"),
      y("びゅ", "byu", "Gabung B", "Gabungan び (bi) + ゅ kecil = byu!", "びゅうびゅう", "byuubyuu", "Angin kencang"),
      y("びょ", "byo", "Gabung B", "Gabungan び (bi) + ょ kecil = byo!", "びょうき", "byouki", "Sakit"),
      y("ぴゃ", "pya", "Gabung P", "Gabungan ぴ (pi) + ゃ kecil = pya!", "ろっぴゃく", "roppyaku", "Enam ratus"),
      y("ぴゅ", "pyu", "Gabung P", "Gabungan ぴ (pi) + ゅ kecil = pyu!", "ぴゅー", "pyuu", "Meluncur"),
      y("ぴょ", "pyo", "Gabung P", "Gabungan ぴ (pi) + ょ kecil = pyo!", "ぴょんぴょん", "pyonpyon", "Melompat-lompat"),
    )

  private fun h(
    ch: String,
    romaji: String,
    row: String,
    mnemonic: String,
    ex: String,
    exRead: String,
    exMean: String,
  ) =
    KanaItem(
      id = "hira_$romaji",
      character = ch,
      romaji = romaji,
      rowLabel = row,
      type = KanaType.HIRAGANA,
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
      id = "hira_dak_$ch",
      character = ch,
      romaji = romaji,
      rowLabel = row,
      type = KanaType.HIRAGANA,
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
      id = "hira_yoon_$romaji",
      character = ch,
      romaji = romaji,
      rowLabel = row,
      type = KanaType.HIRAGANA,
      group = KanaGroup.YOON,
      mnemonic = mnemonic,
      exampleWord = ex,
      exampleReading = exRead,
      exampleMeaning = exMean,
    )
}
