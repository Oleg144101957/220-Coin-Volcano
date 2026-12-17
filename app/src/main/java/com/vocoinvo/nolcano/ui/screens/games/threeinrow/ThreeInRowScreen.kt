package com.vocoinvo.nolcano.ui.screens.games.threeinrow

import android.content.pm.ActivityInfo
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.vocoinvo.nolcano.MainActivity
import com.vocoinvo.nolcano.R
import com.vocoinvo.nolcano.ui.elements.Background
import com.vocoinvo.nolcano.ui.elements.DefaultButton
import com.vocoinvo.nolcano.ui.screens.campaign.BonusButton
import com.vocoinvo.nolcano.ui.screens.campaign.CampaignHost
import com.vocoinvo.nolcano.ui.screens.campaign.CampaignOutcomeEffect
import com.vocoinvo.nolcano.ui.screens.campaign.GameFrameEffect
import com.vocoinvo.nolcano.ui.screens.campaign.GameHud
import com.vocoinvo.nolcano.ui.screens.campaign.GameOutcome
import com.vocoinvo.nolcano.ui.screens.campaign.GameRunningEffect
import com.vocoinvo.nolcano.ui.screens.campaign.GameSession
import com.vocoinvo.nolcano.ui.screens.campaign.HudStat
import com.vocoinvo.nolcano.ui.theme.DefFont
import com.vocoinvo.nolcano.ui.theme.Light
import com.vocoinvo.nolcano.ui.theme.TextGradient
import com.vocoinvo.nolcano.util.lockOrientation

@Composable
fun ThreeInRowScreen(
    navController: NavController,
    paddingValues: PaddingValues,
    viewModel: ThreeInRowViewModel = hiltViewModel(),
) {
    CampaignHost(ThreeInRowLevels.campaign, { navController.popBackStack() }) { session ->
        ThreeInRowContent(paddingValues, viewModel, session)
    }
}

