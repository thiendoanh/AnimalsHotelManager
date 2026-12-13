package com.ute.pawsin.database.daos

import com.ute.pawsin.database.room.PawsInnRoomDatabase
import com.ute.pawsin.database.room.entities.RoomEntity
import com.ute.pawsin.model.Room
import com.ute.pawsin.model.RoomStatus

class RoomDao(private val roomDb: PawsInnRoomDatabase) {

    private val dao get() = roomDb.roomDao()

    private fun RoomEntity.toModel(): Room = Room(
        id = roomId,
        code = roomCode,
        typeName = roomType,
        pricePerDay = pricePerDay,
        status = status,
        currentCustomerName = currentCustomerName,
        currentPetName = currentPetName,
        notice = notice,
        floor = floor
    )

    fun getAllRooms(): List<Room> = dao.getAllActiveRooms().map { it.toModel() }

    fun getRoomByCode(code: String): Room? = dao.getRoomByCode(code)?.toModel()

    fun insertRoom(
        code: String,
        typeName: String,
        pricePerDay: Long,
        floor: String = "Tầng 1 (Khu VIP)"
    ): Long {
        return dao.insertRoom(
            RoomEntity(
                roomCode = code.trim().uppercase(),
                roomType = typeName.trim(),
                pricePerDay = pricePerDay,
                status = RoomStatus.AVAILABLE,
                notice = "Đã khử trùng & sẵn sàng",
                floor = floor,
                isActive = 1
            )
        )
    }

    fun updateRoomDetails(
        roomCode: String,
        typeName: String,
        pricePerDay: Long,
        status: RoomStatus? = null
    ): Boolean {
        val notice = when (status) {
            RoomStatus.MAINTENANCE -> "Đang bảo trì thiết bị"
            RoomStatus.AVAILABLE -> "Đã khử trùng & sạch"
            else -> null
        }
        return dao.updateRoomDetails(
            roomCode = roomCode,
            typeName = typeName.trim(),
            pricePerDay = pricePerDay,
            status = status,
            notice = notice
        ) > 0
    }

    fun updateRoomStatus(
        code: String,
        status: RoomStatus,
        customerName: String?,
        petName: String?,
        notice: String?
    ): Boolean {
        return dao.updateRoomStatus(code, status, customerName, petName, notice) > 0
    }
}
