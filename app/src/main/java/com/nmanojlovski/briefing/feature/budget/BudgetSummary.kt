package com.nmanojlovski.briefing.feature.budget

import java.text.NumberFormat
import java.time.YearMonth
import java.util.Locale
import kotlin.math.roundToInt

// ----- Totals -----
// Plain functions without Android, so they can be unit-tested (BudgetSummaryTest).

data class MonthSummary(
    val month: YearMonth,
    val income: Long,
    val spent: Long,
    val byCategory: List<Pair<Category, Long>> // spending per category, biggest first
) {
    val balance: Long get() = income - spent
}

fun summarize(entries: List<BudgetEntry>, month: YearMonth): MonthSummary {
    val inMonth = entries.filter { it.date.startsWith(month.toString()) } // "2026-11"
    val spending = inMonth.filter { !it.isDeposit }
    return MonthSummary(
        month = month,
        income = inMonth.filter { it.isDeposit }.sumOf { it.amount },
        spent = spending.sumOf { it.amount },
        byCategory = spending
            .groupBy { it.category }
            .map { (category, list) -> category to list.sumOf { it.amount } }
            .sortedByDescending { it.second }
    )
}

// The last `count` months up to and including `end`, oldest first (for the bar chart).
fun lastMonths(entries: List<BudgetEntry>, end: YearMonth, count: Int = 6): List<MonthSummary> =
    (count - 1 downTo 0).map { summarize(entries, end.minusMonths(it.toLong())) }

// What part of `total` is `part`, in whole percent.
fun percentOf(part: Long, total: Long): Int =
    if (total == 0L) 0 else (part * 100.0 / total).roundToInt()

private val MKD_FORMAT = NumberFormat.getIntegerInstance(Locale.ENGLISH) // 12450 -> "12,450"

fun formatMkd(amount: Long): String = MKD_FORMAT.format(amount) + " MKD"
