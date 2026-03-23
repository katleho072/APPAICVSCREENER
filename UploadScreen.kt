package com.example.airesumescreener.screens
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.airesumescreener.viewModel.ResumeViewModel
import com.example.airesumescreener.viewModel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadScreen(
    viewModel: ResumeViewModel,
    jobId: String,
    onAnalyze: () -> Unit,
    onBack: () -> Unit
) {
    val context       = LocalContext.current
    val jobs          by viewModel.jobs.collectAsStateWithLifecycle()
    val selectedFiles by viewModel.selectedFiles.collectAsStateWithLifecycle()
    val analyzeState  by viewModel.analyzeState.collectAsStateWithLifecycle()
    val job           = jobs.find { it.id == jobId } ?: return

    // File picker — supports PDF and DOCX, multiple files
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        viewModel.setSelectedFiles(uris)
    }

    // Navigate to results when analysis succeeds
    LaunchedEffect(analyzeState) {
        if (analyzeState is UiState.Success) onAnalyze()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(job.title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Upload button
            OutlinedButton(
                onClick   = { filePicker.launch("*/*") },
                modifier  = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Icon(Icons.Default.AttachFile, null)
                Spacer(Modifier.width(8.dp))
                Text("Select CV Files (PDF / DOCX)")
            }

            // Selected files list
            if (selectedFiles.isNotEmpty()) {
                Text(
                    "${selectedFiles.size} file(s) selected",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(selectedFiles) { uri ->
                        Card(Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Description,
                                    null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    uri.lastPathSegment ?: "CV file",
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.UploadFile, null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.outline)
                        Spacer(Modifier.height(12.dp))
                        Text("No files selected yet",
                            color = MaterialTheme.colorScheme.outline)
                    }
                }
            }

            // Error message
            if (analyzeState is UiState.Error) {
                Card(colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Text(
                        (analyzeState as UiState.Error).message,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            // Analyze button
            Button(
                onClick  = { viewModel.analyzeFiles(context, job) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled  = selectedFiles.isNotEmpty() && analyzeState !is UiState.Loading
            ) {
                if (analyzeState is UiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color    = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Analyzing CVs...")
                } else {
                    Icon(Icons.Default.Analytics, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Analyze & Rank CVs", fontSize = 16.sp)
                }
            }
        }
    }
}