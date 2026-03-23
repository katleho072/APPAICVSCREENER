package com.example.airesumescreener.screens



import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.airesumescreener.viewModel.AuthState
import com.example.airesumescreener.viewModel.AuthViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onAuthenticated: () -> Unit
) {
    val context    = LocalContext.current
    val authState  by viewModel.authState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(authState) {
        if (authState is AuthState.Success) onAuthenticated()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BlueDark, BlueMid)))
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 56.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Default.Psychology, null,
                modifier = Modifier.size(52.dp), tint = Color.White)
            Text("Resume Screener",
                fontSize   = 26.sp,
                fontWeight = FontWeight.Bold,
                color      = Color.White)
            Text("AI-powered candidate ranking",
                fontSize = 13.sp,
                color    = Color.White.copy(alpha = 0.75f))
        }

        // Card with tabs
        Card(
            modifier = Modifier.fillMaxSize(),
            shape    = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Tab row
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(selected = selectedTab == 0,
                        onClick  = { selectedTab = 0; viewModel.resetState() },
                        text     = { Text("Login") })
                    Tab(selected = selectedTab == 1,
                        onClick  = { selectedTab = 1; viewModel.resetState() },
                        text     = { Text("Register") })
                }

                // Error message
                if (authState is AuthState.Error) {
                    Card(colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Error, null,
                                tint     = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text((authState as AuthState.Error).message,
                                color    = MaterialTheme.colorScheme.onErrorContainer,
                                fontSize = 13.sp)
                        }
                    }
                }

                if (selectedTab == 0) {
                    LoginForm(
                        isLoading = authState is AuthState.Loading,
                        onLogin   = { email, password ->
                            viewModel.login(context, email, password)
                        }
                    )
                } else {
                    RegisterForm(
                        isLoading   = authState is AuthState.Loading,
                        onRegister  = { name, email, company, password, confirm ->
                            viewModel.register(context, name, email, company, password, confirm)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginForm(isLoading: Boolean, onLogin: (String, String) -> Unit) {
    var email    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Welcome back", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Sign in to your HR account", color = MaterialTheme.colorScheme.outline, fontSize = 14.sp)

        OutlinedTextField(
            value         = email,
            onValueChange = { email = it },
            label         = { Text("Email") },
            modifier      = Modifier.fillMaxWidth(),
            singleLine    = true,
            leadingIcon   = { Icon(Icons.Default.Email, null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        OutlinedTextField(
            value         = password,
            onValueChange = { password = it },
            label         = { Text("Password") },
            modifier      = Modifier.fillMaxWidth(),
            singleLine    = true,
            leadingIcon   = { Icon(Icons.Default.Lock, null) },
            trailingIcon  = {
                IconButton(onClick = { showPass = !showPass }) {
                    Icon(if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                }
            },
            visualTransformation = if (showPass) VisualTransformation.None
            else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        Button(
            onClick  = { onLogin(email, password) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            enabled  = email.isNotBlank() && password.isNotBlank() && !isLoading,
            colors   = ButtonDefaults.buttonColors(containerColor = BlueMid)
        ) {
            if (isLoading) {
                CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("Signing in...")
            } else {
                Icon(Icons.Default.Login, null)
                Spacer(Modifier.width(8.dp))
                Text("Sign In", fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun RegisterForm(
    isLoading:  Boolean,
    onRegister: (String, String, String, String, String) -> Unit
) {
    var name     by remember { mutableStateOf("") }
    var email    by remember { mutableStateOf("") }
    var company  by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm  by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Create account", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Set up your HR account", color = MaterialTheme.colorScheme.outline, fontSize = 14.sp)

        OutlinedTextField(
            value = name, onValueChange = { name = it },
            label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(),
            singleLine = true, leadingIcon = { Icon(Icons.Default.Person, null) })

        OutlinedTextField(
            value = email, onValueChange = { email = it },
            label = { Text("Work Email") }, modifier = Modifier.fillMaxWidth(),
            singleLine = true, leadingIcon = { Icon(Icons.Default.Email, null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))

        OutlinedTextField(
            value = company, onValueChange = { company = it },
            label = { Text("Company Name") }, modifier = Modifier.fillMaxWidth(),
            singleLine = true, leadingIcon = { Icon(Icons.Default.Business, null) })

        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text("Password (min 6 chars)") }, modifier = Modifier.fillMaxWidth(),
            singleLine = true, leadingIcon = { Icon(Icons.Default.Lock, null) },
            trailingIcon = {
                IconButton(onClick = { showPass = !showPass }) {
                    Icon(if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                }
            },
            visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))

        OutlinedTextField(
            value = confirm, onValueChange = { confirm = it },
            label = { Text("Confirm Password") }, modifier = Modifier.fillMaxWidth(),
            singleLine = true, leadingIcon = { Icon(Icons.Default.Lock, null) },
            visualTransformation = PasswordVisualTransformation(),
            isError = confirm.isNotEmpty() && confirm != password,
            supportingText = {
                if (confirm.isNotEmpty() && confirm != password)
                    Text("Passwords do not match", color = MaterialTheme.colorScheme.error)
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))

        Button(
            onClick  = { onRegister(name, email, company, password, confirm) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            enabled  = name.isNotBlank() && email.isNotBlank() && company.isNotBlank()
                    && password.length >= 6 && password == confirm && !isLoading,
            colors   = ButtonDefaults.buttonColors(containerColor = BlueMid)
        ) {
            if (isLoading) {
                CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("Creating account...")
            } else {
                Icon(Icons.Default.PersonAdd, null)
                Spacer(Modifier.width(8.dp))
                Text("Create Account", fontSize = 16.sp)
            }
        }
    }
}