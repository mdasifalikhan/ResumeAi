package resume.ai.ai

import resume.ai.core.model.AiAction
import resume.ai.core.model.AtsScore
import resume.ai.core.model.Resume

/**
 * Pluggable AI provider interface. Implementations include Mock, Gemini, and OpenAI.
 */
interface AiProvider {
    val name: String

    suspend fun generateSummary(
        jobTitle: String,
        experience: String,
        skills: String,
    ): String

    suspend fun generateBulletPoints(
        jobTitle: String,
        company: String,
        description: String,
        count: Int = 3,
    ): List<String>

    suspend fun suggestSkills(
        jobTitle: String,
        existingSkills: List<String> = emptyList(),
    ): List<String>

    suspend fun generateAchievement(
        context: String,
    ): String

    suspend fun improveText(
        text: String,
        action: AiAction,
    ): String

    suspend fun scoreResume(
        resume: Resume,
        jobDescription: String = "",
    ): AtsScore

    suspend fun generateCoverLetter(
        resume: Resume,
        jobTitle: String,
        company: String,
        jobDescription: String,
    ): String

    suspend fun generateProfessionalHeadline(
        jobTitle: String,
        experience: String,
    ): String
}
