package com.example.data.local

import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.util.zip.ZipInputStream

data class ParsedSpreadsheetRow(
    val rowIndex: Int,
    val categoryName: String,
    val designation: String,
    val rawSerialNumber: String,
    val uniqueSerialKey: String,
    val status: EquipmentStatus,
    val beneficiary: String
)

/**
 * Lightweight zero-dependency XLSX reader using ZipInputStream + XmlPullParser.
 * Parses Etat QG par désignation.xlsx sheets, mapping:
 * - Section headers into CategoryEntity names
 * - Désignation -> typeOrModel
 * - N° de série -> displaySerialNumber (and PLACEHOLDER_ROW_<row>_<raw> for S/N or //)
 * - Etat -> EquipmentStatus
 * - Bénéficiare -> DepartmentEntity ("Non assigné" when blank)
 */
object XlsxInventoryImporter {

    fun parseXlsx(inputStream: InputStream): List<ParsedSpreadsheetRow> {
        val zipEntries = mutableMapOf<String, ByteArray>()
        ZipInputStream(inputStream).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory &&
                    (entry.name == "xl/sharedStrings.xml" || entry.name.startsWith("xl/worksheets/sheet"))
                ) {
                    zipEntries[entry.name] = zis.readBytes()
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val sharedStrings = zipEntries["xl/sharedStrings.xml"]?.let(::parseSharedStrings).orEmpty()
        val sheetBytes = zipEntries.entries
            .filter { it.key.startsWith("xl/worksheets/sheet") && it.key.endsWith(".xml") }
            .sortedBy { it.key }
            .firstOrNull()?.value
            ?: return emptyList()

        val rows = parseSheetRows(sheetBytes, sharedStrings)
        return mapRowsToEquipment(rows)
    }

