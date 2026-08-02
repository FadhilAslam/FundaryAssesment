package com.mfadhilaslam0052_assesment.ui.form

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import com.mfadhilaslam0052_assesment.ui.home.GlassDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mfadhilaslam0052_assesment.R
import com.mfadhilaslam0052_assesment.domain.model.Transaction
import com.mfadhilaslam0052_assesment.domain.model.TransactionCategory
import com.mfadhilaslam0052_assesment.domain.model.TransactionDraft
import com.mfadhilaslam0052_assesment.domain.model.TransactionType
import com.mfadhilaslam0052_assesment.domain.validation.TransactionValidator
import com.mfadhilaslam0052_assesment.ui.FundaryViewModel
import com.mfadhilaslam0052_assesment.ui.SaveResult
import com.mfadhilaslam0052_assesment.ui.currentLocale
import com.mfadhilaslam0052_assesment.ui.formatDate
import com.mfadhilaslam0052_assesment.ui.icon
import com.mfadhilaslam0052_assesment.ui.localizedName
import com.mfadhilaslam0052_assesment.ui.messageRes
import com.mfadhilaslam0052_assesment.ui.sanitizeAmountInput
import com.mfadhilaslam0052_assesment.ui.theme.Coral
import com.mfadhilaslam0052_assesment.ui.theme.Mint
import com.mfadhilaslam0052_assesment.ui.theme.FundaryTheme
import java.util.Calendar
import kotlinx.coroutines.flow.flowOf

// Fungsi ini menentukan apakah form dipakai untuk tambah atau edit, lalu mengambil data existing dari ViewModel.
@Composable
fun TransactionFormRoute(
    transactionId: Long?,
    viewModel: FundaryViewModel,
    onNavigateUp: () -> Unit,
) {
    val transactionFlow = remember(transactionId) {
        transactionId?.let(viewModel::observeTransaction) ?: flowOf(null)
    }
    val existingTransaction by transactionFlow.collectAsStateWithLifecycle(initialValue = null)

    TransactionFormScreen(
        transactionId = transactionId,
        existingTransaction = existingTransaction,
        onNavigateUp = onNavigateUp,
        onSave = viewModel::saveTransaction,
    )
}

