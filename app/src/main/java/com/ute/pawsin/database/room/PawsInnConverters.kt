package com.ute.pawsin.database.room

import androidx.room.TypeConverter
import com.ute.pawsin.model.RoomStatus

class PawsInnConverters {

    @TypeConverter
    fun fromRoomStatus(status: RoomStatus): String = status.name

    @TypeConverter
    fun toRoomStatus(value: String): RoomStatus =
        runCatching { RoomStatus.valueOf(value) }.getOrDefault(RoomStatus.AVAILABLE)
}
