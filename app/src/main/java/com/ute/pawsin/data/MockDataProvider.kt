package com.ute.pawsin.data

import com.ute.pawsin.model.*

object MockDataProvider {

    val shift = ShiftInfo()

    val rooms = mutableListOf(
        Room(
            id = 1,
            code = "P101",
            typeName = "Phòng Deluxe Cat",
            pricePerDay = 200000,
            status = RoomStatus.AVAILABLE,
            notice = "Đã khử trùng & sạch"
        ),
        Room(
            id = 2,
            code = "P102",
            typeName = "Phòng Standard Dog",
            pricePerDay = 200000,
            status = RoomStatus.AVAILABLE,
            notice = "Sẵn sàng nhận khách"
        ),
        Room(
            id = 3,
            code = "P103",
            typeName = "Phòng Standard Dog",
            pricePerDay = 200000,
            status = RoomStatus.OCCUPIED,
            currentCustomerName = "Anh Dũng",
            currentPetName = "Milo",
            notice = "Trả phòng: 17:00 hôm nay"
        ),
        Room(
            id = 4,
            code = "P104",
            typeName = "Phòng VIP Suite Cat",
            pricePerDay = 250000,
            status = RoomStatus.OCCUPIED,
            currentCustomerName = "Chị Linh",
            currentPetName = "Mimi",
            notice = "Trả phòng: Ngày mai"
        )
    )

    val customers = mutableListOf(
        Customer(
            id = 1,
            name = "Mai Phương",
            phone = "0912 345 678",
            membershipTier = "VIP Vàng",
            points = 1250,
            totalBookings = 8,
            joinedDate = "Tháng 03/2024",
            petsList = listOf("Milo (Corgi)", "Mimi (Mèo ALN)")
        ),
        Customer(
            id = 2,
            name = "Trần Tuấn",
            phone = "0983 889 122",
            membershipTier = "Hội Viên Bạc",
            points = 380,
            totalBookings = 2,
            joinedDate = "Tháng 06/2024",
            petsList = listOf("Bé Bơ (Poodle)")
        ),
        Customer(
            id = 3,
            name = "Hoàng Nam",
            phone = "0903 234 567",
            membershipTier = "Mới",
            points = 50,
            totalBookings = 1,
            joinedDate = "Tháng 09/2026",
            petsList = listOf("Bé Mun (Mèo mướp)")
        ),
        Customer(
            id = 4,
            name = "Anh Dũng",
            phone = "0988 567 890",
            membershipTier = "Hội Viên Bạc",
            points = 450,
            totalBookings = 3,
            joinedDate = "Tháng 04/2024",
            petsList = listOf("Milo")
        ),
        Customer(
            id = 5,
            name = "Nguyễn Văn An",
            phone = "0988 123 456",
            membershipTier = "Mới",
            points = 0,
            totalBookings = 0,
            joinedDate = "Tháng 10/2026",
            petsList = listOf("Bơ")
        )
    )

    val pets = mutableListOf(
        Pet(
            id = 1,
            customerId = 1,
            customerName = "Chị Mai Phương",
            customerPhone = "0912 345 678",
            name = "Milo",
            species = "Chó",
            breed = "Corgi mix",
            age = "2 tuổi",
            weightKg = 12.4,
            status = "Đang lưu trú",
            currentRoomCode = "P103",
            allergyWarning = "Dị ứng thịt bò (Beef Allergy): Tuyệt đối không cấp thức ăn hạt hoặc snack có thành phần thịt bò. Khi ăn sẽ nổi mẩn ngứa và nôn ói.",
            dietNotes = "Ăn hạt Royal Canin, uống sữa lúc 14h",
            vaccinationStatus = "Đủ",
            temperature = "38.6°C",
            dewormingDate = "15/09"
        ),
        Pet(
            id = 2,
            customerId = 1,
            customerName = "Chị Mai Phương",
            customerPhone = "0912 345 678",
            name = "Mimi",
            species = "Mèo",
            breed = "Mèo Anh Lông Ngắn (ALN)",
            age = "1.5 tuổi",
            weightKg = 4.0,
            status = "Ngoại trú",
            currentRoomCode = null,
            allergyWarning = null,
            dietNotes = "Pate cá ngừ cao cấp, cắt móng định kỳ",
            vaccinationStatus = "Đủ",
            temperature = "38.2°C",
            dewormingDate = "20/08"
        ),
        Pet(
            id = 3,
            customerId = 2,
            customerName = "Anh Trần Tuấn",
            customerPhone = "0983 889 122",
            name = "Bé Bơ",
            species = "Chó",
            breed = "Poodle Nâu Đỏ",
            age = "1 tuổi",
            weightKg = 3.5,
            status = "Đặt trước 18/10",
            currentRoomCode = null,
            allergyWarning = null,
            dietNotes = "Ăn hạt mềm cho cún con",
            vaccinationStatus = "Đủ",
            temperature = "38.5°C",
            dewormingDate = "01/09"
        )
    )

    val careLogs = mutableListOf(
        CareLog(1, "Đã cho ăn hạt Royal Canin", "Ăn hết 1 bát đầy + uống nước sạch", "12:00", true),
        CareLog(2, "Đã dạo sân chơi cỏ nhân tạo", "Vận động 30 phút, tinh thần vui vẻ", "15:00", true),
        CareLog(3, "Gói Spa sấy lông cao cấp", "Đã vệ sinh tai, cắt móng & xịt dưỡng thơm", "Hoàn thành", true)
    )

    val carePlanItems = mutableListOf(
        CarePlanItem(1, "#BK-20261011-P103", "Cho ăn hạt Royal Canin: 100 g", "Bát đầy + nước sạch • 12:00", "12:00", "COMPLETED"),
        CarePlanItem(2, "#BK-20261011-P103", "Dạo sân chơi cỏ nhân tạo: 15p", "Vận động nhẹ nhàng • Dự kiến 15:00", "15:00", "IN_PROGRESS"),
        CarePlanItem(3, "#BK-20261011-P103", "Uống men tiêu hóa Bio-Clac: 1 gói", "Trộn cùng thức ăn tối • Dự kiến 18:00", "18:00", "PENDING")
    )

    val inventoryItems = mutableListOf(
        InventoryItem(1, "Thức ăn Royal Canin Maxi", "Thức ăn hạt", "Túi 1.5kg • Dành cho Corgi & Golden", 280000, 12, "túi"),
        InventoryItem(2, "Sữa tắm thú cưng SOS", "Spa & Tắm", "Chai 530ml • Hương hoa thơm lâu", 0, 2, "chai", true, "CẢNH BÁO NHẬP HÀNG! Tồn kho nguy cấp 02 chai"),
        InventoryItem(3, "Pate Ciao Cho Mèo Cá Ngừ", "Snack", "Gói 60g • Cho mèo Anh lông ngắn", 25000, 24, "gói"),
        InventoryItem(4, "Cát vệ sinh đậu nành Tofu", "Vật tư", "Bao 6L • Phòng VIP Suite Cat", 110000, 18, "bao")
    )

    fun getRoom(code: String): Room? = rooms.find { it.code == code }
    fun getPet(name: String): Pet? = pets.find { it.name.equals(name, ignoreCase = true) }
}

