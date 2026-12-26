package com.ute.pawsin.database

import com.ute.pawsin.domain.StayStatusManager
import android.content.Context
import com.ute.pawsin.database.daos.*
import com.ute.pawsin.database.room.PawsInnRoomDatabase
import com.ute.pawsin.database.room.entities.*
import com.ute.pawsin.model.*
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class CheckOutResult(
    val success: Boolean,
    val invoiceCode: String? = null,
    val errorMessage: String? = null,
    val wasAlreadyInvoiced: Boolean = false
)

class PawsInnRepository private constructor(private val appContext: Context) {

    val roomDatabase: PawsInnRoomDatabase = PawsInnRoomDatabase.getInstance(appContext)
    val roomDao = RoomDao(roomDatabase)
    val customerDao = CustomerDao(roomDatabase)
    val petDao = PetDao(roomDatabase)
    val bookingDao = BookingDao(roomDatabase)
    val invoiceDao = InvoiceDao(roomDatabase)
    val inventoryDao = InventoryDao(roomDatabase)
    val careLogDao = CareLogDao(roomDatabase)

    companion object {
        @Volatile
        private var instance: PawsInnRepository? = null

        fun getInstance(context: Context): PawsInnRepository {
            return instance ?: synchronized(this) {
                instance ?: PawsInnRepository(context.applicationContext).also { instance = it }
            }
        }
    }

    fun authenticateEmployee(username: String, password: String): Employee? {
        val entity = roomDatabase.employeeDao().authenticate(username.trim(), password.trim())
            ?: return null
        return Employee(
            id = entity.employeeId,
            username = entity.username,
            displayName = entity.displayName,
            role = entity.role,
            isActive = entity.isActive == 1
        )
    }

    fun getCurrentShiftRevenue(): Long {
        return roomDatabase.employeeDao().getLatestShiftRevenue() ?: 0L
    }

