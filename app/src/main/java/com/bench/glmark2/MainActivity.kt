package com.bench.glmark2

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bench.glmark2.ui.theme.Glmark2Theme
import com.bench.glmark_android_lib.TestingActivity
import java.io.File

class MainActivity : ComponentActivity() {
    private var logContent by mutableStateOf("")

    private val benchmarkLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        val logFile = File(cacheDir, "glmark2.log")
        if (logFile.exists()) {
            logContent = logFile.readText()
        } else {
            logContent = "Log file not found at ${logFile.absolutePath}"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Glmark2Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .statusBarsPadding(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Glmark2 Benchmark",
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )

                        Button(
                            onClick = {
                                val intent = Intent(this@MainActivity, TestingActivity::class.java)
                                benchmarkLauncher.launch(intent)
                            },
                            modifier = Modifier.fillMaxWidth().height(64.dp)
                        ) {
                            Text("RUN BENCHMARK", fontSize = 18.sp)
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        if (logContent.isNotEmpty()) {
                            Text(
                                text = "Benchmark Log:",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.align(Alignment.Start).padding(bottom = 8.dp)
                            )
                            Surface(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                color = Color.Black,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = logContent,
                                    color = Color(0xFF4CAF50), // Terminal green
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .verticalScroll(rememberScrollState())
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
