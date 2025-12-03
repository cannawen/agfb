package com.example.agfb

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.agfb.ui.theme.AgfbTheme
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast

class MainActivity : AppCompatActivity() {
    // Change this to whatever text you want to copy
    private val CLIPBOARD_TEXT = "Your hard-coded text here"

    // The package name for Vome app
    private val VOME_PACKAGE = "com.vome.app"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AgfbTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }

        // Set clipboard
        setClipboard(CLIPBOARD_TEXT)

        // Open Vome app
        openVomeApp()

        // Close this app
        finish()
    }

    private fun setClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("vome_text", text)
        clipboard.setPrimaryClip(clip)

        Toast.makeText(this, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
    }

    private fun openVomeApp() {
        try {
            val intent = packageManager.getLaunchIntentForPackage(VOME_PACKAGE)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Vome app not found", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error opening Vome: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}



@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    AgfbTheme {
        Greeting("Android")
    }
}