package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CardProgressEntity
import com.example.data.model.JlptLevel
import com.example.data.model.ParticleItem
import com.example.ui.components.SpeakAudioButton
import com.example.ui.components.ToyCard

@Composable
fun ParticleListScreen(
  level: JlptLevel,
  particles: List<ParticleItem>,
  searchQuery: String,
  progressMap: Map<String, CardProgressEntity>,
  accentColor: Color,
  softBg: Color,
  darkText: Color,
  onSearchChange: (String) -> Unit,
  onToggleMastered: (String, String, Boolean) -> Unit,
  onSpeak: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val filtered =
    remember(particles, searchQuery) {
      if (searchQuery.isBlank()) {
        particles
      } else {
        val q = searchQuery.trim().lowercase()
        particles.filter {
          it.particle.contains(q) ||
            it.romaji.lowercase().contains(q) ||
            it.meaningId.lowercase().contains(q) ||
            it.usageNoteId.lowercase().contains(q) ||
            it.fullSentenceJp.contains(q) ||
            it.sentenceMeaningId.lowercase().contains(q)
        }
      }
    }

  Column(modifier = modifier.fillMaxSize()) {
    Column(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Partikel ${level.badgeText}",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Surface(shape = RoundedCornerShape(12.dp), color = softBg) {
          Text(
            text = "${particles.size} materi",
            style = MaterialTheme.typography.labelLarge,
            color = darkText,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchChange,
        modifier = Modifier.fillMaxWidth().testTag("particle_search_input"),
        placeholder = {
          Text(
            text = "Cari partikel, romaji, atau arti...",
            style = MaterialTheme.typography.bodyMedium,
          )
        },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Cari") },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchChange("") }) {
              Icon(Icons.Rounded.Clear, contentDescription = "Hapus pencarian")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accentColor,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
          ),
      )
    }

    if (filtered.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "Tidak ada partikel yang cocok dengan pencarianmu.",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
    } else {
      LazyColumn(
        modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(filtered, key = { it.id }) { item ->
          val isMastered = progressMap[item.id]?.isMastered == true
          ParticleItemCard(
            item = item,
            isMastered = isMastered,
            accentColor = accentColor,
            softBg = softBg,
            darkText = darkText,
            onToggleMastered = onToggleMastered,
            onSpeak = onSpeak,
          )
        }
      }
    }
  }
}

@Composable
private fun ParticleItemCard(
  item: ParticleItem,
  isMastered: Boolean,
  accentColor: Color,
  softBg: Color,
  darkText: Color,
  onToggleMastered: (String, String, Boolean) -> Unit,
  onSpeak: (String) -> Unit,
) {
  ToyCard(
    containerColor = if (isMastered) softBg else MaterialTheme.colorScheme.surface,
    lipColor = accentColor,
    cornerRadius = 20.dp,
    testTag = "particle_item_${item.id}",
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = item.particle,
          fontSize = 30.sp,
          fontWeight = FontWeight.Bold,
          color = darkText,
        )
        Text(
          text = " (${item.romaji})",
          style = MaterialTheme.typography.titleMedium,
          color = accentColor,
        )
        Spacer(modifier = Modifier.weight(1f))
        SpeakAudioButton(
          onClick = { onSpeak(item.fullSentenceJp) },
          accentColor = accentColor,
          testTag = "particle_speak_${item.id}",
        )
        IconButton(
          onClick = { onToggleMastered(item.id, "Partikel ${item.level.badgeText}", isMastered) },
          modifier = Modifier.testTag("toggle_${item.id}"),
        ) {
          Icon(
            imageVector =
              if (isMastered) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = if (isMastered) "Tandai belum hafal" else "Tandai sudah hafal",
            tint = if (isMastered) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Text(
        text = item.meaningId,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = item.usageNoteId,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Surface(shape = RoundedCornerShape(14.dp), color = softBg.copy(alpha = 0.5f)) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = item.blankSentenceJp,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = item.fullSentenceJp,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = darkText,
          )
          Text(
            text = item.sentenceMeaningId,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
