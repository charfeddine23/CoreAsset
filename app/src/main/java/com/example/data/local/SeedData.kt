package com.example.data.local

/**
 * Default seed catalog for Etat QG par désignation.xlsx.
 *
 * The 9 exact sections from the workbook and the "Non assigné" beneficiary
 * are seeded on first launch. Individual 262 spreadsheet rows can be imported
 * directly in-app from Etat QG par désignation.xlsx via XlsxInventoryImporter
 * (or embedded here once the workbook is attached).
 */
object SeedData {

    val defaultCategories: List<CategoryEntity> = listOf(
        CategoryEntity(
            name = "UNITE CENTRAL",
            englishName = "حاسوب • Desktop Unit",
            iconKey = CategoryIconKey.COMPUTER.key,
            colorHex = 0xFF6C5CE7L,
            isDefault = true
        ),
        CategoryEntity(
            name = "Ecran",
            englishName = "شاشة حاسوب • Monitor",
            iconKey = CategoryIconKey.MONITOR.key,
            colorHex = 0xFF4F46E5L,
            isDefault = true
        ),
        CategoryEntity(
            name = "IMPRIMANT",
            englishName = "طابعة • Printer",
            iconKey = CategoryIconKey.PRINTER.key,
            colorHex = 0xFF0EA5E9L,
            isDefault = true
        ),
        CategoryEntity(
            name = "ONDULEUR",
            englishName = "مزود طاقة • UPS",
            iconKey = CategoryIconKey.SERVER.key,
            colorHex = 0xFF8B5CF6L,
            isDefault = true
        ),
        CategoryEntity(
            name = "SCANNAIRE",
            englishName = "ماسح ضوئي • Scanner",
            iconKey = CategoryIconKey.SCANNER.key,
            colorHex = 0xFF10B981L,
            isDefault = true
        ),
        CategoryEntity(
            name = "DISQUE DURE",
            englishName = "قرص صلب • Hard Drive",
            iconKey = CategoryIconKey.STORAGE.key,
            colorHex = 0xFF6366F1L,
            isDefault = true
        ),
        CategoryEntity(
            name = "Convertisseur FO - DVD RESTORATION",
            englishName = "محول ألياف بصرية • Optical / DVD",
            iconKey = CategoryIconKey.ROUTER.key,
            colorHex = 0xFF3B82F6L,
            isDefault = true
        ),
        CategoryEntity(
            name = "MICRO PORTABLE",
            englishName = "حاسوب محمول • Laptop",
            iconKey = CategoryIconKey.LAPTOP.key,
            colorHex = 0xFF7C3AEDL,
            isDefault = true
        ),
        CategoryEntity(
            name = "SCANNAIRE PORTIQUE ET BAGAGE",
            englishName = "ماسح أمني • Security Scanner",
            iconKey = CategoryIconKey.SCANNER.key,
            colorHex = 0xFF14B8A6L,
            isDefault = true
        )
    )

    val defaultDepartments: List<DepartmentEntity> = listOf(
        DepartmentEntity(
            name = "Non assigné",
            locationOrFloor = "غير محدد • Unassigned",
            responsibleContact = ""
        )
    )
}
