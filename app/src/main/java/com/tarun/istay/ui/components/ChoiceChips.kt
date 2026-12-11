package com.tarun.istay.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp

data class ChipOption<T>(val value: T, val label: String, val emoji: String)

/**
 * A row of pill chips (e.g. UPI · Cash · Bank · Cheque). The selected chip fills
 * with the brand colour and pops slightly, with a haptic tick.
 */
@Composable
fun <T> ChoiceChips(
    options: List<ChipOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            val isSelected = option.value == selected
            val colors = MaterialTheme.colorScheme
            val bg by animateColorAsState(if (isSelected) colors.primary else colors.surface, label = "chip-bg")
            val fg by animateColorAsState(if (isSelected) colors.onPrimary else colors.onSurface, label = "chip-fg")
            val scale by animateFloatAsState(if (isSelected) 1.04f else 1f, iosSpring(), label = "chip-scale")

            Row(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(CircleShape)
                    .background(bg)
                    .border(BorderStroke(1.dp, if (isSelected) colors.primary else colors.outlineVariant), CircleShape)
                    .clickable {
                        if (!isSelected) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(option.value)
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(option.emoji, style = MaterialTheme.typography.bodyMedium)
                Text(
                    option.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = fg,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
        }
    }
}
