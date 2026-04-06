package com.example.financecompanion.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import java.util.Date
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import java.util.Locale
import com.example.financecompanion.domain.util.TransactionData
import com.example.financecompanion.ui.components.AppScaffold
import com.example.financecompanion.ui.components.CategoryDropdownMenu
import com.example.financecompanion.ui.components.TransactionDateSelection
import com.example.financecompanion.ui.theme.FinanceCompanionTheme
import com.example.financecompanion.ui.theme.PrimaryDim
import com.example.financecompanion.ui.viewmodel.TransactionViewModel
import java.text.SimpleDateFormat


enum class TransactionType { Expense, Income }

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionScreen(
    transactionId: Int = 0,
    isEditMode: Boolean = false,
    initialAmount: String = "",
    initialType: TransactionType = TransactionType.Expense,
    initialCategory: String = "Select",
    initialNote: String = "",
    onBack: () -> Unit = {},
    onSaveSuccess: () -> Unit = {},
    viewModel: TransactionViewModel = hiltViewModel()
) {
    var amount by remember { mutableStateOf(initialAmount) }
    var type by remember { mutableStateOf(initialType) }
    var category by remember { mutableStateOf(initialCategory) }
    var date by remember { mutableStateOf(System.currentTimeMillis()) }
    var note by remember { mutableStateOf(initialNote) }
    var showCategoryDropdown by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    val isFormValid = remember(amount, category) {
        val amountValue = amount.toDoubleOrNull() ?: 0.0
        amountValue > 0.0 && category != "Select" && category.isNotBlank()
    }

    TransactionDateSelection(
        state = datePickerState,
        isOpen = showDatePicker,
        onDismiss = { showDatePicker = false },
        onConfirm = { date = it }
    )

    LaunchedEffect(transactionId) {
        if (isEditMode) {
            viewModel.getTransactionById(transactionId) { selectedTransaction ->
                selectedTransaction?.let {
                    amount = it.amount.toString()
                    type =
                        if (it.type == "Expense") TransactionType.Expense else TransactionType.Income
                    category = it.category
                    date = it.date
                    note = it.note ?: ""
                }
            }
        }
    }

    AppScaffold(
        title = if (isEditMode) "Edit Transaction" else "Add Transaction",
        showBack = true,
        onBack = onBack,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())

            ) {
                // Amount Input
                AmountHeroSection(
                    amount = amount,
                    onAmountChange = { amount = it },
                    currencySymbol = "₹"
                )

                Spacer(modifier = Modifier.height(24.dp))

                //  Expense / Income Toggle
                TypeToggleRow(
                    selected = type,
                    onSelect = {
                        type = it
                        category = "Select"
                    },
                    modifier = Modifier.padding(horizontal = 24.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Bento-style Form Grid
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box() {
                        // Category card
                        CategoryCard(
                            category = category,
                            onCategoryClick = {
                                showCategoryDropdown = true
                            }
                        )
                        CategoryDropdownMenu(
                            expanded = showCategoryDropdown,
                            onDismiss = { showCategoryDropdown = false },
                            transactionType = type,
                            onCategorySelected = { category = it }

                        )
                    }

                    // Date card (Time removed per spec)
                    DateCard(
                        date = SimpleDateFormat(
                            "MMM d, yyyy",
                            Locale.getDefault()
                        ).format(Date(date)),
                        onDateClick = { showDatePicker = true }
                    )

                    // Notes field
                    NotesCard(
                        note = note,
                        onNoteChange = { note = it }
                    )
                }
            }
            SaveTransactionButton(
                isEditMode = isEditMode,
                enabled = isFormValid,
                onClick = {
                    if (isFormValid) {
                        if (isEditMode) {
                            viewModel.updateTransaction(
                                id = transactionId,
                                amount = amount,
                                type = type.name,
                                category = category,
                                date = date,
                                note = note
                            )
                        } else {
                            viewModel.addTransaction(amount, type.name, category, date, note)
                        }
                        onBack()
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 24.dp, vertical = 24.dp)
            )
        }

    }
}


