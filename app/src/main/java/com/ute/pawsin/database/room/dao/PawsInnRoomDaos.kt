package com.ute.pawsin.database.room.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ute.pawsin.database.room.entities.*
import com.ute.pawsin.model.RoomStatus

// ---- Projections for JOIN queries ----

data class PetSummaryTuple(
    @ColumnInfo(name = "pet_name") val petName: String,
    @ColumnInfo(name = "breed") val breed: String?
)

data class PetWithOwnerTuple(
    @ColumnInfo(name = "pet_id") val petId: Int,
    @ColumnInfo(name = "customer_id") val customerId: Int,
    @ColumnInfo(name = "full_name") val customerName: String?,
    @ColumnInfo(name = "phone") val customerPhone: String?,
    @ColumnInfo(name = "pet_name") val petName: String,
    @ColumnInfo(name = "species") val species: String,
    @ColumnInfo(name = "breed") val breed: String?,
    @ColumnInfo(name = "age") val age: String?,
    @ColumnInfo(name = "weight_kg") val weightKg: Double,
    @ColumnInfo(name = "status") val status: String?,
    @ColumnInfo(name = "current_room_code") val currentRoomCode: String?,
    @ColumnInfo(name = "allergy_warning") val allergyWarning: String?,
    @ColumnInfo(name = "diet_notes") val dietNotes: String?,
    @ColumnInfo(name = "vaccination_status") val vaccinationStatus: String?,
    @ColumnInfo(name = "temperature") val temperature: String?,
    @ColumnInfo(name = "deworming_date") val dewormingDate: String?,
    @ColumnInfo(name = "doctor_name") val doctorName: String?
)

data class BookingWithRoomTypeTuple(
    @ColumnInfo(name = "booking_id") val bookingId: String,
    @ColumnInfo(name = "customer_id") val customerId: Int?,
    @ColumnInfo(name = "customer_name") val customerName: String,
    @ColumnInfo(name = "customer_phone") val customerPhone: String?,
    @ColumnInfo(name = "pet_id") val petId: Int?,
    @ColumnInfo(name = "pet_name") val petName: String,
    @ColumnInfo(name = "room_code") val roomCode: String,
    @ColumnInfo(name = "room_type") val roomType: String?,
    @ColumnInfo(name = "check_in_date") val checkInDate: String,
    @ColumnInfo(name = "check_out_date") val checkOutDate: String,
    @ColumnInfo(name = "days_count") val daysCount: Int,
    @ColumnInfo(name = "nights_count") val nightsCount: Int,
    @ColumnInfo(name = "room_price_snapshot") val roomPriceSnapshot: Long,
    @ColumnInfo(name = "room_total") val roomTotal: Long,
    @ColumnInfo(name = "service_total") val serviceTotal: Long,
    @ColumnInfo(name = "grand_total") val grandTotal: Long,
    @ColumnInfo(name = "status") val status: String
)

// ---- 1. Employee & Shift Room DAO ----

@Dao
interface EmployeeRoomDao {

    @Query("SELECT COUNT(*) FROM employees")
    fun countEmployees(): Int

    @Query(
        "SELECT * FROM employees WHERE UPPER(username) = UPPER(:username) AND password_hash = :password AND is_active = 1 LIMIT 1"
    )
    fun authenticate(username: String, password: String): EmployeeEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertEmployee(employee: EmployeeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertShift(shift: ShiftEntity): Long

    @Query("SELECT total_revenue FROM shifts ORDER BY shift_id DESC LIMIT 1")
    fun getLatestShiftRevenue(): Long?

    @Query("UPDATE shifts SET total_revenue = total_revenue + :amount WHERE shift_id = (SELECT MAX(shift_id) FROM shifts)")
    fun addRevenueToLatestShift(amount: Long)
}

// ---- 2. Room & Cleaning Room DAO ----

@Dao
interface RoomRoomDao {

    @Query("SELECT * FROM rooms WHERE is_active = 1 ORDER BY room_code ASC")
    fun getAllActiveRooms(): List<RoomEntity>

    @Query("SELECT * FROM rooms WHERE room_code = :code LIMIT 1")
    fun getRoomByCode(code: String): RoomEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertRoom(room: RoomEntity): Long

