package resume.ai.core.model

import kotlinx.serialization.Serializable
import java.util.UUID

/**
 * Root domain model representing a complete resume.
 */
@Serializable
data class Resume(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Untitled Resume",
    val templateId: String = "modern",
    val userId: String = "",
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val personalInfo: PersonalInfo = PersonalInfo(),
    val summary: String = "",
    val experiences: List<Experience> = emptyList(),
    val educations: List<Education> = emptyList(),
    val skills: List<Skill> = emptyList(),
    val projects: List<Project> = emptyList(),
    val certifications: List<Certification> = emptyList(),
    val achievements: List<Achievement> = emptyList(),
    val languages: List<Language> = emptyList(),
    val awards: List<Award> = emptyList(),
    val volunteerExperiences: List<VolunteerExperience> = emptyList(),
    val publications: List<Publication> = emptyList(),
    val interests: List<Interest> = emptyList(),
    val references: List<Reference> = emptyList(),
    val customSections: List<CustomSection> = emptyList(),
    val sectionOrder: List<SectionOrder> = defaultSectionOrder(),
    val templateConfig: TemplateConfig = TemplateConfig(),
    val latestAtsScore: Int? = null,
)

@Serializable
data class PersonalInfo(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val city: String = "",
    val state: String = "",
    val zipCode: String = "",
    val country: String = "",
    val linkedIn: String = "",
    val github: String = "",
    val portfolio: String = "",
    val website: String = "",
    val photoUri: String = "",
    val jobTitle: String = "",
) {
    val fullName: String get() = "$firstName $lastName".trim()
}

@Serializable
data class Experience(
    val id: String = UUID.randomUUID().toString(),
    val company: String = "",
    val jobTitle: String = "",
    val location: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val isCurrent: Boolean = false,
    val description: String = "",
    val bullets: List<String> = emptyList(),
)

@Serializable
data class Education(
    val id: String = UUID.randomUUID().toString(),
    val school: String = "",
    val degree: String = "",
    val fieldOfStudy: String = "",
    val location: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val isCurrent: Boolean = false,
    val gpa: String = "",
    val bullets: List<String> = emptyList(),
)

@Serializable
data class Skill(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val category: String = "",
    val proficiency: SkillProficiency = SkillProficiency.INTERMEDIATE,
)

@Serializable
enum class SkillProficiency {
    BEGINNER, INTERMEDIATE, ADVANCED, EXPERT
}

@Serializable
data class Project(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val description: String = "",
    val url: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val bullets: List<String> = emptyList(),
    val technologies: List<String> = emptyList(),
)

@Serializable
data class Certification(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val issuer: String = "",
    val date: String = "",
    val expirationDate: String = "",
    val url: String = "",
    val credentialId: String = "",
)

@Serializable
data class Achievement(
    val id: String = UUID.randomUUID().toString(),
    val description: String = "",
)

@Serializable
data class Language(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val proficiency: LanguageProficiency = LanguageProficiency.INTERMEDIATE,
)

@Serializable
enum class LanguageProficiency {
    BEGINNER, INTERMEDIATE, ADVANCED, FLUENT, NATIVE
}

@Serializable
data class Award(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val issuer: String = "",
    val date: String = "",
    val description: String = "",
)

@Serializable
data class VolunteerExperience(
    val id: String = UUID.randomUUID().toString(),
    val organization: String = "",
    val role: String = "",
    val location: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val isCurrent: Boolean = false,
    val description: String = "",
    val bullets: List<String> = emptyList(),
)

@Serializable
data class Publication(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val publisher: String = "",
    val date: String = "",
    val url: String = "",
    val description: String = "",
)

@Serializable
data class Interest(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
)

@Serializable
data class Reference(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val title: String = "",
    val company: String = "",
    val email: String = "",
    val phone: String = "",
    val relationship: String = "",
)

@Serializable
data class CustomSection(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val items: List<CustomSectionItem> = emptyList(),
)

@Serializable
data class CustomSectionItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val subtitle: String = "",
    val date: String = "",
    val description: String = "",
    val bullets: List<String> = emptyList(),
)

@Serializable
data class SectionOrder(
    val sectionType: SectionType,
    val position: Int,
    val isVisible: Boolean = true,
)

@Serializable
enum class SectionType {
    PERSONAL_INFO,
    SUMMARY,
    EXPERIENCE,
    EDUCATION,
    SKILLS,
    PROJECTS,
    CERTIFICATIONS,
    ACHIEVEMENTS,
    LANGUAGES,
    AWARDS,
    VOLUNTEER,
    PUBLICATIONS,
    INTERESTS,
    REFERENCES,
    CUSTOM,
}

fun defaultSectionOrder(): List<SectionOrder> = SectionType.entries.mapIndexed { index, type ->
    SectionOrder(sectionType = type, position = index, isVisible = true)
}

@Serializable
data class TemplateConfig(
    val primaryColor: Long = 0xFF4F46E5,
    val fontFamily: String = "Inter",
    val fontSize: Float = 11f,
    val lineSpacing: Float = 1.15f,
    val marginTop: Float = 0.5f,
    val marginBottom: Float = 0.5f,
    val marginLeft: Float = 0.6f,
    val marginRight: Float = 0.6f,
    val showIcons: Boolean = true,
    val headerStyle: HeaderStyle = HeaderStyle.STANDARD,
    val layoutStyle: LayoutStyle = LayoutStyle.SINGLE_COLUMN,
    val pageSize: PageSize = PageSize.A4,
)

@Serializable
enum class HeaderStyle {
    STANDARD, CENTERED, LEFT_ALIGNED, BOXED
}

@Serializable
enum class LayoutStyle {
    SINGLE_COLUMN, TWO_COLUMN
}
