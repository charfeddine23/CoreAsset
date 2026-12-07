package com.example.data.local

import androidx.room.TypeConverter

class RoomConverters {
    @TypeConverter
    fun fromEquipmentStatus(status: EquipmentStatus): String = status.name

    @TypeConverter
    fun toEquipmentStatus(value: String): EquipmentStatus =
        EquipmentStatus.entries.firstOrNull { it.name == value } ?: EquipmentStatus.OPERATIONAL

    @TypeConverter
    fun fromActionType(actionType: EquipmentActionType): String = actionType.name

    @TypeConverter
    fun toActionType(value: String): EquipmentActionType =
        EquipmentActionType.entries.firstOrNull { it.name == value } ?: EquipmentActionType.UPDATED
}
