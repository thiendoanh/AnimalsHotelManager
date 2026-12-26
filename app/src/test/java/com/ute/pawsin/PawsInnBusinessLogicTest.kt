package com.ute.pawsin

import com.ute.pawsin.database.room.PawsInnConverters
import com.ute.pawsin.database.room.PawsInnRoomDatabase
import com.ute.pawsin.domain.BookingValidationRules
import com.ute.pawsin.domain.StayStatusManager
import com.ute.pawsin.model.RoomStatus
import com.ute.pawsin.ui.MediaHelper
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PawsInnBusinessLogicTest {

    @Test
    fun testPhoneValidation() {
        assertTrue(BookingValidationRules.isValidVietnamesePhone("0912 345 678"))
        assertTrue(BookingValidationRules.isValidVietnamesePhone("0988567890"))
        assertFalse(BookingValidationRules.isValidVietnamesePhone("12345"))
        assertFalse(BookingValidationRules.isValidVietnamesePhone("9988567890"))
    }

    @Test
    fun testPetWeightValidation() {
        assertTrue(BookingValidationRules.isValidPetWeight(12.4))
        assertTrue(BookingValidationRules.isValidPetWeight(0.5))
        assertFalse(BookingValidationRules.isValidPetWeight(0.0))
        assertFalse(BookingValidationRules.isValidPetWeight(-3.0))
        assertFalse(BookingValidationRules.isValidPetWeight(150.0))
        assertFalse(BookingValidationRules.isValidPetWeight(null))
    }

    @Test
    fun testBookingDateOverlapDetection() {
        // Overlapping ranges
        assertTrue(
            BookingValidationRules.intervalsOverlap(
                "14/10/2026 • 09:00", "16/10/2026 • 17:00",
                "15/10/2026 • 10:00", "18/10/2026 • 17:00"
            )
        )
        // Back-to-back non-overlapping (checkout 16/10, next checkin 16/10)
        assertFalse(
            BookingValidationRules.intervalsOverlap(
                "14/10/2026 • 09:00", "16/10/2026 • 17:00",
                "16/10/2026 • 18:00", "18/10/2026 • 17:00"
            )
        )
        // Completely separate ranges
        assertFalse(
            BookingValidationRules.intervalsOverlap(
                "11/10/2026", "13/10/2026",
                "18/10/2026", "20/10/2026"
            )
        )
    }

    @Test
    fun testCheckoutBillingWithVipAndSilverDiscounts() {
        // VIP Vàng: 10% off (400,000 room + 250,000 spa = 650,000 -> -65,000 -> 585,000)
        val (roomVip, discVip, grandVip) = BookingValidationRules.calculateCheckoutSummary(
            roomPriceSnapshot = 200_000L,
            daysCount = 2,
            completedServiceTotal = 250_000L,
            membershipTier = "VIP Vàng",
            applyLoyaltyDiscount = true
        )
        assertEquals(400_000L, roomVip)
        assertEquals(65_000L, discVip)
        assertEquals(585_000L, grandVip)

        // Hội Viên Bạc: 5% off (500,000 + 100,000 = 600,000 -> -30,000 -> 570,000)
        val (_, discSilver, grandSilver) = BookingValidationRules.calculateCheckoutSummary(
            roomPriceSnapshot = 250_000L,
            daysCount = 2,
            completedServiceTotal = 100_000L,
            membershipTier = "Hội Viên Bạc",
            applyLoyaltyDiscount = true
        )
        assertEquals(30_000L, discSilver)
        assertEquals(570_000L, grandSilver)

        // Mới: 0% discount
        val (_, discNew, grandNew) = BookingValidationRules.calculateCheckoutSummary(
            roomPriceSnapshot = 200_000L,
            daysCount = 3,
            completedServiceTotal = 0L,
            membershipTier = "Mới",
            applyLoyaltyDiscount = true
        )
        assertEquals(0L, discNew)
        assertEquals(600_000L, grandNew)
    }

    @Test
    fun testRoomStateMachineTransitions() {
        // Checkout MUST go OCCUPIED -> CLEANING (never OCCUPIED -> AVAILABLE directly)
        assertTrue(BookingValidationRules.isValidRoomTransition(RoomStatus.OCCUPIED, RoomStatus.CLEANING))
        assertFalse(BookingValidationRules.isValidRoomTransition(RoomStatus.OCCUPIED, RoomStatus.AVAILABLE))

        // Cleaning completes -> AVAILABLE
        assertTrue(BookingValidationRules.isValidRoomTransition(RoomStatus.CLEANING, RoomStatus.AVAILABLE))

        // Maintenance blocks new bookings and check-in
        assertFalse(BookingValidationRules.canRoomAcceptNewBooking(RoomStatus.MAINTENANCE))
        assertFalse(BookingValidationRules.canRoomCheckInNow(RoomStatus.CLEANING))
        assertTrue(BookingValidationRules.canRoomCheckInNow(RoomStatus.AVAILABLE))
    }

    @Test
    fun testMediaHelperMappingsAndFormatting() {
        assertEquals(R.drawable.img_pet_milo, MediaHelper.getPetPhotoRes("Milo"))
        assertEquals(R.drawable.img_pet_mimi, MediaHelper.getPetPhotoRes("Mimi"))
        assertEquals(R.drawable.img_pet_bo, MediaHelper.getPetPhotoRes("Bé Bơ"))
        assertEquals(R.drawable.img_pet_lu, MediaHelper.getPetPhotoRes("Bé Lu"))
        assertEquals(R.drawable.img_room_cat, MediaHelper.getRoomPhotoRes("P101", "Phòng Deluxe Cat"))
        assertEquals(R.drawable.img_room_dog, MediaHelper.getRoomPhotoRes("P103", "Phòng Standard Dog"))
        assertEquals(R.drawable.img_prod_shampoo, MediaHelper.getProductPhotoRes("Sữa tắm thú cưng SOS"))
        assertEquals(R.drawable.img_prod_litter, MediaHelper.getProductPhotoRes("Cát vệ sinh đậu nành Tofu"))
        assertEquals("650.000 đ", MediaHelper.formatVnd(650_000L))
    }

    @Test
    fun testRoomConvertersAnd15EntitySchema() {
        val converters = PawsInnConverters()
        for (status in RoomStatus.values()) {
            val serialized = converters.fromRoomStatus(status)
            assertEquals(status, converters.toRoomStatus(serialized))
        }
        assertEquals(RoomStatus.AVAILABLE, converters.toRoomStatus("UNKNOWN_STATUS"))

        // Verify KSP generated the concrete RoomDatabase implementation class
        val generatedImpl = Class.forName("com.ute.pawsin.database.room.PawsInnRoomDatabase_Impl")
        assertNotNull(generatedImpl)
        assertTrue(PawsInnRoomDatabase::class.java.isAssignableFrom(generatedImpl))

        // Verify exported Room schema JSON contains all 15 3NF tables
        val schemaFile = File("schemas/com.ute.pawsin.database.room.PawsInnRoomDatabase/4.json")
        assertTrue("Room schema 4.json should exist", schemaFile.exists())
        val schemaText = schemaFile.readText()
        val expectedTables = listOf(
            "employees", "shifts", "customers", "pets", "pet_health_records",
            "rooms", "services", "bookings", "booking_services", "care_plan_items",
            "care_logs", "invoices", "inventory_items", "inventory_transactions",
            "room_cleaning_logs"
        )
        for (table in expectedTables) {
            assertTrue("Missing Room table: $table", schemaText.contains("\"tableName\": \"$table\""))
        }
    }

    @Test
    fun testStayStatusManagerLabelsAndSupport() {
        assertEquals("Chờ xác nhận", StayStatusManager.toDisplayLabel(StayStatusManager.STATUS_PENDING))
        assertEquals("Đang lưu trú", StayStatusManager.toDisplayLabel(StayStatusManager.STATUS_STAYING))
        assertEquals("Đã trả thú cưng", StayStatusManager.toDisplayLabel(StayStatusManager.STATUS_RETURNED))
        assertTrue(StayStatusManager.isSupportedStatus("RESERVED"))
        assertTrue(StayStatusManager.isSupportedStatus("CHECKED_IN"))
        assertTrue(StayStatusManager.isSupportedStatus("CHECKED_OUT"))
        assertFalse(StayStatusManager.isSupportedStatus("CANCELLED"))
    }
}
