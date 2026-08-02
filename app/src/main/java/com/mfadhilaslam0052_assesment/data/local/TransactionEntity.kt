package com.mfadhilaslam0052_assesment.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mfadhilaslam0052_assesment.domain.model.Transaction
import com.mfadhilaslam0052_assesment.domain.model.TransactionCategory
import com.mfadhilaslam0052_assesment.domain.model.TransactionType

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["transactionDate"]),
        Index(value = ["type"]),
    ],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val amount: Long,
    val type: String,
    val category: String,
    val note: String,
    val transactionDate: Long,
    val createdAt: Long,
    val updatedAt: Long,
)

// Fungsi ini mengubah data mentah dari tabel Room menjadi model yang lebih aman dipakai oleh bagian UI.
fun TransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    title = title,
    amount = amount,
    type = enumValueOrDefault(type, TransactionType.EXPENSE),
    category = enumValueOrDefault(category, TransactionCategory.OTHER),
    note = note,
    transactionDate = transactionDate,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

// Fungsi bantuan ini menjaga aplikasi tetap aman kalau ada nilai enum lama atau tidak dikenal di database.
private inline fun <reified T : Enum<T>> enumValueOrDefault(
    value: String,
    fallback: T,
): T = enumValues<T>().firstOrNull { it.name == value } ?: fallback
