package com.example.financecompanion.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.financecompanion.ui.components.BottomNavItem
import com.example.financecompanion.ui.screens.AddEditTransactionScreen
import com.example.financecompanion.ui.screens.GoalsScreen
import com.example.financecompanion.ui.screens.HomeDashboardScreen
import com.example.financecompanion.ui.screens.InsightsScreen
import com.example.financecompanion.ui.screens.TransactionsScreen

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NavGraph(){
    val navController = rememberNavController()
    val onNavigate: (BottomNavItem) -> Unit = { item ->
        val route = when (item) {
            BottomNavItem.Home -> Screens.HomeScreen
            BottomNavItem.Transaction -> Screens.TransactionList
            BottomNavItem.Goals -> Screens.Goals
            BottomNavItem.Insights -> Screens.Insights
        }

        navController.navigate(route) {
            popUpTo(navController.graph.startDestinationId) {
                saveState = true
            }
            // Avoid multiple copies of the same destination
            launchSingleTop = true
            // Restore state when re-selecting a previous item
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screens.HomeScreen
    ){
        composable<Screens.HomeScreen>{
            HomeDashboardScreen(
                onAddTransaction = {navController.navigate(Screens.AddEditTransaction())},
                onViewAllTransactions = {navController.navigate(Screens.TransactionList)},
                currentScreen = BottomNavItem.Home,
                onNavigate = onNavigate
            )
        }


        composable<Screens.TransactionList>{
            TransactionsScreen(
                onAddTransaction = {navController.navigate(Screens.AddEditTransaction())},
                onEditTransaction = {id-> navController.navigate(Screens.AddEditTransaction(id))},
                currentScreen = BottomNavItem.Transaction,
                onNavigate = onNavigate

            )
        }

        composable<Screens.Goals>{
            GoalsScreen(
                onNavigate = onNavigate,
                currentScreen = BottomNavItem.Goals,
            )
        }
//
        composable<Screens.Insights>{
            InsightsScreen(
                onNavigate = onNavigate,
                currentScreen = BottomNavItem.Insights,
            )
        }

        composable<Screens.AddEditTransaction>{
            val args = it.toRoute<Screens.AddEditTransaction>()
            AddEditTransactionScreen(
                transactionId = args.id,
                isEditMode = args.id!=0,
                onBack = {navController.popBackStack()},
//                onSaveSuccess = {
//                    navController.navigate(Screens.TransactionList) {
//                        popUpTo(Screens.HomeScreen) {
//                            inclusive = false
//                        }
//                    }
//                }
            )

        }
    }

}