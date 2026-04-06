package com.example.financecompanion.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AppScaffold(
    title: String,
    currentScreen: BottomNavItem? = null,
    onNavigate: ((BottomNavItem) -> Unit)? = null,
    onFabClick: (() -> Unit)? = null,
    showBack: Boolean = false,
    onBack: (() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        topBar = {
            LedgerTopBar(title = title,
            showBack = showBack,
            onBack = onBack ?:{}) },
        bottomBar = {
            if (currentScreen != null && onNavigate != null)
            LedgerBottomNav(
            currentScreen = currentScreen,
            onNavigate = onNavigate
        ) },
        floatingActionButton = {
            if (onFabClick != null) {
                LedgerFab(onClick = onFabClick,
                    modifier = Modifier.padding(end = 8.dp))
            }
        },
        content = content
    )
}