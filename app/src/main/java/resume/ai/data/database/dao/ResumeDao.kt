package resume.ai.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import resume.ai.data.database.entity.ResumeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ResumeDao {

    @Query("SELECT * FROM resumes WHERE isArchived = 0 ORDER BY updatedAt DESC")
    fun getAllResumes(): Flow<List<ResumeEntity>>

    @Query("SELECT * FROM resumes WHERE isArchived = 1 ORDER BY updatedAt DESC")
    fun getArchivedResumes(): Flow<List<ResumeEntity>>

    @Query("SELECT * FROM resumes WHERE id = :id")
    fun getResumeById(id: String): Flow<ResumeEntity?>

    @Query("SELECT * FROM resumes WHERE id = :id")
    suspend fun getResumeByIdOnce(id: String): ResumeEntity?

    @Query("SELECT * FROM resumes WHERE title LIKE '%' || :query || '%' ORDER BY updatedAt DESC")
    fun searchResumes(query: String): Flow<List<ResumeEntity>>

    @Query("SELECT COUNT(*) FROM resumes WHERE isArchived = 0")
    fun getResumeCount(): Flow<Int>

    @Query("SELECT * FROM resumes WHERE isArchived = 0 ORDER BY updatedAt DESC LIMIT :limit")
    fun getRecentResumes(limit: Int = 5): Flow<List<ResumeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResume(resume: ResumeEntity)

    @Update
    suspend fun updateResume(resume: ResumeEntity)

    @Delete
    suspend fun deleteResume(resume: ResumeEntity)

    @Query("DELETE FROM resumes WHERE id = :id")
    suspend fun deleteResumeById(id: String)

    @Query("UPDATE resumes SET isArchived = :isArchived, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setArchived(id: String, isArchived: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE resumes SET title = :title, updatedAt = :updatedAt WHERE id = :id")
    suspend fun renameResume(id: String, title: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE resumes SET templateId = :templateId, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateTemplate(id: String, templateId: String, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM resumes WHERE userId = :userId AND isArchived = 0 ORDER BY updatedAt DESC")
    fun getResumesByUser(userId: String): Flow<List<ResumeEntity>>
}
