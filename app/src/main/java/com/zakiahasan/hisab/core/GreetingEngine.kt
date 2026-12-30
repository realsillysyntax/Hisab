package com.zakiahasan.hisab.core

import com.zakiahasan.hisab.i18n.HisabStrings
import java.util.Calendar
import java.util.TimeZone

enum class TimeOfDayBucket {
    MORNING,
    AFTERNOON,
    EVENING,
    NIGHT,
}

object GreetingEngine {
    /**
     * Maps local hour of day in [timeZone] at [nowMillis] to the correct time-of-day bucket:
     * - 05:00..11:59 -> MORNING
     * - 12:00..16:59 -> AFTERNOON
     * - 17:00..20:59 -> EVENING
     * - 21:00..23:59 and 00:00..04:59 -> NIGHT
     */
    fun bucketFor(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): TimeOfDayBucket {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> TimeOfDayBucket.MORNING
            in 12..16 -> TimeOfDayBucket.AFTERNOON
            in 17..20 -> TimeOfDayBucket.EVENING
            else -> TimeOfDayBucket.NIGHT
        }
    }

    fun greetingFor(
        strings: HisabStrings,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String = when (bucketFor(nowMillis, timeZone)) {
        TimeOfDayBucket.MORNING -> strings.greetingMorning
        TimeOfDayBucket.AFTERNOON -> strings.greetingAfternoon
        TimeOfDayBucket.EVENING -> strings.greetingEvening
        TimeOfDayBucket.NIGHT -> strings.greetingNight
    }

    /**
     * Returns milliseconds until the next greeting boundary or midnight rollover in [timeZone]
     * (minimum 1 second to prevent tight scheduling loops).
     */
    fun millisUntilNextBoundary(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Long {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val curHour = cal.get(Calendar.HOUR_OF_DAY)
        val nextBoundaryHour = when {
            curHour < 5 -> 5
            curHour < 12 -> 12
            curHour < 17 -> 17
            curHour < 21 -> 21
            else -> 24 // midnight
        }
        val nextCal = (cal.clone() as Calendar).apply {
            if (nextBoundaryHour == 24) {
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, 0)
            } else {
                set(Calendar.HOUR_OF_DAY, nextBoundaryHour)
            }
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return (nextCal.timeInMillis - nowMillis).coerceAtLeast(1_000L)
    }
}
