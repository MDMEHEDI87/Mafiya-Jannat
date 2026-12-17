package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.ProposalChoice
import com.example.model.SceneComposition
import com.example.model.TouchBurst
import com.example.ui.theme.ChampagneSilver
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JasmineWhite
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.SoftBlueGlow
import com.example.ui.theme.SubtleLavender
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class AmbientParticle(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val speedY: Float,
    val driftPhase: Float,
    val driftAmp: Float,
    val baseAlpha: Float,
    val kind: Int, // 0: silver dust, 1: blue glint, 2: star, 3: bokeh
)

private data class FallingPetal(
    val layer: Int, // 0 = distant, 1 = mid, 2 = foreground
    val startX: Float,
    val startY: Float,
    val speedY: Float,
    val swayFreq: Float,
    val swayAmp: Float,
    val rotSpeed: Float,
    val initialRot: Float,
    val lengthDp: Float,
    val widthDp: Float,
    val alpha: Float,
)

@Composable
fun AtmosphericOverlayEngine(
    composition: SceneComposition,
    selectedChoice: ProposalChoice,
    isAnimationActive: Boolean,
    reducedMotion: Boolean,
    touchBursts: List<TouchBurst>,
    onPruneBursts: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var elapsedSeconds by remember { mutableLongStateOf(0L) }
    var frameTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(isAnimationActive, reducedMotion, touchBursts.isNotEmpty()) {
        if (!isAnimationActive && touchBursts.isEmpty()) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos == 0L) {
                    lastNanos = frameNanos
                }
                val deltaMillis = ((frameNanos - lastNanos) / 1_000_000L).coerceIn(0L, 64L)
                lastNanos = frameNanos
                if (isAnimationActive && !reducedMotion) {
                    elapsedSeconds += deltaMillis
                }
                val now = System.currentTimeMillis()
                frameTimeMillis = now
                if (touchBursts.isNotEmpty()) {
                    onPruneBursts(now)
                }
            }
            if (!isAnimationActive && touchBursts.isEmpty()) break
            if (reducedMotion && touchBursts.isEmpty()) break
        }
    }

    val particles = remember {
        val rng = Random(20261217)
        List(44) { idx ->
            val kind = when {
                idx < 14 -> 0 // silver dust
                idx < 26 -> 1 // blue glowing particle
                idx < 37 -> 2 // star glint
                else -> 3 // soft bokeh
            }
            AmbientParticle(
                xFraction = rng.nextFloat(),
                yFraction = rng.nextFloat(),
                radiusDp = when (kind) {
                    3 -> 16f + rng.nextFloat() * 24f
                    1 -> 2.4f + rng.nextFloat() * 3.2f
                    2 -> 1.4f + rng.nextFloat() * 1.8f
                    else -> 1.2f + rng.nextFloat() * 2.0f
                },
                speedY = when (kind) {
                    3 -> 0.008f + rng.nextFloat() * 0.01f
                    2 -> 0.002f
                    else -> 0.012f + rng.nextFloat() * 0.022f
                },
                driftPhase = rng.nextFloat() * (2f * PI).toFloat(),
                driftAmp = 0.015f + rng.nextFloat() * 0.03f,
                baseAlpha = when (kind) {
                    3 -> 0.06f + rng.nextFloat() * 0.08f
                    2 -> 0.35f + rng.nextFloat() * 0.45f
                    else -> 0.25f + rng.nextFloat() * 0.45f
                },
                kind = kind,
            )
        }
    }

    val petals = remember {
        val rng = Random(918273)
        List(24) { idx ->
            val layer = when {
                idx < 9 -> 0 // Distant
                idx < 18 -> 1 // Mid floating
                else -> 2 // Foreground
            }
            FallingPetal(
                layer = layer,
                startX = rng.nextFloat(),
                startY = rng.nextFloat(),
                speedY = when (layer) {
                    0 -> 0.018f + rng.nextFloat() * 0.014f
                    1 -> 0.032f + rng.nextFloat() * 0.02f
                    else -> 0.052f + rng.nextFloat() * 0.026f
                },
                swayFreq = 0.45f + rng.nextFloat() * 0.7f,
                swayAmp = 0.025f + rng.nextFloat() * 0.045f,
                rotSpeed = (if (rng.nextBoolean()) 1f else -1f) * (14f + rng.nextFloat() * 26f),
                initialRot = rng.nextFloat() * 360f,
                lengthDp = when (layer) {
                    0 -> 7f + rng.nextFloat() * 3f
                    1 -> 11f + rng.nextFloat() * 4f
                    else -> 16f + rng.nextFloat() * 5f
                },
                widthDp = when (layer) {
                    0 -> 3.8f + rng.nextFloat() * 1.4f
                    1 -> 5.6f + rng.nextFloat() * 1.8f
                    else -> 8.2f + rng.nextFloat() * 2.4f
                },
                alpha = when (layer) {
                    0 -> 0.18f + rng.nextFloat() * 0.14f
                    1 -> 0.42f + rng.nextFloat() * 0.22f
                    else -> 0.66f + rng.nextFloat() * 0.22f
                },
            )
        }
    }

    val petalDensityLimit = when (composition) {
        SceneComposition.QUIET_HONESTY -> 14
        SceneComposition.ENDING_BLOOM -> when (selectedChoice) {
            ProposalChoice.NO -> 10
            ProposalChoice.YES -> 24
            else -> 16
        }
        SceneComposition.PROPOSAL_GARDEN -> 24
        else -> 19
    }

    val tSec = elapsedSeconds / 1000f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val densityScale = density

        // 1. Distant Layer Petals (behind particles/midground)
        petals.take(petalDensityLimit).filter { it.layer == 0 }.forEach { petal ->
            drawAnimatedPetal(petal, tSec, w, h, densityScale)
        }

        // 2. Atmospheric Particles & Stars
        particles.forEach { p ->
            val yFrac = if (p.kind == 2) {
                p.yFraction
            } else {
                ((p.yFraction - tSec * p.speedY) % 1f + 1f) % 1f
            }
            val xFrac = (p.xFraction + sin(tSec * 0.6f + p.driftPhase) * p.driftAmp)
                .coerceIn(-0.05f, 1.05f)
            val cx = xFrac * w
            val cy = yFrac * h
            val r = p.radiusDp * densityScale

            when (p.kind) {
                0 -> { // Silver dust
                    drawCircle(
                        color = ChampagneSilver.copy(alpha = p.baseAlpha),
                        radius = r,
                        center = Offset(cx, cy),
                    )
                }
                1 -> { // Blue glowing pearl particle
                    val twinkle = 0.7f + 0.3f * sin(tSec * 1.4f + p.driftPhase)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                PearlWhite.copy(alpha = p.baseAlpha * twinkle),
                                SoftBlueGlow.copy(alpha = p.baseAlpha * 0.55f * twinkle),
                                Color.Transparent,
                            ),
                            center = Offset(cx, cy),
                            radius = r * 2.8f,
                        ),
                        radius = r * 2.8f,
                        center = Offset(cx, cy),
                    )
                }
                2 -> { // Star glint
                    val twinkle = 0.45f + 0.55f * sin(tSec * 1.8f + p.driftPhase)
                    drawCircle(
                        color = JasmineWhite.copy(alpha = p.baseAlpha * twinkle),
                        radius = r,
                        center = Offset(cx, cy),
                    )
                }
                3 -> { // Soft bokeh
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                SoftBlueGlow.copy(alpha = p.baseAlpha),
                                SubtleLavender.copy(alpha = p.baseAlpha * 0.45f),
                                Color.Transparent,
                            ),
                            center = Offset(cx, cy),
                            radius = r,
                        ),
                        radius = r,
                        center = Offset(cx, cy),
                    )
                }
            }
        }

        // 3. Mid-layer floating petals
        petals.take(petalDensityLimit).filter { it.layer == 1 }.forEach { petal ->
            drawAnimatedPetal(petal, tSec, w, h, densityScale)
        }

        // 4. Foreground drifting petals
        petals.take(petalDensityLimit).filter { it.layer == 2 }.forEach { petal ->
            drawAnimatedPetal(petal, tSec, w, h, densityScale)
        }

        // 5. Touch Ripples & Petal Bursts
        touchBursts.forEach { burst ->
            val ageMillis = (frameTimeMillis - burst.createdAtMillis).coerceAtLeast(0L)
            val progress = (ageMillis / 1050f).coerceIn(0f, 1f)
            if (progress < 1f) {
                val inv = 1f - progress
                val easeOut = 1f - inv * inv
                val origin = Offset(burst.x, burst.y)

                // Soft expanding blue-white glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SoftBlueGlow.copy(alpha = 0.34f * inv),
                            ElectricBlue.copy(alpha = 0.16f * inv),
                            Color.Transparent,
                        ),
                        center = origin,
                        radius = (74f * densityScale) * (0.25f + easeOut),
                    ),
                    radius = (74f * densityScale) * (0.25f + easeOut),
                    center = origin,
                )

                // Crisp ripple ring
                drawCircle(
                    color = PearlWhite.copy(alpha = 0.48f * inv),
                    radius = (12f + 62f * easeOut) * densityScale,
                    center = origin,
                    style = Stroke(width = (2.2f * inv + 0.6f) * densityScale),
                )

                // Radial jasmine petal burst + silver sparks
                val burstRng = Random(burst.seed)
                for (i in 0 until 6) {
                    val angle = (i * 60f + burstRng.nextFloat() * 24f) * (PI / 180.0)
                    val dist = (14f + 56f * easeOut) * densityScale
                    val px = origin.x + (cos(angle) * dist).toFloat()
                    val py = origin.y + (sin(angle) * dist).toFloat() + (12f * progress * densityScale)
                    drawJasminePetalShape(
                        center = Offset(px, py),
                        length = (10f * densityScale) * (0.7f + 0.3f * inv),
                        width = (5.2f * densityScale) * (0.7f + 0.3f * inv),
                        rotationDegrees = (angle * 180.0 / PI).toFloat() + 90f + progress * 45f,
                        alpha = 0.85f * inv,
                        glowTint = true,
                    )
                }
                for (s in 0 until 7) {
                    val angle = (s * 51f + burstRng.nextFloat() * 30f) * (PI / 180.0)
                    val dist = (10f + 70f * easeOut) * densityScale
                    val sx = origin.x + (cos(angle) * dist).toFloat()
                    val sy = origin.y + (sin(angle) * dist).toFloat()
                    drawCircle(
                        color = ChampagneSilver.copy(alpha = 0.9f * inv),
                        radius = (1.8f * densityScale) * inv + 0.5f,
                        center = Offset(sx, sy),
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawAnimatedPetal(
    petal: FallingPetal,
    tSec: Float,
    w: Float,
    h: Float,
    densityScale: Float,
) {
    val yFrac = (petal.startY + tSec * petal.speedY) % 1.12f - 0.06f
    val xFrac = petal.startX + sin(tSec * petal.swayFreq + petal.startY * 8f) * petal.swayAmp
    val rot = petal.initialRot + tSec * petal.rotSpeed
    drawJasminePetalShape(
        center = Offset(xFrac * w, yFrac * h),
        length = petal.lengthDp * densityScale,
        width = petal.widthDp * densityScale,
        rotationDegrees = rot,
        alpha = petal.alpha,
        glowTint = petal.layer == 0,
    )
}
