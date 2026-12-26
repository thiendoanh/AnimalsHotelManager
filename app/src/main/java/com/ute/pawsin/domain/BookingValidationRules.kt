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

    fun isValidVietnamesePhone(phone: String): Boolean {
        val digits = phone.replace(Regex("[^0-9]"), "")
        return digits.length in 9..11 && digits.startsWith("0")
    }

    fun isValidPetWeight(weightKg: Double?): Boolean {
        return weightKg != null && weightKg in 0.1..100.0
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
