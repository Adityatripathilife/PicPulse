package com.example.picpulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.picpulse.ui.MainContainerScreen
import com.example.picpulse.ui.auth.AuthScreen
import com.example.picpulse.ui.auth.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val authViewModel: AuthViewModel = viewModel()
            val firebaseAuth = FirebaseAuth.getInstance()

            var showSplash by remember { mutableStateOf(true) }
            var isLoggedIn by remember { mutableStateOf(firebaseAuth.currentUser != null) }

            // Splash Screen Timer (2 seconds)
            LaunchedEffect(Unit) {
                delay(2000)
                showSplash = false
            }

            if (showSplash) {
                SplashScreen()
            } else if (isLoggedIn) {
                MainContainerScreen(
                    onLogout = {
                        firebaseAuth.signOut()
                        isLoggedIn = false
                    }
                )
            } else {
                AuthScreen(
                    authViewModel = authViewModel,
                    onAuthSuccess = {
                        isLoggedIn = true
                    }
                )
            }
        }
    }
}

// 🟣 Purple Theme Animated Splash Screen
@Composable
fun SplashScreen() {
    val bgTop = Color(0xFF120E24)
    val bgMid = Color(0xFF1A1332)
    val bgBottom = Color(0xFF07060F)
    val accentPurple = Color(0xFF8A2BE2)
    val accentPink = Color(0xFFB24BF3)

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(bgTop, bgMid, bgBottom)
    )

    // Smooth Pulsing Animation
    val infiniteTransition = rememberInfiniteTransition(label = "Pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Glowing Pulsing Logo Icon
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .scale(scale)
                    .background(
                        brush = Brush.sweepGradient(listOf(accentPurple, accentPink, accentPurple)),
                        shape = CircleShape
                    )
                    .padding(4.dp)
                    .background(Color(0xFF1E1A38), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "📸",
                    fontSize = 48.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // App Name
            Text(
                text = "PicPulse",
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Tagline
            Text(
                text = "Capture & Pulse Your Moments ✨",
                fontSize = 14.sp,
                color = Color.LightGray.copy(alpha = 0.8f)
            )
        }
    }
}