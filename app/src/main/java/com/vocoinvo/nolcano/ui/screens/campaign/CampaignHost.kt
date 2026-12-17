package com.vocoinvo.nolcano.ui.screens.campaign

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.vocoinvo.nolcano.R
import com.vocoinvo.nolcano.ui.elements.Background
import com.vocoinvo.nolcano.ui.elements.DefaultImageButton
import com.vocoinvo.nolcano.ui.theme.Dark
import com.vocoinvo.nolcano.ui.theme.WindowGold
import com.vocoinvo.nolcano.ui.theme.WindowInk

internal val LocalCampaignNamespace = staticCompositionLocalOf { "" }

class GameSession(
    val attempt: Attempt,
    val progress: GameProgress,
    val running: Boolean,
    val busy: Boolean,
    private val controller: CampaignViewModel,
) {
    val level
        get() = attempt.level

    fun owned(id: String) = progress.inventory[id] ?: 0

    fun finish(outcome: GameOutcome) {
        if (progress.receipt?.attemptId != attempt.id) controller.finish(attempt, outcome)
    }

    fun use(id: String, apply: () -> Unit) = controller.use(attempt, id, apply)
}

@Composable
fun CampaignHost(
    definition: CampaignDefinition,
    onExit: () -> Unit,
    menuExtra: @Composable () -> Unit = {},
    content: @Composable (GameSession) -> Unit,
) {
    val activity = androidx.activity.compose.LocalActivity.current
    DisposableEffect(activity) {
        val bars =
            activity?.window?.let {
                androidx.core.view.WindowCompat.getInsetsController(it, it.decorView)
            }
        val lightStatus = bars?.isAppearanceLightStatusBars
        val lightNavigation = bars?.isAppearanceLightNavigationBars
        bars?.isAppearanceLightStatusBars = false
        bars?.isAppearanceLightNavigationBars = false
        onDispose {
            lightStatus?.let { bars.isAppearanceLightStatusBars = it }
            lightNavigation?.let { bars.isAppearanceLightNavigationBars = it }
        }
    }
    val namespace = LocalCampaignNamespace.current
    val campaign =
        remember(definition, namespace) {
            if (namespace.isEmpty()) definition
            else definition.copy(id = "${namespace}_${definition.id}")
        }
    val controller =
        hiltViewModel<CampaignViewModel, CampaignViewModel.Factory>(
            key = "campaign_${campaign.id}",
            creationCallback = { it.create(campaign) },
        )
    val state by controller.state.collectAsState()
    var chromeSpace by remember { mutableStateOf(GameChromeSpace()) }
    val hudDensity = androidx.compose.ui.platform.LocalDensity.current
    val owner = LocalLifecycleOwner.current
    var resumed by remember {
        mutableStateOf(owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            resumed = owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
            if (event == Lifecycle.Event.ON_PAUSE) controller.pause()
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    val dismiss = { if (state.page == CampaignPage.MENU) onExit() else controller.back() }
    BackHandler { dismiss() }
    val playing = state.page == CampaignPage.PLAY && resumed && !state.busy
    // The game stays at the same composition location under every window, including results.
    Box(
        Modifier
            .fillMaxSize()
            .testTag("campaign_root")
    ) {
        Background()
        state.attempt?.let { attempt ->
            Box(
                Modifier
                    .fillMaxSize()
                    .then(if (!playing) Modifier.clearAndSetSemantics {} else Modifier)
                    .testTag("game_content")
            ) {
                key(attempt.id) {
                    CompositionLocalProvider(
                        LocalContentColor provides Dark,
                        LocalGameChromeSpace provides chromeSpace,
                    ) {
                        content(
                            GameSession(attempt, state.progress, playing, state.busy, controller)
                        )
                    }
                }
            }
        }
        if (state.page == CampaignPage.PLAY) {
            Column(
                Modifier
                    .align(Alignment.TopEnd)
                    .safeDrawingPadding()
                    .onSizeChanged { size ->
                        with(hudDensity) {
                            chromeSpace = GameChromeSpace(size.width.toDp(), size.height.toDp())
                        }
                    }
                    .testTag("campaign_chrome")
                    .padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                DefaultImageButton(
                    modifier =
                        Modifier
                            .size(48.dp)
                            .testTag("campaign_pause")
                            .semantics {
                                contentDescription = "Pause"
                            },
                    imageRes = R.drawable.cv_pause,
                    enabled = !state.busy,
                ) {
                    controller.pause()
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Image(painterResource(R.drawable.cv_coin), "Coins", Modifier.size(14.dp))
                    WindowText(
                        if (state.progress.coins < 10000) "${state.progress.coins}"
                        else "${state.progress.coins / 1000}k",
                        size = 12,
                        color = WindowGold,
                    )
                }
            }
        } else if (state.loading) {
            Column(
                Modifier
                    .align(Alignment.Center)
                    .safeDrawingPadding()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularProgressIndicator()
                state.error?.let {
                    WindowText(it)
                    WindowAction("Retry loading", action = controller::load)
                }
            }
        } else {
            val title =
                when (state.page) {
                    CampaignPage.MENU -> "Game menu"
                    CampaignPage.LEVELS -> "Levels"
                    CampaignPage.SHOP -> "Shop"
                    CampaignPage.PAUSE -> "Paused"
                    CampaignPage.RESULT ->
                        if (state.progress.receipt?.outcome?.won == true) "Victory" else "Game over"

                    else -> "Menu"
                }
            CampaignWindow(title, state.busy, dismiss) {
                val unlocked = LevelManager.unlocked(state.progress, campaign.levels.size)
                state.error?.let {
                    WindowText(
                        it, color = Brush.verticalGradient(
                            listOf(
                                Color(0xFFFFB7AC),
                                Color(0xFFFFB7AC)
                            )
                        )
                    )
                }
                when (state.page) {
                    CampaignPage.MENU ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CoinBalance(state.progress.coins)
                            WindowText(
                                "Completed: ${state.progress.levels.size}/${campaign.levels.size}"
                            )
                            WindowText(
                                "Best score: ${state.progress.levels.values.maxOfOrNull { it.bestScore } ?: 0}"
                            )
                            WindowText(campaign.levels[unlocked - 1].objective)
                            if (state.progress.active == state.attempt && state.attempt != null)
                                WindowAction(
                                    "Continue",
                                    enabled = !state.busy,
                                    action = controller::resume,
                                )
                            WindowAction("Play · level $unlocked", enabled = !state.busy) {
                                controller.start(unlocked)
                            }
                            WindowAction("Select level", enabled = !state.busy) {
                                controller.page(CampaignPage.LEVELS)
                            }
                            WindowAction("Shop", enabled = !state.busy) {
                                controller.page(CampaignPage.SHOP)
                            }
                            menuExtra()
                            WindowAction("Exit game", enabled = !state.busy, action = onExit)
                        }

                    CampaignPage.LEVELS -> {
                        CoinBalance(state.progress.coins)
                        LevelSelectScreen(campaign, state.progress, !state.busy) {
                            controller.start(it)
                        }
                    }

                    CampaignPage.SHOP -> {
                        CoinBalance(state.progress.coins)
                        GameShopScreen(campaign, state.progress, state.busy, controller::buy)
                    }

                    CampaignPage.PAUSE ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CoinBalance(state.progress.coins)
                            state.attempt?.let {
                                WindowText("Level ${it.level}", size = 22, color = WindowInk)
                                WindowText(campaign.levels[it.level - 1].objective)
                            }
                            WindowAction(
                                "Continue",
                                enabled = !state.busy,
                                action = controller::resume,
                            )
                            WindowAction("Retry", enabled = !state.busy) {
                                state.attempt?.let { controller.start(it.level) }
                            }
                            WindowAction("Select level", enabled = !state.busy) {
                                controller.page(CampaignPage.LEVELS)
                            }
                            WindowAction("Shop", enabled = !state.busy) {
                                controller.page(CampaignPage.SHOP)
                            }
                            WindowAction("Game menu", enabled = !state.busy) {
                                controller.page(CampaignPage.MENU)
                            }
                            WindowAction("Exit game", enabled = !state.busy, action = onExit)
                        }

                    CampaignPage.RESULT ->
                        state.progress.receipt?.let { receipt ->
                            GameResultScreen(
                                receipt,
                                next =
                                    if (
                                        receipt.outcome.won &&
                                        receipt.level < campaign.levels.size
                                    )
                                        ({ controller.start(receipt.level + 1) })
                                    else null,
                                retry = { controller.start(receipt.level) },
                                levels = { controller.page(CampaignPage.LEVELS) },
                                busy = state.busy,
                            )
                        }

                    CampaignPage.PLAY -> Unit
                }
            }
        }
        if (state.busy && state.page == CampaignPage.PLAY)
            CircularProgressIndicator(Modifier.align(Alignment.Center))
    }
}

