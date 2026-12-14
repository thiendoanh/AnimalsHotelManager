package com.ute.pawsin.database.room

import com.ute.pawsin.database.room.entities.*
import com.ute.pawsin.model.RoomStatus

object RoomDatabaseSeeder {

    fun seedIfEmpty(db: PawsInnRoomDatabase) {
        if (db.employeeDao().countEmployees() > 0) return

        db.runInTransaction {
            val employeeDao = db.employeeDao()
            val customerDao = db.customerDao()
            val petDao = db.petDao()
            val roomDao = db.roomDao()
            val bookingDao = db.bookingDao()
            val invoiceDao = db.invoiceDao()
            val careDao = db.careDao()
            val inventoryDao = db.inventoryDao()

            // 1. Employees (3 RBAC roles: RECEPTIONIST, ADMIN, CAREGIVER)
            val emp1 = employeeDao.insertEmployee(
                EmployeeEntity(
                    username = "NV_HOANGMINH",
                    passwordHash = "12345678",
                    displayName = "Hoàng Minh",
                    role = "RECEPTIONIST",
                    isActive = 1
                )
            ).toInt()
            employeeDao.insertEmployee(
                EmployeeEntity(
                    username = "ADMIN_PAWS",
                    passwordHash = "admin123",
                    displayName = "Quản Trị Viên",
                    role = "ADMIN",
                    isActive = 1
                )
            )
            employeeDao.insertEmployee(
                EmployeeEntity(
                    username = "NV_THUY",
                    passwordHash = "thuy123",
                    displayName = "BS. Thú Y / Chăm Sóc",
                    role = "CAREGIVER",
                    isActive = 1
                )
            )

            // 2. Shifts
            employeeDao.insertShift(
                ShiftEntity(
                    employeeId = emp1,
                    shiftName = "Ca Sáng (07:00 - 15:00)",
                    branchName = "PawsInn Quận 1 – Cơ sở Thảo Điền",
                    startedAt = "07:00 11/10/2026",
                    totalRevenue = 1850000L
                )
            )

            // 3. Customers
            val cust1 = customerDao.insertCustomer(
                CustomerEntity(
                    fullName = "Mai Phương",
                    phone = "0912 345 678",
                    address = "Thảo Điền, TP. Thủ Đức",
                    membershipTier = "VIP Vàng",
                    loyaltyPoints = 1250,
                    totalBookings = 8,
                    notes = "Khách VIP, gửi bé Milo và Mimi thường xuyên",
                    createdAt = "01/03/2024"
                )
            ).toInt()
            val cust2 = customerDao.insertCustomer(
                CustomerEntity(
                    fullName = "Trần Tuấn",
                    phone = "0983 889 122",
                    address = "Bình Thạnh, TP.HCM",
                    membershipTier = "Hội Viên Bạc",
                    loyaltyPoints = 380,
                    totalBookings = 2,
                    notes = "Chủ bé Bơ Poodle",
                    createdAt = "15/06/2024"
                )
            ).toInt()
            val cust3 = customerDao.insertCustomer(
                CustomerEntity(
                    fullName = "Hoàng Nam",
                    phone = "0903 234 567",
                    address = "Quận 1, TP.HCM",
                    membershipTier = "Mới",
                    loyaltyPoints = 50,
                    totalBookings = 1,
                    notes = "Khách mới gửi bé Lu Husky",
                    createdAt = "10/09/2026"
                )
            ).toInt()
            val cust4 = customerDao.insertCustomer(
                CustomerEntity(
                    fullName = "Anh Dũng",
                    phone = "0988 567 890",
                    address = "Quận 2, TP.HCM",
                    membershipTier = "Hội Viên Bạc",
                    loyaltyPoints = 450,
                    totalBookings = 3,
                    notes = "Đang lưu trú phòng P103",
                    createdAt = "20/04/2024"
                )
            ).toInt()
            val cust5 = customerDao.insertCustomer(
                CustomerEntity(
                    fullName = "Chị Linh",
                    phone = "0909 112 233",
                    address = "Vinhomes Central Park, Bình Thạnh",
                    membershipTier = "VIP Vàng",
                    loyaltyPoints = 890,
                    totalBookings = 5,
                    notes = "Đang lưu trú phòng VIP Suite Cat P104",
                    createdAt = "12/05/2024"
                )
            ).toInt()

            // 4. Pets
            val pet1 = petDao.insertPet(
                PetEntity(
                    customerId = cust4,
                    petName = "Milo",
                    species = "Chó",
                    breed = "Golden Retriever / Corgi mix",
                    age = "2 tuổi",
                    weightKg = 12.4,
                    status = "Đang lưu trú",
                    currentRoomCode = "P103",
                    healthNotes = "Sức khỏe tốt, tính cách năng động",
                    allergyWarning = "Dị ứng thịt bò (Beef Allergy): Tuyệt đối không cấp thức ăn hạt hoặc snack có thành phần thịt bò. Khi ăn sẽ nổi mẩn ngứa và nôn ói.",
                    dietNotes = "Ăn hạt Royal Canin Maxi (không thịt bò), uống sữa không lactose lúc 14:00",
                    vaccinationStatus = "Đủ",
                    temperature = "38.6°C",
                    dewormingDate = "15/09",
                    doctorName = "Dr. Lê Văn An"
                )
            ).toInt()
            val pet2 = petDao.insertPet(
                PetEntity(
                    customerId = cust5,
                    petName = "Mimi",
                    species = "Mèo",
                    breed = "Mèo Anh Lông Ngắn (ALN)",
                    age = "1.5 tuổi",
                    weightKg = 4.0,
                    status = "Đang lưu trú",
                    currentRoomCode = "P104",
                    healthNotes = "Ngoan, thích nằm đệm ấm",
                    dietNotes = "Pate Ciao cá ngừ cao cấp, thay cát đậu nành Tofu hằng ngày",
                    vaccinationStatus = "Đủ",
                    temperature = "38.2°C",
                    dewormingDate = "20/08",
                    doctorName = "Dr. Lê Văn An"
                )
            ).toInt()
            val pet3 = petDao.insertPet(
                PetEntity(
                    customerId = cust2,
                    petName = "Bé Bơ",
                    species = "Chó",
                    breed = "Poodle Nâu Đỏ",
                    age = "1 tuổi",
                    weightKg = 3.5,
                    status = "Đặt trước 14/10",
                    dietNotes = "Ăn hạt mềm ngâm nước ấm cho cún nhỏ",
                    vaccinationStatus = "Đủ",
                    temperature = "38.5°C",
                    dewormingDate = "01/09",
                    doctorName = "Dr. Lê Văn An"
                )
            ).toInt()
            val pet4 = petDao.insertPet(
                PetEntity(
                    customerId = cust3,
                    petName = "Bé Lu",
                    species = "Chó",
                    breed = "Husky Siberian",
                    age = "2.5 tuổi",
                    weightKg = 18.0,
                    status = "Đặt trước 18/10",
                    dietNotes = "Thức ăn giàu đạm cá hồi, cần phòng máy lạnh 22°C",
                    vaccinationStatus = "Đủ",
                    temperature = "38.4°C",
                    dewormingDate = "10/09",
                    doctorName = "Dr. Lê Văn An"
                )
            ).toInt()
            val pet5 = petDao.insertPet(
                PetEntity(
                    customerId = cust1,
                    petName = "Bông",
                    species = "Mèo",
                    breed = "Mèo Ba Tư Lông Dài",
                    age = "2 tuổi",
                    weightKg = 4.6,
                    status = "Ngoại trú",
                    dietNotes = "Hạt Royal Canin Persian + chải lông mỗi sáng",
                    vaccinationStatus = "Đủ",
                    temperature = "38.3°C",
                    dewormingDate = "05/09",
                    doctorName = "Dr. Lê Văn An"
                )
            ).toInt()

            // 5. Pet Health Records
            petDao.insertHealthRecord(
                PetHealthRecordEntity(
                    petId = pet1,
                    recordType = "VACCINE",
                    title = "Vắc-xin Dại (Rabies)",
                    detail = "Tiêm: 15/06/2026 • Hạn: 15/06/2027",
                    recordedDate = "15/06/2026",
                    expirationDate = "15/06/2027",
                    doctorName = "Dr. Lê Văn An",
                    isValid = 1
                )
            )
            petDao.insertHealthRecord(
                PetHealthRecordEntity(
                    petId = pet1,
                    recordType = "VACCINE",
                    title = "Vắc-xin 7 bệnh (DHPPi+L)",
                    detail = "Lịch nhắc định kỳ • Tháng 11/2026",
                    recordedDate = "01/11/2025",
                    expirationDate = "01/11/2026",
                    doctorName = "Dr. Lê Văn An",
                    isValid = 0
                )
            )
            petDao.insertHealthRecord(
                PetHealthRecordEntity(
                    petId = pet2,
                    recordType = "VACCINE",
                    title = "Vắc-xin 4 bệnh Mèo (FVRCP)",
                    detail = "Tiêm: 20/07/2026 • Hạn: 20/07/2027",
                    recordedDate = "20/07/2026",
                    expirationDate = "20/07/2027",
                    doctorName = "Dr. Lê Văn An",
                    isValid = 1
                )
            )
            petDao.insertHealthRecord(
                PetHealthRecordEntity(
                    petId = pet3,
                    recordType = "VACCINE",
                    title = "Vắc-xin 5 bệnh & Dại (Rabies)",
                    detail = "Tiêm: 10/08/2026 • Hạn: 10/08/2027",
                    recordedDate = "10/08/2026",
                    expirationDate = "10/08/2027",
                    doctorName = "Dr. Lê Văn An",
                    isValid = 1
                )
            )
            petDao.insertHealthRecord(
                PetHealthRecordEntity(
                    petId = pet4,
                    recordType = "VACCINE",
                    title = "Vắc-xin 7 bệnh tổng hợp",
                    detail = "Tiêm: 05/05/2026 • Hạn: 05/05/2027",
                    recordedDate = "05/05/2026",
                    expirationDate = "05/05/2027",
                    doctorName = "Dr. Lê Văn An",
                    isValid = 1
                )
            )

            // 6. Rooms
            val r1 = roomDao.insertRoom(
                RoomEntity(
                    roomCode = "P101",
                    roomType = "Phòng Deluxe Cat",
                    pricePerDay = 200000L,
                    status = RoomStatus.AVAILABLE,
                    notice = "Đã khử trùng & sạch",
                    floor = "Tầng 1 (Khu VIP)"
                )
            ).toInt()
            val r2 = roomDao.insertRoom(
                RoomEntity(
                    roomCode = "P102",
                    roomType = "Phòng Standard Dog",
                    pricePerDay = 200000L,
                    status = RoomStatus.AVAILABLE,
                    notice = "Sẵn sàng nhận khách",
                    floor = "Tầng 1 (Khu VIP)"
                )
            ).toInt()
            val r3 = roomDao.insertRoom(
                RoomEntity(
                    roomCode = "P103",
                    roomType = "Phòng Standard Dog",
                    pricePerDay = 200000L,
                    status = RoomStatus.OCCUPIED,
                    currentCustomerName = "Anh Dũng",
                    currentPetName = "Milo",
                    notice = "Trả phòng: 17:00 hôm nay",
                    floor = "Tầng 1 (Khu VIP)"
                )
            ).toInt()
            val r4 = roomDao.insertRoom(
                RoomEntity(
                    roomCode = "P104",
                    roomType = "Phòng VIP Suite Cat",
                    pricePerDay = 250000L,
                    status = RoomStatus.OCCUPIED,
                    currentCustomerName = "Chị Linh",
                    currentPetName = "Mimi",
                    notice = "Trả phòng: Ngày mai",
                    floor = "Tầng 1 (Khu VIP)"
                )
            ).toInt()

            // 7. Services Catalog
            val s1 = bookingDao.insertService(
                ServiceEntity(
                    serviceName = "Gói Tắm sấy & Spa grooming",
                    category = "Spa & Grooming",
                    unitPrice = 200000L,
                    description = "Vệ sinh trọn gói lông dài, sấy thơm và cắt móng"
                )
            ).toInt()
            val s2 = bookingDao.insertService(
                ServiceEntity(
                    serviceName = "Snack thưởng & Pate cao cấp",
                    category = "Thức ăn & Snack",
                    unitPrice = 50000L,
                    description = "2 gói que gặm sạch răng và pate dinh dưỡng"
                )
            ).toInt()
            val s3 = bookingDao.insertService(
                ServiceEntity(
                    serviceName = "Spa tắm sấy đón về",
                    category = "Spa & Grooming",
                    unitPrice = 150000L,
                    description = "Thực hiện trước giờ check-out 2 tiếng"
                )
            ).toInt()
            bookingDao.insertService(
                ServiceEntity(
                    serviceName = "Cắt tỉa tạo kiểu lông",
                    category = "Spa & Grooming",
                    unitPrice = 250000L,
                    description = "Tạo kiểu Poodle / Corgi / Mèo ALN theo yêu cầu"
                )
            )
            bookingDao.insertService(
                ServiceEntity(
                    serviceName = "Dạo sân cỏ & Huấn luyện nhẹ",
                    category = "Vận động",
                    unitPrice = 80000L,
                    description = "30 phút tương tác tại sân cỏ nhân tạo có giám sát"
                )
            )

            // 8A. Active Booking P103 (Milo)
            val bIdP103 = "#BK-20261011-P103"
            bookingDao.insertBooking(
                BookingEntity(
                    bookingId = bIdP103,
                    customerId = cust4,
                    customerName = "Anh Dũng",
                    customerPhone = "0988 567 890",
                    petId = pet1,
                    petName = "Milo",
                    roomId = r3,
                    roomCode = "P103",
                    checkInDate = "11/10/2026 • 10:00",
                    checkOutDate = "13/10/2026 • 17:00",
                    daysCount = 2,
                    nightsCount = 2,
                    roomPriceSnapshot = 200000L,
                    roomTotal = 400000L,
                    serviceTotal = 250000L,
                    grandTotal = 650000L,
                    status = "CHECKED_IN",
                    createdAt = "11/10/2026"
                )
            )

            // 8B. Active Booking P104 (Mimi)
            val bIdP104 = "#BK-20261011-P104"
            bookingDao.insertBooking(
                BookingEntity(
                    bookingId = bIdP104,
                    customerId = cust5,
                    customerName = "Chị Linh",
                    customerPhone = "0909 112 233",
                    petId = pet2,
                    petName = "Mimi",
                    roomId = r4,
                    roomCode = "P104",
                    checkInDate = "11/10/2026 • 09:00",
                    checkOutDate = "14/10/2026 • 12:00",
                    daysCount = 3,
                    nightsCount = 3,
                    roomPriceSnapshot = 250000L,
                    roomTotal = 750000L,
                    serviceTotal = 150000L,
                    grandTotal = 900000L,
                    status = "CHECKED_IN",
                    createdAt = "11/10/2026"
                )
            )

            // 8C. Reserved Bookings for Schedule
            bookingDao.insertBooking(
                BookingEntity(
                    bookingId = "#BK-20261014-P101",
                    customerId = cust2,
                    customerName = "Trần Tuấn",
                    customerPhone = "0983 889 122",
                    petId = pet3,
                    petName = "Bé Bơ",
                    roomId = r1,
                    roomCode = "P101",
                    checkInDate = "14/10/2026 • 09:00",
                    checkOutDate = "16/10/2026 • 17:00",
                    daysCount = 2,
                    nightsCount = 2,
                    roomPriceSnapshot = 200000L,
                    roomTotal = 400000L,
                    serviceTotal = 150000L,
                    grandTotal = 550000L,
                    status = "RESERVED",
                    createdAt = "11/10/2026"
                )
            )
            bookingDao.insertBooking(
                BookingEntity(
                    bookingId = "#BK-20261018-P102",
                    customerId = cust3,
                    customerName = "Hoàng Nam",
                    customerPhone = "0903 234 567",
                    petId = pet4,
                    petName = "Bé Lu",
                    roomId = r2,
                    roomCode = "P102",
                    checkInDate = "18/10/2026 • 14:00",
                    checkOutDate = "20/10/2026 • 18:00",
                    daysCount = 2,
                    nightsCount = 2,
                    roomPriceSnapshot = 200000L,
                    roomTotal = 400000L,
                    serviceTotal = 0L,
                    grandTotal = 400000L,
                    status = "RESERVED",
                    createdAt = "11/10/2026"
                )
            )

            // 8D. Historical Checked-out Bookings + Paid Invoices
            data class HistSeed(
                val bookingId: String,
                val customerId: Int,
                val customerName: String,
                val customerPhone: String,
                val petId: Int,
                val petName: String,
                val roomId: Int,
                val roomCode: String,
                val checkIn: String,
                val checkOut: String,
                val days: Int,
                val roomTotal: Long,
                val serviceTotal: Long,
                val discount: Long,
                val grandTotal: Long,
                val method: String,
                val paidAt: String
            )

            val histBookings = listOf(
                HistSeed("#BK-20261006-P101", cust1, "Mai Phương", "0912 345 678", pet5, "Bông", r1, "P101", "06/10/2026 • 09:00", "08/10/2026 • 16:00", 2, 400000L, 200000L, 60000L, 540000L, "VietQR Banking", "08/10/2026 16:10"),
                HistSeed("#BK-20261007-P102", cust2, "Trần Tuấn", "0983 889 122", pet3, "Bé Bơ", r2, "P102", "07/10/2026 • 10:00", "09/10/2026 • 17:00", 2, 400000L, 150000L, 27500L, 522500L, "Tiền mặt (Tại quầy)", "09/10/2026 17:05"),
                HistSeed("#BK-20261008-P104", cust5, "Chị Linh", "0909 112 233", pet2, "Mimi", r4, "P104", "08/10/2026 • 08:30", "10/10/2026 • 18:00", 2, 500000L, 250000L, 75000L, 675000L, "Thẻ POS (Quẹt thẻ)", "10/10/2026 18:15"),
                HistSeed("#BK-20261009-P103", cust1, "Mai Phương", "0912 345 678", pet5, "Bông", r3, "P103", "09/10/2026 • 09:00", "11/10/2026 • 09:00", 2, 400000L, 200000L, 60000L, 540000L, "VietQR Banking", "11/10/2026 09:20")
            )
            histBookings.forEachIndexed { idx, row ->
                bookingDao.insertBooking(
                    BookingEntity(
                        bookingId = row.bookingId,
                        customerId = row.customerId,
                        customerName = row.customerName,
                        customerPhone = row.customerPhone,
                        petId = row.petId,
                        petName = row.petName,
                        roomId = row.roomId,
                        roomCode = row.roomCode,
                        checkInDate = row.checkIn,
                        checkOutDate = row.checkOut,
                        daysCount = row.days,
                        nightsCount = row.days,
                        roomPriceSnapshot = row.roomTotal / row.days,
                        roomTotal = row.roomTotal,
                        serviceTotal = row.serviceTotal,
                        grandTotal = row.grandTotal,
                        status = "CHECKED_OUT",
                        createdAt = "06/10/2026"
                    )
                )
                invoiceDao.insertInvoice(
                    InvoiceEntity(
                        bookingId = row.bookingId,
                        invoiceCode = "#PAW-2026100${idx + 1}",
                        customerName = row.customerName,
                        petName = row.petName,
                        roomCode = row.roomCode,
                        billedDays = row.days,
                        roomTotal = row.roomTotal,
                        serviceTotal = row.serviceTotal,
                        discountAmount = row.discount,
                        grandTotal = row.grandTotal,
                        paymentMethod = row.method,
                        issuedBy = "Hoàng Minh (NV01)",
                        paidAt = row.paidAt
                    )
                )
            }

            // 9. Booking Services for P103 & P104
            bookingDao.insertBookingService(
                BookingServiceEntity(
                    bookingId = bIdP103,
                    serviceId = s1,
                    serviceName = "Gói Tắm sấy & Spa grooming",
                    quantity = 1,
                    unitPriceSnapshot = 200000L,
                    totalPrice = 200000L,
                    status = "COMPLETED"
                )
            )
            bookingDao.insertBookingService(
                BookingServiceEntity(
                    bookingId = bIdP103,
                    serviceId = s2,
                    serviceName = "Snack thưởng & Pate cao cấp",
                    quantity = 1,
                    unitPriceSnapshot = 50000L,
                    totalPrice = 50000L,
                    status = "COMPLETED"
                )
            )
            bookingDao.insertBookingService(
                BookingServiceEntity(
                    bookingId = bIdP104,
                    serviceId = s3,
                    serviceName = "Spa tắm sấy đón về",
                    quantity = 1,
                    unitPriceSnapshot = 150000L,
                    totalPrice = 150000L,
                    status = "COMPLETED"
                )
            )

            // 10. Care Plan Items
            careDao.insertCarePlanItem(
                CarePlanItemEntity(
                    bookingId = bIdP103,
                    title = "Cho ăn hạt Royal Canin: 100g",
                    note = "Bát đầy + nước sạch (Tuyệt đối KHÔNG thịt bò)",
                    scheduledTime = "12:00",
                    status = "COMPLETED",
                    performedBy = "Hoàng Minh"
                )
            )
            careDao.insertCarePlanItem(
                CarePlanItemEntity(
                    bookingId = bIdP103,
                    title = "Dạo sân chơi cỏ nhân tạo: 15p",
                    note = "Vận động nhẹ nhàng • Dự kiến 15:00",
                    scheduledTime = "15:00",
                    status = "IN_PROGRESS",
                    performedBy = "BS. Thú Y"
                )
            )
            careDao.insertCarePlanItem(
                CarePlanItemEntity(
                    bookingId = bIdP103,
                    title = "Uống men tiêu hóa Bio-Clac: 1 gói",
                    note = "Trộn cùng thức ăn tối • Dự kiến 18:00",
                    scheduledTime = "18:00",
                    status = "PENDING",
                    performedBy = "BS. Thú Y"
                )
            )
            careDao.insertCarePlanItem(
                CarePlanItemEntity(
                    bookingId = bIdP104,
                    title = "Ăn Pate Ciao Cá Ngừ: 1 gói",
                    note = "Kèm nước ấm lọc sạch • 11:30",
                    scheduledTime = "11:30",
                    status = "COMPLETED",
                    performedBy = "Hoàng Minh"
                )
            )
            careDao.insertCarePlanItem(
                CarePlanItemEntity(
                    bookingId = bIdP104,
                    title = "Chải lông & vệ sinh mắt mèo ALN",
                    note = "Chải nhẹ bằng lược mềm • 15:30",
                    scheduledTime = "15:30",
                    status = "IN_PROGRESS",
                    performedBy = "BS. Thú Y"
                )
            )

            // 11. Care Logs
            careDao.insertCareLog(
                CareLogEntity(
                    bookingId = bIdP103,
                    employeeId = emp1,
                    title = "Đã cho ăn hạt Royal Canin",
                    description = "Ăn hết 1 bát đầy + uống nước sạch",
                    time = "12:00",
                    isCompleted = 1,
                    recordedAt = "11/10/2026 12:05"
                )
            )
            careDao.insertCareLog(
                CareLogEntity(
                    bookingId = bIdP103,
                    employeeId = emp1,
                    title = "Đã dạo sân chơi cỏ nhân tạo",
                    description = "Vận động 30 phút, tinh thần vui vẻ",
                    time = "15:00",
                    isCompleted = 1,
                    recordedAt = "11/10/2026 15:30"
                )
            )
            careDao.insertCareLog(
                CareLogEntity(
                    bookingId = bIdP103,
                    employeeId = emp1,
                    title = "Gói Spa sấy lông cao cấp",
                    description = "Đã vệ sinh tai, cắt móng & xịt dưỡng thơm",
                    time = "Hoàn thành",
                    isCompleted = 1,
                    recordedAt = "11/10/2026 16:15"
                )
            )
            careDao.insertCareLog(
                CareLogEntity(
                    bookingId = bIdP104,
                    employeeId = emp1,
                    title = "Đã cho ăn Pate Ciao Cá Ngừ",
                    description = "Bé Mimi ăn ngoan, đã thay cát Tofu mới",
                    time = "11:30",
                    isCompleted = 1,
                    recordedAt = "11/10/2026 11:35"
                )
            )
            careDao.insertCareLog(
                CareLogEntity(
                    bookingId = bIdP104,
                    employeeId = emp1,
                    title = "Kiểm tra thân nhiệt & chải lông",
                    description = "Thân nhiệt 38.2°C ổn định, bé nằm sưởi nắng",
                    time = "14:30",
                    isCompleted = 1,
                    recordedAt = "11/10/2026 14:35"
                )
            )

            // 12. Inventory Items
            inventoryDao.insertInventoryItem(
                InventoryItemEntity(
                    itemName = "Thức ăn Royal Canin Maxi",
                    category = "Thức ăn hạt",
                    spec = "Túi 1.5kg • Dành cho Corgi & Golden",
                    price = 280000L,
                    stock = 12,
                    unit = "túi",
                    minThreshold = 5,
                    isWarning = 0
                )
            )
            inventoryDao.insertInventoryItem(
                InventoryItemEntity(
                    itemName = "Sữa tắm thú cưng SOS",
                    category = "Spa & Tắm",
                    spec = "Chai 530ml • Hương hoa thơm lâu",
                    price = 145000L,
                    stock = 2,
                    unit = "chai",
                    minThreshold = 5,
                    isWarning = 1,
                    warningText = "CẢNH BÁO NHẬP HÀNG! Tồn kho nguy cấp 02 chai"
                )
            )
            inventoryDao.insertInventoryItem(
                InventoryItemEntity(
                    itemName = "Pate Ciao Cho Mèo Cá Ngừ",
                    category = "Snack",
                    spec = "Gói 60g • Cho mèo Anh lông ngắn",
                    price = 25000L,
                    stock = 24,
                    unit = "gói",
                    minThreshold = 10,
                    isWarning = 0
                )
            )
            inventoryDao.insertInventoryItem(
                InventoryItemEntity(
                    itemName = "Cát vệ sinh đậu nành Tofu",
                    category = "Vật tư",
                    spec = "Bao 6L • Phòng VIP Suite Cat",
                    price = 110000L,
                    stock = 18,
                    unit = "bao",
                    minThreshold = 5,
                    isWarning = 0
                )
            )
        }
    }
}
