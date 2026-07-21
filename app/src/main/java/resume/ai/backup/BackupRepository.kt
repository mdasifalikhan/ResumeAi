package resume.ai.backup

import resume.ai.authentication.AuthRepository
import resume.ai.core.model.Resume
import resume.ai.data.repository.ResumeRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupRepository @Inject constructor(
    private val authRepository: AuthRepository,
    private val resumeRepository: ResumeRepository
) {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun syncResumes(): Result<Unit> = runCatching {
        val user = authRepository.getCurrentUser() ?: throw Exception("User not authenticated")
        val userId = user.uid

        val userResumesRef = firestore.collection("users").document(userId).collection("resumes")

        // 1. Get remote resumes
        val remoteSnapshot = userResumesRef.get().await()
        val remoteResumes = remoteSnapshot.documents.mapNotNull { it.toObject(Resume::class.java) }
        val remoteResumeMap = remoteResumes.associateBy { it.id }

        // 2. Get local resumes
        val localResumes = resumeRepository.getAllResumes().first()
        val localResumeMap = localResumes.associateBy { it.id }

        // 3. Resolve conflicts (Last Write Wins based on updatedAt)
        val allIds = remoteResumeMap.keys + localResumeMap.keys

        for (id in allIds) {
            val local = localResumeMap[id]
            val remote = remoteResumeMap[id]

            when {
                local != null && remote != null -> {
                    if (local.updatedAt > remote.updatedAt) {
                        // Local is newer -> Upload
                        userResumesRef.document(id).set(local).await()
                    } else if (remote.updatedAt > local.updatedAt) {
                        // Remote is newer -> Download and save locally
                        resumeRepository.saveResume(remote)
                    }
                }
                local != null && remote == null -> {
                    // Only exists locally -> Upload
                    userResumesRef.document(id).set(local).await()
                }
                local == null && remote != null -> {
                    // Only exists remotely -> Download
                    resumeRepository.saveResume(remote)
                }
            }
        }
    }
}
