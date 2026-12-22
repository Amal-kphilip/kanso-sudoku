package com.atelier.sudoku.ui.theme

import android.graphics.RenderEffect
import android.graphics.Shader
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val TWO_PI = (2.0 * PI).toFloat()

/**
 * Tracks whether a continuous root [DynamicAmbientOrbsBackground] is already mounted behind
 * the NavHost so individual screens don't render duplicate orbs (while standalone Previews still do).
 */
val LocalRootBackdropProvided = staticCompositionLocalOf { false }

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
 * GPU-accelerated dynamic moving ambient orb backdrop with ZERO per-frame Compose recompositions.
 *
 * Renders 4 large soft-edged radial gradient orbs (spanning ~280.dp to 390.dp) orbiting in
 * asynchronous 19–28 second figure-eight and sine-wave paths with gentle breathing scale.
 * All animation states are read strictly inside [Modifier.drawBehind] so Composition and Layout
 * are skipped completely on every animation frame, locking gameplay at 60/120fps.
 */
@Composable
fun DynamicAmbientOrbsBackground(
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current
    val infiniteTransition = rememberInfiniteTransition(label = "ambient_orbs")

    // Keep State<Float> references (no `by` delegate) so reads are deferred to drawBehind!
    val orb1Phase = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = TWO_PI,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb1_phase"
    )
    val orb2Phase = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = TWO_PI,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 26_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb2_phase"
    )
    val orb3Phase = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = TWO_PI,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 19_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb3_phase"
    )
    val orb4Phase = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = TWO_PI,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb4_phase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(glass.backdropBase)
            .drawBehind {
                val w = size.width
                val h = size.height

                val t1 = orb1Phase.value
                val t2 = orb2Phase.value
                val t3 = orb3Phase.value
                val t4 = orb4Phase.value

                val alpha1 = if (glass.isDark) 0.56f else 0.72f
                val alpha2 = if (glass.isDark) 0.50f else 0.66f
                val alpha3 = if (glass.isDark) 0.46f else 0.62f
                val alpha4 = if (glass.isDark) 0.42f else 0.56f

                // Orb 1 (~370.dp diameter): figure-eight across upper-left to upper-center
                val r1 = 185.dp.toPx() * (1f + 0.11f * cos(t1))
                val c1 = Offset(
                    x = w * (0.26f + 0.25f * sin(t1)),
                    y = h * (0.18f + 0.13f * sin(2f * t1))
                )
                drawSoftOrb(glass.backdropOrbPrimary, c1, r1, alpha1)

                // Orb 2 (~340.dp diameter): counter-drifting figure-eight behind right & board
                val r2 = 170.dp.toPx() * (1f + 0.12f * sin(t2))
                val c2 = Offset(
                    x = w * (0.76f + 0.23f * cos(t2)),
                    y = h * (0.44f + 0.17f * sin(2f * t2))
                )
                drawSoftOrb(glass.backdropOrbSecondary, c2, r2, alpha2)

                // Orb 3 (~390.dp diameter): wide sine sweep behind bottom dock & 1–9 keypad
                val r3 = 195.dp.toPx() * (1f + 0.10f * sin(t3 + 1.2f))
                val c3 = Offset(
                    x = w * (0.36f + 0.30f * cos(t3)),
                    y = h * (0.80f + 0.11f * sin(t3))
                )
                drawSoftOrb(glass.backdropOrbTertiary, c3, r3, alpha3)

                // Orb 4 (~280.dp diameter): slow accent figure-eight refracting behind center grid
                val r4 = 140.dp.toPx() * (1f + 0.13f * cos(t4))
                val c4 = Offset(
                    x = w * (0.60f + 0.26f * sin(t4 + 0.8f)),
                    y = h * (0.62f + 0.16f * cos(2f * t4))
                )
                drawSoftOrb(glass.backdropOrbQuaternary, c4, r4, alpha4)
            }
    )
}

/**
 * Draws a smooth 5-stop Gaussian-like radial glow directly on the GPU without needing an
 * expensive per-frame full-screen RenderEffect blur pass.
 */
private fun DrawScope.drawSoftOrb(
    color: Color,
    center: Offset,
    radiusPx: Float,
    peakAlpha: Float
) {
    drawCircle(
        brush = Brush.radialGradient(
            0.00f to color.copy(alpha = peakAlpha),
            0.30f to color.copy(alpha = peakAlpha * 0.68f),
            0.58f to color.copy(alpha = peakAlpha * 0.28f),
            0.82f to color.copy(alpha = peakAlpha * 0.07f),
            1.00f to Color.Transparent,
            center = center,
            radius = radiusPx
        ),
        radius = radiusPx,
        center = center
    )
}

/**
 * Screen container enforcing strict Z-layer separation between the background game/screen content
 * and floating sibling overlays:
 * - [content] sits in Layer 1 and applies Android 12+ native [RenderEffect.createBlurEffect]
 *   ONLY when [overlayBlurActive] is true (`renderEffect = null` at rest for 0 GPU cost).
 * - [overlay] sits in Layer 2 as a direct sibling inside the root [Box] above the blurred layer,
 *   keeping Game Over, Paused, and Sheet glass modals razor-sharp and fully interactive.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    overlayBlurActive: Boolean = false,
    overlayBlurRadius: Dp = 20.dp,
    overlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable BoxScope.() -> Unit
) {
    val hasRootBackdrop = LocalRootBackdropProvided.current
    val density = LocalDensity.current

    val animatedOverlayBlur by animateDpAsState(
        targetValue = if (overlayBlurActive) overlayBlurRadius else 0.dp,
        animationSpec = GlassMotion.sheetSpring(),
        label = "screen_overlay_blur"
    )
    val overlayBlurPx = with(density) { animatedOverlayBlur.toPx() }

    Box(modifier = modifier.fillMaxSize()) {
        if (!hasRootBackdrop) {
            DynamicAmbientOrbsBackground()
        }

        // Layer 1: Base screen / game container (blurred ONLY when overlayBlurActive is true)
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

        // Layer 2: Crisp, unblurred sibling overlay layer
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
 * - True ultra-translucent surface tint (0.075–0.12 Dark / 0.58–0.74 Light) so moving ambient
 *   orbs subtly shine and shift through every card, pill, and key.
 * - Whisper-thin top-lip catch-light sheen (no dark bottom gradients).
 * - Razor-sharp 1dp vertical specular rim light: bright white top edge (0.45 Dark / 0.92+ Light)
 *   fading smoothly to near-transparent (0.05 Dark / 0.14 Light) at the bottom.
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
 * Centered sibling-layer Liquid Glass Dialog (Pause, Game Over, Victory) floating sharply above
 * the RenderEffect-blurred game layer with spring entrance & exit.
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
                        onClick = {}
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
 * Bottom-docked sibling-layer Liquid Glass Sheet (Inline Settings, Daily Calendar) floating
 * crisply above the RenderEffect-blurred screen with spring slide-in/out.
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
                        onClick = {}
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
