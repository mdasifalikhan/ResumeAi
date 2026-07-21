package resume.ai.ai

import resume.ai.core.model.AiAction
import resume.ai.core.model.AtsScore
import resume.ai.core.model.AtsSuggestion
import resume.ai.core.model.Resume
import resume.ai.core.model.SectionType
import resume.ai.core.model.SuggestionSeverity
import kotlinx.coroutines.delay
import javax.inject.Inject

/**
 * Mock AI provider that returns realistic demo content without requiring API keys.
 * Simulates network latency with delays.
 */
class MockAiProvider @Inject constructor() : AiProvider {

    override val name: String = "Demo AI"

    override suspend fun generateSummary(
        jobTitle: String,
        experience: String,
        skills: String,
    ): String {
        delay(1500) // Simulate API latency
        val title = jobTitle.ifBlank { "Software Professional" }
        return "Results-driven $title with ${experience.ifBlank { "extensive"}} experience " +
            "in delivering high-impact solutions. Proven track record of leveraging ${skills.ifBlank { "technical expertise" }} " +
            "to drive business growth, optimize processes, and lead cross-functional teams. " +
            "Passionate about innovation and committed to delivering exceptional results " +
            "that exceed stakeholder expectations."
    }

    override suspend fun generateBulletPoints(
        jobTitle: String,
        company: String,
        description: String,
        count: Int,
    ): List<String> {
        delay(1200)
        val bullets = listOf(
            "Spearheaded development of key product features, resulting in a 35% increase in user engagement and 20% improvement in customer satisfaction scores",
            "Led cross-functional team of 8 engineers to deliver critical project milestones 2 weeks ahead of schedule, saving \$150K in projected costs",
            "Architected and implemented scalable microservices infrastructure, reducing system latency by 40% and improving uptime to 99.9%",
            "Designed and executed comprehensive testing strategy that reduced production bugs by 60% and improved code coverage from 45% to 92%",
            "Mentored 5 junior developers through structured onboarding program, accelerating their ramp-up time by 50%",
            "Collaborated with product and design teams to define technical requirements for 12+ feature launches, achieving 95% on-time delivery rate",
        )
        return bullets.take(count.coerceIn(1, bullets.size))
    }

    override suspend fun suggestSkills(
        jobTitle: String,
        existingSkills: List<String>,
    ): List<String> {
        delay(800)
        val skillSets = mapOf(
            "software" to listOf("Kotlin", "Java", "Python", "Git", "REST APIs", "SQL", "Docker", "AWS", "Agile/Scrum", "CI/CD"),
            "data" to listOf("Python", "SQL", "Tableau", "Power BI", "Machine Learning", "TensorFlow", "Apache Spark", "ETL", "Statistical Analysis", "R"),
            "design" to listOf("Figma", "Adobe XD", "Sketch", "UI/UX Design", "Wireframing", "Prototyping", "Design Systems", "User Research", "Accessibility", "HTML/CSS"),
            "product" to listOf("Product Strategy", "Roadmapping", "A/B Testing", "User Stories", "Jira", "Data Analysis", "Stakeholder Management", "Market Research", "OKRs", "Agile"),
            "marketing" to listOf("SEO", "Google Analytics", "Content Strategy", "Social Media", "Email Marketing", "Copywriting", "PPC", "HubSpot", "A/B Testing", "Brand Management"),
        )

        val key = skillSets.keys.find { jobTitle.lowercase().contains(it) } ?: "software"
        return skillSets[key]!!.filter { it !in existingSkills }.take(8)
    }

    override suspend fun generateAchievement(context: String): String {
        delay(1000)
        val achievements = listOf(
            "Increased team productivity by 45% through implementation of automated workflow processes and streamlined development practices",
            "Received company-wide Excellence Award for outstanding contribution to the flagship product launch that generated \$2M in new revenue",
            "Published 3 technical articles in industry journals, establishing thought leadership and contributing to 15% growth in inbound talent pipeline",
            "Successfully led migration of legacy monolith to cloud-native architecture, reducing infrastructure costs by 30% annually",
        )
        return achievements.random()
    }

    override suspend fun improveText(text: String, action: AiAction): String {
        delay(1000)
        return when (action) {
            AiAction.GRAMMAR_FIX -> text.replaceFirstChar { it.uppercase() }.trimEnd('.') + "."
            AiAction.REWRITE -> "Effectively ${text.lowercase().trimEnd('.')}, demonstrating strong capability and delivering measurable impact."
            AiAction.SHORTEN -> text.split(",").first().trimEnd('.') + "."
            AiAction.EXPAND -> "$text This initiative involved extensive cross-functional collaboration, rigorous analysis, and strategic planning to ensure optimal outcomes and lasting organizational impact."
            AiAction.IMPROVE_TONE -> text.replace("helped", "spearheaded").replace("worked on", "led").replace("did", "executed").replace("made", "engineered")
            AiAction.KEYWORD_OPTIMIZE -> "$text Leveraged industry-standard methodologies and cutting-edge technologies to drive innovation and deliver scalable solutions."
            else -> text
        }
    }

