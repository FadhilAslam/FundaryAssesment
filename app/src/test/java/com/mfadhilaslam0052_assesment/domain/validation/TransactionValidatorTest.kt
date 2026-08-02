package com.mfadhilaslam0052_assesment.domain.validation

import com.mfadhilaslam0052_assesment.domain.model.TransactionCategory
import com.mfadhilaslam0052_assesment.domain.model.TransactionDraft
import com.mfadhilaslam0052_assesment.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class TransactionValidatorTest {
    private val fixedNow = 1_700_000_000_000L

    // Test ini memastikan draft yang lengkap benar-benar lolos semua aturan validasi.
    @Test
    fun validDraft_returnsValid() {
        val result = TransactionValidator.validate(validDraft(), now = fixedNow)

        assertSame(ValidationResult.Valid, result)
    }

    // Test ini membuktikan judul kosong ditolak sebelum data masuk ke database.
    @Test
    fun blankTitle_returnsTitleError() {
        val result = TransactionValidator.validate(
            validDraft().copy(title = " "),
            now = fixedNow,
        )

        assertEquals(
            ValidationResult.Invalid(ValidationError.TITLE_TOO_SHORT),
            result,
        )
    }

    // Test ini memastikan nominal nol mendapatkan error yang sesuai.
    @Test
    fun zeroAmount_returnsAmountError() {
        val result = TransactionValidator.validate(
            validDraft().copy(amount = 0),
            now = fixedNow,
        )

        assertEquals(
            ValidationResult.Invalid(ValidationError.AMOUNT_NOT_POSITIVE),
            result,
        )
    }

    // Test ini memastikan pengguna tidak bisa menyimpan transaksi dengan tanggal masa depan.
    @Test
    fun futureDate_returnsDateError() {
        val result = TransactionValidator.validate(
            validDraft().copy(transactionDate = fixedNow + 172_800_000L),
            now = fixedNow,
        )

        assertEquals(
            ValidationResult.Invalid(ValidationError.DATE_IN_FUTURE),
            result,
        )
    }

    // Fungsi bantuan ini menyiapkan draft valid agar setiap test hanya mengubah bagian yang sedang diuji.
    private fun validDraft() = TransactionDraft(
        title = "Lunch",
        amount = 50_000,
        type = TransactionType.EXPENSE,
        category = TransactionCategory.FOOD,
        note = "Team lunch",
        transactionDate = fixedNow,
    )
}
