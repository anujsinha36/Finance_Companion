package com.example.financecompanion.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.financecompanion.data.BudgetRepositoryImpl
import com.example.financecompanion.data.TransactionDTO
import com.example.financecompanion.data.TransactionDao
import com.example.financecompanion.data.TransactionRepoImpl
import com.example.financecompanion.data.TransactionsDatabase
import com.example.financecompanion.domain.repository.BudgetRepository
import com.example.financecompanion.domain.repository.TransactionRepository
import com.example.financecompanion.domain.usecases.GetInsightsUseCase
import com.example.financecompanion.domain.usecases.GetMonthlySpendUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun provideDatabase(
        @ApplicationContext appContext: Context
    ): TransactionsDatabase {
        val db = Room.databaseBuilder(
            context = appContext,
            klass = TransactionsDatabase::class.java,
            name = "transactions_database"
        ).build()

        return db
    }

    @Provides
    @Singleton
    fun provideTransactionDao(database: TransactionsDatabase) = database.transactionDao()

    @Provides
    @Singleton
    fun provideTransactionRepo(transactionDao: TransactionDao): TransactionRepository =
        TransactionRepoImpl(transactionDao)

    @Provides
    @Singleton
    fun provideBudgetRepository(
        @ApplicationContext context: Context
    ): BudgetRepository = BudgetRepositoryImpl(context)

    @Provides
    @Singleton
    fun provideGetMonthlySpendUseCase(): GetMonthlySpendUseCase =
        GetMonthlySpendUseCase()

    @Provides
    @Singleton
    fun provideGetInsightsUseCase(): GetInsightsUseCase =
        GetInsightsUseCase()
}

