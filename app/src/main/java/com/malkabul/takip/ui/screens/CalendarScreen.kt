package com.malkabul.takip.ui.screens

import android.widget.CalendarView
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.malkabul.takip.data.CalendarEventItem
import com.malkabul.takip.data.DatabaseHelper
import com.malkabul.takip.ui.theme.PrimaryTeal
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun CalendarScreen(db: DatabaseHelper) {
    val sdf = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    var selectedDate by remember { mutableStateOf(sdf.format(Calendar.getInstance().time)) }
    var events by remember(selectedDate) { mutableStateOf(db.getCalendarEvents(selectedDate)) }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = PrimaryTeal,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Etkinlik Ekle")
            }
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Spacer(Modifier.height(4.dp))
            Text(
                "Takvim & Sevkiyat Planı",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = PrimaryTeal
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxWidth(),
                    factory = { ctx ->
                        CalendarView(ctx).apply {
                            setOnDateChangeListener { _, year, month, dayOfMonth ->
                                val cal = Calendar.getInstance()
                                cal.set(year, month, dayOfMonth)
                                selectedDate = sdf.format(cal.time)
                            }
                        }
                    }
                )
            }

            Text(
                "Seçili Gün: $selectedDate",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (events.isEmpty()) {
                    item {
                        Text("Bu günde planlı kayıt yok.", color = Color.Gray)
                    }
                } else {
                    items(events, key = { it.id }) { ev ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(ev.title, fontWeight = FontWeight.SemiBold)
                                    if (ev.detail.isNotBlank()) {
                                        Text(ev.detail, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    }
                                }
                                IconButton(onClick = {
                                    db.deleteCalendarEvent(ev.id)
                                    events = db.getCalendarEvents(selectedDate)
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Sil", tint = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var detail by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("$selectedDate İçin Plan Ekle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Başlık (Örn: 30 Palet Sevkiyat)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = detail,
                        onValueChange = { detail = it },
                        label = { Text("Açıklama") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        db.insertCalendarEvent(
                            CalendarEventItem(
                                dateKey = selectedDate,
                                title = title.trim(),
                                detail = detail.trim()
                            )
                        )
                        events = db.getCalendarEvents(selectedDate)
                        showAddDialog = false
                    }
                }) { Text("Kaydet") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("İptal") }
            }
        )
    }
}