@Composable
private fun ThreeInRowContent(
    paddingValues: PaddingValues,
    viewModel: ThreeInRowViewModel,
    session: GameSession,
) {
    val status by viewModel.status.collectAsState()
    LaunchedEffect(session.attempt.id) { viewModel.start(session.attempt.id, session.level) }
    GameRunningEffect(session.running, viewModel::setRunning)
    GameFrameEffect(session.running) { viewModel.tick(it) }
    val board by viewModel.board.collectAsState()
    val selected by viewModel.selected.collectAsState()
    val matched by viewModel.matched.collectAsState()
    val busy by viewModel.busy.collectAsState()
    val invalidTick by viewModel.invalidMoveTick.collectAsState()

    val score by viewModel.score.collectAsState()
    val timeLeft by viewModel.timeLeft.collectAsState()
    val gameOver by viewModel.gameOver.collectAsState()

    CampaignOutcomeEffect(
        session,
        status.attemptId,
        gameOver?.let {
            GameOutcome(it, score, !status.assisted && status.moves >= 5, status.moves >= 8)
        },
    )
    if (status.attemptId != session.attempt.id) return
    val context = LocalContext.current
    val activity = context as? MainActivity
    activity?.lockOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)

    val animatedScore by
    animateIntAsState(
        targetValue = score,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "score",
    )

    val shakeAnim by
    animateFloatAsState(
        targetValue = invalidTick.toFloat(),
        animationSpec =
            keyframes {
                durationMillis = 280
                0f at 0
                1f at 1
                1f at 280
            },
        label = "shakeTrigger",
    )
    val shakeX = remember(shakeAnim, invalidTick) { if (invalidTick == 0) 0f else 1f }
    val shakeOffset by
    animateFloatAsState(
        targetValue = shakeX,
        animationSpec =
            keyframes {
                durationMillis = 280
                0f at 0
                10f at 40
                (-10f) at 80
                8f at 120
                (-8f) at 160
                4f at 210
                0f at 280
            },
        label = "shakeX",
    )

    val infinite = rememberInfiniteTransition(label = "infinite")
    val pulse by
    infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec =
            infiniteRepeatable(animation = tween(900, easing = FastOutSlowInEasing)),
        label = "pulse",
    )

    val moveAnimSpec = tween<IntOffset>(durationMillis = 420, easing = FastOutSlowInEasing)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center,
    ) {
        Background()

        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            GameHud(
                stats = {
                    HudStat("Collected", "${status.collected}")
                    HudStat("Ice", "${board?.cells?.flatten()?.count { (it?.ice ?: 0) > 0 } ?: 0}")
                }
            ) {
                BonusButton(session, "hammer", "Hammer", !busy && selected != null) {
                    viewModel.bonus("hammer")
                }
                BonusButton(session, "shuffle", "Shuffle", !busy) { viewModel.bonus("shuffle") }
                BonusButton(session, "moves", "+5 moves", !busy) { viewModel.bonus("moves") }
            }
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatChip(Modifier.weight(1f), label = "MOVES", value = timeLeft.toString())
                    Spacer(Modifier.width(8.dp))
                    StatChip(Modifier.weight(1f), label = "SCORE", value = animatedScore.toString())
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier =
                        Modifier
                            .graphicsLayer { translationX = shakeOffset }
                            .background(Light.copy(0.55f), RoundedCornerShape(18.dp))
                            .border(
                                1.dp,
                                Color.White.copy(alpha = 0.10f),
                                RoundedCornerShape(18.dp),
                            )
                            .padding(6.dp),
                ) {
                    board?.let { b ->
                        val flatList = b.cells.flatten()

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(b.columns),
                            userScrollEnabled = false,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(b.columns.toFloat() / b.rows),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            itemsIndexed(
                                items = flatList,
                                key = { index, gem -> gem?.id ?: (-1_000_000L - index.toLong()) },
                            ) { index, gem ->
                                val row = index / b.columns
                                val col = index % b.columns
                                val pos = row to col
                                val type = gem?.type

                                val isSelected = selected == pos
                                val isMatched = pos in matched

                                val cellScale by
                                animateFloatAsState(
                                    targetValue =
                                        when {
                                            isMatched -> 1.18f
                                            isSelected -> pulse
                                            else -> 1f
                                        },
                                    animationSpec = spring(),
                                    label = "cellScale",
                                )

                                val cellAlpha by
                                animateFloatAsState(
                                    targetValue = if (isMatched) 0.92f else 1f,
                                    animationSpec = tween(180),
                                    label = "cellAlpha",
                                )

                                Box(
                                    modifier =
                                        Modifier
                                            .testTag("match_${row}_$col")
                                            .aspectRatio(1f)
                                            .padding(2.dp)
                                            .clickable(
                                                enabled = type != null && !busy && session.running
                                            ) {
                                                viewModel.onCellClick(row, col)
                                            }
                                            .graphicsLayer {
                                                scaleX = cellScale
                                                scaleY = cellScale
                                            }
                                            .alpha(cellAlpha)
                                            .animateItem(
                                                fadeInSpec = null,
                                                fadeOutSpec = null,
                                                placementSpec = moveAnimSpec,
                                            ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (isSelected || isMatched) {
                                        Box(
                                            Modifier
                                                .matchParentSize()
                                                .border(
                                                    width = if (isMatched) 2.dp else 1.dp,
                                                    color =
                                                        if (isMatched)
                                                            Color(0xFFFFD36A).copy(alpha = 0.75f)
                                                        else Color.White.copy(alpha = 0.55f),
                                                    shape = RoundedCornerShape(10.dp),
                                                )
                                        )
                                    }

                                    AnimatedContent(
                                        targetState = type,
                                        transitionSpec = {
                                            (fadeIn(animationSpec = tween(220)) +
                                                    scaleIn(
                                                        initialScale = 0.75f,
                                                        animationSpec =
                                                            tween(
                                                                240,
                                                                easing = FastOutSlowInEasing
                                                            ),
                                                    )) togetherWith
                                                    (fadeOut(animationSpec = tween(160)) +
                                                            scaleOut(
                                                                targetScale = 0.85f,
                                                                animationSpec = tween(180),
                                                            ))
                                        },
                                        label = "gemContent",
                                    ) { animType ->
                                        if (animType != null) {
                                            Image(
                                                painter = painterResource(id = animType.imageRes),
                                                contentDescription = null,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.FillBounds,
                                            )
                                        }
                                    }
                                    if (gem?.ice == 1) Text("❄", Modifier.align(Alignment.TopEnd))
                                    if ((gem?.power ?: 0) > 0)
                                        Text(
                                            if (gem?.power == 1) "↔" else "✦",
                                            Modifier.align(Alignment.BottomEnd),
                                            color = Color.White,
                                        )
                                }
                            }
                        }
                    }
                }

                DefaultButton(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .offset(y = (-32).dp),
                    text = "Clear selection",
                ) {
                    viewModel.clearSelection()
                }
            }
        }
    }
}

@Composable
private fun StatChip(modifier: Modifier, label: String, value: String) {
    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        Image(
            painterResource(R.drawable.cv_btn),
            R.drawable.cv_btn.toString(),
            Modifier.fillMaxWidth(),
            contentScale = ContentScale.FillWidth,
        )
        Text(
            text = "$label: $value",
            fontFamily = DefFont,
            fontSize = 22.sp,
            style = TextStyle(brush = TextGradient),
            textAlign = TextAlign.Center,
        )
    }
}
