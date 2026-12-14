package com.ute.pawsin.database.daos

import com.ute.pawsin.database.room.PawsInnRoomDatabase
import com.ute.pawsin.database.room.dao.BookingWithRoomTypeTuple
import com.ute.pawsin.database.room.entities.BookingEntity
import com.ute.pawsin.database.room.entities.BookingServiceEntity
import com.ute.pawsin.database.room.entities.ServiceEntity
import com.ute.pawsin.model.Booking
import com.ute.pawsin.model.BookingServiceItem
import com.ute.pawsin.model.ServiceItem
import java.text.SimpleDateFormat
import java.util.Locale

class BookingDao(private val roomDb: PawsInnRoomDatabase) {

    private val dao get() = roomDb.bookingDao()

    private fun parseDateMillis(dateStr: String): Long? {
        val clean = dateStr.substringBefore("•").trim().substringBefore(" ").trim()
        val formats = listOf("dd/MM/yyyy", "yyyy-MM-dd")
        for (pattern in formats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.getDefault())
                sdf.isLenient = false
                val parsed = sdf.parse(clean)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
            }
        }
        return null
    }

    private fun BookingWithRoomTypeTuple.toModel(): Booking = Booking(
        id = bookingId,
        customerId = customerId,
        customerName = customerName,
        customerPhone = customerPhone ?: "",
        petId = petId,
        petName = petName,
        roomCode = roomCode,
        roomType = roomType ?: "Standard / Deluxe",
        checkInDate = checkInDate,
        checkOutDate = checkOutDate,
        daysCount = daysCount,
        nightsCount = nightsCount,
        roomPriceSnapshot = roomPriceSnapshot,
        roomPriceTotal = roomTotal,
        servicesTotal = serviceTotal,
        grandTotal = grandTotal,
        status = status
    )

    fun findConflictingBooking(roomCode: String, petName: String?, checkIn: String, checkOut: String): Booking? {
        val newStart = parseDateMillis(checkIn)
        val newEnd = parseDateMillis(checkOut)
        val activeBookings = getAllBookings().filter { it.status == "RESERVED" || it.status == "CHECKED_IN" }

        for (existing in activeBookings) {
            val sameRoom = existing.roomCode.equals(roomCode, ignoreCase = true)
            val samePet = !petName.isNullOrBlank() &&
                existing.petName.substringBefore("(").trim()
                    .equals(petName.substringBefore("(").trim(), ignoreCase = true)
            if (!sameRoom && !samePet) continue

            val exStart = parseDateMillis(existing.checkInDate)
            val exEnd = parseDateMillis(existing.checkOutDate)

            if (newStart != null && newEnd != null && exStart != null && exEnd != null) {
                if (newStart < exEnd && newEnd > exStart) {
                    return existing
                }
            } else if (sameRoom && existing.status == "CHECKED_IN") {
                return existing
            }
        }
        return null
    }

    fun isRoomAvailableForDates(roomCode: String, checkIn: String, checkOut: String): Boolean {
        return findConflictingBooking(roomCode, null, checkIn, checkOut) == null
    }

    fun getActiveBookingForRoom(roomCode: String): Booking? =
        dao.getActiveBookingForRoom(roomCode)?.toModel()

    fun getBookingById(bookingId: String): Booking? =
        dao.getBookingById(bookingId)?.toModel()

    fun getReservedBookingsForRoom(roomCode: String? = null): List<Booking> {
        val all = getAllBookings().filter { it.status == "RESERVED" }
        return if (roomCode.isNullOrBlank()) all else all.filter { it.roomCode.equals(roomCode, true) }
    }

    fun getBookingsByCustomer(customerId: Int, customerName: String): List<Booking> {
        val cleanName = customerName.replace("Chị ", "").replace("Anh ", "").trim()
        return getAllBookings().filter {
            (it.customerId != null && it.customerId == customerId) ||
                it.customerName.contains(cleanName, true)
        }
    }

    fun getAllBookings(): List<Booking> = dao.getAllBookings().map { it.toModel() }

    fun insertBooking(booking: Booking): Boolean {
        val roomId = roomDb.roomDao().getRoomByCode(booking.roomCode)?.roomId
        val today = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(System.currentTimeMillis())
        return dao.insertBooking(
            BookingEntity(
                bookingId = booking.id,
                customerId = booking.customerId,
                customerName = booking.customerName,
                customerPhone = booking.customerPhone,
                petId = booking.petId,
                petName = booking.petName,
                roomId = roomId,
                roomCode = booking.roomCode,
                checkInDate = booking.checkInDate,
                checkOutDate = booking.checkOutDate,
                daysCount = booking.daysCount,
                nightsCount = booking.nightsCount,
                roomPriceSnapshot = booking.roomPriceSnapshot,
                roomTotal = booking.roomPriceTotal,
                serviceTotal = booking.servicesTotal,
                grandTotal = booking.grandTotal,
                status = booking.status,
                createdAt = today
            )
        ) > 0
    }

    fun updateBookingStatus(bookingId: String, status: String): Boolean =
        dao.updateBookingStatus(bookingId, status) > 0

    // ---- Services Catalog & In-Stay Booking Services ----

    fun getAllServices(): List<ServiceItem> {
        return dao.getAllActiveServices().map {
            ServiceItem(
                id = it.serviceId,
                name = it.serviceName,
                category = it.category,
                unitPrice = it.unitPrice,
                description = it.description ?: ""
            )
        }
    }

    fun insertService(name: String, category: String, unitPrice: Long, description: String): Long {
        return dao.insertService(
            ServiceEntity(
                serviceName = name,
                category = category,
                unitPrice = unitPrice,
                description = description,
                isActive = 1
            )
        )
    }

    fun updateServicePrice(serviceId: Int, newName: String, newPrice: Long): Boolean =
        dao.updateServicePrice(serviceId, newName, newPrice) > 0

    fun getBookingServices(bookingId: String): List<BookingServiceItem> {
        return dao.getBookingServices(bookingId).map {
            BookingServiceItem(
                id = it.bookingServiceId,
                bookingId = it.bookingId,
                serviceId = it.serviceId,
                serviceName = it.serviceName,
                quantity = it.quantity,
                unitPrice = it.unitPriceSnapshot,
                totalPrice = it.totalPrice,
                status = it.status
            )
        }
    }

    fun addBookingService(
        bookingId: String,
        serviceId: Int?,
        serviceName: String,
        unitPrice: Long,
        quantity: Int = 1,
        status: String = "PENDING"
    ): Long {
        val total = unitPrice * quantity
        val rowId = dao.insertBookingService(
            BookingServiceEntity(
                bookingId = bookingId,
                serviceId = serviceId,
                serviceName = serviceName,
                quantity = quantity,
                unitPriceSnapshot = unitPrice,
                totalPrice = total,
                status = status
            )
        )
        recalculateBookingTotals(bookingId)
        return rowId
    }

    fun updateBookingServiceStatus(bookingServiceId: Int, bookingId: String, newStatus: String): Boolean {
        val ok = dao.updateBookingServiceStatus(bookingServiceId, newStatus) > 0
        recalculateBookingTotals(bookingId)
        return ok
    }

    fun recalculateBookingTotals(bookingId: String) {
        val completedServicesTotal = getBookingServices(bookingId)
            .filter { it.status == "COMPLETED" }
            .sumOf { it.totalPrice }
        val bk = getBookingById(bookingId) ?: return
        dao.updateBookingTotals(
            bookingId = bookingId,
            serviceTotal = completedServicesTotal,
            grandTotal = bk.roomPriceTotal + completedServicesTotal
        )
    }
}
