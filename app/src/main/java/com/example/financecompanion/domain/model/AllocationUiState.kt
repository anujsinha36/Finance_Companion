package com.example.financecompanion.domain.model

import androidx.compose.ui.graphics.Color

data class AllocationUiState(
    val category: String,
    val amount: Double,
    val percentage: Float,
    val color: Color,
    val amountLabel: String
)