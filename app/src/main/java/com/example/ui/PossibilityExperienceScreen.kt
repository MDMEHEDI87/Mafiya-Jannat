package com.example.ui

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.ProposalChoice
import com.example.model.StoryCatalog
import com.example.ui.components.AtmosphericOverlayEngine
import com.example.ui.components.CinematicBackground
import com.example.ui.components.TopExperienceBar
import com.example.ui.scenes.SceneContentRouter
import com.example.ui.theme.AbsoluteBlack
import com.example.viewmodel.ExperienceViewModel

@Composable
fun PossibilityExperienceScreen(
    viewModel: ExperienceViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalHapticFeedback.current

    var isLifecycleActive by remember { mutableStateOf(true) }

    val reducedMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        }.getOrDefault(false)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    isLifecycleActive = true
                    viewModel.onAppResumed()
                }
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    isLifecycleActive = false
                    viewModel.onAppPaused()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    BackHandler(
        enabled = uiState.currentSceneNumber in 2..9 && uiState.selectedChoice == ProposalChoice.NONE,
    ) {
        viewModel.goBackOneScene()
    }

    val currentScene = remember(uiState.currentSceneNumber) {
        StoryCatalog.scenes.firstOrNull { it.sceneNumber == uiState.currentSceneNumber }
            ?: StoryCatalog.scenes.first()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AbsoluteBlack)
            // Non-blocking screen tap ripple + petal burst + subtle haptics
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                        if (event.type == PointerEventType.Press) {
                            val change = event.changes.firstOrNull()
                            if (change != null) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.spawnTouchBurst(change.position.x, change.position.y)
                            }
                        }
                    }
                }
            },
        contentAlignment = Alignment.TopCenter,
    ) {
        // Mobile-first portrait canvas (360dp-430dp framed cleanly on any screen)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 430.dp),
        ) {
            // Layer 1 & 2: Scene-specific midnight backdrop, light rays, silhouettes, and jasmine vines
            CinematicBackground(
                composition = currentScene.composition,
                selectedChoice = uiState.selectedChoice,
                isAnimationActive = isLifecycleActive,
                reducedMotion = reducedMotion,
            )

            // Layer 3 & 5: 3-layer falling jasmine petals, silver-blue particles, and touch bursts
            AtmosphericOverlayEngine(
                composition = currentScene.composition,
                selectedChoice = uiState.selectedChoice,
                isAnimationActive = isLifecycleActive,
                reducedMotion = reducedMotion,
                touchBursts = uiState.touchBursts,
                onPruneBursts = viewModel::pruneExpiredBursts,
            )

            // Layer 4: Safe-area UI overlay (Top Bar + Active Scene Content)
            if (!uiState.isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                ) {
                    TopExperienceBar(
                        currentSceneNumber = uiState.currentSceneNumber,
                        totalJourneyScenes = 9,
                        isSoundEnabled = uiState.isSoundEnabled,
                        onToggleSound = viewModel::toggleSound,
                    )

                    val scrollState = rememberScrollState()
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(scrollState)
                            .padding(horizontal = 20.dp),
                    ) {
                        AnimatedContent(
                            targetState = Pair(uiState.currentSceneNumber, uiState.selectedChoice),
                            transitionSpec = {
                                val dur = if (reducedMotion) 120 else 720
                                fadeIn(
                                    animationSpec = tween(
                                        durationMillis = dur,
                                        easing = FastOutSlowInEasing,
                                    ),
                                ) togetherWith fadeOut(
                                    animationSpec = tween(
                                        durationMillis = dur / 2,
                                        easing = FastOutSlowInEasing,
                                    ),
                                )
                            },
                            label = "scene_transition",
                        ) { (sceneNumber, choice) ->
                            val sceneModel = StoryCatalog.scenes.firstOrNull {
                                it.sceneNumber == sceneNumber
                            } ?: StoryCatalog.scenes.first()

                            Column(modifier = Modifier.fillMaxWidth()) {
                                SceneContentRouter(
                                    scene = sceneModel,
                                    selectedChoice = choice,
                                    hapticsEnabled = true,
                                    reducedMotion = reducedMotion,
                                    onAdvance = viewModel::advanceToNextScene,
                                    onSelectChoice = viewModel::selectProposalChoice,
                                    onShareReply = { chosen ->
                                        launchShareReply(context, chosen)
                                    },
                                )
                                Spacer(modifier = Modifier.height(28.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun launchShareReply(context: Context, choice: ProposalChoice) {
    val messageRes = when (choice) {
        ProposalChoice.YES -> R.string.ending_yes_share
        ProposalChoice.NO -> R.string.ending_no_share
        ProposalChoice.MORE_TIME, ProposalChoice.NONE -> R.string.ending_time_share
    }
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, context.getString(messageRes))
    }
    val chooser = Intent.createChooser(
        sendIntent,
        context.getString(R.string.share_reply_chooser),
    )
    context.startActivity(chooser)
}
