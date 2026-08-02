package com.mfadhilaslam0052_assesment.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mfadhilaslam0052_assesment.data.preferences.UserPreferences
import com.mfadhilaslam0052_assesment.data.preferences.UserPreferencesRepository
import com.mfadhilaslam0052_assesment.data.repository.TransactionRepository
import com.mfadhilaslam0052_assesment.domain.model.SortOrder
import com.mfadhilaslam0052_assesment.domain.model.Transaction
import com.mfadhilaslam0052_assesment.domain.model.TransactionDraft
import com.mfadhilaslam0052_assesment.domain.model.TransactionType
import com.mfadhilaslam0052_assesment.domain.model.ViewMode
import com.mfadhilaslam0052_assesment.domain.validation.TransactionValidator
import com.mfadhilaslam0052_assesment.domain.validation.ValidationError
import com.mfadhilaslam0052_assesment.domain.validation.ValidationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val transactions: List<Transaction> = emptyList(),
    val totalRecords: Int = 0,
    val income: Long = 0,
    val expense: Long = 0,
    val query: String = "",
    val preferences: UserPreferences = UserPreferences(),
) {
    val balance: Long get() = income - expense
    val hasSearch: Boolean get() = query.isNotBlank()
}

sealed interface SaveResult {
    data class Success(val wasUpdate: Boolean) : SaveResult
    data class Invalid(val error: ValidationError) : SaveResult
    data object Failure : SaveResult
}

sealed interface DeleteResult {
    data object Success : DeleteResult
    data object Failure : DeleteResult
}

