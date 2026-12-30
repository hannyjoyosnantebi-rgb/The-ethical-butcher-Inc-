package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GppMaybe
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.WebAppError
import com.example.ui.WebAppErrorType
import com.example.ui.theme.OnWarningContainerDark
import com.example.ui.theme.OnWarningContainerLight
import com.example.ui.theme.WarningContainerDark
import com.example.ui.theme.WarningContainerLight

@Composable
fun WebAppInitialLoadingOverlay(
  progress: Int,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          ),
        ),
      ),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
      modifier = Modifier
        .padding(horizontal = 32.dp)
        .widthIn(max = 360.dp),
    ) {
      Box(
        modifier = Modifier
          .size(72.dp)
          .clip(RoundedCornerShape(22.dp))
          .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Code,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.size(38.dp),
        )
      }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = stringResource(R.string.loading_title),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onBackground,
          textAlign = TextAlign.Center,
        )
        Text(
          text = stringResource(R.string.loading_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }

      Spacer(modifier = Modifier.height(4.dp))

      if (progress in 1..99) {
        CircularProgressIndicator(
          progress = { progress / 100f },
          color = MaterialTheme.colorScheme.secondary,
          trackColor = MaterialTheme.colorScheme.secondaryContainer,
          strokeWidth = 3.5.dp,
          modifier = Modifier.size(36.dp),
        )
      } else {
        CircularProgressIndicator(
          color = MaterialTheme.colorScheme.secondary,
          trackColor = MaterialTheme.colorScheme.secondaryContainer,
          strokeWidth = 3.5.dp,
          modifier = Modifier.size(36.dp),
        )
      }
    }
  }
}

@Composable
fun WebAppErrorOverlay(
  error: WebAppError,
  onRetryClick: () -> Unit,
  onOpenBrowserClick: () -> Unit,
  onSettingsClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val icon = when (error.type) {
    WebAppErrorType.OFFLINE -> Icons.Rounded.CloudOff
    WebAppErrorType.SSL -> Icons.Rounded.GppMaybe
    WebAppErrorType.RENDERER_CRASH -> Icons.Rounded.Refresh
    WebAppErrorType.GENERIC -> Icons.Rounded.ErrorOutline
  }

  val titleRes = when (error.type) {
    WebAppErrorType.OFFLINE -> R.string.error_offline_title
    WebAppErrorType.SSL -> R.string.error_ssl_title
    WebAppErrorType.RENDERER_CRASH -> R.string.error_renderer_title
    WebAppErrorType.GENERIC -> R.string.error_load_title
  }

  val bodyRes = when (error.type) {
    WebAppErrorType.OFFLINE -> R.string.error_offline_body
    WebAppErrorType.SSL -> R.string.error_ssl_body
    WebAppErrorType.RENDERER_CRASH -> R.string.error_renderer_body
    WebAppErrorType.GENERIC -> R.string.error_load_body
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 2.dp,
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 420.dp),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Box(
          modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.errorContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.size(30.dp),
          )
        }

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
          Text(
            text = stringResource(bodyRes),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          if (!error.detail.isNullOrBlank()) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.padding(top = 4.dp),
            ) {
              Text(
                text = error.detail,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          }
        }

        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = onRetryClick,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("error_retry_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.action_retry))
          }

          FilledTonalButton(
            onClick = onOpenBrowserClick,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("error_open_browser_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.action_open_browser))
          }

          OutlinedButton(
            onClick = onSettingsClick,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("error_settings_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Tune,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.action_settings))
          }
        }
      }
    }
  }
}

@Composable
fun GoogleAuthWarningBanner(
  onOpenBrowserClick: () -> Unit,
  onDismissClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDark = isSystemInDarkTheme()
  val containerColor = if (isDark) WarningContainerDark else WarningContainerLight
  val contentColor = if (isDark) OnWarningContainerDark else OnWarningContainerLight

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 8.dp),
    shape = RoundedCornerShape(16.dp),
    color = containerColor,
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
      ) {
        Icon(
          imageVector = Icons.Rounded.Info,
          contentDescription = null,
          tint = contentColor,
          modifier = Modifier
            .padding(top = 2.dp)
            .size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.auth_banner_title),
            style = MaterialTheme.typography.titleSmall,
            color = contentColor,
          )
          Text(
            text = stringResource(R.string.auth_banner_body),
            style = MaterialTheme.typography.bodySmall,
            color = contentColor.copy(alpha = 0.9f),
          )
        }
        IconButton(
          onClick = onDismissClick,
          modifier = Modifier.testTag("auth_banner_dismiss_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.cd_dismiss),
            tint = contentColor,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      Row(
        modifier = Modifier.padding(start = 30.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        TextButton(
          onClick = onOpenBrowserClick,
          modifier = Modifier.testTag("auth_banner_open_browser_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_open_browser),
            color = contentColor,
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}
