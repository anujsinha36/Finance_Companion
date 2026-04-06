package com.example.financecompanion.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.financecompanion.ui.theme.FinanceCompanionTheme
import com.example.financecompanion.ui.theme.PrimaryDim

@Composable
fun LedgerFab(
    onClick: ()-> Unit,
    modifier: Modifier
){
    FloatingActionButton(
        onClick = onClick,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = CircleShape,
        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp),
        modifier = modifier
            .size(70.dp)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(MaterialTheme.colorScheme.primary, PrimaryDim)
                ),
                shape = CircleShape
            )
            .clip(CircleShape)
    ) {
        Icon(
            imageVector = Icons.Outlined.Add,
            contentDescription = "Add Transaction",
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LedgerFabPreview() {
    FinanceCompanionTheme {
        LedgerFab(
            onClick = {},
            modifier = Modifier
        )
    }
}