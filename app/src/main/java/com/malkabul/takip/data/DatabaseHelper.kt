package com.malkabul.takip.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "malkabul_takip.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE movements (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                category TEXT NOT NULL,
                direction TEXT NOT NULL,
                item_type TEXT NOT NULL,
                quantity INTEGER NOT NULL,
                note TEXT,
                timestamp INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE waybills (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                waybill_no TEXT,
                barcode TEXT,
                expected_qty INTEGER NOT NULL,
                scanned_qty INTEGER NOT NULL,
                ocr_text TEXT,
                has_error INTEGER NOT NULL,
                summary TEXT,
                timestamp INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE notes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                content TEXT NOT NULL,
                timestamp INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE calendar_events (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                date_key TEXT NOT NULL,
                title TEXT NOT NULL,
                detail TEXT
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE reminders (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                message TEXT,
                trigger_at INTEGER NOT NULL,
                speak_aloud INTEGER NOT NULL,
                is_active INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS movements")
        db.execSQL("DROP TABLE IF EXISTS waybills")
        db.execSQL("DROP TABLE IF EXISTS notes")
        db.execSQL("DROP TABLE IF EXISTS calendar_events")
        db.execSQL("DROP TABLE IF EXISTS reminders")
        onCreate(db)
    }

    // --- MOVEMENTS (PALET / KASA) ---
    fun insertMovement(m: StockMovement): Long {
        val cv = ContentValues().apply {
            put("category", m.category)
            put("direction", m.direction)
            put("item_type", m.itemType)
            put("quantity", m.quantity)
            put("note", m.note)
            put("timestamp", m.timestamp)
        }
        return writableDatabase.insert("movements", null, cv)
    }

    fun getMovements(category: String): List<StockMovement> {
        val list = mutableListOf<StockMovement>()
        val c = readableDatabase.rawQuery(
            "SELECT id, category, direction, item_type, quantity, note, timestamp FROM movements WHERE category = ? ORDER BY timestamp DESC",
            arrayOf(category)
        )
        c.use {
            while (it.moveToNext()) {
                list.add(
                    StockMovement(
                        id = it.getLong(0),
                        category = it.getString(1),
                        direction = it.getString(2),
                        itemType = it.getString(3),
                        quantity = it.getInt(4),
                        note = it.getString(5) ?: "",
                        timestamp = it.getLong(6)
                    )
                )
            }
        }
        return list
    }

    fun deleteMovement(id: Long) {
        writableDatabase.delete("movements", "id = ?", arrayOf(id.toString()))
    }

    // --- WAYBILLS (IRSALIYE / MAL KABUL) ---
    fun insertWaybill(w: WaybillRecord): Long {
        val cv = ContentValues().apply {
            put("waybill_no", w.waybillNo)
            put("barcode", w.barcode)
            put("expected_qty", w.expectedQty)
            put("scanned_qty", w.scannedQty)
            put("ocr_text", w.ocrText)
            put("has_error", if (w.hasError) 1 else 0)
            put("summary", w.summary)
            put("timestamp", w.timestamp)
        }
        return writableDatabase.insert("waybills", null, cv)
    }

    fun getWaybills(): List<WaybillRecord> {
        val list = mutableListOf<WaybillRecord>()
        val c = readableDatabase.rawQuery(
            "SELECT id, waybill_no, barcode, expected_qty, scanned_qty, ocr_text, has_error, summary, timestamp FROM waybills ORDER BY timestamp DESC",
            null
        )
        c.use {
            while (it.moveToNext()) {
                list.add(
                    WaybillRecord(
                        id = it.getLong(0),
                        waybillNo = it.getString(1) ?: "",
                        barcode = it.getString(2) ?: "",
                        expectedQty = it.getInt(3),
                        scannedQty = it.getInt(4),
                        ocrText = it.getString(5) ?: "",
                        hasError = it.getInt(6) == 1,
                        summary = it.getString(7) ?: "",
                        timestamp = it.getLong(8)
                    )
                )
            }
        }
        return list
    }

    fun deleteWaybill(id: Long) {
        writableDatabase.delete("waybills", "id = ?", arrayOf(id.toString()))
    }

    // --- NOTES ---
    fun insertNote(n: NoteItem): Long {
        val cv = ContentValues().apply {
            put("title", n.title)
            put("content", n.content)
            put("timestamp", n.timestamp)
        }
        return writableDatabase.insert("notes", null, cv)
    }

    fun getNotes(): List<NoteItem> {
        val list = mutableListOf<NoteItem>()
        val c = readableDatabase.rawQuery(
            "SELECT id, title, content, timestamp FROM notes ORDER BY timestamp DESC",
            null
        )
        c.use {
            while (it.moveToNext()) {
                list.add(
                    NoteItem(
                        id = it.getLong(0),
                        title = it.getString(1),
                        content = it.getString(2),
                        timestamp = it.getLong(3)
                    )
                )
            }
        }
        return list
    }

    fun deleteNote(id: Long) {
        writableDatabase.delete("notes", "id = ?", arrayOf(id.toString()))
    }

    // --- CALENDAR EVENTS ---
    fun insertCalendarEvent(e: CalendarEventItem): Long {
        val cv = ContentValues().apply {
            put("date_key", e.dateKey)
            put("title", e.title)
            put("detail", e.detail)
        }
        return writableDatabase.insert("calendar_events", null, cv)
    }

    fun getCalendarEvents(dateKey: String): List<CalendarEventItem> {
        val list = mutableListOf<CalendarEventItem>()
        val c = readableDatabase.rawQuery(
            "SELECT id, date_key, title, detail FROM calendar_events WHERE date_key = ? ORDER BY id DESC",
            arrayOf(dateKey)
        )
        c.use {
            while (it.moveToNext()) {
                list.add(
                    CalendarEventItem(
                        id = it.getLong(0),
                        dateKey = it.getString(1),
                        title = it.getString(2),
                        detail = it.getString(3) ?: ""
                    )
                )
            }
        }
        return list
    }

    fun getAllEventDates(): Set<String> {
        val dates = mutableSetOf<String>()
        val c = readableDatabase.rawQuery("SELECT DISTINCT date_key FROM calendar_events", null)
        c.use {
            while (it.moveToNext()) {
                dates.add(it.getString(0))
            }
        }
        return dates
    }

    fun deleteCalendarEvent(id: Long) {
        writableDatabase.delete("calendar_events", "id = ?", arrayOf(id.toString()))
    }

    // --- REMINDERS ---
    fun insertReminder(r: ReminderItem): Long {
        val cv = ContentValues().apply {
            put("title", r.title)
            put("message", r.message)
            put("trigger_at", r.triggerAtMillis)
            put("speak_aloud", if (r.speakAloud) 1 else 0)
            put("is_active", if (r.isActive) 1 else 0)
        }
        return writableDatabase.insert("reminders", null, cv)
    }

    fun getReminders(): List<ReminderItem> {
        val list = mutableListOf<ReminderItem>()
        val c = readableDatabase.rawQuery(
            "SELECT id, title, message, trigger_at, speak_aloud, is_active FROM reminders ORDER BY trigger_at ASC",
            null
        )
        c.use {
            while (it.moveToNext()) {
                list.add(
                    ReminderItem(
                        id = it.getLong(0),
                        title = it.getString(1),
                        message = it.getString(2) ?: "",
                        triggerAtMillis = it.getLong(3),
                        speakAloud = it.getInt(4) == 1,
                        isActive = it.getInt(5) == 1
                    )
                )
            }
        }
        return list
    }

    fun deleteReminder(id: Long) {
        writableDatabase.delete("reminders", "id = ?", arrayOf(id.toString()))
    }
}
