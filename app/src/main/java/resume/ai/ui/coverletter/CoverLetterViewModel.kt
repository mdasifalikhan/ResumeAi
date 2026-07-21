package resume.ai.ui.coverletter

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import resume.ai.ai.AiProvider
import resume.ai.core.model.Resume
import resume.ai.data.repository.ResumeRepository
import javax.inject.Inject

data class CoverLetterUiState(
    val resume: Resume? = null,
    val isLoadingResume: Boolean = true,
    val isGenerating: Boolean = false,
    val targetJobTitle: String = "",
    val targetCompany: String = "",
    val jobDescription: String = "",
    val generatedCoverLetter: String = ""
)

@HiltViewModel
class CoverLetterViewModel @Inject constructor(
    private val resumeRepository: ResumeRepository,
    private val aiProvider: AiProvider,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val resumeId: String = savedStateHandle.get<String>("resumeId") ?: ""

    private val _uiState = MutableStateFlow(CoverLetterUiState())
    val uiState: StateFlow<CoverLetterUiState> = _uiState.asStateFlow()

    init {
        loadResume()
    }

    private fun loadResume() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingResume = true) }
            val resume = resumeRepository.getResumeByIdOnce(resumeId)
            _uiState.update { it.copy(resume = resume, isLoadingResume = false) }
        }
    }

    fun updateJobTitle(title: String) {
        _uiState.update { it.copy(targetJobTitle = title) }
    }

    fun updateCompany(company: String) {
        _uiState.update { it.copy(targetCompany = company) }
    }

    fun updateJobDescription(desc: String) {
        _uiState.update { it.copy(jobDescription = desc) }
    }
    
    fun updateGeneratedCoverLetter(text: String) {
        _uiState.update { it.copy(generatedCoverLetter = text) }
    }

    fun generateCoverLetter() {
        val resume = _uiState.value.resume ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true) }
            try {
                val result = aiProvider.generateCoverLetter(
                    resume = resume,
                    jobTitle = _uiState.value.targetJobTitle,
                    company = _uiState.value.targetCompany,
                    jobDescription = _uiState.value.jobDescription
                )
                _uiState.update { it.copy(generatedCoverLetter = result, isGenerating = false) }
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update { it.copy(generatedCoverLetter = "Error generating cover letter. Please try again.", isGenerating = false) }
            }
        }
    }
}
