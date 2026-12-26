package com.ute.pawsin

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.ute.pawsin.database.PawsInnRepository
import com.ute.pawsin.databinding.ActivityCreateBookingBinding
import com.ute.pawsin.model.Booking
import com.ute.pawsin.model.Customer
import com.ute.pawsin.model.Pet
import com.ute.pawsin.model.Room
import com.ute.pawsin.model.RoomStatus
import com.ute.pawsin.ui.MediaHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit
import com.ute.pawsin.domain.BookingValidationRules

class CreateBookingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateBookingBinding
    private lateinit var repo: PawsInnRepository

    private var selectedRoom: Room? = null
    private var selectedCustomer: Customer? = null
    private var selectedPet: Pet? = null

    private val checkInCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
    private val checkOutCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 3) }
    private var nightsCount: Int = 2
    private var spaIncluded: Boolean = true
    private lateinit var generatedBookingId: String
    private val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateBookingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repo = PawsInnRepository.getInstance(this)
        generatedBookingId = "#BK-${1000 + (System.currentTimeMillis() % 9000)}"
        binding.tvBookingHeaderCode.text = "Mã $generatedBookingId"

        binding.btnBack.setOnClickListener { finish() }

        // Initialize default customer & pet from SQLite
        val preselectedCustomerId = intent.getIntExtra("customer_id", -1)
        val allCustomers = repo.customerDao.getAllCustomers()
        val initialCustomer = if (preselectedCustomerId > 0) {
            repo.customerDao.getCustomerById(preselectedCustomerId)
        } else {
            allCustomers.firstOrNull()
        }
        initialCustomer?.let { applyCustomerSelection(it) }

        // Initialize rooms from SQLite
        val allRooms = repo.roomDao.getAllRooms()
        val room1 = allRooms.find { it.code == "P102" } ?: allRooms.firstOrNull()
        val room2 = allRooms.find { it.code == "P104" } ?: allRooms.getOrNull(1) ?: room1
        if (room1 != null) {
            binding.tvRoomCard1Title.text = "${room1.code} • ${room1.typeName.replace("Phòng ", "")}"
            binding.tvRoomCard1Price.text = "${MediaHelper.formatVnd(room1.pricePerDay)} / đêm"
            selectRoom(room1, highlightCard = 1)
        }
        if (room2 != null) {
            binding.tvRoomCard2Title.text = "${room2.code} • ${room2.typeName.replace("Phòng ", "")}"
            binding.tvRoomCard2Price.text = "${MediaHelper.formatVnd(room2.pricePerDay)} / đêm"
        }

        // Date Pickers
        updateDateDisplays()
        binding.cardPickCheckIn.setOnClickListener {
            DatePickerDialog(
                this,
                { _, y, m, d ->
                    checkInCal.set(y, m, d)
                    if (!checkOutCal.after(checkInCal)) {
                        checkOutCal.timeInMillis = checkInCal.timeInMillis
                        checkOutCal.add(Calendar.DAY_OF_YEAR, 1)
                    }
                    updateDateDisplays()
                },
                checkInCal.get(Calendar.YEAR),
                checkInCal.get(Calendar.MONTH),
                checkInCal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.cardPickCheckOut.setOnClickListener {
            DatePickerDialog(
                this,
                { _, y, m, d ->
                    val candidate = Calendar.getInstance().apply { set(y, m, d) }
                    if (!candidate.after(checkInCal)) {
                        Toast.makeText(this, "⚠ Ngày trả phòng phải sau ngày nhận phòng!", Toast.LENGTH_SHORT).show()
                        return@DatePickerDialog
                    }
                    checkOutCal.timeInMillis = candidate.timeInMillis
                    updateDateDisplays()
                },
                checkOutCal.get(Calendar.YEAR),
                checkOutCal.get(Calendar.MONTH),
                checkOutCal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.cbBookingSpa.setOnCheckedChangeListener { _, isChecked ->
            spaIncluded = isChecked
            updateTotalPrice()
        }

        // Room Cards & Pick Any Room Dialog
        binding.cardRoomType1.setOnClickListener {
            room1?.let { selectRoom(it, 1) }
        }
        binding.cardRoomType2.setOnClickListener {
            room2?.let { selectRoom(it, 2) }
        }
        binding.btnPickAnyRoom.setOnClickListener {
            val rooms = repo.roomDao.getAllRooms()
            val labels = rooms.map {
                val st = when (it.status) {
                    RoomStatus.AVAILABLE -> "Trống"
                    RoomStatus.OCCUPIED -> "Đang có khách"
                    RoomStatus.CLEANING -> "Chờ dọn"
                    RoomStatus.MAINTENANCE -> "🔧 Bảo trì"
                }
                "${it.code} • ${it.typeName} (${MediaHelper.formatVnd(it.pricePerDay)}/đêm) [$st]"
            }.toTypedArray()
            AlertDialog.Builder(this)
                .setTitle("Chọn phòng trong hệ thống")
                .setItems(labels) { _, idx ->
                    val chosen = rooms[idx]
                    selectRoom(chosen, if (chosen.code == room2?.code) 2 else 1)
                    binding.tvRoomCard1Title.text = "${chosen.code} • ${chosen.typeName.replace("Phòng ", "")}"
                    binding.tvRoomCard1Price.text = "${MediaHelper.formatVnd(chosen.pricePerDay)} / đêm"
                }
                .setNegativeButton("Đóng", null)
                .show()
        }

        // Customer Picker Dialog
        binding.btnSelectKnownCustomer.setOnClickListener {
            val customers = repo.customerDao.getAllCustomers()
            val labels = customers.map { "${it.name} • ${it.phone} (${it.membershipTier})" }.toTypedArray()
            AlertDialog.Builder(this)
                .setTitle("Chọn khách hàng đặt lịch")
                .setItems(labels) { _, idx ->
                    applyCustomerSelection(customers[idx])
                }
                .setNegativeButton("Đóng", null)
                .show()
        }

        // Pet Picker Dialog
        binding.cardBookingPet.setOnClickListener {
            val cust = selectedCustomer
            val pets = if (cust != null) {
                val owned = repo.petDao.getPetsByCustomerId(cust.id)
                if (owned.isNotEmpty()) owned else repo.petDao.getAllPets()
            } else {
                repo.petDao.getAllPets()
            }
            if (pets.isEmpty()) return@setOnClickListener
            val labels = pets.map { "${it.name} (${it.breed} • ${it.weightKg}kg)" }.toTypedArray()
            AlertDialog.Builder(this)
                .setTitle("Chọn thú cưng tiếp nhận")
                .setItems(labels) { _, idx ->
                    applyPetSelection(pets[idx])
                }
                .setNegativeButton("Đóng", null)
                .show()
        }

        // Save Booking with Strict Overlap & Maintenance Checks (Test Scenario 1 & Maintenance)
        binding.btnSaveBooking.setOnClickListener {
            val room = selectedRoom
            val cust = selectedCustomer
            val pet = selectedPet

            if (room == null || cust == null) {
                Toast.makeText(this, "Vui lòng chọn đầy đủ khách hàng và phòng!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val loiDatPhong = BookingValidationRules.validateBookingProfile(
                ownerName = cust.name,
                ownerPhone = cust.phone,
                petName = pet?.name,
                roomCode = room.code,
                nightsCount = nightsCount
            )
            if (loiDatPhong != null) {
                Toast.makeText(this, loiDatPhong, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // Block MAINTENANCE rooms!
            if (room.status == RoomStatus.MAINTENANCE) {
                AlertDialog.Builder(this)
                    .setTitle("🚫 Phòng đang bảo trì")
                    .setMessage("Phòng ${room.code} hiện đang ở trạng thái BẢO TRÌ (MAINTENANCE) nên không thể tiếp nhận đặt trước. Vui lòng chọn phòng khác!")
                    .setPositiveButton("Chọn lại", null)
                    .show()
                return@setOnClickListener
            }

            val checkInStr = "${sdf.format(checkInCal.time)} • 10:00"
            val checkOutStr = "${sdf.format(checkOutCal.time)} • 17:00"
            val petDisplayName = pet?.name ?: "Thú cưng của ${cust.name}"

            // Real ISO date-interval conflict check (Room OR Pet conflict!)
            val conflict = repo.bookingDao.findConflictingBooking(
                roomCode = room.code,
                petName = petDisplayName,
                checkIn = checkInStr,
                checkOut = checkOutStr
            )
            if (conflict != null) {
                AlertDialog.Builder(this)
                    .setTitle("⚠ Xung đột lịch đặt phòng!")
                    .setMessage(
                        "Không thể lưu lịch đặt trước do trùng thời gian với đơn ${conflict.id}:\n" +
                        "• Phòng: ${conflict.roomCode}\n" +
                        "• Thú cưng: ${conflict.petName}\n" +
                        "• Khoảng ngày: ${conflict.checkInDate} ➔ ${conflict.checkOutDate}\n\n" +
                        "Vui lòng chọn phòng khác hoặc dời ngày lưu trú!"
                    )
                    .setPositiveButton("Đã hiểu", null)
                    .show()
                return@setOnClickListener
            }

            val roomPricePerNight = room.pricePerDay
            val roomTotal = roomPricePerNight * nightsCount
            val spaTotal = if (spaIncluded) 150000L else 0L
            val grandTotal = roomTotal + spaTotal

            val booking = Booking(
                id = generatedBookingId,
                customerId = cust.id,
                customerName = cust.name,
                customerPhone = cust.phone,
                petId = pet?.id,
                petName = petDisplayName,
                roomCode = room.code,
                roomType = room.typeName,
                checkInDate = checkInStr,
                checkOutDate = checkOutStr,
                daysCount = nightsCount,
                nightsCount = nightsCount,
                roomPriceSnapshot = roomPricePerNight,
                roomPriceTotal = roomTotal,
                servicesTotal = spaTotal,
                grandTotal = grandTotal,
                status = "RESERVED"
            )

            val success = repo.bookingDao.insertBooking(booking)
            if (success) {
                if (pet != null && !pet.status.contains("Đang lưu trú", true)) {
                    repo.petDao.updatePetStatus(pet.id, "Đặt trước ${sdf.format(checkInCal.time).substring(0, 5)}", null)
                }
                Toast.makeText(
                    this,
                    "✔ Đã lưu lịch đặt trước $generatedBookingId cho $petDisplayName tại ${room.code}!",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            } else {
                Toast.makeText(this, "❌ Không thể lưu lịch hẹn vào SQLite!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateDateDisplays() {
        binding.tvBookingCheckInDate.text = sdf.format(checkInCal.time)
        binding.tvBookingCheckOutDate.text = sdf.format(checkOutCal.time)
        val diffMillis = checkOutCal.timeInMillis - checkInCal.timeInMillis
        nightsCount = TimeUnit.MILLISECONDS.toDays(diffMillis).toInt().coerceAtLeast(1)
        updateTotalPrice()
    }

    private fun selectRoom(room: Room, highlightCard: Int) {
        selectedRoom = room
        val selectedBg = ContextCompat.getDrawable(this, R.drawable.bg_card_room_occupied)
        val normalBg = ContextCompat.getDrawable(this, R.drawable.bg_card_white)
        binding.cardRoomType1.background = if (highlightCard == 1) selectedBg else normalBg
        binding.cardRoomType2.background = if (highlightCard == 2) selectedBg else normalBg
        updateTotalPrice()
    }

    private fun updateTotalPrice() {
        val room = selectedRoom
        val rate = room?.pricePerDay ?: 200000L
        val roomTotal = rate * nightsCount
        val spaTotal = if (spaIncluded) 150000L else 0L
        val total = roomTotal + spaTotal
        val spaLabel = if (spaIncluded) " + Spa" else ""
        binding.tvBookingTotalLabel.text = "Tạm tính $nightsCount đêm (${room?.code ?: "P102"})$spaLabel:"
        binding.tvBookingEstimatedTotal.text = MediaHelper.formatVnd(total)
    }

    private fun applyCustomerSelection(cust: Customer) {
        selectedCustomer = cust
        binding.tvSelectedCustomerName.text = cust.name
        binding.tvSelectedCustomerSub.text = "SĐT: ${cust.phone}  •  Điểm: ${cust.points}pt"
        binding.tvSelectedCustomerTier.text = "👑 ${cust.membershipTier}"

        val pets = repo.petDao.getPetsByCustomerId(cust.id)
        val pet = pets.firstOrNull() ?: repo.petDao.getAllPets().firstOrNull()
        if (pet != null) applyPetSelection(pet)
    }

    private fun applyPetSelection(pet: Pet) {
        selectedPet = pet
        binding.ivBookingPetPhoto.setImageResource(MediaHelper.getPetPhotoRes(pet.name, pet.species, pet.breed))
        binding.tvBookingPetName.text = "Bé ${pet.name} (${pet.breed})"
        binding.tvBookingPetSub.text = "${pet.weightKg} kg • ${pet.dietNotes ?: "Khẩu phần tiêu chuẩn"}"
    }
}
