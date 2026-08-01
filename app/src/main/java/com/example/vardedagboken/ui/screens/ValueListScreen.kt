package com.example.vardedagboken.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.vardedagboken.data.ValueItem

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ValueListScreen(
    values: List<ValueItem>,
    onAdd: (String, String) -> Unit,
    onUpdate: (ValueItem) -> Unit,
    onDelete: (ValueItem) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var editingValue by remember { mutableStateOf<ValueItem?>(null) }

    val activeValues = values.filter { it.isActive }
        .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
    val inactiveValues = values.filter { !it.isActive }
        .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingValue = null
                showDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Lägg till värdering")
            }
        }
    ) { padding ->
        if (values.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Inga värderingar än. Tryck på + för att lägga till en.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (activeValues.isNotEmpty()) {
                    item(key = "header_active") {
                        Text(
                            "Mina valda",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(activeValues, key = { it.id }) { value ->
                        ValueCard(
                            modifier = Modifier.animateItem(),
                            value = value,
                            onEdit = {
                                editingValue = value
                                showDialog = true
                            },
                            onDelete = { onDelete(value) },
                            onToggleActive = { onUpdate(value.copy(isActive = false)) }
                        )
                    }
                }

                if (activeValues.isNotEmpty() && inactiveValues.isNotEmpty()) {
                    item(key = "divider") {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    }
                }

                if (inactiveValues.isNotEmpty()) {
                    item(key = "header_inactive") {
                        Text(
                            "Alla värderingar",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    items(inactiveValues, key = { it.id }) { value ->
                        ValueCard(
                            modifier = Modifier.animateItem(),
                            value = value,
                            onEdit = {
                                editingValue = value
                                showDialog = true
                            },
                            onDelete = { onDelete(value) },
                            onToggleActive = { onUpdate(value.copy(isActive = true)) }
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        ValueEditDialog(
            initial = editingValue,
            onDismiss = { showDialog = false },
            onSave = { name, description ->
                val current = editingValue
                if (current != null) {
                    onUpdate(current.copy(name = name, description = description))
                } else {
                    onAdd(name, description)
                }
                showDialog = false
            }
        )
    }
}

@Composable
private fun ValueCard(
    value: ValueItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleActive: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(value.name, style = MaterialTheme.typography.titleMedium)
                if (value.description.isNotBlank()) {
                    Text(value.description, style = MaterialTheme.typography.bodySmall)
                }
            }
            Switch(checked = value.isActive, onCheckedChange = { onToggleActive() })
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Redigera")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Ta bort")
            }
        }
    }
}

@Composable
private fun ValueEditDialog(
    initial: ValueItem?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial != null) "Redigera värdering" else "Ny värdering") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Namn") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Beskrivning (valfritt)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank()) onSave(name.trim(), description.trim()) },
                enabled = name.isNotBlank()
            ) { Text("Spara") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Avbryt") }
        }
    )
}
