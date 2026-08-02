package com.mfadhilaslam0052_assesment.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TransactionDaoTest {
    private lateinit var database: FundaryDatabase
    private lateinit var dao: TransactionDao

    // Fungsi ini menyiapkan database sementara di memori agar test tidak mengubah data aplikasi asli.
    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, FundaryDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.transactionDao()
    }

    // Fungsi ini menutup database setelah test supaya resource tidak bocor.
    @After
    @Throws(IOException::class)
    fun closeDatabase() {
        database.close()
    }

    // Test ini membuktikan insert, update, dan delete langsung dipancarkan lagi melalui Flow Room.
    @Test
    fun insertUpdateDelete_areImmediatelyEmittedByFlow() = runTest {
        val id = dao.insert(sampleEntity())
        assertEquals("Coffee", dao.observeAll().first().single().title)

        val inserted = requireNotNull(dao.getById(id))
        dao.update(inserted.copy(title = "Coffee with team", amount = 42_000))
        assertEquals("Coffee with team", dao.observeById(id).first()?.title)

        dao.delete(requireNotNull(dao.getById(id)))
        assertTrue(dao.observeAll().first().isEmpty())
    }

    // Fungsi bantuan ini menyediakan satu entity konsisten untuk skenario pengujian DAO.
    private fun sampleEntity() = TransactionEntity(
        title = "Coffee",
        amount = 28_000,
        type = "EXPENSE",
        category = "FOOD",
        note = "",
        transactionDate = 1_700_000_000_000L,
        createdAt = 1_700_000_000_000L,
        updatedAt = 1_700_000_000_000L,
    )
}
