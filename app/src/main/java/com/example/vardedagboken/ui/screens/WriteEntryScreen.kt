package com.example.vardedagboken.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.vardedagboken.data.ValueItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WriteEntryScreen(
    values: List<ValueItem>,
    todaysValue: ValueItem?,
    onPickValue: (ValueItem) -> Unit,
    onSave: (ValueItem, String) -> Unit
) {
    var text by remember { mutableStateOf("") }
    var selected by remember(todaysValue?.id) { mutableStateOf(todaysValue) }
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Dagens värdering", style = MaterialTheme.typography.titleMedium)

        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
            OutlinedTextField(
                value = selected?.name ?: "Välj en värdering",
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                label = { Text("Värdering") }
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                values.filter { it.isActive }.forEach { value ->
                    DropdownMenuItem(
                        text = { Text(value.name) },
                        onClick = {
                            selected = value
                            onPickValue(value)
                            expanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Vad hände idag, eller vad önskar du hade hänt?") },
            modifier = Modifier.fillMaxWidth().weight(1f)
        )

        Button(
            onClick = {
                selected?.let {
                    onSave(it, text.trim())
                    text = ""
                }
            },
            enabled = selected != null && text.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Spara i dagboken")
        }
    }
}
