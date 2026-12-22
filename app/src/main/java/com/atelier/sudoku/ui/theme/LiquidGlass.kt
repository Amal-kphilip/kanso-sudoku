package com.atelier.sudoku.ui.theme

import android.graphics.RenderEffect
import android.graphics.Shader
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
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
        stiffness = 540f
    )

    fun <T> selectionSpring() = spring<T>(
        dampingRatio = 0.78f,
        stiffness = 460f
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
 * Full-screen atmospheric Liquid Glass backdrop.
 *
 * Uses a SINGLE static Android 12+ native [RenderEffect.createBlurEffect] hardware layer over
 * soft luminous color pools so every translucent glass surface refracts real ambient light
 * with virtually zero per-frame GPU cost during 60/120fps gameplay.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    blurOverlayActive: Boolean = false,
    blurRadius: Dp = 18.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalGlassPalette.current
    val density = LocalDensity.current

    // Static hardware-cached backdrop blur radius (in px) for smooth atmospheric light diffusion
    val ambientBlurPx = with(density) { 46.dp.toPx() }
    val ambientRenderEffect = remember(ambientBlurPx) {
        RenderEffect.createBlurEffect(
            ambientBlurPx,
            ambientBlurPx,
            Shader.TileMode.CLAMP
        ).asComposeRenderEffect()
    }

    // Dynamic overlay blur (only active when a modal sheet or overlay opens; null at rest = 0 GPU cost)
    val animatedOverlayBlur by animateDpAsState(
        targetValue = if (blurOverlayActive) blurRadius else 0.dp,
        animationSpec = GlassMotion.sheetSpring(),
        label = "screen_backdrop_blur"
    )
    val overlayBlurPx = with(density) { animatedOverlayBlur.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(glass.backdropBase)
    ) {
        // Static atmospheric ambient mesh blurred once via native Android 12+ RenderEffect
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    renderEffect = ambientRenderEffect
                }
        ) {
            val w = size.width
            val h = size.height
            val orbAlphaPrimary = if (glass.isDark) 0.78f else 0.72f
            val orbAlphaSecondary = if (glass.isDark) 0.65f else 0.62f
            val orbAlphaTertiary = if (glass.isDark) 0.55f else 0.56f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glass.backdropOrbPrimary.copy(alpha = orbAlphaPrimary),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.16f, h * 0.12f),
                    radius = w * 0.78f
                ),
                radius = w * 0.78f,
                center = Offset(w * 0.16f, h * 0.12f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glass.backdropOrbSecondary.copy(alpha = orbAlphaSecondary),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.88f, h * 0.36f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.88f, h * 0.36f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glass.backdropOrbTertiary.copy(alpha = orbAlphaTertiary),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.28f, h * 0.86f),
                    radius = w * 0.75f
                ),
                radius = w * 0.75f,
                center = Offset(w * 0.28f, h * 0.86f)
            )
        }

        // Foreground screen content — natively RenderEffect-blurred only when an overlay/sheet is open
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
                },
            content = content
        )
    }
}

/**
 * Applies a native Android 12+ [RenderEffect] blur to an overlay/static target only when active.
 * When inactive (`radius <= 0.5px`), `renderEffect` is cleared to `null` so zero overdraw occurs.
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
 * Core Liquid Glass surface decoration: layered translucent gradient fill, subtle internal
 * top specular sheen, luminous directional rim highlight, and delicate outer hairline.
 */
fun Modifier.liquidGlassSurface(
    glass: GlassPalette,
    shape: Shape = RoundedCornerShape(24.dp),
    elevated: Boolean = false,
    tint: Color? = null,
    rimWidth: Dp = 1.dp,
    shadowElevation: Dp = if (glass.isDark) 10.dp else 8.dp
): Modifier {
    val topFill = tint?.copy(alpha = if (glass.isDark) 0.34f else 0.20f)
        ?: if (elevated) glass.elevatedTop else glass.surfaceTop
    val bottomFill = tint?.copy(alpha = if (glass.isDark) 0.18f else 0.10f)
        ?: if (elevated) glass.elevatedBottom else glass.surfaceBottom

    val rimBrush = Brush.linearGradient(
        colors = listOf(
            glass.specularRimStart,
            glass.specularRimMid,
            glass.specularRimEnd
        )
    )

    val topSheenBrush = Brush.verticalGradient(
        colors = listOf(
            glass.innerTopHighlight.copy(alpha = if (elevated) 0.55f else 0.35f),
            Color.Transparent
        )
    )

    return this
        .then(
            if (shadowElevation > 0.dp) {
                Modifier.shadow(
                    elevation = shadowElevation,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = if (glass.isDark) 0.45f else 0.10f),
                    spotColor = Color.Black.copy(alpha = if (glass.isDark) 0.55f else 0.14f)
                )
            } else Modifier
        )
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(topFill, bottomFill)
            ),
            shape = shape
        )
        .background(
            brush = topSheenBrush,
            shape = shape
        )
        .border(width = rimWidth, brush = rimBrush, shape = shape)
        .border(width = 0.5.dp, color = glass.outerHairline, shape = shape)
}

