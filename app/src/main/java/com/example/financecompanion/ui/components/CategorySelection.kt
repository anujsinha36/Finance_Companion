package com.example.financecompanion.ui.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.financecompanion.domain.util.TransactionData
import com.example.financecompanion.ui.screens.TransactionType

@Composable
fun CategoryDropdownMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    transactionType: TransactionType,
    onCategorySelected: (String) -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.background(MaterialTheme.colorScheme.surfaceContainerLowest)
    ) {
        val currentCategories = TransactionData.transactionCategory[transactionType] ?: emptyList()

        currentCategories.forEach { catName ->
            DropdownMenuItem(
                text = { Text(catName) },
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = TransactionData.getIconForCategory(catName)),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                onClick = {
                    onCategorySelected(catName)
                    onDismiss()
                }
            )
        }
    }
}