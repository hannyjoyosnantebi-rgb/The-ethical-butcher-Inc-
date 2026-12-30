package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.WebAppUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
  uiState: WebAppUiState,
  onDismiss: () -> Unit,
  onSaveUrl: (String) -> Boolean,
  onResetUrl: () -> Unit,
  onCopyUrl: () -> Unit,
  onToggleToolbar: (Boolean) -> Unit,
  onToggleDesktopMode: (Boolean) -> Unit,
  onToggleZoom: (Boolean) -> Unit,
  onOpenBrowser: () -> Unit,
  onClearCache: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var urlInput by remember(uiState.configuredUrl) { mutableStateOf(uiState.configuredUrl) }
  var showUrlError by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = stringResource(R.string.settings_title),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(R.string.settings_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      // URL Configuration
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = urlInput,
          onValueChange = {
            urlInput = it
            if (showUrlError) showUrlError = false
          },
          label = { Text(stringResource(R.string.settings_url_label)) },
          placeholder = { Text(stringResource(R.string.settings_url_placeholder)) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Link,
              contentDescription = null,
            )
          },
          trailingIcon = {
            IconButton(
              onClick = onCopyUrl,
              modifier = Modifier.testTag("settings_copy_url_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = stringResource(R.string.cd_copy_url),
              )
            }
          },
          isError = showUrlError,
          supportingText = if (showUrlError) {
            { Text(stringResource(R.string.settings_url_https_only)) }
          } else {
            null
          },
          singleLine = true,
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Uri,
            imeAction = ImeAction.Done,
          ),
          keyboardActions = KeyboardActions(
            onDone = {
              if (!onSaveUrl(urlInput)) {
                showUrlError = true
              }
            },
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_url_input"),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = {
              if (!onSaveUrl(urlInput)) {
                showUrlError = true
              }
            },
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("settings_save_url_button"),
          ) {
            Text(text = stringResource(R.string.action_save_reload))
          }

          if (uiState.isUsingCustomUrl) {
            OutlinedButton(
              onClick = {
                onResetUrl()
                showUrlError = false
              },
              modifier = Modifier
                .height(48.dp)
                .testTag("settings_reset_url_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.RestartAlt,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = stringResource(R.string.action_reset))
            }
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      // Display toggles
      Text(
        text = stringResource(R.string.settings_section_display),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
      )

      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          SettingSwitchRow(
            icon = Icons.Rounded.ViewAgenda,
            title = stringResource(R.string.settings_show_toolbar),
            subtitle = stringResource(R.string.settings_show_toolbar_desc),
            checked = uiState.showToolbar,
            onCheckedChange = onToggleToolbar,
            testTag = "settings_toolbar_switch",
          )
          HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
            modifier = Modifier.padding(horizontal = 16.dp),
          )
          SettingSwitchRow(
            icon = Icons.Rounded.DesktopWindows,
            title = stringResource(R.string.settings_desktop_mode),
            subtitle = stringResource(R.string.settings_desktop_mode_desc),
            checked = uiState.desktopMode,
            onCheckedChange = onToggleDesktopMode,
            testTag = "settings_desktop_switch",
          )
          HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
            modifier = Modifier.padding(horizontal = 16.dp),
          )
          SettingSwitchRow(
            icon = Icons.Rounded.ZoomIn,
            title = stringResource(R.string.settings_zoom_enabled),
            subtitle = stringResource(R.string.settings_zoom_enabled_desc),
            checked = uiState.zoomEnabled,
            onCheckedChange = onToggleZoom,
            testTag = "settings_zoom_switch",
          )
        }
      }

      // Quick actions
      Text(
        text = stringResource(R.string.settings_section_actions),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        FilledTonalButton(
          onClick = onOpenBrowser,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("settings_open_browser_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = stringResource(R.string.action_open_browser))
        }

        OutlinedButton(
          onClick = onClearCache,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("settings_clear_cache_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.DeleteSweep,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = stringResource(R.string.action_clear_cache))
        }
      }

      // Helpful Apps Script & APK info cards
      InfoTipCard(
        icon = Icons.Rounded.Info,
        title = stringResource(R.string.settings_tip_title),
        body = stringResource(R.string.settings_tip_body),
      )
      InfoTipCard(
        icon = Icons.Rounded.Android,
        title = stringResource(R.string.settings_apk_title),
        body = stringResource(R.string.settings_apk_body),
      )
    }
  }
}

@Composable
private fun SettingSwitchRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onCheckedChange(!checked) }
      .padding(horizontal = 16.dp, vertical = 12.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.secondary,
      modifier = Modifier.size(22.dp),
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
    )
  }
}

@Composable
private fun InfoTipCard(
  icon: ImageVector,
  title: String,
  body: String,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier
          .padding(top = 2.dp)
          .size(20.dp),
      )
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(
          text = body,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
        )
      }
    }
  }
}
