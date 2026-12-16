package com.sednuzo8.qedcun.domain.usecase

import com.sednuzo8.qedcun.core.config.GameConfig

class ScoreRunUseCase {

    fun cardPoints(streak: Int): Int =
        GameConfig.CARD_POINTS * streak.coerceIn(1, GameConfig.SUIT_STREAK_CAP)

    fun floorPoints(floor: Int, torches: Int): Int =
        GameConfig.FLOOR_POINTS * floor + GameConfig.TORCH_BONUS * torches

    fun nextStreak(previous: Int, sameSuit: Boolean): Int =
        if (sameSuit) minOf(previous + 1, GameConfig.SUIT_STREAK_CAP) else 1

    fun format(value: Int): String {
        val digits = value.toString()
        val builder = StringBuilder()
        for (position in digits.indices) {
            if (position > 0 && (digits.length - position) % 3 == 0) {
                builder.append(SEPARATOR)
            }
            builder.append(digits[position])
        }
        return builder.toString()
    }

    private companion object {
        const val SEPARATOR = ","
    }
}
