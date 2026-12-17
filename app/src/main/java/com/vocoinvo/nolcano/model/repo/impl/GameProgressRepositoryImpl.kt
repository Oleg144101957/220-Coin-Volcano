package com.vocoinvo.nolcano.model.repo.impl

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vocoinvo.nolcano.model.repo.GameProgressRepository
import com.vocoinvo.nolcano.ui.screens.campaign.Attempt
import com.vocoinvo.nolcano.ui.screens.campaign.GameOutcome
import com.vocoinvo.nolcano.ui.screens.campaign.GameProgress
import com.vocoinvo.nolcano.ui.screens.campaign.LevelProgress
import com.vocoinvo.nolcano.ui.screens.campaign.RewardReceipt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.campaignDataStore by preferencesDataStore(name = "game_campaigns_v1")

class GameProgressRepositoryImpl(context: Context) : GameProgressRepository {
    private val store = context.applicationContext.campaignDataStore

    override fun observe(gameId: String): Flow<GameProgress> = store.data.map { decode(it, gameId) }

    override suspend fun update(
        gameId: String,
        transform: (GameProgress) -> GameProgress
    ): GameProgress {
        var updated: GameProgress? = null
        store.edit { prefs ->
            val current = decode(prefs, gameId)
            val next = transform(current)
            require(next.coins >= 0)
            prefs[longPreferencesKey("$gameId.coins")] = next.coins
            prefs[longPreferencesKey("$gameId.sequence")] = next.sequence
            prefs[intPreferencesKey("$gameId.activeLevel")] = next.active?.level ?: 0
            prefs[longPreferencesKey("$gameId.activeId")] = next.active?.id ?: 0
            prefs[stringSetPreferencesKey("$gameId.levels")] = next.levels.map { (n, p) ->
                "$n,${p.bestScore},${p.stars},${p.perfectPaid},${p.challengePaid}"
            }.toSet()
            prefs[stringSetPreferencesKey("$gameId.inventory")] =
                next.inventory.map { (id, count) -> "$id,$count" }.toSet()
            prefs[stringPreferencesKey("$gameId.receipt")] = next.receipt?.let {
                "${it.attemptId},${it.level},${it.outcome.won},${it.outcome.score},${it.outcome.perfect},${it.outcome.challenge},${it.coins}"
            }.orEmpty()
            updated = next
        }
        return checkNotNull(updated)
    }

    private fun decode(prefs: Preferences, id: String): GameProgress {
        require(id.matches(Regex("[a-z0-9_]+")))
        val activeId = prefs[longPreferencesKey("$id.activeId")] ?: 0
        val activeLevel = prefs[intPreferencesKey("$id.activeLevel")] ?: 0
        val receipt =
            prefs[stringPreferencesKey("$id.receipt")].orEmpty().takeIf { it.isNotEmpty() }
                ?.split(',')?.let {
                    RewardReceipt(
                        it[0].toLong(),
                        it[1].toInt(),
                        GameOutcome(
                            it[2].toBooleanStrict(),
                            it[3].toInt(),
                            it[4].toBooleanStrict(),
                            it[5].toBooleanStrict()
                        ),
                        it[6].toLong()
                    )
                }
        return GameProgress(
            coins = prefs[longPreferencesKey("$id.coins")] ?: 0,
            sequence = prefs[longPreferencesKey("$id.sequence")] ?: 0,
            active = if (activeId > 0 && activeLevel > 0) Attempt(activeId, activeLevel) else null,
            levels = prefs[stringSetPreferencesKey("$id.levels")].orEmpty().associate { entry ->
                val p = entry.split(',')
                p[0].toInt() to LevelProgress(
                    p[1].toInt(),
                    p[2].toInt(),
                    p[3].toBooleanStrict(),
                    p[4].toBooleanStrict()
                )
            },
            inventory = prefs[stringSetPreferencesKey("$id.inventory")].orEmpty()
                .associate { entry ->
                    val p = entry.split(',')
                    p[0] to p[1].toInt()
                },
            receipt = receipt
        )
    }
}
