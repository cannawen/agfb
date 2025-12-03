package com.example.agfb

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.agfb.services.VomeAccessibilityService
import com.example.agfb.ui.theme.AgfbTheme

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AgfbTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    VomeAutomationRequestScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun VomeAutomationRequestScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val isServiceEnabled = isAccessibilityServiceEnabled(context, VomeAccessibilityService::class.java)
    var vomeAppLaunched by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isServiceEnabled) {
            LaunchedEffect(Unit) {
                if (!vomeAppLaunched) {
                    val intent = context.packageManager.getLaunchIntentForPackage("com.vome.vomevolunteer")
                    if (intent != null) {
                        context.startActivity(intent)
                        vomeAppLaunched = true
                        (context as? Activity)?.finish()
                    }
                }
            }
            Text(
                text = "Vome Automation Ready. Opening Vome...",
                modifier = Modifier.padding(16.dp)
            )
        } else {
            Text(
                text = "To automate clicks in Vome, please enable the Accessibility Service.",
                modifier = Modifier.padding(16.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {
                openAccessibilitySettings(context)
            }) {
                Text("Open Accessibility Settings")
            }
        }
    }
}

private fun isAccessibilityServiceEnabled(context: Context, service: Class<*>): Boolean {
    val serviceId = "${context.packageName}/${service.name}"
    val enabledServices = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    )
    return enabledServices?.contains(serviceId) == true
}

private fun openAccessibilitySettings(context: Context) {
    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    context.startActivity(intent)
}