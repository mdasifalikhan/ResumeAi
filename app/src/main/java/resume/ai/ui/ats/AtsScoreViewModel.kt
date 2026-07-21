package resume.ai.ui.ats

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import resume.ai.ai.AiProvider
import resume.ai.core.model.AtsScore
import resume.ai.core.model.Resume
import resume.ai.data.repository.ResumeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AtsUiState(
    val resume: Resume? = null,
    val score: AtsScore? = null,
    val isLoading: Boolean = true,
    val isScoring: Boolean = false,
    val jobDescription: String = "",
)

@HiltViewModel
class AtsScoreViewModel @Inject constructor(
    private val resumeRepository: ResumeRepository,
    private val aiProvider: AiProvider,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val resumeId: String = savedStateHandle.get<String>("resumeId") ?: ""

    private val _uiState = MutableStateFlow(AtsUiState())
    val uiState: StateFlow<AtsUiState> = _uiState.asStateFlow()

    init {
        loadAndScore()
    }

    private fun loadAndScore() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val resume = resumeRepository.getResumeByIdOnce(resumeId)
            _uiState.update { it.copy(resume = resume, isLoading = false) }
            if (resume != null) {
                scoreResume(resume)
            }
        }
    }

    private fun scoreResume(resume: Resume) {
        viewModelScope.launch {
            _uiState.update { it.copy(isScoring = true) }
            try {
                val score = aiProvider.scoreResume(resume, _uiState.value.jobDescription)
                val updatedResume = resume.copy(latestAtsScore = score.overallScore)
                resumeRepository.saveResume(updatedResume)
                _uiState.update { it.copy(score = score, resume = updatedResume, isScoring = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isScoring = false) }
            }
        }
    }

    fun updateJobDescription(jobDescription: String) {
        _uiState.update { it.copy(jobDescription = jobDescription) }
    }

    fun rescore() {
        _uiState.value.resume?.let { scoreResume(it) }
    }
}
