package com.example.financecompanion.data

import com.example.financecompanion.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class TransactionRepoImpl @Inject constructor(
    private val transactionDao: TransactionDao
): TransactionRepository {

    override fun getTransactions(): Flow<List<TransactionDTO>> {
       return transactionDao.getAllTransactions()
    }

    override suspend fun addTransaction(transaction: TransactionDTO) {
        transactionDao.insert(transaction)
    }

    override suspend fun deleteTransaction(transaction: TransactionDTO) {
        transactionDao.delete(transaction)
    }

    override suspend fun updateTransaction(transaction: TransactionDTO) {
        transactionDao.update(transaction)
    }
}