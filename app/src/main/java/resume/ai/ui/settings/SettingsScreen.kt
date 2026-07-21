package resume.ai.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import resume.ai.core.model.AiProviderType
import resume.ai.core.model.PageSize
import resume.ai.core.model.ThemeMode
import android.content.Intent
import android.net.Uri
import android.content.ActivityNotFoundException
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings by viewModel.settings.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            // Appearance
            SettingsGroupHeader("Appearance")
            SettingsDropdownItem(
                icon = Icons.Outlined.DarkMode,
                title = "Theme",
                currentValue = settings.themeMode.name.lowercase().replaceFirstChar { it.uppercase() },
                options = ThemeMode.entries.map { it.name.lowercase().replaceFirstChar { c -> c.uppercase() } },
                onSelect = { viewModel.setThemeMode(ThemeMode.entries[it]) },
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

            // Editor
            SettingsGroupHeader("Editor")
            SettingsSwitchItem(
                icon = Icons.Outlined.Save,
                title = "Auto Save",
                subtitle = "Automatically save changes while editing",
                isChecked = settings.autoSave,
                onCheckedChange = { viewModel.setAutoSave(it) },
            )
            SettingsDropdownItem(
                icon = Icons.Outlined.Description,
                title = "Default Page Size",
                currentValue = settings.defaultPageSize.name,
                options = PageSize.entries.map { it.name },
                onSelect = { viewModel.setPageSize(PageSize.entries[it]) },
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

            // Cloud
            SettingsGroupHeader("Cloud Synchronization")
            SettingsSwitchItem(
                icon = Icons.Outlined.CloudSync,
                title = "Cloud Backup",
                subtitle = "Sync resumes to Firebase to access on all devices",
                isChecked = settings.cloudBackup,
                onCheckedChange = { viewModel.setCloudBackup(it) },
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

            // AI
            SettingsGroupHeader("AI Settings")
            SettingsDropdownItem(
                icon = Icons.Outlined.AutoAwesome,
                title = "AI Provider",
                currentValue = when (settings.aiProvider) {
                    AiProviderType.MOCK -> "Demo (No API Key)"
                    AiProviderType.GEMINI -> "Google Gemini"
                    AiProviderType.OPENAI -> "OpenAI GPT"
                },
                options = listOf("Demo (No API Key)", "Google Gemini", "OpenAI GPT"),
                onSelect = { viewModel.setAiProvider(AiProviderType.entries[it]) },
            )
            if (settings.aiProvider != AiProviderType.MOCK) {
                var apiKey by remember { mutableStateOf(settings.aiApiKey) }
                SettingsTextInputItem(
                    icon = Icons.Outlined.Key,
                    title = "API Key",
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    onSave = { viewModel.setAiApiKey(apiKey) },
                )
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

            // About
            SettingsGroupHeader("About")
            val context = LocalContext.current
            
            SettingsItem(
                icon = Icons.Outlined.Share, 
                title = "Share App", 
                subtitle = "Tell your friends about Resume AI",
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Check out Resume AI!")
                        putExtra(Intent.EXTRA_TEXT, "I'm using Resume AI to build my resume perfectly. You should try it! https://play.google.com/store/apps/details?id=${context.packageName}")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share via"))
                }
            )
            SettingsItem(
                icon = Icons.Outlined.StarRate, 
                title = "Rate Us", 
                subtitle = "Leave a review on the Play Store",
                onClick = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${context.packageName}")))
                    } catch (e: ActivityNotFoundException) {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}")))
                    }
                }
            )
            SettingsItem(
                icon = Icons.Outlined.SystemUpdate, 
                title = "Check for Updates", 
                subtitle = "Make sure you're on the latest version",
                onClick = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${context.packageName}")))
                    } catch (e: ActivityNotFoundException) {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}")))
                    }
                }
            )
            SettingsItem(icon = Icons.Outlined.Info, title = "Version", subtitle = "1.0.0")
            SettingsItem(
                icon = Icons.Outlined.PrivacyTip, 
                title = "Privacy Policy", 
                subtitle = "View our privacy policy",
                onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com/privacy-policy")))
                }
            )
            SettingsItem(
                icon = Icons.Outlined.Security, 
                title = "Data Safety", 
                subtitle = "Learn how we protect your data",
                onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com/data-safety")))
                }
            )
            SettingsItem(
                icon = Icons.Outlined.Feedback, 
                title = "Send Feedback", 
                subtitle = "Help us improve",
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:")
                        putExtra(Intent.EXTRA_EMAIL, arrayOf("support@example.com"))
                        putExtra(Intent.EXTRA_SUBJECT, "Feedback for Resume AI")
                    }
                    try {
                        context.startActivity(intent)
                    } catch (e: ActivityNotFoundException) {
                        // Handle case where no email app is installed
                    }
                }
            )

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SettingsGroupHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
    )
}

@Composable
private fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            subtitle?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SettingsSwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!isChecked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = isChecked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsDropdownItem(
    icon: ImageVector,
    title: String,
    currentValue: String,
    options: List<String>,
    onSelect: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = true }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(currentValue, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
        Box {
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEachIndexed { index, option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = { expanded = false; onSelect(index) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsTextInputItem(
    icon: ImageVector,
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(16.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(title) },
            modifier = Modifier.weight(1f),
            singleLine = true,
        )
        Spacer(Modifier.width(8.dp))
        TextButton(onClick = onSave) { Text("Save") }
    }
}
