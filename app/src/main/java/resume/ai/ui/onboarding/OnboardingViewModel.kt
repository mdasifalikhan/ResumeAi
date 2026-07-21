package resume.ai.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import resume.ai.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val resumeRepository: resume.ai.data.repository.ResumeRepository
) : ViewModel() {

    private val _fullName = kotlinx.coroutines.flow.MutableStateFlow("")
    val fullName: kotlinx.coroutines.flow.StateFlow<String> = _fullName.asStateFlow()

    private val _email = kotlinx.coroutines.flow.MutableStateFlow("")
    val email: kotlinx.coroutines.flow.StateFlow<String> = _email.asStateFlow()

    private val _jobTitle = kotlinx.coroutines.flow.MutableStateFlow("")
    val jobTitle: kotlinx.coroutines.flow.StateFlow<String> = _jobTitle.asStateFlow()

    fun onFullNameChange(name: String) { _fullName.value = name }
    fun onEmailChange(email: String) { _email.value = email }
    fun onJobTitleChange(title: String) { _jobTitle.value = title }

    fun completeOnboarding() {
        viewModelScope.launch {
            val nameParts = _fullName.value.trim().split(" ", limit = 2)
            val firstName = nameParts.getOrNull(0) ?: ""
            val lastName = nameParts.getOrNull(1) ?: ""

            val resumeTitle = if (_jobTitle.value.isNotBlank()) {
                "${_jobTitle.value} Resume"
            } else if (_fullName.value.isNotBlank()) {
                "${_fullName.value}'s Resume"
            } else {
                "My First Resume"
            }

            val initialResume = resume.ai.core.model.Resume(
                title = resumeTitle,
                personalInfo = resume.ai.core.model.PersonalInfo(
                    firstName = firstName,
                    lastName = lastName,
                    email = _email.value.trim(),
                    jobTitle = _jobTitle.value.trim()
                )
            )
            resumeRepository.saveResume(initialResume)
            settingsRepository.setOnboardingComplete(true)
        }
    }
}
