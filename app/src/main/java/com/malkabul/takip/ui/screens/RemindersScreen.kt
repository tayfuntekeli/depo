package com.malkabul.takip.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAlarm
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.malkabul.takip.data.DatabaseHelper
import com.malkabul.takip.data.ReminderItem
import com.malkabul.takip.notifications.ReminderScheduler
import com.malkabul.takip.ui.theme.PrimaryTeal
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun RemindersScreen(db: DatabaseHelper) {
    val context = LocalContext.current
    var reminders by remember { mutableStateOf(db.getReminders()) }
    var showAddDialog by remember { mutableStateOf(false) }
    val df = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR")) }

    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale("tr", "TR")
            }
        }
        instance
    }

    DisposableEffect(Unit) {
        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.AddAlarm, contentDescription = null) },
                text = { Text("Hatırlatıcı") },
                containerColor = PrimaryTeal,
                contentColor = Color.White
            )
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp)
        ) {
            item {
                Text(
                    "Sesli Hatırlatıcılar",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryTeal
                )
            }

            if (reminders.isEmpty()) {
                item {
                    Text(
                        "Henüz hatırlatıcı yok. Eklediğin hatırlatıcılar zamanı gelince Türkçe sesli okunur.",
                        color = Color.Gray
                    )
                }
            } else {
                items(reminders, key = { it.id }) { r ->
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
                                Text(r.title, fontWeight = FontWeight.Bold)
                                if (r.message.isNotBlank()) {
                                    Text(r.message, style = MaterialTheme.typography.bodySmall)
                                }
                                Text(
                                    "${df.format(Date(r.triggerAtMillis))} • ${if (r.speakAloud) "Sesli Açık" else "Sessiz"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrimaryTeal
                                )
                            }
                            IconButton(onClick = {
                                val text = if (r.message.isNotBlank()) "${r.title}. ${r.message}" else r.title
                                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "test_tts")
                            }) {
                                Icon(Icons.Default.VolumeUp, contentDescription = "Sesli Test", tint = PrimaryTeal)
                            }
                            IconButton(onClick = {
                                ReminderScheduler.cancel(context, r.id)
                                db.deleteReminder(r.id)
                                reminders = db.getReminders()
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Sil", tint = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }
        var speakAloud by remember { mutableStateOf(true) }
        val cal = remember {
            Calendar.getInstance().apply { add(Calendar.MINUTE, 10) }
        }
        var selectedTimeMillis by remember { mutableStateOf(cal.timeInMillis) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Yeni Sesli Hatırlatıcı") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Başlık (Örn: Tır gelecek)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Sesli okunacak mesaj") }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    cal.set(Calendar.YEAR, y)
                                    cal.set(Calendar.MONTH, m)
                                    cal.set(Calendar.DAY_OF_MONTH, d)
                                    selectedTimeMillis = cal.timeInMillis
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }) { Text("Tarih Seç") }
                        OutlinedButton(onClick = {
                            TimePickerDialog(
                                context,
                                { _, h, min ->
                                    cal.set(Calendar.HOUR_OF_DAY, h)
                                    cal.set(Calendar.MINUTE, min)
                                    cal.set(Calendar.SECOND, 0)
                                    selectedTimeMillis = cal.timeInMillis
                                },
                                cal.get(Calendar.HOUR_OF_DAY),
                                cal.get(Calendar.MINUTE),
                                true
                            ).show()
                        }) { Text("Saat Seç") }
                    }
                    Text(
                        "Seçilen Zaman: ${df.format(Date(selectedTimeMillis))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = PrimaryTeal
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = speakAloud, onCheckedChange = { speakAloud = it })
                        Text("Türkçe sesli bildirim oku")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        val item = ReminderItem(
                            title = title.trim(),
                            message = message.trim(),
                            triggerAtMillis = selectedTimeMillis,
                            speakAloud = speakAloud
                        )
                        val id = db.insertReminder(item)
                        ReminderScheduler.schedule(context, item.copy(id = id))
                        reminders = db.getReminders()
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
