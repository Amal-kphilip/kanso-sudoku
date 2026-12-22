package com.atelier.sudoku.ui.theme

import android.content.Context
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Optical Liquid Glass material variants matching iOS 26 / LiquidGlassView defaults:
 * - [REGULAR]: Higher readability frost & subtle tint for the Sudoku grid, cards, and 1–9 keys.
 * - [CLEAR]: High-transparency optical lens with crisp refraction for floating pills, top bar
 *   buttons, tool dock, and the Auto-fill control bar.
 * - [MODAL]: Richer frosted lens for floating Game Over, Pause, and Settings overlays.
 */
enum class GlassMaterialVariant {
    REGULAR,
    CLEAR,
    MODAL
}

/**
 * Shared live backdrop state captured from the root animated Lava Lamp + architectural grid layer.
 * Every optical Liquid Glass surface samples its exact window-aligned crop from [graphicsLayer]
 * on every draw frame ([frameTick]) without triggering Compose recompositions.
 */
@Stable
class LiquidBackdropState(
    val graphicsLayer: GraphicsLayer,
    val frameTick: State<Float>,
    val lightDirX: State<Float>,
    val lightDirY: State<Float>
) {
    var rootOffsetInWindow by mutableStateOf(Offset.Zero)
    var hasRecordedContent by mutableStateOf(false)
}

val LocalLiquidBackdropState = staticCompositionLocalOf<LiquidBackdropState?> { null }

@Immutable
private data class OpticalGlassParams(
    val blurRadiusDp: Dp,
    val bevelWidthDp: Dp,
    val refractionHeightDp: Dp,
    val dispersionStrength: Float,
    val tintAlphaDark: Float,
    val tintAlphaLight: Float,
    val specularIntensityDark: Float,
    val specularIntensityLight: Float
)

private fun GlassMaterialVariant.toOpticalParams(): OpticalGlassParams = when (this) {
    GlassMaterialVariant.REGULAR -> OpticalGlassParams(
        blurRadiusDp = 9.dp,
        bevelWidthDp = 18.dp,
        refractionHeightDp = 16.dp,
        dispersionStrength = 0.10f,
        tintAlphaDark = 0.11f,
        tintAlphaLight = 0.50f,
        specularIntensityDark = 0.72f,
        specularIntensityLight = 0.92f
    )
    GlassMaterialVariant.CLEAR -> OpticalGlassParams(
        blurRadiusDp = 3.dp,
        bevelWidthDp = 15.dp,
        refractionHeightDp = 20.dp,
        dispersionStrength = 0.10f,
        tintAlphaDark = 0.06f,
        tintAlphaLight = 0.28f,
        specularIntensityDark = 0.88f,
        specularIntensityLight = 0.98f
    )
    GlassMaterialVariant.MODAL -> OpticalGlassParams(
        blurRadiusDp = 14.dp,
        bevelWidthDp = 22.dp,
        refractionHeightDp = 18.dp,
        dispersionStrength = 0.10f,
        tintAlphaDark = 0.56f,
        tintAlphaLight = 0.74f,
        specularIntensityDark = 0.80f,
        specularIntensityLight = 0.95f
    )
}

/**
 * Single-pass AGSL Optical Liquid Glass Lens shader (Android 13+ / API 33+):
 * - Rounded-rectangle Signed Distance Field (SDF) with continuous smooth normals.
 * - Physical SDF edge compression (`uRefractionHeight` / `uBevelWidth`) bending the captured
 *   live backdrop inward along the curved bevel like a convex physical glass lens.
 * - Subtle per-channel RGB chromatic dispersion (`uDispersion = 0.10f`) strictly along the curved
 *   bevel edge—realistic optical separation without harsh rainbow banding.
 * - Two-lobe sensor/light-driven specular rim lighting (primary overhead-left lobe + secondary
 *   opposing internal-reflection catch-light lobe) and gentle vibrancy boost.
 */
