package com.mfadhilaslam0052_assesment.domain.model

// Model data utama yang merepresentasikan transaksi di tingkat UI dan domain.
data class Transaction(
    val id: Long,
    val title: String,
    val amount: Long,
    val type: TransactionType,
    val category: TransactionCategory,
    val note: String,
    val transactionDate: Long,
    val createdAt: Long,
    val updatedAt: Long,
)

// Enum jenis transaksi: Pemasukan (INCOME) atau Pengeluaran (EXPENSE).
enum class TransactionType {
    INCOME,
    EXPENSE,
}

// Enum kategori transaksi keuangan yang didukung oleh aplikasi Fundary.
enum class TransactionCategory {
    SALARY,
    FREELANCE,
    INVESTMENT,
    FOOD,
    TRANSPORT,
    SHOPPING,
    BILLS,
    EDUCATION,
    HEALTH,
    ENTERTAINMENT,
    OTHER,
}

// Model draf transaksi transient yang dipakai saat pengguna mengisi form.
data class TransactionDraft(
    val id: Long? = null,
    val title: String,
    val amount: Long,
    val type: TransactionType,
    val category: TransactionCategory,
    val note: String,
    val transactionDate: Long,
)

// Enum pilihan pengurutan data transaksi di daftar riwayat.
enum class SortOrder {
    NEWEST,
    OLDEST,
    AMOUNT_HIGH,
    AMOUNT_LOW,
    NAME,
}

// Enum opsi tampilan riwayat transaksi (List atau Grid).
enum class ViewMode {
    LIST,
    GRID,
}
