package com.ute.pawsin.database.room.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ute.pawsin.model.RoomStatus

// 1. Employees
@Entity(
    tableName = "employees",
    indices = [Index(value = ["username"], unique = true)]
)
data class EmployeeEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "employee_id")
    val employeeId: Int = 0,
    @ColumnInfo(name = "username")
    val username: String,
    @ColumnInfo(name = "password_hash")
    val passwordHash: String,
    @ColumnInfo(name = "display_name")
    val displayName: String,
    @ColumnInfo(name = "role")
    val role: String,
    @ColumnInfo(name = "is_active")
    val isActive: Int = 1
)

// 2. Shifts
@Entity(
    tableName = "shifts",
    foreignKeys = [
        ForeignKey(
            entity = EmployeeEntity::class,
            parentColumns = ["employee_id"],
            childColumns = ["employee_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["employee_id"])]
)
data class ShiftEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "shift_id")
    val shiftId: Int = 0,
    @ColumnInfo(name = "employee_id")
    val employeeId: Int? = null,
    @ColumnInfo(name = "shift_name")
    val shiftName: String,
    @ColumnInfo(name = "branch_name")
    val branchName: String,
    @ColumnInfo(name = "started_at")
    val startedAt: String,
    @ColumnInfo(name = "ended_at")
    val endedAt: String? = null,
    @ColumnInfo(name = "total_revenue")
    val totalRevenue: Long = 0L
)

// 3. Customers
@Entity(
    tableName = "customers",
    indices = [Index(value = ["phone"], unique = true)]
)
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "customer_id")
    val customerId: Int = 0,
    @ColumnInfo(name = "full_name")
    val fullName: String,
    @ColumnInfo(name = "phone")
    val phone: String,
    @ColumnInfo(name = "address")
    val address: String? = null,
    @ColumnInfo(name = "membership_tier")
    val membershipTier: String = "Mới",
    @ColumnInfo(name = "loyalty_points")
    val loyaltyPoints: Int = 0,
    @ColumnInfo(name = "total_bookings")
    val totalBookings: Int = 0,
    @ColumnInfo(name = "notes")
    val notes: String? = null,
    @ColumnInfo(name = "created_at")
    val createdAt: String
)

// 4. Pets
@Entity(
    tableName = "pets",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["customer_id"],
            childColumns = ["customer_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["customer_id"])]
)
data class PetEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "pet_id")
    val petId: Int = 0,
    @ColumnInfo(name = "customer_id")
    val customerId: Int,
    @ColumnInfo(name = "pet_name")
    val petName: String,
    @ColumnInfo(name = "species")
    val species: String,
    @ColumnInfo(name = "breed")
    val breed: String? = null,
    @ColumnInfo(name = "age")
    val age: String? = null,
    @ColumnInfo(name = "weight_kg")
    val weightKg: Double = 0.0,
    @ColumnInfo(name = "status")
    val status: String = "Ngoại trú",
    @ColumnInfo(name = "current_room_code")
    val currentRoomCode: String? = null,
    @ColumnInfo(name = "health_notes")
    val healthNotes: String? = null,
    @ColumnInfo(name = "allergy_warning")
    val allergyWarning: String? = null,
    @ColumnInfo(name = "diet_notes")
    val dietNotes: String? = null,
    @ColumnInfo(name = "vaccination_status")
    val vaccinationStatus: String = "Đủ",
    @ColumnInfo(name = "temperature")
    val temperature: String = "38.5°C",
    @ColumnInfo(name = "deworming_date")
    val dewormingDate: String? = null,
    @ColumnInfo(name = "doctor_name")
    val doctorName: String = "Dr. Lê Văn An"
)

// 5. Pet Health Records
@Entity(
    tableName = "pet_health_records",
    foreignKeys = [
        ForeignKey(
            entity = PetEntity::class,
            parentColumns = ["pet_id"],
            childColumns = ["pet_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["pet_id"])]
)
data class PetHealthRecordEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "record_id")
    val recordId: Int = 0,
    @ColumnInfo(name = "pet_id")
    val petId: Int,
    @ColumnInfo(name = "record_type")
    val recordType: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "detail")
    val detail: String? = null,
    @ColumnInfo(name = "recorded_date")
    val recordedDate: String,
    @ColumnInfo(name = "expiration_date")
    val expirationDate: String? = null,
    @ColumnInfo(name = "doctor_name")
    val doctorName: String? = null,
    @ColumnInfo(name = "is_valid")
    val isValid: Int = 1
)

// 6. Rooms
@Entity(
    tableName = "rooms",
    indices = [Index(value = ["room_code"], unique = true)]
)
data class RoomEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "room_id")
    val roomId: Int = 0,
    @ColumnInfo(name = "room_code")
    val roomCode: String,
    @ColumnInfo(name = "room_type")
    val roomType: String,
    @ColumnInfo(name = "price_per_day")
    val pricePerDay: Long,
    @ColumnInfo(name = "status")
    val status: RoomStatus = RoomStatus.AVAILABLE,
    @ColumnInfo(name = "current_customer_name")
    val currentCustomerName: String? = null,
    @ColumnInfo(name = "current_pet_name")
    val currentPetName: String? = null,
    @ColumnInfo(name = "notice")
    val notice: String? = null,
    @ColumnInfo(name = "floor")
    val floor: String = "Tầng 1 (Khu VIP)",
    @ColumnInfo(name = "is_active")
    val isActive: Int = 1
)