    private fun parseSharedStrings(bytes: ByteArray): List<String> {
        val result = mutableListOf<String>()
        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(bytes), "UTF-8")
        var eventType = parser.eventType
        var inSi = false
        var inT = false
        val current = StringBuilder()

        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "si" -> {
                        inSi = true
                        current.clear()
                    }
                    "t" -> if (inSi) inT = true
                }
                XmlPullParser.TEXT -> if (inSi && inT) current.append(parser.text)
                XmlPullParser.END_TAG -> when (parser.name) {
                    "t" -> inT = false
                    "si" -> {
                        inSi = false
                        result.add(current.toString())
                    }
                }
            }
            eventType = parser.next()
        }
        return result
    }

    private fun parseSheetRows(bytes: ByteArray, sharedStrings: List<String>): List<Pair<Int, Map<Int, String>>> {
        val rows = mutableListOf<Pair<Int, Map<Int, String>>>()
        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(bytes), "UTF-8")

        var currentRowNumber = 0
        var currentCells = mutableMapOf<Int, String>()
        var currentColIndex = 0
        var currentCellType: String? = null
        var inValue = false
        var inInlineT = false
        val textBuffer = StringBuilder()

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "row" -> {
                        currentRowNumber = parser.getAttributeValue(null, "r")?.toIntOrNull() ?: (rows.size + 1)
                        currentCells = mutableMapOf()
                    }
                    "c" -> {
                        val ref = parser.getAttributeValue(null, "r").orEmpty()
                        currentColIndex = columnIndexFromRef(ref)
                        currentCellType = parser.getAttributeValue(null, "t")
                    }
                    "v" -> {
                        inValue = true
                        textBuffer.clear()
                    }
                    "t" -> {
                        inInlineT = true
                        textBuffer.clear()
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inValue || inInlineT) textBuffer.append(parser.text)
                }
                XmlPullParser.END_TAG -> when (parser.name) {
                    "v" -> {
                        inValue = false
                        val raw = textBuffer.toString()
                        val resolved = if (currentCellType == "s") {
                            raw.toIntOrNull()?.let { idx -> sharedStrings.getOrNull(idx) } ?: raw
                        } else {
                            raw
                        }
                        if (resolved.isNotBlank()) {
                            currentCells[currentColIndex] = resolved.trim()
                        }
                    }
                    "t" -> {
                        inInlineT = false
                        val resolved = textBuffer.toString().trim()
                        if (resolved.isNotBlank()) {
                            currentCells[currentColIndex] = resolved
                        }
                    }
                    "row" -> {
                        if (currentCells.isNotEmpty()) {
                            rows.add(currentRowNumber to currentCells)
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return rows
    }

    private fun columnIndexFromRef(ref: String): Int {
        var col = 0
        for (ch in ref) {
            if (ch.isLetter()) {
                col = col * 26 + (ch.uppercaseChar() - 'A' + 1)
            } else {
                break
            }
        }
        return (col - 1).coerceAtLeast(0)
    }

    private fun mapRowsToEquipment(rows: List<Pair<Int, Map<Int, String>>>): List<ParsedSpreadsheetRow> {
        val results = mutableListOf<ParsedSpreadsheetRow>()
        var currentCategory = "UNITE CENTRAL"
        var colDesignation = -1
        var colSerial = -1
        var colEtat = -1
        var colBeneficiary = -1

        val knownCategories = SeedData.defaultCategories.map { it.name }

        for ((rowNumber, cells) in rows) {
            val joinedLower = cells.values.joinToString(" ").lowercase()

            // Detect column headers row
            if (joinedLower.contains("désignation") || joinedLower.contains("designation") ||
                joinedLower.contains("série") || joinedLower.contains("serie")
            ) {
                cells.forEach { (colIdx, header) ->
                    val h = header.lowercase()
                    when {
                        h.contains("désignation") || h.contains("designation") -> colDesignation = colIdx
                        h.contains("série") || h.contains("serie") -> colSerial = colIdx
                        h.contains("etat") || h.contains("état") -> colEtat = colIdx
                        h.contains("bénéfic") || h.contains("benefic") -> colBeneficiary = colIdx
                    }
                }
                continue
            }

            // Detect section / category title rows
            if (cells.size <= 2) {
                val candidate = cells.values.firstOrNull()?.trim().orEmpty()
                val matchedKnown = knownCategories.firstOrNull {
                    it.equals(candidate, ignoreCase = true)
                }
                if (matchedKnown != null) {
                    currentCategory = matchedKnown
                    continue
                }
                if (candidate.isNotBlank() && colSerial >= 0 && cells[colSerial].isNullOrBlank()) {
                    // Skip total/summary rows, accept section headers
                    if (!candidate.lowercase().startsWith("total") && !candidate.all { it.isDigit() }) {
                        currentCategory = candidate
                        continue
                    }
                }
            }

            if (colDesignation < 0 || colSerial < 0) continue

            val designation = cells[colDesignation]?.trim().orEmpty()
            val rawSerial = cells[colSerial]?.trim().orEmpty()
            if (designation.isBlank() && rawSerial.isBlank()) continue
            if (designation.lowercase().startsWith("total")) continue

            val rawEtat = if (colEtat >= 0) cells[colEtat].orEmpty() else ""
            val rawBeneficiary = if (colBeneficiary >= 0) cells[colBeneficiary]?.trim().orEmpty() else ""
            val beneficiary = rawBeneficiary.ifBlank { "Non assigné" }

            val displaySerial = rawSerial.ifBlank { "S/N" }
            val uniqueKey = if (displaySerial.equals("S/N", ignoreCase = true) || displaySerial == "//") {
                "PLACEHOLDER_ROW_${rowNumber}_$displaySerial"
            } else {
                displaySerial
            }

            results.add(
                ParsedSpreadsheetRow(
                    rowIndex = rowNumber,
                    categoryName = currentCategory,
                    designation = designation.ifBlank { currentCategory },
                    rawSerialNumber = displaySerial,
                    uniqueSerialKey = uniqueKey,
                    status = EquipmentStatus.fromSpreadsheetValue(rawEtat),
                    beneficiary = beneficiary
                )
            )
        }
        return results
    }
}
