package com.mfadhilaslam0052_assesment.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mfadhilaslam0052_assesment.ui.form.TransactionFormRoute
import com.mfadhilaslam0052_assesment.ui.home.HomeRoute
import com.mfadhilaslam0052_assesment.ui.profile.ProfileScreen
import com.mfadhilaslam0052_assesment.ui.report.TaskReportScreen

private object Destination {
    const val HOME = "home"
    const val PROFILE = "profile"
    const val TASK_REPORT = "task_report"
    const val TRANSACTION_ID = "transactionId"
    const val FORM = "transaction/{$TRANSACTION_ID}"
    const val NEW_TRANSACTION_ID = -1L

    // Fungsi ini membentuk route form; ID kosong berarti tambah data, sedangkan ID terisi berarti edit.
    fun form(transactionId: Long?): String =
        "transaction/${transactionId ?: NEW_TRANSACTION_ID}"
}

// Fungsi ini mengatur alur navigasi utama antara halaman home, profile, task report, dan form transaksi.
@Composable
fun FundaryApp(
    viewModel: FundaryViewModel,
    onLanguageSelected: (String) -> Unit,
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = Destination.HOME,
    ) {
        composable(Destination.HOME) {
            HomeRoute(
                viewModel = viewModel,
                onOpenProfile = {
                    navController.navigate(Destination.PROFILE)
                },
                onOpenTaskReport = {
                    navController.navigate(Destination.TASK_REPORT)
                },
                onAddTransaction = {
                    navController.navigate(Destination.form(transactionId = null))
                },
                onEditTransaction = { id ->
                    navController.navigate(Destination.form(transactionId = id))
                },
                onLanguageSelected = onLanguageSelected,
            )
        }

        composable(Destination.PROFILE) {
            ProfileScreen(
                uiState = uiState,
                onUpdateName = viewModel::updateUserName,
                onUpdatePhone = viewModel::updateUserPhone,
                onUpdateProfileImage = viewModel::updateUserProfileImageUri,
                onNavigateBack = {
                    navController.popBackStack()
                },
            )
        }

        composable(Destination.TASK_REPORT) {
            TaskReportScreen(
                uiState = uiState,
                onNavigateBack = {
                    navController.popBackStack()
                },
            )
        }

        composable(
            route = Destination.FORM,
            arguments = listOf(
                navArgument(Destination.TRANSACTION_ID) {
                    type = NavType.LongType
                    defaultValue = Destination.NEW_TRANSACTION_ID
                },
            ),
        ) { backStackEntry ->
            val transactionId = backStackEntry.arguments
                ?.getLong(Destination.TRANSACTION_ID)
                ?.takeIf { it != Destination.NEW_TRANSACTION_ID }

            TransactionFormRoute(
                transactionId = transactionId,
                viewModel = viewModel,
                onNavigateUp = { navController.popBackStack() },
            )
        }
    }
}