// Fungsi ini mengelola state seluruh input, validasi, Toast feedback, dan aksi simpan pada form transaksi.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionFormScreen(
    transactionId: Long?,
    existingTransaction: Transaction?,
    onNavigateUp: () -> Unit,
    onSave: (TransactionDraft, (SaveResult) -> Unit) -> Unit,
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val initialDate = remember { startOfToday() }

    var title by rememberSaveable(transactionId) { mutableStateOf("") }
    var amountInput by rememberSaveable(transactionId) { mutableStateOf("") }
    var typeName by rememberSaveable(transactionId) {
        mutableStateOf(TransactionType.EXPENSE.name)
    }
    var categoryName by rememberSaveable(transactionId) {
        mutableStateOf(TransactionCategory.FOOD.name)
    }
    var note by rememberSaveable(transactionId) { mutableStateOf("") }
    var selectedDate by rememberSaveable(transactionId) { mutableLongStateOf(initialDate) }
    var initialized by rememberSaveable(transactionId) { mutableStateOf(transactionId == null) }
    var isDirty by rememberSaveable(transactionId) { mutableStateOf(false) }
    var isSaving by rememberSaveable(transactionId) { mutableStateOf(false) }
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(existingTransaction?.id) {
        if (!initialized && existingTransaction != null) {
            title = existingTransaction.title
            amountInput = existingTransaction.amount.toString()
            typeName = existingTransaction.type.name
            categoryName = existingTransaction.category.name
            note = existingTransaction.note
            selectedDate = existingTransaction.transactionDate
            initialized = true
        }
    }

    val requestNavigateUp = {
        focusManager.clearFocus()
        if (isDirty) showDiscardDialog = true else onNavigateUp()
    }
    BackHandler(enabled = isDirty, onBack = requestNavigateUp)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(
                                if (transactionId == null) R.string.new_transaction
                                else R.string.edit_transaction,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = stringResource(R.string.transaction_details),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = requestNavigateUp) {
                        Icon(
                            Icons.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        if (!initialized) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .padding(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    TransactionTypeSelector(
                        selected = TransactionType.valueOf(typeName),
                        onSelected = {
                            typeName = it.name
                            categoryName = if (it == TransactionType.INCOME) {
                                TransactionCategory.SALARY.name
                            } else {
                                TransactionCategory.FOOD.name
                            }
                            isDirty = true
                        },
                    )

                    // Live Amount Display Hero Box
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp)),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        ),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = stringResource(R.string.amount_label).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Spacer(Modifier.height(2.dp))
                            val locale = currentLocale()
                            val formattedAmount = if (amountInput.isEmpty()) "0"
                            else try {
                                val num = amountInput.toLong()
                                java.text.NumberFormat.getNumberInstance(locale).format(num)
                            } catch (e: Exception) {
                                amountInput
                            }
                            Text(
                                text = "Rp $formattedAmount",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (typeName == TransactionType.INCOME.name) Mint else Coral,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it.take(60)
                            isDirty = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.title_label)) },
                        placeholder = { Text(stringResource(R.string.title_placeholder)) },
                        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            CategorySelector(
                                transactionType = TransactionType.valueOf(typeName),
                                selected = TransactionCategory.valueOf(categoryName),
                                onSelected = {
                                    categoryName = it.name
                                    isDirty = true
                                },
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            DateSelector(
                                selectedDate = selectedDate,
                                onDateSelected = {
                                    selectedDate = it
                                    isDirty = true
                                },
                            )
                        }
                    }

                    // Neumorphic Native Numeric Keypad
                    NeumorphicNumericKeypad(
                        onDigitClick = { digit ->
                            if (amountInput.length < 12) {
                                amountInput = (amountInput + digit).replace("^0+".toRegex(), "")
                                if (amountInput.isEmpty()) amountInput = "0"
                                isDirty = true
                            }
                        },
                        onBackspaceClick = {
                            if (amountInput.isNotEmpty()) {
                                amountInput = amountInput.dropLast(1)
                                isDirty = true
                            }
                        },
                        onClearClick = {
                            amountInput = ""
                            isDirty = true
                        },
                    )

                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            isSaving = true
                            val draft = TransactionDraft(
                                id = transactionId,
                                title = title,
                                amount = amountInput.toLongOrNull() ?: 0L,
                                type = TransactionType.valueOf(typeName),
                                category = TransactionCategory.valueOf(categoryName),
                                note = note,
                                transactionDate = selectedDate,
                            )
                            onSave(draft) { result ->
                                isSaving = false
                                when (result) {
                                    is SaveResult.Invalid -> Toast.makeText(
                                        context,
                                        result.error.messageRes(),
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                    SaveResult.Failure -> Toast.makeText(
                                        context,
                                        R.string.save_failed,
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                    is SaveResult.Success -> {
                                        val message = if (result.wasUpdate) {
                                            R.string.transaction_updated
                                        } else {
                                            R.string.transaction_saved
                                        }
                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                        isDirty = false
                                        onNavigateUp()
                                    }
                                }
                            }
                        },
                        enabled = !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Icon(Icons.Rounded.Check, contentDescription = null)
                            Spacer(Modifier.width(9.dp))
                            Text(
                                stringResource(
                                    if (transactionId == null) R.string.save_transaction
                                    else R.string.update_transaction,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDiscardDialog) {
        GlassDialog(onDismissRequest = { showDiscardDialog = false }) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.unsaved_changes_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )

                Text(
                    text = stringResource(R.string.unsaved_changes_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = { showDiscardDialog = false },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                    ) {
                        Text(stringResource(R.string.cancel), color = Color.White)
                    }

                    Button(
                        onClick = {
                            showDiscardDialog = false
                            isDirty = false
                            onNavigateUp()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                        ),
                    ) {
                        Text(stringResource(R.string.discard))
                    }
                }
            }
        }
    }
}

// Fungsi ini memberi konteks visual yang berbeda antara mode tambah data dan mode update.
@Composable
private fun FormHero(isEdit: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(24.dp),
            )
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primary,
        ) {
            Icon(
                imageVector = if (isEdit) Icons.Rounded.Edit else Icons.Rounded.Payments,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(13.dp),
            )
        }
        Column {
            Text(
                text = stringResource(
                    if (isEdit) R.string.edit_transaction else R.string.new_transaction,
                ),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = stringResource(R.string.transaction_details),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
            )
        }
    }
}

// Fungsi ini menampilkan pilihan pemasukan atau pengeluaran dengan kontrol yang mudah dipahami.
@Composable
private fun TransactionTypeSelector(
    selected: TransactionType,
    onSelected: (TransactionType) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        TransactionType.entries.forEach { type ->
            val isSelected = selected == type
            val accent = if (type == TransactionType.INCOME) Mint else Coral
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) accent else MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(16.dp),
                    ),
                color = if (isSelected) accent.copy(alpha = 0.16f)
                else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                onClick = { onSelected(type) },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (isSelected) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = stringResource(
                            if (type == TransactionType.INCOME) R.string.income
                            else R.string.expense,
                        ),
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

