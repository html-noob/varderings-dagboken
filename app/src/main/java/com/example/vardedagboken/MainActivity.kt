package com.example.vardedagboken

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.vardedagboken.notifications.AlarmScheduler
import com.example.vardedagboken.notifications.NotificationHelper
import com.example.vardedagboken.ui.Screen
import com.example.vardedagboken.ui.screens.JournalScreen
import com.example.vardedagboken.ui.screens.SettingsScreen
import com.example.vardedagboken.ui.screens.ValueListScreen
import com.example.vardedagboken.ui.screens.WriteEntryScreen
import com.example.vardedagboken.ui.theme.VardedagbokenTheme

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* vi kör vidare oavsett svar */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.createChannel(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        val destination = intent?.getStringExtra("destination")

        setContent {
            VardedagbokenTheme {
                AppRoot(startAtWrite = destination == "write")
            }
        }
    }
}

@Composable
private fun AppRoot(startAtWrite: Boolean) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val viewModel: MainViewModel = viewModel()
    val navController = rememberNavController()

    val values by viewModel.values.collectAsState()
    val entries by viewModel.journalEntries.collectAsState()
    val morningTime by viewModel.settings.morningTime.collectAsState(initial = Pair(8, 0))
    val eveningTime by viewModel.settings.eveningTime.collectAsState(initial = Pair(20, 0))
    val todaysValueId by viewModel.settings.todaysValueId.collectAsState(initial = null)

    // Schemalägger om alarmen varje gång appen öppnas eller tiderna ändras.
    // Detta är billigt och idempotent (skriver bara över samma alarm).
    LaunchedEffect(morningTime, eveningTime) {
        AlarmScheduler.scheduleDaily(context, morningTime.first, morningTime.second, AlarmScheduler.TYPE_MORNING)
        AlarmScheduler.scheduleDaily(context, eveningTime.first, eveningTime.second, AlarmScheduler.TYPE_EVENING)
    }

    val todaysValue = values.find { it.id == todaysValueId }

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            NavigationBar {
                val items = listOf(
                    Triple(Screen.Values, Icons.Default.List, "Värderingar"),
                    Triple(Screen.Write, Icons.Default.Edit, "Skriv"),
                    Triple(Screen.Journal, Icons.Default.DateRange, "Dagbok"),
                    Triple(Screen.Settings, Icons.Default.Settings, "Inställningar")
                )
                items.forEach { (screen, icon, label) ->
                    NavigationBarItem(
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = if (startAtWrite) Screen.Write.route else Screen.Values.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Values.route) {
                ValueListScreen(
                    values = values,
                    onAdd = viewModel::addValue,
                    onUpdate = viewModel::updateValue,
                    onDelete = viewModel::deleteValue
                )
            }
            composable(Screen.Write.route) {
                WriteEntryScreen(
                    values = values,
                    todaysValue = todaysValue,
                    onPickValue = { value -> viewModel.chooseValueForToday(value) },
                    onSave = { value, text -> viewModel.addJournalEntry(value.id, value.name, text) }
                )
            }
            composable(Screen.Journal.route) {
                JournalScreen(
                    entries = entries,
                    onUpdate = viewModel::updateJournalEntry,
                    onDelete = viewModel::deleteJournalEntry
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    morningHour = morningTime.first,
                    morningMinute = morningTime.second,
                    eveningHour = eveningTime.first,
                    eveningMinute = eveningTime.second,
                    onSetMorningTime = viewModel::setMorningTime,
                    onSetEveningTime = viewModel::setEveningTime
                )
            }
        }
    }
}
