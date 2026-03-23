package com.example.airesumescreener.screens


import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// Corporate blue palette
val BlueDark   = Color(0xFF0D2B4E)
val BlueMid    = Color(0xFF1565C0)
val BlueLight  = Color(0xFF1E88E5)
val BlueAccent = Color(0xFF42A5F5)
val GreyLight  = Color(0xFFECEFF1)

@Composable
fun SplashScreen(onFinished: () -> Unit) {

    val scale    = remember { Animatable(0.6f) }
    val alpha    = remember { Animatable(0f) }
    val tagAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Logo bounces in
        scale.animateTo(
            targetValue  = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness    = Spring.StiffnessLow
            )
        )
        // Title fades in
        alpha.animateTo(1f, tween(600))
        // Tagline fades in
        tagAlpha.animateTo(1f, tween(800))
        // Hold then navigate
        delay(1800)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BlueDark, BlueMid, BlueLight)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // App icon
            Surface(
                modifier  = Modifier.size(110.dp).scale(scale.value),
                shape     = MaterialTheme.shapes.extraLarge,
                color     = Color.White.copy(alpha = 0.15f),
                tonalElevation = 0.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        modifier    = Modifier.size(64.dp),
                        tint        = Color.White
                    )
                }
            }

            // App name
            Column(
                modifier = Modifier.alpha(alpha.value),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text       = "Resume Screener",
                    fontSize   = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color      = Color.White,
                    textAlign  = TextAlign.Center,
                )
                Text(
                    text     = "AI",
                    fontSize = 14.sp,
                    color    = BlueAccent,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 6.sp
                )
            }

            // Tagline
            Text(
                text      = "Smart candidate ranking powered by BERT",
                fontSize  = 13.sp,
                color     = Color.White.copy(alpha = 0.75f),
                modifier  = Modifier.alpha(tagAlpha.value),
                textAlign = TextAlign.Center,
            )
        }

        // Loading indicator at bottom
        CircularProgressIndicator(
            modifier    = Modifier.align(Alignment.BottomCenter).padding(bottom = 48.dp).alpha(tagAlpha.value),
            color       = Color.White.copy(alpha = 0.7f),
            strokeWidth = 2.dp,
            modifier2   = Modifier.size(28.dp)
        )
    }
}

// Extension to allow two modifiers — workaround for compose modifier2
@Composable
private fun CircularProgressIndicator(
    modifier: Modifier,
    color: Color,
    strokeWidth: androidx.compose.ui.unit.Dp,
    modifier2: Modifier
) {
    CircularProgressIndicator(
        modifier    = modifier.then(modifier2),
        color       = color,
        strokeWidth = strokeWidth,
    )
}