private const val LIQUID_GLASS_LENS_AGSL = """
uniform shader content;
uniform float2 uSize;
uniform float uCornerRadius;
uniform float uBevelWidth;
uniform float uRefractionHeight;
uniform float uDispersion;
uniform float2 uLightDir;
uniform float4 uTintColor;
uniform float uSpecularStrength;
uniform float uIsDark;

float sdRoundBox(float2 p, float2 halfSize, float r) {
    float2 q = abs(p) - (halfSize - float2(r));
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

float2 sdNormal(float2 p, float2 halfSize, float r) {
    float eps = 1.0;
    float gx = sdRoundBox(p + float2(eps, 0.0), halfSize, r) - sdRoundBox(p - float2(eps, 0.0), halfSize, r);
    float gy = sdRoundBox(p + float2(0.0, eps), halfSize, r) - sdRoundBox(p - float2(0.0, eps), halfSize, r);
    float len = max(length(float2(gx, gy)), 0.0001);
    return float2(gx, gy) / len;
}

half4 main(float2 fragCoord) {
    float2 halfSize = max(uSize * 0.5, float2(1.0));
    float r = min(uCornerRadius, min(halfSize.x, halfSize.y));
    float2 p = fragCoord - halfSize;

    float sdf = sdRoundBox(p, halfSize, r);
    float coverage = smoothstep(0.75, -0.75, sdf);
    if (coverage <= 0.001) {
        return half4(0.0);
    }

    float distFromEdge = max(-sdf, 0.0);
    float bevel = max(uBevelWidth, 1.0);
    float t = clamp(distFromEdge / bevel, 0.0, 1.0);

    // Convex curved meniscus profile: steepest refraction right at the rounded bevel rim
    float edgeCurve = pow(1.0 - t, 2.25);
    float2 normal = sdNormal(p, halfSize, r);
    float2 refractDir = -normal;
    float dispPx = uRefractionHeight * edgeCurve;

    // Physical per-channel RGB chromatic dispersion (dispersionStrength = 0.10f)
    float2 maxCoord = max(uSize - float2(0.5), float2(0.5));
    float2 uvR = clamp(fragCoord + refractDir * dispPx * (1.0 + uDispersion), float2(0.5), maxCoord);
    float2 uvG = clamp(fragCoord + refractDir * dispPx, float2(0.5), maxCoord);
    float2 uvB = clamp(fragCoord + refractDir * dispPx * (1.0 - uDispersion), float2(0.5), maxCoord);

    float3 refracted;
    refracted.r = content.eval(uvR).r;
    refracted.g = content.eval(uvG).g;
    refracted.b = content.eval(uvB).b;

    // Gentle optical vibrancy lift so colors sing cleanly through the lens
    float luma = dot(refracted, float3(0.299, 0.587, 0.114));
    float satBoost = (uIsDark > 0.5) ? 1.18 : 1.12;
    refracted = mix(float3(luma), refracted, satBoost);

    // Subtle glass thickness darkening near the very edge in Light mode or subtle core lift in Dark
    float3 glassCol = mix(refracted, uTintColor.rgb, uTintColor.a);

    // Two-lobe sensor/light-driven specular rim highlights
    float2 lightDir = normalize(uLightDir);
    float lobePrimary = pow(max(dot(normal, lightDir), 0.0), 2.6);
    float lobeSecondary = pow(max(dot(normal, -lightDir), 0.0), 3.6) * 0.48;
    float twoLobe = lobePrimary + lobeSecondary;

    // Razor-crisp optical rim band (~2.2px hairline along bevel outer lip)
    float rimLine = smoothstep(2.4, 0.25, distFromEdge);
    float innerBevelGlow = smoothstep(bevel * 0.55, 0.0, distFromEdge) * (0.14 * lobePrimary + 0.06 * lobeSecondary);

    float rimFloor = (uIsDark > 0.5) ? 0.14 : 0.28;
    float rimSpec = rimLine * (rimFloor + twoLobe * uSpecularStrength);

    float3 specColor = (uIsDark > 0.5) ? float3(0.96, 0.98, 1.0) : float3(1.0, 1.0, 1.0);
    glassCol = clamp(glassCol + specColor * (rimSpec + innerBevelGlow), 0.0, 1.0);

    // Subtle opposing dark micro-contrast edge in Light mode so Clear pills read crisply on bright alabaster
    if (uIsDark <= 0.5) {
        float shadowLip = smoothstep(1.6, 0.0, distFromEdge) * max(dot(normal, -lightDir), 0.0) * 0.09;
        glassCol = clamp(glassCol - float3(shadowLip), 0.0, 1.0);
    }

    return half4(glassCol * coverage, coverage);
}
"""

/**
 * Observes device gravity/tilt sensor with low-pass smoothing to drive dynamic two-lobe specular
 * rim highlights on Liquid Glass surfaces. Gracefully falls back to crisp overhead-left lighting
 * on devices without a gravity sensor or in previews.
 */
