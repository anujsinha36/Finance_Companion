package com.example.financecompanion.domain.model


data class MonthlyTrendPoint(
    val label: String,
    val value: Float,
    val amount: Double)

data class InsightsData(
    val monthlyTrend: List<MonthlyTrendPoint>,
    val trendPeriodLabel: String,
    val trendChangePercentage: Int,
    val topCategory: String,
    val topCategoryPercentage: Float,
    val highestSpendingMonthLabel: String,
    val recommendationTitle: String,
    val recommendationText: String
)
