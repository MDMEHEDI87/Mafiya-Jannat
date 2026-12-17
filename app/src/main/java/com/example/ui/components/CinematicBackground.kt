package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.ProposalChoice
import com.example.model.SceneComposition
import com.example.ui.theme.AbsoluteBlack
import com.example.ui.theme.ChampagneSilver
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SoftBlueGlow
import com.example.ui.theme.SubtleLavender
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun CinematicBackground(
    composition: SceneComposition,
    selectedChoice: ProposalChoice,
    isAnimationActive: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "midnight_backdrop")
    val breathe by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breathe",
    )
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "drift",
    )

    val effectiveBreathe = if (isAnimationActive && !reducedMotion) breathe else 0.5f
    val effectiveSway = if (isAnimationActive && !reducedMotion) sin(drift) * 14f else 0f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // 1. Deep midnight sky base
        val baseStops = when (composition) {
            SceneComposition.AWAKENING, SceneComposition.SPOTLIGHT_BLOOM -> arrayOf(
                0f to AbsoluteBlack,
                0.48f to MidnightBlack,
                0.85f to DeepNavy,
                1f to AbsoluteBlack,
            )
            SceneComposition.PROPOSAL_GARDEN -> arrayOf(
                0f to AbsoluteBlack,
                0.35f to DeepNavy,
                0.72f to RoyalBlue.copy(alpha = 0.55f),
                1f to AbsoluteBlack,
            )
            SceneComposition.ENDING_BLOOM -> when (selectedChoice) {
                ProposalChoice.YES -> arrayOf(
                    0f to MidnightBlack,
                    0.4f to DeepNavy,
                    0.78f to RoyalBlue.copy(alpha = 0.52f),
                    1f to MidnightBlack,
                )
                ProposalChoice.NO -> arrayOf(
                    0f to AbsoluteBlack,
                    0.55f to MidnightBlack,
                    1f to DeepNavy.copy(alpha = 0.85f),
                )
                else -> arrayOf(
                    0f to AbsoluteBlack,
                    0.45f to DeepNavy,
                    0.85f to MidnightBlack,
                    1f to AbsoluteBlack,
                )
            }
            else -> arrayOf(
                0f to AbsoluteBlack,
                0.38f to MidnightBlack,
                0.76f to DeepNavy,
                1f to MidnightBlack,
            )
        }
        drawRect(brush = Brush.verticalGradient(colorStops = baseStops))

        // 2. Moonlight glow & directional atmospheric rays
        val moonCenter = when (composition) {
            SceneComposition.AWAKENING -> Offset(w * 0.5f, h * 0.24f)
            SceneComposition.CONNECTION -> Offset(w * 0.78f, h * 0.16f)
            SceneComposition.CURIOSITY -> Offset(w * 0.24f, h * 0.18f)
            SceneComposition.GARDEN_VINES -> Offset(w * 0.74f, h * 0.14f)
            SceneComposition.SPOTLIGHT_BLOOM -> Offset(w * 0.5f, h * 0.22f)
            SceneComposition.HORIZON_STARS -> Offset(w * 0.5f, h * 0.54f)
            SceneComposition.FLORAL_ARCH -> Offset(w * 0.5f, h * 0.18f)
            SceneComposition.QUIET_HONESTY -> Offset(w * 0.32f, h * 0.22f)
            SceneComposition.PROPOSAL_GARDEN -> Offset(w * 0.5f, h * 0.20f)
            SceneComposition.ENDING_BLOOM -> Offset(w * 0.5f, h * 0.22f)
        }

        val glowAlpha = when (composition) {
            SceneComposition.PROPOSAL_GARDEN -> 0.36f + effectiveBreathe * 0.1f
            SceneComposition.ENDING_BLOOM -> if (selectedChoice == ProposalChoice.NO) 0.18f else 0.34f + effectiveBreathe * 0.1f
            else -> 0.24f + effectiveBreathe * 0.08f
        }

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    SoftBlueGlow.copy(alpha = glowAlpha),
                    ElectricBlue.copy(alpha = glowAlpha * 0.55f),
                    RoyalBlue.copy(alpha = glowAlpha * 0.32f),
                    Color.Transparent,
                ),
                center = moonCenter,
                radius = w * 0.85f,
            ),
            radius = w * 0.85f,
            center = moonCenter,
        )

        drawLightRays(
            origin = Offset(moonCenter.x, -h * 0.08f),
            width = w,
            height = h,
            intensity = glowAlpha * 0.42f,
        )

        // 3. Soft blue atmospheric fog near horizon / lower third
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    RoyalBlue.copy(alpha = 0.26f + effectiveBreathe * 0.06f),
                    DeepNavy.copy(alpha = 0.18f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.5f, h * 0.88f),
                radius = w * 0.95f,
            ),
            radius = w * 0.95f,
            center = Offset(w * 0.5f, h * 0.88f),
        )

        // 4. Scene-specific environmental storytelling layers
        when (composition) {
            SceneComposition.AWAKENING -> {
                drawJasmineBlossom(
                    center = Offset(w * 0.5f, h * 0.24f),
                    radius = w * 0.135f,
                    rotationDegrees = effectiveSway * 0.35f,
                    bloomProgress = 0.86f + effectiveBreathe * 0.14f,
                    alpha = 0.95f,
                    glowStrength = 0.65f,
                )
            }

            SceneComposition.CONNECTION -> {
                // Translucent whisper-like arcs and delicate nodes
                drawConnectionArcs(w, h, effectiveBreathe)
                drawJasmineBlossom(
                    center = Offset(w * 0.18f, h * 0.19f),
                    radius = w * 0.072f,
                    rotationDegrees = -14f + effectiveSway * 0.4f,
                    alpha = 0.85f,
                )
                drawJasmineBlossom(
                    center = Offset(w * 0.84f, h * 0.26f),
                    radius = w * 0.064f,
                    rotationDegrees = 22f - effectiveSway * 0.3f,
                    alpha = 0.82f,
                )
            }

            SceneComposition.CURIOSITY -> {
                // Flowing blue light trails
                drawLightTrails(w, h, effectiveBreathe)
                drawJasmineBlossom(
                    center = Offset(w * 0.78f, h * 0.2f),
                    radius = w * 0.085f,
                    rotationDegrees = 18f + effectiveSway * 0.4f,
                    alpha = 0.88f,
                )
            }

            SceneComposition.GARDEN_VINES -> {
                drawJasmineVine(
                    start = Offset(-w * 0.04f, h * 0.04f),
                    control1 = Offset(w * 0.24f, h * 0.12f),
                    control2 = Offset(w * 0.14f, h * 0.26f),
                    end = Offset(w * 0.38f, h * 0.33f),
                    blossomPositions = listOf(0.24f, 0.56f, 0.85f),
                    baseRadius = w * 0.055f,
                    swayOffset = effectiveSway,
                )
                drawJasmineVine(
                    start = Offset(w * 1.04f, h * 0.08f),
                    control1 = Offset(w * 0.76f, h * 0.15f),
                    control2 = Offset(w * 0.85f, h * 0.27f),
                    end = Offset(w * 0.65f, h * 0.32f),
                    blossomPositions = listOf(0.28f, 0.65f, 0.92f),
                    baseRadius = w * 0.052f,
                    swayOffset = -effectiveSway * 0.8f,
                )
            }

            SceneComposition.SPOTLIGHT_BLOOM -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            PearlWhite.copy(alpha = 0.18f + effectiveBreathe * 0.06f),
                            SoftBlueGlow.copy(alpha = 0.14f),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.5f, h * 0.22f),
                        radius = w * 0.34f,
                    ),
                    radius = w * 0.34f,
                    center = Offset(w * 0.5f, h * 0.22f),
                )
                drawJasmineBlossom(
                    center = Offset(w * 0.5f, h * 0.22f),
                    radius = w * 0.125f,
                    rotationDegrees = effectiveSway * 0.25f,
                    alpha = 0.96f,
                    glowStrength = 0.72f,
                )
            }

            SceneComposition.HORIZON_STARS -> {
                // Distant luminous horizon line
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            SoftBlueGlow.copy(alpha = 0.42f + effectiveBreathe * 0.12f),
                            PearlWhite.copy(alpha = 0.55f),
                            SoftBlueGlow.copy(alpha = 0.42f + effectiveBreathe * 0.12f),
                            Color.Transparent,
                        ),
                    ),
                    start = Offset(0f, h * 0.78f),
                    end = Offset(w, h * 0.78f),
                    strokeWidth = 2.2f,
                )
                drawJasmineBlossom(
                    center = Offset(w * 0.5f, h * 0.19f),
                    radius = w * 0.088f,
                    rotationDegrees = -12f + effectiveSway * 0.3f,
                    alpha = 0.86f,
                )
            }

            SceneComposition.FLORAL_ARCH -> {
                drawJasmineVine(
                    start = Offset(0f, h * 0.28f),
                    control1 = Offset(w * 0.16f, h * 0.06f),
                    control2 = Offset(w * 0.36f, h * 0.06f),
                    end = Offset(w * 0.5f, h * 0.11f),
                    blossomPositions = listOf(0.2f, 0.52f, 0.84f),
                    baseRadius = w * 0.052f,
                    swayOffset = effectiveSway * 0.6f,
                )
                drawJasmineVine(
                    start = Offset(w, h * 0.28f),
                    control1 = Offset(w * 0.84f, h * 0.06f),
                    control2 = Offset(w * 0.64f, h * 0.06f),
                    end = Offset(w * 0.5f, h * 0.11f),
                    blossomPositions = listOf(0.2f, 0.52f, 0.84f),
                    baseRadius = w * 0.052f,
                    swayOffset = -effectiveSway * 0.6f,
                )
            }

            SceneComposition.QUIET_HONESTY -> {
                drawJasmineBlossom(
                    center = Offset(w * 0.26f, h * 0.21f),
                    radius = w * 0.078f,
                    rotationDegrees = -18f + effectiveSway * 0.2f,
                    alpha = 0.78f,
                    glowStrength = 0.35f,
                )
                drawJasmineBud(
                    center = Offset(w * 0.75f, h * 0.18f),
                    size = w * 0.07f,
                    angleDegrees = 24f,
                    alpha = 0.74f,
                )
            }

            SceneComposition.PROPOSAL_GARDEN -> {
                drawJasmineVine(
                    start = Offset(-w * 0.03f, h * 0.08f),
                    control1 = Offset(w * 0.22f, h * 0.04f),
                    control2 = Offset(w * 0.36f, h * 0.14f),
                    end = Offset(w * 0.5f, h * 0.12f),
                    blossomPositions = listOf(0.22f, 0.58f, 0.92f),
                    baseRadius = w * 0.058f,
                    swayOffset = effectiveSway * 0.7f,
                )
                drawJasmineVine(
                    start = Offset(w * 1.03f, h * 0.08f),
                    control1 = Offset(w * 0.78f, h * 0.04f),
                    control2 = Offset(w * 0.64f, h * 0.14f),
                    end = Offset(w * 0.5f, h * 0.12f),
                    blossomPositions = listOf(0.22f, 0.58f, 0.92f),
                    baseRadius = w * 0.058f,
                    swayOffset = -effectiveSway * 0.7f,
                )
                drawJasmineBlossom(
                    center = Offset(w * 0.5f, h * 0.15f),
                    radius = w * 0.095f,
                    rotationDegrees = effectiveSway * 0.3f,
                    alpha = 0.96f,
                    glowStrength = 0.75f,
                )
            }

            SceneComposition.ENDING_BLOOM -> {
                val bloomScale = when (selectedChoice) {
                    ProposalChoice.YES -> 0.115f
                    ProposalChoice.NO -> 0.072f
                    else -> 0.09f
                }
                val clusterAlpha = if (selectedChoice == ProposalChoice.NO) 0.74f else 0.95f
                drawJasmineBlossom(
                    center = Offset(w * 0.5f, h * 0.20f),
                    radius = w * bloomScale,
                    rotationDegrees = effectiveSway * 0.25f,
                    alpha = clusterAlpha,
                    glowStrength = if (selectedChoice == ProposalChoice.YES) 0.8f else 0.42f,
                )
                if (selectedChoice != ProposalChoice.NO) {
                    drawJasmineBlossom(
                        center = Offset(w * 0.28f, h * 0.24f),
                        radius = w * 0.058f,
                        rotationDegrees = -26f + effectiveSway * 0.4f,
                        alpha = 0.84f,
                    )
                    drawJasmineBlossom(
                        center = Offset(w * 0.72f, h * 0.24f),
                        radius = w * 0.058f,
                        rotationDegrees = 26f - effectiveSway * 0.4f,
                        alpha = 0.84f,
                    )
                }
            }
        }

        // 5. Black floral garden silhouette framing the bottom edge
        drawGardenSilhouettes(w, h)
    }
}

