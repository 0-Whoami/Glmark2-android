package com.bench.glmark2.presentation

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.*
import com.bench.glmark2.presentation.theme.Glmark2Theme
import com.bench.glmark_android_lib.TestingActivity
import java.io.File

class MainActivity : ComponentActivity() {
    private var logContent by mutableStateOf("")

    private val benchmarkLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        val logFile = File(cacheDir, "glmark2.log")
        logContent = if (logFile.exists()) logFile.readText() else "Log not found"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Glmark2Theme {
                Box(
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center
                ) {
                    if (logContent.isEmpty()) {
                        Button(
                            onClick = {
                                val intent = Intent(this@MainActivity, TestingActivity::class.java)
                                benchmarkLauncher.launch(intent)
                            },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
                        ) {
                            Text("RUN GLMARK2", fontSize = 14.sp)
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp)
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Benchmark Log",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF00BCD4)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = logContent,
                                color = Color.Green,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.sp,
                                textAlign = TextAlign.Start,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Black, RoundedCornerShape(4.dp))
                                    .padding(8.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { logContent = "" },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("CLEAR", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
