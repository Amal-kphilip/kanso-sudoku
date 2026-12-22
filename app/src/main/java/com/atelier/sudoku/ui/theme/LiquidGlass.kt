package com.atelier.sudoku.ui.theme

import android.graphics.Paint as AndroidPaint
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private const val TWO_PI = (2.0 * PI).toFloat()

/**
 * AGSL fragment shader (Android 13+ / API 33+) computing a smooth 5-blob metaball scalar field
 * with vertical buoyancy, horizontal sway, liquid wax stretching, organic necking/merging, and
 * soft bioluminescent core glow. Runs 100% on the GPU with zero Compose recompositions.
 */
private const val LAVA_LAMP_AGSL = """
uniform float2 uResolution;
uniform float uP0;
uniform float uP1;
uniform float uP2;
uniform float uP3;
uniform float uP4;
uniform float uIsDark;
uniform float4 uBase;
uniform float4 uC0;
uniform float4 uC1;
uniform float4 uC2;
uniform float4 uC3;
uniform float4 uC4;

float waxField(float2 uv, float2 center, float radius, float stretchY) {
    float stretchX = 1.0 / sqrt(stretchY);
    float2 d = (uv - center) / float2(stretchX, stretchY);
    return (radius * radius) / (dot(d, d) + 0.014);
}

half4 main(float2 fragCoord) {
    float minDim = max(min(uResolution.x, uResolution.y), 1.0);
    float2 uv = (fragCoord - 0.5 * uResolution) / minDim;

    // 5 organic wax blobs rising, sinking, swaying, and elongating along asynchronous cycles
    float s0 = 1.14 + 0.18 * abs(cos(uP0));
    float2 p0 = float2(-0.24 + 0.22 * sin(uP0 + 0.4) + 0.05 * cos(2.0 * uP0), 0.62 * sin(uP0));
    float f0 = waxField(uv, p0, 0.34 * (1.0 + 0.08 * sin(uP0)), s0);

    float s1 = 1.18 + 0.16 * abs(cos(uP1));
    float2 p1 = float2(0.26 + 0.20 * cos(uP1) - 0.05 * sin(2.0 * uP1), -0.68 * sin(uP1 + 0.9));
    float f1 = waxField(uv, p1, 0.31 * (1.0 + 0.09 * cos(uP1)), s1);

    float s2 = 1.15 + 0.20 * abs(cos(uP2));
    float2 p2 = float2(0.02 + 0.30 * sin(uP2 + 2.1), 0.72 * cos(uP2));
    float f2 = waxField(uv, p2, 0.36 * (1.0 + 0.07 * sin(uP2 + 1.0)), s2);

    float s3 = 1.12 + 0.15 * abs(cos(uP3));
    float2 p3 = float2(-0.30 + 0.25 * cos(uP3 + 1.4), -0.56 * cos(uP3 + 0.5));
    float f3 = waxField(uv, p3, 0.27 * (1.0 + 0.10 * sin(uP3)), s3);

    float s4 = 1.16 + 0.17 * abs(cos(uP4));
    float2 p4 = float2(0.24 + 0.24 * sin(uP4 + 3.4), 0.58 * sin(uP4 + 2.2));
    float f4 = waxField(uv, p4, 0.29 * (1.0 + 0.08 * cos(uP4 + 0.6)), s4);

    float total = f0 + f1 + f2 + f3 + f4;
    float3 waxColor = (uC0.rgb * f0 + uC1.rgb * f1 + uC2.rgb * f2 + uC3.rgb * f3 + uC4.rgb * f4) / max(total, 0.0001);

    float outerWash = smoothstep(0.24, 1.08, total);
    float liquidBody = smoothstep(0.86, 1.42, total);
    float innerCore = smoothstep(1.38, 2.65, total);

    float3 col;
    if (uIsDark > 0.5) {
        col = mix(uBase.rgb, waxColor, outerWash * 0.46);
        col = mix(col, waxColor * 1.16, liquidBody * 0.48);
        col += waxColor * innerCore * 0.16;
    } else {
        col = mix(uBase.rgb, waxColor, outerWash * 0.38);
        col = mix(col, waxColor, liquidBody * 0.34);
        col = mix(col, float3(1.0, 1.0, 1.0), innerCore * 0.14);
    }

    return half4(clamp(col, 0.0, 1.0), 1.0);
}
"""

/**
 * Tracks whether a continuous root [DynamicAmbientOrbsBackground] is already mounted behind
 * the NavHost so individual screens don't render duplicate backgrounds (while Previews still do).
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
 * Fluid, GPU-accelerated "Lava Lamp" background with ZERO per-frame Compose recompositions:
 * - Android 13+ (API 33+): True AGSL [RuntimeShader] metaball field with 5 morphing, rising,
 *   sinking, and merging wax blobs (16–30s asynchronous cycles).
 * - Android 12 (API 31–32): Graceful high-FPS [Modifier.drawBehind] fallback rendering 5
 *   stretched, soft-edged buoyant wax blobs along identical asynchronous paths.
 *
 * All animation [androidx.compose.runtime.State] values are read strictly inside `drawBehind`
 * so Compose skips Composition and Layout on every animation frame, locking gameplay at 60/120fps.
 */
