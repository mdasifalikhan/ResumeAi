package resume.ai.ui.builder

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import resume.ai.core.model.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeBuilderScreen(
    viewModel: ResumeBuilderViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToPreview: (String) -> Unit,
    onNavigateToAtsScore: (String) -> Unit,
    onNavigateToCoverLetter: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = uiState.resume.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (uiState.isSaving) {
                            Text(
                                text = "Saving...",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.saveResume()
                        onNavigateBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigateToAtsScore(uiState.resume.id) }) {
                        Icon(Icons.Outlined.Analytics, contentDescription = "ATS Score")
                    }
                    IconButton(onClick = { onNavigateToCoverLetter(uiState.resume.id) }) {
                        Icon(Icons.Outlined.Mail, contentDescription = "Cover Letter")
                    }
                    IconButton(onClick = { onNavigateToPreview(uiState.resume.id) }) {
                        Icon(Icons.Outlined.Visibility, contentDescription = "Preview")
                    }
                    IconButton(onClick = { viewModel.saveResume() }) {
                        Icon(Icons.Outlined.Save, contentDescription = "Save")
                    }
                },
            )
        },
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Title field
                item {
                    OutlinedTextField(
                        value = uiState.resume.title,
                        onValueChange = { viewModel.updateTitle(it) },
                        label = { Text("Resume Title") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Section cards
                item {
                    SectionCard(
                        title = "Personal Information",
                        icon = Icons.Outlined.Person,
                        isExpanded = uiState.expandedSection == SectionType.PERSONAL_INFO,
                        onToggle = { viewModel.toggleSection(SectionType.PERSONAL_INFO) },
                    ) {
                        PersonalInfoEditor(
                            personalInfo = uiState.resume.personalInfo,
                            onUpdate = { viewModel.updatePersonalInfo(it) },
                        )
                    }
                }

                item {
                    SectionCard(
                        title = "Professional Summary",
                        icon = Icons.Outlined.Summarize,
                        isExpanded = uiState.expandedSection == SectionType.SUMMARY,
                        onToggle = { viewModel.toggleSection(SectionType.SUMMARY) },
                        aiAction = { viewModel.generateSummary() },
                        isAiGenerating = uiState.isAiGenerating,
                    ) {
                        SummaryEditor(
                            summary = uiState.resume.summary,
                            onUpdate = { viewModel.updateSummary(it) },
                        )
                    }
                }

                item {
                    SectionCard(
                        title = "Experience",
                        icon = Icons.Outlined.Work,
                        isExpanded = uiState.expandedSection == SectionType.EXPERIENCE,
                        onToggle = { viewModel.toggleSection(SectionType.EXPERIENCE) },
                        itemCount = uiState.resume.experiences.size,
                        onAdd = { viewModel.addExperience() },
                    ) {
                        ExperienceListEditor(
                            experiences = uiState.resume.experiences,
                            onUpdate = { index, exp -> viewModel.updateExperience(index, exp) },
                            onRemove = { viewModel.removeExperience(it) },
                            onGenerateBullets = { viewModel.generateBullets(it) },
                            isAiGenerating = uiState.isAiGenerating,
                        )
                    }
                }

                item {
                    SectionCard(
                        title = "Education",
                        icon = Icons.Outlined.School,
                        isExpanded = uiState.expandedSection == SectionType.EDUCATION,
                        onToggle = { viewModel.toggleSection(SectionType.EDUCATION) },
                        itemCount = uiState.resume.educations.size,
                        onAdd = { viewModel.addEducation() },
                    ) {
                        EducationListEditor(
                            educations = uiState.resume.educations,
                            onUpdate = { index, edu -> viewModel.updateEducation(index, edu) },
                            onRemove = { viewModel.removeEducation(it) },
                        )
                    }
                }

                item {
                    SectionCard(
                        title = "Skills",
                        icon = Icons.Outlined.Psychology,
                        isExpanded = uiState.expandedSection == SectionType.SKILLS,
                        onToggle = { viewModel.toggleSection(SectionType.SKILLS) },
                        itemCount = uiState.resume.skills.size,
                        aiAction = { viewModel.suggestSkills() },
                        isAiGenerating = uiState.isAiGenerating,
                    ) {
                        SkillsEditor(
                            skills = uiState.resume.skills,
                            onAddSkill = { viewModel.addSkill(it) },
                            onRemove = { viewModel.removeSkill(it) },
                        )
                    }
                }

                item {
                    SectionCard(
                        title = "Projects",
                        icon = Icons.Outlined.Folder,
                        isExpanded = uiState.expandedSection == SectionType.PROJECTS,
                        onToggle = { viewModel.toggleSection(SectionType.PROJECTS) },
                        itemCount = uiState.resume.projects.size,
                        onAdd = { viewModel.addProject() },
                    ) {
                        ProjectListEditor(
                            projects = uiState.resume.projects,
                            onUpdate = { index, proj -> viewModel.updateProject(index, proj) },
                            onRemove = { viewModel.removeProject(it) },
                        )
                    }
                }

                item {
                    SectionCard(
                        title = "Certifications",
                        icon = Icons.Outlined.CardMembership,
                        isExpanded = uiState.expandedSection == SectionType.CERTIFICATIONS,
                        onToggle = { viewModel.toggleSection(SectionType.CERTIFICATIONS) },
                        itemCount = uiState.resume.certifications.size,
                        onAdd = { viewModel.addCertification() },
                    ) {
                        CertificationListEditor(
                            certifications = uiState.resume.certifications,
                            onUpdate = { index, cert -> viewModel.updateCertification(index, cert) },
                            onRemove = { viewModel.removeCertification(it) },
                        )
                    }
                }

                item {
                    SectionCard(
                        title = "Languages",
                        icon = Icons.Outlined.Language,
                        isExpanded = uiState.expandedSection == SectionType.LANGUAGES,
                        onToggle = { viewModel.toggleSection(SectionType.LANGUAGES) },
                        itemCount = uiState.resume.languages.size,
                        onAdd = { viewModel.addLanguage() },
                    ) {
                        LanguageListEditor(
                            languages = uiState.resume.languages,
                            onUpdate = { index, lang -> viewModel.updateLanguage(index, lang) },
                            onRemove = { viewModel.removeLanguage(it) },
                        )
                    }
                }

                item {
                    SectionCard(
                        title = "Achievements",
                        icon = Icons.Outlined.EmojiEvents,
                        isExpanded = uiState.expandedSection == SectionType.ACHIEVEMENTS,
                        onToggle = { viewModel.toggleSection(SectionType.ACHIEVEMENTS) },
                        itemCount = uiState.resume.achievements.size,
                        onAdd = { viewModel.addAchievement() },
                    ) {
                        AchievementListEditor(
                            achievements = uiState.resume.achievements,
                            onUpdate = { index, ach -> viewModel.updateAchievement(index, ach) },
                            onRemove = { viewModel.removeAchievement(it) },
                        )
                    }
                }

                // Bottom spacing
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }

        // Error snackbar
        uiState.error?.let { error ->
            LaunchedEffect(error) {
                viewModel.clearError()
            }
        }
    }
}

@Composable
fun SectionCard(
    title: String,
    icon: ImageVector,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    itemCount: Int = -1,
    onAdd: (() -> Unit)? = null,
    aiAction: (() -> Unit)? = null,
    isAiGenerating: Boolean = false,
    content: @Composable () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column {
            // Header row
            Surface(
                onClick = onToggle,
                color = if (isExpanded)
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                else
                    MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    if (itemCount >= 0) {
                        Text(
                            text = "$itemCount",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    if (aiAction != null) {
                        IconButton(
                            onClick = aiAction,
                            modifier = Modifier.size(32.dp),
                            enabled = !isAiGenerating,
                        ) {
                            if (isAiGenerating) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    Icons.Filled.AutoAwesome,
                                    contentDescription = "AI Generate",
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                    if (onAdd != null) {
                        IconButton(
                            onClick = onAdd,
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                Icons.Filled.AddCircleOutline,
                                contentDescription = "Add",
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Content
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                ) {
                    content()
                }
            }
        }
    }
}