    /**
     * Sequence 1: Atomic Room Check-in Transaction
     * Handles both Walk-in check-in AND converting RESERVED -> CHECKED_IN without duplication.
     */
    fun checkInTransaction(
        roomCode: String,
        customerName: String,
        customerPhone: String,
        petName: String,
        species: String = "Chó",
        breed: String = "",
        weightKg: Double = 5.0,
        dietNotes: String = "",
        allergyWarning: String? = null,
        daysCount: Int = 2,
        hasSpa: Boolean = true,
        existingBookingId: String? = null,
        staffName: String = "Hoàng Minh"
    ): Pair<Boolean, String> {
        val room = roomDao.getRoomByCode(roomCode)
            ?: return Pair(false, "Không tìm thấy phòng $roomCode")

        if (room.status != RoomStatus.AVAILABLE) {
            return Pair(false, "Phòng $roomCode hiện không trống (${room.status.name}). Vui lòng chọn phòng sẵn sàng!")
        }

        val safeDays = daysCount.coerceAtLeast(1)
        val roomPricePerDay = room.pricePerDay
        val roomTotal = roomPricePerDay * safeDays
        val spaPrice = if (hasSpa) 150000L else 0L
        val grandTotal = roomTotal + spaPrice

        val sdfDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val cal = Calendar.getInstance()
        val checkInDisplay = "${sdfDate.format(cal.time)} • 10:00"
        cal.add(Calendar.DAY_OF_YEAR, safeDays)
        val checkOutDisplay = "${sdfDate.format(cal.time)} • 17:00"
        val todayStr = sdfDate.format(System.currentTimeMillis())

        return try {
            var createdBookingId = ""
            roomDatabase.runInTransaction {
                val cRoomDao = roomDatabase.customerDao()
                val pRoomDao = roomDatabase.petDao()
                val bRoomDao = roomDatabase.bookingDao()
                val rRoomDao = roomDatabase.roomDao()
                val careDao = roomDatabase.careDao()

                // 1. Ensure Customer exists in Room
                val existingCust = customerDao.getCustomerByPhone(customerPhone)
                    ?: customerDao.getCustomerByName(customerName)
                var custId = existingCust?.id ?: -1
                if (custId <= 0) {
                    val safePhone = customerPhone.ifBlank { "09${System.currentTimeMillis() % 100000000}" }
                    val insertedId = cRoomDao.insertCustomer(
                        CustomerEntity(
                            fullName = customerName.trim(),
                            phone = safePhone.trim(),
                            membershipTier = "Mới",
                            loyaltyPoints = 50,
                            totalBookings = 1,
                            createdAt = todayStr
                        )
                    ).toInt()
                    custId = if (insertedId > 0) insertedId else 1
                } else {
                    cRoomDao.incrementTotalBookings(custId)
                }

                // 2. Ensure Pet exists in Room & update status -> Đang lưu trú
                val existingPet = petDao.getPetByName(petName)
                val petId: Int
                if (existingPet != null) {
                    petId = existingPet.id
                    pRoomDao.updatePetOnCheckIn(
                        petId = existingPet.id,
                        roomCode = roomCode,
                        breed = breed.trim(),
                        weightKg = weightKg,
                        dietNotes = dietNotes.trim(),
                        allergyWarning = allergyWarning?.trim()
                    )
                } else {
                    petId = pRoomDao.insertPet(
                        PetEntity(
                            customerId = custId,
                            petName = petName.trim(),
                            species = species,
                            breed = breed.ifBlank { if (species == "Mèo") "Mèo Anh Lông Ngắn" else "Corgi / Poodle" },
                            age = "1.5 tuổi",
                            weightKg = if (weightKg > 0) weightKg else 5.0,
                            status = "Đang lưu trú",
                            currentRoomCode = roomCode,
                            allergyWarning = allergyWarning?.trim()?.ifEmpty { null },
                            dietNotes = dietNotes.ifBlank { "Ăn hạt Royal Canin tiêu chuẩn" },
                            vaccinationStatus = "Đủ",
                            temperature = "38.5°C",
                            dewormingDate = "15/09",
                            doctorName = "Dr. Lê Văn An"
                        )
                    ).toInt()
                }

                // 3. Reuse RESERVED booking (if converting) OR insert new CHECKED_IN booking
                val bookingId: String
                if (!existingBookingId.isNullOrBlank()) {
                    bookingId = existingBookingId
                    bRoomDao.convertBookingToCheckedIn(
                        bookingId = bookingId,
                        customerId = custId,
                        customerName = customerName.trim(),
                        customerPhone = customerPhone.trim(),
                        petId = if (petId > 0) petId else null,
                        petName = petName.trim(),
                        roomId = room.id,
                        roomCode = roomCode,
                        daysCount = safeDays,
                        nightsCount = safeDays,
                        roomPriceSnapshot = roomPricePerDay,
                        roomTotal = roomTotal,
                        serviceTotal = spaPrice,
                        grandTotal = grandTotal
                    )
                } else {
                    bookingId = "#BK-${10000 + (System.currentTimeMillis() % 90000)}-$roomCode"
                    bRoomDao.insertBooking(
                        BookingEntity(
                            bookingId = bookingId,
                            customerId = custId,
                            customerName = customerName.trim(),
                            customerPhone = customerPhone.trim(),
                            petId = if (petId > 0) petId else null,
                            petName = petName.trim(),
                            roomId = room.id,
                            roomCode = roomCode,
                            checkInDate = checkInDisplay,
                            checkOutDate = checkOutDisplay,
                            daysCount = safeDays,
                            nightsCount = safeDays,
                            roomPriceSnapshot = roomPricePerDay,
                            roomTotal = roomTotal,
                            serviceTotal = spaPrice,
                            grandTotal = grandTotal,
                            status = "CHECKED_IN",
                            createdAt = todayStr
                        )
                    )
                }
                createdBookingId = bookingId

                // 4. Add Spa Add-on into booking_services if selected
                if (hasSpa) {
                    bRoomDao.insertBookingService(
                        BookingServiceEntity(
                            bookingId = bookingId,
                            serviceName = "Spa tắm sấy đón về",
                            quantity = 1,
                            unitPriceSnapshot = 150000L,
                            totalPrice = 150000L,
                            status = "COMPLETED"
                        )
                    )
                }

                // 5. Update Room Status -> OCCUPIED
                rRoomDao.updateRoomStatus(
                    roomCode = roomCode,
                    status = RoomStatus.OCCUPIED,
                    customerName = customerName.trim(),
                    petName = petName.trim(),
                    notice = "Trả: ${checkOutDisplay.substringBefore("•").trim()} (17:00)"
                )

                // 6. Create Initial Smart Care Plan & Initial Care Log
                careDao.insertCarePlanItem(
                    CarePlanItemEntity(
                        bookingId = bookingId,
                        title = "Cho ăn theo khẩu phần: 100g",
                        note = dietNotes.ifBlank { "Khẩu phần tiêu chuẩn + nước sạch" },
                        scheduledTime = "12:00",
                        status = "IN_PROGRESS",
                        performedBy = staffName
                    )
                )

                if (hasSpa) {
                    careDao.insertCarePlanItem(
                        CarePlanItemEntity(
                            bookingId = bookingId,
                            title = "Gói Tắm sấy & cắt móng đón về",
                            note = "Thực hiện trước giờ check-out 2 tiếng",
                            scheduledTime = "15:00",
                            status = "PENDING",
                            performedBy = staffName
                        )
                    )
                }

                val nowTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(System.currentTimeMillis())
                careDao.insertCareLog(
                    CareLogEntity(
                        bookingId = bookingId,
                        employeeId = 1,
                        title = "Nhận phòng & kiểm tra đầu vào",
                        description = "Bé $petName đã nhận phòng $roomCode ($safeDays ngày). ${dietNotes.ifBlank { "Sức khỏe ổn định." }}",
                        time = nowTime,
                        isCompleted = 1,
                        recordedAt = "$todayStr $nowTime"
                    )
                )
            }
            Pair(true, createdBookingId)
        } catch (e: Exception) {
            e.printStackTrace()
            Pair(false, e.message ?: "Lỗi lưu dữ liệu Room SQLite")
        }
    }

