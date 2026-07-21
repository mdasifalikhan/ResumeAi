package resume.ai.ui.preview

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import resume.ai.core.model.HeaderStyle
import resume.ai.core.model.LayoutStyle
import resume.ai.core.model.Resume
import resume.ai.core.model.PageSize
import resume.ai.data.repository.ResumeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

import resume.ai.data.repository.SettingsRepository

// ==================== ViewModel ====================

@HiltViewModel
class ResumePreviewViewModel @Inject constructor(
    private val resumeRepository: ResumeRepository,
    private val settingsRepository: SettingsRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val resumeId: String = savedStateHandle.get<String>("resumeId") ?: ""

    private val _resume = MutableStateFlow<Resume?>(null)
    val resume: StateFlow<Resume?> = _resume.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            _resume.value = resumeRepository.getResumeByIdOnce(resumeId)
            _isLoading.value = false
        }
    }

    fun onExportSuccess() {
        viewModelScope.launch {
            settingsRepository.incrementExportCount()
        }
    }

    fun updateTemplateConfig(
        primaryColor: Long, 
        fontFamily: String,
        headerStyle: HeaderStyle,
        layoutStyle: LayoutStyle,
        pageSize: PageSize
    ) {
        val currentResume = _resume.value ?: return
        viewModelScope.launch {
            val updatedResume = currentResume.copy(
                templateConfig = currentResume.templateConfig.copy(
                    primaryColor = primaryColor,
                    fontFamily = fontFamily,
                    headerStyle = headerStyle,
                    layoutStyle = layoutStyle,
                    pageSize = pageSize
                )
            )
            resumeRepository.saveResume(updatedResume)
            _resume.value = updatedResume
        }
    }
}

