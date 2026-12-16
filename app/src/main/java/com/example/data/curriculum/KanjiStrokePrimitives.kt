package com.example.data.curriculum

import kotlin.math.round

object KanjiStrokePrimitives {

  fun place(strokes: List<String>, x0: Float, y0: Float, x1: Float, y1: Float): List<String> {
    val w = (x1 - x0) / 100f
    val h = (y1 - y0) / 100f
    return strokes.map { raw -> transformCoords(raw) { x, y -> (x0 + x * w) to (y0 + y * h) } }
  }

  private fun transformCoords(
    pathData: String,
    transform: (Float, Float) -> Pair<Float, Float>,
  ): String {
    val tokens = tokenize(pathData)
    val sb = StringBuilder()
    var i = 0
    var cmd = 'M'
    var lastX = 0f
    var lastY = 0f

    while (i < tokens.size) {
      val token = tokens[i]
      if (token.length == 1 && token[0].isLetter()) {
        cmd = token[0]
        sb.append(cmd)
        i++
        if (cmd == 'Z' || cmd == 'z') {
          sb.append(' ')
          continue
        }
      }
      when (cmd) {
        'M', 'L' -> {
          if (i + 1 < tokens.size) {
            val x = tokens[i].toFloatOrNull() ?: lastX
            val y = tokens[i + 1].toFloatOrNull() ?: lastY
            lastX = x
            lastY = y
            val (tx, ty) = transform(x, y)
            sb.append(fmt(tx)).append(',').append(fmt(ty)).append(' ')
            i += 2
            if (cmd == 'M') cmd = 'L'
          } else i++
        }
        'H' -> {
          val x = tokens[i].toFloatOrNull() ?: lastX
          lastX = x
          val (tx, _) = transform(x, lastY)
          sb.append(fmt(tx)).append(' ')
          i++
        }
        'V' -> {
          val y = tokens[i].toFloatOrNull() ?: lastY
          lastY = y
          val (_, ty) = transform(lastX, y)
          sb.append(fmt(ty)).append(' ')
          i++
        }
        'Q' -> {
          if (i + 3 < tokens.size) {
            val cx = tokens[i].toFloatOrNull() ?: lastX
            val cy = tokens[i + 1].toFloatOrNull() ?: lastY
            val x = tokens[i + 2].toFloatOrNull() ?: lastX
            val y = tokens[i + 3].toFloatOrNull() ?: lastY
            lastX = x
            lastY = y
            val (tcx, tcy) = transform(cx, cy)
            val (tx, ty) = transform(x, y)
            sb.append(fmt(tcx)).append(',').append(fmt(tcy)).append(' ')
              .append(fmt(tx)).append(',').append(fmt(ty)).append(' ')
            i += 4
          } else i++
        }
        'C' -> {
          if (i + 5 < tokens.size) {
            val c1x = tokens[i].toFloatOrNull() ?: lastX
            val c1y = tokens[i + 1].toFloatOrNull() ?: lastY
            val c2x = tokens[i + 2].toFloatOrNull() ?: lastX
            val c2y = tokens[i + 3].toFloatOrNull() ?: lastY
            val x = tokens[i + 4].toFloatOrNull() ?: lastX
            val y = tokens[i + 5].toFloatOrNull() ?: lastY
            lastX = x
            lastY = y
            val (t1x, t1y) = transform(c1x, c1y)
            val (t2x, t2y) = transform(c2x, c2y)
            val (tx, ty) = transform(x, y)
            sb.append(fmt(t1x)).append(',').append(fmt(t1y)).append(' ')
              .append(fmt(t2x)).append(',').append(fmt(t2y)).append(' ')
              .append(fmt(tx)).append(',').append(fmt(ty)).append(' ')
            i += 6
          } else i++
        }
        else -> i++
      }
    }
    return sb.toString().trim()
  }

  private fun fmt(v: Float): String {
    val r = round(v * 10f) / 10f
    return if (r % 1f == 0f) r.toInt().toString() else r.toString()
  }

