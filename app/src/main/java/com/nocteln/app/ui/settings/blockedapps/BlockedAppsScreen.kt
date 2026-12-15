package com.nocteln.app.ui.settings.blockedapps

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nocteln.app.R
import com.nocteln.app.data.apps.InstalledApp
import com.nocteln.app.ui.components.SettingsTopBar
import com.nocteln.app.ui.theme.PlantFocusTheme

private val CardCorner = 16.dp

@Composable
fun BlockedAppsScreen(
    viewModel: BlockedAppsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BlockedAppsContent(
        isLoading = uiState.isLoading,
        installedApps = uiState.installedApps,
        blockedPackages = uiState.blockedPackages,
        onBack = onBack,
        onToggle = viewModel::setAppBlocked,
        modifier = modifier
    )
}

@Composable
fun BlockedAppsContent(
    isLoading: Boolean,
    installedApps: List<InstalledApp>,
    blockedPackages: Set<String>,
    onBack: () -> Unit,
    onToggle: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .padding(top = 20.dp)
    ) {
        SettingsTopBar(onBack = onBack, title = stringResource(R.string.blocked_apps_title))

        Text(
            text = stringResource(R.string.blocked_apps_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
        )

        // "3 selected" pill: how many apps are currently watched
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(start = 4.dp, top = 12.dp, bottom = 16.dp)
        ) {
            Text(
                text = pluralStringResource(
                    R.plurals.blocked_apps_selected, blockedPackages.size, blockedPackages.size
                ),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            // The rows look like one white card: the first and last rows get rounded corners
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                itemsIndexed(installedApps, key = { _, app -> app.packageName }) { index, app ->
                    BlockedAppRow(
                        label = app.label,
                        icon = app.icon,
                        isBlocked = app.packageName in blockedPackages,
                        shape = rowShape(index, installedApps.size),
                        showDivider = index < installedApps.lastIndex,
                        onToggle = { isBlocked -> onToggle(app.packageName, isBlocked) }
                    )
                }
            }
        }
    }
}

/** Rounded top corners for the first row, rounded bottom corners for the last one. */
private fun rowShape(index: Int, count: Int): Shape {
    val top = if (index == 0) CardCorner else 0.dp
    val bottom = if (index == count - 1) CardCorner else 0.dp
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}

/** One app: icon, name, checkbox. The whole row is tappable. */
@Composable
private fun BlockedAppRow(
    label: String,
    icon: ImageBitmap,
    isBlocked: Boolean,
    shape: Shape,
    showDivider: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .clip(shape) // so the ripple of the click stays inside the rounded corners
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
    ) {
        Row(
            modifier = Modifier
                .toggleable(value = isBlocked, onValueChange = onToggle, role = Role.Checkbox)
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                bitmap = icon,
                contentDescription = null, // the name is written right next to it
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            // onCheckedChange = null: the row already handles the click
            Checkbox(checked = isBlocked, onCheckedChange = null)
        }
        if (showDivider) {
            // Starts after the icon, like the Settings cards
            HorizontalDivider(
                modifier = Modifier.padding(start = 70.dp, end = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
    }
}

// --- Previews ---

@Preview(showSystemUi = true, name = "App list")
@Composable
private fun BlockedAppsListPreview() {
    PlantFocusTheme {
        // Fake icon: the preview can't reach the PackageManager, so we reuse our own image
        val fakeIcon = ImageBitmap.imageResource(R.drawable.plant)
        val apps = listOf(
            InstalledApp(label = "Discord", packageName = "com.discord", icon = fakeIcon),
            InstalledApp(label = "Instagram", packageName = "com.instagram.android", icon = fakeIcon),
            InstalledApp(label = "Spotify", packageName = "com.spotify.music", icon = fakeIcon),
            InstalledApp(label = "TikTok", packageName = "com.zhiliaoapp.musically", icon = fakeIcon),
            InstalledApp(label = "YouTube", packageName = "com.google.android.youtube", icon = fakeIcon)
        )

        Surface(color = MaterialTheme.colorScheme.background) {
            BlockedAppsContent(
                isLoading = false,
                installedApps = apps,
                blockedPackages = setOf(
                    "com.instagram.android",
                    "com.zhiliaoapp.musically",
                    "com.google.android.youtube"
                ),
                onBack = {},
                onToggle = { _, _ -> }
            )
        }
    }
}

@Preview(showSystemUi = true, name = "Loading")
@Composable
private fun BlockedAppsLoadingPreview() {
    PlantFocusTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            BlockedAppsContent(
                isLoading = true,
                installedApps = emptyList(),
                blockedPackages = emptySet(),
                onBack = {},
                onToggle = { _, _ -> }
            )
        }
    }
}