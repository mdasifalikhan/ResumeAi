package resume.ai.ui.builder

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import resume.ai.ai.AiProvider
import resume.ai.core.model.*
import resume.ai.data.repository.ResumeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BuilderUiState(
    val resume: Resume = Resume(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isAiGenerating: Boolean = false,
    val aiResult: String? = null,
    val error: String? = null,
    val expandedSection: SectionType? = SectionType.PERSONAL_INFO,
)

@HiltViewModel
class ResumeBuilderViewModel @Inject constructor(
    private val resumeRepository: ResumeRepository,
    private val aiProvider: AiProvider,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val resumeId: String = savedStateHandle.get<String>("resumeId") ?: ""

    private val _uiState = MutableStateFlow(BuilderUiState())
    val uiState: StateFlow<BuilderUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<BuilderEvent>()
    val events = _events.asSharedFlow()

    private var autoSaveJob: Job? = null

    init {
        loadResume()
    }

    private fun loadResume() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val resume = resumeRepository.getResumeByIdOnce(resumeId)
            if (resume != null) {
                _uiState.update { it.copy(resume = resume, isLoading = false) }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    // --- Section expansion ---
    fun toggleSection(sectionType: SectionType) {
        _uiState.update {
            it.copy(expandedSection = if (it.expandedSection == sectionType) null else sectionType)
        }
    }

    // --- Personal Info ---
    fun updatePersonalInfo(personalInfo: PersonalInfo) {
        updateResume { it.copy(personalInfo = personalInfo) }
    }

    // --- Summary ---
    fun updateSummary(summary: String) {
        updateResume { it.copy(summary = summary) }
    }

    // --- Experience ---
    fun addExperience() {
        updateResume { it.copy(experiences = it.experiences + Experience()) }
    }

    fun updateExperience(index: Int, experience: Experience) {
        updateResume { resume ->
            resume.copy(experiences = resume.experiences.toMutableList().also { it[index] = experience })
        }
    }

    fun removeExperience(index: Int) {
        updateResume { resume ->
            resume.copy(experiences = resume.experiences.toMutableList().also { it.removeAt(index) })
        }
    }

    // --- Education ---
    fun addEducation() {
        updateResume { it.copy(educations = it.educations + Education()) }
    }

    fun updateEducation(index: Int, education: Education) {
        updateResume { resume ->
            resume.copy(educations = resume.educations.toMutableList().also { it[index] = education })
        }
    }

    fun removeEducation(index: Int) {
        updateResume { resume ->
            resume.copy(educations = resume.educations.toMutableList().also { it.removeAt(index) })
        }
    }

    // --- Skills ---
    fun addSkill(skill: Skill = Skill()) {
        updateResume { it.copy(skills = it.skills + skill) }
    }

    fun updateSkill(index: Int, skill: Skill) {
        updateResume { resume ->
            resume.copy(skills = resume.skills.toMutableList().also { it[index] = skill })
        }
    }

    fun removeSkill(index: Int) {
        updateResume { resume ->
            resume.copy(skills = resume.skills.toMutableList().also { it.removeAt(index) })
        }
    }

    // --- Projects ---
    fun addProject() {
        updateResume { it.copy(projects = it.projects + Project()) }
    }

    fun updateProject(index: Int, project: Project) {
        updateResume { resume ->
            resume.copy(projects = resume.projects.toMutableList().also { it[index] = project })
        }
    }

    fun removeProject(index: Int) {
        updateResume { resume ->
            resume.copy(projects = resume.projects.toMutableList().also { it.removeAt(index) })
        }
    }

    // --- Certifications ---
    fun addCertification() {
        updateResume { it.copy(certifications = it.certifications + Certification()) }
    }

    fun updateCertification(index: Int, cert: Certification) {
        updateResume { resume ->
            resume.copy(certifications = resume.certifications.toMutableList().also { it[index] = cert })
        }
    }

    fun removeCertification(index: Int) {
        updateResume { resume ->
            resume.copy(certifications = resume.certifications.toMutableList().also { it.removeAt(index) })
        }
    }

    // --- Achievements ---
    fun addAchievement() {
        updateResume { it.copy(achievements = it.achievements + Achievement()) }
    }

    fun updateAchievement(index: Int, achievement: Achievement) {
        updateResume { resume ->
            resume.copy(achievements = resume.achievements.toMutableList().also { it[index] = achievement })
        }
    }

    fun removeAchievement(index: Int) {
        updateResume { resume ->
            resume.copy(achievements = resume.achievements.toMutableList().also { it.removeAt(index) })
        }
    }

    // --- Languages ---
    fun addLanguage() {
        updateResume { it.copy(languages = it.languages + Language()) }
    }

    fun updateLanguage(index: Int, language: Language) {
        updateResume { resume ->
            resume.copy(languages = resume.languages.toMutableList().also { it[index] = language })
        }
    }

    fun removeLanguage(index: Int) {
        updateResume { resume ->
            resume.copy(languages = resume.languages.toMutableList().also { it.removeAt(index) })
        }
    }

    // --- Title ---
    fun updateTitle(title: String) {
        updateResume { it.copy(title = title) }
    }

    // --- AI Features ---
    fun generateSummary() {
        viewModelScope.launch {
            _uiState.update { it.copy(isAiGenerating = true) }
            try {
                val resume = _uiState.value.resume
                val summary = aiProvider.generateSummary(
                    jobTitle = resume.personalInfo.jobTitle,
                    experience = resume.experiences.joinToString(", ") { it.jobTitle },
                    skills = resume.skills.joinToString(", ") { it.name },
                )
                updateResume { it.copy(summary = summary) }
                _uiState.update { it.copy(isAiGenerating = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isAiGenerating = false, error = e.message) }
            }
        }
    }

    fun generateBullets(experienceIndex: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAiGenerating = true) }
            try {
                val exp = _uiState.value.resume.experiences.getOrNull(experienceIndex) ?: return@launch
                val bullets = aiProvider.generateBulletPoints(
                    jobTitle = exp.jobTitle,
                    company = exp.company,
                    description = exp.description,
                )
                updateExperience(experienceIndex, exp.copy(bullets = bullets))
                _uiState.update { it.copy(isAiGenerating = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isAiGenerating = false, error = e.message) }
            }
        }
    }

    fun suggestSkills() {
        viewModelScope.launch {
            _uiState.update { it.copy(isAiGenerating = true) }
            try {
                val resume = _uiState.value.resume
                val suggestions = aiProvider.suggestSkills(
                    jobTitle = resume.personalInfo.jobTitle,
                    existingSkills = resume.skills.map { it.name },
                )
                suggestions.forEach { skillName ->
                    addSkill(Skill(name = skillName))
                }
                _uiState.update { it.copy(isAiGenerating = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isAiGenerating = false, error = e.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun clearAiResult() {
        _uiState.update { it.copy(aiResult = null) }
    }

    // --- Internal ---
    private fun updateResume(transform: (Resume) -> Resume) {
        _uiState.update { state ->
            state.copy(resume = transform(state.resume))
        }
        scheduleAutoSave()
    }

    private fun scheduleAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(2000) // Debounce 2 seconds
            saveResume()
        }
    }

    fun saveResume() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            resumeRepository.saveResume(_uiState.value.resume)
            _uiState.update { it.copy(isSaving = false) }
        }
    }
}

sealed interface BuilderEvent {
    data object SaveSuccess : BuilderEvent
    data class Error(val message: String) : BuilderEvent
}
