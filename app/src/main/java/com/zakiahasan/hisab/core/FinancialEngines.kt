package com.zakiahasan.hisab.core

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs

data class SafeToSpendBreakdown(
    val liquidBalanceMinor: Long,
    val upcomingBillsMinor: Long,
    val savingsReserveMinor: Long,
    val remainingBudgetMinor: Long?,
    val daysRemaining: Int,
    val safePerDayMinor: Long,
    val basicSafePerDayMinor: Long = safePerDayMinor,
    val adjustedSafePerDayMinor: Long = safePerDayMinor,
    val basicPoolMinor: Long = remainingBudgetMinor ?: liquidBalanceMinor,
    val adjustedPoolMinor: Long = (remainingBudgetMinor ?: liquidBalanceMinor) - upcomingBillsMinor - savingsReserveMinor,
    val onTrack: Boolean = true,
    val activeBudgetName: String? = null,
    val upcomingBillsCount: Int = 0,
    val totalDaysInPeriod: Int = daysRemaining,
)

object SafeToSpendEngine {
    fun calculate(
        liquidBalanceMinor: Long,
        upcomingBillsMinor: Long,
        savingsReserveMinor: Long,
        overallBudgetRemainingMinor: Long?,
        nowMillis: Long = System.currentTimeMillis(),
        daysRemainingOverride: Int? = null,
        totalDaysOverride: Int? = null,
        activeBudgetName: String? = null,
        upcomingBillsCount: Int = 0,
        onTrack: Boolean = true,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): SafeToSpendBreakdown {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
        val daysRemaining = (daysRemainingOverride ?: (maxDay - dayOfMonth + 1)).coerceAtLeast(1)
        val totalDays = (totalDaysOverride ?: maxDay).coerceAtLeast(daysRemaining)

        val basicPool = overallBudgetRemainingMinor ?: liquidBalanceMinor
        val basicSafePerDay = if (basicPool > 0L) basicPool / daysRemaining else 0L

        val cashAfterCommitments = liquidBalanceMinor - upcomingBillsMinor - savingsReserveMinor
        val adjustedPool = if (overallBudgetRemainingMinor != null) {
            val budgetAfterBills = overallBudgetRemainingMinor - upcomingBillsMinor
            if (liquidBalanceMinor > 0L) {
                minOf(cashAfterCommitments, budgetAfterBills)
            } else {
                budgetAfterBills - savingsReserveMinor
            }
        } else {
            cashAfterCommitments
        }
        val adjustedSafePerDay = if (adjustedPool > 0L) adjustedPool / daysRemaining else 0L

        return SafeToSpendBreakdown(
            liquidBalanceMinor = liquidBalanceMinor,
            upcomingBillsMinor = upcomingBillsMinor,
            savingsReserveMinor = savingsReserveMinor,
            remainingBudgetMinor = overallBudgetRemainingMinor,
            daysRemaining = daysRemaining,
            safePerDayMinor = adjustedSafePerDay,
            basicSafePerDayMinor = basicSafePerDay,
            adjustedSafePerDayMinor = adjustedSafePerDay,
            basicPoolMinor = basicPool,
            adjustedPoolMinor = adjustedPool,
            onTrack = onTrack,
            activeBudgetName = activeBudgetName,
            upcomingBillsCount = upcomingBillsCount,
            totalDaysInPeriod = totalDays,
        )
    }
}

data class InsightItem(
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val detailEn: String,
    val detailBn: String,
    val isWarning: Boolean = false,
)

data class TxSnapshot(
    val id: String,
    val txType: String,
    val reportingAmountMinor: Long,
    val categoryNameEn: String,
    val categoryNameBn: String,
    val timestampMillis: Long,
)

