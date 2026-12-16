package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

data class StrokePoint(val x: Float, val y: Float)

data class StrokeMatchResult(
  val scorePercent: Int,
  val coveragePercent: Int,
  val precisionPercent: Int,
  val userStrokeCount: Int,
  val referenceStrokeCount: Int,
  val passed: Boolean,
  val feedbackTitle: String,
  val feedbackDetail: String,
)

data class ParsedKanjiStroke(
  val path: Path,
  val startPoint: Offset,
  val tangentAngleRad: Float,
  val length: Float,
)

object KanjiStrokeEngine {

  /**
   * Parses a compact SVG path string in normalized 0..100 coordinates into a Compose [Path],
   * supporting M, L, H, V, Q, C, Z commands (absolute coordinates).
   */
  fun parseNormalizedPath(pathData: String): Path {
    val path = Path()
    val tokens = tokenize(pathData)
    var i = 0
    var currentCmd = 'M'
    var lastX = 0f
    var lastY = 0f

    while (i < tokens.size) {
      val token = tokens[i]
      if (token.length == 1 && token[0].isLetter()) {
        currentCmd = token[0]
        i++
        if (currentCmd == 'Z' || currentCmd == 'z') {
          path.close()
          continue
        }
      }

      when (currentCmd) {
        'M' -> {
          if (i + 1 < tokens.size) {
            val x = tokens[i].toFloatOrNull() ?: 0f
            val y = tokens[i + 1].toFloatOrNull() ?: 0f
            path.moveTo(x, y)
            lastX = x
            lastY = y
            i += 2
            currentCmd = 'L'
          } else i++
        }
        'L' -> {
          if (i + 1 < tokens.size) {
            val x = tokens[i].toFloatOrNull() ?: lastX
            val y = tokens[i + 1].toFloatOrNull() ?: lastY
            path.lineTo(x, y)
            lastX = x
            lastY = y
            i += 2
          } else i++
        }
        'H' -> {
          val x = tokens[i].toFloatOrNull() ?: lastX
          path.lineTo(x, lastY)
          lastX = x
          i++
        }
        'V' -> {
          val y = tokens[i].toFloatOrNull() ?: lastY
          path.lineTo(lastX, y)
          lastY = y
          i++
        }
        'Q' -> {
          if (i + 3 < tokens.size) {
            val cx = tokens[i].toFloatOrNull() ?: lastX
            val cy = tokens[i + 1].toFloatOrNull() ?: lastY
            val x = tokens[i + 2].toFloatOrNull() ?: lastX
            val y = tokens[i + 3].toFloatOrNull() ?: lastY
            path.quadraticTo(cx, cy, x, y)
            lastX = x
            lastY = y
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
            path.cubicTo(c1x, c1y, c2x, c2y, x, y)
            lastX = x
            lastY = y
            i += 6
          } else i++
        }
        else -> i++
      }
    }
    return path
  }

  /**
   * Scales a list of normalized 0..100 SVG path strings into the target square area
   * defined by [topLeft] and [sideLength], then measures start points and initial tangent angles.
   */
  fun buildScaledStrokes(
    strokePaths: List<String>,
    topLeft: Offset,
    sideLength: Float,
  ): List<ParsedKanjiStroke> {
    if (strokePaths.isEmpty() || sideLength <= 0f) return emptyList()
    val scale = sideLength / 100f
    val measure = PathMeasure()

    return strokePaths.map { raw ->
      val scaled = scalePathData(raw, topLeft.x, topLeft.y, scale)
      val path = parseNormalizedPath(scaled)
      measure.setPath(path, false)
      val length = measure.length
      val start = if (length > 0f) measure.getPosition(0f) else topLeft
      val tangent =
        if (length > 1f) measure.getTangent(minOf(2f, length * 0.1f))
        else Offset(1f, 0f)
      val angle = atan2(tangent.y, tangent.x)
      ParsedKanjiStroke(
        path = path,
        startPoint = start,
        tangentAngleRad = angle,
        length = length,
      )
    }
  }

