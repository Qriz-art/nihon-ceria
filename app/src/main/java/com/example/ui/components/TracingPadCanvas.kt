package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldDark
import com.example.ui.theme.SunnyGoldLight
import com.example.ui.theme.TangerineLight
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

/**
 * Finger strokes stored in normalized 0..100 coordinates relative to the centered guide square,
 * keeping drawings aligned when switching between inline mode and fullscreen mode.
 */
private data class NormalizedDrawStroke(
  val points: List<Offset>,
  val color: Color,
)

@Composable
fun TracingPadCanvas(
  guideCharacter: String,
  modifier: Modifier = Modifier,
  strokePaths: List<String> = emptyList(),
  accentColor: Color = CoralPrimary,
) {
  val strokes = remember(guideCharacter) { mutableStateListOf<NormalizedDrawStroke>() }
  var currentPoints by remember(guideCharacter) { mutableStateOf<List<Offset>>(emptyList()) }
  val palette = listOf(CoralPrimary, SkyPrimary, MintPrimary, BerryPrimary, InkDark)
  var selectedColor by remember { mutableStateOf(CoralPrimary) }

  var showStrokeGuide by remember { mutableStateOf(true) }
  var isPlayingExample by remember(guideCharacter) { mutableStateOf(false) }
  var activeAnimIndex by remember(guideCharacter) { mutableIntStateOf(-1) }
  val animProgress = remember(guideCharacter) { Animatable(0f) }
  var isFullscreen by remember(guideCharacter) { mutableStateOf(false) }

  LaunchedEffect(isPlayingExample, guideCharacter, strokePaths) {
    if (!isPlayingExample || strokePaths.isEmpty()) {
      activeAnimIndex = -1
      animProgress.snapTo(0f)
      return@LaunchedEffect
    }
    for (idx in strokePaths.indices) {
      activeAnimIndex = idx
      animProgress.snapTo(0f)
      animProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 520, easing = LinearEasing),
      )
      delay(150L)
    }
    delay(450L)
    isPlayingExample = false
    activeAnimIndex = -1
  }

  val onClearBoard: () -> Unit = {
    strokes.clear()
    currentPoints = emptyList()
  }

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    // Header Row: Title + Clear Button
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.weight(1f),
      ) {
        Text(
          text = "Papan Tulis (Coba Tiru!)",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (isPlayingExample && activeAnimIndex >= 0 && strokePaths.isNotEmpty()) {
          Surface(
            shape = RoundedCornerShape(50),
            color = accentColor.copy(alpha = 0.14f),
          ) {
            Text(
              text = "${activeAnimIndex + 1}/${strokePaths.size}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = accentColor,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }

      ClearBoardButton(onClick = onClearBoard, testTag = "clear_tracing_pad_button")
    }

    // Stroke Guide Controls: Putar Contoh + Saklar Panduan
    if (strokePaths.isNotEmpty()) {
      StrokeGuideControlRow(
        isPlayingExample = isPlayingExample,
        showStrokeGuide = showStrokeGuide,
        accentColor = accentColor,
        onTogglePlay = { isPlayingExample = !isPlayingExample },
        onToggleGuide = { showStrokeGuide = it },
      )

      if (showStrokeGuide) {
        Text(
          text = "Mulai coretan dari angka ① lalu ikuti arah panah",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Larger Inline Chalkboard Box (288.dp) with Top-Right Expand Button
    ChalkboardSurface(
      guideCharacter = guideCharacter,
      strokePaths = strokePaths,
      accentColor = accentColor,
      showStrokeGuide = showStrokeGuide,
      isPlayingExample = isPlayingExample,
      activeAnimIndex = activeAnimIndex,
      animProgress = animProgress.value,
      strokes = strokes,
      currentPoints = currentPoints,
      selectedColor = selectedColor,
      guideFraction = 0.80f,
      onStartDraw = { normPoint -> currentPoints = listOf(normPoint) },
      onMoveDraw = { normPoint -> currentPoints = currentPoints + normPoint },
      onEndDraw = {
        if (currentPoints.isNotEmpty()) {
          strokes.add(NormalizedDrawStroke(currentPoints, selectedColor))
          currentPoints = emptyList()
        }
      },
      onCancelDraw = { currentPoints = emptyList() },
      topRightAction = {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
          border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.45f)),
          shadowElevation = 3.dp,
          modifier =
            Modifier.padding(10.dp)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(14.dp))
              .clickable { isFullscreen = true }
              .testTag("expand_tracing_pad_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Fullscreen,
              contentDescription = "Perbesar papan tulis ke layar penuh",
              tint = accentColor,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "Perbesar",
              style = MaterialTheme.typography.labelMedium,
              color = accentColor,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      },
      modifier = Modifier.fillMaxWidth().height(288.dp),
    )

    // Crayon Color Picker
    CrayonColorPickerRow(
      palette = palette,
      selectedColor = selectedColor,
      onSelectColor = { selectedColor = it },
    )
  }

  // Edge-to-Edge Fullscreen Writing Dialog
  if (isFullscreen) {
    Dialog(
      onDismissRequest = { isFullscreen = false },
      properties =
        DialogProperties(
          usePlatformDefaultWidth = false,
          decorFitsSystemWindows = false,
        ),
    ) {
      Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
      ) {
        Column(
          modifier =
            Modifier.fillMaxSize()
              .windowInsetsPadding(WindowInsets.safeDrawing)
              .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Fullscreen Top Bar
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier =
                Modifier.size(46.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(accentColor.copy(alpha = 0.14f))
                  .border(1.5.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = guideCharacter,
                fontSize = if (guideCharacter.length > 1) 18.sp else 26.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor,
              )
            }

            Column(modifier = Modifier.weight(1f)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = "Papan Tulis Penuh",
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onBackground,
                )
                if (isPlayingExample && activeAnimIndex >= 0 && strokePaths.isNotEmpty()) {
                  Surface(
                    shape = RoundedCornerShape(50),
                    color = accentColor.copy(alpha = 0.14f),
                  ) {
                    Text(
                      text = "${activeAnimIndex + 1}/${strokePaths.size}",
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = accentColor,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }
              }
              if (strokePaths.isNotEmpty() && showStrokeGuide) {
                Text(
                  text = "Mulai coretan dari angka ① lalu ikuti panah",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { isFullscreen = false }
                  .testTag("close_fullscreen_tracing_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.FullscreenExit,
                  contentDescription = "Tutup mode layar penuh",
                  tint = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "Tutup",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }

          // Controls Row: Putar Contoh, Panduan Switch, and Hapus
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            if (strokePaths.isNotEmpty()) {
              Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                PlayExampleButton(
                  isPlaying = isPlayingExample,
                  accentColor = accentColor,
                  onClick = { isPlayingExample = !isPlayingExample },
                )
                GuideSwitchPill(
                  checked = showStrokeGuide,
                  onCheckedChange = { showStrokeGuide = it },
                )
              }
            } else {
              Text(
                text = "Tulis huruf sebesar mungkin!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
              )
            }

            ClearBoardButton(onClick = onClearBoard, testTag = "clear_fullscreen_tracing_button")
          }

          // Huge Flexible Chalkboard Canvas
          ChalkboardSurface(
            guideCharacter = guideCharacter,
            strokePaths = strokePaths,
            accentColor = accentColor,
            showStrokeGuide = showStrokeGuide,
            isPlayingExample = isPlayingExample,
            activeAnimIndex = activeAnimIndex,
            animProgress = animProgress.value,
            strokes = strokes,
            currentPoints = currentPoints,
            selectedColor = selectedColor,
            guideFraction = 0.86f,
            onStartDraw = { normPoint -> currentPoints = listOf(normPoint) },
            onMoveDraw = { normPoint -> currentPoints = currentPoints + normPoint },
            onEndDraw = {
              if (currentPoints.isNotEmpty()) {
                strokes.add(NormalizedDrawStroke(currentPoints, selectedColor))
                currentPoints = emptyList()
              }
            },
            onCancelDraw = { currentPoints = emptyList() },
            topRightAction = {
              Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                shadowElevation = 2.dp,
                modifier =
                  Modifier.padding(10.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { isFullscreen = false },
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Perkecil papan tulis",
                    tint = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            },
            modifier = Modifier.weight(1f).fillMaxWidth(),
          )

          // Crayon Picker Row
          CrayonColorPickerRow(
            palette = palette,
            selectedColor = selectedColor,
            onSelectColor = { selectedColor = it },
          )
        }
      }
    }
  }
}

@Composable
private fun ChalkboardSurface(
  guideCharacter: String,
  strokePaths: List<String>,
  accentColor: Color,
  showStrokeGuide: Boolean,
  isPlayingExample: Boolean,
  activeAnimIndex: Int,
  animProgress: Float,
  strokes: List<NormalizedDrawStroke>,
  currentPoints: List<Offset>,
  selectedColor: Color,
  guideFraction: Float,
  onStartDraw: (Offset) -> Unit,
  onMoveDraw: (Offset) -> Unit,
  onEndDraw: () -> Unit,
  onCancelDraw: () -> Unit,
  modifier: Modifier = Modifier,
  topRightAction: (@Composable () -> Unit)? = null,
) {
  var canvasSize by remember { mutableStateOf(IntSize.Zero) }
  val textMeasurer = rememberTextMeasurer()
  val pathMeasure = remember { PathMeasure() }
  val partialPath = remember { Path() }

  val sidePx =
    if (canvasSize.width > 0 && canvasSize.height > 0) {
      minOf(canvasSize.width, canvasSize.height) * guideFraction
    } else 0f
  val boxLeft = (canvasSize.width - sidePx) / 2f
  val boxTop = (canvasSize.height - sidePx) / 2f

  val parsedStrokes =
    remember(strokePaths, canvasSize, guideFraction) {
      if (strokePaths.isEmpty() || sidePx <= 0f) {
        emptyList()
      } else {
        KanjiStrokeEngine.buildScaledStrokes(strokePaths, Offset(boxLeft, boxTop), sidePx)
      }
    }

  val fallbackFontSize =
    with(LocalDensity.current) {
      if (sidePx > 0f) {
        val ratio = if (guideCharacter.length > 1) 0.46f else 0.72f
        (sidePx * ratio).toSp()
      } else {
        if (guideCharacter.length > 1) 108.sp else 136.sp
      }
    }

  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(24.dp))
        .background(Brush.verticalGradient(listOf(Color(0xFFFFFBF0), Color(0xFFFFF4DC))))
        .border(2.dp, SunnyGold, RoundedCornerShape(24.dp))
        .onSizeChanged { canvasSize = it }
        .testTag("tracing_canvas"),
    contentAlignment = Alignment.Center,
  ) {
    if (parsedStrokes.isEmpty()) {
      Text(
        text = guideCharacter,
        fontSize = fallbackFontSize,
        fontWeight = FontWeight.Bold,
        color = InkDark.copy(alpha = 0.12f),
        textAlign = TextAlign.Center,
      )
    }

    Canvas(
      modifier =
        Modifier.fillMaxSize().pointerInput(guideCharacter, selectedColor, sidePx, boxLeft, boxTop) {
          if (sidePx <= 0f) return@pointerInput
          fun toNorm(p: Offset): Offset =
            Offset(((p.x - boxLeft) / sidePx) * 100f, ((p.y - boxTop) / sidePx) * 100f)

          detectDragGestures(
            onDragStart = { offset -> onStartDraw(toNorm(offset)) },
            onDrag = { change, _ ->
              change.consume()
              onMoveDraw(toNorm(change.position))
            },
            onDragEnd = onEndDraw,
            onDragCancel = onCancelDraw,
          )
        }
    ) {
      val w = size.width
      val h = size.height
      val side = minOf(w, h) * guideFraction
      val left = (w - side) / 2f
      val top = (h - side) / 2f

      val gridColor = SunnyGoldDark.copy(alpha = 0.28f)
      val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
      drawLine(
        color = gridColor,
        start = Offset(w / 2f, 12f),
        end = Offset(w / 2f, h - 12f),
        strokeWidth = 2.5f,
        pathEffect = dash,
      )
      drawLine(
        color = gridColor,
        start = Offset(12f, h / 2f),
        end = Offset(w - 12f, h / 2f),
        strokeWidth = 2.5f,
        pathEffect = dash,
      )
      drawRect(
        color = gridColor.copy(alpha = 0.16f),
        topLeft = Offset(left, top),
        size = Size(side, side),
        style = Stroke(width = 2f, pathEffect = dash),
      )

      val templateStrokeWidth = (side * 0.044f).coerceIn(9.dp.toPx(), 16.dp.toPx())

      if (parsedStrokes.isNotEmpty()) {
        parsedStrokes.forEach { stroke ->
          drawPath(
            path = stroke.path,
            color = InkDark.copy(alpha = 0.14f),
            style =
              Stroke(width = templateStrokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
          )
        }

        if (isPlayingExample && activeAnimIndex in parsedStrokes.indices) {
          for (i in 0 until activeAnimIndex) {
            drawPath(
              path = parsedStrokes[i].path,
              color = accentColor.copy(alpha = 0.42f),
              style =
                Stroke(width = templateStrokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
          }
          val activeStroke = parsedStrokes[activeAnimIndex]
          pathMeasure.setPath(activeStroke.path, false)
          val stopDist = activeStroke.length * animProgress.coerceIn(0f, 1f)
          partialPath.reset()
          if (stopDist > 0f) {
            pathMeasure.getSegment(0f, stopDist, partialPath, true)
            drawPath(
              path = partialPath,
              color = accentColor,
              style =
                Stroke(
                  width = templateStrokeWidth * 1.12f,
                  cap = StrokeCap.Round,
                  join = StrokeJoin.Round,
                ),
            )
            val tip = pathMeasure.getPosition(stopDist)
            drawCircle(
              color = SunnyGold,
              radius = (templateStrokeWidth * 0.65f).coerceAtLeast(7.dp.toPx()),
              center = tip,
            )
          }
        }

        if (showStrokeGuide) {
          val manyStrokes = parsedStrokes.size > 10
          val scaleFactor = (side / 220.dp.toPx()).coerceIn(0.95f, 1.45f)
          parsedStrokes.forEachIndexed { idx, stroke ->
            val isCurrentAnim = isPlayingExample && idx == activeAnimIndex
            val isDoneAnim = isPlayingExample && idx < activeAnimIndex
            val alpha =
              when {
                !isPlayingExample -> 1f
                isCurrentAnim -> 1f
                isDoneAnim -> 0.48f
                else -> 0.34f
              }

            val badgeColor =
              when {
                isCurrentAnim -> CoralPrimary
                idx == 0 -> CoralPrimary
                else -> InkDark.copy(alpha = 0.88f)
              }

            val badgeRadius =
              when {
                isCurrentAnim -> 11.dp.toPx() * scaleFactor
                idx == 0 && !manyStrokes -> 10.dp.toPx() * scaleFactor
                manyStrokes -> 7.8.dp.toPx() * scaleFactor
                else -> 9.dp.toPx() * scaleFactor
              }

            if (!isPlayingExample || isCurrentAnim) {
              drawDirectionArrow(
                start = stroke.startPoint,
                angleRad = stroke.tangentAngleRad,
                offsetFromStart = badgeRadius + 2.dp.toPx(),
                arrowLength =
                  (if (isCurrentAnim) 15.dp.toPx()
                  else if (manyStrokes) 9.dp.toPx() else 12.dp.toPx()) * scaleFactor,
                color = badgeColor.copy(alpha = alpha * 0.9f),
              )
            }

            if (isCurrentAnim) {
              drawCircle(
                color = SunnyGold.copy(alpha = 0.45f),
                radius = badgeRadius + 5.dp.toPx(),
                center = stroke.startPoint,
              )
            }

            drawCircle(
              color = Color.White.copy(alpha = alpha),
              radius = badgeRadius + 1.6.dp.toPx(),
              center = stroke.startPoint,
            )
            drawCircle(
              color = badgeColor.copy(alpha = alpha),
              radius = badgeRadius,
              center = stroke.startPoint,
            )

            val labelText = "${idx + 1}"
            val fontSize =
              when {
                isCurrentAnim -> 11.sp
                manyStrokes && labelText.length > 1 -> 7.5.sp
                manyStrokes -> 8.5.sp
                labelText.length > 1 -> 9.sp
                else -> 10.5.sp
              }
            val measured =
              textMeasurer.measure(
                text = labelText,
                style =
                  TextStyle(
                    color = Color.White.copy(alpha = alpha),
                    fontSize = fontSize,
                    fontWeight = FontWeight.ExtraBold,
                  ),
              )
            drawText(
              textLayoutResult = measured,
              topLeft =
                Offset(
                  x = stroke.startPoint.x - measured.size.width / 2f,
                  y = stroke.startPoint.y - measured.size.height / 2f,
                ),
            )
          }
        }
      }

      // Render User Finger Strokes (denormalized from 0..100 into current canvas square)
      fun fromNorm(norm: Offset): Offset =
        Offset(left + (norm.x / 100f) * side, top + (norm.y / 100f) * side)

      val userStrokeWidth = (side * 0.056f).coerceIn(12.dp.toPx(), 20.dp.toPx())
      val allStrokes =
        if (currentPoints.isNotEmpty()) strokes + NormalizedDrawStroke(currentPoints, selectedColor)
        else strokes

      allStrokes.forEach { stroke ->
        if (stroke.points.size == 1) {
          drawCircle(
            color = stroke.color,
            radius = userStrokeWidth / 2f,
            center = fromNorm(stroke.points.first()),
          )
        } else if (stroke.points.size > 1) {
          val path =
            Path().apply {
              val first = fromNorm(stroke.points.first())
              moveTo(first.x, first.y)
              for (i in 1 until stroke.points.size) {
                val pt = fromNorm(stroke.points[i])
                lineTo(pt.x, pt.y)
              }
            }
          drawPath(
            path = path,
            color = stroke.color,
            style =
              Stroke(width = userStrokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
          )
        }
      }
    }

    if (topRightAction != null) {
      Box(modifier = Modifier.align(Alignment.TopEnd)) { topRightAction() }
    }
  }
}

@Composable
private fun StrokeGuideControlRow(
  isPlayingExample: Boolean,
  showStrokeGuide: Boolean,
  accentColor: Color,
  onTogglePlay: () -> Unit,
  onToggleGuide: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    PlayExampleButton(
      isPlaying = isPlayingExample,
      accentColor = accentColor,
      onClick = onTogglePlay,
    )
    GuideSwitchPill(
      checked = showStrokeGuide,
      onCheckedChange = onToggleGuide,
    )
  }
}

@Composable
private fun PlayExampleButton(
  isPlaying: Boolean,
  accentColor: Color,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (isPlaying) CoralPrimary else accentColor,
    shadowElevation = 2.dp,
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .testTag("play_stroke_example_button"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
        contentDescription = if (isPlaying) "Hentikan contoh" else "Putar contoh coretan",
        tint = Color.White,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = if (isPlaying) "Hentikan" else "Putar Contoh",
        style = MaterialTheme.typography.labelLarge,
        color = Color.White,
      )
    }
  }
}

@Composable
private fun GuideSwitchPill(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (checked) SunnyGoldLight else MaterialTheme.colorScheme.surfaceVariant,
    border =
      BorderStroke(
        1.dp,
        if (checked) SunnyGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
      ),
  ) {
    Row(
      modifier =
        Modifier.clickable { onCheckedChange(!checked) }
          .padding(start = 12.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = "Panduan",
        style = MaterialTheme.typography.labelLarge,
        color = if (checked) SunnyGoldDark else MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors =
          SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = SunnyGoldDark,
          ),
        modifier = Modifier.testTag("toggle_stroke_guide_switch"),
      )
    }
  }
}

@Composable
private fun ClearBoardButton(onClick: () -> Unit, testTag: String) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = TangerineLight,
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.DeleteSweep,
        contentDescription = "Hapus papan tulis",
        tint = CoralPrimary,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = "Hapus",
        style = MaterialTheme.typography.labelMedium,
        color = CoralPrimary,
      )
    }
  }
}

