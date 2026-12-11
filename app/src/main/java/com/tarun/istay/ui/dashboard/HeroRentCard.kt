package com.tarun.istay.ui.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tarun.istay.domain.RentStatus
import com.tarun.istay.ui.components.AnimatedRupees
import com.tarun.istay.ui.theme.Gradients
import com.tarun.istay.util.days
import com.tarun.istay.util.formatShortDate
import com.tarun.istay.util.monthName

/** Which gradient + texts to show for each rent status. */
private enum class HeroKind { PAID, DUE, OVERDUE }

private val RentStatus.kind: HeroKind
    get() = when (this) {
        is RentStatus.Paid -> HeroKind.PAID
        is RentStatus.DueIn -> HeroKind.DUE
        is RentStatus.Overdue -> HeroKind.OVERDUE
    }

/**
 * The star of the Home screen, like the Apple Wallet card for your rent.
 * - Background gradient crossfades between green (paid), indigo (due) and red (overdue).
 * - The amount counts up.
 * - A progress ring fills up; when overdue it gently pulses.
 * - A soft light "sheen" drifts across the card.
 */
@Composable
fun HeroRentCard(status: RentStatus, monthlyRent: Long, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier
            .fillMaxWidth()
            .shadow(24.dp, shape, ambientColor = Color.Black.copy(alpha = 0.15f), spotColor = Color.Black.copy(alpha = 0.25f))
            .clip(shape)
    ) {
        // 1. Background gradient, crossfading when the status changes (e.g. you log a payment).
        Crossfade(targetState = status.kind, animationSpec = tween(700), label = "hero-bg", modifier = Modifier.matchParentSize()) { kind ->
            val brush = when (kind) {
                HeroKind.PAID -> Gradients.paid
                HeroKind.DUE -> Gradients.due
                HeroKind.OVERDUE -> Gradients.overdue
            }
            Box(Modifier.fillMaxSize().background(brush))
        }

        // 2. A slow diagonal light sheen, which gives the card depth.
        val sheen = rememberInfiniteTransition(label = "sheen")
        val sheenX by sheen.animateFloat(
            initialValue = -1f,
            targetValue = 2f,
            animationSpec = infiniteRepeatable(tween(6000, easing = FastOutSlowInEasing), RepeatMode.Restart),
            label = "sheen-x"
        )
        Canvas(Modifier.matchParentSize()) {
            val x = size.width * sheenX
            drawRect(
                Brush.linearGradient(
                    colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.12f), Color.Transparent),
                    start = Offset(x - size.width * 0.4f, 0f),
                    end = Offset(x, size.height)
                )
            )
        }

        // 3. Content
        Row(
            Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "${monthName(status.month).uppercase()} RENT",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.75f)
                )
                AnimatedRupees(monthlyRent, style = MaterialTheme.typography.displaySmall, color = Color.White)

                // The headline slides/fades when the status changes.
                AnimatedContent(
                    targetState = headline(status),
                    transitionSpec = { (fadeIn(tween(300)) + scaleIn(initialScale = 0.92f)).togetherWith(fadeOut(tween(200))) },
                    label = "hero-headline"
                ) { text ->
                    Text(text, style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
                Text(detail(status), style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
            }
            ProgressRing(status)
        }
    }
}

private fun headline(status: RentStatus): String = when (status) {
    is RentStatus.Paid -> "Paid. You're all set ✓"
    is RentStatus.DueIn -> when (status.days) {
        0L -> "Due today"
        1L -> "Due tomorrow"
        else -> "Due in ${days(status.days)}"
    }
    is RentStatus.Overdue -> "Overdue by ${days(status.daysLate)}"
}

private fun detail(status: RentStatus): String = when (status) {
    is RentStatus.Paid -> "Next due ${formatShortDate(status.nextDueDate)}"
    is RentStatus.DueIn -> "Due ${formatShortDate(status.dueDate)}"
    is RentStatus.Overdue -> "Was due ${formatShortDate(status.dueDate)}"
}

/** Circular ring that animates to how far through the rent cycle you are. */
@Composable
private fun ProgressRing(status: RentStatus) {
    val target = when (status) {
        is RentStatus.Paid -> 1f
        is RentStatus.Overdue -> 1f
        is RentStatus.DueIn -> (1f - status.days / 30f).coerceIn(0.06f, 1f)
    }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(target) { progress.animateTo(target, tween(1100, easing = FastOutSlowInEasing)) }

    // Overdue: a gentle "breathing" pulse to draw the eye, without being alarming.
    val pulse = rememberInfiniteTransition(label = "pulse")
    val pulseScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (status is RentStatus.Overdue) 1.07f else 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse-scale"
    )

    Box(
        Modifier
            .size(92.dp)
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.matchParentSize()) {
            val stroke = 9.dp.toPx()
            val inset = stroke / 2
            drawArc(
                color = Color.White.copy(alpha = 0.22f),
                startAngle = 0f, sweepAngle = 360f, useCenter = false,
                topLeft = Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
                style = Stroke(stroke)
            )
            drawArc(
                color = Color.White,
                startAngle = -90f, sweepAngle = 360f * progress.value, useCenter = false,
                topLeft = Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            when (status) {
                is RentStatus.Paid -> Text("✓", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                is RentStatus.DueIn -> {
                    Text(
                        if (status.days == 0L) "!" else status.days.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(if (status.days == 0L) "today" else "days", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                }
                is RentStatus.Overdue -> {
                    Text(status.daysLate.toString(), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Text("late", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                }
            }
        }
    }
}
