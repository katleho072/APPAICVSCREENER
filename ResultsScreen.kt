package com.example.airesumescreener.screens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.airesumescreener.viewModel.ResumeViewModel
import com.example.airesumescreener.viewModel.UiState
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.airesumescreener.model.AnalyzeResponse


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    viewModel: ResumeViewModel,
    onBack: () -> Unit
) {
    val state    by viewModel.analyzeState.collectAsStateWithLifecycle()
    val response = (state as? UiState.Success<AnalyzeResponse>)?.data

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (response != null)
                            "Results — ${response.total_candidates} candidates"
                        else "Results"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->

        if (response == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No results yet.", color = MaterialTheme.colorScheme.outline)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top 3 summary row
            item {
                val medals = listOf("🥇", "🥈", "🥉")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    response.results.take(3).forEachIndexed { i, r ->
                        Card(
                            modifier = Modifier.weight(1f),
                            colors   = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(medals.getOrElse(i) { "#${r.rank}" }, fontSize = 20.sp)
                                Text("${r.total_score}%",
                                    fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(r.candidate_id.take(12),
                                    fontSize = 11.sp, maxLines = 1,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                HorizontalDivider()
            }

            // Candidate cards
            items(response.results) { r ->
                val score     = r.total_score
                val rankColor = when (r.rank) {
                    1    -> Color(0xFF1B5E20)
                    2    -> Color(0xFF1565C0)
                    3    -> Color(0xFFE65100)
                    else -> MaterialTheme.colorScheme.outline
                }

                Card(
                    modifier  = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Header row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color    = rankColor,
                                    shape    = MaterialTheme.shapes.small,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("#${r.rank}",
                                            color      = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize   = 13.sp)
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(r.candidate_id,
                                    fontWeight = FontWeight.Bold,
                                    fontSize   = 15.sp)
                            }
                            Text("${score}%",
                                fontWeight = FontWeight.Bold,
                                fontSize   = 24.sp,
                                color      = rankColor)
                        }

                        // Explanation
                        Text(r.explanation,
                            fontSize = 13.sp,
                            color    = MaterialTheme.colorScheme.onSurfaceVariant)

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                        // Score bars
                        val sections = listOf("skills","experience","education","title","soft_skills")
                        val labels   = listOf("Skills","Experience","Education","Title","Soft Skills")

                        sections.zip(labels).forEach { (section, label) ->
                            val s = r.breakdown[section]?.score ?: 0f
                            val barColor = when {
                                s >= 70f -> Color(0xFF2E7D32)
                                s >= 40f -> Color(0xFFF57F17)
                                else     -> Color(0xFFC62828)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(label,
                                    fontSize = 12.sp,
                                    modifier = Modifier.width(80.dp))
                                LinearProgressIndicator(
                                    progress   = { s / 100f },
                                    modifier   = Modifier.weight(1f).height(6.dp),
                                    color      = barColor,
                                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                )
                                Text("${s.toInt()}%",
                                    fontSize   = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier   = Modifier.width(36.dp))
                            }
                        }

                        // Matched skills
                        val matched = r.breakdown["skills"]?.matched ?: emptyList()
                        if (matched.isNotEmpty()) {
                            Text("Matched skills:",
                                fontSize = 12.sp,
                                color    = MaterialTheme.colorScheme.outline)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                matched.take(5).forEach { skill ->
                                    SuggestionChip(
                                        onClick = {},
                                        label   = { Text(skill, fontSize = 11.sp) },
                                        colors  = SuggestionChipDefaults.suggestionChipColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer
                                        )
                                    )
                                }
                            }
                        }

                        // Missing skills
                        val missing = r.breakdown["skills"]?.missing ?: emptyList()
                        if (missing.isNotEmpty()) {
                            Text("Missing skills:",
                                fontSize = 12.sp,
                                color    = MaterialTheme.colorScheme.error)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                missing.take(4).forEach { skill ->
                                    SuggestionChip(
                                        onClick = {},
                                        label   = { Text(skill, fontSize = 11.sp) },
                                        colors  = SuggestionChipDefaults.suggestionChipColors(
                                            containerColor = MaterialTheme.colorScheme.errorContainer
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}





/*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    viewModel: ResumeViewModel,
    jobId: String,
    onBack: () -> Unit
) {
    val analyzeState by viewModel.analyzeState.collectAsStateWithLifecycle()
    val response     = (analyzeState as? UiState.Success)?.data ?: return

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Results — ${response.total_candidates} candidates") },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.resetAnalyzeState()
                        onBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(response.results) { result ->
                val rankColor = when (result.rank) {
                    1    -> Color(0xFF1B5E20)
                    2    -> Color(0xFF1565C0)
                    3    -> Color(0xFFE65100)
                    else -> MaterialTheme.colorScheme.outline
                }

                Card(
                    modifier  = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {

                        // Header row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color        = rankColor,
                                    shape        = MaterialTheme.shapes.small,
                                    modifier     = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            "#${result.rank}",
                                            color      = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize   = 13.sp
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(result.candidate_id,
                                    fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                            Text(
                                "${result.total_score}%",
                                fontWeight = FontWeight.Bold,
                                fontSize   = 22.sp,
                                color      = rankColor
                            )
                        }

                        // Explanation
                        Text(result.explanation,
                            fontSize = 13.sp,
                            color    = MaterialTheme.colorScheme.onSurfaceVariant)

                        HorizontalDivider()

                        // Score breakdown
                        result.breakdown.entries
                            .sortedByDescending { it.value.score }
                            .forEach { (section, score) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(section.replaceFirstChar { it.uppercase() },
                                        fontSize = 13.sp, modifier = Modifier.weight(1f))
                                    LinearProgressIndicator(
                                        progress = { score.score / 100f },
                                        modifier = Modifier.width(100.dp).height(6.dp),
                                        color    = when {
                                            score.score >= 70 -> Color(0xFF2E7D32)
                                            score.score >= 40 -> Color(0xFFF57F17)
                                            else              -> Color(0xFFC62828)
                                        }
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("${score.score}%",
                                        fontSize = 13.sp, fontWeight = FontWeight.Bold,
                                        modifier = Modifier.width(40.dp))
                                }
                            }

                        // Matched skills chips
                        val matched = result.breakdown["skills"]?.matched ?: emptyList()
                        if (matched.isNotEmpty()) {
                            Text("Matched skills:", fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.outline)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                matched.take(5).forEach { skill ->
                                    SuggestionChip(
                                        onClick = {},
                                        label   = { Text(skill, fontSize = 11.sp) },
                                        colors  = SuggestionChipDefaults.suggestionChipColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
*/

