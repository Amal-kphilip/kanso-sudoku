package com.atelier.sudoku.ui.theme

import android.graphics.RenderEffect
import android.graphics.Shader
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Shared spring physics presets for tactile Liquid Glass interactions.
 */
object GlassMotion {
    fun <T> pressSpring() = spring<T>(
        dampingRatio = 0.56f,
        stiffness = 560f
    )

    fun <T> selectionSpring() = spring<T>(
        dampingRatio = 0.76f,
        stiffness = 480f
    )

    fun <T> sheetSpring() = spring<T>(
        dampingRatio = 0.84f,
        stiffness = 380f
    )

    fun <T> colorSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow
    )
}

/**
 * Full-screen vibrant atmospheric backdrop with a SINGLE static Android 12+ native
 * [RenderEffect.createBlurEffect] hardware layer.
 *
 * Notice the strict Z-layer separation:
 * - [content] sits inside the base layer, which blurs cleanly via native [RenderEffect] ONLY
 *   when [overlayBlurActive] is true (and sets `renderEffect = null` at rest for zero GPU cost).
 * - [overlay] renders as a **direct sibling layer above** the blurred base layer inside the same
 *   root [Box], guaranteeing crisp, sharp, interactive dialogs/sheets that never disappear or get
 *   blurred along with the game board.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    overlayBlurActive: Boolean = false,
    overlayBlurRadius: Dp = 20.dp,
    overlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalGlassPalette.current
    val density = LocalDensity.current

    // Single static hardware-cached backdrop blur for rich, luminous ambient color refraction
    val ambientBlurPx = with(density) { 54.dp.toPx() }
    val ambientRenderEffect = remember(ambientBlurPx) {
        RenderEffect.createBlurEffect(
            ambientBlurPx,
            ambientBlurPx,
            Shader.TileMode.CLAMP
        ).asComposeRenderEffect()
    }

    val animatedOverlayBlur by animateDpAsState(
        targetValue = if (overlayBlurActive) overlayBlurRadius else 0.dp,
        animationSpec = GlassMotion.sheetSpring(),
        label = "screen_overlay_blur"
    )
    val overlayBlurPx = with(density) { animatedOverlayBlur.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(glass.backdropBase)
    ) {
        // Layer 1: Vibrant atmospheric gradient mesh + base screen content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    renderEffect = if (overlayBlurPx > 0.5f) {
                        RenderEffect.createBlurEffect(
                            overlayBlurPx,
                            overlayBlurPx,
                            Shader.TileMode.CLAMP
                        ).asComposeRenderEffect()
                    } else {
                        null
                    }
                }
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        renderEffect = ambientRenderEffect
                    }
            ) {
                val w = size.width
                val h = size.height
                val pAlpha = if (glass.isDark) 0.62f else 0.78f
                val sAlpha = if (glass.isDark) 0.54f else 0.72f
                val tAlpha = if (glass.isDark) 0.48f else 0.66f

                // Upper-left luminous anchor orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glass.backdropOrbPrimary.copy(alpha = pAlpha),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.14f, h * 0.12f),
                        radius = w * 0.85f
                    ),
                    radius = w * 0.85f,
                    center = Offset(w * 0.14f, h * 0.12f)
                )
                // Mid-right vibrant counter-orb (sits behind board & right cards)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glass.backdropOrbSecondary.copy(alpha = sAlpha),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.90f, h * 0.42f),
                        radius = w * 0.82f
                    ),
                    radius = w * 0.82f,
                    center = Offset(w * 0.90f, h * 0.42f)
                )
                // Lower-left luminous pool (sits behind keypad & bottom CTA)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glass.backdropOrbTertiary.copy(alpha = tAlpha),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.22f, h * 0.88f),
                        radius = w * 0.84f
                    ),
                    radius = w * 0.84f,
                    center = Offset(w * 0.22f, h * 0.88f)
                )
            }

            content()
        }

        // Layer 2: Crisp sibling overlay layer (NEVER blurred)
        overlay()
    }
}

/**
 * Applies a native Android 12+ [RenderEffect] blur only when active (`null` at rest = 0 overdraw).
 */
