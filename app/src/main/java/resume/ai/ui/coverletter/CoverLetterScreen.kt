package resume.ai.ui.coverletter

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoverLetterScreen(
    viewModel: CoverLetterViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val clipboardManager = LocalClipboardManager.current
    var showCopiedSnackbar by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Cover Letter Generator") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        },
    ) { padding ->
        when {
            uiState.isLoadingResume -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            uiState.resume == null -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text("Resume not found")
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Target Job Details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    
                    OutlinedTextField(
                        value = uiState.targetJobTitle,
                        onValueChange = { viewModel.updateJobTitle(it) },
                        label = { Text("Job Title (e.g., Software Engineer)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))
                    
                    OutlinedTextField(
                        value = uiState.targetCompany,
                        onValueChange = { viewModel.updateCompany(it) },
                        label = { Text("Company (e.g., Google)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))
                    
                    OutlinedTextField(
                        value = uiState.jobDescription,
                        onValueChange = { viewModel.updateJobDescription(it) },
                        label = { Text("Job Description (Optional)") },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp, max = 200.dp),
                        placeholder = { Text("Paste job description for better personalization.") },
                    )
                    
                    Spacer(Modifier.height(24.dp))
                    
                    Button(
                        onClick = { viewModel.generateCoverLetter() },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isGenerating && uiState.targetJobTitle.isNotBlank() && uiState.targetCompany.isNotBlank()
                    ) {
                        Text(if (uiState.isGenerating) "Generating..." else "Generate Cover Letter")
                    }
                    
                    Spacer(Modifier.height(32.dp))
                    
                    if (uiState.isGenerating) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(16.dp))
                        Text("Drafting your cover letter...")
                    } else if (uiState.generatedCoverLetter.isNotBlank()) {
                        Text("Generated Cover Letter", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                OutlinedTextField(
                                    value = uiState.generatedCoverLetter,
                                    onValueChange = { viewModel.updateGeneratedCoverLetter(it) },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 300.dp),
                                )
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = { 
                                        clipboardManager.setText(AnnotatedString(uiState.generatedCoverLetter))
                                        showCopiedSnackbar = true
                                    },
                                    modifier = Modifier.align(Alignment.End),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                                    Spacer(Modifier.width(8.dp))
                                    Text("Copy")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