    /**
     * Sequence 2: Atomic Room Check-out Transaction
     * Enforces:
     * - No PENDING services left uncompleted/uncancelled
     * - Idempotent UNIQUE invoice per booking_id (never double-charges!)
     * - Atomic Room update: Invoice created, Booking -> CHECKED_OUT, Room -> CLEANING,
     *   Pet -> Ngoại trú (by petId when present), Latest Shift Revenue & Customer Loyalty Points updated.
     */
    fun checkOutTransaction(
        roomCode: String,
        customerName: String,
        petName: String,
        paymentMethod: String,
        discountAmount: Long = 0L,
        issuedBy: String = "Hoàng Minh (NV01)"
    ): CheckOutResult {
        val booking = bookingDao.getActiveBookingForRoom(roomCode)
            ?: return CheckOutResult(false, errorMessage = "Không tìm thấy lượt lưu trú đang hoạt động cho phòng $roomCode")

        val existingInvoice = invoiceDao.getInvoiceByBookingId(booking.id)
        if (existingInvoice != null) {
            return CheckOutResult(
                success = true,
                invoiceCode = existingInvoice.invoiceCode,
                wasAlreadyInvoiced = true
            )
        }

        val bookingServices = bookingDao.getBookingServices(booking.id)
        val pendingServices = bookingServices.filter { it.status == "PENDING" }
        if (pendingServices.isNotEmpty()) {
            val names = pendingServices.joinToString(", ") { it.serviceName }
            return CheckOutResult(
                success = false,
                errorMessage = "Còn ${pendingServices.size} dịch vụ chưa hoàn tất ($names). Vui lòng hoàn thành hoặc hủy trước khi thanh toán!"
            )
        }

        val completedServiceTotal = if (bookingServices.isNotEmpty()) {
            bookingServices.filter { it.status == "COMPLETED" }.sumOf { it.totalPrice }
        } else {
            booking.servicesTotal
        }
        val roomTotal = booking.roomPriceTotal
        val safeDiscount = discountAmount.coerceIn(0L, roomTotal + completedServiceTotal)
        val finalGrandTotal = (roomTotal + completedServiceTotal - safeDiscount).coerceAtLeast(0L)
        val invoiceCode = "#PAW-${100000 + (System.currentTimeMillis() % 900000)}"
        val nowStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(System.currentTimeMillis())

        return try {
            roomDatabase.runInTransaction {
                // 1. Insert UNIQUE Invoice
                roomDatabase.invoiceDao().insertInvoice(
                    InvoiceEntity(
                        bookingId = booking.id,
                        invoiceCode = invoiceCode,
                        customerName = customerName,
                        petName = petName,
                        roomCode = roomCode,
                        billedDays = booking.daysCount,
                        roomTotal = roomTotal,
                        serviceTotal = completedServiceTotal,
                        discountAmount = safeDiscount,
                        grandTotal = finalGrandTotal,
                        paymentMethod = paymentMethod,
                        issuedBy = issuedBy,
                        paidAt = nowStr
                    )
                )

                // 2. Update Booking -> CHECKED_OUT
                roomDatabase.bookingDao().markBookingCheckedOut(
                    bookingId = booking.id,
                    serviceTotal = completedServiceTotal,
                    grandTotal = finalGrandTotal
                )

                // 3. Update Room -> CLEANING (Chờ dọn dẹp & khử trùng)
                roomDatabase.roomDao().updateRoomStatus(
                    roomCode = roomCode,
                    status = RoomStatus.CLEANING,
                    customerName = null,
                    petName = null,
                    notice = "Chờ dọn dẹp & khử trùng"
                )

                // 4. Update Pet -> Ngoại trú (prefer exact petId, fallback petName)
                val targetPetId = booking.petId
                if (targetPetId != null && targetPetId > 0) {
                    roomDatabase.petDao().updatePetStatus(targetPetId, "Ngoại trú", null)
                } else {
                    roomDatabase.petDao().updatePetCheckoutByName(petName)
                }

                // 5. Update Latest Shift Revenue & Customer Loyalty Points (10,000đ = 1 point)
                val earnedPoints = (finalGrandTotal / 10000L).toInt().coerceAtLeast(10)
                roomDatabase.employeeDao().addRevenueToLatestShift(finalGrandTotal)

                val targetCustomerId = booking.customerId
                if (targetCustomerId != null && targetCustomerId > 0) {
                    roomDatabase.customerDao().addLoyaltyPointsById(targetCustomerId, earnedPoints)
                } else {
                    val cleanName = customerName.replace("Chị ", "").replace("Anh ", "").trim()
                    roomDatabase.customerDao().addLoyaltyPointsByName("%$cleanName%", earnedPoints)
                }
            }
            CheckOutResult(success = true, invoiceCode = invoiceCode)
        } catch (e: Exception) {
            e.printStackTrace()
            CheckOutResult(false, errorMessage = e.message ?: "Lỗi lưu hóa đơn Room")
        }
    }

