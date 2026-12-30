package com.zakiahasan.hisab

import com.zakiahasan.hisab.core.CsvImportExport
import com.zakiahasan.hisab.core.ExpressionEvaluator
import com.zakiahasan.hisab.core.MoneyMath
import com.zakiahasan.hisab.core.SafeToSpendEngine
import com.zakiahasan.hisab.core.SharedExpense
import com.zakiahasan.hisab.core.SmartSettlementEngine
import com.zakiahasan.hisab.core.VoiceDraftParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HisabCoreEnginesTest {

    @Test
    fun formatBdtSouthAsianGroupingAndBanglaDigits() {
        assertEquals("৳1,25,000", MoneyMath.formatMoney(12500000L, "BDT", useBanglaDigits = false))
        assertEquals("৳১,২৫,০০০", MoneyMath.formatMoney(12500000L, "BDT", useBanglaDigits = true))
        assertEquals("৳ ••••", MoneyMath.formatMoney(50000L, "BDT", privacyMasked = true))
    }

    @Test
    fun expressionEvaluatorUsesExactMinorUnits() {
        assertEquals(29000L, ExpressionEvaluator.evaluateToMinor("120+85*2"))
        assertEquals(25050L, ExpressionEvaluator.evaluateToMinor("২৫০.৫০"))
        assertEquals(15000L, ExpressionEvaluator.evaluateToMinor("(100+200)/2"))
    }

    @Test
    fun safeToSpendCalculationIsTransparentAndNonNegative() {
        val bd = SafeToSpendEngine.calculate(
            liquidBalanceMinor = 1000000L, // 10,000
            upcomingBillsMinor = 200000L,  // 2,000
            savingsReserveMinor = 100000L, // 1,000
            overallBudgetRemainingMinor = null,
        )
        assertTrue(bd.daysRemaining >= 1)
        assertEquals(700000L / bd.daysRemaining, bd.safePerDayMinor)
    }

    @Test
    fun voiceDraftParserHandlesBanglaAndEnglish() {
        val bn = VoiceDraftParser.parse("আজকে খাবারের জন্য ২৫০ টাকা খরচ।")
        assertEquals(25000L, bn.amountMinor)
        assertEquals("EXPENSE", bn.txType)
        assertEquals("cat_food", bn.suggestedCategoryKey)

        val en = VoiceDraftParser.parse("received 45000 salary")
        assertEquals(4500000L, en.amountMinor)
        assertEquals("INCOME", en.txType)
        assertEquals("cat_salary", en.suggestedCategoryKey)
    }

    @Test
    fun smartSettlementBalancesGroupToExactZero() {
        val expenses = listOf(
            SharedExpense("1", "Dinner", "Edgar", 90000L, listOf("Edgar", "Rafi", "Nadia")),
            SharedExpense("2", "Cab", "Rafi", 30000L, listOf("Edgar", "Rafi", "Nadia")),
        )
        val transfers = SmartSettlementEngine.calculate(expenses)
        assertTrue(transfers.isNotEmpty())
        val nadiaPaid = transfers.filter { it.from == "Nadia" }.sumOf { it.amountMinor }
        assertEquals(40000L, nadiaPaid)
        val edgarReceived = transfers.filter { it.to == "Edgar" }.sumOf { it.amountMinor }
        assertEquals(50000L, edgarReceived)
    }

    @Test
    fun csvParserDetectsDuplicates() {
        val csv = """
            Date,Type,Amount,Currency,Category,Description,Merchant
            2026-12-25,EXPENSE,250,BDT,Food,Lunch,Kitchen
            2026-12-25,INCOME,1500,BDT,Freelance,Design,Client
        """.trimIndent()
        val existing = setOf("2026-12-25|EXPENSE|25000|Lunch")
        val rows = CsvImportExport.parseCsvRows(csv, existing, "BDT")
        assertEquals(2, rows.size)
        assertTrue(rows[0].isDuplicate)
        assertNotNull(rows[1])
        assertEquals(150000L, rows[1].amountMinor)
    }
}
