package com.example.financecompanion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.financecompanion.data.TransactionDTO
import com.example.financecompanion.domain.util.TransactionData
import com.example.financecompanion.ui.components.AppScaffold
import com.example.financecompanion.ui.components.BottomNavItem
import com.example.financecompanion.ui.components.DeleteConfirmationDialog
import com.example.financecompanion.ui.components.TransactionItem
import com.example.financecompanion.ui.theme.FinanceCompanionTheme
import com.example.financecompanion.ui.viewmodel.TransactionUiState
import com.example.financecompanion.ui.viewmodel.TransactionViewModel


@Composable
fun TransactionsScreen(
    onAddTransaction: () -> Unit = {},
    onEditTransaction: (Int) -> Unit = {},
    currentScreen: BottomNavItem = BottomNavItem.Transaction,
    onNavigate: (BottomNavItem) -> Unit,
    viewModel: TransactionViewModel = hiltViewModel()
) {
    var searchQuery by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var transactionToDelete by remember { mutableStateOf<TransactionDTO?>(null) }
    val state = viewModel.uiState.collectAsStateWithLifecycle()
    val uiState = state.value

    DeleteConfirmationDialog(
        showDialog = showDeleteDialog,
        onDismiss = { showDeleteDialog = false },
        onConfirm = {
            transactionToDelete?.let { viewModel.deleteTransaction(it) }
            showDeleteDialog = false
        }
    )

    AppScaffold(
        title = "The Ledger",
        currentScreen = currentScreen,
        onNavigate = onNavigate,
        onFabClick = onAddTransaction
    ) { innerPadding ->
        when (uiState) {
            is TransactionUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(408.dp)
                    )
                }
            }

            is TransactionUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }

            }

            is TransactionUiState.Success -> {
                val transactions = uiState.transactions
                val filtered = remember(searchQuery, transactions) {
                    if (searchQuery.isBlank()) transactions
                    else transactions.filter {
                        (it.note ?: "").contains(searchQuery, ignoreCase = true) ||
                                it.category.contains(searchQuery, ignoreCase = true)
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(innerPadding)
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                    item { TransactionsEditorialHeader(count = transactions.size) }
                    item { Spacer(modifier = Modifier.height(32.dp)) }
                    item { TransactionSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it }
                    ) }
                    item { Spacer(modifier = Modifier.height(24.dp)) }

                    if (filtered.isEmpty()){
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No transactions found",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }else{
                        itemsIndexed(
                            items = filtered,
                            key = {_, tx -> tx.id}
                        ){index, tx->
                            val isFirst = index == 0
                            val isLast = index == filtered.lastIndex

                            Box(
                                modifier = Modifier
                                    .background(
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        shape = when {
                                            isFirst && isLast -> MaterialTheme.shapes.extraLarge
                                            isFirst -> RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                                            isLast -> RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                                            else -> androidx.compose.ui.graphics.RectangleShape
                                        }
                                    )
                                    .padding(horizontal = 8.dp)
                                    .padding(
                                        top = if (isFirst) 8.dp else 0.dp,
                                        bottom = if (isLast) 8.dp else 0.dp
                                    )
                            ) {
                                Column {
                                    TransactionItem(
                                        transaction = tx,
                                        // Alternating tint logic remains the same
                                        backgroundTint = if (index % 2 == 0)
                                            MaterialTheme.colorScheme.surfaceContainerLowest
                                        else
                                            MaterialTheme.colorScheme.surfaceContainerLow,
                                        onEdit = { onEditTransaction(tx.id) },
                                        onDelete = {
                                            transactionToDelete = tx
                                            showDeleteDialog = true
                                        }
                                    )
                                    if (!isLast) {
                                        Spacer(modifier = Modifier.height(16.dp))
                                    }
                                }

                            }
                        }
                    }

                 item { Spacer(modifier = Modifier.height(8.dp)) }
                }
            }

        }
    }
}

@Composable
private fun TransactionsEditorialHeader(count: Int) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "TRANSACTION LOG",
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 14.sp,
                letterSpacing = 1.4.sp,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "History & \nActivity",
            style = MaterialTheme.typography.headlineLarge.copy(lineHeight = 44.sp),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Reviewing entries of your financial journey. Keep track of every detail.",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 22.sp
            )
        )
    }
}

@Composable
private fun TransactionSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp)
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = MaterialTheme.shapes.small
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            BasicSearchTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = "Search transactions...",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BasicSearchTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {

    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Normal
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        textStyle = MaterialTheme.typography.bodyMedium,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = MaterialTheme.colorScheme.primary
        ),
        singleLine = true,
        modifier = modifier
    )
}


@Preview(showBackground = true)
@Composable
fun TransactionsScreenPreview() {
    FinanceCompanionTheme {
        TransactionsScreen(
            onNavigate = {}
        )
    }
}
