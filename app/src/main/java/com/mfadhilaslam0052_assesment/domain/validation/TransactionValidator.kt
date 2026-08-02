package com.mfadhilaslam0052_assesment.domain.validation

import com.mfadhilaslam0052_assesment.domain.model.TransactionDraft
import java.util.Calendar

object TransactionValidator {
    // Fungsi ini menjalankan semua sanity check sebelum data boleh diteruskan ke database.
    fun validate(
        draft: TransactionDraft,
        now: Long = System.currentTimeMillis(),
    ): ValidationResult {
        if (draft.title.trim().length < MIN_TITLE_LENGTH) {
            return ValidationResult.Invalid(ValidationError.TITLE_TOO_SHORT)
        }
        if (draft.amount <= 0L) {
            return ValidationResult.Invalid(ValidationError.AMOUNT_NOT_POSITIVE)
        }
        if (draft.amount > MAX_AMOUNT) {
            return ValidationResult.Invalid(ValidationError.AMOUNT_TOO_LARGE)
        }
        if (draft.transactionDate > endOfDay(now)) {
            return ValidationResult.Invalid(ValidationError.DATE_IN_FUTURE)
        }
        if (draft.note.length > MAX_NOTE_LENGTH) {
            return ValidationResult.Invalid(ValidationError.NOTE_TOO_LONG)
        }
        return ValidationResult.Valid
    }

    // Fungsi bantuan ini memberi batas akhir hari agar tanggal hari ini tidak keliru dianggap sebagai masa depan.
    private fun endOfDay(timestamp: Long): Long = Calendar.getInstance().run {
        timeInMillis = timestamp
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
        timeInMillis
    }

    const val MIN_TITLE_LENGTH = 2
    const val MAX_NOTE_LENGTH = 180
    const val MAX_AMOUNT = 999_999_999_999L
}

sealed interface ValidationResult {
    data object Valid : ValidationResult
    data class Invalid(val error: ValidationError) : ValidationResult
}

enum class ValidationError {
    TITLE_TOO_SHORT,
    AMOUNT_NOT_POSITIVE,
    AMOUNT_TOO_LARGE,
    DATE_IN_FUTURE,
    NOTE_TOO_LONG,
}
