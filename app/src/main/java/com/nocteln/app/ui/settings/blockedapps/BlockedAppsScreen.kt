package com.nocteln.app.ui.settings.blockedapps

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nocteln.app.R
import com.nocteln.app.data.apps.InstalledApp
import com.nocteln.app.ui.components.SettingsTopBar
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun BlockedAppsScreen(
    viewModel: BlockedAppsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BlockedAppsContent(
        onBack = onBack,
        onToggle = viewModel::setAppBlocked,
        isLoading = uiState.isLoading,
        installedApps = uiState.installedApps,
        blockedPackages = uiState.blockedPackages
    )

}

@Composable
fun BlockedAppsContent(
    onBack: () -> Unit,
    onToggle: (String, Boolean) -> Unit,
    isLoading: Boolean,
    installedApps: List<InstalledApp>,
    blockedPackages: Set<String>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        SettingsTopBar(onBack = onBack, title = stringResource(R.string.blocked_apps_title))
        Text(stringResource(R.string.blocked_apps_subtitle))
        if (isLoading)
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(installedApps, key = { it.packageName }) { app ->
                    BlockedAppRow(
                        label = app.label,
                        isBlocked = app.packageName in blockedPackages,
                        onToggle = { isBlocked -> onToggle(app.packageName, isBlocked) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BlockedAppRow(
    label: String,
    isBlocked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(modifier = Modifier.toggleable(
        value = isBlocked,
        onValueChange = { onToggle(it) },
        role = Role.Checkbox
    ).fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Checkbox(checked = isBlocked, onCheckedChange = null)
    }
}