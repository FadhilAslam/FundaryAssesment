package com.mfadhilaslam0052_assesment.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    // Fungsi ini memantau seluruh transaksi di database secara real-time yang diurutkan dari yang terbaru.
    @Query("SELECT * FROM transactions ORDER BY transactionDate DESC, id DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    // Fungsi ini memantau satu transaksi spesifik berdasarkan ID untuk keperluan update form secara reaktif.
    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<TransactionEntity?>

    // Fungsi ini mengambil satu transaksi berdasarkan ID secara langsung melalui suspend function.
    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TransactionEntity?

    // Fungsi ini menyisipkan transaksi baru ke dalam database Room dan mengembalikan ID barunya.
    @Insert
    suspend fun insert(transaction: TransactionEntity): Long

    // Fungsi ini memperbarui data transaksi yang sudah ada di database Room.
    @Update
    suspend fun update(transaction: TransactionEntity)

    // Fungsi ini menghapus transaksi tertentu dari database Room.
    @Delete
    suspend fun delete(transaction: TransactionEntity)

    // Fungsi ini menghapus seluruh catatan transaksi di database Room.
    @Query("DELETE FROM transactions")
    suspend fun deleteAll()
}
