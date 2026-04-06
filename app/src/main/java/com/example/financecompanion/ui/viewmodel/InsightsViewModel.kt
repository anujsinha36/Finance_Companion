package com.example.financecompanion.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financecompanion.domain.model.InsightsData
import com.example.financecompanion.domain.repository.TransactionRepository
import com.example.financecompanion.domain.usecases.GetInsightsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class InsightsUiState {
    object Loading : InsightsUiState()
    data class Success(val data: InsightsData) : InsightsUiState()
    data class Error(val message: String) : InsightsUiState()
}


@HiltViewModel
class InsightsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val getInsightsUseCase: GetInsightsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<InsightsUiState>(InsightsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _trendOffset = MutableStateFlow(0)
    val trendOffset = _trendOffset.asStateFlow()
    private val _spendOffset = MutableStateFlow(0)
    val spendOffset = _spendOffset.asStateFlow()

    init {
        loadInsights()
    }

    private fun loadInsights() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                combine(
                    transactionRepository.getTransactions(),
                    _trendOffset,
                    _spendOffset
                ) { transactions, trendOffset, spendOffset ->
                    getInsightsUseCase(transactions, trendOffset, spendOffset)
                }.collect { insights ->
                    _uiState.value = InsightsUiState.Success(insights)
                }
            } catch (e: Exception) {
                _uiState.value = InsightsUiState.Error(e.message ?: "An unexpected error occurred")
            }
        }
    }


    fun moveTrend(point: Int) {
        _trendOffset.value += point
    }

    fun moveSpendMonth(point: Int) {
        _spendOffset.value += point
    }
}