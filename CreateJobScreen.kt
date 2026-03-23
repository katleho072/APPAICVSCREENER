package com.example.airesumescreener.screens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.airesumescreener.model.WeightsInput
import com.example.airesumescreener.viewModel.ResumeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateJobScreen(
    viewModel: ResumeViewModel,
    onJobCreated: (String) -> Unit,
    onBack: () -> Unit
) {
    var title       by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var skillsW     by remember { mutableStateOf(0.40f) }
    var expW        by remember { mutableStateOf(0.20f) }
    var eduW        by remember { mutableStateOf(0.15f) }
    var titleW      by remember { mutableStateOf(0.15f) }
    var softW       by remember { mutableStateOf(0.10f) }

    val totalWeight = skillsW + expW + eduW + titleW + softW
    val weightsValid = totalWeight in 0.99f..1.01f

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Job") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Job title
            OutlinedTextField(
                value         = title,
                onValueChange = { title = it },
                label         = { Text("Job Title") },
                placeholder   = { Text("e.g. Senior Python Developer") },
                modifier      = Modifier.fillMaxWidth(),
                singleLine    = true,
                leadingIcon   = { Icon(Icons.Default.Work, null) }
            )

            // Job description
            OutlinedTextField(
                value         = description,
                onValueChange = { description = it },
                label         = { Text("Job Description") },
                placeholder   = { Text("Paste the full job description here...") },
                modifier      = Modifier.fillMaxWidth().height(180.dp),
                maxLines      = 10
            )

            // Scoring weights
            Text("Scoring Weights", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(
                "Total: ${"%.0f".format(totalWeight * 100)}% ${if (!weightsValid) "⚠ must equal 100%" else "✓"}",
                color = if (weightsValid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                fontSize = 13.sp
            )

            WeightSlider("Skills",      skillsW) { skillsW = it }
            WeightSlider("Experience",  expW)    { expW = it }
            WeightSlider("Education",   eduW)    { eduW = it }
            WeightSlider("Job Title",   titleW)  { titleW = it }
            WeightSlider("Soft Skills", softW)   { softW = it }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    if (title.isNotBlank() && description.isNotBlank() && weightsValid) {
                        val job = viewModel.createJob(
                            title       = title,
                            description = description,
                            weights     = WeightsInput(skillsW, expW, eduW, titleW, softW)
                        )
                        onJobCreated(job.id)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled  = title.isNotBlank() && description.isNotBlank() && weightsValid
            ) {
                Icon(Icons.Default.ArrowForward, null)
                Spacer(Modifier.width(8.dp))
                Text("Next: Upload CVs", fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun WeightSlider(label: String, value: Float, onChange: (Float) -> Unit) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 14.sp)
            Text("${"%.0f".format(value * 100)}%", fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        Slider(
            value         = value,
            onValueChange = { onChange((it * 20).toInt() / 20f) },  // snap to 5% increments
            valueRange    = 0f..1f,
            steps         = 19,
            modifier      = Modifier.fillMaxWidth()
        )
    }
}
