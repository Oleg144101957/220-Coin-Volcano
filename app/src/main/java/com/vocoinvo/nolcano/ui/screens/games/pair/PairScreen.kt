package com.vocoinvo.nolcano.ui.screens.games.pair

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.vocoinvo.nolcano.R
import com.vocoinvo.nolcano.ui.elements.Background
import com.vocoinvo.nolcano.ui.screens.campaign.BonusButton
import com.vocoinvo.nolcano.ui.screens.campaign.CampaignHost
import com.vocoinvo.nolcano.ui.screens.campaign.CampaignOutcomeEffect
import com.vocoinvo.nolcano.ui.screens.campaign.GameFrameEffect
import com.vocoinvo.nolcano.ui.screens.campaign.GameHud
import com.vocoinvo.nolcano.ui.screens.campaign.GameOutcome
import com.vocoinvo.nolcano.ui.screens.campaign.HudStat
import com.vocoinvo.nolcano.ui.screens.campaign.ResultScreen
import com.vocoinvo.nolcano.ui.theme.DefFont
import com.vocoinvo.nolcano.ui.theme.TextGradient
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun PairRoute(
    navController: NavController,
    paddingValues: PaddingValues,
    viewModel: PairViewModel = hiltViewModel(),
) {
    CampaignHost(PairConfig.campaign, { navController.popBackStack() }) { session ->
        val state by viewModel.uiState.collectAsState()
        LaunchedEffect(session.attempt.id) { viewModel.start(session.attempt.id, session.level) }
        GameFrameEffect(session.running) { viewModel.tick(it) }
        val outcome =
            if (state.gameState != GameState.Playing)
                GameOutcome(
                    state.gameState == GameState.Won,
                    state.timeLeft * 10 + state.cards.count { it.matched } * 100,
                    state.mistakes == 0,
                    !viewModel.assisted &&
                            state.mistakes <= PairConfig.levels[session.level - 1].pairs / 2,
                )
            else null
        CampaignOutcomeEffect(session, state.attemptId, outcome)
        if (state.attemptId == session.attempt.id)
            Column(
                Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
            ) {
                GameHud(
                    insets = false,
                    stats = {
                        HudStat(
                            "Pairs",
                            "${state.cards.count { it.matched } / 2}/${state.cards.size / 2}",
                        )
                        HudStat("Time", "${state.timeLeft}s")
                        HudStat("Mistakes", "${state.mistakes}")
                    },
                ) {
                    BonusButton(session, "pair", "Pair", !state.isChecking && !state.preview) {
                        viewModel.bonus("pair")
                    }
                    BonusButton(session, "peek", "Preview", !state.isChecking && !state.preview) {
                        viewModel.bonus("peek")
                    }
                    BonusButton(session, "time", "+15 s", !state.isChecking) {
                        viewModel.bonus("time")
                    }
                }
                Box(Modifier.weight(1f)) {
                    PairScreen(
                        navController,
                        paddingValues,
                        state.copy(gameState = GameState.Playing),
                        { if (session.running) viewModel.onCardClick(it) },
                        {},
                    )
                }
            }
    }
}