    @Query(
        """UPDATE rooms
           SET room_type = :typeName,
               price_per_day = :pricePerDay,
               status = COALESCE(:status, status),
               notice = COALESCE(:notice, notice)
           WHERE room_code = :roomCode"""
    )
    fun updateRoomDetails(
        roomCode: String,
        typeName: String,
        pricePerDay: Long,
        status: RoomStatus?,
        notice: String?
    ): Int

    @Query(
        """UPDATE rooms
           SET status = :status,
               current_customer_name = :customerName,
               current_pet_name = :petName,
               notice = :notice
           WHERE room_code = :roomCode"""
    )
    fun updateRoomStatus(
        roomCode: String,
        status: RoomStatus,
        customerName: String?,
        petName: String?,
        notice: String?
    ): Int

    @Insert
    fun insertCleaningLog(log: RoomCleaningLogEntity): Long
}

// ---- 3. Customer Room DAO ----

@Dao
interface CustomerRoomDao {

    @Query("SELECT * FROM customers ORDER BY customer_id ASC")
    fun getAllCustomers(): List<CustomerEntity>

    @Query("SELECT * FROM customers WHERE customer_id = :customerId LIMIT 1")
    fun getCustomerById(customerId: Int): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertCustomer(customer: CustomerEntity): Long

    @Query(
        """UPDATE customers
           SET full_name = :name,
               phone = :phone,
               address = :address,
               membership_tier = :membershipTier,
               loyalty_points = :points
           WHERE customer_id = :customerId"""
    )
    fun updateCustomer(
        customerId: Int,
        name: String,
        phone: String,
        address: String,
        membershipTier: String,
        points: Int
    ): Int

    @Query("UPDATE customers SET total_bookings = total_bookings + 1 WHERE customer_id = :customerId")
    fun incrementTotalBookings(customerId: Int)

    @Query("UPDATE customers SET loyalty_points = loyalty_points + :points WHERE customer_id = :customerId")
    fun addLoyaltyPointsById(customerId: Int, points: Int)

    @Query("UPDATE customers SET loyalty_points = loyalty_points + :points WHERE full_name LIKE :namePattern")
    fun addLoyaltyPointsByName(namePattern: String, points: Int)
}

// ---- 4. Pet & Health Record Room DAO ----

@Dao
interface PetRoomDao {

    @Query(
        """SELECT p.pet_id, p.customer_id, c.full_name, c.phone, p.pet_name, p.species, p.breed,
                  p.age, p.weight_kg, p.status, p.current_room_code, p.allergy_warning,
                  p.diet_notes, p.vaccination_status, p.temperature, p.deworming_date, p.doctor_name
           FROM pets p
           LEFT JOIN customers c ON p.customer_id = c.customer_id
           ORDER BY p.pet_id ASC"""
    )
    fun getAllPetsWithOwners(): List<PetWithOwnerTuple>

    @Query("SELECT pet_name, breed FROM pets WHERE customer_id = :customerId ORDER BY pet_id ASC")
    fun getPetSummariesByCustomerId(customerId: Int): List<PetSummaryTuple>

    @Insert
    fun insertPet(pet: PetEntity): Long

    @Query(
        """UPDATE pets
           SET status = 'Đang lưu trú',
               current_room_code = :roomCode,
               breed = CASE WHEN :breed != '' THEN :breed ELSE breed END,
               weight_kg = CASE WHEN :weightKg > 0 THEN :weightKg ELSE weight_kg END,
               diet_notes = CASE WHEN :dietNotes != '' THEN :dietNotes ELSE diet_notes END,
               allergy_warning = CASE WHEN :allergyWarning IS NOT NULL AND :allergyWarning != '' THEN :allergyWarning ELSE allergy_warning END
           WHERE pet_id = :petId"""
    )
    fun updatePetOnCheckIn(
        petId: Int,
        roomCode: String,
        breed: String,
        weightKg: Double,
        dietNotes: String,
        allergyWarning: String?
    ): Int

