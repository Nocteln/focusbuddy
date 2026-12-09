package com.nocteln.app.ui.friction

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

@Composable
fun FrictionScreen(
    viewModel: FrictionViewModel,
    onContinue: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    BackHandler {
        onBack()
    }

    FrictionContent(
        uiState.remainingSeconds,
        uiState.totalSeconds,
        uiState.canContinue,
        onBack = { onBack() },
        onContinue = {
        scope.launch {
            viewModel.applyContinuePenalty()
            onContinue()
        }
    })
}

@Composable
fun FrictionContent(
    remainingSeconds: Int,
    totalSeconds: Int,
    canContinue: Boolean,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(text = "Remaining: $remainingSeconds / $totalSeconds")
        Row() {
            Button(onBack) {
                Text(text = "Retour")
            }
            Button(onClick = onContinue, enabled = canContinue) {
                Text(text = "Continuer")
            }
        }
    }
}