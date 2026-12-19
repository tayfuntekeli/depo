package com.malkabul.takip.util

data class WaybillAnalysis(
    val waybillNo: String,
    val detectedQty: Int,
    val hasError: Boolean,
    val summary: String
)

object WaybillMatcher {

    fun analyze(ocrText: String, expectedQty: Int): WaybillAnalysis {
        val cleanText = ocrText.replace("\n", " ")

        // İrsaliye numarasını yakalamaya çalış
        val noRegex = Regex("(?:irsaliye|belge|no|seri)[:\\s#-]*([A-Z0-9-]{4,20})", RegexOption.IGNORE_CASE)
        val waybillNo = noRegex.find(cleanText)?.groupValues?.getOrNull(1) ?: "Belirsiz"

        // Adet / Miktar / Toplam / Palet / Kasa yanındaki sayıları ara
        val qtyRegex = Regex(
            "(?:toplam|adet|miktar|palet|kasa|qty|total)[^0-9]{0,12}(\\d{1,5})",
            RegexOption.IGNORE_CASE
        )
        val matches = qtyRegex.findAll(cleanText)
            .mapNotNull { it.groupValues[1].toIntOrNull() }
            .filter { it > 0 }
            .toList()

        val detectedQty = if (matches.isNotEmpty()) {
            matches.last()
        } else {
            // Anahtar kelime bulunamazsa 1..9999 arası tüm sayılardan beklenen değere en yakınını seç
            val allNums = Regex("\\b(\\d{1,4})\\b").findAll(cleanText)
                .mapNotNull { it.groupValues[1].toIntOrNull() }
                .filter { it in 1..9999 }
                .toList()
            if (expectedQty > 0 && allNums.contains(expectedQty)) {
                expectedQty
            } else {
                allNums.firstOrNull() ?: 0
            }
        }

        val hasError = expectedQty > 0 && detectedQty != expectedQty
        val diff = detectedQty - expectedQty
        val summary = when {
            expectedQty <= 0 -> "İrsaliye okundu. Tespit edilen adet: $detectedQty"
            detectedQty == expectedQty -> "DOĞRU: İrsaliye ($detectedQty) ile beklenen ($expectedQty) eşleşti."
            diff < 0 -> "HATA (EKSİK): İrsaliyede $detectedQty okundu, beklenen $expectedQty (${kotlin.math.abs(diff)} eksik)."
            else -> "HATA (FAZLA): İrsaliyede $detectedQty okundu, beklenen $expectedQty ($diff fazla)."
        }

        return WaybillAnalysis(
            waybillNo = waybillNo,
            detectedQty = detectedQty,
            hasError = hasError,
            summary = summary
        )
    }
}
