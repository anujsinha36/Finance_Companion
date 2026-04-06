package com.example.financecompanion.domain.repository


import com.example.financecompanion.data.TransactionDTO
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {

    fun getTransactions(): Flow<List<TransactionDTO>>

    suspend fun addTransaction(transaction: TransactionDTO)
    suspend fun deleteTransaction(transaction: TransactionDTO)
    suspend fun updateTransaction(transaction: TransactionDTO)
}