package com.example.financecompanion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.financecompanion.ui.components.AppScaffold
import com.example.financecompanion.ui.components.BottomNavItem
import com.example.financecompanion.ui.theme.ChartPalette
import com.example.financecompanion.ui.theme.FinanceCompanionTheme
import com.example.financecompanion.ui.viewmodel.GoalUiState
import com.example.financecompanion.ui.viewmodel.GoalViewModel

@Composable
fun GoalsScreen(
    currentScreen: BottomNavItem = BottomNavItem.Goals,
    onNavigate: (BottomNavItem)-> Unit,
    viewModel: GoalViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
//    val budget by viewModel.monthlyBudget.collectAsState()
//    val spentAmount by viewModel.currentMonthSpend.collectAsState()
//
//    val progressFraction = if (budget > 0) (spentAmount / budget).toFloat() else 0f
//    val remaining = (budget - spentAmount).coerceAtLeast(0.0)

    AppScaffold(
        title = "The Ledger",
        currentScreen = currentScreen,
        onNavigate = onNavigate,
        ) {innerPadding->
        when (val uiState = state) {
            is GoalUiState.Loading -> {
                Box(
                    Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is GoalUiState.Error -> {
                Box(
                    Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Error: ${uiState.message}",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            is GoalUiState.Success -> {
                val budget = uiState.budget
                val spentAmount = uiState.spentAmount
                val progressFraction = if (budget > 0) (spentAmount / budget).toFloat() else 0f
                val remaining = (budget - spentAmount).coerceAtLeast(0.0)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(40.dp)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))


                    GoalsEditorialHeader(progressFraction, remaining)


                    MonthlyGoalSection(
                        budgetValue = budget.toInt().toString(),
                        spentAmount = spentAmount,
                        totalBudget = budget,
                        progressFraction = progressFraction,
                        onBudgetChange = { viewModel.updateBudget(it) }
                    )


                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun GoalsEditorialHeader(
    progressFraction: Float,
    remaining: Double
) {
    val percentage = (progressFraction * 100).toInt()

    val (insightText, insightColor) = when {
        progressFraction >= 1f -> {
            "You have exceeded your monthly budget. Consider reviewing your recent transactions." to MaterialTheme.colorScheme.tertiary
        }
        progressFraction >= 0.75f -> {
            "You've used $percentage% of your budget. You're approaching your limit soon." to Color(0xFFF57C00) // Warning Orange
        }
        else -> {
            "You have ₹${String.format("%,.0f", remaining)} left for the month. Great job staying within limits." to MaterialTheme.colorScheme.onSurfaceVariant
        }
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "BUDGET TRACKER",
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 14.sp,
                letterSpacing = 1.4.sp,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "Monthly Spending\nPulse",
            style = MaterialTheme.typography.headlineLarge.copy(lineHeight = 44.sp),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = insightText,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                color = insightColor,
                lineHeight = 22.sp
            )
        )
    }
}

@Composable
private fun MonthlyGoalSection(
    budgetValue: String,
    spentAmount: Double,
    totalBudget: Double,
    progressFraction: Float,
    onBudgetChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceContainerLow,
                MaterialTheme.shapes.extraLarge
            )
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Monthly saving goal input
        GoalInputField(
            value = budgetValue,
            onValueChange = onBudgetChange
        )

        // Progress insight card (sits inside as Layer 2)
        ProgressInsightCard(
            spentAmount = "₹${String.format("%,.0f", spentAmount)}",
            goalAmount  = "₹${String.format("%,.0f", totalBudget)}",
            progressFraction = progressFraction,
            insight = when {
                progressFraction >= 1f -> "Budget exceeded. Adjust your spending habits."
                progressFraction >= 0.75f -> "Warning: Budget limit is close."
                else -> "You're on track to stay within your budget."}
        )
    }
}

@Composable
private fun GoalInputField(
    value: String,
    onValueChange: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Monthly Spending Budget",
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "₹",
                style = MaterialTheme.typography.headlineLarge.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 32.sp
                )
            )
            Spacer(modifier = Modifier.width(4.dp))
            TextField(
                value = value,
                onValueChange = { v ->
                    if (v.isEmpty() || v.matches(Regex("^\\d*$"))) onValueChange(v)
                },
                textStyle = MaterialTheme.typography.headlineLarge.copy(fontSize = 32.sp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor   = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor   = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor             = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ProgressInsightCard(
    spentAmount: String,
    goalAmount: String,
    progressFraction: Float,
    insight: String
) {
    val percentage = (progressFraction * 100).toInt().coerceAtMost(100)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = MaterialTheme.shapes.extraLarge,
                ambientColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
            )
            .background(
                MaterialTheme.colorScheme.surfaceContainerLowest,
                MaterialTheme.shapes.extraLarge
            )
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Saved vs goal header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = "spent",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$spentAmount ($percentage%)",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "of $goalAmount",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Progress bar
        GoalProgressBar(progressFraction = progressFraction)

        // Insight chip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                    RoundedCornerShape(12.dp)
                )
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowUp,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = insight,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            )
        }
    }
}

@Composable
private fun GoalProgressBar(
    progressFraction: Float,) {
    val barColor = when {
        progressFraction >= 1f -> MaterialTheme.colorScheme.tertiary
        progressFraction >= 0.75f -> ChartPalette.colorsList.get(2)
        else -> ChartPalette.colorsList.get(3)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .background(
                MaterialTheme.colorScheme.surfaceContainerLow,
                RoundedCornerShape(4.dp)
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(color = barColor
                , shape = RoundedCornerShape(4.dp)
                )
        )
    }
}


@Preview
@Composable
fun PreviewGoalsScreen(){
    FinanceCompanionTheme() {
        GoalsScreen(
            onNavigate = {}
        )
    }
}