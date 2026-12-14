package com.ute.pawsin.model

enum class RoomStatus {
    AVAILABLE,    // Trống
    OCCUPIED,     // Có khách
    CLEANING,     // Chờ dọn dẹp & khử trùng
    MAINTENANCE   // Bảo trì
}

data class Employee(
    val id: Int,
    val username: String,
    val displayName: String,
    val role: String, // ADMIN / RECEPTIONIST / CAREGIVER
    val isActive: Boolean = true
)

data class Room(
    val id: Int,
    val code: String,
    val typeName: String,
    val pricePerDay: Long,
    var status: RoomStatus,
    var currentCustomerName: String? = null,
    var currentPetName: String? = null,
    var notice: String? = null,
    val floor: String = "Tầng 1 (Khu VIP)"
)

data class Pet(
    val id: Int,
    val customerId: Int,
    val customerName: String,
    val customerPhone: String,
    val name: String,
    val species: String, // Chó / Mèo
    val breed: String,
    val age: String,
    val weightKg: Double,
    var status: String, // Đang lưu trú / Ngoại trú / Đặt trước
    var currentRoomCode: String? = null,
    val allergyWarning: String? = null,
    val dietNotes: String? = null,
    val vaccinationStatus: String = "Đủ",
    val temperature: String = "38.6°C",
    val dewormingDate: String = "15/09",
    val doctorName: String = "Dr. Lê Văn An"
)

data class PetHealthRecord(
    val id: Int,
    val petId: Int,
    val recordType: String, // VACCINE / DEWORM / CHECKUP
    val title: String,
    val detail: String,
    val recordedDate: String,
    val expirationDate: String,
    val doctorName: String,
    val isValid: Boolean
)

data class Customer(
    val id: Int,
    val name: String,
    val phone: String,
    val membershipTier: String, // VIP Vàng / Hội Viên Bạc / Mới
    val points: Int,
    val totalBookings: Int,
    val joinedDate: String,
    val petsList: List<String>,
    val address: String = ""
)

data class ServiceItem(
    val id: Int,
    val name: String,
    val category: String,
    val unitPrice: Long,
    val description: String = ""
)

data class BookingServiceItem(
    val id: Int,
    val bookingId: String,
    val serviceId: Int?,
    val serviceName: String,
    val quantity: Int,
    val unitPrice: Long,
    val totalPrice: Long,
    var status: String // PENDING / COMPLETED / CANCELLED
)

data class Booking(
    val id: String,
    val customerName: String,
    val customerPhone: String,
    val petName: String,
    val roomCode: String,
    val roomType: String,
    val checkInDate: String,
    val checkOutDate: String,
    val daysCount: Int,
    val nightsCount: Int,
    val roomPriceTotal: Long,
    val servicesTotal: Long,
    val grandTotal: Long,
    var status: String, // CHECKED_IN / RESERVED / CHECKED_OUT / CANCELLED
    val servicesList: List<String> = emptyList(),
    val customerId: Int? = null,
    val petId: Int? = null,
    val roomPriceSnapshot: Long = 200000L
)

data class CarePlanItem(
    val id: Int,
    val bookingId: String,
    val title: String,
    val note: String,
    val scheduledTime: String,
    var status: String, // COMPLETED (Đã xong), IN_PROGRESS (Đang làm), PENDING (Chưa làm)
    val performedBy: String? = "Hoàng Minh"
)

data class CareLog(
    val id: Int,
    val title: String,
    val description: String,
    val time: String,
    val isCompleted: Boolean = true
)

data class InventoryItem(
    val id: Int,
    val name: String,
    val category: String, // Thức ăn hạt / Spa & Tắm / Snack / Vật tư
    val spec: String,
    val price: Long,
    val stock: Int,
    val unit: String,
    val isWarning: Boolean = false,
    val warningText: String? = null,
    val minThreshold: Int = 5
)

data class ShiftInfo(
    val staffName: String = "Hoàng Minh (NV01)",
    val shiftName: String = "Ca Sáng (07:00 - 15:00)",
    val branchName: String = "PawsInn Quận 1 – Cơ sở Thảo Điền",
    val revenue: Long = 1850000
)
