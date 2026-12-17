package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.ChampagneSilver
import com.example.ui.theme.JasmineCenterPearl
import com.example.ui.theme.JasmineCenterWarm
import com.example.ui.theme.JasmineLeafDark
import com.example.ui.theme.JasmineLeafHighlight
import com.example.ui.theme.JasmineLeafMid
import com.example.ui.theme.JasmineWhite
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.SoftBlueGlow
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawJasmineLeaf(
    anchor: Offset,
    angleDegrees: Float,
    length: Float,
    width: Float,
    alpha: Float = 0.85f,
) {
    rotate(degrees = angleDegrees, pivot = anchor) {
        val path = Path().apply {
            moveTo(anchor.x, anchor.y)
            cubicTo(
                anchor.x + length * 0.28f,
                anchor.y - width,
                anchor.x + length * 0.72f,
                anchor.y - width * 0.78f,
                anchor.x + length,
                anchor.y,
            )
            cubicTo(
                anchor.x + length * 0.72f,
                anchor.y + width * 0.78f,
                anchor.x + length * 0.28f,
                anchor.y + width,
                anchor.x,
                anchor.y,
            )
            close()
        }
        drawPath(
            path = path,
            brush = Brush.linearGradient(
                colors = listOf(
                    JasmineLeafDark.copy(alpha = alpha),
                    JasmineLeafMid.copy(alpha = alpha),
                    JasmineLeafHighlight.copy(alpha = alpha * 0.85f),
                ),
                start = anchor,
                end = Offset(anchor.x + length, anchor.y),
            ),
        )
        drawLine(
            color = JasmineLeafHighlight.copy(alpha = alpha * 0.55f),
            start = anchor,
            end = Offset(anchor.x + length * 0.88f, anchor.y),
            strokeWidth = 1.2f,
            cap = StrokeCap.Round,
        )
    }
}

fun DrawScope.drawJasmineBlossom(
    center: Offset,
    radius: Float,
    rotationDegrees: Float = 0f,
    bloomProgress: Float = 1f,
    alpha: Float = 1f,
    glowStrength: Float = 0.45f,
    withLeaves: Boolean = true,
) {
    val clampedBloom = bloomProgress.coerceIn(0.05f, 1f)
    val effectiveRadius = radius * (0.35f + 0.65f * clampedBloom)

    // Soft blue-white moonlight aura behind flower
    if (glowStrength > 0f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    SoftBlueGlow.copy(alpha = 0.28f * glowStrength * alpha),
                    PearlWhite.copy(alpha = 0.12f * glowStrength * alpha),
                    Color.Transparent,
                ),
                center = center,
                radius = effectiveRadius * 1.9f,
            ),
            radius = effectiveRadius * 1.9f,
            center = center,
        )
    }

    if (withLeaves) {
        val leafAngles = listOf(-142f, -38f, 92f)
        leafAngles.forEachIndexed { idx, angle ->
            val rad = Math.toRadians((angle + rotationDegrees * 0.4f).toDouble())
            val start = Offset(
                x = center.x + (cos(rad) * effectiveRadius * 0.22f).toFloat(),
                y = center.y + (sin(rad) * effectiveRadius * 0.22f).toFloat(),
            )
            drawJasmineLeaf(
                anchor = start,
                angleDegrees = angle + rotationDegrees * 0.4f,
                length = effectiveRadius * (if (idx == 2) 0.95f else 1.12f),
                width = effectiveRadius * 0.34f,
                alpha = 0.72f * alpha * clampedBloom,
            )
        }
    }

    // Five slender white jasmine petals
    for (i in 0 until 5) {
        val petalAngle = rotationDegrees + i * 72f
        rotate(degrees = petalAngle, pivot = center) {
            val petalLength = effectiveRadius
            val petalWidth = effectiveRadius * (0.36f + 0.08f * clampedBloom)
            val path = Path().apply {
                moveTo(center.x, center.y)
                cubicTo(
                    center.x - petalWidth * 0.78f,
                    center.y - petalLength * 0.32f,
                    center.x - petalWidth * 0.68f,
                    center.y - petalLength * 0.78f,
                    center.x,
                    center.y - petalLength,
                )
                cubicTo(
                    center.x + petalWidth * 0.68f,
                    center.y - petalLength * 0.78f,
                    center.x + petalWidth * 0.78f,
                    center.y - petalLength * 0.32f,
                    center.x,
                    center.y,
                )
                close()
            }
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        JasmineWhite.copy(alpha = 0.98f * alpha),
                        PearlWhite.copy(alpha = 0.94f * alpha),
                        ChampagneSilver.copy(alpha = 0.65f * alpha),
                    ),
                    startY = center.y - petalLength,
                    endY = center.y,
                ),
            )
            drawPath(
                path = path,
                color = SoftBlueGlow.copy(alpha = 0.18f * alpha),
                style = Stroke(width = 1.1f),
            )
            // Delicate central vein
            drawLine(
                color = SoftBlueGlow.copy(alpha = 0.22f * alpha),
                start = Offset(center.x, center.y - petalLength * 0.18f),
                end = Offset(center.x, center.y - petalLength * 0.66f),
                strokeWidth = 1f,
                cap = StrokeCap.Round,
            )
        }
    }

    // Pearl-like luminous flower center
    val centerRadius = effectiveRadius * 0.19f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                JasmineWhite.copy(alpha = alpha),
                JasmineCenterWarm.copy(alpha = 0.9f * alpha),
                JasmineCenterPearl.copy(alpha = 0.85f * alpha),
                SoftBlueGlow.copy(alpha = 0.35f * alpha),
            ),
            center = Offset(center.x - centerRadius * 0.2f, center.y - centerRadius * 0.2f),
            radius = centerRadius * 1.4f,
        ),
        radius = centerRadius * 1.25f,
        center = center,
    )
    drawCircle(
        color = JasmineWhite.copy(alpha = 0.85f * alpha),
        radius = centerRadius * 0.36f,
        center = Offset(center.x - centerRadius * 0.26f, center.y - centerRadius * 0.26f),
    )
}

