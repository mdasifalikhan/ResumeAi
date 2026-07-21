package resume.ai.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity storing the complete resume as a JSON blob.
 * This simplified approach avoids complex multi-table joins while
 * still giving us full Room benefits (queries, migrations, reactive Flow).
 */
@Entity(tableName = "resumes")
data class ResumeEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val templateId: String,
    val userId: String,
    val isArchived: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    /** Full resume data serialized as JSON */
    val resumeJson: String,
)