/**
 * Static Liquid Glass card with optional frosted internal refraction bloom via a cached
 * Android 12+ RenderEffect child layer. Ideal for cards, headers, banners, and floating bars.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    elevated: Boolean = false,
    tint: Color? = null,
    withFrostLayer: Boolean = false,
    shadowElevation: Dp = 8.dp,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalGlassPalette.current
    val shape = RoundedCornerShape(cornerRadius)
    val density = LocalDensity.current

    Box(
        modifier = modifier.liquidGlassSurface(
            glass = glass,
            shape = shape,
            elevated = elevated,
            tint = tint,
            shadowElevation = shadowElevation
        )
    ) {
        if (withFrostLayer) {
            val frostPx = with(density) { 18.dp.toPx() }
            val frostEffect = remember(frostPx) {
                RenderEffect.createBlurEffect(
                    frostPx,
                    frostPx,
                    Shader.TileMode.CLAMP
                ).asComposeRenderEffect()
            }
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { renderEffect = frostEffect }
            ) {
                drawCircle(
                    color = glass.innerTopHighlight.copy(alpha = if (glass.isDark) 0.14f else 0.36f),
                    radius = size.maxDimension * 0.42f,
                    center = Offset(size.width * 0.18f, -size.height * 0.1f)
                )
                drawCircle(
                    color = glass.accentGlow.copy(alpha = if (glass.isDark) 0.24f else 0.16f),
                    radius = size.maxDimension * 0.36f,
                    center = Offset(size.width * 0.88f, size.height * 1.05f)
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Circular Liquid Glass icon button with fluid spring press physics and crisp specular rim.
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
            .alpha(if (enabled) 1f else 0.38f)
            .liquidGlassSurface(
                glass = glass,
                shape = CircleShape,
                elevated = true,
                shadowElevation = if (glass.isDark) 6.dp else 4.dp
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
 * Luminous Liquid Glass primary action button with vibrant accent fill, overhead specular sheen,
 * and fluid spring compression.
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
    height: Dp = 54.dp,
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

    val specularRim = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (glass.isDark) 0.55f else 0.70f),
            Color.White.copy(alpha = 0.14f),
            Color.White.copy(alpha = 0.28f)
        )
    )

    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .alpha(if (enabled) 1f else 0.45f)
            .shadow(
                elevation = if (glass.isDark) 12.dp else 8.dp,
                shape = shape,
                ambientColor = containerColor.copy(alpha = 0.38f),
                spotColor = containerColor.copy(alpha = 0.48f)
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        containerColor.copy(alpha = 0.96f),
                        containerColor
                    )
                ),
                shape = shape
            )
            .drawWithContent {
                drawContent()
                // Crisp liquid specular gloss along top edge
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (glass.isDark) 0.24f else 0.32f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.52f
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
 * Secondary frosted glass pill button.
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
                shadowElevation = 4.dp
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
 * iOS-inspired Liquid Glass segmented control with a fluid spring-gliding frosted thumb pill.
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
                width = 0.75.dp,
                color = if (glass.isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.65f),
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

        // Sliding Liquid Glass thumb
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .liquidGlassSurface(
                    glass = glass,
                    shape = thumbShape,
                    elevated = true,
                    shadowElevation = 4.dp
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
 * Floating Liquid Glass sheet container for modals (Daily Calendar, Inline Settings, Finish Sheet).
 * Designed to float cleanly with rounded corners, specular glass edge, and translucent grabber pill
 * over the natively RenderEffect-blurred screen behind it.
 */
@Composable
fun GlassSheetContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val glass = LocalGlassPalette.current
    val shape = RoundedCornerShape(30.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .liquidGlassSurface(
                glass = glass,
                shape = shape,
                elevated = true,
                shadowElevation = 18.dp
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Subtle iOS glass grabber capsule
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.5.dp)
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
