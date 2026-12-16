package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.CoralLight
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldDark
import com.example.ui.theme.SunnyGoldLight

@Composable
fun PlayfulBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
  val bg = MaterialTheme.colorScheme.background
  val dotColorA = CoralLight.copy(alpha = 0.55f)
  val dotColorB = SkyLight.copy(alpha = 0.55f)
  val dotColorC = SunnyGoldLight.copy(alpha = 0.65f)
  val dotColorD = MintLight.copy(alpha = 0.55f)

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(bg)
        .drawBehind {
          // Subtle storybook floating pastel bubbles & sakura-inspired shapes
          drawCircle(color = dotColorA, radius = 90.dp.toPx(), center = Offset(size.width * 0.92f, 80.dp.toPx()))
          drawCircle(color = dotColorB, radius = 65.dp.toPx(), center = Offset(size.width * 0.08f, 190.dp.toPx()))
          drawCircle(color = dotColorC, radius = 50.dp.toPx(), center = Offset(size.width * 0.85f, size.height * 0.48f))
          drawCircle(color = dotColorD, radius = 110.dp.toPx(), center = Offset(size.width * 0.12f, size.height * 0.82f))
        }
  ) {
    content()
  }
}

@Composable
fun ToyCard(
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  lipColor: Color = MaterialTheme.colorScheme.outline,
  cornerRadius: Dp = 24.dp,
  onClick: (() -> Unit)? = null,
  testTag: String? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && onClick != null) 0.97f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "toyCardScale",
    )

  val baseModifier =
    modifier
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)

  Box(modifier = baseModifier) {
    // 3D toy bottom lip
    Box(
      modifier =
        Modifier.matchParentSize()
          .padding(top = 4.dp)
          .clip(RoundedCornerShape(cornerRadius))
          .background(lipColor)
    )
    Surface(
      modifier =
        Modifier.fillMaxWidth()
          .padding(bottom = 4.dp)
          .clip(RoundedCornerShape(cornerRadius))
          .then(
            if (onClick != null) {
              Modifier.clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                role = Role.Button,
                onClick = onClick,
              )
            } else {
              Modifier
            }
          ),
      shape = RoundedCornerShape(cornerRadius),
      color = containerColor,
      border = BorderStroke(1.5.dp, lipColor.copy(alpha = 0.6f)),
    ) {
      Column(content = content)
    }
  }
}

@Composable
fun ToyButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.primary,
  contentColor: Color = Color.White,
  icon: ImageVector? = null,
  enabled: Boolean = true,
  testTag: String = "toy_button",
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    modifier = modifier.height(52.dp).minimumInteractiveComponentSize().testTag(testTag),
    shape = RoundedCornerShape(20.dp),
    colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor),
    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 1.dp),
  ) {
    if (icon != null) {
      Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
      Spacer(Modifier.width(8.dp))
    }
    Text(text = text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
  }
}

@Composable
fun StarCounterChip(stars: Int, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier.testTag("star_counter_chip"),
    shape = RoundedCornerShape(50),
    color = SunnyGoldLight,
    border = BorderStroke(2.dp, SunnyGold),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Star,
        contentDescription = "Bintang",
        tint = SunnyGoldDark,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = "$stars",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = SunnyGoldDark,
      )
    }
  }
}

@Composable
fun SpeakAudioButton(
  onClick: () -> Unit,
  accentColor: Color,
  modifier: Modifier = Modifier,
  testTag: String = "speak_audio_button",
) {
  Surface(
    modifier = modifier.size(48.dp).minimumInteractiveComponentSize().testTag(testTag),
    shape = CircleShape,
    color = accentColor.copy(alpha = 0.14f),
    border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.4f)),
  ) {
    IconButton(onClick = onClick) {
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
        contentDescription = "Dengarkan pengucapan",
        tint = accentColor,
      )
    }
  }
}

@Composable
fun LevelBadge(text: String, bgColor: Color, textColor: Color, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = bgColor,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      color = textColor,
      fontWeight = FontWeight.ExtraBold,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}
