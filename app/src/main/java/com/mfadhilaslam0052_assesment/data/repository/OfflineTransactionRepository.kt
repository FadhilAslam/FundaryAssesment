package com.mfadhilaslam0052_assesment.data.repository

import com.mfadhilaslam0052_assesment.data.local.TransactionDao
import com.mfadhilaslam0052_assesment.data.local.TransactionEntity
import com.mfadhilaslam0052_assesment.data.local.toDomain
import com.mfadhilaslam0052_assesment.domain.model.Transaction
import com.mfadhilaslam0052_assesment.domain.model.TransactionDraft
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OfflineTransactionRepository(
    private val transactionDao: TransactionDao,
) : TransactionRepository {
    // Fungsi ini meneruskan Flow dari Room lalu mengubah setiap entity menjadi model domain.
    override fun observeTransactions(): Flow<List<Transaction>> =
        transactionDao.observeAll().map { entities -> entities.map(TransactionEntity::toDomain) }

    // Fungsi ini menyediakan data transaksi tertentu supaya form update selalu berisi data terbaru.
    override fun observeTransaction(id: Long): Flow<Transaction?> =
        transactionDao.observeById(id).map { it?.toDomain() }

    // Fungsi ini menangani insert dan update dalam satu alur supaya logikanya tidak terduplikasi di ViewModel.
    override suspend fun save(draft: TransactionDraft): Long {
        val now = System.currentTimeMillis()
        val existing = draft.id?.let { transactionDao.getById(it) }

        return if (existing == null) {
            transactionDao.insert(
                TransactionEntity(
                    title = draft.title.trim(),
                    amount = draft.amount,
                    type = draft.type.name,
                    category = draft.category.name,
                    note = draft.note.trim(),
                    transactionDate = draft.transactionDate,
                    createdAt = now,
                    updatedAt = now,
                ),
            )
        } else {
            transactionDao.update(
                existing.copy(
                    title = draft.title.trim(),
                    amount = draft.amount,
                    type = draft.type.name,
                    category = draft.category.name,
                    note = draft.note.trim(),
                    transactionDate = draft.transactionDate,
                    updatedAt = now,
                ),
            )
            existing.id
        }
    }

    // Fungsi ini memastikan datanya masih ada sebelum meminta Room menghapusnya.
    override suspend fun delete(id: Long): Boolean {
        val existing = transactionDao.getById(id) ?: return false
        transactionDao.delete(existing)
        return true
    }

    // Fungsi ini menghapus seluruh transaksi di database lokal.
    override suspend fun deleteAll() {
        transactionDao.deleteAll()
    }

    // Fungsi ini mengisi database lokal dengan set data transaksi simulasi realistis.
    override suspend fun seedSimulationData() {
        transactionDao.deleteAll()

        val cal = java.util.Calendar.getInstance()
        val curYear = cal.get(java.util.Calendar.YEAR)
        val curMonth = cal.get(java.util.Calendar.MONTH)

        fun getDayTimestamp(day: Int): Long {
            return java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.YEAR, curYear)
                set(java.util.Calendar.MONTH, curMonth)
                set(java.util.Calendar.DAY_OF_MONTH, day.coerceIn(1, 28))
                set(java.util.Calendar.HOUR_OF_DAY, 10)
                set(java.util.Calendar.MINUTE, 0)
            }.timeInMillis
        }

        val mockDrafts = listOf(
            TransactionDraft(title = "Gaji Bulanan Utama", amount = 18_500_000L, type = com.mfadhilaslam0052_assesment.domain.model.TransactionType.INCOME, category = com.mfadhilaslam0052_assesment.domain.model.TransactionCategory.SALARY, note = "Transfer gaji bulanan kantor", transactionDate = getDayTimestamp(2)),
            TransactionDraft(title = "Belanja Supermarket", amount = 650_000L, type = com.mfadhilaslam0052_assesment.domain.model.TransactionType.EXPENSE, category = com.mfadhilaslam0052_assesment.domain.model.TransactionCategory.SHOPPING, note = "Stok bahan makanan bulanan", transactionDate = getDayTimestamp(4)),
            TransactionDraft(title = "Tagihan PLN & Indihome", amount = 850_000L, type = com.mfadhilaslam0052_assesment.domain.model.TransactionType.EXPENSE, category = com.mfadhilaslam0052_assesment.domain.model.TransactionCategory.BILLS, note = "Pembayaran utilitas rumah", transactionDate = getDayTimestamp(5)),

            TransactionDraft(title = "Project Freelance Web App", amount = 6_200_000L, type = com.mfadhilaslam0052_assesment.domain.model.TransactionType.INCOME, category = com.mfadhilaslam0052_assesment.domain.model.TransactionCategory.FREELANCE, note = "Termin 1 pembuatan landing page", transactionDate = getDayTimestamp(9)),
            TransactionDraft(title = "Bensin Pertamax & Tol", amount = 350_000L, type = com.mfadhilaslam0052_assesment.domain.model.TransactionType.EXPENSE, category = com.mfadhilaslam0052_assesment.domain.model.TransactionCategory.TRANSPORT, note = "Isi bensin full tank & saldo e-Toll", transactionDate = getDayTimestamp(10)),
            TransactionDraft(title = "Makan Malam Resto", amount = 420_000L, type = com.mfadhilaslam0052_assesment.domain.model.TransactionType.EXPENSE, category = com.mfadhilaslam0052_assesment.domain.model.TransactionCategory.FOOD, note = "Dinner bareng tim dev", transactionDate = getDayTimestamp(12)),

            TransactionDraft(title = "Dividen Saham & Reksadana", amount = 2_150_000L, type = com.mfadhilaslam0052_assesment.domain.model.TransactionType.INCOME, category = com.mfadhilaslam0052_assesment.domain.model.TransactionCategory.INVESTMENT, note = "Hasil profit passive income", transactionDate = getDayTimestamp(16)),
            TransactionDraft(title = "Klinik & Suplemen Kesehatan", amount = 280_000L, type = com.mfadhilaslam0052_assesment.domain.model.TransactionType.EXPENSE, category = com.mfadhilaslam0052_assesment.domain.model.TransactionCategory.HEALTH, note = "Vitamin C & checkup kesehatan", transactionDate = getDayTimestamp(18)),
            TransactionDraft(title = "Kursus Android Compose Master", amount = 750_000L, type = com.mfadhilaslam0052_assesment.domain.model.TransactionType.EXPENSE, category = com.mfadhilaslam0052_assesment.domain.model.TransactionCategory.EDUCATION, note = "Bootcamp online certification", transactionDate = getDayTimestamp(20)),

            TransactionDraft(title = "Bonus Performa Kuartal", amount = 4_500_000L, type = com.mfadhilaslam0052_assesment.domain.model.TransactionType.INCOME, category = com.mfadhilaslam0052_assesment.domain.model.TransactionCategory.SALARY, note = "Bonus target pencapaian tim", transactionDate = getDayTimestamp(22)),
            TransactionDraft(title = "Nonton XXI & Cafe", amount = 220_000L, type = com.mfadhilaslam0052_assesment.domain.model.TransactionType.EXPENSE, category = com.mfadhilaslam0052_assesment.domain.model.TransactionCategory.ENTERTAINMENT, note = "Weekend movie & coffee", transactionDate = getDayTimestamp(24)),
            TransactionDraft(title = "Servis Mobil Rutin", amount = 1_250_000L, type = com.mfadhilaslam0052_assesment.domain.model.TransactionType.EXPENSE, category = com.mfadhilaslam0052_assesment.domain.model.TransactionCategory.OTHER, note = "Ganti oli & tuneup berkala", transactionDate = getDayTimestamp(25)),
        )

        for (draft in mockDrafts) {
            save(draft)
        }
    }
}
