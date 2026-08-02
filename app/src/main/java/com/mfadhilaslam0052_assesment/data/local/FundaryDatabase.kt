package com.mfadhilaslam0052_assesment.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [TransactionEntity::class],
    version = 2,
    exportSchema = true,
)
abstract class FundaryDatabase : RoomDatabase() {
    // Fungsi ini menyediakan DAO yang berisi semua operasi CRUD untuk tabel transaksi.
    abstract fun transactionDao(): TransactionDao

    companion object {
        const val DATABASE_NAME = "fundary.db"
    }
}
