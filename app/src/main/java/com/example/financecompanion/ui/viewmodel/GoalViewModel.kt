package com.example.financecompanion.ui.viewmodel

import androidx.activity.result.launch
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financecompanion.domain.repository.BudgetRepository
import com.example.financecompanion.domain.repository.TransactionRepository
import com.example.financecompanion.domain.usecases.GetMonthlySpendUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class GoalUiState {
    object Loading : GoalUiState()
    data class Success(val budget: Double, val spentAmount: Double) : GoalUiState()
    data class Error(val message: String) : GoalUiState()
}

@HiltViewModel
class GoalViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository,
    private val getMonthlySpendUseCase: GetMonthlySpendUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<GoalUiState>(GoalUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _monthlyBudget = MutableStateFlow(10000.0)
    val monthlyBudget = _monthlyBudget.asStateFlow()

    private val _currentMonthSpend = MutableStateFlow(0.0)
    val currentMonthSpend = _currentMonthSpend.asStateFlow()

    init {
        loadBudgetData()
        loadSpendingData()
    }

    private fun loadBudgetData() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                budgetRepository.getMonthlyBudget().collect {
                    _monthlyBudget.value = it
                    // 2. UPDATE: Manually update the state when data arrives
                    _uiState.value = GoalUiState.Success(_monthlyBudget.value, _currentMonthSpend.value)
                }
            } catch (e: Exception) {
                // 3. ADD: Error handling
                _uiState.value = GoalUiState.Error(e.message ?: "Failed to load budget")
            }
        }
    }

    private fun loadSpendingData() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                transactionRepository.getTransactions().collect { transactions ->
                    _currentMonthSpend.value = getMonthlySpendUseCase(transactions)
                    // 4. UPDATE: Manually update the state when data arrives
                    _uiState.value = GoalUiState.Success(_monthlyBudget.value, _currentMonthSpend.value)
                }
            } catch (e: Exception) {
                _uiState.value = GoalUiState.Error(e.message ?: "Failed to load spending")
            }
        }
    }

    fun updateBudget(amount: String) {
        val budget = amount.toDoubleOrNull() ?: 0.0
        viewModelScope.launch(Dispatchers.IO) {
            budgetRepository.saveMonthlyBudget(budget)
        }
    }
}