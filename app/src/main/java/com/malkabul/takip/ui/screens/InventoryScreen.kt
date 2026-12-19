package com.malkabul.takip.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.malkabul.takip.data.DatabaseHelper
import com.malkabul.takip.data.ExcelCompareRow
import com.malkabul.takip.data.ExcelParser
import com.malkabul.takip.data.StockMovement
import com.malkabul.takip.ui.theme.ErrRed
import com.malkabul.takip.ui.theme.OkGreen
import com.malkabul.takip.ui.theme.PrimaryTeal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun InventoryScreen(
    db: DatabaseHelper,
    category: String,      // "PALET" or "KASA"
    titleLabel: String     // "Palet Takibi" or "Kasa Takibi"
) {
    val context = LocalContext.current
    var movements by remember(category) { mutableStateOf(db.getMovements(category)) }
    var showAddDialog by remember { mutableStateOf(false) }

    // Excel karşılaştırma state
    var incomingMap by remember(category) { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var outgoingMap by remember(category) { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var incomingFileName by remember(category) { mutableStateOf("") }
    var outgoingFileName by remember(category) { mutableStateOf("") }
    var excelError by remember(category) { mutableStateOf("") }

    val compareRows: List<ExcelCompareRow> = remember(incomingMap, outgoingMap) {
        if (incomingMap.isEmpty() && outgoingMap.isEmpty()) emptyList()
        else ExcelParser.compare(incomingMap, outgoingMap)
    }

    val incomingPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                incomingMap = ExcelParser.parseQuantities(context, uri)
                incomingFileName = ExcelParser.getFileName(context, uri)
                excelError = ""
            } catch (e: Exception) {
                excelError = "Giren dosya okunamadı: ${e.message}"
            }
        }
    }

    val outgoingPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                outgoingMap = ExcelParser.parseQuantities(context, uri)
                outgoingFileName = ExcelParser.getFileName(context, uri)
                excelError = ""
            } catch (e: Exception) {
                excelError = "Çıkan dosya okunamadı: ${e.message}"
            }
        }
    }

    val totalIn = movements.filter { it.direction == "GIRIS" }.sumOf { it.quantity }
    val totalOut = movements.filter { it.direction == "CIKIS" }.sumOf { it.quantity }
    val net = totalIn - totalOut

    val df = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR")) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Kayıt Ekle") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp)
        ) {
            item {
                Text(
                    titleLabel,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryTeal
                )
            }

            // Özet kartları
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryCard("Giren", totalIn.toString(), OkGreen, Modifier.weight(1f))
                    SummaryCard("Çıkan", totalOut.toString(), ErrRed, Modifier.weight(1f))
                    SummaryCard("Net", net.toString(), PrimaryTeal, Modifier.weight(1f))
                }
            }

            // Excel karşılaştırma kartı
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Excel Karşılaştırma (.xlsx / .csv)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Giren ve çıkan Excel dosyalarını yükleyin; uygulama tür bazlı net sayıyı hesaplasın.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { incomingPicker.launch(arrayOf("*/*")) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Giren Yükle", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { outgoingPicker.launch(arrayOf("*/*")) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Çıkan Yükle", maxLines = 1)
                            }
                        }
                        if (incomingFileName.isNotBlank() || outgoingFileName.isNotBlank()) {
                            Text(
                                "Giren: ${incomingFileName.ifBlank { "-" }}  |  Çıkan: ${outgoingFileName.ifBlank { "-" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = PrimaryTeal
                            )
                        }
                        if (excelError.isNotBlank()) {
                            Text(excelError, color = ErrRed, style = MaterialTheme.typography.bodySmall)
                        }
                        if (compareRows.isNotEmpty()) {
                            Divider()
                            Row(Modifier.fillMaxWidth()) {
                                Text("Tür", fontWeight = FontWeight.Bold, modifier = Modifier.weight(2f))
                                Text("Giren", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text("Çıkan", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text("Net", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            }
                            compareRows.forEach { row ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp)
                                ) {
                                    Text(row.key, modifier = Modifier.weight(2f))
                                    Text(row.incoming.toString(), color = OkGreen, modifier = Modifier.weight(1f))
                                    Text(row.outgoing.toString(), color = ErrRed, modifier = Modifier.weight(1f))
                                    Text(
                                        row.net.toString(),
                                        fontWeight = FontWeight.Bold,
                                        color = if (row.net >= 0) PrimaryTeal else ErrRed,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            val excIn = compareRows.sumOf { it.incoming }
                            val excOut = compareRows.sumOf { it.outgoing }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Excel Net Toplam: ${excIn - excOut} (Giren: $excIn, Çıkan: $excOut)",
                                fontWeight = FontWeight.Bold,
                                color = PrimaryTeal
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    "Hareket Geçmişi",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (movements.isEmpty()) {
                item {
                    Text(
                        "Henüz kayıt yok. Sağ alttaki '+ Kayıt Ekle' ile giriş/çıkış ekleyebilirsin.",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                items(movements, key = { it.id }) { m ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (m.direction == "GIRIS") OkGreen.copy(alpha = 0.14f)
                                        else ErrRed.copy(alpha = 0.14f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    if (m.direction == "GIRIS") "+${m.quantity}" else "-${m.quantity}",
                                    color = if (m.direction == "GIRIS") OkGreen else ErrRed,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(m.itemType, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${if (m.direction == "GIRIS") "Giriş" else "Çıkış"} • ${df.format(Date(m.timestamp))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                                if (m.note.isNotBlank()) {
                                    Text(m.note, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            IconButton(onClick = {
                                db.deleteMovement(m.id)
                                movements = db.getMovements(category)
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
        AddMovementDialog(
            defaultType = if (category == "PALET") "Euro Palet" else "Plastik Kasa",
            onDismiss = { showAddDialog = false },
            onSave = { direction, type, qty, note ->
                db.insertMovement(
                    StockMovement(
                        category = category,
                        direction = direction,
                        itemType = type,
                        quantity = qty,
                        note = note
                    )
                )
                movements = db.getMovements(category)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun SummaryCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
private fun AddMovementDialog(
    defaultType: String,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, String) -> Unit
) {
    var direction by remember { mutableStateOf("GIRIS") }
    var itemType by remember { mutableStateOf(defaultType) }
    var qtyText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni Kayıt Ekle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = direction == "GIRIS",
                        onClick = { direction = "GIRIS" },
                        label = { Text("Giriş") }
                    )
                    FilterChip(
                        selected = direction == "CIKIS",
                        onClick = { direction = "CIKIS" },
                        label = { Text("Çıkış") }
                    )
                }
                OutlinedTextField(
                    value = itemType,
                    onValueChange = { itemType = it },
                    label = { Text("Tür (Örn: Euro Palet)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Adet") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Not (İsteğe bağlı)") }
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val qty = qtyText.toIntOrNull() ?: 0
                if (qty > 0 && itemType.isNotBlank()) {
                    onSave(direction, itemType.trim(), qty, note.trim())
                }
            }) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal") }
        }
    )
}