    @Query(
        """UPDATE pets
           SET weight_kg = :weightKg,
               temperature = :temperature,
               deworming_date = :dewormingDate,
               allergy_warning = :allergyWarning,
               diet_notes = :dietNotes
           WHERE pet_id = :petId"""
    )
    fun updatePetHealthProfile(
        petId: Int,
        weightKg: Double,
        temperature: String,
        dewormingDate: String,
        allergyWarning: String?,
        dietNotes: String?
    ): Int

    @Query("UPDATE pets SET status = :status, current_room_code = :currentRoomCode WHERE pet_id = :petId")
    fun updatePetStatus(petId: Int, status: String, currentRoomCode: String?): Int

    @Query("UPDATE pets SET status = 'Ngoại trú', current_room_code = NULL WHERE pet_name = :petName")
    fun updatePetCheckoutByName(petName: String): Int

    @Query("SELECT * FROM pet_health_records WHERE pet_id = :petId ORDER BY record_id DESC")
    fun getHealthRecords(petId: Int): List<PetHealthRecordEntity>

    @Insert
    fun insertHealthRecord(record: PetHealthRecordEntity): Long
}

// ---- 5. Booking & Services Room DAO ----

@Dao
interface BookingRoomDao {

    @Query(
        """SELECT b.booking_id, b.customer_id, b.customer_name, b.customer_phone, b.pet_id, b.pet_name,
                  b.room_code, r.room_type, b.check_in_date, b.check_out_date, b.days_count,
                  b.nights_count, b.room_price_snapshot, b.room_total, b.service_total, b.grand_total, b.status
           FROM bookings b
           LEFT JOIN rooms r ON b.room_code = r.room_code
           ORDER BY b.ROWID DESC"""
    )
    fun getAllBookings(): List<BookingWithRoomTypeTuple>

    @Query(
        """SELECT b.booking_id, b.customer_id, b.customer_name, b.customer_phone, b.pet_id, b.pet_name,
                  b.room_code, r.room_type, b.check_in_date, b.check_out_date, b.days_count,
                  b.nights_count, b.room_price_snapshot, b.room_total, b.service_total, b.grand_total, b.status
           FROM bookings b
           LEFT JOIN rooms r ON b.room_code = r.room_code
           WHERE b.room_code = :roomCode AND b.status = 'CHECKED_IN'
           ORDER BY b.ROWID DESC
           LIMIT 1"""
    )
    fun getActiveBookingForRoom(roomCode: String): BookingWithRoomTypeTuple?

    @Query(
        """SELECT b.booking_id, b.customer_id, b.customer_name, b.customer_phone, b.pet_id, b.pet_name,
                  b.room_code, r.room_type, b.check_in_date, b.check_out_date, b.days_count,
                  b.nights_count, b.room_price_snapshot, b.room_total, b.service_total, b.grand_total, b.status
           FROM bookings b
           LEFT JOIN rooms r ON b.room_code = r.room_code
           WHERE b.booking_id = :bookingId
           LIMIT 1"""
    )
    fun getBookingById(bookingId: String): BookingWithRoomTypeTuple?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertBooking(booking: BookingEntity): Long

    @Query(
        """UPDATE bookings
           SET customer_id = :customerId,
               customer_name = :customerName,
               customer_phone = :customerPhone,
               pet_id = COALESCE(:petId, pet_id),
               pet_name = :petName,
               room_id = :roomId,
               room_code = :roomCode,
               days_count = :daysCount,
               nights_count = :nightsCount,
               room_price_snapshot = :roomPriceSnapshot,
               room_total = :roomTotal,
               service_total = :serviceTotal,
               grand_total = :grandTotal,
               status = 'CHECKED_IN'
           WHERE booking_id = :bookingId"""
    )
    fun convertBookingToCheckedIn(
        bookingId: String,
        customerId: Int,
        customerName: String,
        customerPhone: String,
        petId: Int?,
        petName: String,
        roomId: Int,
        roomCode: String,
        daysCount: Int,
        nightsCount: Int,
        roomPriceSnapshot: Long,
        roomTotal: Long,
        serviceTotal: Long,
        grandTotal: Long
    ): Int

    @Query("UPDATE bookings SET status = :status WHERE booking_id = :bookingId")
    fun updateBookingStatus(bookingId: String, status: String): Int

