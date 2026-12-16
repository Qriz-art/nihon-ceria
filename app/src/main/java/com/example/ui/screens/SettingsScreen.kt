package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AppThemeMode
import com.example.data.local.UserStatsEntity
import com.example.ui.components.LevelBadge
import com.example.ui.components.ToyCard
import com.example.ui.theme.BerryLight
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.CoralLight
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.IndigoDark
import com.example.ui.theme.IndigoLight
import com.example.ui.theme.MintDark
import com.example.ui.theme.MintLight
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SkyDark
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldDark
import com.example.ui.theme.SunnyGoldLight
import com.example.ui.theme.TangerineDark
import com.example.ui.theme.TangerineLight

@Composable
fun SettingsScreen(
  stats: UserStatsEntity,
  nickname: String,
  isPremium: Boolean = false,
  userEmail: String?,
  isSavingNickname: Boolean,
  nicknameSaveError: String?,
  masteredCount: Int,
  hiraganaCount: Int,
  katakanaCount: Int,
  n5KanjiCount: Int,
  n4KanjiCount: Int,
  n3KanjiCount: Int,
  n2KanjiCount: Int,
  n1KanjiCount: Int,
  vocabCount: Int,
  particleCount: Int,
  storyCount: Int,
  onSelectThemeMode: (AppThemeMode) -> Unit,
  onUpdateNickname: (String, onSuccess: () -> Unit) -> Unit,
  onClearNicknameError: () -> Unit,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val currentTheme =
    runCatching { AppThemeMode.valueOf(stats.themeMode) }.getOrDefault(AppThemeMode.SYSTEM)
  var showEditNicknameDialog by remember { mutableStateOf(false) }
  var editedNickname by remember(nickname) { mutableStateOf(nickname) }

  if (showEditNicknameDialog) {
    val cleanEdit = editedNickname.trim()
    AlertDialog(
      onDismissRequest = {
        if (!isSavingNickname) {
          onClearNicknameError()
          showEditNicknameDialog = false
        }
      },
      title = { Text("Ubah Nama Panggilan") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = editedNickname,
            onValueChange = { updated ->
              if (updated.length <= 30) {
                editedNickname = updated
                if (nicknameSaveError != null) onClearNicknameError()
              }
            },
            label = { Text(stringResource(R.string.nickname_field_label)) },
            singleLine = true,
            enabled = !isSavingNickname,
            isError = !nicknameSaveError.isNullOrBlank(),
            supportingText = { Text("${cleanEdit.length}/30 karakter") },
            keyboardOptions =
              KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.fillMaxWidth().testTag("edit_nickname_input"),
          )
          if (!nicknameSaveError.isNullOrBlank()) {
            Text(
              text = nicknameSaveError,
              style = MaterialTheme.typography.bodySmall,
              color = CrimsonDark,
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onUpdateNickname(cleanEdit) { showEditNicknameDialog = false }
          },
          enabled = cleanEdit.isNotEmpty() && cleanEdit.length <= 30 && !isSavingNickname,
          modifier = Modifier.testTag("confirm_edit_nickname_button"),
        ) {
          Text(if (isSavingNickname) "Menyimpan..." else "Simpan")
        }
      },
      dismissButton = {
        TextButton(
          onClick = {
            onClearNicknameError()
            showEditNicknameDialog = false
          },
          enabled = !isSavingNickname,
        ) {
          Text("Batal")
        }
      },
    )
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Column(
        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Pengaturan & Tentang",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "Atur tampilan dan lihat info lengkap aplikasi",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        // Account & Nickname Card
        ToyCard(
          containerColor = MaterialTheme.colorScheme.surface,
          lipColor = CoralLight,
          cornerRadius = 24.dp,
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.AccountCircle,
                contentDescription = null,
                tint = CoralPrimary,
                modifier = Modifier.size(36.dp),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.settings_account_title),
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text =
                    if (nickname.trim().isNotEmpty()) {
                      "${nickname.trim()}-san"
                    } else {
                      "Belum diatur"
                    },
                  style = MaterialTheme.typography.titleLarge,
                  color = CoralPrimary,
                )
              }
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              LevelBadge(
                text = if (isPremium) "PREMIUM AKTIF" else "GRATIS • N5",
                bgColor = if (isPremium) SunnyGold else MintLight,
                textColor = if (isPremium) SunnyGoldDark else MintDark,
              )
              Text(
                text =
                  if (isPremium) "Konten N4–N1 terbuka"
                  else "Aktifkan lewat admin untuk membuka N4–N1",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = {
                  editedNickname = nickname
                  onClearNicknameError()
                  showEditNicknameDialog = true
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).testTag("settings_edit_nickname_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Edit,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Text(" ${stringResource(R.string.settings_edit_nickname)}")
              }

              Button(
                onClick = onSignOut,
                shape = RoundedCornerShape(16.dp),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = CrimsonLight,
                    contentColor = CrimsonDark,
                  ),
                modifier = Modifier.weight(1f).testTag("settings_sign_out_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Logout,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Text(" ${stringResource(R.string.settings_sign_out)}")
              }
            }
          }
        }

        // Theme Picker Card
        ToyCard(
          containerColor = MaterialTheme.colorScheme.surface,
          lipColor = BerryLight,
          cornerRadius = 24.dp,
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = null,
                tint = BerryPrimary,
              )
              Text(
                text = "Tema Tampilan Aplikasi",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              ThemeModeOption(
                label = "Otomatis",
                icon = Icons.Rounded.BrightnessAuto,
                selected = currentTheme == AppThemeMode.SYSTEM,
                onClick = { onSelectThemeMode(AppThemeMode.SYSTEM) },
                modifier = Modifier.weight(1f),
                testTag = "theme_option_system",
              )
              ThemeModeOption(
                label = "Terang",
                icon = Icons.Rounded.LightMode,
                selected = currentTheme == AppThemeMode.LIGHT,
                onClick = { onSelectThemeMode(AppThemeMode.LIGHT) },
                modifier = Modifier.weight(1f),
                testTag = "theme_option_light",
              )
              ThemeModeOption(
                label = "Gelap",
                icon = Icons.Rounded.DarkMode,
                selected = currentTheme == AppThemeMode.DARK,
                onClick = { onSelectThemeMode(AppThemeMode.DARK) },
                modifier = Modifier.weight(1f),
                testTag = "theme_option_dark",
              )
            }
          }
        }

        // About App Card
        ToyCard(
          containerColor = SunnyGoldLight,
          lipColor = SunnyGold,
          cornerRadius = 24.dp,
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_mascot_daruma),
                contentDescription = "Logo Maskot Nihongo Ceria",
                modifier = Modifier.size(68.dp).clip(RoundedCornerShape(18.dp)),
                contentScale = ContentScale.Crop,
              )
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = "Nihongo Ceria",
                    style = MaterialTheme.typography.titleLarge,
                    color = SunnyGoldDark,
                  )
                  LevelBadge(text = "v1.0", bgColor = SunnyGoldDark, textColor = Color.White)
                }
                Text(
                  text = "Belajar Bahasa Jepang Ceria & Luring",
                  style = MaterialTheme.typography.labelLarge,
                  color = Color(0xFF5C4000),
                )
              }
            }

            Row(
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = SunnyGoldDark,
                modifier = Modifier.size(20.dp).padding(top = 2.dp),
              )
              Text(
                text =
                  "Nihongo Ceria membantu belajar bahasa Jepang secara bertahap mulai dari huruf Hiragana & Katakana, Kanji serta Kosakata target JLPT N5–N1, Buku Cerita Dongeng ber-Furigana, Flashcard interaktif, hingga Kuis Harian — semuanya dapat dipakai tanpa koneksi internet.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF473100),
              )
            }
          }
        }

        // Curriculum Table of Contents & Stats Card
        ToyCard(
          containerColor = MaterialTheme.colorScheme.surface,
          lipColor = MintLight,
          cornerRadius = 24.dp,
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.MenuBook,
                contentDescription = null,
                tint = MintPrimary,
              )
              Text(
                text = "Daftar Isi Materi & Statistik",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            // Personal Summary
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              StatMiniPill(
                label = "Hafal",
                value = "$masteredCount",
                bg = MintLight,
                fg = MintDark,
                modifier = Modifier.weight(1f),
              )
              StatMiniPill(
                label = "Streak Harian",
                value = "${stats.dailyStreak} hr",
                bg = TangerineLight,
                fg = TangerineDark,
                modifier = Modifier.weight(1f),
              )
              StatMiniPill(
                label = "Kuis Selesai",
                value = "${stats.quizzesCompleted}",
                bg = SkyLight,
                fg = SkyDark,
                modifier = Modifier.weight(1f),
              )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            CurriculumRow("Hiragana (Dasar, Tenten, Yoon)", "$hiraganaCount huruf", CoralLight, CoralPrimary)
            CurriculumRow("Katakana (Dasar, Tenten, Yoon)", "$katakanaCount huruf", TangerineLight, TangerineDark)
            CurriculumRow("Kanji Target JLPT N5", "$n5KanjiCount kanji", MintLight, MintDark)
            CurriculumRow("Kanji Target JLPT N4", "$n4KanjiCount kanji", SkyLight, SkyDark)
            CurriculumRow("Kanji Target JLPT N3", "$n3KanjiCount kanji", BerryLight, BerryPrimary)
            CurriculumRow("Kanji Target JLPT N2", "$n2KanjiCount kanji", IndigoLight, IndigoDark)
            CurriculumRow("Kanji Target JLPT N1", "$n1KanjiCount kanji", CrimsonLight, CrimsonDark)
            CurriculumRow("Kosakata N5 – N1", "$vocabCount kata", SkyLight, SkyDark)
            CurriculumRow("Partikel N5 – N1", "$particleCount partikel", TangerineLight, TangerineDark)
            CurriculumRow("Buku Cerita Dongeng N5 – N3", "$storyCount cerita", CoralLight, CoralPrimary)
          }
        }

        Spacer(Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun ThemeModeOption(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String,
) {
  Surface(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
    shape = RoundedCornerShape(18.dp),
    color = if (selected) BerryPrimary else MaterialTheme.colorScheme.surfaceVariant,
    border =
      BorderStroke(
        width = 1.5.dp,
        color = if (selected) BerryPrimary else MaterialTheme.colorScheme.outline,
      ),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun StatMiniPill(
  label: String,
  value: String,
  bg: Color,
  fg: Color,
  modifier: Modifier = Modifier,
) {
  Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = bg) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(text = value, style = MaterialTheme.typography.titleLarge, color = fg)
      Text(text = label, style = MaterialTheme.typography.labelSmall, color = fg)
    }
  }
}

@Composable
private fun CurriculumRow(title: String, countText: String, badgeBg: Color, badgeFg: Color) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
    LevelBadge(text = countText, bgColor = badgeBg, textColor = badgeFg)
  }
}
