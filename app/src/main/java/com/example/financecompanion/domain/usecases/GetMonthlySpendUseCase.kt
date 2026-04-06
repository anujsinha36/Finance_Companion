package com.example.financecompanion.domain.usecases

import android.icu.util.Calendar
import com.example.financecompanion.data.TransactionDTO
import javax.inject.Inject

class GetMonthlySpendUseCase @Inject constructor() {

    operator fun invoke(transactions: List<TransactionDTO>): Double {
        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentYear = calendar.get(Calendar.YEAR)

        return transactions
            .filter { it.type == "Expense" }
            .filter { transaction ->
                val transCal = Calendar.getInstance().apply { timeInMillis = transaction.date }
                transCal.get(Calendar.MONTH) == currentMonth &&
                        transCal.get(Calendar.YEAR) == currentYear
            }
            .sumOf { it.amount }
    }
}