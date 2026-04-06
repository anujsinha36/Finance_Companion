package com.example.financecompanion.domain.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.financecompanion.R
import com.example.financecompanion.ui.screens.TransactionType


object TransactionData {

    val transactionCategory = mapOf(
        TransactionType.Income to listOf("Salary", "Stipend", "Coupons", "Awards", "Lottery"),
        TransactionType.Expense to listOf("Dining & Food", "Travel", "Entertainment", "Utility & Bills", "Shopping")
    )
    val CategoryIcons = mapOf(
        // Income
        "Salary" to R.drawable.outline_money_24,
        "Stipend" to R.drawable.outline_school_24,
        "Coupons" to R.drawable.outline_percent_discount_24,
        "Awards" to R.drawable.outline_award_star_24,
        "Lottery" to R.drawable.outline_money_bag_24,
        // Expense
        "Dining & Food" to R.drawable.outline_restaurant_24,
        "Travel" to R.drawable.outline_travel_luggage_and_bags_24,
        "Shopping" to R.drawable.outline_shopping_cart_24,
        "Utility & Bills" to R.drawable.outline_in_home_mode_24,
        "Entertainment" to R.drawable.outline_movie_speaker_24
    )

    fun getIconForCategory(category: String): Int {
        return (CategoryIcons[category] ?: R.drawable.outline_category_search_24) // Fallback icon
    }
}