    @Query("UPDATE bookings SET service_total = :serviceTotal, grand_total = :grandTotal WHERE booking_id = :bookingId")
    fun updateBookingTotals(bookingId: String, serviceTotal: Long, grandTotal: Long): Int

    @Query("UPDATE bookings SET service_total = :serviceTotal, grand_total = :grandTotal, status = 'CHECKED_OUT' WHERE booking_id = :bookingId")
    fun markBookingCheckedOut(bookingId: String, serviceTotal: Long, grandTotal: Long): Int

    // Services Catalog
    @Query("SELECT * FROM services WHERE is_active = 1 ORDER BY service_id ASC")
    fun getAllActiveServices(): List<ServiceEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertService(service: ServiceEntity): Long

    @Query("UPDATE services SET service_name = :newName, unit_price = :newPrice WHERE service_id = :serviceId")
    fun updateServicePrice(serviceId: Int, newName: String, newPrice: Long): Int

    // Booking Services (In-stay Add-ons)
    @Query("SELECT * FROM booking_services WHERE booking_id = :bookingId ORDER BY booking_service_id ASC")
    fun getBookingServices(bookingId: String): List<BookingServiceEntity>

    @Insert
    fun insertBookingService(item: BookingServiceEntity): Long

    @Query("UPDATE booking_services SET status = :newStatus WHERE booking_service_id = :bookingServiceId")
    fun updateBookingServiceStatus(bookingServiceId: Int, newStatus: String): Int
}

// ---- 6. Invoice Room DAO ----

@Dao
interface InvoiceRoomDao {

    @Query("SELECT * FROM invoices ORDER BY invoice_id DESC")
    fun getAllInvoices(): List<InvoiceEntity>

    @Query("SELECT * FROM invoices WHERE booking_id = :bookingId LIMIT 1")
    fun getInvoiceByBookingId(bookingId: String): InvoiceEntity?

    @Query("SELECT COALESCE(SUM(grand_total), 0) FROM invoices")
    fun getTotalRevenue(): Long

    @Query("SELECT COALESCE(SUM(room_total), 0) FROM invoices")
    fun getTotalRoomRevenue(): Long

    @Query("SELECT COALESCE(SUM(service_total), 0) FROM invoices")
    fun getTotalServiceRevenue(): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertInvoice(invoice: InvoiceEntity): Long
}

// ---- 7. Inventory Room DAO ----

@Dao
interface InventoryRoomDao {

    @Query("SELECT * FROM inventory_items ORDER BY is_warning DESC, item_id ASC")
    fun getAllInventoryItems(): List<InventoryItemEntity>

    @Query("SELECT * FROM inventory_items WHERE item_id = :itemId LIMIT 1")
    fun getInventoryItemById(itemId: Int): InventoryItemEntity?

    @Insert
    fun insertInventoryItem(item: InventoryItemEntity): Long

    @Query("UPDATE inventory_items SET stock = :stock, is_warning = :isWarning, warning_text = :warningText WHERE item_id = :itemId")
    fun updateInventoryStock(itemId: Int, stock: Int, isWarning: Int, warningText: String?): Int

    @Insert
    fun insertInventoryTransaction(tx: InventoryTransactionEntity): Long
}

// ---- 8. Smart Care Plan & Care Log Room DAO ----

@Dao
interface CareRoomDao {

    @Query("SELECT * FROM care_plan_items WHERE booking_id = :bookingId ORDER BY scheduled_time ASC")
    fun getCarePlanItems(bookingId: String): List<CarePlanItemEntity>

    @Insert
    fun insertCarePlanItem(item: CarePlanItemEntity): Long

    @Query("UPDATE care_plan_items SET status = :newStatus, performed_by = :performedBy WHERE care_plan_item_id = :itemId")
    fun updateCarePlanStatus(itemId: Int, newStatus: String, performedBy: String): Int

    @Query("SELECT COUNT(*) FROM care_plan_items WHERE status != 'COMPLETED'")
    fun getPendingCarePlanCount(): Int

    @Query("SELECT * FROM care_logs WHERE booking_id = :bookingId ORDER BY log_id DESC")
    fun getCareLogs(bookingId: String): List<CareLogEntity>

    @Insert
    fun insertCareLog(log: CareLogEntity): Long
}