  private fun tokenize(input: String): List<String> {
    val result = mutableListOf<String>()
    val buf = StringBuilder()
    for (ch in input) {
      when {
        ch.isLetter() -> {
          if (buf.isNotEmpty()) { result.add(buf.toString()); buf.clear() }
          result.add(ch.toString())
        }
        ch == ',' || ch.isWhitespace() -> {
          if (buf.isNotEmpty()) { result.add(buf.toString()); buf.clear() }
        }
        ch == '-' && buf.isNotEmpty() -> {
          result.add(buf.toString()); buf.clear(); buf.append(ch)
        }
        else -> buf.append(ch)
      }
    }
    if (buf.isNotEmpty()) result.add(buf.toString())
    return result
  }

  // ==================== REUSABLE RADICAL TEMPLATES (0..100) ====================

  // 口 (3)
  val radKuchi = listOf("M20,22 L20,82", "M20,24 L80,24 L76,78", "M22,78 L78,78")

  // 日 (4)
  val radHi = listOf("M22,16 L22,86", "M22,18 L78,18 L78,86", "M22,50 L78,50", "M22,82 L78,82")

  // 白 (5)
  val radShiro = listOf("M52,8 L38,24", "M22,24 L22,86", "M22,26 L78,26 L78,86", "M22,54 L78,54", "M22,82 L78,82")

  // 目 (5)
  val radMe = listOf("M24,14 L24,88", "M24,16 L76,16 L76,88", "M24,39 L76,39", "M24,61 L76,61", "M24,84 L76,84")

  // 田 (5)
  val radTa = listOf("M18,20 L18,84", "M18,22 L82,22 L82,84", "M50,22 L50,80", "M18,52 L82,52", "M18,80 L82,80")

  // 月 (4)
  val radTsuki = listOf("M28,16 L28,54 Q26,78 14,92", "M28,18 L74,18 L74,88 L62,80", "M28,42 L74,42", "M28,62 L74,62")

  // 木 (4)
  val radKi = listOf("M14,36 L86,36", "M50,10 L50,92", "M50,36 Q34,62 12,80", "M50,36 Q66,62 88,80")

  // 火 (4)
  val radHiFire = listOf("M20,34 L34,52", "M80,30 L64,48", "M50,12 Q50,62 16,88", "M50,50 Q66,72 88,88")

  // 水 (4)
  val radMizu = listOf("M50,10 L50,88 L38,78", "M14,42 L38,42 Q32,64 12,82", "M82,24 L54,44", "M50,42 Q66,66 88,82")

  // 氵 (3)
  val radSanzui = listOf("M28,16 L54,28", "M18,44 L44,56", "M22,88 L56,60")

  // 土 (3)
  val radTsuchi = listOf("M22,44 L78,44", "M50,12 L50,84", "M12,84 L88,84")

  // 山 (3)
  val radYama = listOf("M50,14 L50,82", "M20,38 L20,82 L80,82", "M80,38 L80,88")

  // 川 (3)
  val radKawa = listOf("M28,18 L28,56 Q26,76 14,88", "M50,18 L50,78", "M76,14 L76,90")

  // 人 (2)
  val radHito = listOf("M52,12 Q42,56 14,88", "M46,42 Q62,68 88,88")

  // 亻 (2)
  val radNinben = listOf("M76,12 Q52,44 16,66", "M52,38 L52,92")

  // 彳 (3)
  val radGyou = listOf("M70,12 L24,38", "M74,34 L16,66", "M48,50 L48,92")

  // 扌 (3)
  val radTehen = listOf("M18,36 L82,36", "M54,12 L54,90 L38,80", "M16,68 L80,50")

  // 女 (3)
  val radOnna = listOf("M48,12 Q40,40 30,58 Q56,68 78,86", "M68,36 Q58,68 18,88", "M12,42 L88,42")

