package com.example.vardedagboken.ui

sealed class Screen(val route: String, val label: String) {
    object Values : Screen("values", "Värderingar")
    object Write : Screen("write", "Skriv")
    object Journal : Screen("journal", "Dagbok")
    object Settings : Screen("settings", "Inställningar")
}