@Composable
fun rememberGlassLightDirection(): Pair<State<Float>, State<Float>> {
    val context = LocalContext.current
    val dirX = remember { mutableFloatStateOf(-0.56f) }
    val dirY = remember { mutableFloatStateOf(-0.83f) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val gravitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (sensorManager == null || gravitySensor == null) {
            onDispose { }
        } else {
            val listener = object : SensorEventListener {
                private var smoothX = -0.56f
                private var smoothY = -0.83f

                override fun onSensorChanged(event: SensorEvent) {
                    // Combine gentle device tilt with overhead-left base light
                    val gx = (event.values.getOrNull(0) ?: 0f) / 9.81f
                    val gy = (event.values.getOrNull(1) ?: 0f) / 9.81f
                    val targetX = (-0.52f - gx * 0.45f).coerceIn(-0.92f, 0.92f)
                    val targetY = (-0.82f + (gy - 0.5f) * 0.35f).coerceIn(-0.96f, -0.28f)
                    val len = hypot(targetX, targetY).coerceAtLeast(0.001f)
                    val nx = targetX / len
                    val ny = targetY / len

                    smoothX += (nx - smoothX) * 0.14f
                    smoothY += (ny - smoothY) * 0.14f

                    if (abs(smoothX - dirX.floatValue) > 0.015f || abs(smoothY - dirY.floatValue) > 0.015f) {
                        dirX.floatValue = smoothX
                        dirY.floatValue = smoothY
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            sensorManager.registerListener(listener, gravitySensor, SensorManager.SENSOR_DELAY_UI)
            onDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }

    return dirX to dirY
}

/**
 * True optical Liquid Glass modifier:
 * - On Android 13+ (API 33+) when mounted inside a [LiquidBackdropState]: captures the live
 *   window-aligned backdrop crop into a per-surface [GraphicsLayer], applies a chained native
 *   `RenderEffect` (soft frost blur + single-pass AGSL SDF refraction, `0.10f` RGB chromatic
 *   dispersion, and two-lobe specular rim lighting), and updates continuously every frame with
 *   ZERO Compose recompositions.
 * - On Android 12 (API 31–32): captures & blurs the live backdrop via `RenderEffect.createBlurEffect`
 *   with crisp two-lobe specular rim highlight.
 * - In standalone previews (no [LiquidBackdropState]): renders a crisp translucent fallback.
 */
fun Modifier.opticalLiquidGlass(
    cornerRadius: Dp = 24.dp,
    variant: GlassMaterialVariant = GlassMaterialVariant.REGULAR,
    tintOverride: Color? = null,
    shapeOverride: Shape? = null
): Modifier = composed {
    val glass = LocalGlassPalette.current
    val backdropState = LocalLiquidBackdropState.current
    val density = LocalDensity.current
    val params = remember(variant) { variant.toOpticalParams() }
    val shape = shapeOverride ?: RoundedCornerShape(cornerRadius)

    // Preview / no-backdrop fallback
    if (backdropState == null) {
        val fallbackFill = tintOverride?.copy(alpha = if (glass.isDark) 0.24f else 0.18f)
            ?: when (variant) {
                GlassMaterialVariant.MODAL -> glass.modalFill
                GlassMaterialVariant.CLEAR -> glass.surfaceFill
                GlassMaterialVariant.REGULAR -> glass.interactiveFill
            }
        val fallbackRim = Brush.verticalGradient(
            0.0f to glass.specularRimTop,
            0.38f to glass.specularRimMid,
            1.0f to glass.specularRimBottom
        )
        return@composed this
            .clip(shape)
            .background(fallbackFill, shape)
            .border(1.dp, fallbackRim, shape)
    }

    val lensLayer = rememberGraphicsLayer()
    val positionInWindowState = remember { mutableStateOf(Offset.Zero) }

    val runtimeShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { RuntimeShader(LIQUID_GLASS_LENS_AGSL) }.getOrNull()
        } else {
            null
        }
    }

    // Cache last applied RenderEffect uniform key so we only rebuild RenderEffect when size/light/theme changes
    val effectCache = remember {
        object {
            var lastKey: String = ""
            var cachedEffect: androidx.compose.ui.graphics.RenderEffect? = null
        }
    }

    val blurPx = with(density) { params.blurRadiusDp.toPx() }
    val bevelPx = with(density) { params.bevelWidthDp.toPx() }
    val refractionPx = with(density) { params.refractionHeightDp.toPx() }
    val cornerPx = with(density) { cornerRadius.toPx() }

    val tintColor = remember(glass, variant, tintOverride) {
        when {
            tintOverride != null -> tintOverride.copy(alpha = if (glass.isDark) 0.24f else 0.20f)
            variant == GlassMaterialVariant.MODAL -> glass.modalFill
            glass.isDark -> Color.White.copy(alpha = params.tintAlphaDark)
            else -> Color.White.copy(alpha = params.tintAlphaLight)
        }
    }
    val specStrength = if (glass.isDark) params.specularIntensityDark else params.specularIntensityLight

    val fallbackRimBrush = remember(glass) {
        Brush.verticalGradient(
            0.0f to glass.specularRimTop,
            0.38f to glass.specularRimMid,
            1.0f to glass.specularRimBottom
        )
    }

    this
        .onGloballyPositioned { coords ->
            val pos = coords.positionInWindow()
            if (pos != positionInWindowState.value) {
                positionInWindowState.value = pos
            }
        }
        .clip(shape)
        .drawBehind {
            // Read animation tick strictly in draw phase -> continuous live sampling, 0 recompositions!
            @Suppress("UNUSED_VARIABLE")
            val tick = backdropState.frameTick.value

            val w = size.width
            val h = size.height
            val intW = w.roundToInt().coerceAtLeast(1)
            val intH = h.roundToInt().coerceAtLeast(1)

            if (!backdropState.hasRecordedContent) {
                drawRect(color = tintColor)
                return@drawBehind
            }

            val elemPos = positionInWindowState.value
            val rootPos = backdropState.rootOffsetInWindow
            val dx = elemPos.x - rootPos.x
            val dy = elemPos.y - rootPos.y

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && runtimeShader != null) {
                val lx = backdropState.lightDirX.value
                val ly = backdropState.lightDirY.value
                val effectKey = "${intW}x${intH}_${cornerPx.roundToInt()}_${(lx * 50).roundToInt()}_${(ly * 50).roundToInt()}_${tintColor.value}_${glass.isDark}"

                if (effectCache.lastKey != effectKey) {
                    val effectiveCorner = if (shapeOverride != null) minOf(w, h) * 0.5f else cornerPx
                    runtimeShader.setFloatUniform("uSize", w, h)
                    runtimeShader.setFloatUniform("uCornerRadius", effectiveCorner)
                    runtimeShader.setFloatUniform("uBevelWidth", bevelPx)
                    runtimeShader.setFloatUniform("uRefractionHeight", refractionPx)
                    runtimeShader.setFloatUniform("uDispersion", params.dispersionStrength)
                    runtimeShader.setFloatUniform("uLightDir", lx, ly)
                    runtimeShader.setFloatUniform(
                        "uTintColor",
                        tintColor.red,
                        tintColor.green,
                        tintColor.blue,
                        tintColor.alpha
                    )
                    runtimeShader.setFloatUniform("uSpecularStrength", specStrength)
                    runtimeShader.setFloatUniform("uIsDark", if (glass.isDark) 1f else 0f)

                    val lensEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader, "content")
                    val chained = if (blurPx > 0.5f) {
                        val blurEffect = RenderEffect.createBlurEffect(
                            blurPx,
                            blurPx,
                            Shader.TileMode.CLAMP
                        )
                        RenderEffect.createChainEffect(lensEffect, blurEffect)
                    } else {
                        lensEffect
                    }
                    effectCache.cachedEffect = chained.asComposeRenderEffect()
                    effectCache.lastKey = effectKey
                }

                lensLayer.renderEffect = effectCache.cachedEffect
                lensLayer.record(
                    density = this,
                    layoutDirection = layoutDirection,
                    size = IntSize(intW, intH)
                ) {
                    translate(left = -dx, top = -dy) {
                        drawLayer(backdropState.graphicsLayer)
                    }
                }
                drawLayer(lensLayer)
            } else {
                // Android 12 (API 31–32) graceful fallback: live RenderEffect blur + translucent tint + rim
                val effectKey = "api31_${blurPx.roundToInt()}"
                if (effectCache.lastKey != effectKey) {
                    effectCache.cachedEffect = if (blurPx > 0.5f) {
                        RenderEffect.createBlurEffect(
                            blurPx,
                            blurPx,
                            Shader.TileMode.CLAMP
                        ).asComposeRenderEffect()
                    } else {
                        null
                    }
                    effectCache.lastKey = effectKey
                }

                lensLayer.renderEffect = effectCache.cachedEffect
                lensLayer.record(
                    density = this,
                    layoutDirection = layoutDirection,
                    size = IntSize(intW, intH)
                ) {
                    translate(left = -dx, top = -dy) {
                        drawLayer(backdropState.graphicsLayer)
                    }
                }
                drawLayer(lensLayer)
                drawRect(color = tintColor)
            }
        }
        .let { base ->
            // On Android 12 fallback (without AGSL rim), add our crisp 1dp vertical specular rim border
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || runtimeShader == null) {
                base.border(1.dp, fallbackRimBrush, shape)
            } else {
                base
            }
        }
}
