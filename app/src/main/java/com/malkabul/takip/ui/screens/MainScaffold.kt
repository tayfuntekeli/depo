package com.malkabul.takip.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.malkabul.takip.data.DatabaseHelper

private enum class AppTab(val label: String, val icon: ImageVector) {
    PALET("Palet", Icons.Default.ViewInAr),
    KASA("Kasa", Icons.Default.Inventory2),
    MAL_KABUL("Kabul", Icons.Default.LocalShipping),
    TAKVIM("Takvim", Icons.Default.CalendarMonth),
    NOTLAR("Notlar", Icons.Default.NoteAlt),
    HATIRLATICI("Alarm", Icons.Default.Alarm)
}

@Composable
fun MainScaffold(db: DatabaseHelper) {
    var selectedTab by remember { mutableStateOf(AppTab.PALET) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                AppTab.values().forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, maxLines = 1) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                AppTab.PALET -> InventoryScreen(db = db, category = "PALET", titleLabel = "Palet Takibi")
                AppTab.KASA -> InventoryScreen(db = db, category = "KASA", titleLabel = "Kasa Takibi")
                AppTab.MAL_KABUL -> ReceivingScreen(db = db)
                AppTab.TAKVIM -> CalendarScreen(db = db)
                AppTab.NOTLAR -> NotesScreen(db = db)
                AppTab.HATIRLATICI -> RemindersScreen(db = db)
            }
        }
    }
}
