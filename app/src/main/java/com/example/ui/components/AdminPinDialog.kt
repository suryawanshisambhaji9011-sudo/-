package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.domain.logic.AdminPinValidator

@Composable
fun rememberMultiTapTrigger(
  requiredTaps: Int = 5,
  windowMillis: Long = 3_000L,
  onTriggered: () -> Unit,
): () -> Unit {
  var tapCount by remember { mutableIntStateOf(0) }
  var windowStartMillis by remember { mutableLongStateOf(0L) }

  return {
    val now = System.currentTimeMillis()
    if (now - windowStartMillis > windowMillis) {
      windowStartMillis = now
      tapCount = 1
    } else {
      tapCount += 1
    }
    if (tapCount >= requiredTaps) {
      tapCount = 0
      windowStartMillis = 0L
      onTriggered()
    }
  }
}

@Composable
fun AdminPinDialog(
  onDismiss: () -> Unit,
  onPinVerified: () -> Unit,
) {
  var enteredPin by remember { mutableStateOf("") }
  var hasError by remember { mutableStateOf(false) }

  fun appendDigit(digit: String) {
    if (enteredPin.length >= 4) return
    hasError = false
    val next = enteredPin + digit
    enteredPin = next
    if (next.length == 4) {
      if (AdminPinValidator.verifyPin(next)) {
        enteredPin = ""
        onPinVerified()
      } else {
        hasError = true
        enteredPin = ""
      }
    }
  }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = MaterialTheme.shapes.large,
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("admin_pin_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.size(52.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.AdminPanelSettings,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(28.dp),
            )
          }
        }

        Text(
          text = stringResource(id = R.string.admin_pin_title),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
        )

        Text(
          text = stringResource(id = R.string.admin_pin_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )

        Row(
          horizontalArrangement = Arrangement.spacedBy(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(vertical = 4.dp),
        ) {
          repeat(4) { index ->
            val filled = index < enteredPin.length
            Box(
              modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(
                  if (filled) {
                    MaterialTheme.colorScheme.primary
                  } else if (hasError) {
                    MaterialTheme.colorScheme.error.copy(alpha = 0.25f)
                  } else {
                    MaterialTheme.colorScheme.surfaceVariant
                  },
                )
                .border(
                  width = 1.5.dp,
                  color = if (hasError) {
                    MaterialTheme.colorScheme.error
                  } else {
                    MaterialTheme.colorScheme.primary
                  },
                  shape = CircleShape,
                ),
            )
          }
        }

        if (hasError) {
          Text(
            text = stringResource(id = R.string.admin_pin_error),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("admin_pin_error_text"),
          )
        }

        Column(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
          ).forEach { rowDigits ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              rowDigits.forEach { digit ->
                PinKeyButton(
                  label = digit,
                  testTag = "pin_key_$digit",
                  onClick = { appendDigit(digit) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilledTonalButton(
              onClick = {
                enteredPin = ""
                hasError = false
              },
              modifier = Modifier
                .weight(1f)
                .height(48.dp),
              shape = MaterialTheme.shapes.small,
              colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
              ),
            ) {
              Text(
                text = stringResource(id = R.string.admin_pin_clear),
                style = MaterialTheme.typography.labelMedium,
              )
            }

            PinKeyButton(
              label = "0",
              testTag = "pin_key_0",
              onClick = { appendDigit("0") },
              modifier = Modifier.weight(1f),
            )

            FilledTonalButton(
              onClick = {
                if (enteredPin.isNotEmpty()) {
                  enteredPin = enteredPin.dropLast(1)
                }
                hasError = false
              },
              modifier = Modifier
                .weight(1f)
                .height(48.dp),
              shape = MaterialTheme.shapes.small,
              colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
              ),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = stringResource(id = R.string.admin_pin_clear),
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(2.dp))

        TextButton(
          onClick = onDismiss,
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("admin_pin_cancel"),
        ) {
          Text(text = stringResource(id = R.string.action_cancel))
        }
      }
    }
  }
}

@Composable
private fun PinKeyButton(
  label: String,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  FilledTonalButton(
    onClick = onClick,
    modifier = modifier
      .height(48.dp)
      .testTag(testTag),
    shape = MaterialTheme.shapes.small,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
    )
  }
}