fun Modifier.nativeBackdropBlur(
    active: Boolean,
    radius: Dp = 20.dp
): Modifier = composed {
    val animatedRadius by animateDpAsState(
        targetValue = if (active) radius else 0.dp,
        animationSpec = GlassMotion.sheetSpring(),
        label = "native_backdrop_blur"
    )
    val radiusPx = with(LocalDensity.current) { animatedRadius.toPx() }
    this.graphicsLayer {
        renderEffect = if (radiusPx > 0.5f) {
            RenderEffect.createBlurEffect(
                radiusPx,
                radiusPx,
                Shader.TileMode.CLAMP
            ).asComposeRenderEffect()
        } else {
            null
        }
    }
}

/**
 * Crisp Liquid Glass surface modifier:
 * - True ultra-low-opacity translucent fill (no heavy opaque grey slabs or dark drop-gradients).
 * - Subtle top-edge catch-light sheen (top ~20% only).
 * - Razor-sharp 1dp vertical specular rim border: bright crisp white at the top edge catching
 *   overhead light, fading to near-transparent at the bottom edge.
 */
fun Modifier.liquidGlassSurface(
    glass: GlassPalette,
    shape: Shape = RoundedCornerShape(24.dp),
    elevated: Boolean = false,
    modal: Boolean = false,
    tint: Color? = null,
    rimWidth: Dp = 1.dp
): Modifier {
    val fillColor = when {
        tint != null -> tint.copy(alpha = if (glass.isDark) 0.22f else 0.16f)
        modal -> glass.modalFill
        elevated -> glass.interactiveFill
        else -> glass.surfaceFill
    }

    val specularRimBrush = Brush.verticalGradient(
        0.0f to glass.specularRimTop,
        0.38f to glass.specularRimMid,
        1.0f to glass.specularRimBottom
    )

    return this
        .clip(shape)
        .background(color = fillColor, shape = shape)
        .drawWithContent {
            drawContent()
            // Subtle overhead specular highlight across top lip only (no dark bottom gradient)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        glass.topSheen.copy(alpha = if (elevated || modal) glass.topSheen.alpha else glass.topSheen.alpha * 0.7f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.22f
                )
            )
        }
        .border(width = rimWidth, brush = specularRimBrush, shape = shape)
}

/**
 * Crisp translucent Liquid Glass card.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    elevated: Boolean = false,
    modal: Boolean = false,
    tint: Color? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalGlassPalette.current
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier.liquidGlassSurface(
            glass = glass,
            shape = shape,
            elevated = elevated,
            modal = modal,
            tint = tint,
            rimWidth = 1.dp
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Centered sibling-layer Liquid Glass Dialog (used for Pause, Game Over, Victory) that floats
 * sharply above the RenderEffect-blurred game layer with spring entrance & exit.
 */
@Composable
fun GlassDialogOverlay(
    visible: Boolean,
    onDismissRequest: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val glass = LocalGlassPalette.current

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(140)),
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(glass.overlayScrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { onDismissRequest?.invoke() }
                )
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .animateEnterExit(
                        enter = scaleIn(
                            initialScale = 0.92f,
                            animationSpec = GlassMotion.sheetSpring()
                        ),
                        exit = scaleOut(
                            targetScale = 0.95f,
                            animationSpec = GlassMotion.sheetSpring()
                        )
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {} // Consume taps inside dialog card
                    )
                    .liquidGlassSurface(
                        glass = glass,
                        shape = RoundedCornerShape(30.dp),
                        modal = true,
                        rimWidth = 1.dp
                    )
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    content = content
                )
            }
        }
    }
}

/**
 * Bottom-docked sibling-layer Liquid Glass Sheet (used for Inline Settings and Daily Calendar)
 * floating crisply above the RenderEffect-blurred screen with spring slide-in/out.
 */
