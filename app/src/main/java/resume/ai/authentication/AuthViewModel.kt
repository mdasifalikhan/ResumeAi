package resume.ai.authentication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseUser
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import resume.ai.backup.SyncWorker

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMsg = MutableStateFlow<String?>(null)
    val errorMsg: StateFlow<String?> = _errorMsg

    val currentUser: StateFlow<FirebaseUser?> = authRepository.getAuthState()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = authRepository.getCurrentUser()
        )

    fun signInWithGoogle(credential: AuthCredential) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMsg.value = null
            val result = authRepository.signInWithCredential(credential)
            if (result.isFailure) {
                _errorMsg.value = result.exceptionOrNull()?.message ?: "Sign in failed"
            }
            _isLoading.value = false
        }
    }

    fun signInWithEmailAndPassword(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _errorMsg.value = "Email and password cannot be empty"
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _errorMsg.value = null
            val result = authRepository.signInWithEmailAndPassword(email, password)
            if (result.isFailure) {
                _errorMsg.value = result.exceptionOrNull()?.message ?: "Sign in failed"
            }
            _isLoading.value = false
        }
    }

    fun signUpWithEmailAndPassword(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _errorMsg.value = "Email and password cannot be empty"
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _errorMsg.value = null
            val result = authRepository.signUpWithEmailAndPassword(email, password)
            if (result.isFailure) {
                _errorMsg.value = result.exceptionOrNull()?.message ?: "Sign up failed"
            }
            _isLoading.value = false
        }
    }

    fun signOut() {
        authRepository.signOut()
    }

    fun syncNow() {
        val workRequest = OneTimeWorkRequestBuilder<SyncWorker>().build()
        WorkManager.getInstance(context).enqueue(workRequest)
    }
}
