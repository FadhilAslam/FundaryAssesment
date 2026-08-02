package com.mfadhilaslam0052_assesment.ui.home

import android.widget.Toast
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mfadhilaslam0052_assesment.R
import com.mfadhilaslam0052_assesment.data.preferences.UserPreferences
import com.mfadhilaslam0052_assesment.domain.model.SortOrder
import com.mfadhilaslam0052_assesment.domain.model.Transaction
import com.mfadhilaslam0052_assesment.domain.model.TransactionType
import com.mfadhilaslam0052_assesment.ui.DeleteResult
import com.mfadhilaslam0052_assesment.ui.FundaryViewModel
import com.mfadhilaslam0052_assesment.ui.HomeUiState
import com.mfadhilaslam0052_assesment.ui.theme.FundaryTheme

// Fungsi ini menghubungkan state dan aksi dari ViewModel ke tampilan home yang stateless.
@Composable
fun HomeRoute(
    viewModel: FundaryViewModel,
    onOpenProfile: () -> Unit,
    onOpenTaskReport: () -> Unit,
    onAddTransaction: () -> Unit,
    onEditTransaction: (Long) -> Unit,
    onLanguageSelected: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var pendingDelete by remember { mutableStateOf<Transaction?>(null) }

    HomeScreen(
        uiState = uiState,
        onOpenProfile = onOpenProfile,
        onOpenTaskReport = onOpenTaskReport,
        onSearchChange = viewModel::updateSearch,
        onClearSearch = viewModel::clearSearch,
        onSortSelected = viewModel::setSortOrder,
        onToggleViewMode = viewModel::toggleViewMode,
        onToggleBalance = viewModel::toggleBalanceVisibility,
        onLanguageSelected = onLanguageSelected,
        onCurrencySelected = viewModel::setCurrency,
        onSeedSimulation = viewModel::seedSimulationData,
        onResetProgress = viewModel::resetDatabase,
        onAddTransaction = onAddTransaction,
        onEditTransaction = onEditTransaction,
        onDeleteTransaction = { pendingDelete = it },
    )

    pendingDelete?.let { transaction ->
        DeleteTransactionDialog(
            transaction = transaction,
            onDismiss = { pendingDelete = null },
            onConfirm = {
                pendingDelete = null
                viewModel.deleteTransaction(transaction.id) { result ->
                    val message = when (result) {
                        DeleteResult.Success -> R.string.transaction_deleted
                        DeleteResult.Failure -> R.string.delete_failed
                    }
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
            },
        )
    }
}

private enum class HomeTab { CASH_FLOW, HISTORY }

// Fungsi ini menyusun struktur layar utama, termasuk top bar, bottom navigation bar, dan konten tab.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
    uiState: HomeUiState,
    onOpenProfile: () -> Unit,
    onOpenTaskReport: () -> Unit,
    onSearchChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSortSelected: (SortOrder) -> Unit,
    onToggleViewMode: () -> Unit = {},
    onToggleBalance: () -> Unit,
    onLanguageSelected: (String) -> Unit,
    onCurrencySelected: (String) -> Unit,
    onSeedSimulation: () -> Unit,
    onResetProgress: () -> Unit,
    onAddTransaction: () -> Unit,
    onEditTransaction: (Long) -> Unit,
    onDeleteTransaction: (Transaction) -> Unit,
) {
    var activeTab by remember { mutableStateOf(HomeTab.CASH_FLOW) }
    val haptic = LocalHapticFeedback.current

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            FundaryTopBar(
                uiState = uiState,
                onOpenProfile = onOpenProfile,
                onOpenTaskReport = onOpenTaskReport,
                onLanguageSelected = onLanguageSelected,
                onCurrencySelected = onCurrencySelected,
                onSeedSimulation = onSeedSimulation,
                onResetProgress = onResetProgress,
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onAddTransaction()
                },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .size(64.dp)
                    .offset(y = 78.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.add_transaction),
                    modifier = Modifier.size(34.dp),
                )
            }
        },
        floatingActionButtonPosition = androidx.compose.material3.FabPosition.Center,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
            ) {
                NavigationBarItem(
                    selected = activeTab == HomeTab.CASH_FLOW,
                    onClick = { activeTab = HomeTab.CASH_FLOW },
                    icon = { Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null) },
                    label = {
                        Text(
                            stringResource(R.string.cash_flow),
                            fontWeight = if (activeTab == HomeTab.CASH_FLOW) FontWeight.Bold else FontWeight.Normal,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    ),
                )
                NavigationBarItem(
                    selected = activeTab == HomeTab.HISTORY,
                    onClick = { activeTab = HomeTab.HISTORY },
                    icon = { Icon(Icons.Rounded.History, contentDescription = null) },
                    label = {
                        Text(
                            stringResource(R.string.history),
                            fontWeight = if (activeTab == HomeTab.HISTORY) FontWeight.Bold else FontWeight.Normal,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    ),
                )
            }
        },
    ) { paddingValues ->
        val modifier = Modifier.padding(paddingValues)
        when (activeTab) {
            HomeTab.CASH_FLOW -> CashFlowContent(
                modifier = modifier,
                uiState = uiState,
                onToggleBalance = onToggleBalance,
            )
            HomeTab.HISTORY -> HistoryContent(
                modifier = modifier,
                uiState = uiState,
                onSearchChange = onSearchChange,
                onClearSearch = onClearSearch,
                onSortSelected = onSortSelected,
                onAddTransaction = onAddTransaction,
                onEditTransaction = onEditTransaction,
                onDeleteTransaction = onDeleteTransaction,
            )
        }
    }
}

@Preview(
    name = "Fundary — Phone",
    showBackground = true,
    showSystemUi = true,
    widthDp = 390,
    heightDp = 844,
)
@Composable
private fun HomeScreenPreview() {
    val previewTransactions = listOf(
        Transaction(
            id = 1,
            title = "Monthly salary",
            amount = 7_500_000,
            type = TransactionType.INCOME,
            category = com.mfadhilaslam0052_assesment.domain.model.TransactionCategory.SALARY,
            note = "",
            transactionDate = 1_752_969_600_000L,
            createdAt = 1_752_969_600_000L,
            updatedAt = 1_752_969_600_000L,
        ),
        Transaction(
            id = 2,
            title = "Team lunch",
            amount = 185_000,
            type = TransactionType.EXPENSE,
            category = com.mfadhilaslam0052_assesment.domain.model.TransactionCategory.FOOD,
            note = "Friday sync",
            transactionDate = 1_752_883_200_000L,
            createdAt = 1_752_883_200_000L,
            updatedAt = 1_752_883_200_000L,
        ),
    )
    FundaryTheme {
        HomeScreen(
            uiState = HomeUiState(
                isLoading = false,
                transactions = previewTransactions,
                totalRecords = previewTransactions.size,
                income = 7_500_000,
                expense = 185_000,
                preferences = UserPreferences(),
            ),
            onOpenProfile = {},
            onOpenTaskReport = {},
            onSearchChange = {},
            onClearSearch = {},
            onSortSelected = {},
            onToggleViewMode = {},
            onToggleBalance = {},
            onLanguageSelected = {},
            onCurrencySelected = {},
            onSeedSimulation = {},
            onResetProgress = {},
            onAddTransaction = {},
            onEditTransaction = {},
            onDeleteTransaction = {},
        )
    }
}