// Fungsi ini menampilkan kategori yang relevan berdasarkan jenis transaksi yang dipilih pengguna.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategorySelector(
    transactionType: TransactionType,
    selected: TransactionCategory,
    onSelected: (TransactionCategory) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val options = remember(transactionType) {
        if (transactionType == TransactionType.INCOME) {
            listOf(
                TransactionCategory.SALARY,
                TransactionCategory.FREELANCE,
                TransactionCategory.INVESTMENT,
                TransactionCategory.OTHER,
            )
        } else {
            listOf(
                TransactionCategory.FOOD,
                TransactionCategory.TRANSPORT,
                TransactionCategory.SHOPPING,
                TransactionCategory.BILLS,
                TransactionCategory.EDUCATION,
                TransactionCategory.HEALTH,
                TransactionCategory.ENTERTAINMENT,
                TransactionCategory.OTHER,
            )
        }
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
    ) {
        OutlinedTextField(
            value = selected.localizedName(),
            onValueChange = {},
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                .fillMaxWidth(),
            readOnly = true,
            singleLine = true,
            maxLines = 1,
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            label = { Text(stringResource(R.string.category_label)) },
            leadingIcon = { Icon(selected.icon(), contentDescription = null) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = RoundedCornerShape(16.dp),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category.localizedName()) },
                    leadingIcon = { Icon(category.icon(), contentDescription = null) },
                    trailingIcon = if (category == selected) {
                        { Icon(Icons.Rounded.Check, contentDescription = null) }
                    } else null,
                    onClick = {
                        expanded = false
                        onSelected(category)
                    },
                )
            }
        }
    }
}

// Fungsi ini membuka date picker dan membatasi pengguna agar tidak memilih tanggal masa depan.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateSelector(
    selectedDate: Long,
    onDateSelected: (Long) -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val locale = currentLocale()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showDatePicker = true },
    ) {
        OutlinedTextField(
            value = formatDate(selectedDate, locale),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            enabled = false,
            singleLine = true,
            maxLines = 1,
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            label = { Text(stringResource(R.string.date_label)) },
            leadingIcon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null) },
            trailingIcon = { Icon(Icons.Rounded.ExpandMore, contentDescription = null) },
            shape = RoundedCornerShape(14.dp),
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledBorderColor = MaterialTheme.colorScheme.outlineVariant,
                disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )
    }

    if (showDatePicker) {
        val datePickerState = androidx.compose.material3.rememberDatePickerState(
            initialSelectedDateMillis = selectedDate,
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let(onDateSelected)
                        showDatePicker = false
                    },
                    enabled = datePickerState.selectedDateMillis != null &&
                        (datePickerState.selectedDateMillis ?: Long.MAX_VALUE) <= endOfToday(),
                ) {
                    Text(stringResource(android.R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text(
                        text = stringResource(R.string.select_date),
                        modifier = Modifier.padding(start = 24.dp, top = 20.dp, end = 24.dp),
                    )
                },
            )
        }
    }
}

// Fungsi ini menampilkan papan tombol angka kalkulator (keypad numerik) khusus agar input nominal lebih cepat & nyaman.
@Composable
private fun NeumorphicNumericKeypad(
    onDigitClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current

    val keys = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("00", "0", "⌫"),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        keys.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { key ->
                    NeumorphicKey(
                        label = key,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            when (key) {
                                "⌫" -> onBackspaceClick()
                                else -> onDigitClick(key)
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

// Fungsi ini merender 1 tombol angka kalkulator numerik dengan efek elevated shadow.
@Composable
private fun NeumorphicKey(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp)),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        ),
        shadowElevation = 3.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (label == "⌫") {
                Icon(
                    imageVector = Icons.Rounded.ArrowBack,
                    contentDescription = "Backspace",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            } else {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

// Fungsi bantuan ini membuat nilai awal tanggal tepat di awal hari agar perbandingan waktu tetap stabil.
private fun startOfToday(): Long = Calendar.getInstance().run {
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
    timeInMillis
}

// Fungsi bantuan ini menentukan batas maksimal date picker sampai akhir hari ini.
private fun endOfToday(): Long = Calendar.getInstance().run {
    set(Calendar.HOUR_OF_DAY, 23)
    set(Calendar.MINUTE, 59)
    set(Calendar.SECOND, 59)
    set(Calendar.MILLISECOND, 999)
    timeInMillis
}

@Preview(
    name = "Fundary — Add transaction",
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
)
// Fungsi preview ini saya pakai untuk mengecek layout form secara cepat dari Android Studio.
@Composable
private fun TransactionFormPreview() {
    FundaryTheme {
        TransactionFormScreen(
            transactionId = null,
            existingTransaction = null,
            onNavigateUp = {},
            onSave = { _, _ -> },
        )
    }
}
