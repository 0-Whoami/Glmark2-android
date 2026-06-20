package com.bench.glmark2.presentation

import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.wear.compose.material3.*
import com.bench.glmark_android_lib.Glmark2View
import com.bench.glmark2.presentation.theme.Glmark2Theme
import java.io.File

enum class AppState {
    STARTUP, RUNNING, RESULT
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Glmark2Theme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    val context = LocalContext.current
    var appState by remember { mutableStateOf(AppState.STARTUP) }
    var showSettings by remember { mutableStateOf(false) }
    
    var resW by remember { mutableStateOf(-1) }
    var resH by remember { mutableStateOf(-1) }
    var showFps by remember { mutableStateOf(true) }

    var finalScore by remember { mutableStateOf(0) }
    var logOutput by remember { mutableStateOf("") }

    // Immersive & Orientation
    LaunchedEffect(appState) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        if (appState == AppState.RUNNING) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
            if (resW > resH && resW != -1) {
                context.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            }
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
            context.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    Box(modifier = Modifier
        .fillMaxSize()
        .background(
            Brush.radialGradient(
                colors = listOf(Color(0xFF006064), Color(0xFF000000)),
                radius = 500f
            )
        )
    ) {
        when (appState) {
            AppState.STARTUP -> {
                StartupScreen(
                    onRun = { appState = AppState.RUNNING },
                    onOpenSettings = { showSettings = true }
                )
            }
            AppState.RUNNING -> {
                BenchmarkRunner(
                    targetW = resW,
                    targetH = resH,
                    showFps = showFps,
                    onComplete = { score ->
                        finalScore = score
                        val logFile = File(context.cacheDir, "glmark2.log")
                        logOutput = if (logFile.exists()) logFile.readText() else "Log not found"
                        appState = AppState.RESULT
                    }
                )
            }
            AppState.RESULT -> {
                ResultScreen(
                    score = finalScore, 
                    logText = logOutput,
                    onRestart = { appState = AppState.STARTUP }
                )
            }
        }

        if (showSettings) {
            SettingsOverlay(
                resW = resW, resH = resH,
                onResChange = { w, h -> resW = w; resH = h },
                showFps = showFps,
                onFpsChange = { showFps = it },
                onDismiss = { showSettings = false }
            )
        }
    }
}

@Composable
fun StartupScreen(onRun: () -> Unit, onOpenSettings: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Glmark2",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            letterSpacing = 2.sp
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onRun,
                modifier = Modifier.size(56.dp).background(Color(0xFF00BCD4), CircleShape)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Run", tint = Color.Black)
            }
            Spacer(modifier = Modifier.width(12.dp))
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.size(48.dp).background(Color.White.copy(alpha = 0.1f), CircleShape)
            ) {
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White)
            }
        }
    }
}

@Composable
fun BenchmarkRunner(
    targetW: Int,
    targetH: Int,
    showFps: Boolean,
    onComplete: (Int) -> Unit
) {
    val density = LocalDensity.current
    val args = if (showFps) "--annotate" else ""

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        val screenW = with(density) { maxWidth.toPx() }.toInt()
        val screenH = with(density) { maxHeight.toPx() }.toInt()
        
        val finalW = if (targetW > 0) targetW else screenW
        val finalH = if (targetH > 0) targetH else screenH

        val scale = if (finalW > screenW || finalH > screenH) {
            minOf(screenW.toFloat() / finalW, screenH.toFloat() / finalH)
        } else 1.0f

        AndroidView(
            factory = { context ->
                Glmark2View(context, args = args, width = finalW, height = finalH) {
                    onComplete(it)
                }
            },
            modifier = Modifier.size(
                with(density) { (finalW * scale).toDp() },
                with(density) { (finalH * scale).toDp() }
            )
        )
    }
}

@Composable
fun SettingsOverlay(
    resW: Int, resH: Int,
    onResChange: (Int, Int) -> Unit,
    showFps: Boolean,
    onFpsChange: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black).padding(16.dp).verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Settings", style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(12.dp))
            
            Button(
                onClick = { if (resW == -1) onResChange(240, 240) else onResChange(-1, -1) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (resW == -1) "Native Res" else "240x240", fontSize = 12.sp)
            }
            
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { onFpsChange(!showFps) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (showFps) "HUD: ON" else "HUD: OFF", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            TextButton(onClick = onDismiss) {
                Text("DONE", color = Color(0xFF00BCD4))
            }
        }
    }
}

@Composable
fun ResultScreen(score: Int, logText: String, onRestart: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(12.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("SCORE", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        Text(
            score.toString(),
            style = MaterialTheme.typography.displaySmall,
            color = Color(0xFF00BCD4),
            fontWeight = FontWeight.Black
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = logText,
            color = Color(0xFF4CAF50),
            fontFamily = FontFamily.Monospace,
            fontSize = 8.sp,
            textAlign = TextAlign.Start,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black, RoundedCornerShape(4.dp))
                .padding(8.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))
        
        Button(onClick = onRestart, modifier = Modifier.fillMaxWidth()) {
            Text("Back", fontSize = 12.sp)
        }
    }
}