  // 子 (3)
  val radKo = listOf("M22,18 L76,18 L52,38", "M50,38 Q54,68 50,90 L38,80", "M14,54 L88,54")

  // 力 (2)
  val radChikara = listOf("M18,34 L80,34 Q78,72 68,86 L54,76", "M52,12 Q46,56 16,88")

  // 刀 (2)
  val radKatana = listOf("M22,24 L78,24 Q76,72 64,86 L50,76", "M50,24 Q42,60 16,84")

  // 刂 (2)
  val radRitto = listOf("M34,20 L34,66", "M74,10 L74,90 L58,78")

  // 阝 (3)
  val radKozato = listOf("M24,18 L76,18 L52,44", "M52,44 Q82,58 70,78 L54,70", "M24,18 L24,92")

  // 宀 (3)
  val radUkanmuri = listOf("M50,10 L50,24", "M18,28 L12,46", "M18,28 L86,28 L76,44")

  // 艹 (3)
  val radKusa = listOf("M12,38 L88,38", "M34,14 L36,58", "M68,14 L64,58")

  // 心 (4)
  val radKokoro = listOf("M22,50 L14,72", "M36,44 Q38,82 68,82 L78,82 L76,66", "M50,22 L58,42", "M78,38 L90,54")

  // 立 (5)
  val radTatsu = listOf("M50,12 L50,26", "M20,30 L80,30", "M32,42 L40,74", "M68,38 L58,76", "M12,84 L88,84")

  // 言 (7)
  val radGonben = listOf(
    "M46,10 L56,22", "M12,28 L88,28", "M26,43 L74,43", "M26,57 L74,57"
  ) + place(radKuchi, 20f, 65f, 80f, 94f)

  // 糸 (6)
  val radIto = listOf(
    "M52,10 L26,34 L54,36", "M68,22 L24,56 L76,52", "M68,44 L80,60",
    "M50,54 L50,92 L40,84", "M30,66 L16,84", "M68,66 L82,82"
  )

  // 金 (8)
  val radKane = listOf(
    "M50,10 Q32,34 12,48", "M50,12 Q70,32 88,44", "M30,44 L70,44",
    "M22,60 L78,60", "M50,44 L50,86", "M28,68 L36,80", "M74,66 L62,80", "M18,86 L84,86"
  )

  // 食 (9)
  val radShoku = listOf(
    "M50,8 Q30,28 10,44", "M50,10 Q72,26 90,40", "M50,22 L50,34",
    "M30,38 L72,38 L70,62", "M30,50 L70,50", "M30,62 L70,62",
    "M30,38 L30,90 L50,80", "M76,64 L60,76", "M52,66 L82,90"
  )

  // 貝 (7)
  val radKai = place(radMe, 20f, 10f, 80f, 68f) + listOf("M38,74 L18,90", "M62,74 L84,90")

  // 見 (7)
  val radMiru = place(radMe, 22f, 10f, 78f, 60f) + listOf("M38,60 Q36,80 14,92", "M60,60 L60,86 Q60,92 86,92 L88,80")

  // 耳 (6)
  val radMimi = listOf(
    "M16,20 L84,20", "M30,20 L30,74", "M30,40 L70,40", "M30,58 L70,58", "M14,80 L84,66", "M70,20 L70,92"
  )

  // 門 (8)
  val radMon = listOf(
    "M18,14 L18,90", "M18,16 L44,16 L44,48", "M18,32 L44,32", "M18,48 L44,48",
    "M56,16 L56,48", "M56,16 L84,16 L84,90 L74,82", "M56,32 L84,32", "M56,48 L84,48"
  )

  // 雨 (8)
  val radAme = listOf(
    "M18,16 L82,16", "M14,34 L16,56", "M16,34 L86,34 L86,88 L76,80", "M50,16 L50,86",
    "M26,48 L38,56", "M26,68 L38,76", "M62,48 L74,56", "M62,68 L74,76"
  )

