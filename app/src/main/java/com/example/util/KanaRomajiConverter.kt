package com.example.util

/**
 * Deterministic Kana (Hiragana & Katakana) to Hepburn-style Romaji converter
 * for Kanji On'yomi / Kun'yomi prompts.
 */
object KanaRomajiConverter {

  private val digraphs =
    mapOf(
      "きゃ" to "kya", "きゅ" to "kyu", "きょ" to "kyo",
      "しゃ" to "sha", "しゅ" to "shu", "しょ" to "sho",
      "ちゃ" to "cha", "ちゅ" to "chu", "ちょ" to "cho",
      "にゃ" to "nya", "にゅ" to "nyu", "にょ" to "nyo",
      "ひゃ" to "hya", "ひゅ" to "hyu", "ひょ" to "hyo",
      "みゃ" to "mya", "みゅ" to "myu", "みょ" to "myo",
      "りゃ" to "rya", "りゅ" to "ryu", "りょ" to "ryo",
      "ぎゃ" to "gya", "ぎゅ" to "gyu", "ぎょ" to "gyo",
      "じゃ" to "ja", "じゅ" to "ju", "じょ" to "jo",
      "ぢゃ" to "ja", "ぢゅ" to "ju", "ぢょ" to "jo",
      "びゃ" to "bya", "びゅ" to "byu", "びょ" to "byo",
      "ぴゃ" to "pya", "ぴゅ" to "pyu", "ぴょ" to "pyo",
      "ふぁ" to "fa", "ふぃ" to "fi", "ふぇ" to "fe", "ふぉ" to "fo",
      "てぃ" to "ti", "でぃ" to "di",
      "うぃ" to "wi", "うぇ" to "we", "うぉ" to "wo",
      "しぇ" to "she", "じぇ" to "je", "ちぇ" to "che",
      "つぁ" to "tsa", "つぃ" to "tsi", "つぇ" to "tse", "つぉ" to "tso",
      "ゔぁ" to "va", "ゔぃ" to "vi", "ゔぇ" to "ve", "ゔぉ" to "vo",
    )

  private val monographs =
    mapOf(
      'あ' to "a", 'い' to "i", 'う' to "u", 'え' to "e", 'お' to "o",
      'か' to "ka", 'き' to "ki", 'く' to "ku", 'け' to "ke", 'こ' to "ko",
      'さ' to "sa", 'し' to "shi", 'す' to "su", 'せ' to "se", 'そ' to "so",
      'た' to "ta", 'ち' to "chi", 'つ' to "tsu", 'て' to "te", 'と' to "to",
      'な' to "na", 'に' to "ni", 'ぬ' to "nu", 'ね' to "ne", 'の' to "no",
      'は' to "ha", 'ひ' to "hi", 'ふ' to "fu", 'へ' to "he", 'ほ' to "ho",
      'ま' to "ma", 'み' to "mi", 'む' to "mu", 'め' to "me", 'も' to "mo",
      'や' to "ya", 'ゆ' to "yu", 'よ' to "yo",
      'ら' to "ra", 'り' to "ri", 'る' to "ru", 'れ' to "re", 'ろ' to "ro",
      'わ' to "wa", 'ゐ' to "wi", 'ゑ' to "we", 'を' to "o",
      'ん' to "n",
      'が' to "ga", 'ぎ' to "gi", 'ぐ' to "gu", 'げ' to "ge", 'ご' to "go",
      'ざ' to "za", 'じ' to "ji", 'ず' to "zu", 'ぜ' to "ze", 'ぞ' to "zo",
      'だ' to "da", 'ぢ' to "ji", 'づ' to "zu", 'で' to "de", 'ど' to "do",
      'ば' to "ba", 'び' to "bi", 'ぶ' to "bu", 'べ' to "be", 'ぼ' to "bo",
      'ぱ' to "pa", 'ぴ' to "pi", 'ぷ' to "pu", 'ぺ' to "pe", 'ぽ' to "po",
      'ゔ' to "vu",
      'ぁ' to "a", 'ぃ' to "i", 'ぅ' to "u", 'ぇ' to "e", 'ぉ' to "o",
      'ゃ' to "ya", 'ゅ' to "yu", 'ょ' to "yo",
    )

  fun toRomaji(input: String): String {
    val trimmed = input.trim()
    if (trimmed.isEmpty() || trimmed == "-") return trimmed

    val normalized = katakanaToHiragana(trimmed)
    val sb = StringBuilder()
    var i = 0
    var doubleNextConsonant = false

    while (i < normalized.length) {
      val ch = normalized[i]

      if (ch == 'っ') {
        doubleNextConsonant = true
        i++
        continue
      }

      if (ch == 'ー') {
        val lastVowel = sb.lastOrNull { it in "aiueo" }
        if (lastVowel != null) {
          sb.append(lastVowel)
        }
        i++
        continue
      }

      // Check 2-char digraph (ignoring optional '(' between? no, digraphs are adjacent)
      if (i + 1 < normalized.length) {
        val pair = normalized.substring(i, i + 2)
        val syl = digraphs[pair]
        if (syl != null) {
          if (doubleNextConsonant && syl.isNotEmpty() && syl[0] !in "aiueo") {
            sb.append(if (syl.startsWith("ch")) 't' else syl[0])
          }
          doubleNextConsonant = false
          sb.append(syl)
          i += 2
          continue
        }
      }

      val mono = monographs[ch]
      if (mono != null) {
        if (doubleNextConsonant && mono.isNotEmpty() && mono[0] !in "aiueo") {
          sb.append(if (mono.startsWith("ch")) 't' else mono[0])
        }
        doubleNextConsonant = false
        sb.append(mono)
        i++
        continue
      }

      // Non-kana punctuation/separators ('/', '(', ')', ' ', etc.)
      doubleNextConsonant = false
      sb.append(ch)
      i++
    }

    return sb.toString()
  }

  private fun katakanaToHiragana(text: String): String {
    val sb = StringBuilder(text.length)
    for (ch in text) {
      if (ch in '\u30A1'..'\u30F6') {
        sb.append((ch.code - 0x60).toChar())
      } else {
        sb.append(ch)
      }
    }
    return sb.toString()
  }
}
