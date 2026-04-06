package com.example.financecompanion.domain.repository

import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    fun getMonthlyBudget(): Flow<Double>
    suspend fun saveMonthlyBudget(budget: Double)
}