object FinancialInsightsEngine {
    fun generate(
        currentMonthTxs: List<TxSnapshot>,
        previousMonthExpenseMinor: Long,
        currencyCode: String,
        useBanglaDigits: Boolean,
        budgetUtilizations: List<Triple<String, Long, Long>>, // name, spent, limit
        annualRecurringMinor: Long,
    ): List<InsightItem> {
        val insights = mutableListOf<InsightItem>()
        val expenses = currentMonthTxs.filter { it.txType == "EXPENSE" }
        val totalExpense = expenses.sumOf { it.reportingAmountMinor }

        if (totalExpense > 0L) {
            val topCat = expenses.groupBy { it.categoryNameEn to it.categoryNameBn }
                .maxByOrNull { (_, list) -> list.sumOf { it.reportingAmountMinor } }
            if (topCat != null) {
                val catTotal = topCat.value.sumOf { it.reportingAmountMinor }
                val pct = ((catTotal * 100L) / totalExpense).toInt()
                val fmtAmt = MoneyMath.formatMoney(catTotal, currencyCode, useBanglaDigits)
                insights.add(
                    InsightItem(
                        id = "top_cat",
                        titleEn = "Top category: ${topCat.key.first} ($pct%)",
                        titleBn = "সর্বোচ্চ খরচ: ${topCat.key.second} (${MoneyMath.toBanglaDigits("$pct")}%)",
                        detailEn = "Total $fmtAmt across ${topCat.value.size} entries this month.",
                        detailBn = "এই মাসে ${MoneyMath.toBanglaDigits("${topCat.value.size}")}টি লেনদেনে মোট $fmtAmt খরচ হয়েছে।",
                    )
                )
            }
        }

        if (previousMonthExpenseMinor > 0L && totalExpense > 0L) {
            val delta = totalExpense - previousMonthExpenseMinor
            val pctChange = ((abs(delta) * 100L) / previousMonthExpenseMinor).toInt()
            if (delta > 0 && pctChange >= 10) {
                insights.add(
                    InsightItem(
                        id = "trend_up",
                        titleEn = "Spending up $pctChange% vs last month",
                        titleBn = "গত মাসের তুলনায় খরচ ${MoneyMath.toBanglaDigits("$pctChange")}% বেড়েছে",
                        detailEn = "Measured from actual recorded expenses (${MoneyMath.formatMoney(totalExpense, currencyCode, useBanglaDigits)} vs ${MoneyMath.formatMoney(previousMonthExpenseMinor, currencyCode, useBanglaDigits)}).",
                        detailBn = "প্রকৃত খরচের হিসাব (${MoneyMath.formatMoney(totalExpense, currencyCode, useBanglaDigits)} বনাম ${MoneyMath.formatMoney(previousMonthExpenseMinor, currencyCode, useBanglaDigits)})।",
                        isWarning = true,
                    )
                )
            } else if (delta < 0 && pctChange >= 5) {
                insights.add(
                    InsightItem(
                        id = "trend_down",
                        titleEn = "Spending down $pctChange% vs last month",
                        titleBn = "গত মাসের তুলনায় খরচ ${MoneyMath.toBanglaDigits("$pctChange")}% কমেছে",
                        detailEn = "You saved ${MoneyMath.formatMoney(abs(delta), currencyCode, useBanglaDigits)} compared to last month's expenses.",
                        detailBn = "গত মাসের তুলনায় ${MoneyMath.formatMoney(abs(delta), currencyCode, useBanglaDigits)} সাশ্রয় হয়েছে।",
                    )
                )
            }
        }

        for ((name, spent, limit) in budgetUtilizations) {
            if (limit <= 0L) continue
            val pct = ((spent * 100L) / limit).toInt()
            if (pct >= 90) {
                insights.add(
                    InsightItem(
                        id = "budget_risk_$name",
                        titleEn = "$name budget at $pct%",
                        titleBn = "$name বাজেটের ${MoneyMath.toBanglaDigits("$pct")}% ব্যবহৃত",
                        detailEn = "${MoneyMath.formatMoney(spent, currencyCode, useBanglaDigits)} spent of ${MoneyMath.formatMoney(limit, currencyCode, useBanglaDigits)}.",
                        detailBn = "${MoneyMath.formatMoney(limit, currencyCode, useBanglaDigits)}-এর মধ্যে ${MoneyMath.formatMoney(spent, currencyCode, useBanglaDigits)} খরচ হয়েছে।",
                        isWarning = true,
                    )
                )
            }
        }

        if (annualRecurringMinor > 0L) {
            val fmtAnnual = MoneyMath.formatMoney(annualRecurringMinor, currencyCode, useBanglaDigits)
            insights.add(
                InsightItem(
                    id = "recurring_load",
                    titleEn = "Annual recurring bills: $fmtAnnual",
                    titleBn = "বার্ষিক নিয়মিত বিল: $fmtAnnual",
                    detailEn = "Calculated from your active subscriptions and scheduled bills.",
                    detailBn = "আপনার সক্রিয় সাবস্ক্রিপশন ও নিয়মিত বিলের ভিত্তিতে হিসাব করা হয়েছে।",
                )
            )
        }

        return insights
    }
}

