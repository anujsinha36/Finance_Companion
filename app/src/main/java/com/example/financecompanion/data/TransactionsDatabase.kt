package com.example.financecompanion.data

import androidx.room.Database
import androidx.room.RoomDatabase
@Database(
    entities = [TransactionDTO::class],
    version = 1
)

abstract class TransactionsDatabase: RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
}