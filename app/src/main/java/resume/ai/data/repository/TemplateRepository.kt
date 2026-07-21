package resume.ai.data.repository

import resume.ai.core.model.ResumeTemplate
import resume.ai.core.model.TemplateCategory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TemplateRepository @Inject constructor() {

    fun getAllTemplates(): List<ResumeTemplate> = builtInTemplates

    fun getTemplate(id: String): ResumeTemplate? =
        builtInTemplates.find { it.id == id }

    fun getTemplatesByCategory(category: TemplateCategory): List<ResumeTemplate> =
        builtInTemplates.filter { it.category == category }

    fun getFreeTemplates(): List<ResumeTemplate> =
        builtInTemplates.filter { !it.isPremium }

    fun getPremiumTemplates(): List<ResumeTemplate> =
        builtInTemplates.filter { it.isPremium }

    companion object {
        val builtInTemplates = listOf(
            ResumeTemplate(
                id = "modern",
                name = "Modern",
                description = "Clean and contemporary design with subtle color accents",
                category = TemplateCategory.MODERN,
                isPremium = false,
                previewResName = "template_modern",
            ),
            ResumeTemplate(
                id = "classic",
                name = "Classic",
                description = "Timeless professional layout with serif fonts and elegant lines",
                category = TemplateCategory.CLASSIC,
                isPremium = false,
                previewResName = "template_classic",
            ),
            ResumeTemplate(
                id = "professional",
                name = "Professional",
                description = "Bold headers and structured sections for experienced professionals",
                category = TemplateCategory.PROFESSIONAL,
                isPremium = false,
                previewResName = "template_professional",
            ),
            ResumeTemplate(
                id = "minimal",
                name = "Minimal",
                description = "Spacious layout with focus on content and typography",
                category = TemplateCategory.MINIMAL,
                isPremium = false,
                previewResName = "template_minimal",
            ),
            ResumeTemplate(
                id = "ats_friendly",
                name = "ATS Friendly",
                description = "Optimized for Applicant Tracking Systems with maximum readability",
                category = TemplateCategory.ATS_FRIENDLY,
                isPremium = false,
                previewResName = "template_ats",
            ),
            ResumeTemplate(
                id = "executive",
                name = "Executive",
                description = "Premium layout for senior leadership and C-suite professionals",
                category = TemplateCategory.EXECUTIVE,
                isPremium = true,
                previewResName = "template_executive",
            ),
            ResumeTemplate(
                id = "creative",
                name = "Creative",
                description = "Vibrant design for designers, artists, and creative roles",
                category = TemplateCategory.CREATIVE,
                isPremium = true,
                previewResName = "template_creative",
            ),
            ResumeTemplate(
                id = "corporate",
                name = "Corporate",
                description = "Polished corporate look for enterprise and consulting roles",
                category = TemplateCategory.CORPORATE,
                isPremium = true,
                previewResName = "template_corporate",
            ),
            ResumeTemplate(
                id = "tech",
                name = "Tech",
                description = "Modern developer-focused template with skill highlights",
                category = TemplateCategory.TECH,
                isPremium = true,
                previewResName = "template_tech",
                supportsTwoColumn = true,
            ),
            ResumeTemplate(
                id = "student",
                name = "Student",
                description = "Perfect for students and fresh graduates with limited experience",
                category = TemplateCategory.STUDENT,
                isPremium = false,
                previewResName = "template_student",
            ),
        )
    }
}
