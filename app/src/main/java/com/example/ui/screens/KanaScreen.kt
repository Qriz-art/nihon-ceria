package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CardProgressEntity
import com.example.data.model.KanaGroup
import com.example.data.model.KanaItem
import com.example.data.model.KanaType
import com.example.ui.components.SpeakAudioButton
import com.example.ui.components.ToyButton
import com.example.ui.components.ToyCard
import com.example.ui.components.TracingPadCanvas
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CoralLight
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldLight
import com.example.ui.theme.TangerineDark
import com.example.ui.theme.TangerineLight
import com.example.ui.theme.TangerinePrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KanaScreen(
  selectedType: KanaType,
  selectedGroup: KanaGroup,
  hiraganaList: List<KanaItem>,
  katakanaList: List<KanaItem>,
  progressMap: Map<String, CardProgressEntity>,
  onSelectType: (KanaType) -> Unit,
  onSelectGroup: (KanaGroup) -> Unit,
  onToggleMastered: (String, String, Boolean) -> Unit,
  onSpeak: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var activeKana by remember { mutableStateOf<KanaItem?>(null) }

  val accentColor = if (selectedType == KanaType.HIRAGANA) CoralPrimary else TangerinePrimary
  val softBg = if (selectedType == KanaType.HIRAGANA) CoralLight else TangerineLight
  val darkText = if (selectedType == KanaType.HIRAGANA) CoralDark else TangerineDark

  val fullList = if (selectedType == KanaType.HIRAGANA) hiraganaList else katakanaList
  val filteredList =
    remember(fullList, selectedGroup) { fullList.filter { it.group == selectedGroup } }

  val masteredInType = fullList.count { progressMap[it.id]?.isMastered == true }

  Column(
    modifier = modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Header + Progress Count
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "Belajar ${selectedType.label}",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Ketuk huruf untuk mendengar & berlatih menulis!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = softBg,
        ) {
          Text(
            text = "$masteredInType / ${fullList.size} hafal",
            style = MaterialTheme.typography.labelLarge,
            color = darkText,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }

      // Hiragana vs Katakana Toggle Switch
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        KanaType.entries.forEach { type ->
          val isSelected = type == selectedType
          val pillColor = if (type == KanaType.HIRAGANA) CoralPrimary else TangerinePrimary
          Surface(
            modifier =
              Modifier.weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable { onSelectType(type) }
                .testTag("kana_type_${type.name.lowercase()}"),
            shape = RoundedCornerShape(16.dp),
            color = if (isSelected) pillColor else Color.Transparent,
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = if (type == KanaType.HIRAGANA) "あ Hiragana" else "ア Katakana",
                style = MaterialTheme.typography.titleMedium,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // Group Chips (Gojuon, Dakuon, Yoon)
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(KanaGroup.entries) { group ->
          val selected = group == selectedGroup
          FilterChip(
            selected = selected,
            onClick = { onSelectGroup(group) },
            label = {
              Text(
                text = group.label,
                style = MaterialTheme.typography.labelLarge,
              )
            },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = softBg,
                selectedLabelColor = darkText,
              ),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("kana_group_${group.name.lowercase()}"),
          )
        }
      }
    }

    // Character Grid
    LazyVerticalGrid(
      columns = GridCells.Adaptive(minSize = 68.dp),
      modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp, top = 4.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      val groupedRows = filteredList.groupBy { it.rowLabel }
      groupedRows.forEach { (rowLabel, itemsInRow) ->
        item(span = { GridItemSpan(maxLineSpan) }) {
          Text(
            text = rowLabel,
            style = MaterialTheme.typography.labelLarge,
            color = darkText,
            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
          )
        }
        items(itemsInRow, key = { it.id }) { kana ->
          val isMastered = progressMap[kana.id]?.isMastered == true
          KanaTileCard(
            kana = kana,
            isMastered = isMastered,
            accentColor = accentColor,
            softBg = softBg,
            onClick = {
              onSpeak(kana.character)
              activeKana = kana
            },
          )
        }
      }
    }
  }

  // Detail & Interactive Tracing Sheet
  activeKana?.let { item ->
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isMastered = progressMap[item.id]?.isMastered == true

    ModalBottomSheet(
      onDismissRequest = { activeKana = null },
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Big Kana Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Box(
            modifier = Modifier.size(88.dp).clip(RoundedCornerShape(24.dp)).background(softBg),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = item.character,
              fontSize = if (item.character.length > 1) 36.sp else 52.sp,
              fontWeight = FontWeight.Bold,
              color = darkText,
            )
          }
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "${item.type.label} • ${item.rowLabel}",
              style = MaterialTheme.typography.labelMedium,
              color = accentColor,
            )
            Text(
              text = "Dibaca: \"${item.romaji}\"",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          SpeakAudioButton(
            onClick = { onSpeak(item.character) },
            accentColor = accentColor,
          )
        }

        // Mnemonic Bubble
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = SunnyGoldLight,
          border = BorderStroke(1.5.dp, SunnyGold),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Text(
              text = "💡 Tips Ingat Seru:",
              style = MaterialTheme.typography.labelLarge,
              color = Color(0xFF8C5D00),
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = item.mnemonic,
              style = MaterialTheme.typography.bodyLarge,
              color = Color(0xFF473100),
            )
          }
        }

        // Example Word Card
        ToyCard(
          containerColor = softBg.copy(alpha = 0.6f),
          lipColor = accentColor.copy(alpha = 0.5f),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Contoh Kata",
                style = MaterialTheme.typography.labelMedium,
                color = darkText,
              )
              Text(
                text = "${item.exampleWord} (${item.exampleReading})",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Artinya: ${item.exampleMeaning}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            SpeakAudioButton(
              onClick = { onSpeak(item.exampleWord) },
              accentColor = accentColor,
            )
          }
        }

        // Interactive Tracing Pad
        TracingPadCanvas(
          guideCharacter = item.character,
          accentColor = accentColor,
        )

        // Mastered Toggle
        ToyButton(
          text = if (isMastered) "Sudah Hafal (Ketuk untuk batal)" else "Tandai Sudah Hafal",
          onClick = { onToggleMastered(item.id, item.type.label, isMastered) },
          containerColor = if (isMastered) MintPrimary else accentColor,
          icon = if (isMastered) Icons.Rounded.CheckCircle else Icons.Rounded.BookmarkAdd,
          modifier = Modifier.fillMaxWidth(),
          testTag = "kana_master_toggle_button",
        )

        Spacer(Modifier.height(20.dp))
      }
    }
  }
}

@Composable
private fun KanaTileCard(
  kana: KanaItem,
  isMastered: Boolean,
  accentColor: Color,
  softBg: Color,
  onClick: () -> Unit,
) {
  ToyCard(
    containerColor = if (isMastered) SunnyGoldLight else MaterialTheme.colorScheme.surface,
    lipColor = if (isMastered) SunnyGold else softBg,
    cornerRadius = 18.dp,
    onClick = onClick,
    testTag = "kana_tile_${kana.id}",
  ) {
    Box(
      modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 4.dp),
      contentAlignment = Alignment.Center,
    ) {
      if (isMastered) {
        Icon(
          imageVector = Icons.Rounded.CheckCircle,
          contentDescription = "Sudah hafal",
          tint = MintPrimary,
          modifier = Modifier.size(16.dp).align(Alignment.TopEnd).padding(end = 2.dp),
        )
      }
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = kana.character,
          fontSize = if (kana.character.length > 1) 22.sp else 28.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
        )
        Box(
          modifier = Modifier.clip(CircleShape).background(softBg).padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
          Text(
            text = kana.romaji,
            style = MaterialTheme.typography.labelMedium,
            color = accentColor,
            maxLines = 1,
          )
        }
      }
    }
  }
}