@Composable
private fun CrayonColorPickerRow(
  palette: List<Color>,
  selectedColor: Color,
  onSelectColor: (Color) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
  ) {
    palette.forEachIndexed { idx, color ->
      val isSelected = selectedColor == color
      Box(
        modifier =
          Modifier.size(36.dp)
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(color)
            .border(
              width = if (isSelected) 3.dp else 1.5.dp,
              color = if (isSelected) Color.White else Color.Transparent,
              shape = CircleShape,
            )
            .clickable { onSelectColor(color) }
            .testTag("crayon_color_$idx")
      )
    }
  }
}

private fun DrawScope.drawDirectionArrow(
  start: Offset,
  angleRad: Float,
  offsetFromStart: Float,
  arrowLength: Float,
  color: Color,
) {
  val cosA = cos(angleRad)
  val sinA = sin(angleRad)
  val p0 = Offset(start.x + cosA * offsetFromStart, start.y + sinA * offsetFromStart)
  val tip = Offset(p0.x + cosA * arrowLength, p0.y + sinA * arrowLength)
  val strokeW = 2.4.dp.toPx()

  drawLine(
    color = color,
    start = p0,
    end = tip,
    strokeWidth = strokeW,
    cap = StrokeCap.Round,
  )

  val headLen = 5.5.dp.toPx()
  val spread = 0.58f
  val leftWing =
    Offset(
      tip.x - cos(angleRad - spread) * headLen,
      tip.y - sin(angleRad - spread) * headLen,
    )
  val rightWing =
    Offset(
      tip.x - cos(angleRad + spread) * headLen,
      tip.y - sin(angleRad + spread) * headLen,
    )
  drawLine(color = color, start = tip, end = leftWing, strokeWidth = strokeW, cap = StrokeCap.Round)
  drawLine(color = color, start = tip, end = rightWing, strokeWidth = strokeW, cap = StrokeCap.Round)
}
