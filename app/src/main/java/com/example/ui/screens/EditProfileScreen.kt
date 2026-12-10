package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.remote.CloudStudentProfile
import com.example.data.remote.UsernameAvailability
import com.example.domain.logic.ProfileValidationError
import com.example.domain.logic.ProfileValidator
import com.example.ui.components.SpardhaTopBar
import com.example.ui.components.StudentAvatar
import com.example.ui.viewmodel.ProfileSaveOutcome

private val ExamPresetSuggestions = listOf("MPSC", "पोलीस भरती", "तलाठी", "सरळसेवा", "SSC / UPSC")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditProfileScreen(
  profile: CloudStudentProfile?,
  fallbackDisplayName: String,
  usernameAvailability: UsernameAvailability,
  isCompressingPhoto: Boolean,
  isSaving: Boolean,
  saveOutcome: ProfileSaveOutcome,
  onCheckUsername: (String, String) -> Unit,
  onPickPhotoUri: (android.net.Uri, (String?) -> Unit) -> Unit,
  onSaveProfile: (
    previousUsername: String,
    fullName: String,
    username: String,
    targetExam: String,
    district: String,
    bio: String,
    photoBase64: String,
  ) -> Unit,
  onClearSaveOutcome: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }

  val savedUsername = profile?.username.orEmpty()
  var fullName by rememberSaveable(profile?.userId, profile?.fullName) {
    mutableStateOf(profile?.fullName?.ifBlank { fallbackDisplayName } ?: fallbackDisplayName)
  }
  var username by rememberSaveable(profile?.userId, profile?.username) {
    mutableStateOf(profile?.username.orEmpty())
  }
  var targetExam by rememberSaveable(profile?.userId, profile?.targetExam) {
    mutableStateOf(profile?.targetExam.orEmpty())
  }
  var district by rememberSaveable(profile?.userId, profile?.district) {
    mutableStateOf(profile?.district.orEmpty())
  }
  var bio by rememberSaveable(profile?.userId, profile?.bio) {
    mutableStateOf(profile?.bio.orEmpty())
  }
  var photoBase64 by rememberSaveable(profile?.userId, profile?.photoBase64) {
    mutableStateOf(profile?.photoBase64.orEmpty())
  }
  var localBannerMessage by remember { mutableStateOf<String?>(null) }

  val photoSelectedMsg = stringResource(id = R.string.profile_photo_updated)
  val photoFailedMsg = stringResource(id = R.string.profile_photo_failed)
  val saveSuccessMsg = stringResource(id = R.string.profile_save_success)
  val usernameTakenMsg = stringResource(id = R.string.profile_username_taken)
  val nameRequiredMsg = stringResource(id = R.string.profile_error_name_required)
  val usernameInvalidMsg = stringResource(id = R.string.profile_username_invalid)
  val saveFailedMsg = stringResource(id = R.string.profile_error_save_failed)

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      onPickPhotoUri(uri) { encoded ->
        if (encoded != null) {
          photoBase64 = encoded
          localBannerMessage = photoSelectedMsg
        } else {
          localBannerMessage = photoFailedMsg
        }
      }
    }
  }

  LaunchedEffect(saveOutcome) {
    when (saveOutcome) {
      ProfileSaveOutcome.Saved -> {
        Toast.makeText(context, saveSuccessMsg, Toast.LENGTH_SHORT).show()
        onClearSaveOutcome()
        onBackClick()
      }
      ProfileSaveOutcome.UsernameTaken -> {
        localBannerMessage = usernameTakenMsg
        onClearSaveOutcome()
      }
      is ProfileSaveOutcome.ValidationFailed -> {
        localBannerMessage = when (saveOutcome.error) {
          ProfileValidationError.FULL_NAME_REQUIRED -> nameRequiredMsg
          ProfileValidationError.USERNAME_INVALID_FORMAT -> usernameInvalidMsg
          else -> saveFailedMsg
        }
        onClearSaveOutcome()
      }
      is ProfileSaveOutcome.Failed -> {
        localBannerMessage = saveOutcome.message ?: saveFailedMsg
        onClearSaveOutcome()
      }
      ProfileSaveOutcome.Idle -> Unit
    }
  }

  Scaffold(
    modifier = modifier
      .fillMaxSize()
      .testTag("edit_profile_screen"),
    topBar = {
      SpardhaTopBar(
        title = stringResource(id = R.string.profile_edit_title),
        onBackClick = onBackClick,
      )
    },
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 700.dp)
          .imePadding()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              StudentAvatar(photoBase64 = photoBase64, size = 96.dp)
              if (isCompressingPhoto) {
                CircularProgressIndicator(modifier = Modifier.size(32.dp))
              }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              OutlinedButton(
                onClick = {
                  photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                  )
                },
                enabled = !isCompressingPhoto && !isSaving,
                modifier = Modifier.testTag("pick_photo_button"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.PhotoCamera,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(text = stringResource(id = R.string.profile_change_photo))
              }

              if (photoBase64.isNotBlank()) {
                TextButton(
                  onClick = { photoBase64 = "" },
                  enabled = !isSaving,
                  modifier = Modifier.testTag("remove_photo_button"),
                ) {
                  Text(text = stringResource(id = R.string.profile_remove_photo))
                }
              }
            }
          }
        }

        if (localBannerMessage != null) {
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = localBannerMessage!!,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(12.dp),
            )
          }
        }

        OutlinedTextField(
          value = fullName,
          onValueChange = { if (it.length <= ProfileValidator.MAX_FULL_NAME) fullName = it },
          label = { Text(stringResource(id = R.string.profile_full_name_label)) },
          leadingIcon = { Icon(Icons.Outlined.Badge, contentDescription = null) },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("edit_full_name_input"),
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(
            value = username,
            onValueChange = { raw ->
              val cleaned = raw.lowercase().replace(" ", "")
              if (cleaned.length <= ProfileValidator.MAX_USERNAME) {
                username = cleaned
                onCheckUsername(cleaned, savedUsername)
              }
            },
            label = { Text(stringResource(id = R.string.profile_username_label)) },
            supportingText = {
              Text(text = stringResource(id = R.string.profile_username_hint))
            },
            leadingIcon = { Icon(Icons.Outlined.AlternateEmail, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("edit_username_input"),
          )

          UsernameStatusBadge(
            availability = usernameAvailability,
            modifier = Modifier.padding(horizontal = 4.dp),
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = targetExam,
            onValueChange = { if (it.length <= ProfileValidator.MAX_TARGET_EXAM) targetExam = it },
            label = { Text(stringResource(id = R.string.profile_target_exam_label)) },
            leadingIcon = { Icon(Icons.Outlined.School, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("edit_target_exam_input"),
          )

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            ExamPresetSuggestions.forEach { preset ->
              FilterChip(
                selected = targetExam.equals(preset, ignoreCase = true),
                onClick = { targetExam = preset },
                label = { Text(preset) },
              )
            }
          }
        }

        OutlinedTextField(
          value = district,
          onValueChange = { if (it.length <= ProfileValidator.MAX_DISTRICT) district = it },
          label = { Text(stringResource(id = R.string.profile_district_label)) },
          leadingIcon = { Icon(Icons.Outlined.LocationCity, contentDescription = null) },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("edit_district_input"),
        )

        OutlinedTextField(
          value = bio,
          onValueChange = { if (it.length <= ProfileValidator.MAX_BIO) bio = it },
          label = { Text(stringResource(id = R.string.profile_bio_label)) },
          minLines = 2,
          maxLines = 4,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("edit_bio_input"),
        )

        Button(
          onClick = {
            onSaveProfile(
              savedUsername,
              fullName,
              username,
              targetExam,
              district,
              bio,
              photoBase64,
            )
          },
          enabled = !isSaving && !isCompressingPhoto,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("save_profile_button"),
        ) {
          if (isSaving) {
            CircularProgressIndicator(
              modifier = Modifier.size(22.dp),
              color = MaterialTheme.colorScheme.onPrimary,
              strokeWidth = 2.dp,
            )
          } else {
            Text(
              text = stringResource(id = R.string.action_save),
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun UsernameStatusBadge(
  availability: UsernameAvailability,
  modifier: Modifier = Modifier,
) {
  when (availability) {
    UsernameAvailability.IDLE -> Unit
    UsernameAvailability.CHECKING -> {
      Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
        Text(
          text = stringResource(id = R.string.profile_username_checking),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    UsernameAvailability.AVAILABLE -> {
      Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.CheckCircle,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = stringResource(id = R.string.profile_username_available),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    }
    UsernameAvailability.TAKEN -> {
      Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.ErrorOutline,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = stringResource(id = R.string.profile_username_taken),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.error,
        )
      }
    }
    UsernameAvailability.INVALID_FORMAT -> {
      Text(
        text = stringResource(id = R.string.profile_username_invalid),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.error,
        modifier = modifier,
      )
    }
    UsernameAvailability.ERROR -> Unit
  }
}
