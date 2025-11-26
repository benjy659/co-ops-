package com.example.co_op3

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.co_op3.ui.theme.Coop3Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Coop3Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    EditorScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("fun main() {\n    println(\"Hello, Coop Demo!\")\n}") }

    Column(modifier = modifier.padding(12.dp)) {
        // Search Bar
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f),
                label = { Text("Ask how to use the editor or search the web") }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                val q = Uri.encode(query.ifBlank { "Jetpack Compose code editor tutorial" })
                val url = "https://www.google.com/search?q=$q"
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                context.startActivity(intent)
            }) {
                Text("Search")
            }
        }

        Spacer(Modifier.height(12.dp))

        // Editor area with line numbers
        Row(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .width(48.dp)
                    .background(Color(0xFFEEEEEE))
                    .padding(8.dp),
                horizontalAlignment = Alignment.End
            ) {
                val lines = code.split('\n')
                for (i in lines.indices) {
                    Text(text = "${i + 1}", fontSize = 12.sp, color = Color.Gray)
                }
            }

            Spacer(Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Box(modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .padding(8.dp)) {
                    val scroll = rememberScrollState(0)
                    BasicTextField(
                        value = code,
                        onValueChange = { code = it },
                        textStyle = TextStyle(fontSize = 14.sp, color = Color.Black),
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scroll)
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Controls: save/load (stubs)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { /* TODO: implement load from storage */ }) {
                        Text("Load")
                    }
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = { /* TODO: implement save to storage */ }) {
                        Text("Save")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EditorPreview() {
    Coop3Theme {
        EditorScreen()
    }
}
