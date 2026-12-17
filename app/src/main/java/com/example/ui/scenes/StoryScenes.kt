package com.example.ui.scenes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ProposalChoice
import com.example.model.SceneComposition
import com.example.model.StoryScene
import com.example.ui.components.LiquidGlassButton
import com.example.ui.components.LiquidGlassPanel
import com.example.ui.theme.ChampagneSilver
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.JasmineWhite
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.SoftBlueGlow
import com.example.ui.theme.SubtleLavender
import kotlinx.coroutines.delay

@Composable
fun SceneContentRouter(
    scene: StoryScene,
    selectedChoice: ProposalChoice,
    hapticsEnabled: Boolean,
    reducedMotion: Boolean,
    onAdvance: () -> Unit,
    onSelectChoice: (ProposalChoice) -> Unit,
    onShareReply: (ProposalChoice) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (scene.sceneNumber) {
        1 -> OpeningSceneContent(
            scene = scene,
            hapticsEnabled = hapticsEnabled,
            reducedMotion = reducedMotion,
            onBegin = onAdvance,
            modifier = modifier,
        )
        9 -> ProposalSceneContent(
            scene = scene,
            hapticsEnabled = hapticsEnabled,
            reducedMotion = reducedMotion,
            onSelectChoice = onSelectChoice,
            modifier = modifier,
        )
        10 -> EndingSceneContent(
            selectedChoice = selectedChoice,
            hapticsEnabled = hapticsEnabled,
            reducedMotion = reducedMotion,
            onShareReply = { onShareReply(selectedChoice) },
            modifier = modifier,
        )
        else -> ChapterSceneContent(
            scene = scene,
            hapticsEnabled = hapticsEnabled,
            reducedMotion = reducedMotion,
            onContinue = onAdvance,
            modifier = modifier,
        )
    }
}