fun DrawScope.drawJasmineBud(
    center: Offset,
    size: Float,
    angleDegrees: Float,
    alpha: Float = 0.88f,
) {
    rotate(degrees = angleDegrees, pivot = center) {
        drawJasmineLeaf(
            anchor = center,
            angleDegrees = -28f,
            length = size * 0.85f,
            width = size * 0.22f,
            alpha = alpha * 0.75f,
        )
        val budPath = Path().apply {
            moveTo(center.x, center.y)
            cubicTo(
                center.x - size * 0.28f,
                center.y - size * 0.36f,
                center.x - size * 0.16f,
                center.y - size * 0.86f,
                center.x,
                center.y - size,
            )
            cubicTo(
                center.x + size * 0.16f,
                center.y - size * 0.86f,
                center.x + size * 0.28f,
                center.y - size * 0.36f,
                center.x,
                center.y,
            )
            close()
        }
        drawPath(
            path = budPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    JasmineWhite.copy(alpha = alpha),
                    PearlWhite.copy(alpha = alpha * 0.9f),
                    JasmineLeafMid.copy(alpha = alpha * 0.65f),
                ),
                startY = center.y - size,
                endY = center.y,
            ),
        )
    }
}

fun DrawScope.drawJasminePetalShape(
    center: Offset,
    length: Float,
    width: Float,
    rotationDegrees: Float,
    alpha: Float,
    glowTint: Boolean = false,
) {
    rotate(degrees = rotationDegrees, pivot = center) {
        val path = Path().apply {
            moveTo(center.x, center.y + length * 0.5f)
            cubicTo(
                center.x - width * 0.85f,
                center.y + length * 0.12f,
                center.x - width * 0.75f,
                center.y - length * 0.35f,
                center.x,
                center.y - length * 0.52f,
            )
            cubicTo(
                center.x + width * 0.75f,
                center.y - length * 0.35f,
                center.x + width * 0.85f,
                center.y + length * 0.12f,
                center.x,
                center.y + length * 0.5f,
            )
            close()
        }
        if (glowTint) {
            drawCircle(
                color = SoftBlueGlow.copy(alpha = alpha * 0.16f),
                radius = length * 0.72f,
                center = center,
            )
        }
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(
                    JasmineWhite.copy(alpha = alpha),
                    PearlWhite.copy(alpha = alpha * 0.9f),
                    ChampagneSilver.copy(alpha = alpha * 0.65f),
                ),
                startY = center.y - length * 0.5f,
                endY = center.y + length * 0.5f,
            ),
        )
    }
}

fun DrawScope.drawJasmineVine(
    start: Offset,
    control1: Offset,
    control2: Offset,
    end: Offset,
    blossomPositions: List<Float>,
    baseRadius: Float,
    swayOffset: Float,
    alpha: Float = 0.9f,
) {
    val vinePath = Path().apply {
        moveTo(start.x, start.y)
        cubicTo(
            control1.x + swayOffset * 0.5f,
            control1.y,
            control2.x + swayOffset,
            control2.y,
            end.x + swayOffset * 0.8f,
            end.y,
        )
    }
    drawPath(
        path = vinePath,
        color = JasmineLeafMid.copy(alpha = 0.75f * alpha),
        style = Stroke(width = 3.2f, cap = StrokeCap.Round),
    )

    blossomPositions.forEachIndexed { index, t ->
        val oneMinusT = 1f - t
        val pt = Offset(
            x = oneMinusT * oneMinusT * oneMinusT * start.x +
                3 * oneMinusT * oneMinusT * t * (control1.x + swayOffset * 0.5f) +
                3 * oneMinusT * t * t * (control2.x + swayOffset) +
                t * t * t * (end.x + swayOffset * 0.8f),
            y = oneMinusT * oneMinusT * oneMinusT * start.y +
                3 * oneMinusT * oneMinusT * t * control1.y +
                3 * oneMinusT * t * t * control2.y +
                t * t * t * end.y,
        )
        drawJasmineLeaf(
            anchor = pt,
            angleDegrees = if (index % 2 == 0) -35f else 145f,
            length = baseRadius * 1.15f,
            width = baseRadius * 0.34f,
            alpha = 0.78f * alpha,
        )
        if (index % 3 == 2) {
            drawJasmineBud(
                center = pt,
                size = baseRadius * 0.85f,
                angleDegrees = (index * 37f) - 25f,
                alpha = 0.88f * alpha,
            )
        } else {
            drawJasmineBlossom(
                center = pt,
                radius = baseRadius * (0.88f + (index % 2) * 0.22f),
                rotationDegrees = index * 29f + swayOffset * 0.4f,
                alpha = alpha,
                glowStrength = 0.4f,
                withLeaves = false,
            )
        }
    }
}