  /**
   * Transforms a normalized 0..100 path string into sub-box [x0..x1, y0..y1] within 0..100 space.
   */
  fun placePathInBox(
    pathData: String,
    x0: Float,
    y0: Float,
    x1: Float,
    y1: Float,
  ): String {
    val w = (x1 - x0) / 100f
    val h = (y1 - y0) / 100f
    return transformPathCoords(pathData) { x, y -> (x0 + x * w) to (y0 + y * h) }
  }

  private fun scalePathData(pathData: String, ox: Float, oy: Float, scale: Float): String {
    return transformPathCoords(pathData) { x, y -> (ox + x * scale) to (oy + y * scale) }
  }

  private fun transformPathCoords(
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
            sb.append(formatNum(tx)).append(',').append(formatNum(ty)).append(' ')
            i += 2
            if (cmd == 'M') cmd = 'L'
          } else i++
        }
        'H' -> {
          val x = tokens[i].toFloatOrNull() ?: lastX
          lastX = x
          val (tx, _) = transform(x, lastY)
          sb.append(formatNum(tx)).append(' ')
          i++
        }
        'V' -> {
          val y = tokens[i].toFloatOrNull() ?: lastY
          lastY = y
          val (_, ty) = transform(lastX, y)
          sb.append(formatNum(ty)).append(' ')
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
            sb.append(formatNum(tcx)).append(',').append(formatNum(tcy)).append(' ')
              .append(formatNum(tx)).append(',').append(formatNum(ty)).append(' ')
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
            sb.append(formatNum(t1x)).append(',').append(formatNum(t1y)).append(' ')
              .append(formatNum(t2x)).append(',').append(formatNum(t2y)).append(' ')
              .append(formatNum(tx)).append(',').append(formatNum(ty)).append(' ')
            i += 6
          } else i++
        }
        else -> i++
      }
    }
    return sb.toString().trim()
  }

  private fun formatNum(v: Float): String {
    val rounded = kotlin.math.round(v * 10f) / 10f
    return if (rounded % 1f == 0f) rounded.toInt().toString() else rounded.toString()
  }

  private fun tokenize(input: String): List<String> {
    val result = mutableListOf<String>()
    val buf = StringBuilder()
    for (ch in input) {
      when {
        ch.isLetter() -> {
          if (buf.isNotEmpty()) {
            result.add(buf.toString())
            buf.clear()
          }
          result.add(ch.toString())
        }
        ch == ',' || ch.isWhitespace() -> {
          if (buf.isNotEmpty()) {
            result.add(buf.toString())
            buf.clear()
          }
        }
        ch == '-' && buf.isNotEmpty() -> {
          result.add(buf.toString())
          buf.clear()
          buf.append(ch)
        }
        else -> buf.append(ch)
      }
    }
    if (buf.isNotEmpty()) result.add(buf.toString())
    return result
  }

  /**
   * Samples an SVG path string in normalized 0..100 coordinates into equidistant [StrokePoint]s
   * using pure Kotlin math (safe for both Compose UI and JVM unit tests).
   */
  fun sampleNormalizedPathPoints(pathData: String, targetCount: Int = 20): List<StrokePoint> {
    val rawPoints = mutableListOf<StrokePoint>()
    val tokens = tokenize(pathData)
    var i = 0
    var currentCmd = 'M'
    var lastX = 0f
    var lastY = 0f
    var startX = 0f
    var startY = 0f

    while (i < tokens.size) {
      val token = tokens[i]
      if (token.length == 1 && token[0].isLetter()) {
        currentCmd = token[0]
        i++
        if (currentCmd == 'Z' || currentCmd == 'z') {
          if (rawPoints.isNotEmpty()) {
            appendLineSamples(rawPoints, lastX, lastY, startX, startY, steps = 8)
            lastX = startX
            lastY = startY
          }
          continue
        }
      }

      when (currentCmd) {
        'M' -> {
          if (i + 1 < tokens.size) {
            val x = tokens[i].toFloatOrNull() ?: 0f
            val y = tokens[i + 1].toFloatOrNull() ?: 0f
            lastX = x
            lastY = y
            startX = x
            startY = y
            rawPoints.add(StrokePoint(x, y))
            i += 2
            currentCmd = 'L'
          } else i++
        }
        'L' -> {
          if (i + 1 < tokens.size) {
            val x = tokens[i].toFloatOrNull() ?: lastX
            val y = tokens[i + 1].toFloatOrNull() ?: lastY
            appendLineSamples(rawPoints, lastX, lastY, x, y, steps = 8)
            lastX = x
            lastY = y
            i += 2
          } else i++
        }
        'H' -> {
          val x = tokens[i].toFloatOrNull() ?: lastX
          appendLineSamples(rawPoints, lastX, lastY, x, lastY, steps = 8)
          lastX = x
          i++
        }
        'V' -> {
          val y = tokens[i].toFloatOrNull() ?: lastY
          appendLineSamples(rawPoints, lastX, lastY, lastX, y, steps = 8)
          lastY = y
          i++
        }
        'Q' -> {
          if (i + 3 < tokens.size) {
            val cx = tokens[i].toFloatOrNull() ?: lastX
            val cy = tokens[i + 1].toFloatOrNull() ?: lastY
            val x = tokens[i + 2].toFloatOrNull() ?: lastX
            val y = tokens[i + 3].toFloatOrNull() ?: lastY
            for (step in 1..10) {
              val t = step / 10f
              val u = 1f - t
              val px = u * u * lastX + 2f * u * t * cx + t * t * x
              val py = u * u * lastY + 2f * u * t * cy + t * t * y
              rawPoints.add(StrokePoint(px, py))
            }
            lastX = x
            lastY = y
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
            for (step in 1..12) {
              val t = step / 12f
              val u = 1f - t
              val px =
                u * u * u * lastX +
                  3f * u * u * t * c1x +
                  3f * u * t * t * c2x +
                  t * t * t * x
              val py =
                u * u * u * lastY +
                  3f * u * u * t * c1y +
                  3f * u * t * t * c2y +
                  t * t * t * y
              rawPoints.add(StrokePoint(px, py))
            }
            lastX = x
            lastY = y
            i += 6
          } else i++
        }
        else -> i++
      }
    }

    return resamplePoints(rawPoints, targetCount)
  }

  private fun appendLineSamples(
    out: MutableList<StrokePoint>,
    x0: Float,
    y0: Float,
    x1: Float,
    y1: Float,
    steps: Int,
  ) {
    for (s in 1..steps) {
      val t = s / steps.toFloat()
      out.add(StrokePoint(x0 + (x1 - x0) * t, y0 + (y1 - y0) * t))
    }
  }

  fun resamplePoints(points: List<StrokePoint>, targetCount: Int = 20): List<StrokePoint> {
    if (points.isEmpty()) return emptyList()
    if (points.size == 1 || targetCount <= 1) return listOf(points.first())

    val cumDist = FloatArray(points.size)
    var total = 0f
    for (idx in 1 until points.size) {
      total += hypot(points[idx].x - points[idx - 1].x, points[idx].y - points[idx - 1].y)
      cumDist[idx] = total
    }
    if (total <= 0.001f) return List(targetCount) { points.first() }

    val resampled = ArrayList<StrokePoint>(targetCount)
    var segIdx = 0
    for (k in 0 until targetCount) {
      val targetDist = (k.toFloat() / (targetCount - 1)) * total
      while (segIdx < points.size - 2 && cumDist[segIdx + 1] < targetDist) {
        segIdx++
      }
      val d0 = cumDist[segIdx]
      val d1 = cumDist[segIdx + 1]
      val span = (d1 - d0).coerceAtLeast(0.0001f)
      val t = ((targetDist - d0) / span).coerceIn(0f, 1f)
      val p0 = points[segIdx]
      val p1 = points[segIdx + 1]
      resampled.add(StrokePoint(p0.x + (p1.x - p0.x) * t, p0.y + (p1.y - p0.y) * t))
    }
    return resampled
  }
}

