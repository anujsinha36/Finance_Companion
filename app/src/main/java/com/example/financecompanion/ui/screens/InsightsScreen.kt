package com.example.financecompanion.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.financecompanion.domain.model.InsightsData
import com.example.financecompanion.ui.components.AppScaffold
import com.example.financecompanion.ui.components.BottomNavItem
import com.example.financecompanion.ui.theme.ChartPalette
import com.example.financecompanion.ui.theme.FinanceCompanionTheme
import com.example.financecompanion.ui.viewmodel.InsightsUiState
import com.example.financecompanion.ui.viewmodel.InsightsViewModel


@Composable
fun InsightsScreen(
    currentScreen: BottomNavItem = BottomNavItem.Insights,
    onNavigate: (BottomNavItem)-> Unit,
    viewModel: InsightsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val trendOffset by viewModel.trendOffset.collectAsState()
    val spendOffset by viewModel.spendOffset.collectAsState()


    AppScaffold(
        title = "The Ledger",
        currentScreen = currentScreen,
        onNavigate = onNavigate
    ) {innerPadding->
        when (val state = uiState) {
            is InsightsUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            is InsightsUiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                }
            }

            is InsightsUiState.Success -> {
                val data = state.data
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    InsightsEditorialHeader(
                        change = data.trendChangePercentage
                    )

                    MonthlyTrendCard(
                        data = data,
                        onPrev = { viewModel.moveTrend(-1) },
                        onNext = { viewModel.moveTrend(1) },
                        nextEnabled = trendOffset < 0
                    )

                    HighestSpendingCard(
                        data = data,
                        onPrev = { viewModel.moveSpendMonth(-1) },
                        onNext = { viewModel.moveSpendMonth(1) },
                        nextEnabled = spendOffset < 0
                    )

                    FocusRecommendationCard(
                        title = data.recommendationTitle,
                        text = data.recommendationText
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Editorial Header
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun InsightsEditorialHeader(
    change: Int
) {
    val message = if (change <= 0)
        "Your spending velocity is ${Math.abs(change)}% lower than last month. Keep the ritual."
    else
        "Spending is up by $change% this period. Review your top categories below."
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "PERFORMANCE REVIEW",
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 14.sp,
                letterSpacing = 1.4.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "Financial\nMomentum",
            style = MaterialTheme.typography.headlineLarge.copy(lineHeight = 44.sp),
            lineHeight = 44.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 22.sp
            )
        )
    }
}


@Composable
private fun MonthlyTrendCard(
    data: InsightsData,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    nextEnabled: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = MaterialTheme.shapes.extraLarge,
                ambientColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
            )
            .background(
                MaterialTheme.colorScheme.surfaceContainerLowest,
                MaterialTheme.shapes.extraLarge
            )
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Monthly Trend", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Activity for ${data.trendPeriodLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row {
                IconButton(onClick = onPrev)
                {
                    Icon(
                        Icons.Outlined.KeyboardArrowLeft,
                        "Previous"
                    )
                }
                IconButton(onClick = onNext, enabled = nextEnabled)
                {
                    Icon(
                        Icons.Outlined.KeyboardArrowRight,
                        "Next"
                    )
                }
            }
        }

        // Sparkline chart
        SparklineBarChart(
            data = data.monthlyTrend.map { it.value },
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        )

        // Month labels
        Row(
            modifier = Modifier.fillMaxWidth(),
        ) {
            data.monthlyTrend.forEach { point ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ){
                    Text(point.label,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp))
                }
            }
        }
    }
    }

@Composable
private fun SparklineBarChart(
    data: List<Float>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val count   = data.size
        val w       = size.width
        val h       = size.height
        val bw      = (w / count) * 0.65f
        val gap     = (w / count) * 0.35f
        val maxVal  = data.maxOrNull() ?: 1f

        data.forEachIndexed { i, v ->
            val frac = if (maxVal > 0f) v / maxVal else 0f
            val bh   = frac * h
            val x    = i * (bw + gap) + gap / 2
            val y    = h - bh
            val isMax = v == maxVal

            // Base fill
            drawRoundRect(
                color  = ChartPalette.colorsList.get(0).copy(alpha = 0.6f),
                topLeft = Offset(x, y),
                size    = Size(bw, bh),
                cornerRadius = CornerRadius(6.dp.toPx())
            )
            // Highlight tallest bar
            if (isMax) {
                drawRoundRect(
                    color  = ChartPalette.colorsList.get(0),
                    topLeft = Offset(x, y),
                    size    = Size(bw, bh),
                    cornerRadius = CornerRadius(6.dp.toPx())
                )
                // Tooltip dot
                drawCircle(
                    color  = ChartPalette.colorsList.get(1),
                    radius = 6.dp.toPx(),
                    center = Offset(x + bw / 2, y - 12.dp.toPx())
                )
                drawCircle(
                    color  = ChartPalette.colorsList.get(1),
                    radius = 4.dp.toPx(),
                    center = Offset(x + bw / 2, y - 12.dp.toPx())
                )
            }
        }

        // Baseline
        drawLine(
            color       = ChartPalette.colorsList.get(5),
            start       = Offset(0f, h),
            end         = Offset(w, h),
            strokeWidth = 2.dp.toPx()
        )
    }
}

@Composable
private fun HighestSpendingCard(
    data: InsightsData,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    nextEnabled: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceContainerLow,
                MaterialTheme.shapes.extraLarge
            )
            .padding(25.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        ChartPalette.colorsList.get(4).copy(alpha = 0.1f),
                        RoundedCornerShape(12.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = ChartPalette.colorsList.get(4),
                    modifier = Modifier.size(20.dp)
                )
            }
            Row {
                IconButton(onClick = onPrev)
                { Icon(Icons.Outlined.KeyboardArrowLeft,
                    null) }
                IconButton(onClick = onNext, enabled = nextEnabled)
                { Icon(Icons.Outlined.KeyboardArrowRight,
                    null) }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = data.highestSpendingMonthLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "Top Category: ${data.topCategory}",
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 16.sp)
            )
            Text(
                text = "${data.topCategory} takes ${(data.topCategoryPercentage * 100).toInt().coerceAtMost(100)}% of your spend.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp
                )
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "${(data.topCategoryPercentage * 100).toInt().coerceAtMost(100)}%",
                style = MaterialTheme.typography.headlineLarge.copy(
                    color = MaterialTheme.colorScheme.tertiary,
                    fontSize = 32.sp
                )
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerHigh,
                        RoundedCornerShape(3.dp)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(data.topCategoryPercentage)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(3.dp))
                )
            }
        }
    }
}

@Composable
private fun FocusRecommendationCard(
    title: String,
    text: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.onPrimaryContainer,
                        MaterialTheme.colorScheme.primary
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(400f, 300f)
                ),
                shape = MaterialTheme.shapes.extraLarge
            )
            .padding(32.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(0.75f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(color = MaterialTheme.colorScheme.onPrimary)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f),
                    lineHeight = 22.sp
                )
            )
        }
    }
}


@Preview
@Composable
fun PreviewInsightsScreen(){
    FinanceCompanionTheme() {
        InsightsScreen(
            onNavigate = {}
        )
    }
}
