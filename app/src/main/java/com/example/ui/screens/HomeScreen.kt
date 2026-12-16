package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.FlashcardDeckType
import com.example.data.model.JlptLevel
import com.example.data.model.KanaType
import com.example.data.model.LevelFilter
import com.example.ui.NihongoUiState
import com.example.ui.components.LevelBadge
import com.example.ui.components.ToyCard
import com.example.ui.theme.BerryDark
import com.example.ui.theme.BerryLight
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CoralLight
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.IndigoDark
import com.example.ui.theme.IndigoLight
import com.example.ui.theme.IndigoPrimary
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
import com.example.ui.theme.TangerinePrimary

@Composable
fun HomeScreen(
  uiState: NihongoUiState,
  nickname: String = "",
  isPremium: Boolean = false,
  totalCurriculumItems: Int,
  hiraganaCount: Int,
  katakanaCount: Int,
  n5Count: Int,
  n4Count: Int,
  n3Count: Int,
  n2Count: Int,
  n1Count: Int,
  storyCount: Int,
  onOpenKana: (KanaType) -> Unit,
  onOpenJlpt: (JlptLevel) -> Unit,
  onOpenStories: () -> Unit,
  onOpenFlashcards: (FlashcardDeckType, LevelFilter) -> Unit,
  onOpenQuiz: () -> Unit,
  onOpenExam: () -> Unit,
  onOpenChoukai: () -> Unit,
  onOpenKanjiWriteTest: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val masteredCount = uiState.progressMap.values.count { it.isMastered }
  val progressFraction =
    if (totalCurriculumItems > 0) (masteredCount.toFloat() / totalCurriculumItems).coerceIn(0f, 1f)
    else 0f

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Column(
        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Top Header Greeting + Streak + Star Counter
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            val cleanNickname = nickname.trim()
            val greetingText =
              if (cleanNickname.isNotEmpty()) {
                stringResource(R.string.ohayou_greeting_with_name, cleanNickname)
              } else {
                stringResource(R.string.ohayou_greeting_default)
              }
            Text(
              text = greetingText,
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
              modifier = Modifier.testTag("home_ohayou_greeting"),
            )
            Text(
              text = "Petualangan Bahasa Jepang Seru",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (uiState.stats.dailyStreak > 0) {
              Surface(
                shape = RoundedCornerShape(50),
                color = TangerineLight,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = "Streak harian",
                    tint = TangerinePrimary,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = "${uiState.stats.dailyStreak}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TangerineDark,
                  )
                }
              }
            }
          }
        }

        // Hero Garden Storybook Card
        ToyCard(
          containerColor = MaterialTheme.colorScheme.surface,
          lipColor = CoralLight,
          cornerRadius = 28.dp,
        ) {
          Box(modifier = Modifier.fillMaxWidth().height(156.dp)) {
            Image(
              painter = painterResource(id = R.drawable.img_hero_garden),
              contentDescription = "Taman Belajar Nihongo Ceria",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(
                    Brush.verticalGradient(
                      colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.52f))
                    )
                  )
            )
            Column(
              modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              LevelBadge(
                text = "Kana • JLPT N5–N1",
                bgColor = SunnyGold,
                textColor = Color(0xFF3E2700),
              )
              Text(
                text = "Yuk berlatih & kuasai huruf Jepang!",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
              )
            }
          }

          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Kemajuan Belajarmu",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "$masteredCount / $totalCurriculumItems hafal",
                style = MaterialTheme.typography.labelLarge,
                color = CoralPrimary,
              )
            }
            LinearProgressIndicator(
              progress = { progressFraction },
              modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(50)),
              color = MintPrimary,
              trackColor = MintLight,
              strokeCap = StrokeCap.Round,
            )
          }
        }

        // Section 1: Quick Menu Grid (Moved from Navbar!)
        Text(
          text = "1. Menu Belajar Cepat",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          QuickMenuSymbolCard(
            symbol = "あ",
            title = "Hiragana",
            subtitle = "$hiraganaCount huruf",
            bgColor = CoralLight,
            accentColor = CoralPrimary,
            textColor = CoralDark,
            onClick = { onOpenKana(KanaType.HIRAGANA) },
            modifier = Modifier.weight(1f),
            testTag = "home_hiragana_card",
          )
          QuickMenuSymbolCard(
            symbol = "ア",
            title = "Katakana",
            subtitle = "$katakanaCount huruf",
            bgColor = TangerineLight,
            accentColor = TangerinePrimary,
            textColor = TangerineDark,
            onClick = { onOpenKana(KanaType.KATAKANA) },
            modifier = Modifier.weight(1f),
            testTag = "home_katakana_card",
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          QuickMenuIconCard(
            icon = Icons.Rounded.Style,
            title = "Flashcard",
            subtitle = "Kanji & Kosakata",
            bgColor = BerryLight,
            accentColor = BerryPrimary,
            textColor = BerryDark,
            onClick = { onOpenFlashcards(FlashcardDeckType.KANJI, LevelFilter.N5) },
            modifier = Modifier.weight(1f),
            testTag = "home_flashcard_button",
          )
          QuickMenuIconCard(
            icon = Icons.Rounded.Quiz,
            title = "Kuis Latihan",
            subtitle = "Pilih topik bebas",
            bgColor = SkyLight,
            accentColor = SkyPrimary,
            textColor = SkyDark,
            onClick = onOpenQuiz,
            modifier = Modifier.weight(1f),
            testTag = "home_quiz_button",
          )
        }

        // Buku Cerita Dongeng Featured Card
        ToyCard(
          containerColor = SunnyGoldLight,
          lipColor = SunnyGold,
          cornerRadius = 24.dp,
          onClick = onOpenStories,
          testTag = "home_story_card",
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_storybook_banner),
              contentDescription = "Buku Cerita Dongeng Jepang",
              modifier = Modifier.size(68.dp).clip(RoundedCornerShape(18.dp)),
              contentScale = ContentScale.Crop,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              LevelBadge(
                text = "DONGENG • N5–N3",
                bgColor = SunnyGoldDark,
                textColor = Color.White,
              )
              Text(
                text = "Buku Cerita Dongeng",
                style = MaterialTheme.typography.titleMedium,
                color = SunnyGoldDark,
              )
              Text(
                text = "$storyCount dongeng Kanji + Furigana & tombol mata arti ID!",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF543C00),
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.MenuBook,
              contentDescription = "Buka Buku Cerita",
              tint = SunnyGoldDark,
              modifier = Modifier.size(28.dp),
            )
          }
        }

        // Ujian Full Bahasa Jepang Featured Card
        ToyCard(
          containerColor = IndigoLight,
          lipColor = IndigoPrimary,
          cornerRadius = 24.dp,
          onClick = onOpenExam,
          testTag = "home_exam_card",
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Box(
              modifier = Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(IndigoPrimary),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "試験",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
              )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              LevelBadge(
                text = "UJIAN • FULL BAHASA JEPANG",
                bgColor = IndigoPrimary,
                textColor = Color.White,
              )
              Text(
                text = "日本語試験 (Simulasi Ujian JLPT)",
                style = MaterialTheme.typography.titleMedium,
                color = IndigoDark,
              )
              Text(
                text = "Level N5–N1, 4 pilihan jawaban, tanpa terjemahan & review akhir",
                style = MaterialTheme.typography.bodyMedium,
                color = IndigoDark.copy(alpha = 0.85f),
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.FactCheck,
              contentDescription = "Buka Ujian Bahasa Jepang",
              tint = IndigoPrimary,
              modifier = Modifier.size(28.dp),
            )
          }
        }

        // Tes Choukai (Mendengarkan Full Audio Bahasa Jepang) Featured Card
        ToyCard(
          containerColor = SkyLight,
          lipColor = SkyPrimary,
          cornerRadius = 24.dp,
          onClick = onOpenChoukai,
          testTag = "home_choukai_card",
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Box(
              modifier = Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(SkyPrimary),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "聴解",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
              )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              LevelBadge(
                text = "CHOUKAI • FULL AUDIO JEPANG",
                bgColor = SkyPrimary,
                textColor = Color.White,
              )
              Text(
                text = "聴解試験 (Tes Mendengarkan JLPT)",
                style = MaterialTheme.typography.titleMedium,
                color = SkyDark,
              )
              Text(
                text = "Level N5–N1, percakapan panjang & cerita audio, putar ulang bebas",
                style = MaterialTheme.typography.bodyMedium,
                color = SkyDark.copy(alpha = 0.85f),
              )
            }
            Icon(
              imageVector = Icons.Rounded.Headphones,
              contentDescription = "Buka Tes Choukai",
              tint = SkyPrimary,
              modifier = Modifier.size(28.dp),
            )
          }
        }

        // Tes Menulis Kanji (N5-N1, Kana & Romaji -> Gambar & Cocokkan)
        ToyCard(
          containerColor = CoralLight,
          lipColor = CoralPrimary,
          cornerRadius = 24.dp,
          onClick = onOpenKanjiWriteTest,
          testTag = "home_kanji_write_test_card",
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Box(
              modifier = Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(CoralPrimary),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "漢字",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
              )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              LevelBadge(
                text = "TES MENULIS • N5–N1",
                bgColor = CoralPrimary,
                textColor = Color.White,
              )
              Text(
                text = "Tes Menulis Kanji",
                style = MaterialTheme.typography.titleMedium,
                color = CoralDark,
              )
              Text(
                text = "Baca Kana & Romaji, tulis dari ingatan, lalu cocokkan dengan overlay!",
                style = MaterialTheme.typography.bodyMedium,
                color = CoralDark.copy(alpha = 0.85f),
              )
            }
            Icon(
              imageVector = Icons.Rounded.Draw,
              contentDescription = "Buka Tes Menulis Kanji",
              tint = CoralPrimary,
              modifier = Modifier.size(28.dp),
            )
          }
        }

        // Section 2: Target JLPT N5 – N1
        Text(
          text = "2. Pulau Target JLPT (N5 – N1)",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.padding(top = 4.dp),
        )

        JlptIslandCard(
          badge = "N5",
          title = "Target JLPT N5 (Pemula)",
          description = "Kanji dasar, salam, angka, keluarga & kosakata harian",
          countLabel = "$n5Count materi Kanji & Kosakata",
          bgColor = MintLight,
          accentColor = MintPrimary,
          textColor = MintDark,
          onClick = { onOpenJlpt(JlptLevel.N5) },
          testTag = "home_n5_card",
        )

        JlptIslandCard(
          badge = "N4",
          title = "Target JLPT N4 (Menengah Awal)",
          description = "Sekolah, musim, hobi, kata kerja & kanji lebih luas",
          countLabel =
            if (isPremium) "$n4Count materi Kanji & Kosakata"
            else "Premium • aktifkan akun untuk membuka",
          bgColor = SkyLight,
          accentColor = SkyPrimary,
          textColor = SkyDark,
          locked = !isPremium,
          onClick = { onOpenJlpt(JlptLevel.N4) },
          testTag = "home_n4_card",
        )

        JlptIslandCard(
          badge = "N3",
          title = "Target JLPT N3 (Menengah)",
          description = "Perasaan, cita-cita, alam, kalimat & kanji tantangan",
          countLabel =
            if (isPremium) "$n3Count materi Kanji & Kosakata"
            else "Premium • aktifkan akun untuk membuka",
          bgColor = BerryLight,
          accentColor = BerryPrimary,
          textColor = BerryDark,
          locked = !isPremium,
          onClick = { onOpenJlpt(JlptLevel.N3) },
          testTag = "home_n3_card",
        )

        JlptIslandCard(
          badge = "N2",
          title = "Target JLPT N2 (Menengah Atas)",
          description = "Kerja sama, sejarah, teknologi, kesehatan & alam luas",
          countLabel =
            if (isPremium) "$n2Count materi Kanji & Kosakata"
            else "Premium • aktifkan akun untuk membuka",
          bgColor = IndigoLight,
          accentColor = IndigoPrimary,
          textColor = IndigoDark,
          locked = !isPremium,
          onClick = { onOpenJlpt(JlptLevel.N2) },
          testTag = "home_n2_card",
        )

        JlptIslandCard(
          badge = "N1",
          title = "Target JLPT N1 (Mahir)",
          description = "Filsafat, sastra, alam semesta, ekspedisi & kanji mahir",
          countLabel =
            if (isPremium) "$n1Count materi Kanji & Kosakata"
            else "Premium • aktifkan akun untuk membuka",
          bgColor = CrimsonLight,
          accentColor = CrimsonPrimary,
          textColor = CrimsonDark,
          locked = !isPremium,
          onClick = { onOpenJlpt(JlptLevel.N1) },
          testTag = "home_n1_card",
        )

        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun QuickMenuSymbolCard(
  symbol: String,
  title: String,
  subtitle: String,
  bgColor: Color,
  accentColor: Color,
  textColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String,
) {
  ToyCard(
    modifier = modifier,
    containerColor = bgColor,
    lipColor = accentColor,
    onClick = onClick,
    testTag = testTag,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier = Modifier.size(54.dp).clip(CircleShape).background(accentColor),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = symbol,
          fontSize = 28.sp,
          fontWeight = FontWeight.Bold,
          color = Color.White,
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = textColor,
        textAlign = TextAlign.Center,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = textColor.copy(alpha = 0.85f),
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun QuickMenuIconCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  bgColor: Color,
  accentColor: Color,
  textColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String,
) {
  ToyCard(
    modifier = modifier,
    containerColor = bgColor,
    lipColor = accentColor,
    onClick = onClick,
    testTag = testTag,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier = Modifier.size(54.dp).clip(CircleShape).background(accentColor),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = Color.White,
          modifier = Modifier.size(28.dp),
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = textColor,
        textAlign = TextAlign.Center,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = textColor.copy(alpha = 0.85f),
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun JlptIslandCard(
  badge: String,
  title: String,
  description: String,
  countLabel: String,
  bgColor: Color,
  accentColor: Color,
  textColor: Color,
  onClick: () -> Unit,
  testTag: String,
  locked: Boolean = false,
) {
  ToyCard(
    containerColor = bgColor,
    lipColor = accentColor,
    onClick = onClick,
    testTag = testTag,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(accentColor),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = badge,
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.ExtraBold,
          color = Color.White,
        )
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = textColor)
        Text(
          text = description,
          style = MaterialTheme.typography.bodyMedium,
          color = textColor.copy(alpha = 0.85f),
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = countLabel,
            style = MaterialTheme.typography.labelMedium,
            color = accentColor,
          )
        }
      }
      Icon(
        imageVector = if (locked) Icons.Rounded.Lock else Icons.Rounded.School,
        contentDescription = if (locked) "Materi premium $badge" else "Buka materi $badge",
        tint = accentColor,
        modifier = Modifier.size(28.dp),
      )
    }
  }
}