@Composable
fun BonusButton(
    session: GameSession,
    id: String,
    title: String,
    applicable: Boolean = true,
    apply: () -> Unit,
) {
    val enabled = session.running && applicable && session.owned(id) > 0
    Box(
        Modifier
            .testTag("game_bonus_$id")
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer { alpha = if (enabled) 1f else .45f }
            .clickable(enabled = enabled, role = androidx.compose.ui.semantics.Role.Button) {
                session.use(id, apply)
            }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painterResource(R.drawable.cv_btn),
            null,
            Modifier.matchParentSize(),
            contentScale = androidx.compose.ui.layout.ContentScale.FillBounds,
        )
        WindowText(
            "$title (${session.owned(id)})",
            Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            size = 13,
            color = WindowInk,
        )
    }
}

@Composable
fun GameRunningEffect(running: Boolean, onRunning: (Boolean) -> Unit) {
    val owner = LocalLifecycleOwner.current
    val callback by rememberUpdatedState(onRunning)
    DisposableEffect(owner, running) {
        fun update() =
            callback(running && owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))

        val observer = LifecycleEventObserver { _, _ -> update() }
        owner.lifecycle.addObserver(observer)
        update()
        onDispose {
            owner.lifecycle.removeObserver(observer)
            callback(false)
        }
    }
}
