package com.example.financecompanion.ui.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.financecompanion.domain.util.TransactionData
import com.example.financecompanion.ui.screens.TransactionType
import com.example.financecompanion.ui.theme.FinanceCompanionTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TransactionDateSelection(
    state: DatePickerState,
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    if (isOpen) {
        DatePickerDialog(
            onDismissRequest = onDismiss,
            modifier = Modifier.padding(horizontal = 16.dp),
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        onConfirm(millis)
                    }
                    onDismiss()
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Preview
@Composable
fun PreviewTransactionDateSelection(){
    val state = rememberDatePickerState()
    FinanceCompanionTheme {
        TransactionDateSelection(
            state = state,
            isOpen = true,
            onDismiss = {},
            onConfirm = {}
        ) 
    }
}