// 7. Services
@Entity(
    tableName = "services",
    indices = [Index(value = ["service_name"], unique = true)]
)
data class ServiceEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "service_id")
    val serviceId: Int = 0,
    @ColumnInfo(name = "service_name")
    val serviceName: String,
    @ColumnInfo(name = "category")
    val category: String,
    @ColumnInfo(name = "unit_price")
    val unitPrice: Long,
    @ColumnInfo(name = "description")
    val description: String? = null,
    @ColumnInfo(name = "is_active")
    val isActive: Int = 1
)

// 8. Bookings
@Entity(
    tableName = "bookings",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["customer_id"],
            childColumns = ["customer_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = PetEntity::class,
            parentColumns = ["pet_id"],
            childColumns = ["pet_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = RoomEntity::class,
            parentColumns = ["room_id"],
            childColumns = ["room_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["customer_id"]),
        Index(value = ["pet_id"]),
        Index(value = ["room_id"]),
        Index(value = ["room_code"])
    ]
)
data class BookingEntity(
    @PrimaryKey
    @ColumnInfo(name = "booking_id")
    val bookingId: String,
    @ColumnInfo(name = "customer_id")
    val customerId: Int? = null,
    @ColumnInfo(name = "customer_name")
    val customerName: String,
    @ColumnInfo(name = "customer_phone")
    val customerPhone: String? = null,
    @ColumnInfo(name = "pet_id")
    val petId: Int? = null,
    @ColumnInfo(name = "pet_name")
    val petName: String,
    @ColumnInfo(name = "room_id")
    val roomId: Int? = null,
    @ColumnInfo(name = "room_code")
    val roomCode: String,
    @ColumnInfo(name = "check_in_date")
    val checkInDate: String,
    @ColumnInfo(name = "check_out_date")
    val checkOutDate: String,
    @ColumnInfo(name = "days_count")
    val daysCount: Int = 1,
    @ColumnInfo(name = "nights_count")
    val nightsCount: Int = 1,
    @ColumnInfo(name = "room_price_snapshot")
    val roomPriceSnapshot: Long,
    @ColumnInfo(name = "room_total")
    val roomTotal: Long,
    @ColumnInfo(name = "service_total")
    val serviceTotal: Long = 0L,
    @ColumnInfo(name = "grand_total")
    val grandTotal: Long,
    @ColumnInfo(name = "status")
    val status: String = "RESERVED",
    @ColumnInfo(name = "created_at")
    val createdAt: String
)

// 9. Booking Services
@Entity(
    tableName = "booking_services",
    foreignKeys = [
        ForeignKey(
            entity = BookingEntity::class,
            parentColumns = ["booking_id"],
            childColumns = ["booking_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ServiceEntity::class,
            parentColumns = ["service_id"],
            childColumns = ["service_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["booking_id"]),
        Index(value = ["service_id"])
    ]
)
data class BookingServiceEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "booking_service_id")
    val bookingServiceId: Int = 0,
    @ColumnInfo(name = "booking_id")
    val bookingId: String,
    @ColumnInfo(name = "service_id")
    val serviceId: Int? = null,
    @ColumnInfo(name = "service_name")
    val serviceName: String,
    @ColumnInfo(name = "quantity")
    val quantity: Int = 1,
    @ColumnInfo(name = "unit_price_snapshot")
    val unitPriceSnapshot: Long,
    @ColumnInfo(name = "total_price")
    val totalPrice: Long,
    @ColumnInfo(name = "status")
    val status: String = "COMPLETED"
)

// 10. Care Plan Items
@Entity(
    tableName = "care_plan_items",
    foreignKeys = [
        ForeignKey(
            entity = BookingEntity::class,
            parentColumns = ["booking_id"],
            childColumns = ["booking_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["booking_id"])]
)
data class CarePlanItemEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "care_plan_item_id")
    val carePlanItemId: Int = 0,
    @ColumnInfo(name = "booking_id")
    val bookingId: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "note")
    val note: String? = null,
    @ColumnInfo(name = "scheduled_time")
    val scheduledTime: String,
    @ColumnInfo(name = "status")
    val status: String = "PENDING",
    @ColumnInfo(name = "performed_by")
    val performedBy: String? = null
)

// 11. Care Logs
@Entity(
    tableName = "care_logs",
    foreignKeys = [
        ForeignKey(
            entity = BookingEntity::class,
            parentColumns = ["booking_id"],
            childColumns = ["booking_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = EmployeeEntity::class,
            parentColumns = ["employee_id"],
            childColumns = ["employee_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = CarePlanItemEntity::class,
            parentColumns = ["care_plan_item_id"],
            childColumns = ["care_plan_item_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["booking_id"]),
        Index(value = ["employee_id"]),
        Index(value = ["care_plan_item_id"])
    ]
)
data class CareLogEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "log_id")
    val logId: Int = 0,
    @ColumnInfo(name = "booking_id")
    val bookingId: String? = null,
    @ColumnInfo(name = "employee_id")
    val employeeId: Int? = null,
    @ColumnInfo(name = "care_plan_item_id")
    val carePlanItemId: Int? = null,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "description")
    val description: String? = null,
    @ColumnInfo(name = "time")
    val time: String,
    @ColumnInfo(name = "is_completed")
    val isCompleted: Int = 1,
    @ColumnInfo(name = "recorded_at")
    val recordedAt: String
)

// 12. Invoices (UNIQUE booking_id enforces checkout idempotency)
@Entity(
    tableName = "invoices",
    foreignKeys = [
        ForeignKey(
            entity = BookingEntity::class,
            parentColumns = ["booking_id"],
            childColumns = ["booking_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["booking_id"], unique = true),
        Index(value = ["invoice_code"], unique = true)
    ]
)
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "invoice_id")
    val invoiceId: Long = 0L,
    @ColumnInfo(name = "booking_id")
    val bookingId: String,
    @ColumnInfo(name = "invoice_code")
    val invoiceCode: String,
    @ColumnInfo(name = "customer_name")
    val customerName: String,
    @ColumnInfo(name = "pet_name")
    val petName: String,
    @ColumnInfo(name = "room_code")
    val roomCode: String,
    @ColumnInfo(name = "billed_days")
    val billedDays: Int = 1,
    @ColumnInfo(name = "room_total")
    val roomTotal: Long,
    @ColumnInfo(name = "service_total")
    val serviceTotal: Long = 0L,
    @ColumnInfo(name = "discount_amount")
    val discountAmount: Long = 0L,
    @ColumnInfo(name = "grand_total")
    val grandTotal: Long,
    @ColumnInfo(name = "payment_method")
    val paymentMethod: String,
    @ColumnInfo(name = "issued_by")
    val issuedBy: String,
    @ColumnInfo(name = "paid_at")
    val paidAt: String
)

// 13. Inventory Items
@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "item_id")
    val itemId: Int = 0,
    @ColumnInfo(name = "item_name")
    val itemName: String,
    @ColumnInfo(name = "category")
    val category: String,
    @ColumnInfo(name = "spec")
    val spec: String? = null,
    @ColumnInfo(name = "price")
    val price: Long = 0L,
    @ColumnInfo(name = "stock")
    val stock: Int,
    @ColumnInfo(name = "unit")
    val unit: String,
    @ColumnInfo(name = "min_threshold")
    val minThreshold: Int = 5,
    @ColumnInfo(name = "is_warning")
    val isWarning: Int = 0,
    @ColumnInfo(name = "warning_text")
    val warningText: String? = null
)

// 14. Inventory Transactions
@Entity(
    tableName = "inventory_transactions",
    foreignKeys = [
        ForeignKey(
            entity = InventoryItemEntity::class,
            parentColumns = ["item_id"],
            childColumns = ["item_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = EmployeeEntity::class,
            parentColumns = ["employee_id"],
            childColumns = ["employee_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["item_id"]),
        Index(value = ["employee_id"])
    ]
)
data class InventoryTransactionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "transaction_id")
    val transactionId: Int = 0,
    @ColumnInfo(name = "item_id")
    val itemId: Int,
    @ColumnInfo(name = "employee_id")
    val employeeId: Int? = null,
    @ColumnInfo(name = "transaction_type")
    val transactionType: String,
    @ColumnInfo(name = "quantity")
    val quantity: Int,
    @ColumnInfo(name = "reason")
    val reason: String? = null,
    @ColumnInfo(name = "recorded_at")
    val recordedAt: String
)

// 15. Room Cleaning Logs
@Entity(
    tableName = "room_cleaning_logs",
    foreignKeys = [
        ForeignKey(
            entity = RoomEntity::class,
            parentColumns = ["room_id"],
            childColumns = ["room_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = EmployeeEntity::class,
            parentColumns = ["employee_id"],
            childColumns = ["employee_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["room_id"]),
        Index(value = ["employee_id"])
    ]
)
data class RoomCleaningLogEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "cleaning_id")
    val cleaningId: Int = 0,
    @ColumnInfo(name = "room_id")
    val roomId: Int,
    @ColumnInfo(name = "room_code")
    val roomCode: String,
    @ColumnInfo(name = "employee_id")
    val employeeId: Int? = null,
    @ColumnInfo(name = "employee_name")
    val employeeName: String? = null,
    @ColumnInfo(name = "started_at")
    val startedAt: String,
    @ColumnInfo(name = "finished_at")
    val finishedAt: String? = null,
    @ColumnInfo(name = "notes")
    val notes: String? = null
)
