package com.ute.pawsin.domain

object StayStatusManager {
    const val STATUS_PENDING = "RESERVED"       // Chờ xác nhận
    const val STATUS_STAYING = "CHECKED_IN"     // Đang lưu trú
    const val STATUS_RETURNED = "CHECKED_OUT"   // Đã trả thú cưng

    val allOptions: List<Pair<String, String>> = listOf(
        STATUS_PENDING to "Chờ xác nhận",
        STATUS_STAYING to "Đang lưu trú",
        STATUS_RETURNED to "Đã trả thú cưng"
    )

    fun isSupportedStatus(rawStatus: String): Boolean {
        return rawStatus == STATUS_PENDING ||
                rawStatus == STATUS_STAYING ||
                rawStatus == STATUS_RETURNED
    }

    fun toDisplayLabel(rawStatus: String): String = when (rawStatus) {
        STATUS_PENDING -> "Chờ xác nhận"
        STATUS_STAYING -> "Đang lưu trú"
        STATUS_RETURNED -> "Đã trả thú cưng"
        "CANCELLED" -> "Đã hủy"
        else -> rawStatus
    }

    fun toPetStatusLabel(rawStatus: String): String = when (rawStatus) {
        STATUS_PENDING -> "Chờ xác nhận"
        STATUS_STAYING -> "Đang lưu trú"
        STATUS_RETURNED -> "Đã trả thú cưng"
        else -> "Ngoại trú"
    }
}