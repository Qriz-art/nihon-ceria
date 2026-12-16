package com.example.data.curriculum

import com.example.data.curriculum.KanjiStrokePrimitives.place
import com.example.data.curriculum.KanjiStrokePrimitives.radAme
import com.example.data.curriculum.KanjiStrokePrimitives.radChikara
import com.example.data.curriculum.KanjiStrokePrimitives.radGonben
import com.example.data.curriculum.KanjiStrokePrimitives.radGyou
import com.example.data.curriculum.KanjiStrokePrimitives.radHi
import com.example.data.curriculum.KanjiStrokePrimitives.radHiFire
import com.example.data.curriculum.KanjiStrokePrimitives.radHito
import com.example.data.curriculum.KanjiStrokePrimitives.radKai
import com.example.data.curriculum.KanjiStrokePrimitives.radKane
import com.example.data.curriculum.KanjiStrokePrimitives.radKatana
import com.example.data.curriculum.KanjiStrokePrimitives.radKawa
import com.example.data.curriculum.KanjiStrokePrimitives.radKi
import com.example.data.curriculum.KanjiStrokePrimitives.radKo
import com.example.data.curriculum.KanjiStrokePrimitives.radKuchi
import com.example.data.curriculum.KanjiStrokePrimitives.radKusa
import com.example.data.curriculum.KanjiStrokePrimitives.radMe
import com.example.data.curriculum.KanjiStrokePrimitives.radMimi
import com.example.data.curriculum.KanjiStrokePrimitives.radMiru
import com.example.data.curriculum.KanjiStrokePrimitives.radMizu
import com.example.data.curriculum.KanjiStrokePrimitives.radMon
import com.example.data.curriculum.KanjiStrokePrimitives.radNinben
import com.example.data.curriculum.KanjiStrokePrimitives.radOnna
import com.example.data.curriculum.KanjiStrokePrimitives.radOno
import com.example.data.curriculum.KanjiStrokePrimitives.radRitto
import com.example.data.curriculum.KanjiStrokePrimitives.radShiro
import com.example.data.curriculum.KanjiStrokePrimitives.radShoku
import com.example.data.curriculum.KanjiStrokePrimitives.radTa
import com.example.data.curriculum.KanjiStrokePrimitives.radTama
import com.example.data.curriculum.KanjiStrokePrimitives.radTatsu
import com.example.data.curriculum.KanjiStrokePrimitives.radTera
import com.example.data.curriculum.KanjiStrokePrimitives.radTsuchi
import com.example.data.curriculum.KanjiStrokePrimitives.radTsuki
import com.example.data.curriculum.KanjiStrokePrimitives.radUkanmuri
import com.example.data.curriculum.KanjiStrokePrimitives.radUma
import com.example.data.curriculum.KanjiStrokePrimitives.radYama
import com.example.data.curriculum.KanjiStrokePrimitives.radKuruma

