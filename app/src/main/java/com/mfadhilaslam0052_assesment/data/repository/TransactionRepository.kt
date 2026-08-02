package com.mfadhilaslam0052_assesment.data.repository

import com.mfadhilaslam0052_assesment.domain.model.Transaction
import com.mfadhilaslam0052_assesment.domain.model.TransactionDraft
import kotlinx.coroutines.flow.Flow

// Interface ini menentukan kontrak operasi repository transaksi untuk memisahkan logika domain dari sumber data.
interface TransactionRepository {
    // Fungsi ini memantau daftar transaksi sebagai aliran data Flow.
    fun observeTransactions(): Flow<List<Transaction>>

    // Fungsi ini memantau transaksi spesifik berdasarkan ID.
    fun observeTransaction(id: Long): Flow<Transaction?>

    // Fungsi ini menyimpan transaksi baru atau memperbarui transaksi yang sudah ada.
    suspend fun save(draft: TransactionDraft): Long

    // Fungsi ini menghapus transaksi tertentu berdasarkan ID.
    suspend fun delete(id: Long): Boolean

    // Fungsi ini menghapus seluruh transaksi di database.
    suspend fun deleteAll()

    // Fungsi ini mengisikan data simulasi transaksi untuk keperluan pengujian.
    suspend fun seedSimulationData()
}
