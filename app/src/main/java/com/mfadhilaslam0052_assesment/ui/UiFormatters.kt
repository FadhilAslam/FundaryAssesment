package com.mfadhilaslam0052_assesment.ui

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.core.os.ConfigurationCompat
import com.mfadhilaslam0052_assesment.R
import com.mfadhilaslam0052_assesment.domain.model.SortOrder
import com.mfadhilaslam0052_assesment.domain.model.TransactionCategory
import com.mfadhilaslam0052_assesment.domain.validation.ValidationError
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Currency
import java.util.Date
import java.util.Locale

private val avatarMemoryCache = LruCache<String, Bitmap>(4 * 1024 * 1024)

// Fungsi ini memuat dan menampilkan foto profil pengguna dari memori/URI lokal dengan efisien memakai LruCache.
@Composable
fun UserAvatar(
    imageUri: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val bitmapState = produceState<Bitmap?>(initialValue = avatarMemoryCache.get(imageUri), key1 = imageUri) {
        if (imageUri.isBlank()) {
            value = null
            return@produceState
        }
        val cached = avatarMemoryCache.get(imageUri)
        if (cached != null) {
            value = cached
            return@produceState
        }
        value = withContext(Dispatchers.IO) {
            runCatching {
                val uri = Uri.parse(imageUri)
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, options)
                }
                val targetSize = 300
                var sampleSize = 1
                while (options.outWidth / sampleSize > targetSize || options.outHeight / sampleSize > targetSize) {
                    sampleSize *= 2
                }
                val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOptions)
                }
                decoded?.also { avatarMemoryCache.put(imageUri, it) }
            }.getOrNull()
        }
    }

    val bitmap = bitmapState.value
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.pp_fadil_aslam),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    }
}

// Fungsi ini membaca locale aktif supaya format tanggal dan angka otomatis mengikuti bahasa aplikasi.
@Composable
fun currentLocale(): Locale =
    ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.getDefault()

// Fungsi ini memusatkan format mata uang (IDR, USD) secara dinamis sesuai pilihan pengguna.
fun formatCurrency(amount: Long, locale: Locale, currencyCode: String = "IDR"): String =
    NumberFormat.getCurrencyInstance(locale).apply {
        runCatching { currency = Currency.getInstance(currencyCode) }
        minimumFractionDigits = 0
        maximumFractionDigits = 0
    }.format(amount)

// Fungsi ini mengubah timestamp menjadi tanggal yang lebih mudah dibaca sesuai locale pengguna.
fun formatDate(timestamp: Long, locale: Locale): String =
    DateFormat.getDateInstance(DateFormat.MEDIUM, locale).format(Date(timestamp))

// Fungsi ini membersihkan input nominal agar hanya angka dan tidak melewati batas aman aplikasi.
fun sanitizeAmountInput(raw: String): String = raw.filter(Char::isDigit).take(12)

// Fungsi ini mengambil nama kategori yang sudah diterjemahkan lewat string resources.
@Composable
fun TransactionCategory.localizedName(): String = stringResource(categoryNameRes())

// Fungsi ini memasangkan setiap kategori dengan resource teks Indonesia atau Inggris yang sesuai.
@StringRes
fun TransactionCategory.categoryNameRes(): Int = when (this) {
    TransactionCategory.SALARY -> R.string.category_salary
    TransactionCategory.FREELANCE -> R.string.category_freelance
    TransactionCategory.INVESTMENT -> R.string.category_investment
    TransactionCategory.FOOD -> R.string.category_food
    TransactionCategory.TRANSPORT -> R.string.category_transport
    TransactionCategory.SHOPPING -> R.string.category_shopping
    TransactionCategory.BILLS -> R.string.category_bills
    TransactionCategory.EDUCATION -> R.string.category_education
    TransactionCategory.HEALTH -> R.string.category_health
    TransactionCategory.ENTERTAINMENT -> R.string.category_entertainment
    TransactionCategory.OTHER -> R.string.category_other
}

// Fungsi ini memilih ikon yang paling mewakili setiap kategori transaksi.
fun TransactionCategory.icon(): ImageVector = when (this) {
    TransactionCategory.SALARY -> Icons.Rounded.Payments
    TransactionCategory.FREELANCE -> Icons.Rounded.AttachMoney
    TransactionCategory.INVESTMENT -> Icons.Rounded.AccountBalanceWallet
    TransactionCategory.FOOD -> Icons.Rounded.Fastfood
    TransactionCategory.TRANSPORT -> Icons.Rounded.DirectionsBus
    TransactionCategory.SHOPPING -> Icons.Rounded.ShoppingBag
    TransactionCategory.BILLS -> Icons.Rounded.Lightbulb
    TransactionCategory.EDUCATION -> Icons.Rounded.School
    TransactionCategory.HEALTH -> Icons.Rounded.LocalHospital
    TransactionCategory.ENTERTAINMENT -> Icons.Rounded.Movie
    TransactionCategory.OTHER -> Icons.Rounded.MoreHoriz
}

// Fungsi ini memasangkan opsi pengurutan dengan label yang sudah mendukung i18n.
@StringRes
fun SortOrder.labelRes(): Int = when (this) {
    SortOrder.NEWEST -> R.string.sort_newest
    SortOrder.OLDEST -> R.string.sort_oldest
    SortOrder.AMOUNT_HIGH -> R.string.sort_amount_high
    SortOrder.AMOUNT_LOW -> R.string.sort_amount_low
    SortOrder.NAME -> R.string.sort_name
}

// Fungsi ini mengubah error validasi menjadi pesan ramah yang bisa ditampilkan lewat Toast.
@StringRes
fun ValidationError.messageRes(): Int = when (this) {
    ValidationError.TITLE_TOO_SHORT -> R.string.validation_title_short
    ValidationError.AMOUNT_NOT_POSITIVE -> R.string.validation_amount_positive
    ValidationError.AMOUNT_TOO_LARGE -> R.string.validation_amount_large
    ValidationError.DATE_IN_FUTURE -> R.string.validation_future_date
    ValidationError.NOTE_TOO_LONG -> R.string.validation_note_long
}
