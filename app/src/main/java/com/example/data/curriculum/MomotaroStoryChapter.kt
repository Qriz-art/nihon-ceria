package com.example.data.curriculum

import com.example.data.model.JlptLevel
import com.example.data.model.RubyToken
import com.example.data.model.StoryChapter
import com.example.data.model.StoryItem
import com.example.data.model.StorySentence

object MomotaroStoryChapter {
  private fun kw(
    kanji: String,
    furigana: String,
    romaji: String,
    meaningId: String,
  ) = RubyToken(text = kanji, furigana = furigana, romaji = romaji, meaningId = meaningId)

  private fun p(plain: String) = RubyToken(text = plain)

  private val bab1Sentences: List<StorySentence> =
    listOf(
          // Paragraf 1
          StorySentence(
            tokens =
              listOf(
                kw("昔々", "むかしむかし", "mukashi mukashi", "Dahulu kala"),
                p("、ある"),
                kw("村", "むら", "mura", "Desa"),
                p("に、おじいさんとおばあさんが、"),
                kw("仲良", "なかよ", "nakayo(ku)", "Rukun / Akrab"),
                p("く"),
                kw("暮", "く", "ku(rashite)", "Hidup / Tinggal"),
                p("らしておりました。"),
              ),
            romaji = "Mukashi mukashi, aru mura ni, ojiisan to obāsan ga, nakayoku kurashite orimashita.",
            indonesianMeaning =
              "Dahulu kala, di suatu desa, kakek dan nenek hidup rukun berdampingan.",
          ),
          // Paragraf 2
          StorySentence(
            tokens =
              listOf(
                p("おばあさんは"),
                kw("川", "かわ", "kawa", "Sungai"),
                p("で"),
                kw("洗濯", "せんたく", "sentaku", "Mencuci pakaian"),
                p("をしていると、"),
                kw("川上", "かわかみ", "kawakami", "Hulu sungai"),
                p("から、"),
                kw("大", "おお", "ō(kina)", "Besar"),
                p("きな"),
                kw("桃", "もも", "momo", "Buah persik"),
                p("がぷかりぷかりと"),
                kw("流", "なが", "naga(rete)", "Mengalir / Hanyut"),
                p("れてきました。"),
              ),
            romaji =
              "Obāsan wa kawa de sentaku o shiteiru to, kawakami kara, ōkina momo ga pukari pukari to nagaretekimashita.",
            indonesianMeaning =
              "Ketika nenek sedang mencuci di sungai, dari hulu sungai, buah persik yang besar hanyut terapung-apung.",
          ),
          // Paragraf 3
          StorySentence(
            tokens =
              listOf(
                p("おばあさんは"),
                kw("桃", "もも", "momo", "Buah persik"),
                p("を"),
                kw("拾", "ひろ", "hiro(tte)", "Memungut"),
                p("って"),
                kw("家", "うち", "uchi", "Rumah"),
                p("へ"),
                kw("帰", "かえ", "kae(rimashita)", "Pulang"),
                p("りました。"),
                kw("夕方", "ゆうがた", "yūgata", "Petang / Sore"),
                p("になって、おじいさんは"),
                kw("山", "やま", "yama", "Gunung"),
                p("から"),
                kw("戻", "もど", "modo(tte)", "Kembali"),
                p("ってきました。"),
              ),
            romaji =
              "Obāsan wa momo o hirotte uchi e kaerimashita. Yūgata ni natte, ojiisan wa yama kara modotte kimashita.",
            indonesianMeaning =
              "Sang nenek memungut buah persik itu, lalu pulang ke rumah. Hari menjadi petang, kakek kembali dari gunung.",
          ),
          // Paragraf 4
          StorySentence(
            tokens =
              listOf(
                kw("二人", "ふたり", "futari", "Berdua"),
                p("で"),
                kw("食", "た", "ta(beyō)", "Makan"),
                p("べようと、"),
                kw("桃", "もも", "momo", "Buah persik"),
                p("を"),
                kw("切", "き", "ki(rō)", "Memotong / Membelah"),
                p("ろうとすると、"),
                kw("桃", "もも", "momo", "Buah persik"),
                p("はぱっと"),
                kw("割", "わ", "wa(rete)", "Terbelah / Pecah"),
                p("れて、"),
                kw("中", "なか", "naka", "Dalam"),
                p("から、まるまると"),
                kw("太", "ふと", "futo(tta)", "Gemuk berisi"),
                p("った"),
                kw("可愛", "かわい", "kawa(ii)", "Lucu / Mungil"),
                p("い"),
                kw("男", "おとこ", "otoko", "Laki-laki"),
                p("の"),
                kw("子", "こ", "ko", "Anak"),
                p("が"),
                kw("飛", "と", "to(bi)", "Melompat"),
                p("び"),
                kw("出", "だ", "da(shimashita)", "Muncul keluar"),
                p("しました。"),
              ),
            romaji =
              "Futari de tabeyō to, momo o kirō to suru to, momo wa patto warete, naka kara, marumaru to futotta kawaii otoko no ko ga tobidashimashita.",
            indonesianMeaning =
              "Begitu mereka berdua hendak membelah buah persik untuk dimakan, buah itu terbelah, lalu dari dalamnya muncul seorang anak laki-laki yang gemuk bulat dan lucu.",
          ),
          // Paragraf 5
          StorySentence(
            tokens =
              listOf(
                p("おじいさんとおばあさんはびっくりしましたが、"),
                kw("大喜", "おおよろこ", "ōyoroko(bi)", "Sangat gembira"),
                p("びで、"),
                kw("桃太郎", "ももたろう", "Momotarō", "Momotarō (Anak Persik)"),
                p("という"),
                kw("名前", "なまえ", "namae", "Nama"),
                p("をつけて、"),
                kw("育", "そだ", "soda(temashita)", "Membesarkan / Merawat"),
                p("てました。"),
              ),
            romaji =
              "Ojiisan to obāsan wa bikkuri shimashita ga, ōyorokobi de, Momotarō to iu namae o tsukete, sodatemashita.",
            indonesianMeaning =
              "Kakek dan nenek pun terkejut, namun dengan sangat gembira mereka membesarkan anak itu dan memberinya nama 'Momotarō'.",
          ),
          // Paragraf 6
          StorySentence(
            tokens =
              listOf(
                p("すくすく"),
                kw("育", "そだ", "soda(tte)", "Tumbuh"),
                p("って"),
                kw("桃太郎", "ももたろう", "Momotarō", "Momotarō"),
                p("は、どんどん"),
                kw("大", "おお", "ō(kiku)", "Besar"),
                p("きくなって、"),
                kw("力持", "ちからもち", "chikaramochi", "Sangat kuat tenaganya"),
                p("ちで、"),
                kw("賢", "かしこ", "kashiko(i)", "Cerdas / Pintar"),
                p("い"),
                kw("子", "こ", "ko", "Anak"),
                p("になりました。"),
              ),
            romaji =
              "Sukusuku sodatte Momotarō wa, dondon ōkikunatte, chikaramochi de, kashikoi ko ni narimashita.",
            indonesianMeaning =
              "Tumbuh dengan cepat, Momotarō makin lama makin besar, bertenaga kuat, dan menjadi anak yang pintar.",
          ),
          // Paragraf 7
          StorySentence(
            tokens =
              listOf(
                p("そのころ、"),
                kw("村", "むら", "mura", "Desa"),
                p("に"),
                kw("悪", "わる", "waru(i)", "Jahat / Buruk"),
                p("い"),
                kw("鬼", "おに", "oni", "Siluman / Raksasa"),
                p("どもが"),
                kw("出", "で", "de(tekite)", "Datang muncul"),
                p("てきて、"),
                kw("村", "むら", "mura", "Desa"),
                p("の"),
                kw("人", "ひと", "hito", "Orang / Penduduk"),
                p("に"),
                kw("乱暴", "らんぼう", "ranbō", "Bertindak kejam / Kasar"),
                p("したり、"),
                kw("物", "もの", "mono", "Barang"),
                p("を"),
                kw("取", "と", "to(ttari)", "Mengambil / Merampas"),
                p("ったり、"),
                kw("娘", "むすめ", "musume", "Anak gadis"),
                p("をさらったり、"),
                kw("人々", "ひとびと", "hitobito", "Orang-orang / Penduduk"),
                p("は"),
                kw("大変", "たいへん", "taihen", "Sangat"),
                kw("困", "こま", "koma(tte)", "Kesusahan / Menderita"),
                p("っていました。"),
              ),
            romaji =
              "Sono koro, mura ni warui onidomo ga detekite, mura no hito ni ranbō shitari, mono o tottari, musume o sarattari, hitobito wa taihen komatte imashita.",
            indonesianMeaning =
              "Pada waktu itu, para siluman jahat datang ke desa, bertindak kejam kepada penduduk, merampas barang, dan menculik anak gadis, sehingga penduduk desa sangat menderita.",
          ),
          // Paragraf 8
          StorySentence(
            tokens =
              listOf(
                p("ある"),
                kw("日", "ひ", "hi", "Hari"),
                p("、"),
                kw("桃太郎", "ももたろう", "Momotarō", "Momotarō"),
                p("がおじいさんとおばあさんの"),
                kw("前", "まえ", "mae", "Depan / Hadapan"),
                p("に"),
                kw("来", "き", "ki(te)", "Datang"),
                p("て、きちんと"),
                kw("座", "すわ", "suwa(tte)", "Duduk"),
                p("って、"),
                kw("両手", "りょうて", "ryōte", "Kedua tangan"),
                p("をつき、「おかげさまで、"),
                kw("大", "おお", "ō(kiku)", "Besar"),
                p("きくなりましたから、"),
                kw("鬼", "おに", "oni", "Siluman"),
                p("が"),
                kw("島", "しま", "shima", "Pulau"),
                p("へ"),
                kw("鬼退治", "おにたいじ", "oni taiji", "Memberantas siluman"),
                p("に"),
                kw("行", "い", "i(tte)", "Pergi"),
                p("って"),
                kw("参", "まい", "mai(rimasu)", "Berangkat (bentuk sopan)"),
                p("ります。」と"),
                kw("言", "い", "i(imashita)", "Berkata"),
                p("いました。"),
              ),
            romaji =
              "Aru hi, Momotarō ga ojiisan to obāsan no mae ni kite, kichinto suwatte, ryōte o tsuki, \"Okagesama de, ōkikunarimashita kara, Onigashima e oni taiji ni ittemairimasu.\" to iimashita.",
            indonesianMeaning =
              "Suatu hari, Momotarō menghampiri kakek dan nenek, duduk dengan sopan sambil menumpukan kedua tangannya, lalu berkata, \"Berkat Anda berdua saya telah tumbuh besar, saya akan pergi ke Pulau Siluman untuk memberantas para siluman.\"",
          ),
          // Paragraf 9
          StorySentence(
            tokens =
              listOf(
                p("おじいさんとおばあさんはびっくりして"),
                kw("止", "と", "to(memashita)", "Mencegah / Menghentikan"),
                p("めましたが、"),
                kw("桃太郎", "ももたろう", "Momotarō", "Momotarō"),
                p("はどうしても"),
                kw("聞", "き", "ki(kimasen)", "Mendengarkan / Menuruti"),
                p("きませんでした。"),
              ),
            romaji =
              "Ojiisan to obāsan wa bikkuri shite tomemashita ga, Momotarō wa dōshite mo kikimasen deshita.",
            indonesianMeaning =
              "Kakek dan nenek terkejut dan berusaha mencegahnya, tetapi Momotarō tetap berkeras tidak mau menurut.",
          ),
          // Paragraf 10
          StorySentence(
            tokens =
              listOf(
                p("おじいさんとおばあさんはたくさんきび"),
                kw("団子", "だんご", "dango", "Kue bulat / Onde-onde"),
                p("を"),
                kw("作", "つく", "tsuku(tte)", "Membuat"),
                p("ってあげて、よろいや"),
                kw("刀", "かたな", "katana", "Pedang"),
                p("や「"),
                kw("日本一", "にほんいち", "Nippon'ichi", "Nomor satu di Jepang"),
                p("の"),
                kw("桃太郎", "ももたろう", "Momotarō", "Momotarō"),
                p("」と"),
                kw("書", "か", "ka(ita)", "Menulis"),
                p("いた"),
                kw("旗", "はた", "hata", "Bendera"),
                p("を"),
                kw("持", "も", "mo(tasete)", "Membawa / Membekali"),
                p("たせて、"),
                kw("送", "おく", "oku(ri)", "Mengantar"),
                p("り"),
                kw("出", "だ", "da(shimashita)", "Berangkat keluar"),
                p("しました。"),
              ),
            romaji =
              "Ojiisan to obāsan wa takusan kibidango o tsukutte agete, yoroi ya katana ya \"Nippon'ichi no Momotarō\" to kaita hata o motasete, okuridashimashita.",
            indonesianMeaning =
              "Kakek dan nenek membuatkan banyak kibidango, membekalinya baju zirah, pedang, serta bendera bertuliskan \"Momotarō Nomor 1 di Jepang\", lalu mengantarnya berangkat.",
          ),
        )

