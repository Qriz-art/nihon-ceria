package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.LevelBadge
import com.example.ui.components.PlayfulBackground
import com.example.ui.components.ToyCard
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.MintDark
import com.example.ui.theme.MintLight
import com.example.ui.theme.MintPrimary

@Composable
fun NicknameSetupScreen(
  userEmail: String?,
  isSaving: Boolean,
  errorMessage: String?,
  onSaveNickname: (String) -> Unit,
  onClearError: () -> Unit,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var nicknameInput by remember { mutableStateOf("") }
  val trimmed = nicknameInput.trim()
  val isValid = trimmed.isNotEmpty() && trimmed.length <= 30

  PlayfulBackground(modifier = modifier.fillMaxSize()) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 24.dp),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        ToyCard(
          containerColor = MaterialTheme.colorScheme.surface,
          lipColor = MintLight,
          cornerRadius = 28.dp,
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_mascot_daruma),
              contentDescription = "Maskot Nihongo Ceria",
              modifier = Modifier.size(84.dp).clip(RoundedCornerShape(22.dp)),
              contentScale = ContentScale.Crop,
            )

            LevelBadge(
              text = "はじめまして！SALAM KENAL",
              bgColor = MintLight,
              textColor = MintDark,
            )

            Text(
              text = stringResource(R.string.nickname_setup_title),
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
            )

            Text(
              text = stringResource(R.string.nickname_setup_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )

            if (!userEmail.isNullOrBlank()) {
              Text(
                text = "Akun Google: $userEmail",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }

            OutlinedTextField(
              value = nicknameInput,
              onValueChange = { updated ->
                if (updated.length <= 30) {
                  nicknameInput = updated
                  if (errorMessage != null) onClearError()
                }
              },
              label = { Text(stringResource(R.string.nickname_field_label)) },
              placeholder = { Text(stringResource(R.string.nickname_field_placeholder)) },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Rounded.Badge,
                  contentDescription = null,
                  tint = CoralPrimary,
                )
              },
              singleLine = true,
              enabled = !isSaving,
              isError = !errorMessage.isNullOrBlank(),
              supportingText = {
                Text("${trimmed.length}/30 karakter")
              },
              keyboardOptions =
                KeyboardOptions(
                  capitalization = KeyboardCapitalization.Words,
                  imeAction = ImeAction.Done,
                ),
              keyboardActions =
                KeyboardActions(
                  onDone = {
                    if (isValid && !isSaving) {
                      onSaveNickname(trimmed)
                    }
                  }
                ),
              shape = RoundedCornerShape(18.dp),
              modifier = Modifier.fillMaxWidth().testTag("nickname_setup_input"),
            )

            if (!errorMessage.isNullOrBlank()) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = CrimsonLight,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = errorMessage,
                  style = MaterialTheme.typography.bodyMedium,
                  color = CrimsonDark,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.padding(10.dp),
                )
              }
            }

            Button(
              onClick = { onSaveNickname(trimmed) },
              enabled = isValid && !isSaving,
              shape = RoundedCornerShape(20.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MintPrimary,
                  contentColor = Color.White,
                ),
              modifier =
                Modifier.fillMaxWidth()
                  .height(54.dp)
                  .testTag("nickname_setup_submit"),
            ) {
              if (isSaving) {
                CircularProgressIndicator(
                  modifier = Modifier.size(22.dp),
                  color = Color.White,
                  strokeWidth = 2.5.dp,
                )
              } else {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                  )
                  Text(
                    text = stringResource(R.string.nickname_save_button),
                    style = MaterialTheme.typography.titleMedium,
                  )
                }
              }
            }

            TextButton(
              onClick = onSignOut,
              enabled = !isSaving,
              modifier = Modifier.testTag("nickname_switch_account_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Logout,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = " ${stringResource(R.string.nickname_switch_account)}",
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
      }
    }
  }
}
