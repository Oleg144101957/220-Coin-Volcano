package com.vocoinvo.nolcano.ui.screens.campaign

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.isActive

@Composable
fun CampaignOutcomeEffect(session: GameSession, attemptId: Long, outcome: GameOutcome?) {
    LaunchedEffect(attemptId, outcome, session.busy, session.running) {
        if (attemptId == session.attempt.id && outcome != null && !session.busy && session.running)
            session.finish(outcome)
    }
}

@Composable
fun GameFrameEffect(running: Boolean, onFrame: (Float) -> Unit) {
    val callback by rememberUpdatedState(onFrame)
    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        var previous = 0L
        while (isActive) {
            val now = withFrameNanos { it }
            if (previous != 0L) callback(((now - previous) / 1_000_000_000f).coerceIn(0f, 0.05f))
            previous = now
        }
    }
}
