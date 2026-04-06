package com.example.financecompanion.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import java.util.Locale
import java.text.NumberFormat
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.financecompanion.data.TransactionDTO
import com.example.financecompanion.ui.components.AllocationItem
import com.example.financecompanion.ui.components.AppScaffold
import com.example.financecompanion.ui.components.BottomNavItem
import com.example.financecompanion.ui.components.TransactionItem
import com.example.financecompanion.ui.model.AllocationUiState
import com.example.financecompanion.ui.theme.FinanceCompanionTheme
import com.example.financecompanion.ui.theme.ManropeFamily
import com.example.financecompanion.ui.viewmodel.TransactionUiState
import com.example.financecompanion.ui.viewmodel.TransactionViewModel


@Composable
fun HomeDashboardScreen(
    onAddTransaction: () -> Unit = {},
    onViewAllTransactions: () -> Unit = {},
    onNavigate: (BottomNavItem) -> Unit,
    currentScreen: BottomNavItem = BottomNavItem.Home,
    viewModel: TransactionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val allocationData by viewModel.allocationData.collectAsState()
    val selectedType by viewModel.selectedType.collectAsState()
    AppScaffold(
        title = "The Ledger",
        currentScreen = currentScreen,
        onFabClick = onAddTransaction,
        onNavigate = onNavigate
    ) {innerPadding->
        // Scrollable content with top/bottom padding for bars
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(40.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            when (val state = uiState) {
                is TransactionUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }
                is TransactionUiState.Success -> {
                    val transactions = state.transactions

                    val totalIncome = transactions.filter { it.type == "Income" }.sumOf { it.amount }
                    val totalExpense = transactions.filter { it.type == "Expense" }.sumOf { it.amount }
                    val netWorth = totalIncome - totalExpense

                    NetWorthHeroSection(
                        netWorth = netWorth,
                        income = totalIncome,
                        expense = totalExpense
                    )

                    OverviewCard(
                        allocations = allocationData,
                        selectedType = selectedType,
                        onTypeChange = { viewModel.setTransactionType(it) }
                    )

                    // Passing latest 3 transactions to the recent section
                    RecentTransactionSection(
                        onViewAll = {onNavigate(BottomNavItem.Transaction)},
                        recentTransactions = transactions.sortedByDescending { it.date }.take(3)
                                        )
                }
                is TransactionUiState.Error -> {
                    Text(
                        text = "Error: ${state.message}",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

    }
}


@Composable
private fun NetWorthHeroSection(
    netWorth: Double,
    income: Double,
    expense: Double
) {
    val indianLocale = Locale("en", "IN")
    val indianFormatter = NumberFormat.getNumberInstance(indianLocale).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    fun Double.format() = indianFormatter.format(Math.abs(this)).split(".")
    
    val netValue = netWorth.format()
    val netInt = if (netWorth < 0) "-${netValue[0]}" else netValue[0]
    val netDec = netValue[1]

    val summaryFormatter = NumberFormat.getNumberInstance(indianLocale).apply {
        maximumFractionDigits = 0
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Overline label
        Text(
            text = "CURRENT NET WORTH",
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Large balance display with primary decimal highlight
        Text(
            text = buildAnnotatedString {
                val displayStyle = MaterialTheme.typography.displayLarge
                withStyle(
                    displayStyle.toSpanStyle().copy(
                        color = MaterialTheme.colorScheme.onSurface
                    )
                ) { append("₹$netInt") }
                withStyle(
                    displayStyle.toSpanStyle().copy(
                        color = MaterialTheme.colorScheme.primary
                    )
                ) { append(".$netDec") }
            },
            textAlign = TextAlign.Center
        )

        // Balance cards row (intentional asymmetry from design)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BalanceSummaryCard(
                label = "TOTAL\nINCOME",
                amount = "+₹${summaryFormatter.format(income)}",
                amountColor = MaterialTheme.colorScheme.secondary,
                icon = Icons.Outlined.KeyboardArrowUp,
                modifier = Modifier.weight(1f)
            )
            BalanceSummaryCard(
                label = "TOTAL\nSPEND",
                amount = "-₹${summaryFormatter.format(expense)}",
                amountColor = MaterialTheme.colorScheme.tertiary,
                icon = Icons.Outlined.KeyboardArrowDown,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BalanceSummaryCard(
    label: String,
    amount: String,
    amountColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(148.dp)
            .background(
                MaterialTheme.colorScheme.surfaceContainerLow,
                MaterialTheme.shapes.small
            )
            .padding(24.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .size(15.dp)
                .align(Alignment.TopStart)
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )
            Text(
                text = amount,
                style = MaterialTheme.typography.titleLarge.copy(color = amountColor, fontSize = 20.sp)
            )
        }
    }
}

@Composable
private fun OverviewCard(
    allocations: List<AllocationUiState>,
    selectedType: TransactionType,
    onTypeChange: (TransactionType) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = MaterialTheme.shapes.extraLarge,
                ambientColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                spotColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
            ),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Overview", style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    TransactionType.entries.forEach { type ->
                        TextButton(onClick = { onTypeChange(type) }) {
                            Text(
                                text = type.name.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selectedType == type) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
            if (allocations.isEmpty()) {
                // Handle empty state
                Box(Modifier
                    .fillMaxWidth()
                    .height(200.dp), contentAlignment = Alignment.Center) {
                    Text("No data for ${selectedType.name}", style = MaterialTheme.typography.bodyMedium)
                }
            }
            else{
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(192.dp)) {
                        DonutChart(allocations = allocations)

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${selectedType.name.uppercase()} %",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        allocations.forEach { item ->
                            AllocationItem(
                                label = item.category,
                                value = "${(item.percentage * 100).toInt()}%",
                                color = item.color
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DonutChart(allocations: List<AllocationUiState>) {
    val colorScheme = MaterialTheme.colorScheme
    Canvas(modifier = Modifier.fillMaxSize()) {
        val strokeWidth = 28.dp.toPx()
        val radius = (size.minDimension - strokeWidth) / 2
        val center = Offset(size.width / 2, size.height / 2)

        drawCircle(
            color = colorScheme.surfaceContainerLow,
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth)
        )

        var startAngle = -90f // Start from the top
        allocations.forEach { item ->
            val sweepAngle = item.percentage * 360f
            drawArc(
                color = item.color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            startAngle += sweepAngle
        }
    }
}

@Composable
private fun RecentTransactionSection(
    onViewAll: () -> Unit,
    recentTransactions: List<TransactionDTO>) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Recent Transactions", style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface)
            TextButton(onClick = onViewAll, contentPadding = PaddingValues(0.dp)) {
                Text(
                    text = "View All",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            recentTransactions.forEach { transaction ->
                TransactionItem(
                    transaction = transaction,
                    backgroundTint = MaterialTheme.colorScheme.surfaceContainerLow
                )
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun PreviewHomeDashboard() {
    FinanceCompanionTheme {
        HomeDashboardScreen(onNavigate = {})
    }
}