    override suspend fun scoreResume(resume: Resume, jobDescription: String): AtsScore {
        delay(2000)
        val hasExperience = resume.experiences.isNotEmpty()
        val hasEducation = resume.educations.isNotEmpty()
        val hasSkills = resume.skills.isNotEmpty()
        val hasSummary = resume.summary.isNotBlank()
        val hasProjects = resume.projects.isNotEmpty()

        var score = 30 // Base score for having a resume at all
        if (hasExperience) score += 20
        if (hasEducation) score += 15
        if (hasSkills) score += 15
        if (hasSummary) score += 10
        if (hasProjects) score += 5
        if (resume.personalInfo.email.isNotBlank()) score += 3
        if (resume.personalInfo.phone.isNotBlank()) score += 2

        val suggestions = mutableListOf<AtsSuggestion>()
        if (!hasSummary) suggestions.add(
            AtsSuggestion("Content", "Add a professional summary to highlight your key qualifications", SuggestionSeverity.CRITICAL, SectionType.SUMMARY)
        )
        if (!hasExperience) suggestions.add(
            AtsSuggestion("Content", "Add your work experience with quantified achievements", SuggestionSeverity.CRITICAL, SectionType.EXPERIENCE)
        )
        if (!hasSkills) suggestions.add(
            AtsSuggestion("Skills", "Include relevant skills that match the job requirements", SuggestionSeverity.CRITICAL, SectionType.SKILLS)
        )
        if (!hasEducation) suggestions.add(
            AtsSuggestion("Education", "Add your educational background", SuggestionSeverity.WARNING, SectionType.EDUCATION)
        )
        if (resume.experiences.any { it.bullets.isEmpty() }) suggestions.add(
            AtsSuggestion("Content", "Use bullet points in experience sections for better ATS parsing", SuggestionSeverity.WARNING, SectionType.EXPERIENCE)
        )
        if (resume.personalInfo.linkedIn.isBlank()) suggestions.add(
            AtsSuggestion("Contact", "Add your LinkedIn profile URL", SuggestionSeverity.INFO, SectionType.PERSONAL_INFO)
        )

        return AtsScore(
            overallScore = score.coerceIn(0, 100),
            sectionScores = mapOf(
                "Experience" to if (hasExperience) 85 else 0,
                "Education" to if (hasEducation) 90 else 0,
                "Skills" to if (hasSkills) 80 else 0,
                "Summary" to if (hasSummary) 75 else 0,
                "Formatting" to 85,
                "Content Quality" to if (hasExperience && hasSummary) 70 else 40,
            ),
            keywordMatches = resume.skills.take(5).map { it.name },
            missingKeywords = listOf("Leadership", "Project Management", "Communication", "Problem Solving").filter { keyword ->
                resume.skills.none { it.name.equals(keyword, ignoreCase = true) }
            },
            formatting = 85,
            contentQuality = if (hasExperience && hasSummary) 70 else 40,
            readability = 80,
            suggestions = suggestions,
        )
    }

    override suspend fun generateCoverLetter(
        resume: Resume,
        jobTitle: String,
        company: String,
        jobDescription: String,
    ): String {
        delay(2500)
        val name = resume.personalInfo.fullName.ifBlank { "Professional" }
        return """
Dear Hiring Manager,

I am writing to express my strong interest in the $jobTitle position at $company. With my background in ${resume.experiences.firstOrNull()?.jobTitle ?: "this field"} and passion for delivering impactful results, I am confident I would be a valuable addition to your team.

Throughout my career, I have developed expertise in ${resume.skills.take(3).joinToString(", ") { it.name }.ifBlank { "relevant technologies and methodologies" }}. ${resume.experiences.firstOrNull()?.let { "In my role at ${it.company}, I ${it.bullets.firstOrNull()?.lowercase() ?: "made significant contributions to key initiatives"}." } ?: ""}

I am particularly drawn to $company's commitment to innovation and excellence. I am eager to bring my skills and enthusiasm to your team and contribute to your continued success.

Thank you for considering my application. I look forward to the opportunity to discuss how my experience and vision align with the goals of $company.

Sincerely,
$name
        """.trimIndent()
    }

    override suspend fun generateProfessionalHeadline(
        jobTitle: String,
        experience: String,
    ): String {
        delay(800)
        val title = jobTitle.ifBlank { "Technology Professional" }
        return "$title | Innovation Driver | $experience Experience | Delivering Scalable Solutions"
    }
}