@Composable
fun GlassBottomSheetOverlay(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val glass = LocalGlassPalette.current

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(140)),
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(glass.overlayScrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .animateEnterExit(
                        enter = slideInVertically(
                            initialOffsetY = { it / 2 },
                            animationSpec = GlassMotion.sheetSpring()
                        ),
                        exit = slideOutVertically(
                            targetOffsetY = { it / 2 },
                            animationSpec = GlassMotion.sheetSpring()
                        )
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {} // Consume taps inside sheet
                    )
                    .liquidGlassSurface(
                        glass = glass,
                        shape = RoundedCornerShape(30.dp),
                        modal = true,
                        rimWidth = 1.dp
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(
                                if (glass.isDark) Color.White.copy(alpha = 0.28f)
                                else Color.Black.copy(alpha = 0.16f)
                            )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    content()
                }
            }
        }
    }
}

/**
 * Circular Liquid Glass icon button with fluid spring press physics and crisp 1dp specular rim.
 */
@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    iconSize: Dp = 20.dp,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    enabled: Boolean = true
) {
    val glass = LocalGlassPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = GlassMotion.pressSpring(),
        label = "glass_icon_press"
    )

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .alpha(if (enabled) 1f else 0.36f)
            .liquidGlassSurface(
                glass = glass,
                shape = CircleShape,
                elevated = true,
                rimWidth = 1.dp
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Luminous Liquid Glass primary action button with vibrant accent fill, clean overhead specular
 * rim, and fluid spring compression.
 */
@Composable
fun GlassPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    height: Dp = 52.dp,
    enabled: Boolean = true
) {
    val glass = LocalGlassPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = GlassMotion.pressSpring(),
        label = "glass_primary_press"
    )
    val shape = RoundedCornerShape(999.dp)

    val specularRim = Brush.verticalGradient(
        0.0f to Color.White.copy(alpha = if (glass.isDark) 0.55f else 0.70f),
        0.45f to Color.White.copy(alpha = 0.14f),
        1.0f to Color.White.copy(alpha = 0.05f)
    )

    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .background(color = containerColor, shape = shape)
            .drawWithContent {
                drawContent()
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (glass.isDark) 0.22f else 0.28f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.45f
                    ),
                    cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                )
            }
            .border(width = 1.dp, brush = specularRim, shape = shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Secondary translucent glass pill button.
 */
@Composable
fun GlassSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 50.dp,
    enabled: Boolean = true
) {
    val glass = LocalGlassPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = GlassMotion.pressSpring(),
        label = "glass_secondary_press"
    )
    val shape = RoundedCornerShape(999.dp)

    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .alpha(if (enabled) 1f else 0.45f)
            .liquidGlassSurface(
                glass = glass,
                shape = shape,
                elevated = true,
                rimWidth = 1.dp
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

/**
 * iOS-inspired Liquid Glass segmented control with a fluid spring-gliding glass thumb pill.
 */
@Composable
fun <T> GlassSegmentedControl(
    items: List<T>,
    selectedItem: T,
    itemLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current
    val selectedIndex = items.indexOf(selectedItem).coerceAtLeast(0)
    val trackShape = RoundedCornerShape(999.dp)
    val thumbShape = RoundedCornerShape(999.dp)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(trackShape)
            .background(glass.controlTrack, trackShape)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    0.0f to glass.specularRimTop.copy(alpha = glass.specularRimTop.alpha * 0.65f),
                    1.0f to glass.specularRimBottom
                ),
                shape = trackShape
            )
            .padding(3.dp)
    ) {
        val segmentWidth = maxWidth / items.size.coerceAtLeast(1)
        val thumbOffset by animateDpAsState(
            targetValue = segmentWidth * selectedIndex,
            animationSpec = GlassMotion.selectionSpring(),
            label = "segmented_thumb_offset"
        )

        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .liquidGlassSurface(
                    glass = glass,
                    shape = thumbShape,
                    elevated = true,
                    rimWidth = 1.dp
                )
        )

        Row(modifier = Modifier.fillMaxSize()) {
            items.forEach { item ->
                val isSelected = item == selectedItem
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = GlassMotion.colorSpring(),
                    label = "segment_text_color"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(thumbShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelect(item) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = itemLabel(item),
                        style = MaterialTheme.typography.labelMedium,
                        color = textColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Subtle hairline divider matching the active glass material.
 */
@Composable
fun GlassDivider(
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(0.75.dp)
            .background(glass.divider)
    )
}
