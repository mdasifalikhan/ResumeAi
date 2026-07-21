package resume.ai.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import resume.ai.core.model.AiProviderType
import resume.ai.core.model.AppSettings
import resume.ai.core.model.PageSize
import resume.ai.core.model.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val AUTO_SAVE = booleanPreferencesKey("auto_save")
        val CLOUD_BACKUP = booleanPreferencesKey("cloud_backup")
        val AI_PROVIDER = stringPreferencesKey("ai_provider")
        val AI_API_KEY = stringPreferencesKey("ai_api_key")
        val PAGE_SIZE = stringPreferencesKey("page_size")
        val NOTIFICATIONS = booleanPreferencesKey("notifications")
        val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
        val EXPORT_COUNT = intPreferencesKey("export_count")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            themeMode = prefs[Keys.THEME_MODE]?.let { ThemeMode.valueOf(it) } ?: ThemeMode.SYSTEM,
            autoSave = prefs[Keys.AUTO_SAVE] ?: true,
            cloudBackup = prefs[Keys.CLOUD_BACKUP] ?: false,
            aiProvider = prefs[Keys.AI_PROVIDER]?.let { AiProviderType.valueOf(it) } ?: AiProviderType.MOCK,
            aiApiKey = prefs[Keys.AI_API_KEY] ?: "",
            defaultPageSize = prefs[Keys.PAGE_SIZE]?.let { PageSize.valueOf(it) } ?: PageSize.A4,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            isOnboardingComplete = prefs[Keys.ONBOARDING_COMPLETE] ?: false,
            exportCount = prefs[Keys.EXPORT_COUNT] ?: 0,
        )
    }

    val isOnboardingComplete: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_COMPLETE] ?: false
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAutoSave(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SAVE] = enabled }
    }

    suspend fun setCloudBackup(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CLOUD_BACKUP] = enabled }
    }

    suspend fun setAiProvider(provider: AiProviderType) {
        context.dataStore.edit { it[Keys.AI_PROVIDER] = provider.name }
    }

    suspend fun setAiApiKey(key: String) {
        context.dataStore.edit { it[Keys.AI_API_KEY] = key }
    }

    suspend fun setPageSize(size: PageSize) {
        context.dataStore.edit { it[Keys.PAGE_SIZE] = size.name }
    }

    suspend fun setNotifications(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun setOnboardingComplete(complete: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETE] = complete }
    }

    suspend fun incrementExportCount() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.EXPORT_COUNT] ?: 0
            prefs[Keys.EXPORT_COUNT] = current + 1
        }
    }
}
