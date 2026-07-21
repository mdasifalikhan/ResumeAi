package resume.ai

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import resume.ai.navigation.Screen
import resume.ai.ui.ats.AtsScoreScreen
import resume.ai.ui.ats.AtsScoreViewModel
import resume.ai.ui.builder.ResumeBuilderScreen
import resume.ai.ui.builder.ResumeBuilderViewModel
import resume.ai.ui.dashboard.DashboardScreen
import resume.ai.ui.dashboard.DashboardViewModel
import resume.ai.ui.manager.ResumeManagerScreen
import resume.ai.ui.manager.ResumeManagerViewModel
import resume.ai.ui.onboarding.OnboardingScreen
import resume.ai.ui.onboarding.OnboardingViewModel
import resume.ai.ui.preview.ResumePreviewScreen
import resume.ai.ui.preview.ResumePreviewViewModel
import resume.ai.authentication.AuthViewModel
import resume.ai.ui.auth.LoginScreen
import resume.ai.ui.auth.SignUpScreen
import resume.ai.ui.profile.ProfileScreen
import resume.ai.ui.settings.SettingsScreen
import resume.ai.ui.settings.SettingsViewModel
import resume.ai.ui.splash.SplashScreen
import resume.ai.ui.splash.SplashViewModel
import resume.ai.ui.templates.TemplatesScreen

@Composable
fun MainNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash,
        modifier = modifier,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(500))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(500))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(500))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(500))
        }
    ) {
        composable<Screen.Splash> {
            val viewModel: SplashViewModel = hiltViewModel()
            SplashScreen(
                viewModel = viewModel,
                onNavigateToOnboarding = {
                    navController.navigate(Screen.Onboarding) {
                        popUpTo(Screen.Splash) { inclusive = true }
                    }
                },
                onNavigateToDashboard = {
                    navController.navigate(Screen.Dashboard) {
                        popUpTo(Screen.Splash) { inclusive = true }
                    }
                }
            )
        }

        composable<Screen.Onboarding> {
            val viewModel: OnboardingViewModel = hiltViewModel()
            OnboardingScreen(
                viewModel = viewModel,
                onOnboardingComplete = {
                    navController.navigate(Screen.Dashboard) {
                        popUpTo(Screen.Onboarding) { inclusive = true }
                    }
                }
            )
        }

        composable<Screen.Dashboard> {
            val viewModel: DashboardViewModel = hiltViewModel()
            DashboardScreen(
                viewModel = viewModel,
                onNavigateToBuilder = { id -> navController.navigate(Screen.ResumeBuilder(id)) },
                onNavigateToManager = { navController.navigate(Screen.ResumeManager) },
                onNavigateToTemplates = { navController.navigate(Screen.Templates) },
                onNavigateToAtsScore = { id -> navController.navigate(Screen.AtsScore(id)) },
                onNavigateToSettings = { navController.navigate(Screen.Settings) },
                onNavigateToProfile = { navController.navigate(Screen.Profile) }
            )
        }

        composable<Screen.ResumeManager> {
            val viewModel: ResumeManagerViewModel = hiltViewModel()
            ResumeManagerScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToBuilder = { id -> navController.navigate(Screen.ResumeBuilder(id)) }
            )
        }

        composable<Screen.Templates> {
            TemplatesScreen(
                onNavigateBack = { navController.popBackStack() },
                onTemplateSelected = { /* TODO: Apply template to resume */ navController.popBackStack() }
            )
        }

        composable<Screen.Settings> {
            val viewModel: SettingsViewModel = hiltViewModel()
            SettingsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<Screen.Login> {
            val viewModel: AuthViewModel = hiltViewModel()
            LoginScreen(
                viewModel = viewModel,
                onNavigateToSignUp = { navController.navigate(Screen.SignUp) },
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard) {
                        popUpTo(Screen.Login) { inclusive = true }
                    }
                }
            )
        }

        composable<Screen.SignUp> {
            val viewModel: AuthViewModel = hiltViewModel()
            SignUpScreen(
                viewModel = viewModel,
                onNavigateToLogin = { navController.navigate(Screen.Login) },
                onSignUpSuccess = {
                    navController.navigate(Screen.Dashboard) {
                        popUpTo(Screen.SignUp) { inclusive = true }
                    }
                }
            )
        }

        composable<Screen.Profile> {
            val viewModel: AuthViewModel = hiltViewModel()
            ProfileScreen(
                authViewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToLogin = { navController.navigate(Screen.Login) }
            )
        }

        composable<Screen.ResumeBuilder> { backStackEntry ->
            val viewModel: ResumeBuilderViewModel = hiltViewModel()
            ResumeBuilderScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPreview = { id -> navController.navigate(Screen.ResumePreview(id)) },
                onNavigateToAtsScore = { id -> navController.navigate(Screen.AtsScore(id)) },
                onNavigateToCoverLetter = { id -> navController.navigate(Screen.CoverLetter(id)) }
            )
        }

        composable<Screen.ResumePreview> { backStackEntry ->
            val viewModel: ResumePreviewViewModel = hiltViewModel()
            ResumePreviewScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<Screen.AtsScore> { backStackEntry ->
            val viewModel: resume.ai.ui.ats.AtsScoreViewModel = hiltViewModel()
            resume.ai.ui.ats.AtsScoreScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<Screen.CoverLetter> { backStackEntry ->
            val viewModel: resume.ai.ui.coverletter.CoverLetterViewModel = hiltViewModel()
            resume.ai.ui.coverletter.CoverLetterScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
