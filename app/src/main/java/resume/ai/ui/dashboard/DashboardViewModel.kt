package resume.ai.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import resume.ai.core.model.Resume
import resume.ai.data.repository.ResumeRepository
import resume.ai.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val resumeRepository: ResumeRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    init {
        viewModelScope.launch {
            resumeRepository.syncResumesFromCloud()
        }
    }

    val recentResumes: StateFlow<List<Resume>> = resumeRepository
        .getRecentResumes(5)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val resumeCount: StateFlow<Int> = resumeRepository
        .getResumeCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val exportCount: StateFlow<Int> = settingsRepository.settings
        .map { it.exportCount }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val avgAtsScore: StateFlow<Int?> = resumeRepository.getAllResumes()
        .map { resumes ->
            val scoredResumes = resumes.mapNotNull { it.latestAtsScore }
            if (scoredResumes.isEmpty()) null
            else scoredResumes.sum() / scoredResumes.size
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun createNewResume(onCreated: (String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val resume = Resume()
            resumeRepository.saveResume(resume)
            _isLoading.value = false
            onCreated(resume.id)
        }
    }

    fun deleteResume(resumeId: String) {
        viewModelScope.launch {
            resumeRepository.deleteResume(resumeId)
        }
    }
}
