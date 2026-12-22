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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ComicInk
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViceCoral
import com.example.ui.theme.ViceHotPink
import com.example.ui.theme.ViceSunsetGold

/**
 * Smoked-glass GTA VI dossier panel with razor-sharp gradient neon rim,
 * subtle top specular highlight, and ambient obsidian depth glow.
 */
@Composable
fun ComicPanel(
    modifier: Modifier = Modifier,
    backgroundColor: Color = SurfaceCard,
    borderColor: Color = SurfaceCardBorder,
    borderWidth: Dp = 1.5.dp,
    shadowOffset: Dp = 3.dp,
    shape: Shape = RoundedCornerShape(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val rimBrush = remember(borderColor) {
        Brush.linearGradient(
            listOf(
                borderColor.copy(alpha = 0.95f),
                Color.White.copy(alpha = 0.22f),
                borderColor.copy(alpha = 0.35f),
                borderColor.copy(alpha = 0.78f)
            )
        )
    }
    val glassFill = remember(backgroundColor) {
        Brush.verticalGradient(
            listOf(
                backgroundColor.copy(alpha = (backgroundColor.alpha * 0.98f).coerceIn(0f, 1f)),
                Color(
                    red = (backgroundColor.red * 0.72f).coerceIn(0f, 1f),
                    green = (backgroundColor.green * 0.65f).coerceIn(0f, 1f),
                    blue = (backgroundColor.blue * 0.85f).coerceIn(0f, 1f),
                    alpha = (backgroundColor.alpha * 0.96f).coerceIn(0f, 1f)
                )
            )
        )
    }

    Box(modifier = modifier) {
        if (shadowOffset > 0.dp) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 0.dp, y = shadowOffset)
                    .clip(shape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                borderColor.copy(alpha = 0.16f),
                                ComicInk.copy(alpha = 0.78f)
                            )
                        )
                    )
            )
        }
        Box(
            modifier = Modifier
                .clip(shape)
                .background(glassFill)
                .drawBehind {
                    // Subtle top specular glass gleam
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.28f), Color.Transparent)
                        ),
                        start = Offset(0f, 1.5f),
                        end = Offset(size.width, 1.5f),
                        strokeWidth = 2f
                    )
                    // Soft corner aura glow from the accent color
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(borderColor.copy(alpha = 0.11f), Color.Transparent),
                            center = Offset(size.width * 0.9f, 0f),
                            radius = size.minDimension * 0.9f
                        ),
                        radius = size.minDimension * 0.9f,
                        center = Offset(size.width * 0.9f, 0f)
                    )
                }
                .border(BorderStroke(borderWidth.coerceAtMost(2.2.dp), rimBrush), shape),
            content = content
        )
    }
}

/**
 * Sleek beveled GTA VI action bar with sunset/neon gradient sheen, specular rim,
 * luminous under-glow, and crisp tactile spring press feedback.
 */
@Composable
fun ComicButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    enabled: Boolean = true,
    height: Dp = 52.dp,
    testTag: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(stiffness = 750f),
        label = "vice_btn_scale"
    )
    val shape = RoundedCornerShape(12.dp)
    val bg = if (enabled) containerColor else SurfaceCardBorder.copy(alpha = 0.45f)
    val fg = if (enabled) contentColor else TextSecondary.copy(alpha = 0.65f)
    val lowerTint = Color(
        red = (bg.red * 0.78f + ViceHotPink.red * 0.10f).coerceIn(0f, 1f),
        green = (bg.green * 0.72f).coerceIn(0f, 1f),
        blue = (bg.blue * 0.85f + 0.08f).coerceIn(0f, 1f),
        alpha = bg.alpha
    )
    val upperTint = Color(
        red = (bg.red * 1.08f).coerceIn(0f, 1f),
        green = (bg.green * 1.06f).coerceIn(0f, 1f),
        blue = (bg.blue * 1.04f).coerceIn(0f, 1f),
        alpha = bg.alpha
    )

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .scale(scale)
            .height(height + 3.dp)
    ) {
        if (enabled) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
                    .offset(y = 3.dp)
                    .clip(shape)
                    .background(bg.copy(alpha = 0.28f))
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(shape)
                .background(Brush.horizontalGradient(listOf(upperTint, bg, lowerTint)))
                .drawBehind {
                    // Crisp specular top line
                    if (enabled) {
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, Color.White.copy(alpha = 0.52f), Color.Transparent)
                            ),
                            start = Offset(0f, 1.5f),
                            end = Offset(size.width, 1.5f),
                            strokeWidth = 2.5f
                        )
                    }
                }
                .border(
                    width = 1.4.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.White.copy(alpha = if (enabled) 0.45f else 0.14f),
                            bg.copy(alpha = 0.9f),
                            ComicInk.copy(alpha = 0.7f)
                        )
                    ),
                    shape = shape
                )
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = ripple(color = Color.White.copy(alpha = 0.4f)),
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = fg,
                    fontSize = 18.sp,
                    letterSpacing = 1.4.sp
                ),
                maxLines = 1
            )
        }
    }
}

