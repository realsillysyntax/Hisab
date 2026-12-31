package com.zakiahasan.hisab.core

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class FinancialPeriodWindow(
    val monthKey: String,           // e.g., "2026-12"
    val year: Int,
    val monthIndex: Int,            // 1..12
    val startMillis: Long,          // Inclusive effective start
    val endExclusiveMillis: Long,   // Exclusive upper bound
    val calendarStartMillis: Long,  // True calendar 1st of month 00:00
    val calendarEndExclusiveMillis: Long,
    val isPartialInitialMonth: Boolean,
    val totalDaysInWindow: Int,
    val remainingDaysInWindow: Int,
    val isCustomPaydayCycle: Boolean = false,
)

object FinancialPeriodEngine {
    const val MIN_PAYDAY_DAY = 1
    const val MAX_PAYDAY_DAY = 28

    fun sanitizePaydayDay(day: Int): Int = day.coerceIn(MIN_PAYDAY_DAY, MAX_PAYDAY_DAY)

    fun startOfDayMillis(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun endOfDayInclusiveMillis(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = startOfDayMillis(millis, timeZone)
            add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis - 1L
    }

    fun monthKey(year: Int, monthIndex1Based: Int): String =
        "%04d-%02d".format(Locale.US, year, monthIndex1Based.coerceIn(1, 12))

    fun monthKeyForMillis(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        return monthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    /**
     * Resolves a strict calendar month window [1st 00:00 .. next 1st 00:00), clamping to
     * [firstTrackingDateMillis] if [firstTrackingDateMillis] fell later inside this same month
     * (so e.g. starting Dec 28 yields Dec 28..Dec 31 as the partial initial month, while
     * Jan 1 automatically starts a full Jan 1..Jan 31 calendar cycle).
     */
    fun calendarMonthWindow(
        year: Int,
        monthIndex1Based: Int,
        firstTrackingDateMillis: Long? = null,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): FinancialPeriodWindow {
        val calStart = Calendar.getInstance(timeZone).apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, (monthIndex1Based - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val calEnd = (calStart.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
        val calStartMs = calStart.timeInMillis
        val calEndMs = calEnd.timeInMillis

        val firstDayStartMs = firstTrackingDateMillis?.takeIf { it > 0L }?.let {
            startOfDayMillis(it, timeZone)
        }
        val isPartialInitial = firstDayStartMs != null &&
            firstDayStartMs > calStartMs &&
            firstDayStartMs < calEndMs

        val effectiveStart = if (isPartialInitial) firstDayStartMs!! else calStartMs
        val totalDays = countCalendarDays(effectiveStart, calEndMs, timeZone)
        val remainingDays = remainingCalendarDays(effectiveStart, calEndMs, nowMillis, timeZone)

        return FinancialPeriodWindow(
            monthKey = monthKey(year, monthIndex1Based),
            year = year,
            monthIndex = monthIndex1Based,
            startMillis = effectiveStart,
            endExclusiveMillis = calEndMs,
            calendarStartMillis = calStartMs,
            calendarEndExclusiveMillis = calEndMs,
            isPartialInitialMonth = isPartialInitial,
            totalDaysInWindow = totalDays,
            remainingDaysInWindow = remainingDays,
            isCustomPaydayCycle = false,
        )
    }

    fun currentCalendarMonthWindow(
        nowMillis: Long = System.currentTimeMillis(),
        firstTrackingDateMillis: Long? = null,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): FinancialPeriodWindow {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        return calendarMonthWindow(
            year = cal.get(Calendar.YEAR),
            monthIndex1Based = cal.get(Calendar.MONTH) + 1,
            firstTrackingDateMillis = firstTrackingDateMillis,
            nowMillis = nowMillis,
            timeZone = timeZone,
        )
    }

    fun previousCalendarMonthWindow(
        year: Int,
        monthIndex1Based: Int,
        monthsBack: Int = 1,
        firstTrackingDateMillis: Long? = null,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): FinancialPeriodWindow {
        val cal = Calendar.getInstance(timeZone).apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, (monthIndex1Based - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, -monthsBack)
        }
        return calendarMonthWindow(
            year = cal.get(Calendar.YEAR),
            monthIndex1Based = cal.get(Calendar.MONTH) + 1,
            firstTrackingDateMillis = firstTrackingDateMillis,
            nowMillis = nowMillis,
            timeZone = timeZone,
        )
    }

    /**
     * Resolves an optional custom payday cycle (e.g. 25th -> 24th) exclusively for budget tracking.
     * Day 1 falls back to the standard calendar month window.
     */
    fun paydayBudgetCycleWindow(
        paydayDay: Int,
        nowMillis: Long = System.currentTimeMillis(),
        firstTrackingDateMillis: Long? = null,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): FinancialPeriodWindow {
        val safeDay = sanitizePaydayDay(paydayDay)
        if (safeDay == 1) {
            return currentCalendarMonthWindow(nowMillis, firstTrackingDateMillis, timeZone)
        }
        val nowCal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val todayDom = nowCal.get(Calendar.DAY_OF_MONTH)
        val startCal = Calendar.getInstance(timeZone).apply {
            clear()
            set(Calendar.YEAR, nowCal.get(Calendar.YEAR))
            set(Calendar.MONTH, nowCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, safeDay.coerceAtMost(getActualMaximum(Calendar.DAY_OF_MONTH)))
            if (todayDom < safeDay) {
                add(Calendar.MONTH, -1)
                set(Calendar.DAY_OF_MONTH, safeDay.coerceAtMost(getActualMaximum(Calendar.DAY_OF_MONTH)))
            }
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endCal = (startCal.clone() as Calendar).apply {
            add(Calendar.MONTH, 1)
            set(Calendar.DAY_OF_MONTH, safeDay.coerceAtMost(getActualMaximum(Calendar.DAY_OF_MONTH)))
        }

        val cycleStartMs = startCal.timeInMillis
        val cycleEndMs = endCal.timeInMillis
        val firstDayStartMs = firstTrackingDateMillis?.takeIf { it > 0L }?.let { startOfDayMillis(it, timeZone) }
        val isPartialInitial = firstDayStartMs != null &&
            firstDayStartMs > cycleStartMs &&
            firstDayStartMs < cycleEndMs
        val effectiveStart = if (isPartialInitial) firstDayStartMs!! else cycleStartMs
        val year = endCal.get(Calendar.YEAR)
        val monthIdx = endCal.get(Calendar.MONTH) + 1

        return FinancialPeriodWindow(
            monthKey = monthKey(year, monthIdx),
            year = year,
            monthIndex = monthIdx,
            startMillis = effectiveStart,
            endExclusiveMillis = cycleEndMs,
            calendarStartMillis = cycleStartMs,
            calendarEndExclusiveMillis = cycleEndMs,
            isPartialInitialMonth = isPartialInitial,
            totalDaysInWindow = countCalendarDays(effectiveStart, cycleEndMs, timeZone),
            remainingDaysInWindow = remainingCalendarDays(effectiveStart, cycleEndMs, nowMillis, timeZone),
            isCustomPaydayCycle = true,
        )
    }

    /**
     * Resolves a budget's active date range [startMillis, endExclusiveMillis) based on period
     * ("DAILY", "WEEKLY", "MONTHLY", "CUSTOM"), optional explicit [customStartMillis]/[customEndMillis],
     * and optional [paydayStartDay].
     */
    fun budgetWindow(
        period: String,
        customStartMillis: Long? = null,
        customEndMillis: Long? = null,
        paydayStartDay: Int = 1,
        nowMillis: Long = System.currentTimeMillis(),
        firstTrackingDateMillis: Long? = null,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Pair<Long, Long> {
        return when (period.uppercase()) {
            "DAILY" -> {
                val start = startOfDayMillis(nowMillis, timeZone)
                val endCal = Calendar.getInstance(timeZone).apply {
                    timeInMillis = start
                    add(Calendar.DAY_OF_YEAR, 1)
                }
                start to endCal.timeInMillis
            }
            "WEEKLY" -> {
                val cal = Calendar.getInstance(timeZone).apply {
                    timeInMillis = startOfDayMillis(nowMillis, timeZone)
                    val firstDow = firstDayOfWeek
                    while (get(Calendar.DAY_OF_WEEK) != firstDow) {
                        add(Calendar.DAY_OF_YEAR, -1)
                    }
                }
                val start = cal.timeInMillis
                val end = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 7) }.timeInMillis
                start to end
            }
            "CUSTOM" -> {
                val s = startOfDayMillis(customStartMillis ?: nowMillis, timeZone)
                val rawEnd = customEndMillis ?: (s + 29L * 86_400_000L)
                val eInclusiveStart = startOfDayMillis(maxOf(rawEnd, s), timeZone)
                val eExclusive = Calendar.getInstance(timeZone).apply {
                    timeInMillis = eInclusiveStart
                    add(Calendar.DAY_OF_YEAR, 1)
                }.timeInMillis
                s to eExclusive
            }
            else -> {
                val cycle = if (sanitizePaydayDay(paydayStartDay) > 1) {
                    paydayBudgetCycleWindow(paydayStartDay, nowMillis, firstTrackingDateMillis, timeZone)
                } else {
                    currentCalendarMonthWindow(nowMillis, firstTrackingDateMillis, timeZone)
                }
                cycle.startMillis to cycle.endExclusiveMillis
            }
        }
    }

    /**
     * Exact calendar-day count across [startMillis, endExclusiveMillis) immune to 23h/25h DST shifts.
     */
    fun countCalendarDays(
        startMillis: Long,
        endExclusiveMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Int {
        if (endExclusiveMillis <= startMillis) return 0
        val startCal = Calendar.getInstance(timeZone).apply { timeInMillis = startOfDayMillis(startMillis, timeZone) }
        val endCal = Calendar.getInstance(timeZone).apply { timeInMillis = startOfDayMillis(endExclusiveMillis - 1L, timeZone) }
        var days = 1
        while (startCal.get(Calendar.YEAR) != endCal.get(Calendar.YEAR) ||
            startCal.get(Calendar.DAY_OF_YEAR) != endCal.get(Calendar.DAY_OF_YEAR)
        ) {
            startCal.add(Calendar.DAY_OF_YEAR, 1)
            days++
            if (days > 4000) break // defensive guard
        }
        return days.coerceAtLeast(1)
    }

    fun remainingCalendarDays(
        startMillis: Long,
        endExclusiveMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Int {
        val todayStart = startOfDayMillis(nowMillis, timeZone)
        if (todayStart >= endExclusiveMillis) return 0
        val anchorStart = maxOf(todayStart, startOfDayMillis(startMillis, timeZone))
        return countCalendarDays(anchorStart, endExclusiveMillis, timeZone)
    }

    fun elapsedCalendarDays(
        startMillis: Long,
        endExclusiveMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Int {
        val total = countCalendarDays(startMillis, endExclusiveMillis, timeZone).coerceAtLeast(1)
        val todayStart = startOfDayMillis(nowMillis, timeZone)
        val windowStart = startOfDayMillis(startMillis, timeZone)
        if (todayStart < windowStart) return 0
        val endInclusiveDay = startOfDayMillis(endExclusiveMillis - 1L, timeZone)
        val clampedToday = minOf(todayStart, endInclusiveDay)
        val nextDayCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = clampedToday
            add(Calendar.DAY_OF_YEAR, 1)
        }
        return countCalendarDays(windowStart, nextDayCal.timeInMillis, timeZone).coerceIn(1, total)
    }

    /**
     * Generates all chronological calendar months from the user's [firstTrackingDateMillis]
     * (or earliest transaction) up to [nowMillis], newest first.
     */
    fun listTrackedMonths(
        earliestMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        firstTrackingDateMillis: Long? = null,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): List<FinancialPeriodWindow> {
        val startCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = minOf(earliestMillis, nowMillis)
        }
        val endCal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val result = mutableListOf<FinancialPeriodWindow>()
        val cursor = Calendar.getInstance(timeZone).apply {
            clear()
            set(Calendar.YEAR, startCal.get(Calendar.YEAR))
            set(Calendar.MONTH, startCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val endYear = endCal.get(Calendar.YEAR)
        val endMonth = endCal.get(Calendar.MONTH)
        var guard = 0
        while ((cursor.get(Calendar.YEAR) < endYear ||
                (cursor.get(Calendar.YEAR) == endYear && cursor.get(Calendar.MONTH) <= endMonth)) &&
            guard < 240
        ) {
            result.add(
                calendarMonthWindow(
                    year = cursor.get(Calendar.YEAR),
                    monthIndex1Based = cursor.get(Calendar.MONTH) + 1,
                    firstTrackingDateMillis = firstTrackingDateMillis,
                    nowMillis = nowMillis,
                    timeZone = timeZone,
                )
            )
            cursor.add(Calendar.MONTH, 1)
            guard++
        }
        return result.reversed()
    }

    fun formatMonthLabel(year: Int, monthIndex1Based: Int, isBangla: Boolean): String {
        val cal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, (monthIndex1Based - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val locale = if (isBangla) Locale.forLanguageTag("bn-BD") else Locale.US
        return SimpleDateFormat("MMMM yyyy", locale).format(Date(cal.timeInMillis))
    }

    fun formatShortDate(
        millis: Long,
        isBangla: Boolean,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val locale = if (isBangla) Locale.forLanguageTag("bn-BD") else Locale.US
        val formatted = SimpleDateFormat("d MMM", locale).apply { this.timeZone = timeZone }.format(Date(millis))
        return if (isBangla) MoneyMath.toBanglaDigits(formatted) else formatted
    }

    fun formatShortDateRange(
        startMillis: Long,
        endExclusiveMillis: Long,
        isBangla: Boolean,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val locale = if (isBangla) Locale.forLanguageTag("bn-BD") else Locale.US
        val fmt = SimpleDateFormat("d MMM", locale).apply { this.timeZone = timeZone }
        val inclusiveEnd = (endExclusiveMillis - 1L).coerceAtLeast(startMillis)
        return "${fmt.format(Date(startMillis))} – ${fmt.format(Date(inclusiveEnd))}"
    }
}