data class SharedExpense(
    val id: String,
    val title: String,
    val paidBy: String,
    val amountMinor: Long,
    val participants: List<String>,
)

data class SettlementTransfer(
    val from: String,
    val to: String,
    val amountMinor: Long,
)

object SmartSettlementEngine {
    /**
     * Greedy minimum-cash-flow settlement algorithm using exact integer minor units.
     */
    fun calculate(expenses: List<SharedExpense>): List<SettlementTransfer> {
        val net = mutableMapOf<String, Long>()
        for (exp in expenses) {
            if (exp.participants.isEmpty() || exp.amountMinor <= 0L) continue
            net[exp.paidBy] = (net[exp.paidBy] ?: 0L) + exp.amountMinor
            val share = exp.amountMinor / exp.participants.size
            val remainder = exp.amountMinor % exp.participants.size
            exp.participants.forEachIndexed { idx, member ->
                val owe = share + if (idx < remainder) 1L else 0L
                net[member] = (net[member] ?: 0L) - owe
            }
        }

        val debtors = net.filter { it.value < 0L }.map { it.key to -it.value }.toMutableList()
        val creditors = net.filter { it.value > 0L }.map { it.key to it.value }.toMutableList()
        val transfers = mutableListOf<SettlementTransfer>()

        var i = 0
        var j = 0
        while (i < debtors.size && j < creditors.size) {
            val (debtor, debtAmt) = debtors[i]
            val (creditor, credAmt) = creditors[j]
            val pay = minOf(debtAmt, credAmt)
            if (pay > 0L) {
                transfers.add(SettlementTransfer(from = debtor, to = creditor, amountMinor = pay))
            }
            val newDebt = debtAmt - pay
            val newCred = credAmt - pay
            if (newDebt == 0L) i++ else debtors[i] = debtor to newDebt
            if (newCred == 0L) j++ else creditors[j] = creditor to newCred
        }
        return transfers
    }
}

data class VoiceDraft(
    val amountMinor: Long?,
    val txType: String,
    val suggestedCategoryKey: String?,
    val description: String,
)

object VoiceDraftParser {
    private val numberRegex = Regex("""(\d+(?:\.\d{1,2})?)""")

