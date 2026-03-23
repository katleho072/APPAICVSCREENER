package com.example.airesumescreener.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.airesumescreener.network.TokenManager
import com.example.airesumescreener.viewModel.AuthViewModel
import com.example.airesumescreener.viewModel.ResumeViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel,
    resumeViewModel: ResumeViewModel,
    onLogout: () -> Unit,
    onBack:   () -> Unit
) {
    val context  = LocalContext.current
    val tm       = remember { TokenManager(context) }
    val jobs     by resumeViewModel.jobs.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    // Logout confirmation dialog
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            icon    = { Icon(Icons.Default.Logout, null) },
            title   = { Text("Sign out?") },
            text    = { Text("You will need to sign in again to access the app.") },
            confirmButton = {
                TextButton(onClick = {
                    authViewModel.logout(context)
                    showDialog = false
                    onLogout()
                }) { Text("Sign out", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // Profile header with blue gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(BlueMid, BlueLight)))
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Avatar circle with initials
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text       = tm.getUserName().take(1).uppercase(),
                            fontSize   = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color      = Color.White
                        )
                    }
                    Text(tm.getUserName(),
                        fontSize   = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color      = Color.White)
                    Text(tm.getUserCompany(),
                        fontSize = 14.sp,
                        color    = Color.White.copy(alpha = 0.85f))
                    Text(tm.getUserEmail(),
                        fontSize = 13.sp,
                        color    = Color.White.copy(alpha = 0.70f))
                }
            }

            // Stats row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon     = Icons.Default.Work,
                    value    = jobs.size.toString(),
                    label    = "Jobs Created"
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon     = Icons.Default.People,
                    value    = "—",
                    label    = "CVs Screened"
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon     = Icons.Default.AutoAwesome,
                    value    = "BERT",
                    label    = "AI Model"
                )
            }

            HorizontalDivider()

            // Settings items
            ProfileItem(Icons.Default.Person,    "Full Name",    tm.getUserName())
            ProfileItem(Icons.Default.Email,     "Email",        tm.getUserEmail())
            ProfileItem(Icons.Default.Business,  "Company",      tm.getUserCompany())
            ProfileItem(Icons.Default.Security,  "Account Type", "HR Administrator")
            ProfileItem(Icons.Default.SmartToy,  "NLP Engine",   "BERT (all-MiniLM-L6-v2)")

            HorizontalDivider()

            Spacer(Modifier.height(8.dp))

            // Logout button
            ListItem(
                headlineContent = {
                    Text("Sign Out", color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium)
                },
                leadingContent = {
                    Icon(Icons.Default.Logout, null,
                        tint = MaterialTheme.colorScheme.error)
                },
                modifier = Modifier.fillMaxWidth(),
                trailingContent = { Icon(Icons.Default.ChevronRight, null,
                    tint = MaterialTheme.colorScheme.error) },
                colors = ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                )
            )
            // Clickable via Box overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)  // invisible tap target trigger
            )
            TextButton(
                onClick  = { showDialog = true },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors   = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Default.Logout, null)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out of Account", fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun StatCard(modifier: Modifier, icon: ImageVector, value: String, label: String) {
    Card(
        modifier = modifier,
        colors   = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
        }
    }
}

@Composable
private fun ProfileItem(icon: ImageVector, label: String, value: String) {
    ListItem(
        headlineContent  = { Text(value) },
        overlineContent  = { Text(label, fontSize = 11.sp) },
        leadingContent   = {
            Icon(icon, null, tint = BlueMid, modifier = Modifier.size(22.dp))
        }
    )
}