@Composable
fun DynamicAmbientOrbsBackground(
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current
    val infiniteTransition = rememberInfiniteTransition(label = "lava_lamp")

    // Asynchronous 16–30s continuous cycles (no `by` delegate -> deferred strictly to drawBehind)
    val p0State = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = TWO_PI,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lava_p0"
    )
    val p1State = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = TWO_PI,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 23_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lava_p1"
    )
    val p2State = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = TWO_PI,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 27_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lava_p2"
    )
    val p3State = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = TWO_PI,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lava_p3"
    )
    val p4State = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = TWO_PI,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 30_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lava_p4"
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val runtimeShader = remember { RuntimeShader(LAVA_LAMP_AGSL) }
        val shaderPaint = remember(runtimeShader) {
            AndroidPaint().apply {
                isAntiAlias = true
                shader = runtimeShader
            }
        }

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(glass.backdropBase)
                .drawBehind {
                    runtimeShader.setFloatUniform("uResolution", size.width, size.height)
                    runtimeShader.setFloatUniform("uP0", p0State.value)
                    runtimeShader.setFloatUniform("uP1", p1State.value)
                    runtimeShader.setFloatUniform("uP2", p2State.value)
                    runtimeShader.setFloatUniform("uP3", p3State.value)
                    runtimeShader.setFloatUniform("uP4", p4State.value)
                    runtimeShader.setFloatUniform("uIsDark", if (glass.isDark) 1f else 0f)
                    runtimeShader.setColorUniform4("uBase", glass.backdropBase)
                    runtimeShader.setColorUniform4("uC0", glass.lavaBlob0)
                    runtimeShader.setColorUniform4("uC1", glass.lavaBlob1)
                    runtimeShader.setColorUniform4("uC2", glass.lavaBlob2)
                    runtimeShader.setColorUniform4("uC3", glass.lavaBlob3)
                    runtimeShader.setColorUniform4("uC4", glass.lavaBlob4)
                    shaderPaint.shader = runtimeShader
                    drawContext.canvas.nativeCanvas.drawRect(
                        0f,
                        0f,
                        size.width,
                        size.height,
                        shaderPaint
                    )
                }
        )
    } else {
        // Android 12 (API 31–32) graceful fallback: 5 buoyant, stretched organic wax blobs
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(glass.backdropBase)
                .drawBehind {
                    val w = size.width
                    val h = size.height
                    val t0 = p0State.value
                    val t1 = p1State.value
                    val t2 = p2State.value
                    val t3 = p3State.value
                    val t4 = p4State.value

                    val alphaPrimary = if (glass.isDark) 0.56f else 0.68f
                    val alphaSecondary = if (glass.isDark) 0.48f else 0.60f

                    drawBuoyantWaxBlob(
                        color = glass.lavaBlob0,
                        center = Offset(w * (0.28f + 0.22f * sin(t0 + 0.4f)), h * (0.50f + 0.34f * sin(t0))),
                        radiusPx = 175.dp.toPx() * (1f + 0.08f * sin(t0)),
                        stretchY = 1.15f + 0.16f * abs(cos(t0)),
                        peakAlpha = alphaPrimary
                    )
                    drawBuoyantWaxBlob(
                        color = glass.lavaBlob1,
                        center = Offset(w * (0.74f + 0.20f * cos(t1)), h * (0.50f - 0.36f * sin(t1 + 0.9f))),
                        radiusPx = 160.dp.toPx() * (1f + 0.09f * cos(t1)),
                        stretchY = 1.18f + 0.15f * abs(cos(t1)),
                        peakAlpha = alphaPrimary
                    )
                    drawBuoyantWaxBlob(
                        color = glass.lavaBlob2,
                        center = Offset(w * (0.52f + 0.28f * sin(t2 + 2.1f)), h * (0.50f + 0.38f * cos(t2))),
                        radiusPx = 190.dp.toPx() * (1f + 0.07f * sin(t2 + 1f)),
                        stretchY = 1.14f + 0.18f * abs(cos(t2)),
                        peakAlpha = alphaSecondary
                    )
                    drawBuoyantWaxBlob(
                        color = glass.lavaBlob3,
                        center = Offset(w * (0.22f + 0.24f * cos(t3 + 1.4f)), h * (0.50f - 0.30f * cos(t3 + 0.5f))),
                        radiusPx = 135.dp.toPx() * (1f + 0.10f * sin(t3)),
                        stretchY = 1.12f + 0.14f * abs(cos(t3)),
                        peakAlpha = alphaSecondary
                    )
                    drawBuoyantWaxBlob(
                        color = glass.lavaBlob4,
                        center = Offset(w * (0.72f + 0.22f * sin(t4 + 3.4f)), h * (0.50f + 0.32f * sin(t4 + 2.2f))),
                        radiusPx = 148.dp.toPx() * (1f + 0.08f * cos(t4 + 0.6f)),
                        stretchY = 1.16f + 0.15f * abs(cos(t4)),
                        peakAlpha = alphaSecondary
                    )
                }
        )
    }
}

@androidx.annotation.RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun RuntimeShader.setColorUniform4(name: String, color: Color) {
    setFloatUniform(name, color.red, color.green, color.blue, color.alpha)
}

private fun DrawScope.drawBuoyantWaxBlob(
    color: Color,
    center: Offset,
    radiusPx: Float,
    stretchY: Float,
    peakAlpha: Float
) {
    val stretchX = 1f / sqrt(stretchY)
    scale(scaleX = stretchX, scaleY = stretchY, pivot = center) {
        drawCircle(
            brush = Brush.radialGradient(
                0.00f to color.copy(alpha = peakAlpha),
                0.32f to color.copy(alpha = peakAlpha * 0.70f),
                0.60f to color.copy(alpha = peakAlpha * 0.28f),
                0.84f to color.copy(alpha = peakAlpha * 0.07f),
                1.00f to Color.Transparent,
                center = center,
                radius = radiusPx
            ),
            radius = radiusPx,
            center = center
        )
    }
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
