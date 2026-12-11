package com.nocteln.app.ui.friction

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nocteln.app.R
import com.nocteln.app.data.buddy.BuddyMood
import com.nocteln.app.data.buddy.MAX_BUDDY_HEALTH
import com.nocteln.app.ui.theme.PlantFocusTheme
import kotlinx.coroutines.launch

// --- Stateful entry point: reads the ViewModel, then delegates to FrictionContent ---

@Composable
fun FrictionScreen(
    viewModel: FrictionViewModel,
    appName: String,
    onContinue: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    // The system back gesture behaves like the "Back" button (no free "Continue")
    BackHandler { onBack() }

    FrictionContent(
        appName = appName,
        remainingSeconds = uiState.remainingSeconds,
        totalSeconds = uiState.totalSeconds,
        canContinue = uiState.canContinue,
        buddyHealth = uiState.buddyHealth,
        onBack = onBack,
        onContinue = {
            scope.launch {
                viewModel.applyContinuePenalty()
                onContinue()
            }
        },
        modifier = modifier
    )
}

// --- Stateless UI: only plain values and callbacks, so previews work ---

@Composable
fun FrictionContent(
    appName: String,
    remainingSeconds: Int,
    totalSeconds: Int,
    canContinue: Boolean,
    buddyHealth: Int,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mood = BuddyMood.getMoodFromHealth(buddyHealth)

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .safeDrawingPadding() // stay clear of the status bar and gesture bar
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header: which app, and the question
            Text(
                text = stringResource(R.string.friction_opening, appName).uppercase(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.friction_title),
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            // Middle: the buddy inside a ring that empties while we wait
            CountdownRing(
                remainingSeconds = remainingSeconds,
                totalSeconds = totalSeconds,
                buddyHealth = buddyHealth
            )
            Text(
                text = stringResource(moodTitle(mood)),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 20.dp)
            )
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(top = 14.dp)
            ) {
                Text(
                    text = stringResource(R.string.friction_mood_wait, buddyHealth, totalSeconds),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Bottom: "Back" is the easy, highlighted choice
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
            ) {
                Text(stringResource(R.string.friction_back))
            }
            OutlinedButton(
                onClick = onContinue,
                enabled = canContinue,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .padding(top = 10.dp)
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = if (canContinue) {
                        stringResource(R.string.friction_continue_to, appName)
                    } else {
                        stringResource(R.string.friction_continue_in, appName, remainingSeconds)
                    },
                    // "tnum": equal-width digits, so the countdown doesn't wiggle
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum")
                )
            }
            Text(
                text = stringResource(R.string.friction_footnote),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}

/** Ring that empties smoothly from full to empty, with the buddy in the middle. */
@Composable
private fun CountdownRing(
    remainingSeconds: Int,
    totalSeconds: Int,
    buddyHealth: Int,
    modifier: Modifier = Modifier
) {
    // Animate over 1 s (the time between two ticks), so the ring moves continuously
    val progress by animateFloatAsState(
        targetValue = if (totalSeconds > 0) remainingSeconds / totalSeconds.toFloat() else 0f,
        animationSpec = tween(durationMillis = 1000, easing = LinearEasing),
        label = "frictionRing"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val ringColor = MaterialTheme.colorScheme.tertiary

    Box(contentAlignment = Alignment.Center, modifier = modifier.size(240.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 8.dp.toPx()
            val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            val inset = strokeWidth / 2
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(inset, inset)

            // Grey full circle behind
            drawArc(trackColor, 0f, 360f, false, topLeft, arcSize, style = stroke)
            // Remaining time, starting at 12 o'clock and going clockwise
            drawArc(ringColor, -90f, 360f * progress, false, topLeft, arcSize, style = stroke)
        }
        Image(
            painter = painterResource(R.drawable.plant),
            contentDescription = stringResource(R.string.home_buddy_description),
            modifier = Modifier
                .size(140.dp)
                // Same fading rule as the home screen
                .alpha(0.45f + 0.55f * buddyHealth / MAX_BUDDY_HEALTH)
        )
    }
}

@StringRes
private fun moodTitle(mood: BuddyMood): Int = when (mood) {
    BuddyMood.THRIVING -> R.string.mood_title_thriving
    BuddyMood.HAPPY -> R.string.mood_title_happy
    BuddyMood.NEUTRAL -> R.string.mood_title_neutral
    BuddyMood.SAD -> R.string.mood_title_sad
    BuddyMood.NEGLECTED -> R.string.mood_title_neglected
}

// --- Previews ---

@Preview(showSystemUi = true, name = "Waiting")
@Composable
private fun FrictionWaitingPreview() {
    PlantFocusTheme {
        FrictionContent(
            appName = "TikTok",
            remainingSeconds = 14,
            totalSeconds = 21,
            canContinue = false,
            buddyHealth = 35,
            onBack = {},
            onContinue = {}
        )
    }
}

@Preview(showSystemUi = true, name = "Can continue")
@Composable
private fun FrictionDonePreview() {
    PlantFocusTheme {
        FrictionContent(
            appName = "YouTube",
            remainingSeconds = 0,
            totalSeconds = 8,
            canContinue = true,
            buddyHealth = 85,
            onBack = {},
            onContinue = {}
        )
    }
}
