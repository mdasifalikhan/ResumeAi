package resume.ai.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import resume.ai.data.database.dao.ResumeDao
import resume.ai.data.database.entity.ResumeEntity

@Database(
    entities = [ResumeEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class ResumeDatabase : RoomDatabase() {
    abstract fun resumeDao(): ResumeDao

    companion object {
        const val DATABASE_NAME = "resume_ai_database"
    }
}
