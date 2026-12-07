package com.example.data.local

enum class EquipmentStatus(
    val labelAr: String,
    val labelFr: String,
    val labelEn: String,
    val sortOrder: Int
) {
    OPERATIONAL("عامل", "Fonctionnel", "Operational", 0),
    MAINTENANCE("صيانة", "En Réparation", "Maintenance", 1),
    BROKEN("معطل", "En Panne", "Broken", 2),
    OUT_OF_SERVICE("خارج الخدمة", "Défectueux", "Out of Service", 3),
    STOCK("مخزون", "En Stock", "Stock", 4);

    fun bilingualLabel(): String = "$labelAr • $labelFr"

    companion object {
        fun fromSpreadsheetValue(raw: String): EquipmentStatus {
            val normalized = raw.trim().lowercase()
            return when {
                normalized.contains("fonctionnel") || normalized.contains("عامل") || normalized == "ok" -> OPERATIONAL
                normalized.contains("réparation") || normalized.contains("reparation") || normalized.contains("صيانة") -> MAINTENANCE
                normalized.contains("panne") || normalized.contains("معطل") -> BROKEN
                normalized.contains("défectueux") || normalized.contains("defectueux") || normalized.contains("خارج") -> OUT_OF_SERVICE
                normalized.contains("stock") || normalized.contains("مخزون") -> STOCK
                else -> OPERATIONAL
            }
        }
    }
}

enum class EquipmentActionType(
    val labelAr: String,
    val labelEn: String
) {
    CREATED("إضافة جهاز", "Added"),
    STATUS_CHANGED("تغيير الحالة", "Status Changed"),
    MOVED_DEPARTMENT("نقل لقسم", "Moved Department"),
    UPDATED("تحديث البيانات", "Updated")
}

enum class CategoryIconKey(val key: String, val labelEn: String) {
    COMPUTER("COMPUTER", "Computer"),
    MONITOR("MONITOR", "Monitor"),
    PRINTER("PRINTER", "Printer"),
    SCANNER("SCANNER", "Scanner"),
    LAPTOP("LAPTOP", "Laptop"),
    SERVER("SERVER", "UPS / Power"),
    ROUTER("ROUTER", "Converter / Network"),
    STORAGE("STORAGE", "Storage"),
    DEVICE_OTHER("DEVICE_OTHER", "Device");

    companion object {
        fun fromKey(key: String): CategoryIconKey =
            entries.firstOrNull { it.key == key } ?: DEVICE_OTHER
    }
}
