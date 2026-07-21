package resume.ai.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import resume.ai.core.model.*
import resume.ai.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setAutoSave(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoSave(enabled) }
    }

    fun setCloudBackup(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setCloudBackup(enabled) }
    }

    fun setAiProvider(provider: AiProviderType) {
        viewModelScope.launch { settingsRepository.setAiProvider(provider) }
    }

    fun setAiApiKey(key: String) {
        viewModelScope.launch { settingsRepository.setAiApiKey(key) }
    }

    fun setPageSize(size: PageSize) {
        viewModelScope.launch { settingsRepository.setPageSize(size) }
    }
}