class FundaryViewModel(
    private val transactionRepository: TransactionRepository,
    private val preferencesRepository: UserPreferencesRepository,
) : ViewModel() {
    private val searchQuery = MutableStateFlow("")

    // State ini menggabungkan data Room, preferensi DataStore, dan pencarian agar UI punya satu sumber data yang rapi.
    val uiState = combine(
        transactionRepository.observeTransactions(),
        preferencesRepository.preferences,
        searchQuery,
    ) { allTransactions, preferences, query ->
        var inc = 0L
        var exp = 0L
        val filtered = ArrayList<Transaction>(allTransactions.size)
        val hasQuery = query.isNotBlank()

        for (tx in allTransactions) {
            if (tx.type == TransactionType.INCOME) {
                inc += tx.amount
            } else {
                exp += tx.amount
            }
            if (!hasQuery || tx.title.contains(query, ignoreCase = true) || tx.note.contains(query, ignoreCase = true)) {
                filtered.add(tx)
            }
        }

        filtered.sortWith(preferences.sortOrder.comparator())

        HomeUiState(
            isLoading = false,
            transactions = filtered,
            totalRecords = allTransactions.size,
            income = inc,
            expense = exp,
            query = query,
            preferences = preferences,
        )
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = HomeUiState(),
    )

    // Fungsi ini mengirim data existing ke form ketika pengguna memilih transaksi untuk diedit.
    fun observeTransaction(id: Long): Flow<Transaction?> =
        transactionRepository.observeTransaction(id)

    // Fungsi ini memperbarui kata kunci pencarian dan hasil list akan terfilter secara reaktif.
    fun updateSearch(query: String) {
        searchQuery.value = query
    }

    // Fungsi ini mengosongkan pencarian supaya seluruh transaksi muncul kembali.
    fun clearSearch() {
        searchQuery.value = ""
    }

    // Fungsi ini menyimpan pilihan urutan pengguna melalui DataStore.
    fun setSortOrder(sortOrder: SortOrder) {
        viewModelScope.launch { preferencesRepository.setSortOrder(sortOrder) }
    }

    // Fungsi ini mengganti tampilan list dan grid, lalu menyimpan pilihan tersebut sebagai preferensi.
    fun toggleViewMode() {
        val next = if (uiState.value.preferences.viewMode == ViewMode.LIST) {
            ViewMode.GRID
        } else {
            ViewMode.LIST
        }
        viewModelScope.launch { preferencesRepository.setViewMode(next) }
    }

    // Fungsi ini menampilkan atau menyamarkan saldo untuk menjaga privasi saat diperlukan.
    fun toggleBalanceVisibility() {
        val next = !uiState.value.preferences.hideBalance
        viewModelScope.launch { preferencesRepository.setHideBalance(next) }
    }

    // Fungsi ini memvalidasi input lebih dulu, baru menyimpan dan mengirim hasilnya kembali ke layar form.
    fun saveTransaction(
        draft: TransactionDraft,
        onResult: (SaveResult) -> Unit,
    ) {
        when (val validation = TransactionValidator.validate(draft)) {
            is ValidationResult.Invalid -> onResult(SaveResult.Invalid(validation.error))
            ValidationResult.Valid -> viewModelScope.launch {
                runCatching { transactionRepository.save(draft) }
                    .onSuccess { onResult(SaveResult.Success(wasUpdate = draft.id != null)) }
                    .onFailure { onResult(SaveResult.Failure) }
            }
        }
    }

    // Fungsi ini menjalankan penghapusan di coroutine dan memberi hasil yang bisa ditanggapi UI.
    fun deleteTransaction(
        id: Long,
        onResult: (DeleteResult) -> Unit,
    ) {
        viewModelScope.launch {
            runCatching { transactionRepository.delete(id) }
                .fold(
                    onSuccess = { deleted ->
                        onResult(if (deleted) DeleteResult.Success else DeleteResult.Failure)
                    },
                    onFailure = { onResult(DeleteResult.Failure) },
                )
        }
    }

    // Fungsi ini memperbarui bahasa aplikasi di preferensi.
    fun setLanguage(lang: String) {
        viewModelScope.launch { preferencesRepository.setLanguage(lang) }
    }

    // Fungsi ini memperbarui mode tampilan aplikasi (terang/gelap) di preferensi.
    fun setDarkMode(isDark: Boolean) {
        viewModelScope.launch { preferencesRepository.setDarkMode(isDark) }
    }

    // Fungsi ini memperbarui mata uang utama dan meriset database transaksi.
    fun setCurrency(currency: String) {
        viewModelScope.launch {
            preferencesRepository.setCurrency(currency)
            transactionRepository.deleteAll()
        }
    }

    // Fungsi ini meriset seluruh database transaksi.
    fun resetDatabase(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            transactionRepository.deleteAll()
            onComplete()
        }
    }

    // Fungsi ini mengisi database dengan data simulasi transaksi realistis.
    fun seedSimulationData(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            transactionRepository.seedSimulationData()
            onComplete()
        }
    }

    // Fungsi ini menandai bahwa pengguna telah menyelesaikan intro onboarding.
    fun completeOnboarding() {
        viewModelScope.launch { preferencesRepository.setCompletedOnboarding(true) }
    }

    // Fungsi ini memperbarui nama pengguna di preferensi.
    fun updateUserName(name: String) {
        viewModelScope.launch { preferencesRepository.setUserName(name) }
    }

    // Fungsi ini memperbarui nomor telepon pengguna di preferensi.
    fun updateUserPhone(phone: String) {
        viewModelScope.launch { preferencesRepository.setUserPhone(phone) }
    }

    // Fungsi ini memperbarui URI foto profil pengguna di preferensi.
    fun updateUserProfileImageUri(uri: String) {
        viewModelScope.launch { preferencesRepository.setUserProfileImageUri(uri) }
    }

    // Fungsi bantuan ini menentukan aturan sorting sesuai opsi yang dipilih pengguna.
    private fun SortOrder.comparator(): Comparator<Transaction> = when (this) {
        SortOrder.NEWEST -> compareByDescending<Transaction> { it.transactionDate }
            .thenByDescending { it.id }
        SortOrder.OLDEST -> compareBy<Transaction> { it.transactionDate }
            .thenBy { it.id }
        SortOrder.AMOUNT_HIGH -> compareByDescending<Transaction> { it.amount }
            .thenByDescending { it.transactionDate }
        SortOrder.AMOUNT_LOW -> compareBy<Transaction> { it.amount }
            .thenByDescending { it.transactionDate }
        SortOrder.NAME -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }
    }
}

class FundaryViewModelFactory(
    private val transactionRepository: TransactionRepository,
    private val preferencesRepository: UserPreferencesRepository,
) : ViewModelProvider.Factory {
    // Fungsi ini membuat ViewModel dengan repository yang dibutuhkan tanpa memakai dependency injection tambahan.
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(FundaryViewModel::class.java)) {
            "Unknown ViewModel class: ${modelClass.name}"
        }
        return FundaryViewModel(transactionRepository, preferencesRepository) as T
    }
}
