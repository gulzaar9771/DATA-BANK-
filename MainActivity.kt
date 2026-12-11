package com.databank.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                var value by remember { mutableStateOf("") }
                Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("DataBank", style = MaterialTheme.typography.headlineMedium)
                    Text("Starter project — local data storage foundation")
                    OutlinedTextField(value, { value = it }, label = { Text("Enter a record") }, modifier = Modifier.fillMaxWidth())
                    Text("Validation: ${if (value.isBlank()) "Enter some text" else "Ready to save"}")
                }
            }
        }
    }
}
