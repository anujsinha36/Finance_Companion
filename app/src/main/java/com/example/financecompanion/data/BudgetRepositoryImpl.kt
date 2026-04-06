package com.example.financecompanion.data

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.financecompanion.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject


private val Context.dataStore by preferencesDataStore(name = "budget_settings")

class BudgetRepositoryImpl @Inject constructor(
    private val context: Context
): BudgetRepository {

    private val BUDGET_KEY = doublePreferencesKey("monthly_spend_budget")

    override fun getMonthlyBudget(): Flow<Double> {
        return context.dataStore.data.map { preferences ->
            preferences[BUDGET_KEY] ?: 10000.00
        }
    }

    override suspend fun saveMonthlyBudget(budget: Double) {
        context.dataStore.edit { preferences ->
            preferences[BUDGET_KEY] = budget
        }
    }
}