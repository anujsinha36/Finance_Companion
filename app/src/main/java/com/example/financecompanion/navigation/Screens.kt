package com.example.financecompanion.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class Screens {
    @Serializable
    object HomeScreen: Screens()

    @Serializable
    object TransactionList: Screens()

    @Serializable
    object Goals: Screens()

    @Serializable
    object Insights: Screens()

    @Serializable
    data class AddEditTransaction(
        val id: Int = 0
    ): Screens()
}