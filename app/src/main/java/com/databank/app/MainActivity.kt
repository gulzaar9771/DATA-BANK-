package com.databank.app
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.databank.app.data.DataBankDatabase
import com.databank.app.data.DataRecordRepository
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = Room.databaseBuilder(applicationContext, DataBankDatabase::class.java, "databank.db").build()
        val repository = DataRecordRepository(db.recordDao())
        setContent {
            MaterialTheme {
                val records by repository.observeAll().collectAsState(initial = emptyList())
                var title by remember { mutableStateOf("") }
                var message by remember { mutableStateOf("Records are stored locally on this device.") }
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("DataBank", style = MaterialTheme.typography.headlineMedium)
                        Text("Private local storage")
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Record title or note") }, modifier = Modifier.fillMaxWidth())
                        Button(onClick = {
                            lifecycleScope.launch {
                                val result = repository.add(title)
                                if (result.isSuccess) { title = ""; message = "Saved on this device." }
                                else message = "Please enter some text."
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text("Save record") }
                        Text(message, style = MaterialTheme.typography.bodySmall)
                        Text("Saved records (${records.size})", style = MaterialTheme.typography.titleMedium)
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(records, key = { it.id }) { record ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(record.title, modifier = Modifier.weight(1f))
                                    TextButton(onClick = { lifecycleScope.launch { repository.delete(record.id) } }) { Text("Delete") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
