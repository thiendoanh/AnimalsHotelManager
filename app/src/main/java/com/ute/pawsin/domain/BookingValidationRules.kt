package com.ute.pawsin.domain

import com.ute.pawsin.model.RoomStatus
import java.text.SimpleDateFormat
import java.util.Locale

object BookingValidationRules {
    fun isValidOwnerName(name: String): Boolean {
        val clean = name.trim()
        return clean.length in 2..50
    }

    fun isValidPetName(name: String): Boolean {
        val clean = name.trim()
        return clean.length in 1..40
    }

    fun isValidStayDays(days: Int): Boolean {
        return days in 1..30
    }

    fun isValidVietnamesePhone(phone: String): Boolean {
        val digits = phone.replace(Regex("[^0-9]"), "")
        return digits.length in 9..11 && digits.startsWith("0")
    }

    fun isValidPetWeight(weightKg: Double?): Boolean {
        return weightKg != null && weightKg in 0.1..100.0
    }

    fun validateHoSoLuuTru(
        tenChuNuoi: String,
        soDienThoai: String,
        tenThuCung: String,
        canNangKg: Double?,
        soNgayLuuTru: Int,
        daXacNhanDiUng: Boolean
    ): Pair<String, String>? {
        if (!isValidOwnerName(tenChuNuoi)) {
            return "ownerName" to "Tên chủ nuôi phải từ 2 đến 50 ký tự"
        }
        if (!isValidVietnamesePhone(soDienThoai)) {
            return "phone" to "Số điện thoại phải bắt đầu bằng số 0 và có 9–11 chữ số"
        }
        if (!isValidPetName(tenThuCung)) {
            return "petName" to "Tên thú cưng không được để trống (tối đa 40 ký tự)"
        }
        if (!isValidPetWeight(canNangKg)) {
            return "weight" to "Cân nặng hợp lệ từ 0.1 đến 100 kg"
        }
        if (!isValidStayDays(soNgayLuuTru)) {
            return "days" to "Số ngày lưu trú phải từ 1 đến 30 ngày"
        }
        if (!daXacNhanDiUng) {
            return "allergyConfirm" to "Vui lòng tích xác nhận đã đối chiếu dị ứng & tiêm ngừa với chủ nuôi"
        }
        return null
    }

    fun validateBookingProfile(
        ownerName: String?,
        ownerPhone: String?,
        petName: String?,
        roomCode: String?,
        nightsCount: Int
    ): String? {
        if (ownerName.isNullOrBlank() || !isValidOwnerName(ownerName)) {
            return "Chủ nuôi không hợp lệ hoặc bị trống"
        }
        if (ownerPhone.isNullOrBlank() || !isValidVietnamesePhone(ownerPhone)) {
            return "Số điện thoại chủ nuôi không hợp lệ"
        }
        if (petName.isNullOrBlank() || !isValidPetName(petName)) {
            return "Tên thú cưng không được để trống"
        }
        if (roomCode.isNullOrBlank()) {
            return "Vui lòng chọn phòng lưu trú"
        }
        if (!isValidStayDays(nightsCount)) {
            return "Số đêm lưu trú phải từ 1 đến 30 đêm"
        }
        return null
    }

    fun getLoyaltyDiscountPercent(membershipTier: String): Int {
        return when {
            membershipTier.contains("VIP", ignoreCase = true) -> 10
            membershipTier.contains("Bạc", ignoreCase = true) -> 5
            else -> 0
        }
    }

    fun calculateCheckoutSummary(
        roomPriceSnapshot: Long,
        daysCount: Int,
        completedServiceTotal: Long,
        membershipTier: String,
        applyLoyaltyDiscount: Boolean = true
    ): Triple<Long, Long, Long> {
        val roomTotal = roomPriceSnapshot * daysCount.coerceAtLeast(1)
        val subtotal = roomTotal + completedServiceTotal.coerceAtLeast(0L)
        val discountPct = if (applyLoyaltyDiscount) getLoyaltyDiscountPercent(membershipTier) else 0
        val discount = (subtotal * discountPct) / 100L
        val grandTotal = (subtotal - discount).coerceAtLeast(0L)
        return Triple(roomTotal, discount, grandTotal)
    }

    fun intervalsOverlap(start1: String, end1: String, start2: String, end2: String): Boolean {
        val s1 = parseDateMillis(start1) ?: return false
        val e1 = parseDateMillis(end1) ?: return false
        val s2 = parseDateMillis(start2) ?: return false
        val e2 = parseDateMillis(end2) ?: return false
        return s1 < e2 && e1 > s2
    }

    fun canRoomAcceptNewBooking(status: RoomStatus): Boolean {
        return status != RoomStatus.MAINTENANCE
    }

    fun canRoomCheckInNow(status: RoomStatus): Boolean {
        return status == RoomStatus.AVAILABLE
    }

    fun isValidRoomTransition(from: RoomStatus, to: RoomStatus): Boolean {
        return when (from) {
            RoomStatus.AVAILABLE -> to == RoomStatus.OCCUPIED || to == RoomStatus.MAINTENANCE
            RoomStatus.OCCUPIED -> to == RoomStatus.CLEANING
            RoomStatus.CLEANING -> to == RoomStatus.AVAILABLE || to == RoomStatus.MAINTENANCE
            RoomStatus.MAINTENANCE -> to == RoomStatus.AVAILABLE
        }
    }

    private fun parseDateMillis(dateStr: String): Long? {
        val clean = dateStr.substringBefore("•").trim().substringBefore(" ").trim()
        val formats = listOf("dd/MM/yyyy", "yyyy-MM-dd")
        for (pattern in formats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US)
                sdf.isLenient = false
                val parsed = sdf.parse(clean)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {}
        }
        return null
    }
}