    /**
     * Sequence 3: Atomic Room Cleaning Completion Transaction
     * Moves room from CLEANING -> AVAILABLE, records audit trail in room_cleaning_logs.
     */
    fun completeCleaning(
        roomCode: String,
        employeeName: String = "Hoàng Minh",
        notes: String = "Đã hút bụi, lau sàn sát khuẩn và khử trùng tia UV"
    ): Boolean {
        val room = roomDao.getRoomByCode(roomCode) ?: return false
        val nowStr = SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.getDefault()).format(System.currentTimeMillis())

        return try {
            roomDatabase.runInTransaction {
                roomDatabase.roomDao().insertCleaningLog(
                    RoomCleaningLogEntity(
                        roomId = room.id,
                        roomCode = roomCode,
                        employeeName = employeeName,
                        startedAt = nowStr,
                        finishedAt = nowStr,
                        notes = notes
                    )
                )
                roomDatabase.roomDao().updateRoomStatus(
                    roomCode = roomCode,
                    status = RoomStatus.AVAILABLE,
                    customerName = null,
                    petName = null,
                    notice = "Đã khử trùng & sạch"
                )
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Flushes Room WAL journal (PRAGMA wal_checkpoint) before exporting a clean SQLite backup file.
     */
    fun backupDatabaseFile(): File? {
        return try {
            roomDatabase.openHelper.writableDatabase
                .query("PRAGMA wal_checkpoint(FULL)")
                .use { /* ensure WAL frames are flushed into main db file */ }
            val srcFile = appContext.getDatabasePath(PawsInnRoomDatabase.DATABASE_NAME)
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(System.currentTimeMillis())
            val outDir = appContext.getExternalFilesDir(null) ?: appContext.filesDir
            val destFile = File(outDir, "pawsin_room_backup_$stamp.db")
            srcFile.copyTo(destFile, overwrite = true)
            destFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    /**
     * Cập nhật trạng thái lưu trú: Chờ xác nhận (RESERVED) / Đang lưu trú (CHECKED_IN) / Đã trả thú cưng (CHECKED_OUT).
     * Đồng bộ atomic 3 bảng Room: bookings, rooms, pets và ghi nhật ký care_logs.
     */
    fun updateStayStatus(bookingId: String, newStatus: String): Pair<Boolean, String> {
        if (!StayStatusManager.isSupportedStatus(newStatus)) {
            return Pair(false, "Trạng thái không hợp lệ: $newStatus")
        }

        val booking = bookingDao.getBookingById(bookingId)
            ?: return Pair(false, "Không tìm thấy hồ sơ đặt lưu trú $bookingId")

        if (booking.status == newStatus) {
            return Pair(true, "Đơn $bookingId đang ở trạng thái '${StayStatusManager.toDisplayLabel(newStatus)}'")
        }

        val room = roomDao.getRoomByCode(booking.roomCode)
        if (newStatus == StayStatusManager.STATUS_STAYING && room != null) {
            if (room.status == RoomStatus.MAINTENANCE) {
                return Pair(false, "Phòng ${booking.roomCode} đang bảo trì, không thể chuyển sang Đang lưu trú!")
            }
            val activeOther = bookingDao.getActiveBookingForRoom(booking.roomCode)
            if (activeOther != null && activeOther.id != booking.id) {
                return Pair(
                    false,
                    "Phòng ${booking.roomCode} đang có bé ${activeOther.petName} lưu trú (${activeOther.id})!"
                )
            }
        }

        val label = StayStatusManager.toDisplayLabel(newStatus)
        val petStatusLabel = StayStatusManager.toPetStatusLabel(newStatus)
        val todayStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(System.currentTimeMillis())
        val nowTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(System.currentTimeMillis())

        return try {
            roomDatabase.runInTransaction {
                // 1. Cập nhật trạng thái booking
                roomDatabase.bookingDao().updateBookingStatus(bookingId, newStatus)

                // 2. Đồng bộ trạng thái phòng
                when (newStatus) {
                    StayStatusManager.STATUS_STAYING -> {
                        roomDatabase.roomDao().updateRoomStatus(
                            roomCode = booking.roomCode,
                            status = RoomStatus.OCCUPIED,
                            customerName = booking.customerName,
                            petName = booking.petName,
                            notice = "Trả: ${booking.checkOutDate.substringBefore("•").trim()} (17:00)"
                        )
                    }
                    StayStatusManager.STATUS_RETURNED -> {
                        roomDatabase.roomDao().updateRoomStatus(
                            roomCode = booking.roomCode,
                            status = RoomStatus.CLEANING,
                            customerName = null,
                            petName = null,
                            notice = "Đã trả thú cưng • Chờ dọn dẹp"
                        )
                    }
                    StayStatusManager.STATUS_PENDING -> {
                        if (room != null && room.status == RoomStatus.OCCUPIED &&
                            (room.currentPetName.equals(booking.petName, ignoreCase = true) ||
                                    booking.status == StayStatusManager.STATUS_STAYING)
                        ) {
                            roomDatabase.roomDao().updateRoomStatus(
                                roomCode = booking.roomCode,
                                status = RoomStatus.AVAILABLE,
                                customerName = null,
                                petName = null,
                                notice = "Sẵn sàng đón khách"
                            )
                        }
                    }
                }

                // 3. Đồng bộ trạng thái thú cưng
                val targetPetId = booking.petId ?: petDao.getPetByName(booking.petName)?.id
                if (targetPetId != null && targetPetId > 0) {
                    val roomForPet = if (newStatus == StayStatusManager.STATUS_STAYING) booking.roomCode else null
                    roomDatabase.petDao().updatePetStatus(targetPetId, petStatusLabel, roomForPet)
                }

                // 4. Ghi nhật ký chuyển trạng thái
                roomDatabase.careDao().insertCareLog(
                    CareLogEntity(
                        bookingId = bookingId,
                        employeeId = 1,
                        title = "Cập nhật trạng thái: $label",
                        description = "Đơn $bookingId (${booking.petName} - Phòng ${booking.roomCode}) ➔ $label",
                        time = nowTime,
                        isCompleted = 1,
                        recordedAt = "$todayStr $nowTime"
                    )
                )
            }
            Pair(true, "✔ Đã cập nhật $bookingId sang '$label'")
        } catch (e: Exception) {
            Pair(false, e.message ?: "Lỗi cập nhật trạng thái trong Room")
        }
    }
}
