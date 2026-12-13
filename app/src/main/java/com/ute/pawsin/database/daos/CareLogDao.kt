package com.ute.pawsin.database.daos

import com.ute.pawsin.database.room.PawsInnRoomDatabase
import com.ute.pawsin.database.room.entities.CareLogEntity
import com.ute.pawsin.database.room.entities.CarePlanItemEntity
import com.ute.pawsin.model.CareLog
import com.ute.pawsin.model.CarePlanItem
import java.text.SimpleDateFormat
import java.util.Locale

class CareLogDao(private val roomDb: PawsInnRoomDatabase) {

    private val dao get() = roomDb.careDao()

    fun getCarePlanItems(bookingId: String): List<CarePlanItem> {
        return dao.getCarePlanItems(bookingId).map {
            CarePlanItem(
                id = it.carePlanItemId,
                bookingId = it.bookingId,
                title = it.title,
                note = it.note ?: "",
                scheduledTime = it.scheduledTime,
                status = it.status,
                performedBy = it.performedBy
            )
        }
    }

    fun insertCarePlanItem(
        bookingId: String,
        title: String,
        note: String,
        scheduledTime: String,
        performedBy: String = "Hoàng Minh"
    ): Long {
        return dao.insertCarePlanItem(
            CarePlanItemEntity(
                bookingId = bookingId,
                title = title.trim(),
                note = note.trim(),
                scheduledTime = scheduledTime.trim(),
                status = "PENDING",
                performedBy = performedBy
            )
        )
    }

    fun updateCarePlanStatus(
        itemId: Int,
        newStatus: String,
        performedBy: String = "Hoàng Minh"
    ): Boolean = dao.updateCarePlanStatus(itemId, newStatus, performedBy) > 0

    fun getPendingCarePlanCount(): Int = dao.getPendingCarePlanCount()

    fun getCareLogs(bookingId: String): List<CareLog> {
        return dao.getCareLogs(bookingId).map {
            CareLog(
                id = it.logId,
                title = it.title,
                description = it.description ?: "",
                time = it.time,
                isCompleted = it.isCompleted == 1
            )
        }
    }

    fun insertCareLog(
        bookingId: String,
        title: String,
        description: String,
        time: String,
        employeeId: Int = 1
    ): Long {
        val now = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(System.currentTimeMillis())
        return dao.insertCareLog(
            CareLogEntity(
                bookingId = bookingId,
                employeeId = employeeId,
                title = title.trim(),
                description = description.trim(),
                time = time.trim(),
                isCompleted = 1,
                recordedAt = now
            )
        )
    }
}
