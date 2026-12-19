package com.malkabul.takip.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.malkabul.takip.data.DatabaseHelper
import com.malkabul.takip.data.WaybillRecord
import com.malkabul.takip.ui.theme.ErrRed
import com.malkabul.takip.ui.theme.OkGreen
import com.malkabul.takip.ui.theme.PrimaryTeal
import com.malkabul.takip.util.WaybillMatcher
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReceivingScreen(db: DatabaseHelper) {
    var records by remember { mutableStateOf(db.getWaybills()) }
    var expectedQtyText by remember { mutableStateOf("") }
    var barcode by remember { mutableStateOf("") }
    var waybillNo by remember { mutableStateOf("") }
    var ocrPreview by remember { mutableStateOf("") }
    var lastResult by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    var activeScanMode by remember { mutableStateOf<ScanMode?>(null) }
    val df = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR")) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
    ) {
        item {
            Text(
                "Mal Kabul & İrsaliye Kontrol",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = PrimaryTeal
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = expectedQtyText,
                        onValueChange = { expectedQtyText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Beklenen Adet (Karşılaştırma için)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = waybillNo,
                        onValueChange = { waybillNo = it },
                        label = { Text("İrsaliye No (Otomatik doldurulabilir)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = barcode,
                        onValueChange = { barcode = it },
                        label = { Text("Barkod") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { activeScanMode = ScanMode.BARCODE },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Barkod Okut")
                        }
                        Button(
                            onClick = { activeScanMode = ScanMode.OCR },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.DocumentScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("İrsaliye Tara")
                        }
                    }

                    if (lastResult != null) {
                        val (hasErr, msg) = lastResult!!
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (hasErr) ErrRed.copy(alpha = 0.12f) else OkGreen.copy(alpha = 0.12f)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (hasErr) Icons.Default.Error else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (hasErr) ErrRed else OkGreen
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(msg, color = if (hasErr) ErrRed else OkGreen, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    if (ocrPreview.isNotBlank()) {
                        Text(
                            "Okunan İrsaliye Metni:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            ocrPreview.take(400),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.DarkGray
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val expected = expectedQtyText.toIntOrNull() ?: 0
                            val analysis = WaybillMatcher.analyze(ocrPreview, expected)
                            val no = waybillNo.ifBlank { analysis.waybillNo }
                            val rec = WaybillRecord(
                                waybillNo = no,
                                barcode = barcode,
                                expectedQty = expected,
                                scannedQty = analysis.detectedQty,
                                ocrText = ocrPreview,
                                hasError = analysis.hasError,
                                summary = analysis.summary
                            )
                            db.insertWaybill(rec)
                            records = db.getWaybills()
                            lastResult = Pair(analysis.hasError, analysis.summary)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Kontrol Sonucunu Kaydet")
                    }
                }
            }
        }

        item {
            Text(
                "Kontrol Kayıtları",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (records.isEmpty()) {
            item {
                Text("Henüz mal kabul kaydı yok.", color = Color.Gray)
            }
        } else {
            items(records, key = { it.id }) { r ->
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
                        Icon(
                            if (r.hasError) Icons.Default.Error else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (r.hasError) ErrRed else OkGreen
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "İrsaliye: ${r.waybillNo.ifBlank { "-" }}  |  Barkod: ${r.barcode.ifBlank { "-" }}",
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                r.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (r.hasError) ErrRed else OkGreen
                            )
                            Text(
                                df.format(Date(r.timestamp)),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                        }
                        IconButton(onClick = {
                            db.deleteWaybill(r.id)
                            records = db.getWaybills()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Sil", tint = Color.Gray)
                        }
                    }
                }
            }
        }
    }

    if (activeScanMode != null) {
        val mode = activeScanMode!!
        CameraScannerDialog(
            mode = mode,
            onDismiss = { activeScanMode = null },
            onResult = { value ->
                activeScanMode = null
                if (mode == ScanMode.BARCODE) {
                    barcode = value
                } else {
                    ocrPreview = value
                    val expected = expectedQtyText.toIntOrNull() ?: 0
                    val analysis = WaybillMatcher.analyze(value, expected)
                    if (waybillNo.isBlank() && analysis.waybillNo != "Belirsiz") {
                        waybillNo = analysis.waybillNo
                    }
                    lastResult = Pair(analysis.hasError, analysis.summary)
                }
            }
        )
    }
}
