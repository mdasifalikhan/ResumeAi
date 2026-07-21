package resume.ai.ui.manager

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import resume.ai.core.model.Resume
import resume.ai.data.repository.ResumeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResumeManagerViewModel @Inject constructor(
    private val resumeRepository: ResumeRepository,
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val resumes: StateFlow<List<Resume>> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isBlank()) resumeRepository.getAllResumes()
            else resumeRepository.searchResumes(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun deleteResume(id: String) {
        viewModelScope.launch { resumeRepository.deleteResume(id) }
    }

    fun duplicateResume(id: String) {
        viewModelScope.launch { resumeRepository.duplicateResume(id) }
    }

    fun archiveResume(id: String) {
        viewModelScope.launch { resumeRepository.archiveResume(id) }
    }

    fun renameResume(id: String, newTitle: String) {
        viewModelScope.launch { resumeRepository.renameResume(id, newTitle) }
    }

    fun createNewResume(onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val resume = Resume()
            resumeRepository.saveResume(resume)
            onCreated(resume.id)
        }
    }
}
