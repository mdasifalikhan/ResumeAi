package resume.ai.ai

import kotlinx.coroutines.flow.first
import resume.ai.BuildConfig
import resume.ai.core.model.AiAction
import resume.ai.core.model.AiProviderType
import resume.ai.core.model.AtsScore
import resume.ai.core.model.Resume
import resume.ai.data.repository.SettingsRepository
import javax.inject.Inject

class DynamicAiProvider @Inject constructor(
    private val settingsRepository: SettingsRepository
) : AiProvider {

    override val name: String
        get() = "Dynamic AI Provider"

    private suspend fun getActiveProvider(): AiProvider {
        val settings = settingsRepository.settings.first()
        return when (settings.aiProvider) {
            AiProviderType.MOCK -> MockAiProvider()
            AiProviderType.GEMINI -> {
                val key = settings.aiApiKey.takeIf { it.isNotBlank() } ?: BuildConfig.GEMINI_API_KEY
                GeminiAiProvider(key)
            }
            AiProviderType.OPENAI -> MockAiProvider() // OpenAI not yet implemented, fallback to mock
        }
    }

    override suspend fun generateSummary(jobTitle: String, experience: String, skills: String): String {
        return getActiveProvider().generateSummary(jobTitle, experience, skills)
    }

    override suspend fun generateBulletPoints(
        jobTitle: String,
        company: String,
        description: String,
        count: Int
    ): List<String> {
        return getActiveProvider().generateBulletPoints(jobTitle, company, description, count)
    }

    override suspend fun suggestSkills(jobTitle: String, existingSkills: List<String>): List<String> {
        return getActiveProvider().suggestSkills(jobTitle, existingSkills)
    }

    override suspend fun generateAchievement(context: String): String {
        return getActiveProvider().generateAchievement(context)
    }

    override suspend fun improveText(text: String, action: AiAction): String {
        return getActiveProvider().improveText(text, action)
    }

    override suspend fun scoreResume(resume: Resume, jobDescription: String): AtsScore {
        return getActiveProvider().scoreResume(resume, jobDescription)
    }

    override suspend fun generateCoverLetter(
        resume: Resume,
        jobTitle: String,
        company: String,
        jobDescription: String
    ): String {
        return getActiveProvider().generateCoverLetter(resume, jobTitle, company, jobDescription)
    }

    override suspend fun generateProfessionalHeadline(jobTitle: String, experience: String): String {
        return getActiveProvider().generateProfessionalHeadline(jobTitle, experience)
    }
}