  private val bab1Chapter: StoryChapter =
    StoryChapter(
      chapterLabelJp = "第一章",
      chapterLabelId = "Bab I",
      sentences = bab1Sentences,
    )

  private val bab2Chapter: StoryChapter =
    StoryChapter(
      chapterLabelJp = "第二章",
      chapterLabelId = "Bab II",
      subtitleTokens =
        listOf(
          kw("仲間", "なかま", "nakama", "Teman / Rekan seperjalanan"),
          p("に"),
          kw("会", "あ", "a(imashita)", "Bertemu"),
          p("いました。"),
        ),
      subtitleRomaji = "Nakama ni aimashita.",
      subtitleIndonesian = "Bertemu teman seperjalanan.",
      sentences =
        listOf(
          // Paragraf 1
          StorySentence(
            tokens =
              listOf(
                kw("村外", "むらはず", "murahazu(re)", "Tepi luar desa"),
                p("れまで"),
                kw("来", "く", "ku(ruto)", "Datang / Sampai"),
                p("ると、"),
                kw("犬", "いぬ", "inu", "Anjing"),
                p("がわんわんほえながら、やってきました。「"),
                kw("桃太郎", "ももたろう", "Momotarō", "Momotarō"),
                p("さん、どこへ"),
                kw("行", "い", "i(ku)", "Pergi"),
                p("くのですか。」"),
              ),
            romaji =
              "Murahazure made kuru to, inu ga wanwan hoenagara, yattekimashita. \"Momotarō-san, doko e iku no desu ka.\"",
            indonesianMeaning =
              "Begitu sampai di tepi luar desa, seekor anjing muncul mendekat sambil menyalak, \"Momotarō, mau pergi ke mana?\"",
          ),
          // Paragraf 2
          StorySentence(
            tokens =
              listOf(
                p("「"),
                kw("鬼", "おに", "oni", "Siluman"),
                p("が"),
                kw("島", "しま", "shima", "Pulau"),
                p("へ"),
                kw("鬼退治", "おにたいじ", "oni taiji", "Memberantas siluman"),
                p("に"),
                kw("行", "い", "i(ku)", "Pergi"),
                p("く。」と"),
                kw("桃太郎", "ももたろう", "Momotarō", "Momotarō"),
                p("が"),
                kw("答", "こた", "kota(emashita)", "Menjawab"),
                p("えました。"),
              ),
            romaji =
              "\"Onigashima e oni taiji ni iku.\" to Momotarō ga kotaemashita.",
            indonesianMeaning =
              "\"Pergi ke Pulau Siluman untuk membasmi siluman,\" jawab Momotarō.",
          ),
          // Paragraf 3
          StorySentence(
            tokens =
              listOf(
                p("「わたしもお"),
                kw("供", "とも", "tomo", "Pengikut / Teman perjalanan"),
                p("にしてください。あのきび"),
                kw("団子", "だんご", "dango", "Kue bulat / Onde-onde"),
                p("を"),
                kw("一", "ひと", "hito(tsu)", "Satu buah"),
                p("つください。」"),
              ),
            romaji =
              "\"Watashi mo otomo ni shite kudasai. Ano kibidango o hitotsu kudasai.\"",
            indonesianMeaning =
              "\"Jadikan saya pengikut Anda juga. Berikan saya satu kibidango itu.\"",
          ),
          // Paragraf 4
          StorySentence(
            tokens =
              listOf(
                p("「よしよし。さあ、"),
                kw("日本一", "にほんいち", "Nippon'ichi", "Nomor satu di Jepang"),
                p("のきび"),
                kw("団子", "だんご", "dango", "Kue bulat / Onde-onde"),
                p("を"),
                kw("上", "あ", "a(geyō)", "Memberi"),
                p("げよう。」"),
                kw("桃太郎", "ももたろう", "Momotarō", "Momotarō"),
                p("は"),
                kw("犬", "いぬ", "inu", "Anjing"),
                p("にきび"),
                kw("団子", "だんご", "dango", "Kue bulat / Onde-onde"),
                p("を"),
                kw("一", "ひと", "hito(tsu)", "Satu buah"),
                p("つやり、"),
                kw("家来", "けらい", "kerai", "Pengikut / Anak buah"),
                p("にしました。"),
              ),
            romaji =
              "\"Yoshi yoshi. Sā, Nippon'ichi no kibidango o ageyō.\" Momotarō wa inu ni kibidango o hitotsu yari, kerai ni shimashita.",
            indonesianMeaning =
              "\"Baiklah. Nih, kibidango nomor satu di Jepang.\" Momotarō memberi anjing itu satu buah kibidango dan menjadikannya pengikut.",
          ),
          // Paragraf 5
          StorySentence(
            tokens =
              listOf(
                p("どんどん"),
                kw("進", "すす", "susu(nde)", "Maju / Melanjutkan"),
                p("んで"),
                kw("山", "やま", "yama", "Gunung"),
                p("の"),
                kw("方", "ほう", "hō", "Arah"),
                p("に"),
                kw("行", "い", "i(kuto)", "Pergi"),
                p("くと、きじがけんけんに"),
                kw("鳴", "な", "na(ite)", "Berkicau / Bersuara"),
                p("いてやってきました。「"),
                kw("桃太郎", "ももたろう", "Momotarō", "Momotarō"),
                p("さん、どこへ"),
                kw("行", "い", "i(ku)", "Pergi"),
                p("くのですか。」"),
              ),
            romaji =
              "Dondon susunde yama no hō ni iku to, kiji ga kenken ni naite yattekimashita. \"Momotarō-san, doko e iku no desu ka.\"",
            indonesianMeaning =
              "Ketika terus melanjutkan perjalanan ke arah gunung, seekor burung pegar datang mendekat sambil berkicau, \"Momotarō, mau pergi ke mana?\"",
          ),
          // Paragraf 6
          StorySentence(
            tokens =
              listOf(
                p("「"),
                kw("鬼", "おに", "oni", "Siluman"),
                p("が"),
                kw("島", "しま", "shima", "Pulau"),
                p("へ"),
                kw("鬼退治", "おにたいじ", "oni taiji", "Memberantas siluman"),
                p("に"),
                kw("行", "い", "i(ku)", "Pergi"),
                p("く。」「わたしも"),
                kw("連", "つ", "tsu(rete)", "Membawa serta"),
                p("れて"),
                kw("行", "い", "i(tte)", "Pergi"),
                p("ってください。あのきび"),
                kw("団子", "だんご", "dango", "Kue bulat / Onde-onde"),
                p("を"),
                kw("一", "ひと", "hito(tsu)", "Satu buah"),
                p("つください。」"),
              ),
            romaji =
              "\"Onigashima e oni taiji ni iku.\" \"Watashi mo tsurete itte kudasai. Ano kibidango o hitotsu kudasai.\"",
            indonesianMeaning =
              "\"Pergi ke Pulau Siluman untuk membasmi siluman.\" \"Bawalah saya ikut pergi juga. Berikan saya satu buah kibidango itu.\"",
          ),
          // Paragraf 7
          StorySentence(
            tokens =
              listOf(
                kw("桃太郎", "ももたろう", "Momotarō", "Momotarō"),
                p("はきじにきび"),
                kw("団子", "だんご", "dango", "Kue bulat / Onde-onde"),
                p("を"),
                kw("一", "ひと", "hito(tsu)", "Satu buah"),
                p("つやり、"),
                kw("家来", "けらい", "kerai", "Pengikut / Anak buah"),
                p("にしました。"),
              ),
            romaji =
              "Momotarō wa kiji ni kibidango o hitotsu yari, kerai ni shimashita.",
            indonesianMeaning =
              "Momotarō memberi burung pegar satu buah kibidango dan menjadikannya pengikut.",
          ),
          // Paragraf 8
          StorySentence(
            tokens =
              listOf(
                p("どんどん"),
                kw("進", "すす", "susu(nde)", "Maju / Melanjutkan"),
                p("んで"),
                kw("行", "い", "i(kuto)", "Pergi"),
                p("くと、"),
                kw("猿", "さる", "saru", "Kera / Monyet"),
                p("がきゃあきゃあと"),
                kw("叫", "さけ", "sake(binagara)", "Berteriak"),
                p("びながらやってきました。"),
                kw("猿", "さる", "saru", "Kera"),
                p("も"),
                kw("犬", "いぬ", "inu", "Anjing"),
                p("やきじのように"),
                kw("家来", "けらい", "kerai", "Pengikut"),
                p("になりました。"),
              ),
            romaji =
              "Dondon susunde iku to, saru ga kyaakyaa to sakebinagara yattekimashita. Saru mo inu ya kiji no yō ni kerai ni narimashita.",
            indonesianMeaning =
              "Ketika terus melanjutkan perjalanan, seekor kera muncul sambil berteriak 'kyaa kyaa'. Si kera pun menjadi pengikut seperti anjing dan burung pegar.",
          ),
          // Paragraf 9
          StorySentence(
            tokens =
              listOf(
                kw("桃太郎", "ももたろう", "Momotarō", "Momotarō"),
                p("は"),
                kw("三人", "さんにん", "sannin", "Bertiga / Tiga pihak"),
                p("の"),
                kw("大将", "たいしょう", "taishō", "Jenderal / Pemimpin"),
                p("になって、"),
                kw("鬼", "おに", "oni", "Siluman"),
                p("が"),
                kw("島", "しま", "shima", "Pulau"),
                p("へ"),
                kw("進", "すす", "susu(nde)", "Maju / Melangkah"),
                p("んで"),
                kw("行", "い", "i(kimashita)", "Pergi"),
                p("きました。"),
              ),
            romaji =
              "Momotarō wa sannin no taishō ni natte, Onigashima e susunde ikimashita.",
            indonesianMeaning =
              "Momotarō menjadi pemimpin bagi ketiganya dan melanjutkan perjalanan menuju Pulau Siluman.",
          ),
        ),
    )

