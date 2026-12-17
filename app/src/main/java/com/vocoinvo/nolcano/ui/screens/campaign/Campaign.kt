package com.vocoinvo.nolcano.ui.screens.campaign

data class LevelDefinition(
    val number: Int,
    val title: String,
    val objective: String,
    val reward: Int,
    val perfectReward: Int = 12,
    val challengeReward: Int = 8,
    val replayReward: Int = 3,
    val recordReward: Int = 5
) {
    init {
        require(number > 0)
        require(listOf(reward, perfectReward, challengeReward, replayReward, recordReward).all { it >= 0 })
    }
}

enum class BonusKind { SINGLE_USE, CONSUMABLE, PERMANENT, UPGRADE }

data class BonusDefinition(
    val id: String,
    val title: String,
    val description: String,
    val price: Int,
    val kind: BonusKind = BonusKind.CONSUMABLE,
    val maxLevel: Int = 1,
    val priceStep: Int = 0
) {
    init {
        require(id.matches(Regex("[a-z0-9_]+")))
        require(price > 0 && maxLevel > 0 && priceStep >= 0)
    }
    val permanent get() = kind == BonusKind.PERMANENT || kind == BonusKind.UPGRADE
    fun cost(owned: Int): Long = price.toLong() + if (permanent) owned.toLong() * priceStep else 0
    fun limit(): Int = when (kind) {
        BonusKind.PERMANENT, BonusKind.SINGLE_USE -> 1
        BonusKind.UPGRADE -> maxLevel
        BonusKind.CONSUMABLE -> 99
    }
}

data class CampaignDefinition(
    val id: String,
    val levels: List<LevelDefinition>,
    val bonuses: List<BonusDefinition>
) {
    init {
        require(id.matches(Regex("[a-z0-9_]+")))
        require(levels.isNotEmpty() && levels.map { it.number } == (1..levels.size).toList())
        require(bonuses.map { it.id }.distinct().size == bonuses.size)
    }
}

data class LevelProgress(
    val bestScore: Int = 0,
    val stars: Int = 0,
    val perfectPaid: Boolean = false,
    val challengePaid: Boolean = false
)

data class Attempt(val id: Long, val level: Int)

data class GameProgress(
    val coins: Long = 0,
    val levels: Map<Int, LevelProgress> = emptyMap(),
    val inventory: Map<String, Int> = emptyMap(),
    val sequence: Long = 0,
    val active: Attempt? = null,
    val receipt: RewardReceipt? = null
)

data class GameOutcome(
    val won: Boolean,
    val score: Int,
    val perfect: Boolean = false,
    val challenge: Boolean = false
)

data class RewardReceipt(val attemptId: Long, val level: Int, val outcome: GameOutcome, val coins: Long)

object CurrencyManager {
    fun credit(balance: Long, amount: Long): Long {
        require(balance >= 0 && amount >= 0)
        return balance + amount.coerceAtMost(Long.MAX_VALUE - balance)
    }
    fun debit(balance: Long, amount: Long): Long {
        require(balance >= 0 && amount >= 0 && amount <= balance)
        return balance - amount
    }
}

object LevelManager {
    fun unlocked(progress: GameProgress, count: Int): Int {
        var next = 1
        while (next < count && progress.levels.containsKey(next)) next++
        return next.coerceAtMost(count)
    }
    fun canPlay(progress: GameProgress, level: Int, count: Int) =
        level in 1..count && level <= unlocked(progress, count)

    fun start(progress: GameProgress, level: Int, count: Int): GameProgress {
        require(canPlay(progress, level, count)) { "Level is locked" }
        require(progress.sequence < Long.MAX_VALUE)
        val next = progress.sequence + 1
        return progress.copy(sequence = next, active = Attempt(next, level), receipt = null)
    }
}

object RewardManager {
    fun finish(progress: GameProgress, attempt: Attempt, level: LevelDefinition, outcome: GameOutcome): GameProgress {
        if (progress.active != attempt || level.number != attempt.level) return progress
        val old = progress.levels[attempt.level]
        var reward = 0L
        var records = progress.levels
        val safeOutcome = outcome.copy(score = outcome.score.coerceAtLeast(0))
        if (outcome.won) {
            reward += if (old == null) level.reward else level.replayReward
            if (outcome.perfect && old?.perfectPaid != true) reward += level.perfectReward
            if (outcome.challenge && old?.challengePaid != true) reward += level.challengeReward
            if (old != null && safeOutcome.score > old.bestScore) reward += level.recordReward
            val stars = 1 + (if (outcome.perfect) 1 else 0) + (if (outcome.challenge) 1 else 0)
            records = records + (attempt.level to LevelProgress(
                bestScore = maxOf(old?.bestScore ?: 0, safeOutcome.score),
                stars = maxOf(old?.stars ?: 0, stars),
                perfectPaid = old?.perfectPaid == true || outcome.perfect,
                challengePaid = old?.challengePaid == true || outcome.challenge
            ))
        }
        reward = reward.coerceAtMost(Long.MAX_VALUE - progress.coins)
        return progress.copy(
            coins = CurrencyManager.credit(progress.coins, reward),
            levels = records,
            active = null,
            receipt = RewardReceipt(attempt.id, attempt.level, safeOutcome, reward)
        )
    }
}

object ShopManager {
    fun canBuy(progress: GameProgress, bonus: BonusDefinition): Boolean {
        val owned = progress.inventory[bonus.id] ?: 0
        return owned < bonus.limit() && progress.coins >= bonus.cost(owned)
    }
    fun buy(progress: GameProgress, bonus: BonusDefinition): GameProgress {
        if (!canBuy(progress, bonus)) return progress
        val owned = progress.inventory[bonus.id] ?: 0
        return progress.copy(
            coins = CurrencyManager.debit(progress.coins, bonus.cost(owned)),
            inventory = progress.inventory + (bonus.id to owned + 1)
        )
    }
    fun consume(progress: GameProgress, attempt: Attempt, bonus: BonusDefinition): GameProgress {
        val owned = progress.inventory[bonus.id] ?: 0
        if (progress.active != attempt || bonus.permanent || owned <= 0) return progress
        return progress.copy(inventory = progress.inventory + (bonus.id to owned - 1))
    }
}