    fun parse(rawText: String): VoiceDraft {
        val normalized = MoneyMath.normalizeDigits(rawText).trim()
        val lower = normalized.lowercase()
        val amountMatch = numberRegex.find(normalized)
        val amountMinor = amountMatch?.value?.let { MoneyMath.parseToMinorUnits(it) }

        val isIncome = lower.contains("income") || lower.contains("salary") ||
            lower.contains("received") || lower.contains("earned") ||
            rawText.contains("আয়") || rawText.contains("বেতন") || rawText.contains("পেয়েছি")

        val categoryKey = when {
            lower.contains("food") || lower.contains("lunch") || lower.contains("dinner") ||
                lower.contains("tea") || lower.contains("breakfast") ||
                rawText.contains("খাবার") || rawText.contains("চা") || rawText.contains("নাস্তা") -> "cat_food"
            lower.contains("grocery") || lower.contains("bazaar") || lower.contains("market") ||
                rawText.contains("বাজার") -> "cat_groceries"
            lower.contains("uber") || lower.contains("bus") || lower.contains("rickshaw") ||
                lower.contains("transport") || rawText.contains("ভাড়া") || rawText.contains("রিকশা") ||
                rawText.contains("যাতায়াত") -> "cat_transport"
            lower.contains("rent") || rawText.contains("house") || rawText.contains("বাড়ি") -> "cat_rent"
            lower.contains("bill") || lower.contains("electric") || lower.contains("wifi") ||
                rawText.contains("বিল") -> "cat_bills"
            lower.contains("medicine") || lower.contains("doctor") || rawText.contains("ওষুধ") ||
                rawText.contains("ডাক্তার") -> "cat_health"
            lower.contains("salary") || rawText.contains("বেতন") -> "cat_salary"
            else -> if (isIncome) "cat_other_income" else "cat_other_expense"
        }

        return VoiceDraft(
            amountMinor = amountMinor,
            txType = if (isIncome) "INCOME" else "EXPENSE",
            suggestedCategoryKey = categoryKey,
            description = rawText.trim().take(120),
        )
    }
}

data class CsvParsedRow(
    val dateText: String,
    val type: String,
    val amountMinor: Long,
    val currency: String,
    val categoryName: String,
    val description: String,
    val merchant: String,
    val isDuplicate: Boolean = false,
)

object CsvImportExport {
    fun escapeCsv(value: String): String {
        val safe = value.replace("\"", "\"\"")
        return if (safe.contains(',') || safe.contains('"') || safe.contains('\n')) "\"$safe\"" else safe
    }

    fun parseCsvRows(
        rawCsv: String,
        existingSignatures: Set<String>,
        defaultCurrency: String,
    ): List<CsvParsedRow> {
        val lines = rawCsv.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return emptyList()
        val dataLines = if (lines.first().lowercase().contains("amount") || lines.first().lowercase().contains("type")) {
            lines.drop(1)
        } else {
            lines
        }
        val rows = mutableListOf<CsvParsedRow>()
        for (line in dataLines) {
            val cols = splitCsvLine(line)
            if (cols.size < 3) continue
            val dateText = cols.getOrNull(0).orEmpty()
            val rawType = cols.getOrNull(1).orEmpty().uppercase()
            val type = when {
                rawType.contains("INC") -> "INCOME"
                rawType.contains("TRANS") -> "TRANSFER"
                else -> "EXPENSE"
            }
            val amountMinor = MoneyMath.parseToMinorUnits(cols.getOrNull(2).orEmpty()) ?: continue
            if (amountMinor <= 0L) continue
            val currency = cols.getOrNull(3)?.takeIf { it.length in 3..4 }?.uppercase() ?: defaultCurrency
            val catName = cols.getOrNull(4).orEmpty().ifBlank { "Other" }
            val desc = cols.getOrNull(5).orEmpty()
            val merchant = cols.getOrNull(6).orEmpty()
            val sig = "$dateText|$type|$amountMinor|$desc"
            rows.add(
                CsvParsedRow(
                    dateText = dateText,
                    type = type,
                    amountMinor = amountMinor,
                    currency = currency,
                    categoryName = catName,
                    description = desc,
                    merchant = merchant,
                    isDuplicate = existingSignatures.contains(sig),
                )
            )
        }
        return rows
    }

    private fun splitCsvLine(line: String): List<String> {
        val out = mutableListOf<String>()
        val cur = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    cur.append('"')
                    i++
                }
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    out.add(cur.toString().trim())
                    cur.clear()
                }
                else -> cur.append(ch)
            }
            i++
        }
        out.add(cur.toString().trim())
        return out
    }
}
