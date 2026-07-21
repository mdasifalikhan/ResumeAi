package resume.ai.ai

import com.google.ai.client.generativeai.GenerativeModel
import resume.ai.BuildConfig
import resume.ai.core.model.AiAction
import resume.ai.core.model.AtsScore
import resume.ai.core.model.AtsSuggestion
import resume.ai.core.model.Resume
import resume.ai.core.model.SectionType
import resume.ai.core.model.SuggestionSeverity
import javax.inject.Inject

class GeminiAiProvider(apiKey: String) : AiProvider {

    override val name: String = "Google Gemini"

    private val model = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = apiKey
    )

    override suspend fun generateSummary(jobTitle: String, experience: String, skills: String): String {
        val prompt = """
            Write a professional resume summary for a $jobTitle.
            Experience: $experience
            Skills: $skills
            Keep it under 4 sentences, punchy, and highly professional. Return only the summary text without quotes or markdown.
        """.trimIndent()
        
        val response = model.generateContent(prompt)
        return response.text?.trim() ?: "Could not generate summary."
    }

    override suspend fun generateBulletPoints(
        jobTitle: String,
        company: String,
        description: String,
        count: Int
    ): List<String> {
        val prompt = """
            Write $count professional resume bullet points for the following role:
            Job Title: $jobTitle
            Company: $company
            Context: $description
            
            Use strong action verbs. Do not include introductory text or markdown bullet points (like * or -). Return each bullet point on a new line.
        """.trimIndent()
        
        val response = model.generateContent(prompt)
        return response.text?.lines()
            ?.map { it.replace(Regex("^[-*•]\\s*"), "").trim() }
            ?.filter { it.isNotBlank() }
            ?.take(count) ?: emptyList()
    }

    override suspend fun suggestSkills(jobTitle: String, existingSkills: List<String>): List<String> {
        val prompt = """
            Suggest 8 professional skills relevant to a $jobTitle.
            The user already has: ${existingSkills.joinToString()}
            Do not include the existing skills.
            Return a comma-separated list of skills only. No extra text.
        """.trimIndent()
        
        val response = model.generateContent(prompt)
        return response.text?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList()
    }

    override suspend fun generateAchievement(context: String): String {
        val prompt = """
            Turn this context into a single, highly professional resume achievement using the STAR method:
            Context: $context
            Keep it to one sentence, use strong action verbs, and highlight metrics if possible. Return only the text.
        """.trimIndent()
        
        val response = model.generateContent(prompt)
        return response.text?.trim() ?: context
    }

    override suspend fun improveText(text: String, action: AiAction): String {
        val instruction = when (action) {
            AiAction.GRAMMAR_FIX -> "Fix any grammar and spelling mistakes in the following text."
            AiAction.REWRITE -> "Rewrite the following text to be more professional and impactful for a resume."
            AiAction.SHORTEN -> "Shorten the following text while keeping the main professional points."
            AiAction.EXPAND -> "Expand on the following text professionally to make it sound like a strong resume bullet point."
            AiAction.IMPROVE_TONE -> "Improve the tone of the following text to be highly professional and confident."
            AiAction.KEYWORD_OPTIMIZE -> "Optimize the following text by naturally including industry-standard keywords."
            else -> "Improve the following text for a professional resume."
        }
        val prompt = "$instruction\nText: $text\n\nReturn only the updated text."
        val response = model.generateContent(prompt)
        return response.text?.trim() ?: text
    }

    override suspend fun scoreResume(resume: Resume, jobDescription: String): AtsScore {
        val prompt = """
            You are an expert ATS (Applicant Tracking System) parser and recruiter.
            Analyze this resume against the following job description (if provided).
            Return the result EXCLUSIVELY as a JSON object matching this schema. DO NOT include markdown formatting (like ```json), just the raw JSON text.
            {
              "overallScore": Integer (0-100),
              "sectionScores": { "Experience": Integer, "Education": Integer, "Skills": Integer, "Summary": Integer },
              "keywordMatches": ["keyword1", "keyword2"],
              "missingKeywords": ["missing1", "missing2"],
              "formatting": Integer (0-100),
              "contentQuality": Integer (0-100),
              "readability": Integer (0-100),
              "suggestions": [
                { "category": "String", "message": "String", "severity": "INFO|WARNING|CRITICAL" }
              ]
            }

            Resume Data:
            Summary: ${resume.summary}
            Experience: ${resume.experiences.joinToString { it.jobTitle + " at " + it.company }}
            Skills: ${resume.skills.joinToString { it.name }}
            Education: ${resume.educations.joinToString { it.degree }}

            Job Description:
            $jobDescription
        """.trimIndent()

        return try {
            val response = model.generateContent(prompt)
            val jsonText = response.text?.trim()?.removePrefix("```json")?.removeSuffix("```")?.trim() ?: "{}"
            kotlinx.serialization.json.Json { ignoreUnknownKeys = true }.decodeFromString<AtsScore>(jsonText)
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback heuristic if JSON parsing fails
            val hasExperience = resume.experiences.isNotEmpty()
            val hasEducation = resume.educations.isNotEmpty()
            val hasSkills = resume.skills.isNotEmpty()
            val hasSummary = resume.summary.isNotBlank()
            
            var score = 40
            if (hasExperience) score += 20
            if (hasEducation) score += 15
            if (hasSkills) score += 15
            if (hasSummary) score += 10
            
            AtsScore(
                overallScore = score,
                sectionScores = mapOf(
                    "Experience" to if (hasExperience) 85 else 0,
                    "Education" to if (hasEducation) 90 else 0,
                    "Skills" to if (hasSkills) 80 else 0,
                    "Summary" to if (hasSummary) 75 else 0
                ),
                keywordMatches = emptyList(),
                missingKeywords = emptyList(),
                formatting = 85,
                contentQuality = if (hasExperience && hasSummary) 80 else 50,
                readability = 85,
                suggestions = listOf(
                    AtsSuggestion("Error", "Failed to parse AI response. Showing basic score.", SuggestionSeverity.WARNING)
                )
            )
        }
    }

    override suspend fun generateCoverLetter(
        resume: Resume,
        jobTitle: String,
        company: String,
        jobDescription: String
    ): String {
        val prompt = """
            Write a professional cover letter.
            My Name: ${resume.personalInfo.fullName}
            Target Job Title: $jobTitle
            Target Company: $company
            Job Description: $jobDescription
            My Experience: ${resume.experiences.joinToString { it.jobTitle + " at " + it.company }}
            My Skills: ${resume.skills.joinToString { it.name }}
            
            Format it nicely.
        """.trimIndent()
        
        val response = model.generateContent(prompt)
        return response.text?.trim() ?: "Could not generate cover letter."
    }

    override suspend fun generateProfessionalHeadline(jobTitle: String, experience: String): String {
        val prompt = """
            Write a short, professional LinkedIn-style headline for someone with this profile:
            Job Title: $jobTitle
            Experience: $experience
            Return only the headline without quotes. Keep it under 10 words.
        """.trimIndent()
        
        val response = model.generateContent(prompt)
        return response.text?.trim() ?: "$jobTitle Professional"
    }
}
