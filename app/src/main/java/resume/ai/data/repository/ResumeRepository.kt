package resume.ai.data.repository

import resume.ai.core.model.Resume
import resume.ai.data.database.dao.ResumeDao
import resume.ai.data.database.entity.ResumeEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import resume.ai.authentication.AuthRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ResumeRepository @Inject constructor(
    private val resumeDao: ResumeDao,
    private val authRepository: AuthRepository,
    private val settingsRepository: SettingsRepository,
) {
    private val firestore by lazy { FirebaseFirestore.getInstance() }
    
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun getAllResumes(): Flow<List<Resume>> =
        resumeDao.getAllResumes().map { entities ->
            entities.map { it.toDomain() }
        }

    fun getArchivedResumes(): Flow<List<Resume>> =
        resumeDao.getArchivedResumes().map { entities ->
            entities.map { it.toDomain() }
        }

    fun getResumeById(id: String): Flow<Resume?> =
        resumeDao.getResumeById(id).map { it?.toDomain() }

    suspend fun getResumeByIdOnce(id: String): Resume? =
        resumeDao.getResumeByIdOnce(id)?.toDomain()

    fun searchResumes(query: String): Flow<List<Resume>> =
        resumeDao.searchResumes(query).map { entities ->
            entities.map { it.toDomain() }
        }

    fun getResumeCount(): Flow<Int> = resumeDao.getResumeCount()

    fun getRecentResumes(limit: Int = 5): Flow<List<Resume>> =
        resumeDao.getRecentResumes(limit).map { entities ->
            entities.map { it.toDomain() }
        }

    suspend fun saveResume(resume: Resume) {
        val updated = resume.copy(updatedAt = System.currentTimeMillis())
        resumeDao.insertResume(updated.toEntity())
        
        if (settingsRepository.settings.first().cloudBackup) {
            val user = authRepository.getCurrentUser()
            if (user != null) {
                try {
                    val map = mapOf("resumeJson" to json.encodeToString(Resume.serializer(), updated))
                    firestore.collection("users").document(user.uid)
                        .collection("resumes").document(updated.id)
                        .set(map).await()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    suspend fun deleteResume(resumeId: String) {
        resumeDao.deleteResumeById(resumeId)
        
        if (settingsRepository.settings.first().cloudBackup) {
            val user = authRepository.getCurrentUser()
            if (user != null) {
                try {
                    firestore.collection("users").document(user.uid)
                        .collection("resumes").document(resumeId)
                        .delete().await()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    suspend fun archiveResume(resumeId: String, archive: Boolean = true) {
        resumeDao.setArchived(resumeId, archive)
    }

    suspend fun renameResume(resumeId: String, newTitle: String) {
        resumeDao.renameResume(resumeId, newTitle)
    }

    suspend fun duplicateResume(resumeId: String): Resume? {
        val original = resumeDao.getResumeByIdOnce(resumeId)?.toDomain() ?: return null
        val duplicate = original.copy(
            id = java.util.UUID.randomUUID().toString(),
            title = "${original.title} (Copy)",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
        )
        resumeDao.insertResume(duplicate.toEntity())
        return duplicate
    }

    suspend fun updateTemplate(resumeId: String, templateId: String) {
        resumeDao.updateTemplate(resumeId, templateId)
    }

    suspend fun syncResumesFromCloud() {
        if (!settingsRepository.settings.first().cloudBackup) return
        val user = authRepository.getCurrentUser() ?: return
        
        try {
            val snapshot = firestore.collection("users").document(user.uid)
                .collection("resumes").get().await()
            
            val cloudResumes = snapshot.documents.mapNotNull { doc ->
                doc.getString("resumeJson")?.let { jsonStr ->
                    try {
                        json.decodeFromString(Resume.serializer(), jsonStr)
                    } catch (e: Exception) { null }
                }
            }
            
            for (cloudResume in cloudResumes) {
                val localResume = resumeDao.getResumeByIdOnce(cloudResume.id)?.toDomain()
                // Overwrite local if cloud is newer or local doesn't exist
                if (localResume == null || cloudResume.updatedAt > localResume.updatedAt) {
                    resumeDao.insertResume(cloudResume.toEntity())
                } else if (localResume.updatedAt > cloudResume.updatedAt) {
                    // Upload local if it's newer than cloud
                    saveResume(localResume)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- Mapping functions ---

    private fun Resume.toEntity(): ResumeEntity = ResumeEntity(
        id = id,
        title = title,
        templateId = templateId,
        userId = userId,
        isArchived = isArchived,
        createdAt = createdAt,
        updatedAt = updatedAt,
        resumeJson = json.encodeToString(Resume.serializer(), this),
    )

    private fun ResumeEntity.toDomain(): Resume = try {
        json.decodeFromString(Resume.serializer(), resumeJson)
    } catch (e: Exception) {
        // Fallback: create minimal resume from entity metadata
        Resume(
            id = id,
            title = title,
            templateId = templateId,
            userId = userId,
            isArchived = isArchived,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )
    }
}