@Composable
private fun AmountHeroSection(
    amount: String,
    onAmountChange: (String) -> Unit,
    currencySymbol: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        // Label
        Text(
            text = "Transaction Amount",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 32.dp, bottom = 8.dp)
        )

        // Amount input row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Currency symbol
            Text(
                text = currencySymbol,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 40.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(8.dp))

            // Minimal amount text field
            TextField(
                value = amount,
                onValueChange = { v ->
                    // Allow only digits and single decimal
                    if (v.isEmpty() || v.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                        onAmountChange(v)
                    }
                },
                placeholder = {
                    Text(
                        "0.00",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.4f)

                    )
                },
                textStyle = MaterialTheme.typography.displayLarge,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}


@Composable
private fun TypeToggleRow(
    selected: TransactionType,
    onSelect: (TransactionType) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceContainerLow,
                MaterialTheme.shapes.extraLarge
            )
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        TransactionType.entries.forEach { t ->
            val isSelected = t == selected
            // olors based on selection and type
            val backgroundColor = when {
                !isSelected -> Color.Transparent
                t == TransactionType.Expense -> MaterialTheme.colorScheme.tertiary
                else -> MaterialTheme.colorScheme.secondary.copy(0.65f)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(backgroundColor)
                    .clickable { onSelect(t) }
            ) {
                Text(
                    text = t.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}


@Composable
private fun CategoryCard(
    category: String,
    onCategoryClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceContainerLowest,
                MaterialTheme.shapes.extraLarge
            )
            .padding(24.dp)
    ) {
        // Form label
        Text(
            text = "Category",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Category selector row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onCategoryClick),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Category icon badge
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                            MaterialTheme.shapes.medium
                        )
                ) {
                    Icon(
                        painter = painterResource(TransactionData.getIconForCategory(category)),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),

                        )
                }

                // Only heading text per spec – no subtitle
                Text(
                    text = category,
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 16.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = "Choose category",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}


@Composable
private fun DateCard(
    date: String,
    onDateClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceContainerLowest,
                MaterialTheme.shapes.extraLarge
            )
            .padding(24.dp)
    ) {
        Column {
            // Form label
            Text(
                text = "Date",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.clickable(onClick = onDateClick),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = date,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 18.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}


@Composable
private fun NotesCard(
    note: String,
    onNoteChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceContainerLowest,
                MaterialTheme.shapes.extraLarge
            )
            .padding(24.dp)
    ) {
        Text(
            text = "Add Note",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(18.dp)
                    .padding(top = 4.dp)
            )
            TextField(
                value = note,
                onValueChange = onNoteChange,
                placeholder = {
                    Text(
                        "Write a description...",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Normal
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                textStyle = MaterialTheme.typography.bodyMedium,
                minLines = 3,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}


@Composable
private fun SaveTransactionButton(
    isEditMode: Boolean,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {

    val containerColor = if (enabled) {
        Brush.linearGradient(
            colors = listOf(MaterialTheme.colorScheme.primary, PrimaryDim)
        )
    } else {

        SolidColor(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
    }

    val contentColor = if (enabled) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    }

    Box(modifier = modifier) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(RoundedCornerShape(50))
                .background(containerColor)
                // UPDATE: Add 'enabled' parameter to clickable
                .clickable(enabled = enabled, onClick = onClick)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = if (isEditMode) Icons.Outlined.Check else Icons.Outlined.Add,
                    contentDescription = null,
                    tint = contentColor, // Use dynamic color
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isEditMode) "Update Transaction" else "Save Transaction",
                    style = MaterialTheme.typography.headlineSmall,
                    color = contentColor // Use dynamic color
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
fun AddEditTransactionScreenPreview() {
    FinanceCompanionTheme {
        AddEditTransactionScreen()
    }
}

//@Preview(showBackground = true)
//@Composable
//fun EditTransactionScreenPreview() {
//    FinanceCompanionTheme {
//        AddEditTransaction(
//            isEditMode = true,
//            initialAmount = "124.50",
//            initialType = TransactionType.Expense,
//            initialCategory = "Dining & Food",
//            initialDate = "Apr 2, 2025",
//            initialNote = "Dinner with the team at Foundry Kitchen."
//        )
//    }
//}
