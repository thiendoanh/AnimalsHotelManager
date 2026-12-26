package com.ute.pawsin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import com.ute.pawsin.database.PawsInnRepository
import com.ute.pawsin.databinding.ActivityCheckInBinding
import com.ute.pawsin.domain.BookingValidationRules
import com.ute.pawsin.model.Booking
import com.ute.pawsin.ui.MediaHelper

class CheckInActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCheckInBinding
    private var roomCode: String = "P101"
    private var pricePerDay: Long = 200000L
    private var daysCount: Int = 2
    private var selectedSpecies: String = "Chó"
    private var linkedReservedBookingId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckInBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val repo = PawsInnRepository.getInstance(this)
        roomCode = intent.getStringExtra("room_code") ?: "P101"
        val room = repo.roomDao.getRoomByCode(roomCode)
        val roomType = intent.getStringExtra("room_type") ?: room?.typeName ?: "Phòng Deluxe"
        pricePerDay = room?.pricePerDay ?: 200000L

        binding.tvAllocatedRoom.text = "Phòng phân bổ: $roomCode ($roomType)"
        binding.ivCheckInRoomPhoto.setImageResource(MediaHelper.getRoomPhotoRes(roomCode, roomType))
        binding.tvRoomPhotoCaption.text = "$roomCode • $roomType • ${MediaHelper.formatVnd(pricePerDay)}/ngày"

        // Auto-select species matching room type
        if (roomType.contains("Cat", ignoreCase = true) || roomType.contains("Mèo", ignoreCase = true)) {
            selectSpecies("Mèo")
        } else {
            selectSpecies("Chó")
        }

        // Pre-populate if launched directly from a RESERVED booking in Schedule
        val reservedId = intent.getStringExtra("reserved_booking_id")
        if (!reservedId.isNullOrBlank()) {
            repo.bookingDao.getBookingById(reservedId)?.let { prefillFromReservedBooking(it) }
        }

        binding.btnBack.setOnClickListener { finish() }

        // Species Selector
        binding.btnSpeciesDog.setOnClickListener { selectSpecies("Chó") }
        binding.btnSpeciesCat.setOnClickListener { selectSpecies("Mèo") }

        // Dynamic pet preview photo when pet name changes
        binding.etPetName.doAfterTextChanged {
            binding.ivCheckInPetPreview.setImageResource(
                MediaHelper.getPetPhotoRes(it?.toString(), selectedSpecies, binding.etPetBreed.text?.toString())
            )
        }

        // Days stepper
        binding.btnDaysMinus.setOnClickListener {
            if (daysCount > 1) {
                daysCount--
                updatePricePreview()
            }
        }
        binding.btnDaysPlus.setOnClickListener {
            if (daysCount < 30) {
                daysCount++
                updatePricePreview()
            }
        }

        binding.cbSpaAddon.setOnCheckedChangeListener { _, _ -> updatePricePreview() }
        updatePricePreview()

        // Pick from RESERVED bookings (Scenario 2: RESERVED -> CHECKED_IN without duplication)
        binding.btnLoadReserved.setOnClickListener {
            val reservedList = repo.bookingDao.getReservedBookingsForRoom(null)
            if (reservedList.isEmpty()) {
                Toast.makeText(this, "Hiện không có lịch đặt trước (RESERVED) nào đang chờ nhận phòng!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val labels = reservedList.map {
                "${it.id} • ${it.petName} (${it.customerName}) • Phòng ${it.roomCode} • ${it.checkInDate}"
            }.toTypedArray()

            AlertDialog.Builder(this)
                .setTitle("Chọn lịch đặt trước (RESERVED)")
                .setItems(labels) { _, which ->
                    prefillFromReservedBooking(reservedList[which])
                }
                .setNegativeButton("Đóng", null)
                .show()
        }

        // Pick existing customer dialog
        binding.btnFindExistingCustomer.setOnClickListener {
            val customers = repo.customerDao.getAllCustomers()
            if (customers.isEmpty()) return@setOnClickListener
            val labels = customers.map { "${it.name} • ${it.phone} (${it.membershipTier})" }.toTypedArray()
            AlertDialog.Builder(this)
                .setTitle("Chọn khách hàng quen (SQLite)")
                .setItems(labels) { _, idx ->
                    val cust = customers[idx]
                    binding.etCustomerName.setText(cust.name)
                    binding.etCustomerPhone.setText(cust.phone)

                    val pets = repo.petDao.getPetsByCustomerId(cust.id)
                    val pet = pets.firstOrNull()
                    if (pet != null) {
                        selectSpecies(pet.species)
                        binding.etPetName.setText(pet.name)
                        binding.etPetBreed.setText(pet.breed)
                        binding.etPetWeight.setText(pet.weightKg.toString())
                        binding.etDietNotes.setText(pet.dietNotes ?: "")
                        binding.etAllergyNotes.setText(pet.allergyWarning ?: "")
                        binding.ivCheckInPetPreview.setImageResource(
                            MediaHelper.getPetPhotoRes(pet.name, pet.species, pet.breed)
                        )
                    }
                    Toast.makeText(this, "Đã điền hồ sơ khách: ${cust.name}", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Đóng", null)
                .show()
        }

        // Confirm Check-In with Strict Input Validation
        binding.btnConfirmCheckIn.setOnClickListener {
            val customerName = binding.etCustomerName.text.toString().trim()
            val customerPhone = binding.etCustomerPhone.text.toString().trim()
            val petName = binding.etPetName.text.toString().trim()
            val weightText = binding.etPetWeight.text.toString().trim()
            val breed = binding.etPetBreed.text.toString().trim()
            val dietNotes = binding.etDietNotes.text.toString().trim()
            val allergyNotes = binding.etAllergyNotes.text.toString().trim()

            val weightVal = weightText.toDoubleOrNull()
            val loiHoSo = BookingValidationRules.validateHoSoLuuTru(
                tenChuNuoi = customerName,
                soDienThoai = customerPhone,
                tenThuCung = petName,
                canNangKg = weightVal,
                soNgayLuuTru = daysCount,
                daXacNhanDiUng = binding.cbConfirmAllergy.isChecked
            )
            if (loiHoSo != null) {
                val (field, message) = loiHoSo
                when (field) {
                    "ownerName" -> {
                        binding.etCustomerName.error = message
                        binding.etCustomerName.requestFocus()
                    }
                    "phone" -> {
                        binding.etCustomerPhone.error = message
                        binding.etCustomerPhone.requestFocus()
                    }
                    "petName" -> {
                        binding.etPetName.error = message
                        binding.etPetName.requestFocus()
                    }
                    "weight" -> {
                        binding.etPetWeight.error = message
                        binding.etPetWeight.requestFocus()
                    }
                    else -> Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                }
                return@setOnClickListener
            }

            if (customerName.length < 2) {
                binding.etCustomerName.error = "Nhập họ tên chủ nuôi hợp lệ"
                return@setOnClickListener
            }
            val digitsOnly = customerPhone.replace(Regex("[^0-9]"), "")
            if (digitsOnly.length < 9 || digitsOnly.length > 11) {
                binding.etCustomerPhone.error = "Số điện thoại phải từ 9–11 chữ số"
                return@setOnClickListener
            }
            if (petName.isEmpty()) {
                binding.etPetName.error = "Vui lòng nhập tên thú cưng"
                return@setOnClickListener
            }
            if (weightVal == null || weightVal <= 0.0 || weightVal > 100.0) {
                binding.etPetWeight.error = "Cân nặng hợp lệ từ 0.1 - 100 kg"
                return@setOnClickListener
            }
            if (!binding.cbConfirmAllergy.isChecked) {
                Toast.makeText(
                    this,
                    "⚠ Vui lòng tích xác nhận đã đối chiếu dị ứng & tình trạng tiêm ngừa với chủ nuôi!",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            val (success, resultMsg) = repo.checkInTransaction(
                roomCode = roomCode,
                customerName = customerName,
                customerPhone = customerPhone,
                petName = petName,
                species = selectedSpecies,
                breed = breed,
                weightKg = weightVal,
                dietNotes = dietNotes,
                allergyWarning = allergyNotes.ifEmpty { null },
                daysCount = daysCount,
                hasSpa = binding.cbSpaAddon.isChecked,
                existingBookingId = linkedReservedBookingId
            )

            if (success) {
                Toast.makeText(this, "✅ Check-in thành công! Mã đơn: $resultMsg", Toast.LENGTH_LONG).show()
                setResult(RESULT_OK)
                finish()
            } else {
                AlertDialog.Builder(this)
                    .setTitle("⚠ Lỗi Check-in")
                    .setMessage(resultMsg)
                    .setPositiveButton("Đóng", null)
                    .show()
            }
        }
    }

    private fun prefillFromReservedBooking(bk: Booking) {
        val repo = PawsInnRepository.getInstance(this)
        linkedReservedBookingId = bk.id
        binding.tvLinkedBookingBanner.visibility = View.VISIBLE
        binding.tvLinkedBookingBanner.text =
            "🔗 Chuyển tiếp từ Booking đặt trước: ${bk.id} (Phòng ${bk.roomCode}) — Sẽ cập nhật thành CHECKED_IN không tạo trùng!"

        binding.etCustomerName.setText(bk.customerName)
        binding.etCustomerPhone.setText(bk.customerPhone)
        binding.etPetName.setText(bk.petName.substringBefore("(").trim())
        daysCount = bk.daysCount.coerceAtLeast(1)
        binding.cbSpaAddon.isChecked = bk.servicesTotal > 0

        val pet = repo.petDao.getPetByName(bk.petName)
        if (pet != null) {
            selectSpecies(pet.species)
            binding.etPetBreed.setText(pet.breed)
            binding.etPetWeight.setText(pet.weightKg.toString())
            binding.etDietNotes.setText(pet.dietNotes ?: "")
            binding.etAllergyNotes.setText(pet.allergyWarning ?: "")
            binding.ivCheckInPetPreview.setImageResource(
                MediaHelper.getPetPhotoRes(pet.name, pet.species, pet.breed)
            )
        }
        updatePricePreview()
    }

    private fun selectSpecies(species: String) {
        selectedSpecies = species
        if (species.contains("Mèo", ignoreCase = true)) {
            binding.btnSpeciesCat.background = ContextCompat.getDrawable(this, R.drawable.bg_pill_orange)
            binding.btnSpeciesCat.setTextColor(ContextCompat.getColor(this, R.color.white))
            binding.btnSpeciesDog.background = ContextCompat.getDrawable(this, R.drawable.bg_card_white)
            binding.btnSpeciesDog.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        } else {
            binding.btnSpeciesDog.background = ContextCompat.getDrawable(this, R.drawable.bg_pill_orange)
            binding.btnSpeciesDog.setTextColor(ContextCompat.getColor(this, R.color.white))
            binding.btnSpeciesCat.background = ContextCompat.getDrawable(this, R.drawable.bg_card_white)
            binding.btnSpeciesCat.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        }
        binding.ivCheckInPetPreview.setImageResource(
            MediaHelper.getPetPhotoRes(binding.etPetName.text?.toString(), selectedSpecies, binding.etPetBreed.text?.toString())
        )
    }

    private fun updatePricePreview() {
        binding.tvDaysCount.text = "$daysCount ngày"
        val roomTotal = pricePerDay * daysCount
        val spaPrice = if (binding.cbSpaAddon.isChecked) 150000L else 0L
        binding.tvTotalPricePreview.text = MediaHelper.formatVnd(roomTotal + spaPrice)
    }
}
