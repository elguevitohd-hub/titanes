package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ComicInk
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.TextSecondary

/**
 * Bold comic-panel container with crisp ink border and hard offset drop shadow.
 */
@Composable
fun ComicPanel(
    modifier: Modifier = Modifier,
    backgroundColor: Color = SurfaceCard,
    borderColor: Color = SurfaceCardBorder,
    borderWidth: Dp = 2.dp,
    shadowOffset: Dp = 4.dp,
    shape: Shape = RoundedCornerShape(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier) {
        if (shadowOffset > 0.dp) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = shadowOffset, y = shadowOffset)
                    .clip(shape)
                    .background(ComicInk.copy(alpha = 0.85f))
            )
        }
        Box(
            modifier = Modifier
                .clip(shape)
                .background(backgroundColor)
                .border(BorderStroke(borderWidth, borderColor), shape),
            content = content
        )
    }
}

/**
 * Punchy comic action button with tactile press scale, hard shadow, and bold typography.
 */
@Composable
fun ComicButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    enabled: Boolean = true,
    height: Dp = 54.dp,
    testTag: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.95f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "comic_btn_scale"
    )
    val shape = RoundedCornerShape(14.dp)
    val bg = if (enabled) containerColor else SurfaceCardBorder.copy(alpha = 0.55f)
    val fg = if (enabled) contentColor else TextSecondary.copy(alpha = 0.7f)

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .scale(scale)
            .height(height + 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(x = 3.dp, y = 4.dp)
                .clip(shape)
                .background(ComicInk)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            bg.copy(alpha = 1f),
                            bg.copy(
                                red = (bg.red * 0.85f).coerceIn(0f, 1f),
                                green = (bg.green * 0.85f).coerceIn(0f, 1f),
                                blue = (bg.blue * 0.85f).coerceIn(0f, 1f)
                            )
                        )
                    )
                )
                .border(2.5.dp, ComicInk, shape)
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = fg,
                    fontSize = MaterialTheme.typography.headlineMedium.fontSize
                ),
                maxLines = 1
            )
        }
    }
}

/**
 * Compact comic badge pill used for mission type, status, level, or combo.
 */
@Composable
fun ComicBadge(
    text: String,
    backgroundColor: Color,
    contentColor: Color = ComicInk,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = backgroundColor,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.5.dp, ComicInk)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                color = contentColor,
                fontWeight = FontWeight.ExtraBold
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

/**
 * Hero attribute progress bar (Poder, Velocidad, Energía) with segmented comic look.
 */
@Composable
fun ComicStatBar(
    label: String,
    value: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = "${(value * 100).toInt()}",
                style = MaterialTheme.typography.labelSmall,
                color = color
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(ComicInk.copy(alpha = 0.7f))
                .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(value.coerceIn(0f, 1f))
                    .height(8.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(color.copy(alpha = 0.75f), color)
                        )
                    )
            )
        }
    }
}

/**
 * Subtle halftone dot overlay drawn efficiently via Canvas for authentic comic texture.
 */
@Composable
fun HalftoneOverlay(
    modifier: Modifier = Modifier,
    dotColor: Color = Color.White.copy(alpha = 0.04f),
    spacing: Dp = 18.dp,
    dotRadius: Dp = 1.6.dp
) {
    Canvas(modifier = modifier) {
        val step = spacing.toPx()
        val r = dotRadius.toPx()
        var y = step / 2f
        var row = 0
        while (y < size.height) {
            var x = if (row % 2 == 0) step / 2f else step
            while (x < size.width) {
                drawCircle(color = dotColor, radius = r, center = Offset(x, y))
                x += step
            }
            y += step
            row++
        }
    }
}
