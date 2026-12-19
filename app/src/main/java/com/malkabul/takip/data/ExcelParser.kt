package com.malkabul.takip.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.BufferedReader
import java.io.ByteArrayInputStream
import java.io.InputStreamReader
import java.util.zip.ZipInputStream

/**
 * Harici Apache POI kütüphanesine ihtiyaç duymadan Android'in kendi Zip + XML
 * okuyucusu ile standart .xlsx ve .csv dosyalarını okur ve karşılaştırır.
 */
object ExcelParser {

    fun getFileName(context: Context, uri: Uri): String {
        var name = "dosya"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) name = cursor.getString(idx) ?: "dosya"
            }
        }
        return name
    }

    fun parseQuantities(context: Context, uri: Uri): Map<String, Int> {
        val fileName = getFileName(context, uri).lowercase()
        val rows = if (fileName.endsWith(".xlsx")) {
            readXlsxRows(context, uri)
        } else {
            readCsvRows(context, uri)
        }
        return aggregateRows(rows)
    }

    fun compare(incoming: Map<String, Int>, outgoing: Map<String, Int>): List<ExcelCompareRow> {
        val keys = (incoming.keys + outgoing.keys).distinct().sorted()
        return keys.map { k ->
            val inc = incoming[k] ?: 0
            val out = outgoing[k] ?: 0
            ExcelCompareRow(key = k, incoming = inc, outgoing = out, net = inc - out)
        }
    }

    private fun aggregateRows(rows: List<List<String>>): Map<String, Int> {
        val result = linkedMapOf<String, Int>()
        for (row in rows) {
            if (row.isEmpty()) continue
            val clean = row.map { it.trim() }.filter { it.isNotEmpty() }
            if (clean.isEmpty()) continue

            // Başlık satırını atla
            val firstLower = clean[0].lowercase()
            if (firstLower.contains("ürün") || firstLower.contains("urun") ||
                firstLower.contains("tür") || firstLower.contains("tur") ||
                firstLower.contains("kod") || firstLower.contains("adet") ||
                firstLower.contains("palet") && clean.getOrNull(1)?.lowercase()?.contains("adet") == true
            ) {
                if (clean.getOrNull(1)?.toIntOrNull() == null) continue
            }

            // İki sütunlu yapı: [Ad/Tür, Adet]
            val qtyFromSecond = clean.getOrNull(1)?.replace(",", ".")?.toDoubleOrNull()?.toInt()
            if (qtyFromSecond != null) {
                val label = clean[0].ifBlank { "Genel" }
                result[label] = (result[label] ?: 0) + qtyFromSecond
                continue
            }

            // Tek sütunlu yapı: sadece sayı varsa "Genel" altında topla
            val onlyQty = clean[0].replace(",", ".").toDoubleOrNull()?.toInt()
            if (onlyQty != null) {
                result["Genel"] = (result["Genel"] ?: 0) + onlyQty
            } else {
                // Satır içindeki ilk sayısal değeri bul
                val num = clean.drop(1).firstNotNullOfOrNull { it.replace(",", ".").toDoubleOrNull()?.toInt() }
                if (num != null) {
                    val label = clean[0]
                    result[label] = (result[label] ?: 0) + num
                }
            }
        }
        return result
    }

    private fun readCsvRows(context: Context, uri: Uri): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        context.contentResolver.openInputStream(uri)?.use { input ->
            BufferedReader(InputStreamReader(input, Charsets.UTF_8)).useLines { lines ->
                lines.forEach { line ->
                    val stripped = line.trim().removePrefix("\uFEFF")
                    if (stripped.isNotEmpty()) {
                        val delimiter = if (stripped.contains(";")) ";" else ","
                        rows.add(stripped.split(delimiter))
                    }
                }
            }
        }
        return rows
    }

    private fun readXlsxRows(context: Context, uri: Uri): List<List<String>> {
        val entries = mutableMapOf<String, ByteArray>()
        context.contentResolver.openInputStream(uri)?.use { input ->
            ZipInputStream(input).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (entry.name == "xl/sharedStrings.xml" || entry.name == "xl/worksheets/sheet1.xml") {
                        entries[entry.name] = zip.readBytes()
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }
        }

        val sharedStrings = entries["xl/sharedStrings.xml"]?.let { parseSharedStrings(it) } ?: emptyList()
        val sheetBytes = entries["xl/worksheets/sheet1.xml"] ?: return emptyList()
        return parseSheet1(sheetBytes, sharedStrings)
    }

    private fun parseSharedStrings(bytes: ByteArray): List<String> {
        val list = mutableListOf<String>()
        val parser = XmlPullParserFactory.newInstance().newPullParser()
        parser.setInput(ByteArrayInputStream(bytes), "UTF-8")
        var inSi = false
        var inT = false
        val sb = StringBuilder()

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    if (parser.name == "si") {
                        inSi = true
                        sb.clear()
                    } else if (inSi && parser.name == "t") {
                        inT = true
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inT) sb.append(parser.text ?: "")
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name == "t") inT = false
                    if (parser.name == "si") {
                        inSi = false
                        list.add(sb.toString())
                    }
                }
            }
            event = parser.next()
        }
        return list
    }

    private fun parseSheet1(bytes: ByteArray, sharedStrings: List<String>): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val parser = XmlPullParserFactory.newInstance().newPullParser()
        parser.setInput(ByteArrayInputStream(bytes), "UTF-8")

        var currentRow = mutableListOf<String>()
        var cellType = ""
        var inV = false
        var inInlineT = false
        val valueBuilder = StringBuilder()

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    when (parser.name) {
                        "row" -> currentRow = mutableListOf()
                        "c" -> {
                            cellType = parser.getAttributeValue(null, "t") ?: ""
                            valueBuilder.clear()
                        }
                        "v" -> inV = true
                        "t" -> if (cellType == "inlineStr") inInlineT = true
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inV || inInlineT) valueBuilder.append(parser.text ?: "")
                }
                XmlPullParser.END_TAG -> {
                    when (parser.name) {
                        "v" -> inV = false
                        "t" -> inInlineT = false
                        "c" -> {
                            val raw = valueBuilder.toString().trim()
                            val resolved = if (cellType == "s") {
                                raw.toIntOrNull()?.let { sharedStrings.getOrNull(it) } ?: raw
                            } else raw
                            currentRow.add(resolved)
                        }
                        "row" -> if (currentRow.any { it.isNotBlank() }) rows.add(currentRow)
                    }
                }
            }
            event = parser.next()
        }
        return rows
    }
}