  private val bab3Chapter: StoryChapter =
    StoryChapter(
      chapterLabelJp = "第三章",
      chapterLabelId = "Bab III",
      subtitleTokens =
        listOf(
          kw("闘争", "とうそう", "tōsō", "Pertempuran / Perlawanan"),
        ),
      subtitleRomaji = "Tōsō",
      subtitleIndonesian = "Pertempuran.",
      sentences =
        listOf(
          // Paragraf 1
          StorySentence(
            tokens =
              listOf(
                kw("鬼", "おに", "oni", "Siluman"),
                p("が"),
                kw("島", "しま", "shima", "Pulau"),
                p("へ"),
                kw("着", "つ", "tsu(kuto)", "Tiba / Sampai"),
                p("くと、"),
                kw("大", "おお", "ō(kina)", "Besar"),
                p("きな"),
                kw("黒", "くろ", "kuro(i)", "Hitam"),
                p("い"),
                kw("門", "もん", "mon", "Gerbang / Pintu besar"),
                p("が"),
                kw("立", "た", "ta(tteimashita)", "Berdiri"),
                p("っていました。"),
                kw("猿", "さる", "saru", "Kera / Monyet"),
                p("が"),
                kw("門", "もん", "mon", "Gerbang"),
                p("をドンドンたたくと、"),
                kw("中", "なか", "naka", "Dalam"),
                p("から「どーれ」と"),
                kw("赤鬼", "あかおに", "akaoni", "Siluman merah"),
                p("が"),
                kw("出", "で", "de(te)", "Keluar"),
                p("て"),
                kw("来", "き", "ki(mashita)", "Datang"),
                p("ました。"),
              ),
            romaji =
              "Onigashima e tsuku to, ōkina kuroi mon ga tatte imashita. Saru ga mon o dondon tataku to, naka kara \"Dōre\" to akaoni ga dete kimashita.",
            indonesianMeaning =
              "Setiba di Pulau Siluman, berdiri sebuah gerbang hitam yang besar. Begitu kera memukul gerbang dengan keras, dari dalam terdengar seruan \"Siapa?!\", lalu keluarlah siluman merah.",
          ),
          // Paragraf 2
          StorySentence(
            tokens =
              listOf(
                kw("桃太郎", "ももたろう", "Momotarō", "Momotarō"),
                p("は「われこそ"),
                kw("日本一", "にほんいち", "Nippon'ichi", "Nomor satu di Jepang"),
                p("の"),
                kw("桃太郎", "ももたろう", "Momotarō", "Momotarō"),
                p("だ。"),
                kw("鬼", "おに", "oni", "Siluman"),
                p("どもを"),
                kw("退治", "たいじ", "taiji", "Memberantas"),
                p("に"),
                kw("来", "き", "ki(ta)", "Datang"),
                p("た。"),
                kw("覚悟", "かくご", "kakugo", "Bersiap menghadapi / Pasrah"),
                p("しろ！」と"),
                kw("言", "い", "i(tte)", "Berkata"),
                p("って"),
                kw("刀", "かたな", "katana", "Pedang"),
                p("を"),
                kw("抜", "ぬ", "nu(kimashita)", "Mencabut / Menghunus"),
                p("きました。"),
              ),
            romaji =
              "Momotarō wa \"Ware koso Nippon'ichi no Momotarō da. Onidomo o taiji ni kita. Kakugo shiro!\" to itte katana o nukimashita.",
            indonesianMeaning =
              "\"Akulah Momotarō nomor satu di Jepang! Aku datang untuk membasmi para siluman. Bersiaplah!\" seru Momotarō sambil menghunus pedangnya.",
          ),
          // Paragraf 3
          StorySentence(
            tokens =
              listOf(
                kw("奥", "おく", "oku", "Bagian dalam"),
                p("では、"),
                kw("鬼", "おに", "oni", "Siluman"),
                p("どもは"),
                kw("酒盛", "さかも", "sakamo(ri)", "Pesta minum / Bersantap"),
                p("りの"),
                kw("最中", "さいちゅう", "saichū", "Sedang berlangsung / Di tengah"),
                p("でしたが、「"),
                kw("何", "なに", "nani", "Apa"),
                p("…"),
                kw("桃太郎", "ももたろう", "Momotarō", "Momotarō"),
                p("？"),
                kw("何", "なん", "nan(da)", "Apa-apaan"),
                p("だ、"),
                kw("子供", "こども", "kodomo", "Anak kecil"),
                p("か。」とばかにしてかかって"),
                kw("来", "き", "ki(mashita)", "Datang menyerang"),
                p("ました。"),
              ),
            romaji =
              "Oku de wa, onidomo wa sakamori no saichū deshita ga, \"Nani... Momotarō? Nanda, kodomo ka.\" to baka ni shite kakatte kimashita.",
            indonesianMeaning =
              "Di dalam, para siluman sedang berpesta pora, lalu mengejek, \"Apa... Momotarō? Apa-apaan, cuma anak kecil?\" sambil bergegas menyerang.",
          ),
          // Paragraf 4
          StorySentence(
            tokens =
              listOf(
                kw("桃太郎", "ももたろう", "Momotarō", "Momotarō"),
                p("たちは"),
                kw("刀", "かたな", "katana", "Pedang"),
                p("をふるい、"),
                kw("鬼", "おに", "oni", "Siluman"),
                p("どもと"),
                kw("闘争", "とうそう", "tōsō", "Bertarung / Bertempur"),
                p("しました。とうとう、"),
                kw("鬼", "おに", "oni", "Siluman"),
                p("どもはみんな"),
                kw("負", "ま", "ma(kete)", "Kalah"),
                p("けてしまいました。"),
              ),
            romaji =
              "Momotarō-tachi wa katana o furui, onidomo to tōsō shimashita. Tōtō, onidomo wa minna makete shimaimashita.",
            indonesianMeaning =
              "Momotarō dan kawan-kawan mengayunkan pedang dan bertarung melawan para siluman. Akhirnya, semua siluman pun kalah.",
          ),
          // Paragraf 5
          StorySentence(
            tokens =
              listOf(
                kw("鬼", "おに", "oni", "Siluman"),
                p("の"),
                kw("大将", "たいしょう", "taishō", "Jenderal / Pemimpin"),
                p("は"),
                kw("桃太郎", "ももたろう", "Momotarō", "Momotarō"),
                p("の"),
                kw("前", "まえ", "mae", "Depan / Hadapan"),
                p("に"),
                kw("涙", "なみだ", "namida", "Air mata"),
                p("を"),
                kw("流", "なが", "naga(shite)", "Mengalirkan / Menangis"),
                p("して「"),
                kw("命", "いのち", "inochi", "Nyawa / Hidup"),
                p("ばかりお"),
                kw("助", "たす", "tasu(ke)", "Menyelamatkan / Mengampuni"),
                p("けください。これからは"),
                kw("決", "けっ", "kes(shite)", "Sekali-kali / Tidak akan pernah"),
                p("して"),
                kw("悪", "わる", "waru(i)", "Buruk / Jahat"),
                p("いことは"),
                kw("致", "いた", "ita(shimasen)", "Melakukan (bentuk sopan)"),
                p("しません。"),
                kw("宝物", "たからもの", "takaramono", "Harta karun"),
                p("はみんな"),
                kw("差", "さ", "sa(shi)", "Menyerahkan"),
                p("し"),
                kw("上", "あ", "a(gemasu)", "Memberikan (sopan)"),
                p("げます。」と"),
                kw("詫", "わ", "wa(bimashita)", "Meminta maaf"),
                p("びました。"),
              ),
            romaji =
              "Oni no taishō wa Momotarō no mae ni namida o nagashite \"Inochi bakari otasuke kudasai. Kore kara wa kesshite warui koto wa itashimasen. Takaramono wa minna sashiagemasu.\" to wabimashita.",
            indonesianMeaning =
              "Pemimpin siluman menangis di hadapan Momotarō dan memohon ampun, \"Tolong ampuni nyawa kami. Mulai sekarang kami tidak akan pernah berbuat jahat lagi. Semua harta karun akan kami serahkan.\"",
          ),
          // Paragraf 6
          StorySentence(
            tokens =
              listOf(
                p("「これから"),
                kw("悪", "わる", "waru(i)", "Buruk / Jahat"),
                p("いことをしなければ、"),
                kw("命", "いのち", "inochi", "Nyawa"),
                p("を"),
                kw("助", "たす", "tasu(kete)", "Menyelamatkan"),
                p("けてやる。」と"),
                kw("桃太郎", "ももたろう", "Momotarō", "Momotarō"),
                p("が"),
                kw("言", "い", "i(imashita)", "Berkata"),
                p("いました。"),
              ),
            romaji =
              "\"Kore kara warui koto o shinakereba, inochi o tasukete yaru.\" to Momotarō ga iimashita.",
            indonesianMeaning =
              "\"Jika mulai sekarang kalian tidak berbuat jahat lagi, nyawa kalian akan kuampuni,\" kata Momotarō.",
          ),
          // Paragraf 7
          StorySentence(
            tokens =
              listOf(
                kw("桃太郎", "ももたろう", "Momotarō", "Momotarō"),
                p("は"),
                kw("宝物", "たからもの", "takaramono", "Harta karun"),
                p("を"),
                kw("車", "くるま", "kuruma", "Gerobak / Kereta"),
                p("に"),
                kw("乗", "の", "no(sete)", "Menaikkan / Memuat"),
                p("せて、おじいさんとおばあさんの"),
                kw("土産", "みやげ", "miyage", "Oleh-oleh / Buah tangan"),
                p("にして、"),
                kw("村", "むら", "mura", "Desa"),
                p("へ"),
                kw("帰", "かえ", "kae(tte)", "Pulang"),
                p("って"),
                kw("来", "き", "ki(mashita)", "Datang"),
                p("ました。"),
              ),
            romaji =
              "Momotarō wa takaramono o kuruma ni nosete, ojiisan to obāsan no miyage ni shite, mura e kaette kimashita.",
            indonesianMeaning =
              "Momotarō memuat harta karun itu ke atas gerobak sebagai oleh-oleh untuk kakek dan nenek, lalu pulang kembali ke desa.",
          ),
          // Paragraf 8
          StorySentence(
            tokens =
              listOf(
                p("おじいさんもおばあさんも"),
                kw("村人", "むらびと", "murabito", "Penduduk desa"),
                p("も"),
                kw("大喜", "おおよろこ", "ōyoroko(bi)", "Sangat gembira"),
                p("びで、"),
                kw("桃太郎", "ももたろう", "Momotarō", "Momotarō"),
                p("の"),
                kw("勇気", "ゆうき", "yūki", "Keberanian"),
                p("と"),
                kw("力", "ちから", "chikara", "Kekuatan"),
                p("をほめたたえました。"),
              ),
            romaji =
              "Ojiisan mo obāsan mo murabito mo ōyorokobi de, Momotarō no yūki to chikara o hometataemashita.",
            indonesianMeaning =
              "Kakek, nenek, dan seluruh penduduk desa bersorak gembira memuji keberanian serta kekuatan Momotarō.",
          ),
        ),
    )

  val momotaroBook: StoryItem =
    StoryItem(
      id = "story_n5_momotaro",
      level = JlptLevel.N5,
      titleTokens =
        listOf(
          kw("桃", "もも", "momo", "Buah persik"),
          kw("太", "た", "ta", "Besar / Gemuk"),
          kw("郎", "ろう", "rō", "Anak laki-laki"),
        ),
      titleIndonesian = "Momotarō",
      summaryIndonesian =
        "Kisah lengkap anak buah persik pemberani yang menempuh perjalanan bersama sahabat hingga mengalahkan siluman (Bab I–III).",
      moralIndonesian =
        "Keberanian, bakti kepada orang tua, dan kerja sama dengan sahabat mampu mengalahkan kejahatan dan membawa kebahagiaan.",
      coverEmoji = "🍑",
      chapterLabelJp = "全三章",
      chapterLabelId = "3 Bab • I–III",
      sentences = bab1Sentences,
      chapters = listOf(bab1Chapter, bab2Chapter, bab3Chapter),
    )
}
