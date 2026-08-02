package com.mfadhilaslam0052_assesment.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mfadhilaslam0052_assesment.domain.model.SortOrder
import com.mfadhilaslam0052_assesment.domain.model.ViewMode
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.userPreferencesDataStore by preferencesDataStore(
    name = "user_preferences",
)

data class UserPreferences(
    val viewMode: ViewMode = ViewMode.LIST,
    val hideBalance: Boolean = false,
    val sortOrder: SortOrder = SortOrder.NEWEST,
    val language: String = "id",
    val currency: String = "IDR",
    val isDarkMode: Boolean = true,
    val completedOnboarding: Boolean = false,
    val userName: String = "Muhammad Fadhil Aslam",
    val userPhone: String = "+62 812-1269-6596",
    val userProfileImageUri: String = "",
)

class UserPreferencesRepository(
    private val context: Context,
) {
    // Flow ini membaca preferensi tersimpan dan memberi nilai default yang aman kalau aplikasi baru dipasang.
    val preferences: Flow<UserPreferences> = context.userPreferencesDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw exception
        }
        .map { values ->
            UserPreferences(
                viewMode = values[Keys.VIEW_MODE]
                    ?.let { stored -> ViewMode.entries.firstOrNull { it.name == stored } }
                    ?: ViewMode.LIST,
                hideBalance = values[Keys.HIDE_BALANCE] ?: false,
                sortOrder = values[Keys.SORT_ORDER]
                    ?.let { stored -> SortOrder.entries.firstOrNull { it.name == stored } }
                    ?: SortOrder.NEWEST,
                language = values[Keys.LANGUAGE] ?: "id",
                currency = values[Keys.CURRENCY] ?: "IDR",
                isDarkMode = values[Keys.IS_DARK_MODE] ?: true,
                completedOnboarding = values[Keys.COMPLETED_ONBOARDING] ?: false,
                userName = values[Keys.USER_NAME] ?: "Muhammad Fadhil Aslam",
                userPhone = values[Keys.USER_PHONE] ?: "+62 812-1269-6596",
                userProfileImageUri = values[Keys.USER_PROFILE_IMAGE_URI] ?: "",
            )
        }

    suspend fun setViewMode(viewMode: ViewMode) {
        context.userPreferencesDataStore.edit { it[Keys.VIEW_MODE] = viewMode.name }
    }

    suspend fun setHideBalance(hidden: Boolean) {
        context.userPreferencesDataStore.edit { it[Keys.HIDE_BALANCE] = hidden }
    }

    suspend fun setSortOrder(sortOrder: SortOrder) {
        context.userPreferencesDataStore.edit { it[Keys.SORT_ORDER] = sortOrder.name }
    }

    suspend fun setLanguage(language: String) {
        context.userPreferencesDataStore.edit { it[Keys.LANGUAGE] = language }
    }

    suspend fun setCurrency(currency: String) {
        context.userPreferencesDataStore.edit { it[Keys.CURRENCY] = currency }
    }

    suspend fun setDarkMode(isDark: Boolean) {
        context.userPreferencesDataStore.edit { it[Keys.IS_DARK_MODE] = isDark }
    }

    suspend fun setCompletedOnboarding(completed: Boolean) {
        context.userPreferencesDataStore.edit { it[Keys.COMPLETED_ONBOARDING] = completed }
    }

    suspend fun setUserName(name: String) {
        context.userPreferencesDataStore.edit { it[Keys.USER_NAME] = name }
    }

    suspend fun setUserPhone(phone: String) {
        context.userPreferencesDataStore.edit { it[Keys.USER_PHONE] = phone }
    }

    suspend fun setUserProfileImageUri(uri: String) {
        context.userPreferencesDataStore.edit { it[Keys.USER_PROFILE_IMAGE_URI] = uri }
    }

    private object Keys {
        val VIEW_MODE = stringPreferencesKey("view_mode")
        val HIDE_BALANCE = booleanPreferencesKey("hide_balance")
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val LANGUAGE = stringPreferencesKey("language")
        val CURRENCY = stringPreferencesKey("currency")
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val COMPLETED_ONBOARDING = booleanPreferencesKey("completed_onboarding")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val USER_PROFILE_IMAGE_URI = stringPreferencesKey("user_profile_image_uri")
    }
}