/**
 * Sharp editorial GTA VI neon stamp pill for chapters, ranks, levels, and status.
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
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                color = contentColor,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.15.sp
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            maxLines = 1
        )
    }
}

/**
 * Glowing Vice telemetry stat bar with sunset gradient tip and sleek obsidian rail.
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
                style = MaterialTheme.typography.labelMedium,
                color = color
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(ComicInk.copy(alpha = 0.85f))
                .border(0.8.dp, color.copy(alpha = 0.35f), RoundedCornerShape(4.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(value.coerceIn(0f, 1f))
                    .height(7.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                color.copy(alpha = 0.55f),
                                color,
                                Color.White.copy(alpha = 0.92f)
                            )
                        )
                    )
            )
        }
    }
}

/**
 * Lightweight atmospheric Vice-Dusk overlay with sunset horizon glow, violet zenith,
 * and ultra-fine cinema grain lines — stays silky smooth at 120 FPS.
 */
@Composable
fun HalftoneOverlay(
    modifier: Modifier = Modifier,
    dotColor: Color = Color.White.copy(alpha = 0.03f),
    spacing: Dp = 20.dp,
    dotRadius: Dp = 1.1.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Soft ambient sunset magenta bloom at bottom-right
        drawCircle(
            brush = Brush.radialGradient(
                listOf(ViceHotPink.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(w * 0.88f, h * 0.78f),
                radius = size.maxDimension * 0.55f
            ),
            radius = size.maxDimension * 0.55f,
            center = Offset(w * 0.88f, h * 0.78f)
        )
        // Cool electric-violet aura at top-left
        drawCircle(
            brush = Brush.radialGradient(
                listOf(NovaViolet.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(w * 0.14f, h * 0.12f),
                radius = size.maxDimension * 0.48f
            ),
            radius = size.maxDimension * 0.48f,
            center = Offset(w * 0.14f, h * 0.12f)
        )
        // Subtle editorial micro-dots texture
        val step = spacing.toPx().coerceAtLeast(12f)
        val r = dotRadius.toPx()
        var y = step / 2f
        var row = 0
        while (y < h) {
            var x = if (row % 2 == 0) step / 2f else step
            while (x < w) {
                drawCircle(color = dotColor, radius = r, center = Offset(x, y))
                x += step
            }
            y += step
            row++
        }
    }
}

/**
 * Monumental GTA VI-style vertical gradient display title with deep ink offset shadow
 * and optional crisp neon aura edge.
 */
@Composable
fun ViceGradientTitle(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.displayMedium,
    fontSize: TextUnit = style.fontSize,
    brush: Brush = Brush.verticalGradient(listOf(Color.White, ViceSunsetGold, ViceCoral, ViceHotPink)),
    shadowColor: Color = ComicInk.copy(alpha = 0.9f),
    shadowOffset: Dp = 3.dp,
    textAlign: TextAlign = TextAlign.Start,
    maxLines: Int = 1
) {
    val resolvedStyle = style.copy(fontSize = fontSize)
    Box(modifier = modifier) {
        Text(
            text = text,
            style = resolvedStyle,
            color = ViceHotPink.copy(alpha = 0.45f),
            textAlign = textAlign,
            maxLines = maxLines,
            modifier = Modifier.offset(x = -shadowOffset * 0.45f, y = shadowOffset * 0.35f)
        )
        Text(
            text = text,
            style = resolvedStyle,
            color = shadowColor,
            textAlign = textAlign,
            maxLines = maxLines,
            modifier = Modifier.offset(x = shadowOffset, y = shadowOffset)
        )
        Text(
            text = text,
            style = resolvedStyle.copy(brush = brush),
            textAlign = textAlign,
            maxLines = maxLines
        )
    }
}