  // 辶 (3)
  val radShinnyu = listOf("M16,18 L28,32", "M12,46 L26,46 L18,62 L28,70", "M10,84 Q24,74 44,82 Q68,90 92,86")

  // 竹 (6)
  val radTake = listOf(
    "M30,14 L14,48", "M26,30 L46,30", "M34,30 L34,64",
    "M66,14 L52,46", "M62,30 L88,30", "M72,30 L72,64"
  )

  // 禾 (5)
  val radNogi = listOf("M74,12 L22,26", "M12,46 L88,46", "M50,20 L50,92", "M50,46 Q34,68 14,84", "M50,52 L82,74")

  // 米 (6)
  val radKome = listOf(
    "M22,24 L36,40", "M78,22 L62,40", "M14,50 L86,50",
    "M50,10 L50,92", "M50,50 Q32,72 14,86", "M50,50 Q68,72 86,86"
  )

  // 車 (7)
  val radKuruma = listOf(
    "M20,20 L80,20", "M24,34 L24,62", "M24,36 L76,36 L76,62",
    "M24,49 L76,49", "M24,62 L76,62", "M12,76 L88,76", "M50,10 L50,92"
  )

  // 寺 (6)
  val radTera = listOf(
    "M22,24 L78,24", "M50,10 L50,42", "M12,42 L88,42",
    "M16,60 L84,60", "M64,44 L64,92 L50,82", "M30,68 L44,80"
  )

  // 王 (4)
  val radOu = listOf("M20,20 L80,20", "M24,50 L76,50", "M50,20 L50,82", "M14,82 L86,82")

  // 玉 (5)
  val radTama = radOu + listOf("M64,58 L76,72")

  // 斤 (4)
  val radOno = listOf("M74,12 L26,26", "M26,26 L26,56 Q26,76 14,88", "M26,44 L86,44", "M60,44 L60,92")

  // 矢 (5)
  val radYa = listOf("M36,12 L18,40", "M30,28 L80,28", "M14,56 L86,56", "M52,28 Q50,68 16,88", "M52,56 L86,88")

  // 走 (7)
  val radHashiru = listOf(
    "M24,26 L76,26", "M50,10 L50,44", "M14,44 L86,44",
    "M50,44 L50,80", "M50,62 L78,62", "M28,54 Q26,76 14,88", "M24,72 Q46,84 88,88"
  )

  // 广 (3)
  val radMadare = listOf("M52,10 L52,22", "M18,24 L86,24", "M22,24 L22,56 Q20,76 10,88")

  // 疒 (5)
  val radYamaidare = listOf("M54,10 L54,22", "M20,24 L86,24", "M24,24 L24,56 Q22,76 12,88", "M12,34 L20,44", "M10,64 L22,54")

  // 主 (5)
  val radNushi = listOf("M46,10 L56,22", "M20,30 L80,30", "M24,56 L76,56", "M50,30 L50,84", "M14,84 L86,84")

  // 音 (9)
  val radOto = place(radTatsu, 12f, 6f, 88f, 52f) + place(radHi, 24f, 54f, 76f, 94f)

  // 羽 (6)
  val radHane = listOf(
    "M14,20 L44,20 L44,86 L34,76", "M18,38 L32,48", "M16,68 L36,56",
    "M54,20 L84,20 L84,86 L74,76", "M58,38 L72,48", "M56,68 L76,56"
  )

  // 鳥 (11)
  val radTori = listOf(
    "M48,8 L38,20", "M26,20 L26,64", "M26,22 L72,22 L70,46",
    "M26,34 L70,34", "M26,46 L70,46", "M26,56 L78,56",
    "M26,64 L86,64 Q84,86 72,92 L60,84",
    "M20,72 L14,86", "M36,72 L40,86", "M52,72 L56,84", "M68,70 L72,82"
  )

