package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ChampagneSilver
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassMidnightSurface
import com.example.ui.theme.GlassNavySurface
import com.example.ui.theme.JasmineWhite
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SoftBlueGlow

@Composable
fun LiquidGlassPanel(
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(26.dp)
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            PearlWhite.copy(alpha = if (emphasized) 0.42f else 0.30f),
            SoftBlueGlow.copy(alpha = if (emphasized) 0.36f else 0.22f),
            ChampagneSilver.copy(alpha = 0.14f),
            SoftBlueGlow.copy(alpha = 0.26f),
        ),
    )
    val fillBrush = Brush.verticalGradient(
        colors = listOf(
            GlassNavySurface.copy(alpha = if (emphasized) 0.80f else 0.72f),
            GlassMidnightSurface.copy(alpha = if (emphasized) 0.86f else 0.80f),
        ),
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = if (emphasized) 28.dp else 18.dp,
                shape = shape,
                ambientColor = ElectricBlue.copy(alpha = 0.45f),
                spotColor = SoftBlueGlow.copy(alpha = 0.35f),
            )
            .clip(shape)
            .background(brush = fillBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape),
    ) {
        // Subtle top internal liquid highlight
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            PearlWhite.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 26.dp),
            content = content,
        )
    }
}

@Composable
fun LiquidGlassButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    prominent: Boolean = true,
    hapticsEnabled: Boolean = true,
    icon: ImageVector? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(),
        label = "button_scale",
    )
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(18.dp)

    val containerBrush = if (prominent) {
        Brush.horizontalGradient(
            colors = listOf(
                RoyalBlue.copy(alpha = 0.88f),
                ElectricBlue.copy(alpha = 0.62f),
                RoyalBlue.copy(alpha = 0.88f),
            ),
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(
                DeepNavy.copy(alpha = 0.84f),
                MidnightBlack.copy(alpha = 0.86f),
            ),
        )
    }

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            PearlWhite.copy(alpha = if (prominent) 0.48f else 0.30f),
            SoftBlueGlow.copy(alpha = if (prominent) 0.50f else 0.25f),
            ChampagneSilver.copy(alpha = 0.22f),
        ),
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (prominent) 14.dp else 6.dp,
                shape = shape,
                ambientColor = SoftBlueGlow.copy(alpha = 0.4f),
                spotColor = ElectricBlue.copy(alpha = 0.4f),
            )
            .clip(shape)
            .background(brush = containerBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = SoftBlueGlow.copy(alpha = 0.35f)),
                onClick = {
                    if (hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onClick()
                },
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = JasmineWhite,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = JasmineWhite,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun TopExperienceBar(
    currentSceneNumber: Int,
    totalJourneyScenes: Int,
    isSoundEnabled: Boolean,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val soundDescription = stringResource(
        if (isSoundEnabled) R.string.cd_sound_on else R.string.cd_sound_off,
    )

    val progressDescription = stringResource(
        R.string.progress_chapter_format,
        currentSceneNumber,
        totalJourneyScenes,
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // Subtle progress indicator for Scenes 1-9 (settled gently on Scene 10)
        if (currentSceneNumber <= totalJourneyScenes) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MidnightBlack.copy(alpha = 0.55f))
                    .border(1.dp, ChampagneSilver.copy(alpha = 0.16f), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .semantics {
                        contentDescription = progressDescription
                    },
            ) {
                for (step in 1..totalJourneyScenes) {
                    val active = step == currentSceneNumber
                    val passed = step < currentSceneNumber
                    val dotColor by animateColorAsState(
                        targetValue = when {
                            active -> JasmineWhite
                            passed -> SoftBlueGlow.copy(alpha = 0.72f)
                            else -> ChampagneSilver.copy(alpha = 0.25f)
                        },
                        label = "progress_dot_$step",
                    )
                    Box(
                        modifier = Modifier
                            .height(4.dp)
                            .width(if (active) 18.dp else 6.dp)
                            .clip(CircleShape)
                            .background(dotColor),
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.width(8.dp))
        }

        // Discreet 48dp+ touch-target Sound Toggle
        Surface(
            color = MidnightBlack.copy(alpha = 0.6f),
            shape = CircleShape,
            border = BorderStroke(
                width = 1.dp,
                color = if (isSoundEnabled) SoftBlueGlow.copy(alpha = 0.45f) else ChampagneSilver.copy(alpha = 0.20f),
            ),
        ) {
            IconButton(
                onClick = onToggleSound,
            ) {
                Icon(
                    imageVector = if (isSoundEnabled) {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    },
                    contentDescription = soundDescription,
                    tint = if (isSoundEnabled) SoftBlueGlow else ChampagneSilver.copy(alpha = 0.75f),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
