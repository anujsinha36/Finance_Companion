package com.example.financecompanion.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.financecompanion.R
import com.example.financecompanion.ui.theme.FinanceCompanionTheme

enum class BottomNavItem(val label: String, val icon: Int) {
    Home("HOME", R.drawable.outline_home_24),
    Transaction("LEDGERS", R.drawable.outline_list_24),
    Goals("GOALS", R.drawable.outline_task_24),
    Insights("INSIGHTS", R.drawable.outline_bar_chart_24)
}

@Composable
fun LedgerBottomNav(
    currentScreen: BottomNavItem,
    onNavigate: (BottomNavItem) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(96.dp)
            .background(
                color = MaterialTheme.colorScheme.surfaceTint,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            )

    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .align(Alignment.Center),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem.values().forEach { item ->
                val isActive = item == currentScreen
                BottomNavTab(
                    item = item,
                    isActive = isActive,
                    onClick = { onNavigate(item) }
                )
            }
        }
    }
}

@Composable
fun BottomNavTab(
    item: BottomNavItem,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent
    val labelColor = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.7f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .then(
                if (!isActive) Modifier else Modifier
            )
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(30.dp)
        ) {
            Icon(
                painter = painterResource(item.icon,),
                contentDescription = item.label,
                tint = labelColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp
            ),color = labelColor,
        )
    }
}




@Preview
@Composable
fun PreviewLedgerBottomNav(){
    FinanceCompanionTheme() {
        LedgerBottomNav(
            currentScreen = BottomNavItem.Home
        )
    }
}