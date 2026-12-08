package io.github.farerworks.wifibest.measure

import kotlin.math.roundToInt

/**
 * Builds "지난 실측: 85Mbps (3일 전)" style text. Plain Kotlin so it can be unit tested; the
 * templates come from string resources.
 */
object MeasurementText {

    enum class AgeUnit { JUST_NOW, MINUTES, HOURS, DAYS }

    data class Age(val unit: AgeUnit, val value: Int)

    fun age(nowMs: Long, thenMs: Long): Age {
        val minutes = ((nowMs - thenMs).coerceAtLeast(0) / 60_000).toInt()
        return when {
            minutes < 1 -> Age(AgeUnit.JUST_NOW, 0)
            minutes < 60 -> Age(AgeUnit.MINUTES, minutes)
            minutes < 60 * 24 -> Age(AgeUnit.HOURS, minutes / 60)
            else -> Age(AgeUnit.DAYS, minutes / (60 * 24))
        }
    }

    /** Whole Mbps from 10 up, one decimal below, so slow networks do not all read "1Mbps". */
    fun mbps(value: Double): String {
        val oneDecimal = (value * 10).roundToInt() / 10.0
        return if (oneDecimal >= 10) value.roundToInt().toString() else "%.1f".format(java.util.Locale.ROOT, oneDecimal)
    }
}
