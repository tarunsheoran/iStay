package com.tarun.istay.ui.onboarding

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tarun.istay.ui.components.BadgeCircle
import com.tarun.istay.ui.components.PrimaryButton
import com.tarun.istay.ui.components.StaggeredItem
import com.tarun.istay.ui.theme.IStayTheme

/**
 * Stateful wrapper: gets the ViewModel and passes plain data down.
 * The actual UI (OnboardingContent) takes no ViewModel, so it can be previewed.
 */
@Composable
fun OnboardingScreen(
    onSaved: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.saved) {
        if (state.saved) onSaved()
    }

    OnboardingContent(
        state = state,
        onFormChange = viewModel::onFormChange,
        onSave = viewModel::save
    )
}

@Composable
fun OnboardingContent(
    state: OnboardingUiState,
    onFormChange: (RentalForm) -> Unit,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        WelcomeHero()

        Column(Modifier.padding(horizontal = 16.dp)) {
            StaggeredItem(3) {
                Row(
                    Modifier.padding(top = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Feature("⏰", "Reminders", Modifier.weight(1f))
                    Feature("🧾", "HRA receipts", Modifier.weight(1f))
                    Feature("🔒", "Offline", Modifier.weight(1f))
                }
            }

            StaggeredItem(4) {
                RentalFormFields(
                    form = state.form,
                    errors = state.errors,
                    onFormChange = onFormChange,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(Modifier.height(24.dp))
            PrimaryButton(text = "Get started", onClick = onSave, isLoading = state.isSaving)
            Text(
                "Your data stays on this phone. No account needed.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 40.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

/** Big welcome header: drifting gradient "aurora" + floating app icon + headline. */
@Composable
private fun WelcomeHero() {
    val motion = rememberInfiniteTransition(label = "hero")
    val drift by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(7000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "drift"
    )
    val bob by motion.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob"
    )

    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
    ) {
        // Moving aurora: two soft colour blobs that slowly drift across a teal gradient.
        Canvas(Modifier.matchParentSize()) {
            drawRect(Brush.linearGradient(listOf(Color(0xFF064E40), Color(0xFF0E7C66), Color(0xFF14B8A6))))
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF5EEAD4).copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(size.width * (0.2f + 0.6f * drift), size.height * 0.25f),
                    radius = size.width * 0.6f
                ),
                radius = size.width * 0.6f,
                center = Offset(size.width * (0.2f + 0.6f * drift), size.height * 0.25f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF6366F1).copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(size.width * (0.9f - 0.6f * drift), size.height * 0.9f),
                    radius = size.width * 0.55f
                ),
                radius = size.width * 0.55f,
                center = Offset(size.width * (0.9f - 0.6f * drift), size.height * 0.9f)
            )
        }

        Column(
            Modifier
                .statusBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 40.dp, bottom = 36.dp)
        ) {
            StaggeredItem(0) {
                Box(
                    Modifier
                        .graphicsLayer { translationY = bob * density }
                        .size(72.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Home, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                }
            }
            StaggeredItem(1) {
                Text(
                    "Your rent,\nsorted.",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White,
                    modifier = Modifier.padding(top = 28.dp)
                )
            }
            StaggeredItem(2) {
                Text(
                    "Track payments, never miss a due date, and get HRA receipts in one tap.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun Feature(emoji: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BadgeCircle(emoji, background = MaterialTheme.colorScheme.primaryContainer, size = 40)
        Text(label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 8.dp))
    }
}

/** Kept for any screen still using the old name; same as PrimaryButton. */
@Composable
fun SaveButton(text: String, isSaving: Boolean, onClick: () -> Unit) {
    PrimaryButton(text = text, onClick = onClick, isLoading = isSaving)
}

@Preview(showBackground = true, heightDp = 1600)
@Composable
private fun OnboardingPreview() {
    IStayTheme {
        OnboardingContent(state = OnboardingUiState(), onFormChange = {}, onSave = {})
    }
}
