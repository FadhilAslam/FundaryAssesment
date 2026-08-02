package com.mfadhilaslam0052_assesment.ui.home

import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mfadhilaslam0052_assesment.R
import com.mfadhilaslam0052_assesment.ui.HomeUiState
import com.mfadhilaslam0052_assesment.ui.UserAvatar
import com.mfadhilaslam0052_assesment.ui.theme.Mint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FundaryTopBar(
    uiState: HomeUiState,
    onOpenProfile: () -> Unit,
    onOpenTaskReport: () -> Unit,
    onLanguageSelected: (String) -> Unit,
    onCurrencySelected: (String) -> Unit,
    onSeedSimulation: () -> Unit,
    onResetProgress: () -> Unit,
) {
    var showMenuModal by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showResetWarningDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var resetInputText by remember { mutableStateOf("") }
    val context = LocalContext.current

    val configuration = LocalConfiguration.current
    val appLocales = remember { AppCompatDelegate.getApplicationLocales() }
    val currentLanguage = remember(configuration, appLocales, uiState.preferences.language) {
        val appLang = if (!appLocales.isEmpty) appLocales[0]?.language else null
        appLang ?: uiState.preferences.language
    }

    val isIndonesian = remember(currentLanguage, uiState.preferences.language) {
        val lang = currentLanguage.lowercase()
        lang.startsWith("id") || lang.startsWith("in")
    }

    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    onClick = onOpenProfile,
                    color = Color.Transparent,
                    shape = CircleShape,
                    modifier = Modifier.size(34.dp),
                ) {
                    UserAvatar(
                        imageUri = uiState.preferences.userProfileImageUri,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
        ),
        actions = {
            IconButton(onClick = { showMenuModal = true }) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = stringResource(R.string.more_options),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
        },
    )

    if (showMenuModal) {
        GlassDialog(onDismissRequest = { showMenuModal = false }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.more_options),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )

                HorizontalDivider(color = Color.White.copy(alpha = 0.15f))

                // Option 1: Language Switcher (Opens Flag Popup)
                Surface(
                    onClick = {
                        showMenuModal = false
                        showLanguageDialog = true
                    },
                    color = Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = Color(0xFFFACC15))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (isIndonesian) "Bahasa" else "Language",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                            )
                            Text(
                                if (isIndonesian) "Bahasa Indonesia" else "English",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.7f),
                            )
                        }
                    }
                }

                // Option 2: App Information
                Surface(
                    onClick = {
                        showMenuModal = false
                        onOpenTaskReport()
                    },
                    color = Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Icon(Icons.Rounded.Analytics, contentDescription = null, tint = Color(0xFF60A5FA))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.task_report), style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text(
                                stringResource(R.string.task_report_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.7f),
                            )
                        }
                    }
                }

                // Option 4: Activate Simulation Data
                Surface(
                    onClick = {
                        showMenuModal = false
                        onSeedSimulation()
                        Toast.makeText(context, "Data simulasi berhasil diaktifkan!", Toast.LENGTH_SHORT).show()
                    },
                    color = Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, Color(0xFFFFDF00).copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFFFFDF00))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Aktifkan Data Simulasi", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text(
                                "Isi database dengan transaksi simulasi realistis",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.7f),
                            )
                        }
                    }
                }

                // Option 5: Multi-Verification Reset Progress
                Surface(
                    onClick = {
                        showMenuModal = false
                        showResetWarningDialog = true
                    },
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.reset_database), style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text(stringResource(R.string.reset_db_warning), style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }

    // Currency Selection Popup
    if (showCurrencyDialog) {
        GlassDialog(onDismissRequest = { showCurrencyDialog = false }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(stringResource(R.string.switch_currency), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Text(stringResource(R.string.reset_db_warning), style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.75f), textAlign = TextAlign.Center)

                val currencies = listOf("IDR" to "Rupiah (Rp)", "USD" to "US Dollar ($)")
                currencies.forEach { (code, label) ->
                    Surface(
                        onClick = {
                            showCurrencyDialog = false
                            onCurrencySelected(code)
                            Toast.makeText(context.applicationContext, context.applicationContext.getString(R.string.db_reset_success), Toast.LENGTH_SHORT).show()
                        },
                        color = if (uiState.preferences.currency == code) Mint.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (uiState.preferences.currency == code) Mint else Color.White.copy(alpha = 0.15f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(label, modifier = Modifier.padding(16.dp), color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    // Language Selection Popup Dialog with Flag Icons
    if (showLanguageDialog) {
        GlassDialog(onDismissRequest = { showLanguageDialog = false }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = if (isIndonesian) "Pilih Bahasa" else "Select Language",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )

                HorizontalDivider(color = Color.White.copy(alpha = 0.15f))

                // Indonesian Option (🇮🇩)
                Surface(
                    onClick = {
                        showLanguageDialog = false
                        onLanguageSelected("id")
                    },
                    color = if (isIndonesian) Color(0xFFFFDF00).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, if (isIndonesian) Color(0xFFFFDF00) else Color.White.copy(alpha = 0.15f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text("🇮🇩", style = MaterialTheme.typography.titleLarge)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Bahasa Indonesia",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                            Text(
                                "Indonesian (ID)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.7f),
                            )
                        }
                        if (isIndonesian) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFFFFDF00),
                            )
                        }
                    }
                }

                // English Option (🇺🇸)
                Surface(
                    onClick = {
                        showLanguageDialog = false
                        onLanguageSelected("en")
                    },
                    color = if (!isIndonesian) Color(0xFFFFDF00).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, if (!isIndonesian) Color(0xFFFFDF00) else Color.White.copy(alpha = 0.15f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text("🇺🇸", style = MaterialTheme.typography.titleLarge)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "English",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                            Text(
                                "English (US)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.7f),
                            )
                        }
                        if (!isIndonesian) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFFFFDF00),
                            )
                        }
                    }
                }
            }
        }
    }

    // Reset Progress Step 1: Warning Dialog
    if (showResetWarningDialog) {
        GlassDialog(onDismissRequest = { showResetWarningDialog = false }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(color = MaterialTheme.colorScheme.error.copy(alpha = 0.15f), shape = CircleShape) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.padding(14.dp))
                }
                Text(stringResource(R.string.reset_database), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Text(stringResource(R.string.reset_db_warning), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f), textAlign = TextAlign.Center)

                Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { showResetWarningDialog = false },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                    ) { Text(stringResource(R.string.cancel), color = Color.White) }

                    Button(
                        onClick = {
                            showResetWarningDialog = false
                            resetInputText = ""
                            showResetConfirmDialog = true
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    ) { Text(stringResource(R.string.reset_database)) }
                }
            }
        }
    }

    // Reset Progress Step 2: Multi-Verification Safety Code Input Dialog
    if (showResetConfirmDialog) {
        GlassDialog(onDismissRequest = { showResetConfirmDialog = false }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(stringResource(R.string.confirm_reset), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Text(stringResource(R.string.type_hapus_to_confirm), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f), textAlign = TextAlign.Center)

                OutlinedTextField(
                    value = resetInputText,
                    onValueChange = { resetInputText = it },
                    placeholder = { Text("HAPUS", color = Color.White.copy(alpha = 0.4f)) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = MaterialTheme.colorScheme.error,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                    ),
                )

                Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { showResetConfirmDialog = false },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                    ) { Text(stringResource(R.string.cancel), color = Color.White) }

                    Button(
                        onClick = {
                            showResetConfirmDialog = false
                            onResetProgress()
                            Toast.makeText(context.applicationContext, context.applicationContext.getString(R.string.db_reset_success), Toast.LENGTH_SHORT).show()
                        },
                        enabled = resetInputText.trim().equals("HAPUS", ignoreCase = true),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    ) { Text(stringResource(R.string.confirm_reset)) }
                }
            }
        }
    }
}
