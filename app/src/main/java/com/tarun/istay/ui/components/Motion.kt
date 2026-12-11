package com.tarun.istay.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tarun.istay.util.formatRupees
import kotlinx.coroutines.delay

/**
 * The motion toolkit for iStay. Apple's UI feels "alive" because of three things:
 *  1. Things react to your finger (cards shrink slightly when pressed, with a spring).
 *  2. Content arrives gracefully (fades and slides up, one item after another).
 *  3. Numbers move (amounts count up instead of just appearing).
 * Everything here uses springs, so motion feels physical rather than robotic.
 */

/** Springy, slightly bouncy motion used across the app. */
fun <T> iosSpring() = spring<T>(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow)

/**
 * A card that shrinks a little while pressed and springs back: the iOS "tap" feel.
 * Pass [brush] for a gradient card, or [color] for a plain one.
 * [onLongClick] is used for "long-press to delete".
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BouncyCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(24.dp),
    color: Color = MaterialTheme.colorScheme.surface,
    brush: Brush? = null,
    elevation: Dp = 10.dp,
    contentPadding: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "press-scale"
    )
    val dark = isSystemInDarkTheme()
    val clickable = onClick != null || onLongClick != null

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            // Soft, wide shadow in light mode; a hairline border in dark mode (shadows vanish on black).
            .shadow(
                elevation = if (dark) 0.dp else elevation,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.06f),
                spotColor = Color.Black.copy(alpha = 0.10f)
            )
            .then(if (dark && brush == null) Modifier.border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape) else Modifier)
            .clip(shape)
            .then(if (brush != null) Modifier.background(brush) else Modifier.background(color))
            .then(
                if (clickable) {
                    Modifier.combinedClickable(
                        interactionSource = interaction,
                        indication = ripple(),
                        onClick = { onClick?.invoke() },
                        // combinedClickable already gives a haptic buzz on long-press.
                        onLongClick = onLongClick
                    )
                } else Modifier
            )
    ) {
        Column(Modifier.padding(contentPadding), content = content)
    }
}

/**
 * Fades + slides its content up when it first appears, delayed by [index],
 * so lists "cascade" in. rememberSaveable means it doesn't replay when you
 * scroll back or return to the screen.
 */
@Composable
fun StaggeredItem(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!visible) {
            delay(45L * index.coerceAtMost(8))
            visible = true
        }
    }
    val alpha by animateFloatAsState(if (visible) 1f else 0f, tween(420), label = "enter-alpha")
    val offsetDp by animateFloatAsState(if (visible) 0f else 28f, iosSpring(), label = "enter-offset")
    val density = LocalDensity.current

    Box(
        modifier.graphicsLayer {
            this.alpha = alpha
            translationY = with(density) { offsetDp.dp.toPx() }
        }
    ) { content() }
}

/** A rupee amount that counts up from 0 (or from its old value) when it changes. */
@Composable
fun AnimatedRupees(
    amount: Long,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    durationMillis: Int = 900
) {
    var target by remember { mutableIntStateOf(0) }
    LaunchedEffect(amount) { target = amount.coerceIn(0, Int.MAX_VALUE.toLong()).toInt() }
    val animated by animateIntAsState(
        targetValue = target,
        animationSpec = tween(durationMillis, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        label = "rupees"
    )
    Text(formatRupees(animated.toLong()), style = style, color = color, modifier = modifier)
}
