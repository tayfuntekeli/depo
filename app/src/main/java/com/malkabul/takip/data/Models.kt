package com.malkabul.takip.data

data class StockMovement(
    val id: Long = 0,
    val category: String,   // "PALET" veya "KASA"
    val direction: String,  // "GIRIS" veya "CIKIS"
    val itemType: String,   // Örn: Euro Palet, Plastik Kasa
    val quantity: Int,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class ExcelCompareRow(
    val key: String,
    val incoming: Int,
    val outgoing: Int,
    val net: Int
)

data class WaybillRecord(
    val id: Long = 0,
    val waybillNo: String,
    val barcode: String,
    val expectedQty: Int,
    val scannedQty: Int,
    val ocrText: String,
    val hasError: Boolean,
    val summary: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class NoteItem(
    val id: Long = 0,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class CalendarEventItem(
    val id: Long = 0,
    val dateKey: String,    // "yyyy-MM-dd"
    val title: String,
    val detail: String = ""
)

data class ReminderItem(
    val id: Long = 0,
    val title: String,
    val message: String,
    val triggerAtMillis: Long,
    val speakAloud: Boolean = true,
    val isActive: Boolean = true
)
