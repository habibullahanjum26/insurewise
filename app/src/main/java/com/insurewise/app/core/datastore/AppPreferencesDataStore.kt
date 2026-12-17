package com.insurewise.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.insureWiseDataStore: DataStore<Preferences> by preferencesDataStore(name = "insurewise_prefs")

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}

data class AppSettingsSnapshot(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val readerTextScale: Float = 1.0f,
    val analyticsConsent: Boolean = false,
    val crashlyticsConsent: Boolean = false,
    val personalizedAdsConsent: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val lastReadChapterId: Int = 1,
    val lastReadScrollOffset: Int = 0,
    val lastInterstitialShownAt: Long = 0L,
    val rewardedBonusActiveUntil: Long = 0L
)

@Singleton
class AppPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val READER_TEXT_SCALE = floatPreferencesKey("reader_text_scale")
        val ANALYTICS_CONSENT = booleanPreferencesKey("analytics_consent")
        val CRASHLYTICS_CONSENT = booleanPreferencesKey("crashlytics_consent")
        val PERSONALIZED_ADS_CONSENT = booleanPreferencesKey("personalized_ads_consent")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val LAST_READ_CHAPTER_ID = intPreferencesKey("last_read_chapter_id")
        val LAST_READ_SCROLL_OFFSET = intPreferencesKey("last_read_scroll_offset")
        val LAST_INTERSTITIAL_SHOWN_AT = longPreferencesKey("last_interstitial_shown_at")
        val REWARDED_BONUS_UNTIL = longPreferencesKey("rewarded_bonus_until")
    }

    val settingsFlow: Flow<AppSettingsSnapshot> = context.insureWiseDataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME_MODE]?.let { raw ->
            ThemeMode.entries.firstOrNull { it.name == raw }
        } ?: ThemeMode.DARK
        AppSettingsSnapshot(
            themeMode = theme,
            readerTextScale = (prefs[Keys.READER_TEXT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.45f),
            analyticsConsent = prefs[Keys.ANALYTICS_CONSENT] ?: false,
            crashlyticsConsent = prefs[Keys.CRASHLYTICS_CONSENT] ?: false,
            personalizedAdsConsent = prefs[Keys.PERSONALIZED_ADS_CONSENT] ?: false,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            lastReadChapterId = prefs[Keys.LAST_READ_CHAPTER_ID] ?: 1,
            lastReadScrollOffset = prefs[Keys.LAST_READ_SCROLL_OFFSET] ?: 0,
            lastInterstitialShownAt = prefs[Keys.LAST_INTERSTITIAL_SHOWN_AT] ?: 0L,
            rewardedBonusActiveUntil = prefs[Keys.REWARDED_BONUS_UNTIL] ?: 0L
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.insureWiseDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setReaderTextScale(scale: Float) {
        context.insureWiseDataStore.edit { it[Keys.READER_TEXT_SCALE] = scale.coerceIn(0.85f, 1.45f) }
    }

    suspend fun setAnalyticsConsent(granted: Boolean) {
        context.insureWiseDataStore.edit { it[Keys.ANALYTICS_CONSENT] = granted }
    }

    suspend fun setCrashlyticsConsent(granted: Boolean) {
        context.insureWiseDataStore.edit { it[Keys.CRASHLYTICS_CONSENT] = granted }
    }

    suspend fun setPersonalizedAdsConsent(granted: Boolean) {
        context.insureWiseDataStore.edit { it[Keys.PERSONALIZED_ADS_CONSENT] = granted }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.insureWiseDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun saveReadingPosition(chapterId: Int, scrollOffset: Int) {
        context.insureWiseDataStore.edit {
            it[Keys.LAST_READ_CHAPTER_ID] = chapterId
            it[Keys.LAST_READ_SCROLL_OFFSET] = scrollOffset
        }
    }

    suspend fun markInterstitialShown(timestampMillis: Long) {
        context.insureWiseDataStore.edit { it[Keys.LAST_INTERSTITIAL_SHOWN_AT] = timestampMillis }
    }

    suspend fun setRewardedBonusUntil(timestampMillis: Long) {
        context.insureWiseDataStore.edit { it[Keys.REWARDED_BONUS_UNTIL] = timestampMillis }
    }

    suspend fun clearAllPreferences() {
        context.insureWiseDataStore.edit { it.clear() }
    }
}