@Composable
fun PairScreen(
    navController: NavController,
    paddingValues: PaddingValues,
    state: PairUiState,
    onCardClick: (Int) -> Unit,
    onNewGame: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        Background()

        when (state.gameState) {
            GameState.Playing -> {
                BoxWithConstraints(
                    Modifier
                        .fillMaxSize()
                        .padding(4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val width = maxWidth

                    Column(
                        Modifier.verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {

                        // Timer with animated changes
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(R.drawable.cv_btn),
                                contentDescription = R.drawable.cv_btn.toString(),
                                Modifier.fillMaxWidth(0.6f),
                                contentScale = ContentScale.FillWidth,
                            )
                            AnimatedContent(
                                targetState = state.timeLeft,
                                transitionSpec = {
                                    fadeIn(tween(140)) togetherWith fadeOut(tween(140))
                                },
                                label = "timerAnim",
                            ) { t ->
                                Text(
                                    text = "$t sec",
                                    fontSize = 32.sp,
                                    fontFamily = DefFont,
                                    style = TextStyle(TextGradient),
                                )
                            }
                        }

                        Spacer(Modifier.height(28.dp))

                        if (state.cards.isNotEmpty()) {
                            val gap: Dp = 8.dp

                            // Size cards to fit four across, including spacing
                            val cardSize = (width - gap * (state.columns - 1)) / state.columns

                            // Total grid width for exactly four cards
                            val gridWidth = cardSize * state.columns + gap * (state.columns - 1)

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Column(
                                    modifier =
                                        Modifier.width(
                                            gridWidth
                                        ) // The grid has a fixed width and is centered
                                ) {
                                    for (row in
                                    0 until
                                            (state.cards.size + state.columns - 1) /
                                            state.columns) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(gap),
                                        ) {
                                            for (col in 0 until state.columns) {
                                                val index = row * state.columns + col
                                                if (index >= state.cards.size) continue
                                                val model = state.cards[index]
                                                val isRevealed =
                                                    state.preview ||
                                                            model.matched ||
                                                            state.selected.contains(index)

                                                PremiumCardItem(
                                                    cardImg = model.imgRes,
                                                    isRevealed = isRevealed,
                                                    modifier = Modifier.size(cardSize),
                                                    shakeToken =
                                                        if (state.lastMismatch.contains(index))
                                                            state.mismatchToken
                                                        else 0,
                                                    matchToken =
                                                        if (state.lastMatch.contains(index))
                                                            state.matchToken
                                                        else 0,
                                                    onClick = { onCardClick(index) },
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(gap))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            GameState.Won -> {
                ResultScreen(
                    true,
                    "YOU DID IT IN ${60 - state.timeLeft} SEC",
                    onClickNewGame = onNewGame,
                    onClickMainMenu = { navController.popBackStack() },
                )
            }

            GameState.Lost -> {
                ResultScreen(
                    false,
                    "TIME IS UP!",
                    onClickNewGame = onNewGame,
                    onClickMainMenu = { navController.popBackStack() },
                )
            }
        }
    }
}

@Composable
private fun PremiumCardItem(
    cardImg: Int,
    isRevealed: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    flipDurationMs: Int = 520,
    shakeToken: Int = 0,
    matchToken: Int = 0,
) {
    val density = LocalDensity.current
    val cameraDistance = with(density) { 42 * 1.dp.toPx() }

    // “Premium” flip easing
    val premiumEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

    val transition = updateTransition(targetState = isRevealed, label = "premiumFlip")

    val backRot by
    transition.animateFloat(
        transitionSpec = {
            if (!initialState && targetState) {
                tween(durationMillis = flipDurationMs / 2, easing = premiumEasing)
            } else {
                tween(
                    durationMillis = flipDurationMs / 2,
                    delayMillis = flipDurationMs / 2,
                    easing = premiumEasing,
                )
            }
        },
        label = "backRot",
    ) { revealed ->
        if (revealed) 90f else 0f
    }

    val frontRot by
    transition.animateFloat(
        transitionSpec = {
            if (!initialState && targetState) {
                tween(
                    durationMillis = flipDurationMs / 2,
                    delayMillis = flipDurationMs / 2,
                    easing = premiumEasing,
                )
            } else {
                tween(durationMillis = flipDurationMs / 2, easing = premiumEasing)
            }
        },
        label = "frontRot",
    ) { revealed ->
        if (revealed) 0f else -90f
    }

    // Subtle spring scale for “weight”
    val flipScale by
    transition.animateFloat(
        transitionSpec = {
            spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.78f)
        },
        label = "flipScale",
    ) { revealed ->
        if (revealed) 1.04f else 1.00f
    }

    // Match pulse
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(matchToken) {
        if (matchToken > 0) {
            pulse.snapTo(1f)
            pulse.animateTo(1.10f, tween(110, easing = FastOutSlowInEasing))
            pulse.animateTo(1.0f, tween(220, easing = FastOutSlowInEasing))
        }
    }

    // Mismatch shake
    val shake = remember { Animatable(0f) }
    LaunchedEffect(shakeToken) {
        if (shakeToken > 0) {
            shake.snapTo(0f)
            val duration = 260
            val steps = 18
            repeat(steps) { i ->
                val t = i / (steps - 1f)
                val amp = (1f - t) * 10f
                val v = sin(t * 5f * Math.PI.toFloat() * 2f) * amp
                shake.snapTo(v)
                delay((duration / steps).toLong().milliseconds)
            }
            shake.animateTo(0f, tween(80, easing = FastOutSlowInEasing))
        }
    }

    val isAnimating = transition.currentState != transition.targetState

    Box(
        modifier =
            modifier
                .graphicsLayer {
                    translationX = shake.value
                    scaleX = flipScale * pulse.value
                    scaleY = flipScale * pulse.value
                }
                .clickable(enabled = !isRevealed && !isAnimating) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        // BACK
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        this.cameraDistance = cameraDistance
                        rotationY = backRot
                        alpha = if (backRot < 90f) 1f else 0f
                        shadowElevation = (18f * density.density)
                    }
        ) {
            Image(
                painter = painterResource(R.drawable.cv_card_back),
                contentDescription = "card back",
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.FillBounds,
            )
        }

        // FRONT
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        this.cameraDistance = cameraDistance
                        rotationY = frontRot
                        alpha = if (frontRot > -90f) 1f else 0f
                        shadowElevation = (20f * density.density)
                    }
                    .background(Color.Black.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(cardImg),
                contentDescription = cardImg.toString(),
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.FillBounds,
            )
        }
    }
}