object KanjiStrokeMatcher {
  private const val PASS_THRESHOLD_PERCENT = 60

  fun evaluate(
    userStrokes: List<List<StrokePoint>>,
    referenceStrokePaths: List<String>,
  ): StrokeMatchResult {
    val cleanUserStrokes = userStrokes.filter { it.isNotEmpty() }
    val refCount = referenceStrokePaths.size
    val userCount = cleanUserStrokes.size

    if (cleanUserStrokes.isEmpty() || referenceStrokePaths.isEmpty()) {
      return StrokeMatchResult(
        scorePercent = 0,
        coveragePercent = 0,
        precisionPercent = 0,
        userStrokeCount = userCount,
        referenceStrokeCount = refCount,
        passed = false,
        feedbackTitle = "Kanvas Masih Kosong",
        feedbackDetail = "Tulis dulu bentuk kanjinya sebelum mencocokkan.",
      )
    }

    val sampledUserStrokes = cleanUserStrokes.map { KanjiStrokeEngine.resamplePoints(it, 20) }
    val sampledRefStrokes =
      referenceStrokePaths.map { KanjiStrokeEngine.sampleNormalizedPathPoints(it, 20) }

    val allUserPoints = sampledUserStrokes.flatten()
    val allRefPoints = sampledRefStrokes.flatten()

    if (allUserPoints.isEmpty() || allRefPoints.isEmpty()) {
      return StrokeMatchResult(
        scorePercent = 0,
        coveragePercent = 0,
        precisionPercent = 0,
        userStrokeCount = userCount,
        referenceStrokeCount = refCount,
        passed = false,
        feedbackTitle = "Belum Terbaca",
        feedbackDetail = "Coba tulis lebih jelas di dalam kotak panduan.",
      )
    }

    val coverage = averageCloseness(source = allRefPoints, target = allUserPoints)
    val precision = averageCloseness(source = allUserPoints, target = allRefPoints)

    val strokeDiff = abs(userCount - refCount)
    val strokeCountScore = max(0f, 1f - strokeDiff.toFloat() / max(2, refCount))

    val rawScore = coverage * 0.45f + precision * 0.35f + strokeCountScore * 0.20f
    val scorePercent = (rawScore * 100f).roundToInt().coerceIn(0, 100)
    val coveragePercent = (coverage * 100f).roundToInt().coerceIn(0, 100)
    val precisionPercent = (precision * 100f).roundToInt().coerceIn(0, 100)
    val passed = scorePercent >= PASS_THRESHOLD_PERCENT

    val (title, detail) =
      when {
        scorePercent >= 85 ->
          "Sugoi! Sangat Mirip ✨" to
            "Bentuk dan proporsi goresan sudah sangat tepat ($userCount/$refCount goresan)."
        scorePercent >= 60 ->
          "Bagus! Sudah Mendekati ✓" to
            "Bentuk dasar tepat ($userCount/$refCount goresan). Bandingkan detail dengan overlay!"
        else ->
          "Yuk Latih Lagi 💪" to
            "Goresanmu ($userCount/$refCount) masih berbeda dari bentuk asli. Lihat overlay untuk mencocokkan."
      }

    return StrokeMatchResult(
      scorePercent = scorePercent,
      coveragePercent = coveragePercent,
      precisionPercent = precisionPercent,
      userStrokeCount = userCount,
      referenceStrokeCount = refCount,
      passed = passed,
      feedbackTitle = title,
      feedbackDetail = detail,
    )
  }

  private fun averageCloseness(source: List<StrokePoint>, target: List<StrokePoint>): Float {
    var sum = 0f
    for (s in source) {
      var minDist = Float.MAX_VALUE
      for (t in target) {
        val d = hypot(s.x - t.x, s.y - t.y)
        if (d < minDist) minDist = d
      }
      val closeness =
        if (minDist <= 6f) {
          1f
        } else {
          val delta = (minDist - 6f) / 14f
          exp(-(delta * delta))
        }
      sum += closeness
    }
    return (sum / source.size).coerceIn(0f, 1f)
  }
}
