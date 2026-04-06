package com.example.financecompanion.domain.usecases

import com.example.financecompanion.data.TransactionDTO
import com.example.financecompanion.domain.model.InsightsData
import com.example.financecompanion.domain.model.MonthlyTrendPoint
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

class GetInsightsUseCase @Inject constructor() {
    operator fun invoke(
        transactions: List<TransactionDTO>,
        trendOffset: Int,
        spendMonthOffset: Int
    ): InsightsData {
        val expenses = transactions.filter { it.type == "Expense" }
        val mandatoryCategories = listOf("Utilities", "Bills", "Utility & Bills", "Rent")

        // --- 1. Monthly Trend Logic (Fixed 6-month window) ---
        val trendPoints = mutableListOf<MonthlyTrendPoint>()
        val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())

        for (i in 5 downTo 0) {
            val cal = Calendar.getInstance().apply { add(Calendar.MONTH, trendOffset - i) }
            val month = cal.get(Calendar.MONTH)
            val year = cal.get(Calendar.YEAR)

            val total = expenses.filter {
                val tCal = Calendar.getInstance().apply { timeInMillis = it.date }
                tCal.get(Calendar.MONTH) == month && tCal.get(Calendar.YEAR) == year
            }.sumOf { it.amount }

            trendPoints.add(MonthlyTrendPoint(monthFormat.format(cal.time), 0f, total))
        }

        val maxAmount = trendPoints.maxOfOrNull { it.amount }?.coerceAtLeast(1.0) ?: 1.0
        val finalTrend = trendPoints.map { it.copy(value = (it.amount / maxAmount).toFloat()) }

        val startYear = Calendar.getInstance().apply {
            add(Calendar.MONTH, trendOffset - 5)
        }.get(Calendar.YEAR)

        val endYear = Calendar.getInstance().apply {
            add(Calendar.MONTH, trendOffset)
        }.get(Calendar.YEAR)

        val trendPeriodLabel = if (startYear == endYear) {
            "$startYear"
        } else {
            "$startYear - $endYear"
        }

        // Trend change calculation (Current vs Previous)
        val currentVal = finalTrend.last().amount
        val prevVal = if (finalTrend.size > 1) finalTrend[finalTrend.size - 2].amount else 0.0
        val change = if (prevVal > 0) (((currentVal - prevVal) / prevVal) * 100).toInt().coerceAtMost(100) else 0

        // --- 2. Top Category Logic ---
        val spendCal = Calendar.getInstance().apply { add(Calendar.MONTH, spendMonthOffset) }
        val monthExpenses = expenses.filter {
            val tCal = Calendar.getInstance().apply { timeInMillis = it.date }
            tCal.get(Calendar.MONTH) == spendCal.get(Calendar.MONTH) &&
                    tCal.get(Calendar.YEAR) == spendCal.get(Calendar.YEAR)
        }
        val totalSpent = monthExpenses.sumOf { it.amount }
        val topCat = monthExpenses
//            .filter { it.category !in mandatoryCategories }
            .groupBy { it.category }
            .mapValues { it.value.sumOf { t -> t.amount } }
            .maxByOrNull { it.value }

        // --- 3. Habit Detection (Note Grouping) ---
        val habitNote = expenses.filter { !it.note.isNullOrBlank() }
            .groupBy { it.note?.trim()?.lowercase(Locale.getDefault()) ?: "" }
            .maxByOrNull { it.value.size }

        val rec = if (habitNote != null && habitNote.value.size > 1) {
            val noteText = habitNote.value.first().note
            "Habit Detected" to "You've recorded '$noteText' ${habitNote.value.size} times. Reducing this could save you significant funds."
        } else {
            "Focus Area" to "Add notes to your expenses to unlock personalized habit insights."
        }

        return InsightsData(
            monthlyTrend = finalTrend,
            trendPeriodLabel = trendPeriodLabel,
            trendChangePercentage = change,
            topCategory = topCat?.key ?: "None",
            topCategoryPercentage = if (totalSpent > 0) ((topCat?.value ?: 0.0) / totalSpent).toFloat() else 0f,
            highestSpendingMonthLabel = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(spendCal.time),
            recommendationTitle = rec.first,
            recommendationText = rec.second
        )
    }
}