// ==================== Screen ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumePreviewScreen(
    viewModel: ResumePreviewViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val resume by viewModel.resume.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val context = LocalContext.current
    var showCustomization by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Resume Preview") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    resume?.let { r ->
                        IconButton(onClick = { showCustomization = true }) {
                            Icon(Icons.Filled.Palette, "Customize")
                        }
                        var showShareMenu by remember { mutableStateOf(false) }
                        Box {
                            IconButton(onClick = { showShareMenu = true }) {
                                Icon(Icons.Filled.Share, contentDescription = "Share")
                            }
                            DropdownMenu(
                                expanded = showShareMenu,
                                onDismissRequest = { showShareMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Share as PDF") },
                                    onClick = {
                                        showShareMenu = false
                                        sharePdf(context, r) { viewModel.onExportSuccess() }
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Share as DOCX") },
                                    onClick = {
                                        showShareMenu = false
                                        shareDocx(context, r) { viewModel.onExportSuccess() }
                                    }
                                )
                            }
                        }
                    }
                },
            )
        },
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (resume == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Resume not found")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
            ) {
                // Live PDF Preview
                resume?.let { r ->
                    PdfLivePreview(
                        resume = r,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Export buttons
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = { resume?.let { exportPdf(context, it) { viewModel.onExportSuccess() } } },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, null, Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("PDF")
                    }
                    Button(
                        onClick = { resume?.let { exportDocx(context, it) { viewModel.onExportSuccess() } } },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.Share, null, Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("DOCX")
                    }
                }
            }
        }

        if (showCustomization && resume != null) {
            CustomizationBottomSheet(
                resume = resume!!,
                onDismiss = { showCustomization = false },
                onStyleChanged = { color, font, headerStyle, layoutStyle, pageSize ->
                    viewModel.updateTemplateConfig(color, font, headerStyle, layoutStyle, pageSize)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomizationBottomSheet(
    resume: Resume,
    onDismiss: () -> Unit,
    onStyleChanged: (primaryColor: Long, fontFamily: String, headerStyle: HeaderStyle, layoutStyle: LayoutStyle, pageSize: PageSize) -> Unit
) {
    val colors = listOf(
        0xFF4F46E5, // Indigo (default)
        0xFF0D9488, // Teal
        0xFFE11D48, // Rose
        0xFFD97706, // Amber
        0xFF059669, // Emerald
        0xFF475569  // Slate
    )
    val fonts = listOf("Sans Serif", "Serif", "Monospace")

    var selectedColor by remember { mutableStateOf(resume.templateConfig.primaryColor) }
    var selectedFont by remember { mutableStateOf(resume.templateConfig.fontFamily) }
    var selectedHeader by remember { mutableStateOf(resume.templateConfig.headerStyle) }
    var selectedLayout by remember { mutableStateOf(resume.templateConfig.layoutStyle) }
    var selectedPageSize by remember { mutableStateOf(resume.templateConfig.pageSize) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp).padding(bottom = 32.dp)
        ) {
            Text("Customize Style", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(24.dp))
            
            Text("Accent Color", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                colors.forEach { colorVal ->
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(androidx.compose.ui.graphics.Color(colorVal))
                            .clickable {
                                selectedColor = colorVal
                                onStyleChanged(selectedColor, selectedFont, selectedHeader, selectedLayout, selectedPageSize)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selectedColor == colorVal) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = androidx.compose.ui.graphics.Color.White)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            
            Text("Font Family", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val options = listOf("Inter", "Outfit", "Serif")
                options.forEach { font ->
                    FilterChip(
                        selected = selectedFont.equals(font, ignoreCase = true),
                        onClick = {
                            selectedFont = font
                            onStyleChanged(selectedColor, selectedFont, selectedHeader, selectedLayout, selectedPageSize)
                        },
                        label = { Text(font) }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Text("Layout", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LayoutStyle.entries.forEach { layout ->
                    val label = if (layout == LayoutStyle.SINGLE_COLUMN) "Single Column" else "Two Column"
                    FilterChip(
                        selected = selectedLayout == layout,
                        onClick = {
                            selectedLayout = layout
                            onStyleChanged(selectedColor, selectedFont, selectedHeader, selectedLayout, selectedPageSize)
                        },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Text("Header Style", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HeaderStyle.entries.forEach { header ->
                    val label = header.name.lowercase().replace("_", " ").replaceFirstChar { it.uppercase() }
                    FilterChip(
                        selected = selectedHeader == header,
                        onClick = {
                            selectedHeader = header
                            onStyleChanged(selectedColor, selectedFont, selectedHeader, selectedLayout, selectedPageSize)
                        },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Text("Page Size", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PageSize.entries.forEach { size ->
                    val label = size.name.lowercase().replaceFirstChar { it.uppercase() }
                    FilterChip(
                        selected = selectedPageSize == size,
                        onClick = {
                            selectedPageSize = size
                            onStyleChanged(selectedColor, selectedFont, selectedHeader, selectedLayout, selectedPageSize)
                        },
                        label = { Text(label) }
                    )
                }
            }
        }
    }
}

// ==================== PDF Export ====================

@Composable
private fun PdfLivePreview(resume: Resume, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var bitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }

    LaunchedEffect(resume) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val document = generatePdfDocument(context, resume)
                val file = File(context.cacheDir, "live_preview.pdf")
                document.writeTo(FileOutputStream(file))
                document.close()

                val fd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                val renderer = PdfRenderer(fd)
                if (renderer.pageCount > 0) {
                    val page = renderer.openPage(0)
                    // Render to a bitmap at higher resolution for crispness
                    val bmp = android.graphics.Bitmap.createBitmap(
                        page.width * 2, page.height * 2, android.graphics.Bitmap.Config.ARGB_8888
                    )
                    bmp.eraseColor(android.graphics.Color.WHITE)
                    
                    val matrix = android.graphics.Matrix().apply {
                        postScale(2f, 2f)
                    }
                    
                    page.render(bmp, null, matrix, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    page.close()
                    bitmap = bmp
                }
                renderer.close()
                fd.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    if (bitmap != null) {
        Card(
            modifier = modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = "PDF Preview",
                modifier = Modifier.fillMaxWidth().aspectRatio(595f / 842f), // A4 ratio
                contentScale = ContentScale.FillWidth
            )
        }
    } else {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}

private fun exportPdf(context: Context, resume: Resume, onSuccess: () -> Unit) {
    try {
        val document = generatePdfDocument(context, resume)
        val fileName = "${resume.title.replace(" ", "_")}_Resume.pdf"
        val file = File(context.cacheDir, fileName)
        document.writeTo(FileOutputStream(file))
        document.close()
        
        onSuccess()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Open PDF"))
    } catch (e: Exception) {
        Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

private fun sharePdf(context: Context, resume: Resume, onSuccess: () -> Unit) {
    try {
        val document = generatePdfDocument(context, resume)
        val fileName = "${resume.title.replace(" ", "_")}_Resume.pdf"
        val file = File(context.cacheDir, fileName)
        document.writeTo(FileOutputStream(file))
        document.close()
        
        onSuccess()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Resume"))
    } catch (e: Exception) {
        Toast.makeText(context, "Share failed: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

private fun exportDocx(context: Context, resume: Resume, onSuccess: () -> Unit) {
    try {
        val document = generateDocxDocument(context, resume)
        val fileName = "${resume.title.replace(" ", "_")}_Resume.docx"
        val file = File(context.cacheDir, fileName)
        document.write(FileOutputStream(file))
        document.close()
        
        onSuccess()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Open DOCX"))
    } catch (e: Exception) {
        Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

private fun shareDocx(context: Context, resume: Resume, onSuccess: () -> Unit) {
    try {
        val document = generateDocxDocument(context, resume)
        val fileName = "${resume.title.replace(" ", "_")}_Resume.docx"
        val file = File(context.cacheDir, fileName)
        document.write(FileOutputStream(file))
        document.close()
        
        onSuccess()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Resume"))
    } catch (e: Exception) {
        Toast.makeText(context, "Share failed: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