object KanjiStrokesN5 {
  val strokes: Map<String, List<String>> = mapOf(
    "一" to listOf("M14,50 L86,50"),
    "二" to listOf("M24,34 L76,34", "M12,72 L88,72"),
    "三" to listOf("M22,26 L78,26", "M28,50 L72,50", "M12,78 L88,78"),
    "四" to listOf("M14,24 L18,80", "M14,26 L86,26 L82,80", "M40,26 Q38,54 24,68", "M60,26 L60,58 Q60,64 78,64", "M18,78 L82,78"),
    "五" to listOf("M20,20 L80,20", "M50,20 L42,80", "M26,48 L72,48 L66,80", "M12,80 L88,80"),
    "六" to listOf("M50,12 L50,28", "M12,34 L88,34", "M38,48 Q30,72 14,88", "M64,48 Q76,68 88,86"),
    "七" to listOf("M14,48 L86,34", "M44,14 L44,72 Q44,86 76,86 L84,74"),
    "八" to listOf("M38,24 Q30,62 12,84", "M56,22 Q68,62 88,84"),
    "九" to listOf("M46,12 Q44,58 14,86", "M16,38 L66,34 Q64,74 74,84 L86,84 L86,68"),
    "十" to listOf("M14,48 L86,48", "M50,14 L50,88"),
    "百" to (listOf("M14,18 L86,18") + place(radShiro, 18f, 22f, 82f, 92f)),
    "千" to listOf("M74,14 L22,28", "M12,50 L88,50", "M50,22 L50,90"),
    "万" to listOf("M14,20 L86,20", "M46,42 L80,42 Q76,74 64,88 L50,78", "M48,20 Q44,60 16,86"),
    "円" to listOf("M20,18 L20,88", "M20,20 L80,20 L80,88 L68,78", "M50,20 L50,52", "M20,52 L80,52"),
    "日" to radHi,
    "月" to radTsuki,
    "火" to radHiFire,
    "水" to radMizu,
    "木" to radKi,
    "金" to radKane,
    "土" to radTsuchi,
    "年" to listOf("M38,10 L18,44", "M32,24 L82,24", "M26,46 L78,46", "M26,46 L26,68", "M12,68 L88,68", "M54,24 L54,92"),
    "時" to (place(radHi, 8f, 16f, 38f, 82f) + place(radTera, 40f, 8f, 94f, 92f)),
    "分" to (place(listOf("M38,14 Q28,36 12,48", "M58,12 Q70,34 88,46"), 8f, 8f, 92f, 52f) + place(radKatana, 16f, 38f, 84f, 94f)),
    "半" to listOf("M24,24 L36,38", "M76,22 L62,38", "M20,46 L80,46", "M12,66 L88,66", "M50,10 L50,92"),
    "今" to listOf("M50,10 Q32,34 12,50", "M50,12 Q70,34 88,48", "M34,42 L66,42", "M24,58 L76,58 L46,90"),
    "先" to listOf("M34,14 L18,42", "M28,28 L80,28", "M52,10 L52,52", "M14,52 L86,52", "M42,54 Q38,78 14,90", "M60,54 L60,84 Q60,90 86,90 L88,76"),
    "生" to listOf("M34,16 L16,46", "M26,32 L82,32", "M22,58 L78,58", "M52,12 L52,86", "M14,86 L88,86"),
    "学" to (listOf("M26,12 L34,26", "M48,10 L54,24", "M76,10 L66,26", "M16,32 L12,48", "M16,32 L86,32 L78,46") + place(radKo, 18f, 40f, 82f, 94f)),
    "校" to (place(radKi, 6f, 10f, 40f, 92f) + listOf("M64,10 L64,24", "M42,28 L92,28", "M54,36 L40,56", "M76,36 L90,54", "M76,50 Q64,74 40,88", "M52,50 Q68,74 92,88")),
    "山" to radYama,
    "川" to radKawa,
    "田" to radTa,
    "天" to listOf("M22,24 L78,24", "M14,50 L86,50", "M50,24 Q48,66 16,88", "M50,50 Q66,72 88,88"),
    "気" to listOf("M34,10 L16,34", "M28,22 L84,22", "M24,36 L76,36", "M16,50 L74,50 Q72,78 86,88 L90,74", "M58,56 Q44,76 22,88", "M28,62 L58,84"),
    "雨" to radAme,
    "空" to (place(radUkanmuri, 10f, 6f, 90f, 42f) + listOf("M38,34 Q28,50 16,56", "M60,34 L62,48 Q64,52 80,52", "M24,62 L76,62", "M50,62 L50,86", "M16,86 L84,86")),
    "花" to (place(radKusa, 10f, 6f, 90f, 36f) + place(radNinben, 10f, 36f, 44f, 92f) + listOf("M82,46 L54,66", "M54,38 L54,84 Q54,90 84,90 L86,74")),
    "人" to radHito,
    "子" to radKo,
    "女" to radOnna,
    "男" to (place(radTa, 14f, 8f, 86f, 52f) + place(radChikara, 14f, 48f, 86f, 94f)),
    "父" to listOf("M34,16 L14,40", "M66,16 L86,40", "M64,42 Q48,70 16,88", "M36,42 Q56,70 86,88"),
    "母" to listOf("M28,16 L24,64 L82,66", "M28,18 L76,18 L70,86 L58,78", "M44,28 L54,40", "M44,52 L54,62", "M10,46 L90,46"),
    "友" to listOf("M14,32 L86,32", "M50,12 Q42,56 12,84", "M38,50 L74,50 Q62,74 28,88", "M36,58 Q56,76 88,88"),
    "口" to radKuchi,
    "目" to radMe,
    "耳" to radMimi,
    "手" to listOf("M74,14 L22,26", "M20,42 L80,42", "M12,62 L88,62", "M50,22 L50,90 L38,80"),
    "足" to (place(radKuchi, 24f, 10f, 76f, 42f) + listOf("M50,42 L50,82", "M50,60 L78,60", "M30,52 Q26,74 14,88", "M26,70 Q50,84 88,88")),
    "力" to radChikara,
    "大" to listOf("M14,40 L86,40", "M50,12 Q46,60 14,88", "M50,40 Q66,68 88,88"),
    "小" to listOf("M50,12 L50,88 L36,78", "M28,36 L14,68", "M72,36 L88,68"),
    "中" to (place(radKuchi, 16f, 24f, 84f, 68f) + listOf("M50,10 L50,92")),
    "上" to listOf("M50,14 L50,82", "M50,46 L80,46", "M14,82 L86,82"),
    "下" to listOf("M14,20 L86,20", "M50,20 L50,88", "M54,42 L78,58"),
    "左" to listOf("M14,32 L86,32", "M48,12 Q40,56 14,86", "M36,56 L80,56", "M58,56 L58,86", "M26,86 L88,86"),
    "右" to listOf("M50,12 Q40,54 14,82", "M14,34 L86,34", "M36,52 L36,88", "M36,54 L80,54 L78,86", "M38,84 L78,84"),
    "前" to (listOf("M30,10 L40,22", "M68,10 L58,22", "M12,28 L88,28") + place(radTsuki, 14f, 34f, 46f, 92f) + place(radRitto, 54f, 34f, 88f, 92f)),
    "後" to (place(radGyou, 6f, 10f, 36f, 92f) + listOf("M62,10 L44,32 L64,34", "M74,22 L42,50 L78,48", "M74,40 L84,54", "M58,52 L42,72", "M56,58 L78,58 Q66,78 40,90", "M52,66 Q66,80 90,90")),
    "外" to listOf("M32,14 Q22,38 12,52", "M28,26 L48,26 Q42,64 14,86", "M24,46 L38,56", "M62,12 L62,92", "M62,42 L88,58"),
    "国" to (listOf("M14,14 L14,88", "M14,16 L86,16 L86,88") + place(radTama, 24f, 24f, 76f, 76f) + listOf("M14,84 L86,84")),
    "高" to (listOf("M50,8 L50,20", "M14,22 L86,22") + place(radKuchi, 28f, 24f, 72f, 46f) + listOf("M18,52 L18,90", "M18,54 L82,54 L82,90 L72,82") + place(radKuchi, 32f, 60f, 68f, 82f)),
    "安" to (place(radUkanmuri, 10f, 6f, 90f, 40f) + place(radOnna, 14f, 34f, 86f, 92f)),
    "新" to (place(radTatsu, 6f, 8f, 48f, 48f) + place(radKi, 6f, 46f, 48f, 92f) + place(radOno, 50f, 12f, 94f, 92f)),
    "古" to (listOf("M14,32 L86,32", "M50,10 L50,52") + place(radKuchi, 22f, 50f, 78f, 92f)),
    "長" to listOf("M28,16 L28,62", "M28,18 L76,18", "M28,32 L72,32", "M28,46 L72,46", "M12,62 L88,62", "M30,62 L30,90 L52,80", "M74,64 L58,74", "M48,64 Q64,80 88,90"),
    "白" to radShiro,
    "見" to radMiru,
    "聞" to (place(radMon, 8f, 8f, 92f, 94f) + place(radMimi, 24f, 34f, 76f, 86f)),
    "読" to (place(radGonben, 6f, 10f, 40f, 92f) + listOf("M46,24 L90,24", "M68,10 L68,38", "M50,38 L86,38", "M44,48 L40,62", "M44,48 L90,48 L82,60", "M58,62 Q54,82 40,92", "M72,62 L72,86 Q72,90 90,90 L92,78")),
    "書" to (listOf("M22,22 L76,22 L72,44", "M12,34 L88,34", "M22,44 L76,44", "M24,54 L76,54", "M14,64 L86,64", "M50,10 L50,64") + place(radHi, 24f, 66f, 76f, 96f)),
    "話" to (place(radGonben, 6f, 10f, 40f, 92f) + listOf("M84,14 L46,28", "M44,44 L92,44", "M68,24 L68,60") + place(radKuchi, 46f, 60f, 90f, 94f)),
    "食" to radShoku,
    "飲" to (listOf("M26,10 Q16,28 8,42", "M26,16 L44,28", "M26,30 L26,38", "M14,38 L40,38 L38,60", "M14,49 L38,49", "M14,60 L38,60", "M14,38 L14,90 L32,80", "M38,64 L26,74") + listOf("M62,12 Q54,34 46,48", "M58,32 L88,32 L78,48", "M66,42 Q62,74 44,90", "M66,58 Q76,78 92,90")),
    "買" to (listOf("M18,14 L22,38", "M18,16 L82,16 L78,38", "M40,16 L40,38", "M60,16 L60,38", "M22,38 L78,38") + place(radKai, 14f, 42f, 86f, 96f)),
    "行" to (place(radGyou, 8f, 12f, 44f, 92f) + listOf("M50,24 L86,24", "M46,48 L92,48", "M72,48 L72,90 L58,80")),
    "来" to listOf("M18,24 L82,24", "M28,32 L38,48", "M74,30 L62,48", "M12,56 L88,56", "M50,10 L50,92", "M50,56 Q34,76 14,88", "M50,56 Q66,76 88,88"),
    "休" to (place(radNinben, 6f, 10f, 38f, 92f) + place(radKi, 36f, 10f, 94f, 92f)),
    "車" to radKuruma,
    "電" to (place(radAme, 10f, 6f, 90f, 52f) + listOf("M24,54 L24,78", "M24,56 L76,56 L76,78", "M24,67 L76,67", "M24,78 L76,78", "M50,48 L50,86 Q50,92 84,92 L86,80")),
    "駅" to (place(radUma, 6f, 10f, 48f, 92f) + listOf("M54,18 L86,18 L84,46", "M54,46 L84,46", "M54,18 L54,60 Q52,78 44,90", "M64,46 Q74,72 94,90")),
    "名" to (listOf("M44,10 Q32,32 16,44", "M38,20 L74,20 Q60,48 16,64", "M32,34 L48,46") + place(radKuchi, 30f, 56f, 84f, 94f)),
    "何" to (place(radNinben, 6f, 10f, 36f, 92f) + listOf("M36,22 L92,22") + place(radKuchi, 38f, 38f, 70f, 74f) + listOf("M82,22 L82,90 L68,80")),
  )
}