  // 魚 (11)
  val radSakana = listOf(
    "M42,8 L24,30", "M38,16 L66,16 L52,32",
    "M22,32 L22,68", "M22,34 L78,34 L78,68", "M50,34 L50,66", "M22,50 L78,50", "M22,66 L78,66",
    "M20,74 L12,88", "M38,74 L42,88", "M56,74 L60,88", "M74,74 L84,88"
  )

  // 馬 (10)
  val radUma = listOf(
    "M24,14 L24,62", "M24,16 L76,16", "M50,16 L50,60",
    "M24,31 L72,31", "M24,46 L72,46", "M24,60 L82,60 Q80,86 68,92 L58,84",
    "M18,70 L12,86", "M34,70 L38,84", "M50,70 L54,84", "M66,70 L70,82"
  )

  // 石 (5)
  val radIshi = listOf(
    "M14,22 L86,22", "M44,22 Q34,54 14,76", "M34,50 L34,88", "M34,52 L82,52 L78,84", "M36,84 L78,84"
  )

  fun synthesizeFromRadical(radicalSpec: String, totalStrokes: Int): List<String> {
    val target = totalStrokes.coerceAtLeast(1)
    if (radicalSpec == "STD" || !radicalSpec.contains(':')) {
      return buildStructuredStrokes(target, 12f, 12f, 88f, 88f)
    }

    val parts = radicalSpec.split(':', limit = 2)
    val pos = parts[0]
    val radName = parts[1]
    val rad = templateByName(radName) ?: return buildStructuredStrokes(target, 12f, 12f, 88f, 88f)

    // Choose region pairs (radicalBox, bodyBox) inside 0..100
    val (radBox, bodyBox) =
      when (pos) {
        "L" -> listOf(8f, 10f, 42f, 90f) to listOf(44f, 10f, 92f, 90f)
        "R" -> listOf(56f, 10f, 92f, 90f) to listOf(8f, 10f, 54f, 90f)
        "T" -> listOf(10f, 8f, 90f, 44f) to listOf(12f, 46f, 88f, 92f)
        "B" -> listOf(10f, 54f, 90f, 92f) to listOf(12f, 8f, 88f, 52f)
        "E" ->
          when (radName) {
            "mon" -> listOf(8f, 8f, 92f, 92f) to listOf(28f, 50f, 72f, 88f)
            "shinnyu" -> listOf(6f, 10f, 94f, 92f) to listOf(34f, 12f, 88f, 74f)
            else -> listOf(8f, 10f, 92f, 92f) to listOf(30f, 32f, 88f, 90f) // madare / yamaidare
          }
        else -> return buildStructuredStrokes(target, 12f, 12f, 88f, 88f)
      }

    val trimmedRad = if (rad.size >= target) rad.take(target) else rad
    val radPlaced = place(trimmedRad, radBox[0], radBox[1], radBox[2], radBox[3])
    val remaining = (target - radPlaced.size).coerceAtLeast(0)
    val bodyStrokes =
      if (remaining > 0) {
        buildStructuredStrokes(remaining, bodyBox[0], bodyBox[1], bodyBox[2], bodyBox[3])
      } else {
        emptyList()
      }

    // For shinnyu, traditional stroke order writes inner component first, shinnyu enclosure last
    return if (pos == "E" && radName == "shinnyu" && bodyStrokes.isNotEmpty()) {
      bodyStrokes + radPlaced
    } else if (pos == "R" && bodyStrokes.isNotEmpty()) {
      bodyStrokes + radPlaced
    } else if (pos == "B" && bodyStrokes.isNotEmpty()) {
      bodyStrokes + radPlaced
    } else {
      radPlaced + bodyStrokes
    }
  }

