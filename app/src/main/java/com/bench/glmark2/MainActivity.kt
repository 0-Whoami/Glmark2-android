package com.bench.glmark2

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.bench.glmark_android_lib.Glmark2View
import com.bench.glmark2.ui.theme.Glmark2Theme
import java.io.File

enum class AppState {
    STARTUP, RUNNING, RESULT
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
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
    var isCustomMode by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    
    // Config
    var resW by remember { mutableStateOf(-1) }
    var resH by remember { mutableStateOf(-1) }
    var rotation by remember { mutableStateOf("Auto") } // Auto, Landscape, Portrait
    var showFps by remember { mutableStateOf(true) }
    var extraArgs by remember { mutableStateOf("") }
    
    var finalScore by remember { mutableStateOf(0) }
    var logOutput by remember { mutableStateOf("") }

    // Immersive handler
    LaunchedEffect(appState) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        if (appState == AppState.RUNNING) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            
            // Set orientation
            context.requestedOrientation = when(rotation) {
                "Landscape" -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                "Portrait" -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                else -> {
                    if (resW >= resH && resW != -1) ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                    else if (resW < resH && resW != -1) ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    else ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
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
                radius = 1500f
            )
        )
    ) {
        when (appState) {
            AppState.STARTUP -> {
                StartupScreen(
                    isCustom = isCustomMode,
                    onToggleMode = { isCustomMode = it },
                    onOpenSettings = { showSettings = true },
                    onRun = { appState = AppState.RUNNING }
                )
            }
            AppState.RUNNING -> {
                BenchmarkRunner(
                    isCustom = isCustomMode,
                    targetW = resW,
                    targetH = resH,
                    showFps = showFps,
                    extraArgs = extraArgs,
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

        AnimatedVisibility(
            visible = showSettings,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            SettingsOverlay(
                resW = resW, resH = resH,
                onResChange = { w, h -> resW = w; resH = h },
                rotation = rotation,
                onRotationChange = { rotation = it },
                showFps = showFps,
                onFpsChange = { showFps = it },
                extraArgs = extraArgs,
                onArgsChange = { extraArgs = it },
                onDismiss = { showSettings = false }
            )
        }
    }
}

@Composable
fun StartupScreen(
    isCustom: Boolean,
    onToggleMode: (Boolean) -> Unit,
    onOpenSettings: () -> Unit,
    onRun: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Glmark2",
            fontSize = 64.sp,
            color = Color.White,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Light,
            letterSpacing = 8.sp,
            modifier = Modifier.padding(bottom = 100.dp)
        )

        // Custom Sliding Toggle
        Box(
            modifier = Modifier
                .width(180.dp)
                .height(56.dp)
                .background(Color.White.copy(alpha = 0.1f), CircleShape)
                .padding(4.dp)
        ) {
            val offset by animateDpAsState(if (isCustom) 120.dp else 0.dp)
            
            // Selector
            Box(
                modifier = Modifier
                    .offset(x = offset)
                    .width(56.dp)
                    .fillMaxHeight()
                    .background(Color(0xFF00BCD4), CircleShape)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight().clickable { onToggleMode(false) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Default", color = if (!isCustom) Color.Black else Color.White, fontSize = 14.sp)
                }
                Box(
                    modifier = Modifier.width(56.dp).fillMaxHeight().clickable { 
                        onToggleMode(true)
                        onOpenSettings()
                    },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = if (isCustom) Color.Black else Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))

        // RUN Button
        Button(
            onClick = onRun,
            modifier = Modifier.width(220.dp).height(72.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00BCD4)),
            shape = RoundedCornerShape(36.dp)
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text("RUN", color = Color.Black, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BenchmarkRunner(
    isCustom: Boolean,
    targetW: Int,
    targetH: Int,
    showFps: Boolean,
    extraArgs: String,
    onComplete: (Int) -> Unit
) {
    val density = LocalDensity.current
    var actualRes by remember { mutableStateOf(IntSize(0, 0)) }
    
    val args = buildString {
        if (showFps) append("--annotate ")
        if (isCustom) append(extraArgs)
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        val screenW = with(density) { maxWidth.toPx() }.toInt()
        val screenH = with(density) { maxHeight.toPx() }.toInt()
        
        val finalW = if (targetW > 0) targetW else screenW
        val finalH = if (targetH > 0) targetH else screenH

        // Scaling logic for oversized resolutions
        val scale = if (finalW > screenW || finalH > screenH) {
            val scaleW = screenW.toFloat() / finalW
            val scaleH = screenH.toFloat() / finalH
            minOf(scaleW, scaleH)
        } else {
            1.0f
        }

        val displayW = (finalW * scale).toInt()
        val displayH = (finalH * scale).toInt()

        AndroidView(
            factory = { context ->
                Glmark2View(context, args = args, width = finalW, height = finalH) {
                    onComplete(it)
                }
            },
            modifier = Modifier.size(
                with(density) { displayW.toDp() },
                with(density) { displayH.toDp() }
            )
        )
    }
}

@Composable
fun SettingsOverlay(
    resW: Int, resH: Int,
    onResChange: (Int, Int) -> Unit,
    rotation: String,
    onRotationChange: (String) -> Unit,
    showFps: Boolean,
    onFpsChange: (Boolean) -> Unit,
    extraArgs: String,
    onArgsChange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f)).clickable { onDismiss() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(Color(0xFF1A1A1A))
                .padding(32.dp)
                .clickable(enabled = false) {}
        ) {
            Text("Configuration", fontSize = 24.sp, color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))

            Text("Resolution", color = Color.Gray, fontSize = 12.sp)
            Row(modifier = Modifier.padding(vertical = 8.dp)) {
                listOf("Native" to (-1 to -1), "1080p" to (1920 to 1080), "720p" to (1280 to 720)).forEach { (name, dims) ->
                    FilterChip(
                        selected = resW == dims.first,
                        onClick = { onResChange(dims.first, dims.second) },
                        label = { Text(name) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = if(resW > 0) resW.toString() else "",
                    onValueChange = { onResChange(it.toIntOrNull() ?: 0, resH) },
                    label = { Text("W") },
                    modifier = Modifier.width(100.dp)
                )
                Text(" x ", color = Color.White)
                OutlinedTextField(
                    value = if(resH > 0) resH.toString() else "",
                    onValueChange = { onResChange(resW, it.toIntOrNull() ?: 0) },
                    label = { Text("H") },
                    modifier = Modifier.width(100.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Rotation", color = Color.Gray, fontSize = 12.sp)
            Row {
                listOf("Auto", "Landscape", "Portrait").forEach { mode ->
                    FilterChip(
                        selected = rotation == mode,
                        onClick = { onRotationChange(mode) },
                        label = { Text(mode) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = showFps, onCheckedChange = onFpsChange)
                Text("Enable On-Screen Info (--annotate)", color = Color.White)
            }

            OutlinedTextField(
                value = extraArgs,
                onValueChange = onArgsChange,
                label = { Text("Extra glmark2 Arguments") },
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            )

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00BCD4))
            ) {
                Text("Apply & Close", color = Color.Black)
            }
        }
    }
}

@Composable
fun ResultScreen(score: Int, logText: String, onRestart: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("BENCHMARK COMPLETE", color = Color.Gray, letterSpacing = 2.sp)
        Text(score.toString(), fontSize = 64.sp, color = Color(0xFF00BCD4), fontWeight = FontWeight.Black)
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Terminal-style Log View
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.Black, RoundedCornerShape(8.dp))
                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            val scrollState = rememberScrollState()
            Text(
                text = logText,
                color = Color(0xFF4CAF50),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                modifier = Modifier.verticalScroll(scrollState)
            )
        }

        Button(
            onClick = onRestart,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 32.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White)
        ) {
            Text("Back to Dashboard", color = Color.Black)
        }
    }
}
