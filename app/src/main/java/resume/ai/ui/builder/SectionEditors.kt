package resume.ai.ui.builder

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import resume.ai.core.model.*

// ==================== Personal Info ====================

@Composable
fun PersonalInfoEditor(
    personalInfo: PersonalInfo,
    onUpdate: (PersonalInfo) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = personalInfo.firstName,
                onValueChange = { onUpdate(personalInfo.copy(firstName = it)) },
                label = { Text("First Name") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            )
            OutlinedTextField(
                value = personalInfo.lastName,
                onValueChange = { onUpdate(personalInfo.copy(lastName = it)) },
                label = { Text("Last Name") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            )
        }

        OutlinedTextField(
            value = personalInfo.jobTitle,
            onValueChange = { onUpdate(personalInfo.copy(jobTitle = it)) },
            label = { Text("Job Title") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("e.g. Software Engineer") },
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = personalInfo.email,
                onValueChange = { onUpdate(personalInfo.copy(email = it)) },
                label = { Text("Email") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                leadingIcon = { Icon(Icons.Outlined.Email, null, Modifier.size(20.dp)) },
            )
            OutlinedTextField(
                value = personalInfo.phone,
                onValueChange = { onUpdate(personalInfo.copy(phone = it)) },
                label = { Text("Phone") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                leadingIcon = { Icon(Icons.Outlined.Phone, null, Modifier.size(20.dp)) },
            )
        }

        OutlinedTextField(
            value = personalInfo.address,
            onValueChange = { onUpdate(personalInfo.copy(address = it)) },
            label = { Text("Address") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            leadingIcon = { Icon(Icons.Outlined.LocationOn, null, Modifier.size(20.dp)) },
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = personalInfo.city,
                onValueChange = { onUpdate(personalInfo.copy(city = it)) },
                label = { Text("City") },
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
            OutlinedTextField(
                value = personalInfo.state,
                onValueChange = { onUpdate(personalInfo.copy(state = it)) },
                label = { Text("State") },
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
        }

        // Links
        Text(
            text = "Links",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 8.dp),
        )

        OutlinedTextField(
            value = personalInfo.linkedIn,
            onValueChange = { onUpdate(personalInfo.copy(linkedIn = it)) },
            label = { Text("LinkedIn") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            leadingIcon = { Icon(Icons.Outlined.Link, null, Modifier.size(20.dp)) },
        )

        OutlinedTextField(
            value = personalInfo.github,
            onValueChange = { onUpdate(personalInfo.copy(github = it)) },
            label = { Text("GitHub") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            leadingIcon = { Icon(Icons.Outlined.Code, null, Modifier.size(20.dp)) },
        )

        OutlinedTextField(
            value = personalInfo.portfolio,
            onValueChange = { onUpdate(personalInfo.copy(portfolio = it)) },
            label = { Text("Portfolio / Website") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            leadingIcon = { Icon(Icons.Outlined.Language, null, Modifier.size(20.dp)) },
        )
    }
}

// ==================== Summary ====================

@Composable
fun SummaryEditor(
    summary: String,
    onUpdate: (String) -> Unit,
) {
    OutlinedTextField(
        value = summary,
        onValueChange = onUpdate,
        label = { Text("Professional Summary") },
        modifier = Modifier.fillMaxWidth(),
        minLines = 3,
        maxLines = 6,
        placeholder = { Text("Brief summary highlighting your key qualifications and career goals...") },
    )
}

// ==================== Experience ====================

@Composable
fun ExperienceListEditor(
    experiences: List<Experience>,
    onUpdate: (Int, Experience) -> Unit,
    onRemove: (Int) -> Unit,
    onGenerateBullets: (Int) -> Unit,
    isAiGenerating: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        experiences.forEachIndexed { index, exp ->
            ExperienceItemEditor(
                experience = exp,
                index = index,
                onUpdate = { onUpdate(index, it) },
                onRemove = { onRemove(index) },
                onGenerateBullets = { onGenerateBullets(index) },
                isAiGenerating = isAiGenerating,
            )
            if (index < experiences.lastIndex) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            }
        }
        if (experiences.isEmpty()) {
            Text(
                text = "No experience added yet. Tap + to add your work experience.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ExperienceItemEditor(
    experience: Experience,
    index: Int,
    onUpdate: (Experience) -> Unit,
    onRemove: () -> Unit,
    onGenerateBullets: () -> Unit,
    isAiGenerating: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Position ${index + 1}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Filled.Delete, "Remove", Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
            }
        }

        OutlinedTextField(
            value = experience.jobTitle,
            onValueChange = { onUpdate(experience.copy(jobTitle = it)) },
            label = { Text("Job Title") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = experience.company,
            onValueChange = { onUpdate(experience.copy(company = it)) },
            label = { Text("Company") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = experience.location,
            onValueChange = { onUpdate(experience.copy(location = it)) },
            label = { Text("Location") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = experience.startDate,
                onValueChange = { onUpdate(experience.copy(startDate = it)) },
                label = { Text("Start Date") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text("MM/YYYY") },
            )
            OutlinedTextField(
                value = if (experience.isCurrent) "Present" else experience.endDate,
                onValueChange = { onUpdate(experience.copy(endDate = it, isCurrent = it.equals("present", true))) },
                label = { Text("End Date") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text("MM/YYYY") },
            )
        }

        // Bullet points
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Bullet Points", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
            TextButton(
                onClick = onGenerateBullets,
                enabled = !isAiGenerating,
            ) {
                if (isAiGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Filled.AutoAwesome, null, Modifier.size(16.dp))
                }
                Spacer(Modifier.width(4.dp))
                Text("AI Generate")
            }
        }

        experience.bullets.forEachIndexed { bulletIndex, bullet ->
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("•", modifier = Modifier.padding(top = 16.dp, end = 8.dp))
                OutlinedTextField(
                    value = bullet,
                    onValueChange = { newBullet ->
                        val newBullets = experience.bullets.toMutableList()
                        newBullets[bulletIndex] = newBullet
                        onUpdate(experience.copy(bullets = newBullets))
                    },
                    modifier = Modifier.weight(1f),
                    minLines = 1,
                    maxLines = 3,
                )
                IconButton(
                    onClick = {
                        val newBullets = experience.bullets.toMutableList()
                        newBullets.removeAt(bulletIndex)
                        onUpdate(experience.copy(bullets = newBullets))
                    },
                    modifier = Modifier.size(32.dp).padding(top = 12.dp),
                ) {
                    Icon(Icons.Outlined.Close, "Remove bullet", Modifier.size(16.dp))
                }
            }
        }

        OutlinedButton(
            onClick = { onUpdate(experience.copy(bullets = experience.bullets + "")) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Outlined.Add, null, Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Add Bullet Point")
        }
    }
}

// ==================== Education ====================

@Composable
fun EducationListEditor(
    educations: List<Education>,
    onUpdate: (Int, Education) -> Unit,
    onRemove: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        educations.forEachIndexed { index, edu ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Education ${index + 1}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    IconButton(onClick = { onRemove(index) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Delete, "Remove", Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                    }
                }
                OutlinedTextField(value = edu.school, onValueChange = { onUpdate(index, edu.copy(school = it)) }, label = { Text("School / University") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(value = edu.degree, onValueChange = { onUpdate(index, edu.copy(degree = it)) }, label = { Text("Degree") }, modifier = Modifier.weight(1f), singleLine = true, placeholder = { Text("e.g. B.S.") })
                    OutlinedTextField(value = edu.fieldOfStudy, onValueChange = { onUpdate(index, edu.copy(fieldOfStudy = it)) }, label = { Text("Field of Study") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(value = edu.startDate, onValueChange = { onUpdate(index, edu.copy(startDate = it)) }, label = { Text("Start Date") }, modifier = Modifier.weight(1f), singleLine = true, placeholder = { Text("MM/YYYY") })
                    OutlinedTextField(value = edu.endDate, onValueChange = { onUpdate(index, edu.copy(endDate = it)) }, label = { Text("End Date") }, modifier = Modifier.weight(1f), singleLine = true, placeholder = { Text("MM/YYYY") })
                }
                OutlinedTextField(value = edu.gpa, onValueChange = { onUpdate(index, edu.copy(gpa = it)) }, label = { Text("GPA (Optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
            if (index < educations.lastIndex) HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        }
        if (educations.isEmpty()) {
            Text("No education added yet. Tap + to add.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ==================== Skills ====================

@Composable
fun SkillsEditor(
    skills: List<Skill>,
    onAddSkill: (Skill) -> Unit,
    onRemove: (Int) -> Unit,
) {
    var newSkillName by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Skill chips
        if (skills.isNotEmpty()) {
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                skills.forEachIndexed { index, skill ->
                    InputChip(
                        selected = false,
                        onClick = { },
                        label = { Text(skill.name) },
                        trailingIcon = {
                            Icon(
                                Icons.Outlined.Close,
                                "Remove",
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        modifier = Modifier,
                    )
                }
            }
        }

        // Add new skill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = newSkillName,
                onValueChange = { newSkillName = it },
                label = { Text("Add Skill") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            )
            FilledTonalButton(
                onClick = {
                    if (newSkillName.isNotBlank()) {
                        onAddSkill(Skill(name = newSkillName.trim()))
                        newSkillName = ""
                    }
                },
                enabled = newSkillName.isNotBlank(),
            ) {
                Text("Add")
            }
        }
    }
}

// ==================== Projects ====================

@Composable
fun ProjectListEditor(
    projects: List<Project>,
    onUpdate: (Int, Project) -> Unit,
    onRemove: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        projects.forEachIndexed { index, project ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Project ${index + 1}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    IconButton(onClick = { onRemove(index) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Delete, "Remove", Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                    }
                }
                OutlinedTextField(value = project.name, onValueChange = { onUpdate(index, project.copy(name = it)) }, label = { Text("Project Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = project.description, onValueChange = { onUpdate(index, project.copy(description = it)) }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 4)
                OutlinedTextField(value = project.url, onValueChange = { onUpdate(index, project.copy(url = it)) }, label = { Text("URL (Optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
            if (index < projects.lastIndex) HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        }
        if (projects.isEmpty()) {
            Text("No projects added yet. Tap + to add.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ==================== Certifications ====================

@Composable
fun CertificationListEditor(
    certifications: List<Certification>,
    onUpdate: (Int, Certification) -> Unit,
    onRemove: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        certifications.forEachIndexed { index, cert ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Certification ${index + 1}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    IconButton(onClick = { onRemove(index) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Delete, "Remove", Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                    }
                }
                OutlinedTextField(value = cert.name, onValueChange = { onUpdate(index, cert.copy(name = it)) }, label = { Text("Certificate Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = cert.issuer, onValueChange = { onUpdate(index, cert.copy(issuer = it)) }, label = { Text("Issuing Organization") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(value = cert.date, onValueChange = { onUpdate(index, cert.copy(date = it)) }, label = { Text("Issue Date") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = cert.credentialId, onValueChange = { onUpdate(index, cert.copy(credentialId = it)) }, label = { Text("Credential ID") }, modifier = Modifier.weight(1f), singleLine = true)
                }
            }
            if (index < certifications.lastIndex) HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        }
        if (certifications.isEmpty()) {
            Text("No certifications added yet. Tap + to add.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ==================== Languages ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageListEditor(
    languages: List<Language>,
    onUpdate: (Int, Language) -> Unit,
    onRemove: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        languages.forEachIndexed { index, lang ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = lang.name,
                    onValueChange = { onUpdate(index, lang.copy(name = it)) },
                    label = { Text("Language") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
                // Proficiency dropdown
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.weight(1f),
                ) {
                    OutlinedTextField(
                        value = lang.proficiency.name.lowercase().replaceFirstChar { it.uppercase() },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Proficiency") },
                        modifier = Modifier.menuAnchor(),
                        singleLine = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        LanguageProficiency.entries.forEach { prof ->
                            DropdownMenuItem(
                                text = { Text(prof.name.lowercase().replaceFirstChar { it.uppercase() }) },
                                onClick = {
                                    onUpdate(index, lang.copy(proficiency = prof))
                                    expanded = false
                                },
                            )
                        }
                    }
                }
                IconButton(onClick = { onRemove(index) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.Delete, "Remove", Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                }
            }
        }
        if (languages.isEmpty()) {
            Text("No languages added yet. Tap + to add.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ==================== Achievements ====================

@Composable
fun AchievementListEditor(
    achievements: List<Achievement>,
    onUpdate: (Int, Achievement) -> Unit,
    onRemove: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        achievements.forEachIndexed { index, ach ->
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("${index + 1}.", modifier = Modifier.padding(top = 16.dp))
                OutlinedTextField(
                    value = ach.description,
                    onValueChange = { onUpdate(index, ach.copy(description = it)) },
                    label = { Text("Achievement") },
                    modifier = Modifier.weight(1f),
                    minLines = 1,
                    maxLines = 3,
                )
                IconButton(onClick = { onRemove(index) }, modifier = Modifier.size(32.dp).padding(top = 12.dp)) {
                    Icon(Icons.Filled.Delete, "Remove", Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                }
            }
        }
        if (achievements.isEmpty()) {
            Text("No achievements added yet. Tap + to add.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
