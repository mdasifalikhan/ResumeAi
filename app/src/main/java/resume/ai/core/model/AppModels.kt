package resume.ai.core.model

import kotlinx.serialization.Serializable

/**
 * Resume template metadata.
 */
@Serializable
data class ResumeTemplate(
    val id: String,
    val name: String,
    val description: String,
    val category: TemplateCategory,
    val isPremium: Boolean = false,
    val previewResName: String = "",
    val supportsTwoColumn: Boolean = false,
)

@Serializable
enum class TemplateCategory {
    MODERN, CLASSIC, PROFESSIONAL, MINIMAL, CREATIVE, ATS_FRIENDLY, EXECUTIVE, CORPORATE, TECH, STUDENT
}

/**
 * ATS score analysis result.
 */
@Serializable
data class AtsScore(
    val overallScore: Int = 0,
    val sectionScores: Map<String, Int> = emptyMap(),
    val keywordMatches: List<String> = emptyList(),
    val missingKeywords: List<String> = emptyList(),
    val formatting: Int = 0,
    val contentQuality: Int = 0,
    val readability: Int = 0,
    val suggestions: List<AtsSuggestion> = emptyList(),
)

@Serializable
data class AtsSuggestion(
    val category: String,
    val message: String,
    val severity: SuggestionSeverity = SuggestionSeverity.INFO,
    val sectionType: SectionType? = null,
)

@Serializable
enum class SuggestionSeverity {
    INFO, WARNING, CRITICAL
}

/**
 * AI action types for text improvement.
 */
@Serializable
enum class AiAction {
    GENERATE_SUMMARY,
    GENERATE_BULLETS,
    SUGGEST_SKILLS,
    GENERATE_ACHIEVEMENT,
    GRAMMAR_FIX,
    REWRITE,
    SHORTEN,
    EXPAND,
    IMPROVE_TONE,
    TRANSLATE,
    KEYWORD_OPTIMIZE,
    SCORE_RESUME,
    GENERATE_COVER_LETTER,
    PROFESSIONAL_HEADLINE,
    CAREER_OBJECTIVE,
}

/**
 * User profile/account information.
 */
@Serializable
data class UserProfile(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val isPremium: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

/**
 * App settings stored in DataStore.
 */
@Serializable
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val autoSave: Boolean = true,
    val cloudBackup: Boolean = false,
    val aiProvider: AiProviderType = AiProviderType.MOCK,
    val aiApiKey: String = "",
    val defaultPageSize: PageSize = PageSize.A4,
    val notificationsEnabled: Boolean = true,
    val isOnboardingComplete: Boolean = false,
    val exportCount: Int = 0,
)

@Serializable
enum class ThemeMode { LIGHT, DARK, SYSTEM }

@Serializable
enum class AiProviderType { MOCK, GEMINI, OPENAI }

@Serializable
enum class PageSize {
    A4, LETTER, LEGAL;

    val widthInches: Float get() = when (this) {
        A4 -> 8.27f
        LETTER -> 8.5f
        LEGAL -> 8.5f
    }
    val heightInches: Float get() = when (this) {
        A4 -> 11.69f
        LETTER -> 11f
        LEGAL -> 14f
    }
}
