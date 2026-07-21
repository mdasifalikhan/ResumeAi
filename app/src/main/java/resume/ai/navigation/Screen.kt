package resume.ai.navigation

import kotlinx.serialization.Serializable

/**
 * Navigation destinations for the app, using type-safe Navigation 3.
 */
sealed interface Screen {
    @Serializable
    data object Splash : Screen

    @Serializable
    data object Onboarding : Screen

    @Serializable
    data object Dashboard : Screen

    @Serializable
    data object ResumeManager : Screen

    @Serializable
    data object Templates : Screen

    @Serializable
    data object Settings : Screen

    @Serializable
    data object Login : Screen

    @Serializable
    data object SignUp : Screen

    @Serializable
    data object Profile : Screen

    @Serializable
    data class ResumeBuilder(val resumeId: String) : Screen

    @Serializable
    data class ResumePreview(val resumeId: String) : Screen

    @Serializable
    data class AtsScore(val resumeId: String) : Screen
    
    @Serializable
    data class CoverLetter(val resumeId: String) : Screen
}
