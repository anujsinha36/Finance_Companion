package com.example.financecompanion.ui.viewmodel

import android.util.Log
import androidx.activity.result.launch
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financecompanion.data.TransactionDTO
import com.example.financecompanion.domain.repository.TransactionRepository
import com.example.financecompanion.domain.model.AllocationUiState
import com.example.financecompanion.ui.screens.TransactionType
import com.example.financecompanion.ui.theme.ChartPalette
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale.getDefault
import javax.inject.Inject
import kotlin.collections.emptyList

sealed class TransactionUiState {
    object Loading : TransactionUiState()
    data class Success(val transactions: List<TransactionDTO>) : TransactionUiState()
    data class Error(val message: String) : TransactionUiState()
}

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
): ViewModel() {

    private val _uiState = MutableStateFlow<TransactionUiState>(TransactionUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _selectedType = MutableStateFlow(TransactionType.Expense)
    val selectedType = _selectedType.asStateFlow()

    val allocationData = combine(_uiState, _selectedType) { state, type ->
        if (state is TransactionUiState.Success) {
            processAllocations(state.transactions, type)
        } else {
            emptyList()
        }
    }.stateIn(viewModelScope,
        SharingStarted.WhileSubscribed(5000), emptyList())

    fun setTransactionType(type: TransactionType) {
        _selectedType.value = type
    }

    init {
        getAllTransactions()
    }

    private fun getAllTransactions(){
        viewModelScope.launch(Dispatchers.IO) {
            transactionRepository.getTransactions().catch { error->
                _uiState.value = TransactionUiState.Error(error.message ?: "Unknown Error")
            }
                .collect { list->
                _uiState.value = TransactionUiState.Success(list)
            }

        }
    }

    private fun processAllocations(transactions: List<TransactionDTO>, type: TransactionType): List<AllocationUiState> {
        val filtered = transactions.filter { it.type == type.name }
        val total = filtered.sumOf { it.amount }
        if (total == 0.0) return emptyList()

        return filtered.groupBy { it.category }
            .mapValues { it.value.sumOf { t -> t.amount } }
            .toList()
            .sortedByDescending { it.second }
            .mapIndexed { index, (category, sum) ->
                AllocationUiState(
                    category = category,
                    amount = sum,
                    percentage = (sum / total).toFloat(),
                    color = ChartPalette.colorsList[index % ChartPalette.colorsList.size],
                    amountLabel = "₹${String.format(getDefault(), "%,.0f", sum)}"
                )
            }
    }

    fun addTransaction(amount: String, type: String, category: String, date: Long, note: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val transaction = TransactionDTO(
                amount = amount.toDoubleOrNull() ?: 0.0,
                type = type,
                category = category,
                date = date,
                note = note
            )
            try {
                transactionRepository.addTransaction(transaction)
                Log.d("TransactionViewModel", "Adding transaction: $transaction")
            }catch (e: Exception){
                Log.d("TransactionViewModel", "Error connecting with DB: $e")
                _uiState.value = TransactionUiState.Error("Failed to save: ${e.message}")
            }
        }
    }

    fun updateTransaction(id: Int, amount: String, type: String, category: String, date: Long, note: String){
        viewModelScope.launch(Dispatchers.IO) {
            val transaction = TransactionDTO(
                id = id,
                amount = amount.toDoubleOrNull() ?: 0.0,
                type = type,
                category = category,
                date = date,
                note = note
            )
            try {
                transactionRepository.updateTransaction(transaction)
                Log.d("TransactionViewModel", "Updating transaction: $transaction")
            }catch (e: Exception){
                Log.d("TransactionViewModel", "Error connecting with DB: $e")
                _uiState.value = TransactionUiState.Error("Failed to update: ${e.message}")
            }
        }
    }

    fun getTransactionById(id: Int, onResult: (TransactionDTO?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            // Assuming your repository has a getTransactionById method
            val transaction = transactionRepository.getTransactions().firstOrNull()?.find { it.id == id }
            launch(Dispatchers.Main) {
                onResult(transaction)
            }
        }
    }
    fun deleteTransaction(transaction: TransactionDTO){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                transactionRepository.deleteTransaction(transaction)
                Log.d("TransactionViewModel", "Deleting transaction: $transaction")
            }catch (e: Exception){
                Log.d("TransactionViewModel", "Error connecting with DB: $e")
                _uiState.value = TransactionUiState.Error("Failed to delete: ${e.message}")
            }
        }
    }
}