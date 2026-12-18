package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.FlashcardDeckType
import com.example.data.model.FlashcardItem
import com.example.data.model.LevelFilter
import com.example.ui.FlashcardUiState
import com.example.ui.components.LevelBadge
import com.example.ui.components.SpeakAudioButton
import com.example.ui.components.ToyButton
import com.example.ui.components.ToyCard
import com.example.ui.theme.BerryDark
import com.example.ui.theme.BerryLight
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.CoralLight
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.IndigoLight
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.MintDark
import com.example.ui.theme.MintLight
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldDark
import com.example.ui.theme.SunnyGoldLight
import com.example.ui.theme.TangerineLight
import com.example.ui.theme.TangerinePrimary

@Composable
fun FlashcardScreen(
  state: FlashcardUiState,
  onSelectDeckType: (FlashcardDeckType) -> Unit,
  onSelectLevelFilter: (LevelFilter) -> Unit,
  onToggleUnmasteredOnly: () -> Unit,
  onShuffle: () -> Unit,
  onFlip: () -> Unit,
  onAnswer: (Boolean) -> Unit,
  onRestart: (Boolean) -> Unit,
  onSpeak: (String) -> Unit,
  modifier: Modifier = Modifier,
  showHeaderFilters: Boolean = true,
) {
  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (showHeaderFilters) {
        // Header + Shuffle
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "Flashcard Kanji & Kosakata",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "Ketuk kartu untuk melihat arti & contoh!",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = BerryLight,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            IconButton(
              onClick = onShuffle,
              modifier = Modifier.testTag("flashcard_shuffle_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Shuffle,
                contentDescription = "Acak kartu",
                tint = BerryPrimary,
              )
            }
          }
        }

        // Deck Type Filter (Semua, Kanji, Kosakata, Hiragana, Katakana)
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(end = 8.dp),
        ) {
          items(FlashcardDeckType.entries) { deck ->
            val selected = deck == state.deckType
            FilterChip(
              selected = selected,
              onClick = { onSelectDeckType(deck) },
              label = { Text(deck.label, style = MaterialTheme.typography.labelLarge) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = BerryPrimary,
                  selectedLabelColor = Color.White,
                ),
              modifier = Modifier.testTag("flashcard_deck_${deck.name.lowercase()}"),
            )
          }
        }

        // Level Filter + Belum Hafal Toggle
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          val allowedLevels =
            when (state.deckType) {
              FlashcardDeckType.HIRAGANA,
              FlashcardDeckType.KATAKANA -> listOf(LevelFilter.KANA)
              FlashcardDeckType.KANJI,
              FlashcardDeckType.VOCAB ->
                listOf(
                  LevelFilter.ALL,
                  LevelFilter.N5,
                  LevelFilter.N4,
                  LevelFilter.N3,
                  LevelFilter.N2,
                  LevelFilter.N1,
                )
              FlashcardDeckType.ALL -> LevelFilter.entries
            }

          items(allowedLevels) { level ->
            val selected = level == state.levelFilter
            FilterChip(
              selected = selected,
              onClick = { onSelectLevelFilter(level) },
              label = { Text(level.label, style = MaterialTheme.typography.labelMedium) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MintLight,
                  selectedLabelColor = MintDark,
                ),
              modifier = Modifier.testTag("flashcard_level_${level.name.lowercase()}"),
            )
          }

          item {
            FilterChip(
              selected = state.onlyUnmastered,
              onClick = onToggleUnmasteredOnly,
              label = { Text("Belum Hafal Saja", style = MaterialTheme.typography.labelMedium) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = SunnyGoldLight,
                  selectedLabelColor = SunnyGoldDark,
                ),
              modifier = Modifier.testTag("flashcard_unmastered_chip"),
            )
          }
        }
      }

      // Main Card Area
      if (state.cards.isEmpty()) {
        ToyCard(containerColor = SunnyGoldLight, lipColor = SunnyGold, cornerRadius = 28.dp) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_trophy_star),
              contentDescription = "Semua kartu sudah hafal!",
              modifier = Modifier.height(150.dp).clip(RoundedCornerShape(20.dp)),
              contentScale = ContentScale.Crop,
            )
            Text(
              text = "Hebat! Semua kartu di dek ini sudah hafal!",
              style = MaterialTheme.typography.titleLarge,
              color = SunnyGoldDark,
              textAlign = TextAlign.Center,
            )
            ToyButton(
              text = "Tampilkan Semua Kartu",
              onClick = {
                if (state.onlyUnmastered) onToggleUnmasteredOnly() else onRestart(true)
              },
              containerColor = BerryPrimary,
              icon = Icons.Rounded.Refresh,
            )
          }
        }
      } else if (state.sessionCompleted) {
        ToyCard(containerColor = MintLight, lipColor = MintPrimary, cornerRadius = 28.dp) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_trophy_star),
              contentDescription = "Sesi Flashcard Selesai!",
              modifier = Modifier.height(160.dp).clip(RoundedCornerShape(20.dp)),
              contentScale = ContentScale.Crop,
            )
            Text(
              text = "Sesi Selesai! Sugoi! 🎉",
              style = MaterialTheme.typography.headlineMedium,
              color = MintDark,
            )
            Text(
              text = "Kamu menandai ${state.sessionMastered} dari ${state.cards.size} kartu sebagai sudah hafal!",
              style = MaterialTheme.typography.bodyLarge,
              color = MintDark,
              textAlign = TextAlign.Center,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              ToyButton(
                text = "Ulangi",
                onClick = { onRestart(false) },
                containerColor = MintPrimary,
                icon = Icons.Rounded.Refresh,
                modifier = Modifier.weight(1f),
              )
              ToyButton(
                text = "Acak & Ulang",
                onClick = { onRestart(true) },
                containerColor = BerryPrimary,
                icon = Icons.Rounded.Shuffle,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      } else {
        val currentCard = state.cards[state.currentIndex]
        val progress = (state.currentIndex + 1).toFloat() / state.cards.size

        // Progress Bar
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Kartu ${state.currentIndex + 1} dari ${state.cards.size}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = currentCard.sourceLabel,
            style = MaterialTheme.typography.labelLarge,
            color = BerryPrimary,
          )
        }
        LinearProgressIndicator(
          progress = { progress },
          modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)),
          color = BerryPrimary,
          trackColor = BerryLight,
          strokeCap = StrokeCap.Round,
        )

        // 3D Flip Card
        FlipFlashcardView(
          card = currentCard,
          isFlipped = state.isFlipped,
          onFlip = onFlip,
          onSpeak = { onSpeak(currentCard.speakText) },
        )

        // Action Buttons
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          ToyButton(
            text = "Masih Belajar",
            onClick = { onAnswer(false) },
            containerColor = TangerinePrimary,
            icon = Icons.Rounded.Refresh,
            modifier = Modifier.weight(1f),
            testTag = "flashcard_still_learning_button",
          )
          ToyButton(
            text = "Sudah Hafal!",
            onClick = { onAnswer(true) },
            containerColor = MintPrimary,
            icon = Icons.Rounded.CheckCircle,
            modifier = Modifier.weight(1f),
            testTag = "flashcard_mastered_button",
          )
        }
      }

      Spacer(Modifier.height(16.dp))
    }
  }
}

