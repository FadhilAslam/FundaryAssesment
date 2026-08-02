package com.mfadhilaslam0052_assesment

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mfadhilaslam0052_assesment.ui.FundaryApp
import com.mfadhilaslam0052_assesment.ui.FundaryViewModel
import com.mfadhilaslam0052_assesment.ui.FundaryViewModelFactory
import com.mfadhilaslam0052_assesment.ui.theme.FundaryTheme
import java.util.Locale

class MainActivity : AppCompatActivity() {
    // Fungsi ini saya pakai sebagai pintu masuk aplikasi, lalu semua dependency dan UI Compose disiapkan di sini.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as FundaryApplication).container
        val factory = FundaryViewModelFactory(
            transactionRepository = container.transactionRepository,
            preferencesRepository = container.preferencesRepository,
        )

        setContent {
            val financeViewModel: FundaryViewModel = viewModel(factory = factory)
            val uiState by financeViewModel.uiState.collectAsStateWithLifecycle()

            val currentContext = LocalContext.current
            val localizedTuple = remember(uiState.preferences.language) {
                val targetLang = if (uiState.preferences.language.startsWith("id") || uiState.preferences.language.startsWith("in")) "id" else "en"
                val locale = Locale(targetLang)
                Locale.setDefault(locale)
                val config = Configuration(currentContext.resources.configuration)
                config.setLocale(locale)
                config.setLayoutDirection(locale)
                val ctx = currentContext.createConfigurationContext(config)
                ctx to config
            }

            CompositionLocalProvider(
                LocalContext provides localizedTuple.first,
                androidx.compose.ui.platform.LocalConfiguration provides localizedTuple.second,
                androidx.activity.compose.LocalActivityResultRegistryOwner provides this@MainActivity,
            ) {
                FundaryTheme(darkTheme = uiState.preferences.isDarkMode) {
                    FundaryApp(
                        viewModel = financeViewModel,
                        onLanguageSelected = { langTag ->
                            val normalizedTag = if (langTag.startsWith("id") || langTag.startsWith("in")) "id" else "en"
                            financeViewModel.setLanguage(normalizedTag)
                            setLanguage(normalizedTag)
                        },
                    )
                }
            }
        }
    }

    // Fungsi ini mengganti bahasa aplikasi sesuai pilihan pengguna dan memperbarui konfigurasi UI secara instan.
    private fun setLanguage(languageTag: String) {
        val normalizedTag = if (languageTag.startsWith("id") || languageTag.startsWith("in")) "id" else "en"
        val currentLocales = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        if (!currentLocales.startsWith(normalizedTag)) {
            AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(normalizedTag),
            )
            recreate()
        }
    }
}