  private fun templateByName(name: String): List<String>? =
    when (name) {
      "kuchi" -> radKuchi
      "hi" -> radHi
      "shiro" -> radShiro
      "me" -> radMe
      "ta" -> radTa
      "tsuki" -> radTsuki
      "ki" -> radKi
      "hifire" -> radHiFire
      "mizu" -> radMizu
      "sanzui" -> radSanzui
      "tsuchi" -> radTsuchi
      "yama" -> radYama
      "kawa" -> radKawa
      "hito" -> radHito
      "ninben" -> radNinben
      "gyou" -> radGyou
      "tehen" -> radTehen
      "onna" -> radOnna
      "ko" -> radKo
      "chikara" -> radChikara
      "katana" -> radKatana
      "ritto" -> radRitto
      "kozato" -> radKozato
      "ukanmuri" -> radUkanmuri
      "kusa" -> radKusa
      "kokoro" -> radKokoro
      "tatsu" -> radTatsu
      "gonben" -> radGonben
      "ito" -> radIto
      "kane" -> radKane
      "shoku" -> radShoku
      "kai" -> radKai
      "miru" -> radMiru
      "mimi" -> radMimi
      "mon" -> radMon
      "ame" -> radAme
      "shinnyu" -> radShinnyu
      "take" -> radTake
      "nogi" -> radNogi
      "kome" -> radKome
      "kuruma" -> radKuruma
      "tera" -> radTera
      "ou" -> radOu
      "tama" -> radTama
      "ono" -> radOno
      "ya" -> radYa
      "hashiru" -> radHashiru
      "madare" -> radMadare
      "yamaidare" -> radYamaidare
      "nushi" -> radNushi
      "oto" -> radOto
      "hane" -> radHane
      "tori" -> radTori
      "sakana" -> radSakana
      "uma" -> radUma
      "ishi" -> radIshi
      else -> null
    }

  private fun buildStructuredStrokes(
    count: Int,
    x0: Float,
    y0: Float,
    x1: Float,
    y1: Float,
  ): List<String> {
    if (count <= 0) return emptyList()
    val raw =
      when (count) {
        1 -> listOf("M12,50 L88,50")
        2 -> listOf("M18,32 L82,32", "M50,14 L50,86")
        3 -> listOf("M18,22 L82,22", "M50,22 L50,82", "M12,82 L88,82")
        4 -> listOf("M16,24 L84,24", "M50,12 L50,88", "M48,38 Q32,64 14,82", "M52,38 Q68,64 86,82")
        5 -> radTa
        6 -> listOf("M50,10 L50,24", "M14,28 L86,28") + place(radHi, 22f, 38f, 78f, 92f)
        7 -> listOf("M16,20 L84,20", "M50,10 L50,36") + place(radTa, 20f, 38f, 80f, 92f)
        8 -> place(radHito, 12f, 8f, 88f, 44f) + place(radKuchi, 24f, 42f, 76f, 68f) + listOf("M24,74 L76,74", "M14,88 L86,88", "M50,68 L50,88").take(3)
        else -> {
          val list = mutableListOf<String>()
          // Top cap (3 strokes) + middle grid/box + bottom base to match exact stroke count
          list.addAll(place(radKusa, 12f, 6f, 88f, 32f))
          var rem = count - 3
          if (rem >= 5) {
            list.addAll(place(radTa, 18f, 32f, 82f, 68f))
            rem -= 5
          }
          if (rem >= 4) {
            list.addAll(place(radHi, 22f, 68f, 78f, 94f))
            rem -= 4
          }
          // Distribute remaining strokes evenly as clean horizontal/vertical/diagonal calligraphic lines
          for (i in 0 until rem) {
            val row = i / 2
            val col = i % 2
            val y = (70f + (row * 8f)).coerceAtMost(92f)
            if (i % 3 == 2) {
              val x = (28f + (i * 11f) % 44f)
              list.add("M${fmt(x)},66 L${fmt(x)},92")
            } else {
              val lx = if (col == 0) 16f else 54f
              val rx = if (col == 0) 46f else 84f
              list.add("M${fmt(lx)},${fmt(y)} L${fmt(rx)},${fmt(y)}")
            }
          }
          list
        }
      }
    return place(raw.take(count), x0, y0, x1, y1)
  }
}
