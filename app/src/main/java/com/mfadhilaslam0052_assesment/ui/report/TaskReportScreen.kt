package com.mfadhilaslam0052_assesment.ui.report

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mfadhilaslam0052_assesment.R
import com.mfadhilaslam0052_assesment.ui.HomeUiState
import com.mfadhilaslam0052_assesment.ui.UserAvatar

// Fungsi ini menampilkan informasi spesifikasi aplikasi, daftar fitur teknis, serta arsitektur software.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskReportScreen(
    uiState: HomeUiState = HomeUiState(),
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.task_report),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            // 1. PENJELASAN APLIKASI
            SectionHeader(
                icon = Icons.Rounded.AccountBalanceWallet,
                iconTint = Color(0xFF60A5FA),
                title = "Penjelasan Aplikasi Fundary",
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color(0xFF60A5FA).copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Fundary – Personal Finance Management Application",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF60A5FA),
                    )
                    Text(
                        text = "Aplikasi manajemen keuangan pribadi berbasis Jetpack Compose dan Room Database yang dirancang khusus untuk mempermudah pencatatan, analisis cashflow real-time, serta pengelolaan keuangan harian dengan antarmuka yang sangat responsif, modern, dan aman.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // 2. DAFTAR FITUR APLIKASI
            SectionHeader(
                icon = Icons.Rounded.CheckCircle,
                iconTint = Color(0xFF34D399),
                title = "Daftar Fitur Aplikasi",
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FeatureCard(
                    number = "1",
                    title = "Manajemen Transaksi Keuangan Real-Time",
                    description = "Fitur Tambah, Edit, dan Hapus (CRUD) transaksi keuangan dengan validasi komprehensif (Judul, Nominal > 0, Kategori, Tanggal, dan Catatan).",
                )
                FeatureCard(
                    number = "2",
                    title = "Dashboard Keuangan Interaktif & Privasi Saldo",
                    description = "Menampilkan Saldo Bersih (Net Balance), Total Pemasukan, dan Total Pengeluaran dengan fitur penyembunyian saldo untuk privasi.",
                )
                FeatureCard(
                    number = "3",
                    title = "Fitur Pencarian, Filter & Pengurutan Canggih",
                    description = "Pencarian transaksi instan berdasarkan kata kunci, serta pengurutan berdasarkan Terbaru, Terlama, Nominal Terbesar, Nominal Terkecil, dan Nama A–Z.",
                )
                FeatureCard(
                    number = "4",
                    title = "Dua Mode Tampilan: Daftar (List) & Grid Dynamic",
                    description = "Pengguna dapat dengan mudah beralih antara tampilan daftar ringkas (LazyColumn) dan tampilan grid kartu (LazyVerticalGrid).",
                )
                FeatureCard(
                    number = "5",
                    title = "Grafik Cash Flow & Distribusi Pengeluaran",
                    description = "Visualisasi grafik batang rasio Pemasukan vs Pengeluaran bulanan serta breakdown persentase pengeluaran per kategori.",
                )
                FeatureCard(
                    number = "6",
                    title = "Sistem i18n Bahasa Dinamis 100%",
                    description = "Dukungan Bahasa Indonesia dan Bahasa Inggris dinamis 100% tanpa restart aplikasi.",
                )
                FeatureCard(
                    number = "7",
                    title = "Layar Profil & Informasi Aplikasi",
                    description = "Halaman profil khusus dan layar informasi spesifikasi aplikasi lengkap dengan rincian fitur dan arsitektur software.",
                )
            }

            // 4. PENJELASAN KODE & ARSITEKTUR
            SectionHeader(
                icon = Icons.Rounded.Code,
                iconTint = Color(0xFFA78BFA),
                title = "Penjelasan Kode & Arsitektur Teknis",
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ArchitectureRow(
                        title = "Arsitektur MVVM + UDF (Unidirectional Data Flow)",
                        description = "State aplikasi dikelola terpusat pada FundaryViewModel menggunakan StateFlow dan memancar secara searah ke komponen UI Compose.",
                    )
                    ArchitectureRow(
                        title = "Penyimpanan Lokal: Room Database (SQLite)",
                        description = "TransactionDatabase, TransactionDao, dan TransactionEntity mengelola kueri data lokal dengan Flow reaktif otomatis.",
                    )
                    ArchitectureRow(
                        title = "Performa & Caching: StateIn(SharingStarted.Eagerly)",
                        description = "State UI di-cache sejak instansiasi ViewModel sehingga aplikasi terbuka instan tanpa jeda loading.",
                    )
                    ArchitectureRow(
                        title = "Penyimpanan Preferensi: Jetpack DataStore",
                        description = "UserPreferencesRepository menyimpan preferensi bahasa, mata uang, urutan, dan mode tampilan secara terenkripsi.",
                    )
                    ArchitectureRow(
                        title = "Desain UI: Jetpack Compose + Material 3 System",
                        description = "Seluruh antarmuka dibangun deklaratif menggunakan Material 3, Custom Glassmorphism, Haptic Feedback, dan Animasi.",
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// Fungsi ini menampilkan judul seksi laporan dengan ikon berwarna khas.
@Composable
private fun SectionHeader(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            color = iconTint.copy(alpha = 0.15f),
            shape = CircleShape,
            modifier = Modifier.size(36.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

// Fungsi ini menampilkan baris informasi laporan dengan ikon, label, dan nilai.
@Composable
private fun ReportInfoRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp),
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

// Fungsi ini menampilkan kartu fitur teknis aplikasi lengkap dengan nomor urut.
@Composable
private fun FeatureCard(
    number: String,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                color = Color(0xFFFFDF00).copy(alpha = 0.18f),
                shape = CircleShape,
                modifier = Modifier.size(28.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = number,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFFDF00),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

// Fungsi ini menampilkan poin penjelasan arsitektur perangkat lunak pada laporan.
@Composable
private fun ArchitectureRow(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "• $title",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFDF00),
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}