private fun DrawScope.drawLightRays(
    origin: Offset,
    width: Float,
    height: Float,
    intensity: Float,
) {
    val rayTargets = listOf(0.18f, 0.46f, 0.78f)
    rayTargets.forEachIndexed { idx, xFraction ->
        val spread = width * (0.14f + idx * 0.03f)
        val rayPath = Path().apply {
            moveTo(origin.x - 18f, origin.y)
            lineTo(origin.x + 18f, origin.y)
            lineTo(width * xFraction + spread, height * 0.85f)
            lineTo(width * xFraction - spread, height * 0.85f)
            close()
        }
        drawPath(
            path = rayPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    SoftBlueGlow.copy(alpha = intensity * 0.55f),
                    ElectricBlue.copy(alpha = intensity * 0.2f),
                    Color.Transparent,
                ),
                startY = 0f,
                endY = height * 0.85f,
            ),
        )
    }
}

private fun DrawScope.drawConnectionArcs(
    width: Float,
    height: Float,
    breathe: Float,
) {
    val arc1 = Path().apply {
        moveTo(width * 0.14f, height * 0.22f)
        cubicTo(
            width * 0.36f,
            height * 0.10f,
            width * 0.64f,
            height * 0.34f,
            width * 0.86f,
            height * 0.24f,
        )
    }
    drawPath(
        path = arc1,
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                SoftBlueGlow.copy(alpha = 0.28f + breathe * 0.14f),
                ChampagneSilver.copy(alpha = 0.32f),
                Color.Transparent,
            ),
        ),
        style = Stroke(width = 2f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawLightTrails(
    width: Float,
    height: Float,
    breathe: Float,
) {
    val trail1 = Path().apply {
        moveTo(-width * 0.05f, height * 0.30f)
        cubicTo(
            width * 0.32f,
            height * 0.16f,
            width * 0.64f,
            height * 0.32f,
            width * 1.05f,
            height * 0.14f,
        )
    }
    drawPath(
        path = trail1,
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                SubtleLavender.copy(alpha = 0.22f + breathe * 0.12f),
                SoftBlueGlow.copy(alpha = 0.34f),
                Color.Transparent,
            ),
        ),
        style = Stroke(width = 3f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawGardenSilhouettes(
    width: Float,
    height: Float,
) {
    val hill1 = Path().apply {
        moveTo(0f, height)
        lineTo(0f, height * 0.90f)
        cubicTo(
            width * 0.24f,
            height * 0.84f,
            width * 0.42f,
            height * 0.94f,
            width * 0.66f,
            height * 0.88f,
        )
        cubicTo(
            width * 0.82f,
            height * 0.84f,
            width * 0.92f,
            height * 0.89f,
            width,
            height * 0.86f,
        )
        lineTo(width, height)
        close()
    }
    drawPath(
        path = hill1,
        brush = Brush.verticalGradient(
            colors = listOf(
                MidnightBlack.copy(alpha = 0.88f),
                AbsoluteBlack,
            ),
            startY = height * 0.84f,
            endY = height,
        ),
    )
}
