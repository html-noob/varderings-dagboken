package com.example.vardedagboken.ui.screens

import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.vardedagboken.notifications.AlarmScheduler

@Composable
fun SettingsScreen(
    morningHour: Int,
    morningMinute: Int,
    eveningHour: Int,
    eveningMinute: Int,
    onSetMorningTime: (Int, Int) -> Unit,
    onSetEveningTime: (Int, Int) -> Unit
) {
    val context = LocalContext.current
    val exactAllowed = AlarmScheduler.canScheduleExact(context)

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Morgonpåminnelse (välj värdering)", style = MaterialTheme.typography.titleMedium)
        OutlinedButton(onClick = {
            TimePickerDialog(
                context,
                { _, h, m -> onSetMorningTime(h, m) },
                morningHour, morningMinute, true
            ).show()
        }) {
            Text(String.format("%02d:%02d", morningHour, morningMinute))
        }

        Text("Kvällspåminnelse (skriv i dagboken)", style = MaterialTheme.typography.titleMedium)
        OutlinedButton(onClick = {
            TimePickerDialog(
                context,
                { _, h, m -> onSetEveningTime(h, m) },
                eveningHour, eveningMinute, true
            ).show()
        }) {
            Text(String.format("%02d:%02d", eveningHour, eveningMinute))
        }

        if (!exactAllowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ElevatedCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("För att notiserna ska komma exakt i tid behöver appen tillstånd att schemalägga exakta alarm.")
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = {
                        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                            data = Uri.parse("package:${context.packageName}")
                        }
                        context.startActivity(intent)
                    }) {
                        Text("Ge tillstånd")
                    }
                }
            }
        }
    }
}
