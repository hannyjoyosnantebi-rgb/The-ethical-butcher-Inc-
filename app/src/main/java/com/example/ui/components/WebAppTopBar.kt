package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun WebAppTopBar(
  title: String,
  currentUrl: String,
  isLoading: Boolean,
  progress: Int,
  canGoBack: Boolean,
  canGoForward: Boolean,
  onBackClick: () -> Unit,
  onForwardClick: () -> Unit,
  onHomeClick: () -> Unit,
  onReloadClick: () -> Unit,
  onSettingsClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val displayTitle = title.ifBlank { stringResource(R.string.app_name) }
  val isHttps = currentUrl.startsWith("https://")

  Surface(
    modifier = modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Brand glyph + Title & Security badge
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Code,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(20.dp),
          )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.Center,
        ) {
          Text(
            text = displayTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            if (isHttps) {
              Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(12.dp),
              )
            }
            Text(
              text = stringResource(R.string.app_subtitle),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        if (canGoBack) {
          IconButton(
            onClick = onBackClick,
            modifier = Modifier.testTag("toolbar_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        if (canGoForward) {
          IconButton(
            onClick = onForwardClick,
            modifier = Modifier.testTag("toolbar_forward_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = stringResource(R.string.cd_forward),
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        IconButton(
          onClick = onHomeClick,
          modifier = Modifier.testTag("toolbar_home_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Home,
            contentDescription = stringResource(R.string.cd_home),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        IconButton(
          onClick = onReloadClick,
          modifier = Modifier.testTag("toolbar_reload_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = stringResource(R.string.cd_reload),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        IconButton(
          onClick = onSettingsClick,
          modifier = Modifier.testTag("toolbar_settings_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Tune,
            contentDescription = stringResource(R.string.cd_settings),
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }

      Box(modifier = Modifier.fillMaxWidth().height(2.5.dp)) {
        HorizontalDivider(
          thickness = 1.dp,
          color = MaterialTheme.colorScheme.outlineVariant,
          modifier = Modifier.align(Alignment.BottomCenter),
        )
        androidx.compose.animation.AnimatedVisibility(
          visible = isLoading,
          enter = fadeIn(),
          exit = fadeOut(),
        ) {
          val normalizedProgress = (progress / 100f).coerceIn(0.05f, 1f)
          LinearProgressIndicator(
            progress = { normalizedProgress },
            modifier = Modifier
              .fillMaxWidth()
              .height(2.5.dp)
              .testTag("webview_progress_bar"),
            color = MaterialTheme.colorScheme.secondary,
            trackColor = MaterialTheme.colorScheme.secondaryContainer,
          )
        }
      }
    }
  }
}

@Composable
fun FullscreenControlPill(
  onReloadClick: () -> Unit,
  onSettingsClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = CircleShape,
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
    shadowElevation = 6.dp,
    tonalElevation = 4.dp,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 4.dp),
    ) {
      IconButton(
        onClick = onReloadClick,
        modifier = Modifier.testTag("floating_reload_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Refresh,
          contentDescription = stringResource(R.string.cd_reload),
          tint = MaterialTheme.colorScheme.onSurface,
        )
      }
      IconButton(
        onClick = onSettingsClick,
        modifier = Modifier.testTag("floating_settings_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Tune,
          contentDescription = stringResource(R.string.cd_settings),
          tint = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}
