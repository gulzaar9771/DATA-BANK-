package com.databank.app

import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.room.withTransaction
import com.databank.app.data.DataBankDatabase
import com.databank.app.data.BalanceBackupCsv
import com.databank.app.data.SimBalance
import com.databank.app.data.parseRemainingGb
import com.databank.app.data.totalLatestRecordedGb
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = Room.databaseBuilder(
            applicationContext,
            DataBankDatabase::class.java,
            "databank.db"
        ).build()

        setContent {
            MaterialTheme {
                val scope = rememberCoroutineScope()
                val records by db.simBalanceDao().observeAll()
                    .collectAsState(initial = emptyList())
                var label by remember { mutableStateOf("") }
                var operator by remember { mutableStateOf("Jio") }
                var gb by remember { mutableStateOf("") }
                var message by remember { mutableStateOf("") }
                var editingRecord by remember { mutableStateOf<SimBalance?>(null) }
                var editLabel by remember { mutableStateOf("") }
                var editOperator by remember { mutableStateOf("") }
                var editGb by remember { mutableStateOf("") }
                val total = totalLatestRecordedGb(records)
                val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
                    if (uri != null) scope.launch {
                        runCatching {
                            withContext(Dispatchers.IO) {
                                contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(BalanceBackupCsv.encode(records)) }
                                    ?: error("Could not open the selected backup location.")
                            }
                        }.onSuccess { message = "Backup saved. Keep this CSV file somewhere safe." }
                         .onFailure { message = "Backup failed: ${it.message ?: "unknown error"}" }
                    }
                }
                val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                    if (uri != null) scope.launch {
                        runCatching {
                            val imported = withContext(Dispatchers.IO) {
                                contentResolver.openInputStream(uri)?.use { BalanceBackupCsv.decode(it) }
                                    ?: error("Could not read the selected backup file.")
                            }
                            val added = db.withTransaction {
                                val additions = com.databank.app.data.recordsToRestore(
                                    db.simBalanceDao().getAllOnce(), imported
                                )
                                if (additions.isNotEmpty()) db.simBalanceDao().insertAll(additions)
                                additions.size
                            }
                            added to (imported.size - added)
                        }.onSuccess { (added, duplicates) ->
                            message = "Restore complete: $added new records added; $duplicates exact duplicates skipped."
                        }
                         .onFailure { message = "Restore failed: ${it.message ?: "invalid backup file"}" }
                    }
                }

                editingRecord?.let { record ->
                    AlertDialog(
                        onDismissRequest = { editingRecord = null },
                        title = { Text("Edit SIM record") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = editLabel,
                                    onValueChange = { editLabel = it },
                                    label = { Text("SIM label") },
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = editOperator,
                                    onValueChange = { editOperator = it },
                                    label = { Text("Operator") },
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = editGb,
                                    onValueChange = { editGb = it },
                                    label = { Text("Remaining data in GB") },
                                    singleLine = true
                                )
                                Text("Original record date and time will be preserved.", style = MaterialTheme.typography.bodySmall)
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                val amount = parseRemainingGb(editGb)
                                if (editLabel.isBlank() || editOperator.isBlank() || amount == null) {
                                    message = "Enter a SIM label, operator and valid non-negative GB amount."
                                } else {
                                    scope.launch {
                                        db.simBalanceDao().update(
                                            record.copy(
                                                simLabel = editLabel.trim(),
                                                operator = editOperator.trim(),
                                                remainingGb = amount
                                            )
                                        )
                                        editingRecord = null
                                        message = "Record updated. Original date and time were kept."
                                    }
                                }
                            }) { Text("Save changes") }
                        },
                        dismissButton = {
                            TextButton(onClick = { editingRecord = null }) { Text("Cancel") }
                        }
                    )
                }

                Column(
                    Modifier.fillMaxSize().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("DataBank", style = MaterialTheme.typography.headlineMedium)
                    Text("SIM data tracker · Version 0.2.0")
                    Card(Modifier.fillMaxWidth()) {
                        Column(
                            Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Share internet nearby", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "DataBank can open Android wireless settings so you can turn on your phone's built-in hotspot yourself. This shares your current mobile connection; it does not save unused GB or transfer a carrier balance.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Button(
                                onClick = {
                                    startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS))
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Open Wi-Fi / Hotspot settings")
                            }
                            Text(
                                "Use your phone's Hotspot / Tethering control and check your carrier plan. Turn it off when finished.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    Text("Latest recorded balance total: %.2f GB".format(total),
                        style = MaterialTheme.typography.titleLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { exportLauncher.launch("DataBank-backup.csv") }, modifier = Modifier.weight(1f)) { Text("Export backup") }
                        OutlinedButton(onClick = { importLauncher.launch(arrayOf("text/*", "application/vnd.ms-excel")) }, modifier = Modifier.weight(1f)) { Text("Restore backup") }
                    }
                    Text("Backup stays in a file location you choose. Restore keeps existing history and skips exact duplicate snapshots.")
                    Text("Add a SIM balance (manual entry)")
                    OutlinedTextField(label, { label = it }, label = { Text("SIM label / number nickname") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Jio", "Airtel", "Vi", "BSNL", "Other").forEach {
                            FilterChip(selected = operator == it, onClick = { operator = it }, label = { Text(it) })
                        }
                    }
                    OutlinedTextField(gb, { gb = it }, label = { Text("Remaining data in GB") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        val amount = parseRemainingGb(gb)
                        if (label.isBlank() || amount == null) {
                            message = "Enter a SIM label and a valid non-negative GB amount."
                        } else {
                            scope.launch {
                                db.simBalanceDao().insert(SimBalance(
                                    simLabel = label.trim(),
                                    operator = operator,
                                    remainingGb = amount
                                ))
                                label = ""; gb = ""; message = "Balance record saved on this phone."
                            }
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Save balance record") }
                    if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.secondary)
                    Text("Balance history · ${records.size} records", style = MaterialTheme.typography.titleMedium)
                    Text("All saved snapshots are shown below, newest first.", style = MaterialTheme.typography.bodySmall)
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(records, key = { it.id }) { record ->
                            Card(Modifier.fillMaxWidth()) {
                                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(Modifier.weight(1f)) {
                                        Text(record.simLabel, style = MaterialTheme.typography.titleMedium)
                                        Text(record.operator)
                                        Text("%.2f GB · saved snapshot".format(record.remainingGb))
                                        Text(java.text.DateFormat.getDateTimeInstance().format(java.util.Date(record.recordedAt)), style = MaterialTheme.typography.bodySmall)
                                    }
                                    Column {
                                        TextButton(onClick = {
                                            editingRecord = record
                                            editLabel = record.simLabel
                                            editOperator = record.operator
                                            editGb = record.remainingGb.toString()
                                        }) { Text("Edit") }
                                        TextButton(onClick = { scope.launch { db.simBalanceDao().deleteById(record.id) } }) {
                                            Text("Delete")
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Text(
                        "Important: these are user-entered records, not live operator balances or transferable internet data.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
