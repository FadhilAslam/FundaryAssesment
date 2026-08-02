package com.mfadhilaslam0052_assesment

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.mfadhilaslam0052_assesment.data.local.FundaryDatabase
import com.mfadhilaslam0052_assesment.data.preferences.UserPreferencesRepository
import com.mfadhilaslam0052_assesment.data.repository.OfflineTransactionRepository

class FundaryApplication : Application() {
    // Container dibuat satu kali supaya repository yang dipakai seluruh aplikasi tetap konsisten dan tidak boros resource.
    val container: AppContainer by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        AppContainer(applicationContext)
    }
}

class AppContainer(context: Context) {
    // Database Room dibuka secara lazy, jadi baru dibuat saat memang dibutuhkan aplikasi.
    private val database: FundaryDatabase by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        Room.databaseBuilder(
            context,
            FundaryDatabase::class.java,
            FundaryDatabase.DATABASE_NAME,
        ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }

    // Repository transaksi menjadi penghubung antara ViewModel dan DAO Room.
    val transactionRepository by lazy {
        OfflineTransactionRepository(database.transactionDao())
    }

    // Repository preferensi menyimpan mode tampilan, visibilitas saldo, dan urutan pilihan pengguna.
    val preferencesRepository by lazy {
        UserPreferencesRepository(context)
    }
}