@Composable
private fun FlipFlashcardView(
  card: FlashcardItem,
  isFlipped: Boolean,
  onFlip: () -> Unit,
  onSpeak: () -> Unit,
) {
  val rotation by
    animateFloatAsState(
      targetValue = if (isFlipped) 180f else 0f,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.78f),
      label = "flashcardRotation",
    )
  val density = LocalDensity.current.density

  val (accent, softBg) =
    when (card.accentKey) {
      "HIRAGANA" -> CoralPrimary to CoralLight
      "KATAKANA" -> TangerinePrimary to TangerineLight
      "N5" -> MintPrimary to MintLight
      "N4" -> SkyPrimary to SkyLight
      "N2" -> IndigoPrimary to IndigoLight
      "N1" -> CrimsonPrimary to CrimsonLight
      else -> BerryPrimary to BerryLight
    }

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(310.dp)
        .graphicsLayer {
          rotationY = rotation
          cameraDistance = 12f * density
        }
        .clip(RoundedCornerShape(28.dp))
        .clickable { onFlip() }
        .testTag("flashcard_flip_surface"),
  ) {
    if (rotation <= 90f) {
      // FRONT SIDE
      Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(3.dp, accent),
        shadowElevation = 6.dp,
      ) {
        Box(modifier = Modifier.fillMaxSize().padding(20.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            LevelBadge(text = card.sourceLabel, bgColor = softBg, textColor = accent)
            SpeakAudioButton(onClick = onSpeak, accentColor = accent)
          }

          Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = card.frontTitle,
              fontSize =
                when {
                  card.frontTitle.length <= 2 -> 76.sp
                  card.frontTitle.length <= 5 -> 48.sp
                  else -> 32.sp
                },
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
            )
            if (!card.frontSub.isNullOrBlank()) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = softBg.copy(alpha = 0.7f),
              ) {
                Text(
                  text = card.frontSub,
                  style = MaterialTheme.typography.labelLarge,
                  color = accent,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
              }
            }
          }

          Row(
            modifier = Modifier.align(Alignment.BottomCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.TouchApp,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "Ketuk kartu untuk melihat arti!",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    } else {
      // BACK SIDE (rotated 180 so text isn't mirrored)
      Surface(
        modifier =
          Modifier.fillMaxSize().graphicsLayer {
            rotationY = 180f
          },
        shape = RoundedCornerShape(28.dp),
        color = softBg,
        border = BorderStroke(3.dp, accent),
        shadowElevation = 6.dp,
      ) {
        Column(
          modifier = Modifier.fillMaxSize().padding(20.dp),
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            LevelBadge(text = card.frontTitle, bgColor = accent, textColor = Color.White)
            SpeakAudioButton(onClick = onSpeak, accentColor = accent)
          }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = card.meaning,
              style = MaterialTheme.typography.headlineLarge,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
            )
            Text(
              text = card.reading,
              style = MaterialTheme.typography.titleMedium,
              color = accent,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "(${card.romaji})",
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          if (card.example.isNotBlank() || card.detailLabel.isNotBlank()) {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(18.dp),
              color = Color.White.copy(alpha = 0.85f),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = card.example,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Bold,
                  color = BerryDark,
                )
                Text(
                  text = card.detailLabel,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }
  }
}