@Composable
private fun OpeningSceneContent(
    scene: StoryScene,
    hapticsEnabled: Boolean,
    reducedMotion: Boolean,
    onBegin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showTitle by remember(scene.sceneNumber) { mutableStateOf(reducedMotion) }
    var showReveal by remember(scene.sceneNumber) { mutableStateOf(reducedMotion) }
    var showAction by remember(scene.sceneNumber) { mutableStateOf(reducedMotion) }

    LaunchedEffect(scene.sceneNumber, reducedMotion) {
        if (reducedMotion) return@LaunchedEffect
        delay(180)
        showTitle = true
        delay(380)
        showReveal = true
        delay(360)
        showAction = true
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Reserve serene upper canvas space for the center unfurling jasmine blossom
        Spacer(modifier = Modifier.height(156.dp))

        StaggeredReveal(visible = showTitle, reducedMotion = reducedMotion) {
            LiquidGlassPanel(emphasized = true) {
                Text(
                    text = stringResource(scene.headlineRes),
                    style = MaterialTheme.typography.displayMedium,
                    color = JasmineWhite,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(scene.bodyResList.first()),
                    style = MaterialTheme.typography.bodyLarge,
                    color = PearlWhite.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                StaggeredReveal(visible = showReveal, reducedMotion = reducedMotion) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Spacer(modifier = Modifier.height(22.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = SoftBlueGlow.copy(alpha = 0.25f),
                            )
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = SoftBlueGlow.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .padding(horizontal = 12.dp)
                                    .size(16.dp),
                            )
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = SoftBlueGlow.copy(alpha = 0.25f),
                            )
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        scene.revealNameRes?.let { nameRes ->
                            Text(
                                text = stringResource(nameRes),
                                style = MaterialTheme.typography.displayLarge.copy(fontSize = 34.sp),
                                color = JasmineWhite,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        scene.revealSubtitleRes?.let { subtitleRes ->
                            Text(
                                text = stringResource(subtitleRes).uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampagneSilver.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        StaggeredReveal(visible = showAction, reducedMotion = reducedMotion) {
            scene.primaryButtonRes?.let { btnRes ->
                LiquidGlassButton(
                    label = stringResource(btnRes),
                    onClick = onBegin,
                    prominent = true,
                    hapticsEnabled = hapticsEnabled,
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    modifier = Modifier.testTag("scene1_begin_button"),
                )
            }
        }
    }
}

@Composable
private fun ChapterSceneContent(
    scene: StoryScene,
    hapticsEnabled: Boolean,
    reducedMotion: Boolean,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPanel by remember(scene.sceneNumber) { mutableStateOf(reducedMotion) }
    var showBody by remember(scene.sceneNumber) { mutableStateOf(reducedMotion) }
    var showButton by remember(scene.sceneNumber) { mutableStateOf(reducedMotion) }

    LaunchedEffect(scene.sceneNumber, reducedMotion) {
        if (reducedMotion) return@LaunchedEffect
        delay(120)
        showPanel = true
        delay(260)
        showBody = true
        delay(280)
        showButton = true
    }

    val topSpacerHeight = when (scene.composition) {
        SceneComposition.SPOTLIGHT_BLOOM -> 168.dp
        SceneComposition.GARDEN_VINES, SceneComposition.FLORAL_ARCH -> 150.dp
        SceneComposition.CONNECTION -> 124.dp
        else -> 136.dp
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(topSpacerHeight))

        // Scene 2 subtle floating message-inspired translucent wisps
        if (scene.composition == SceneComposition.CONNECTION) {
            StaggeredReveal(visible = showPanel, reducedMotion = reducedMotion) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                ) {
                    MessageWispChip(widthFraction = 0.34f)
                    MessageWispChip(widthFraction = 0.46f)
                }
            }
        }

        StaggeredReveal(visible = showPanel, reducedMotion = reducedMotion) {
            LiquidGlassPanel {
                scene.eyebrowRes?.let { eyebrow ->
                    Text(
                        text = stringResource(eyebrow).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftBlueGlow.copy(alpha = 0.90f),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Text(
                    text = stringResource(scene.headlineRes),
                    style = MaterialTheme.typography.headlineLarge,
                    color = JasmineWhite,
                )

                Spacer(modifier = Modifier.height(18.dp))

                StaggeredReveal(visible = showBody, reducedMotion = reducedMotion) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        scene.bodyResList.forEachIndexed { index, bodyRes ->
                            val isClosingLine = index == scene.bodyResList.lastIndex
                            Text(
                                text = stringResource(bodyRes),
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (isClosingLine) {
                                    JasmineWhite.copy(alpha = 0.96f)
                                } else {
                                    PearlWhite.copy(alpha = 0.84f)
                                },
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        StaggeredReveal(visible = showButton, reducedMotion = reducedMotion) {
            scene.primaryButtonRes?.let { btnRes ->
                LiquidGlassButton(
                    label = stringResource(btnRes),
                    onClick = onContinue,
                    prominent = true,
                    hapticsEnabled = hapticsEnabled,
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    modifier = Modifier.testTag("scene${scene.sceneNumber}_next_button"),
                )
            }
        }
    }
}

@Composable
private fun ProposalSceneContent(
    scene: StoryScene,
    hapticsEnabled: Boolean,
    reducedMotion: Boolean,
    onSelectChoice: (ProposalChoice) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPrelude by remember(scene.sceneNumber) { mutableStateOf(reducedMotion) }
    var showQuestion by remember(scene.sceneNumber) { mutableStateOf(reducedMotion) }
    var showChoices by remember(scene.sceneNumber) { mutableStateOf(reducedMotion) }

    LaunchedEffect(scene.sceneNumber, reducedMotion) {
        if (reducedMotion) return@LaunchedEffect
        delay(140)
        showPrelude = true
        delay(420)
        showQuestion = true
        delay(360)
        showChoices = true
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(96.dp))

        StaggeredReveal(visible = showPrelude, reducedMotion = reducedMotion) {
            LiquidGlassPanel(emphasized = true) {
                scene.eyebrowRes?.let { eyebrow ->
                    Text(
                        text = stringResource(eyebrow),
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp),
                        color = SoftBlueGlow,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Text(
                    text = stringResource(scene.headlineRes),
                    style = MaterialTheme.typography.displayMedium,
                    color = JasmineWhite,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    scene.bodyResList.forEach { bodyRes ->
                        Text(
                            text = stringResource(bodyRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = PearlWhite.copy(alpha = 0.88f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                StaggeredReveal(visible = showQuestion, reducedMotion = reducedMotion) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Spacer(modifier = Modifier.height(20.dp))
                        HorizontalDivider(
                            color = SoftBlueGlow.copy(alpha = 0.30f),
                            modifier = Modifier.padding(horizontal = 24.dp),
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = stringResource(R.string.scene9_question),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = JasmineWhite,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        StaggeredReveal(visible = showChoices, reducedMotion = reducedMotion) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                LiquidGlassButton(
                    label = stringResource(R.string.scene9_choice_yes),
                    onClick = { onSelectChoice(ProposalChoice.YES) },
                    prominent = true,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.testTag("choice_yes_button"),
                )
                LiquidGlassButton(
                    label = stringResource(R.string.scene9_choice_no),
                    onClick = { onSelectChoice(ProposalChoice.NO) },
                    prominent = false,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.testTag("choice_no_button"),
                )
                LiquidGlassButton(
                    label = stringResource(R.string.scene9_choice_time),
                    onClick = { onSelectChoice(ProposalChoice.MORE_TIME) },
                    prominent = false,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.testTag("choice_more_time_button"),
                )
            }
        }
    }
}

@Composable
private fun EndingSceneContent(
    selectedChoice: ProposalChoice,
    hapticsEnabled: Boolean,
    reducedMotion: Boolean,
    onShareReply: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val effectiveChoice = if (selectedChoice == ProposalChoice.NONE) {
        ProposalChoice.MORE_TIME
    } else {
        selectedChoice
    }

    var showCard by remember(effectiveChoice) { mutableStateOf(reducedMotion) }
    var showSignature by remember(effectiveChoice) { mutableStateOf(reducedMotion) }
    var showShare by remember(effectiveChoice) { mutableStateOf(reducedMotion) }

    LaunchedEffect(effectiveChoice, reducedMotion) {
        if (reducedMotion) return@LaunchedEffect
        delay(160)
        showCard = true
        delay(360)
        showSignature = true
        delay(280)
        showShare = true
    }

    val titleRes = when (effectiveChoice) {
        ProposalChoice.YES -> R.string.ending_yes_title
        ProposalChoice.NO -> R.string.ending_no_title
        ProposalChoice.MORE_TIME, ProposalChoice.NONE -> R.string.ending_time_title
    }
    val bodyResList = when (effectiveChoice) {
        ProposalChoice.YES -> listOf(
            R.string.ending_yes_body_1,
            R.string.ending_yes_body_2,
            R.string.ending_yes_body_3,
            R.string.ending_yes_body_4,
        )
        ProposalChoice.NO -> listOf(
            R.string.ending_no_body_1,
            R.string.ending_no_body_2,
            R.string.ending_no_body_3,
            R.string.ending_no_body_4,
        )
        ProposalChoice.MORE_TIME, ProposalChoice.NONE -> listOf(
            R.string.ending_time_body_1,
            R.string.ending_time_body_2,
            R.string.ending_time_body_3,
            R.string.ending_time_body_4,
        )
    }
    val signatureRes = when (effectiveChoice) {
        ProposalChoice.YES -> R.string.ending_yes_signature
        ProposalChoice.NO -> R.string.ending_no_signature
        ProposalChoice.MORE_TIME, ProposalChoice.NONE -> R.string.ending_time_signature
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(140.dp))

        StaggeredReveal(visible = showCard, reducedMotion = reducedMotion) {
            LiquidGlassPanel(emphasized = effectiveChoice == ProposalChoice.YES) {
                Text(
                    text = stringResource(titleRes),
                    style = MaterialTheme.typography.headlineLarge.copy(letterSpacing = 1.6.sp),
                    color = if (effectiveChoice == ProposalChoice.YES) JasmineWhite else PearlWhite,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(18.dp))

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    bodyResList.forEach { res ->
                        Text(
                            text = stringResource(res),
                            style = MaterialTheme.typography.bodyLarge,
                            color = PearlWhite.copy(alpha = 0.90f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                StaggeredReveal(visible = showSignature, reducedMotion = reducedMotion) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Spacer(modifier = Modifier.height(22.dp))
                        HorizontalDivider(
                            color = ChampagneSilver.copy(alpha = 0.22f),
                            modifier = Modifier.padding(horizontal = 40.dp),
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(signatureRes),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontStyle = FontStyle.Italic,
                            ),
                            color = ChampagneSilver,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        StaggeredReveal(visible = showShare, reducedMotion = reducedMotion) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                LiquidGlassButton(
                    label = stringResource(R.string.share_reply_button),
                    onClick = onShareReply,
                    prominent = effectiveChoice == ProposalChoice.YES,
                    hapticsEnabled = hapticsEnabled,
                    icon = Icons.Rounded.Share,
                    modifier = Modifier.testTag("share_reply_button"),
                )
                Text(
                    text = stringResource(R.string.saved_choice_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = SubtleLavender.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun MessageWispChip(widthFraction: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth(widthFraction)
            .height(26.dp)
            .clip(RoundedCornerShape(50))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        DeepNavy.copy(alpha = 0.65f),
                        SoftBlueGlow.copy(alpha = 0.14f),
                        Color.Transparent,
                    ),
                ),
            )
            .border(
                width = 0.8.dp,
                color = ChampagneSilver.copy(alpha = 0.18f),
                shape = RoundedCornerShape(50),
            ),
    )
}

@Composable
private fun StaggeredReveal(
    visible: Boolean,
    reducedMotion: Boolean,
    content: @Composable () -> Unit,
) {
    if (reducedMotion) {
        if (visible) {
            content()
        }
    } else {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)) +
                slideInVertically(
                    animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
                    initialOffsetY = { it / 10 },
                ),
        ) {
            content()
        }
    }
}
