package com.tarun.istay.ui.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.tarun.istay.domain.MonthSpend
import com.tarun.istay.ui.components.BouncyCard
import com.tarun.istay.ui.components.iosSpring
import com.tarun.istay.ui.theme.Amber
import com.tarun.istay.util.formatRupees
import kotlinx.coroutines.delay
import java.time.format.DateTimeFormatter

private val shortMonth = DateTimeFormatter.ofPattern("MMM")

/**
 * "Last 6 months" stacked bar chart: rent (brand colour) + bills (amber).
 * Bars grow up one after another; tap a bar to see that month's numbers.
 * Drawn with plain composables, no chart library needed.
 */
@Composable
fun SpendingChart(months: List<MonthSpend>, modifier: Modifier = Modifier) {
    if (months.isEmpty()) return
    var selected by rememberSaveable { mutableIntStateOf(months.lastIndex) }
    val haptics = LocalHapticFeedback.current
    val max = (months.maxOf { it.total }).coerceAtLeast(1L).toFloat()
    val sel = months[selected.coerceIn(0, months.lastIndex)]
    val rentColor = MaterialTheme.colorScheme.primary

    BouncyCard(modifier = modifier.fillMaxWidth()) {
        Text("HOUSING COST · LAST 6 MONTHS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        // Selected month's numbers, which swap with a fade when you tap another bar.
        AnimatedContent(
            targetState = sel,
            transitionSpec = { fadeIn(tween(220)).togetherWith(fadeOut(tween(150))) },
            label = "chart-selection"
        ) { m ->
            Column(Modifier.padding(top = 6.dp, bottom = 14.dp)) {
                Text(formatRupees(m.total), style = MaterialTheme.typography.headlineSmall)
                Text(
                    "${m.month.format(DateTimeFormatter.ofPattern("MMMM yyyy"))} · rent ${formatRupees(m.rent)} + bills ${formatRupees(m.bills)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .height(150.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            months.forEachIndexed { index, m ->
                Bar(
                    rentFraction = m.rent / max,
                    billsFraction = m.bills / max,
                    label = m.month.format(shortMonth),
                    index = index,
                    selected = index == selected,
                    rentColor = rentColor,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selected = index
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Legend("Rent", rentColor)
            Legend("Bills", Amber)
        }
    }
}

@Composable
private fun Bar(
    rentFraction: Float,
    billsFraction: Float,
    label: String,
    index: Int,
    selected: Boolean,
    rentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Grow from 0, each bar starting a little after the previous one.
    val grow = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(80L * index)
        grow.animateTo(1f, iosSpring())
    }
    val alpha by animateFloatAsState(if (selected) 1f else 0.45f, tween(250), label = "bar-alpha")
    val barArea = 118.dp

    Column(
        modifier
            .fillMaxHeight()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Column(
            Modifier
                .width(22.dp)
                .clip(RoundedCornerShape(8.dp))
        ) {
            val billsHeight = barArea * (billsFraction * grow.value)
            val rentHeight = barArea * (rentFraction * grow.value)
            if (billsFraction > 0f) Box(Modifier.fillMaxWidth().height(billsHeight).background(Amber.copy(alpha = alpha)))
            if (rentFraction > 0f) Box(Modifier.fillMaxWidth().height(rentHeight).background(rentColor.copy(alpha = alpha)))
            if (rentFraction == 0f && billsFraction == 0f) {
                // Empty month: a tiny grey stub so the axis still reads.
                Box(Modifier.fillMaxWidth().height(4.dp).background(MaterialTheme.colorScheme.outlineVariant))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun Legend(text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Text(text, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(start = 6.dp))
    }
}
