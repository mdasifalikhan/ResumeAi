package resume.ai.ui.ats

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import resume.ai.core.model.AtsScore
import resume.ai.core.model.SuggestionSeverity
import resume.ai.theme.ScoreAverage
import resume.ai.theme.ScoreExcellent
import resume.ai.theme.ScoreGood
import resume.ai.theme.ScorePoor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AtsScoreScreen(
    viewModel: AtsScoreViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("ATS Score Analysis") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.rescore() }) {
                        Icon(Icons.Filled.Refresh, "Rescore")
                    }
                },
            )
        },
    ) { padding ->
        when {
            uiState.isLoading -> {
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
                    OutlinedTextField(
                        value = uiState.jobDescription,
                        onValueChange = { viewModel.updateJobDescription(it) },
                        label = { Text("Target Job Description (Optional)") },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp, max = 200.dp),
                        placeholder = { Text("Paste job description here for accurate ATS scoring.") },
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.rescore() },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isScoring
                    ) {
                        Text(if (uiState.isScoring) "Analyzing..." else "Analyze Resume against Job Description")
                    }
                    Spacer(Modifier.height(24.dp))

                    if (uiState.isScoring) {
                        Spacer(Modifier.height(48.dp))
                        CircularProgressIndicator()
                        Spacer(Modifier.height(16.dp))
                        Text("Analyzing your resume...", style = MaterialTheme.typography.bodyLarge)
                    } else {
                        uiState.score?.let { score ->
                            // Score gauge
                            ScoreGauge(score = score.overallScore)
                            Spacer(Modifier.height(24.dp))

                            // Section scores
                            Text("Section Breakdown", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(12.dp))
                            score.sectionScores.forEach { (section, sectionScore) ->
                                SectionScoreRow(section = section, score = sectionScore)
                            }

                            Spacer(Modifier.height(24.dp))

                            // Keywords
                            if (score.keywordMatches.isNotEmpty()) {
                                Text("Matched Keywords", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(8.dp))
                                @OptIn(ExperimentalLayoutApi::class)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    score.keywordMatches.forEach { keyword ->
                                        SuggestionChip(onClick = {}, label = { Text(keyword) })
                                    }
                                }
                                Spacer(Modifier.height(16.dp))
                            }

                            if (score.missingKeywords.isNotEmpty()) {
                                Text("Missing Keywords", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.error)
                                Spacer(Modifier.height(8.dp))
                                @OptIn(ExperimentalLayoutApi::class)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    score.missingKeywords.forEach { keyword ->
                                        SuggestionChip(onClick = {}, label = { Text(keyword) })
                                    }
                                }
                                Spacer(Modifier.height(24.dp))
                            }

                            // Suggestions
                            if (score.suggestions.isNotEmpty()) {
                                Text("Improvement Suggestions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(12.dp))
                                score.suggestions.forEach { suggestion ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = when (suggestion.severity) {
                                                SuggestionSeverity.CRITICAL -> MaterialTheme.colorScheme.errorContainer
                                                SuggestionSeverity.WARNING -> MaterialTheme.colorScheme.tertiaryContainer
                                                SuggestionSeverity.INFO -> MaterialTheme.colorScheme.surfaceContainerLow
                                            }
                                        ),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.Top,
                                        ) {
                                            Icon(
                                                imageVector = when (suggestion.severity) {
                                                    SuggestionSeverity.CRITICAL -> Icons.Outlined.Error
                                                    SuggestionSeverity.WARNING -> Icons.Outlined.Warning
                                                    SuggestionSeverity.INFO -> Icons.Outlined.Info
                                                },
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp),
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Column {
                                                Text(suggestion.category, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                                Text(suggestion.message, style = MaterialTheme.typography.bodyMedium)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreGauge(score: Int) {
    val animatedScore by animateFloatAsState(
        targetValue = score.toFloat(),
        animationSpec = tween(1500),
        label = "score",
    )
    val color = when {
        score >= 80 -> ScoreExcellent
        score >= 60 -> ScoreGood
        score >= 40 -> ScoreAverage
        else -> ScorePoor
    }

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp)) {
        Canvas(modifier = Modifier.size(180.dp)) {
            val strokeWidth = 16.dp.toPx()
            val startAngle = 135f
            val maxSweep = 270f

            // Background arc
            drawArc(
                color = Color.Gray.copy(alpha = 0.2f),
                startAngle = startAngle,
                sweepAngle = maxSweep,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                size = Size(size.width - strokeWidth, size.height - strokeWidth),
            )

            // Score arc
            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = maxSweep * (animatedScore / 100f),
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                size = Size(size.width - strokeWidth, size.height - strokeWidth),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${animatedScore.toInt()}",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = color,
            )
            Text(
                text = "out of 100",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SectionScoreRow(section: String, score: Int) {
    val color = when {
        score >= 80 -> ScoreExcellent
        score >= 60 -> ScoreGood
        score >= 40 -> ScoreAverage
        else -> ScorePoor
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(section, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        LinearProgressIndicator(
            progress = { score / 100f },
            modifier = Modifier.weight(1.5f).height(8.dp),
            color = color,
            trackColor = color.copy(alpha = 0.2f),
        )
        Text(
            text = "$score%",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(40.dp),
            textAlign = TextAlign.End,
        )
    }
}
