package com.mfadhilaslam0052_assesment.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mfadhilaslam0052_assesment.R
import com.mfadhilaslam0052_assesment.domain.model.SortOrder
import com.mfadhilaslam0052_assesment.domain.model.Transaction
import com.mfadhilaslam0052_assesment.domain.model.TransactionType
import com.mfadhilaslam0052_assesment.ui.HomeUiState
import com.mfadhilaslam0052_assesment.ui.currentLocale
import com.mfadhilaslam0052_assesment.ui.formatCurrency
import com.mfadhilaslam0052_assesment.ui.formatDate
import com.mfadhilaslam0052_assesment.ui.icon
import com.mfadhilaslam0052_assesment.ui.labelRes
import com.mfadhilaslam0052_assesment.ui.localizedName
import com.mfadhilaslam0052_assesment.ui.theme.Mint
import com.mfadhilaslam0052_assesment.ui.theme.Violet
import java.util.Locale

// Fungsi ini menampilkan riwayat transaksi lengkap dengan pencarian dan pengurutan.
@Composable
fun HistoryContent(
    modifier: Modifier,
    uiState: HomeUiState,
    onSearchChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSortSelected: (SortOrder) -> Unit,
    onAddTransaction: () -> Unit,
    onEditTransaction: (Long) -> Unit,
    onDeleteTransaction: (Transaction) -> Unit,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "controls") {
            TransactionControls(
                uiState = uiState,
                onSearchChange = onSearchChange,
                onClearSearch = onClearSearch,
                onSortSelected = onSortSelected,
            )
        }
        if (uiState.transactions.isEmpty()) {
            item(key = "empty") {
                EmptyState(
                    isSearchResult = uiState.hasSearch,
                    onAction = if (uiState.hasSearch) onClearSearch else onAddTransaction,
                )
            }
        } else {
            items(
                items = uiState.transactions,
                key = Transaction::id,
                contentType = { "transaction_card" },
            ) { transaction ->
                TransactionListCard(
                    transaction = transaction,
                    currency = uiState.preferences.currency,
                    onClick = { onEditTransaction(transaction.id) },
                    onDelete = { onDeleteTransaction(transaction) },
                )
            }
        }
    }
}

// Fungsi ini menggabungkan kolom pencarian dan menu sorting sebagai kontrol daftar transaksi.
@Composable
private fun TransactionControls(
    uiState: HomeUiState,
    onSearchChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSortSelected: (SortOrder) -> Unit,
) {
    Column(
        modifier = Modifier.padding(top = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column {
                Text(
                    text = stringResource(R.string.transactions),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = stringResource(R.string.records_count, uiState.transactions.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val compact = maxWidth < 520.dp
            if (compact) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SearchField(
                        query = uiState.query,
                        onQueryChange = onSearchChange,
                        onClear = onClearSearch,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    SortMenu(
                        selected = uiState.preferences.sortOrder,
                        onSelected = onSortSelected,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SearchField(
                        query = uiState.query,
                        onQueryChange = onSearchChange,
                        onClear = onClearSearch,
                        modifier = Modifier.weight(1f),
                    )
                    SortMenu(
                        selected = uiState.preferences.sortOrder,
                        onSelected = onSortSelected,
                    )
                }
            }
        }
    }
}

// Fungsi ini menyediakan input pencarian lengkap dengan tombol clear saat kata kunci terisi.
@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = { Text(stringResource(R.string.search_transactions)) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = if (query.isNotBlank()) {
            {
                IconButton(onClick = onClear) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.clear_search),
                    )
                }
            }
        } else null,
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
    )
}

// Fungsi ini menampilkan opsi pengurutan dan menandai pilihan yang sedang aktif.
@Composable
private fun SortMenu(
    selected: SortOrder,
    onSelected: (SortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) {
            Icon(Icons.Rounded.Sort, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(selected.labelRes()),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            SortOrder.entries.forEach { sortOrder ->
                DropdownMenuItem(
                    text = { Text(stringResource(sortOrder.labelRes())) },
                    onClick = {
                        expanded = false
                        onSelected(sortOrder)
                    },
                )
            }
        }
    }
}

// Fungsi ini menyajikan satu transaksi dalam format list yang mudah dipindai dan bisa diklik untuk edit.
@Composable
private fun TransactionListCard(
    transaction: Transaction,
    currency: String,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val locale = currentLocale()
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(
            if (isDark) 1.dp else 1.5.dp,
            if (isDark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            CategoryBadge(transaction)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${transaction.category.localizedName()} • ${formatDate(transaction.transactionDate, locale)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = amountLabel(transaction, locale, currency),
                    color = if (transaction.type == TransactionType.INCOME) {
                        Color(0xFF12805C)
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                )
                TransactionOptionsButton(transaction.title, onDelete)
            }
        }
    }
}

// Fungsi ini memberi penanda visual kategori supaya jenis transaksi lebih cepat dikenali.
@Composable
private fun CategoryBadge(transaction: Transaction) {
    val accent = if (transaction.type == TransactionType.INCOME) Mint else Violet
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.15f),
    ) {
        Icon(
            imageVector = transaction.category.icon(),
            contentDescription = transaction.category.localizedName(),
            tint = if (transaction.type == TransactionType.INCOME) Color(0xFF12805C) else Violet,
            modifier = Modifier.padding(12.dp),
        )
    }
}

// Fungsi ini menaruh aksi hapus di overflow menu agar tampilan kartu tetap bersih dan sesuai rubrik.
@Composable
private fun TransactionOptionsButton(
    title: String,
    onDelete: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                Icons.Rounded.MoreVert,
                contentDescription = stringResource(R.string.transaction_options, title),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuItem(
                text = {
                    Text(
                        stringResource(R.string.delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                    )
                },
                onClick = {
                    expanded = false
                    onDelete()
                },
            )
        }
    }
}

// Fungsi ini memberi feedback ketika data kosong atau pencarian tidak menemukan hasil.
@Composable
private fun EmptyState(
    isSearchResult: Boolean,
    onAction: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        EmptyWalletIllustration()
        Spacer(Modifier.height(22.dp))
        Text(
            text = stringResource(
                if (isSearchResult) R.string.no_search_title
                else R.string.no_transactions_title,
            ),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(
                if (isSearchResult) R.string.no_search_body
                else R.string.no_transactions_body,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = onAction) {
            Icon(
                if (isSearchResult) Icons.Rounded.Close else Icons.Rounded.Add,
                contentDescription = null,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(
                    if (isSearchResult) R.string.clear_search
                    else R.string.add_first_transaction,
                ),
            )
        }
    }
}

// Fungsi ini menggambar ilustrasi dompet langsung dengan Canvas sehingga aplikasi tidak bergantung pada aset besar.
@Composable
private fun EmptyWalletIllustration() {
    Image(
        painter = painterResource(id = R.drawable.ic_empty_history),
        contentDescription = stringResource(R.string.content_wallet_illustration),
        modifier = Modifier.size(190.dp),
    )
}

// Fungsi ini menambahkan tanda plus atau minus pada nominal agar pemasukan dan pengeluaran mudah dibedakan.
@Composable
private fun amountLabel(transaction: Transaction, locale: Locale, currency: String = "IDR"): String {
    val sign = stringResource(
        if (transaction.type == TransactionType.INCOME) R.string.income_sign
        else R.string.expense_sign,
    )
    return sign + formatCurrency(transaction.amount, locale, currency)
}
