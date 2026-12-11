package com.ute.pawsin

import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.ute.pawsin.database.PawsInnRepository
import com.ute.pawsin.databinding.ActivityPetPassportBinding
import com.ute.pawsin.model.CarePlanItem
import com.ute.pawsin.model.Pet
import com.ute.pawsin.ui.MediaHelper
import com.ute.pawsin.ui.adapters.CarePlanAdapter

class PetPassportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPetPassportBinding
    private var petName: String = "Milo"
    private var resolvedBookingId: String = "#BK-20261011-P103"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPetPassportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        petName = intent.getStringExtra("pet_name") ?: "Milo"
        binding.btnBack.setOnClickListener { finish() }

        loadPassport()
    }

    private fun loadPassport() {
        val repo = PawsInnRepository.getInstance(this)
        val pet = repo.petDao.getPetByName(petName) ?: repo.petDao.getAllPets().first()
        petName = pet.name

        val roomLabel = pet.currentRoomCode ?: intent.getStringExtra("room_code") ?: "Ngoại trú"
        binding.tvPetPassportName.text = "Hồ Sơ Sức Khỏe ($roomLabel)"
        binding.ivPassportPetPhoto.setImageResource(MediaHelper.getPetPhotoRes(pet.name, pet.species, pet.breed))
        binding.tvPassportPetName.text = if (pet.name.startsWith("Bé ", true)) pet.name else "Bé ${pet.name}"
        binding.tvPassportStatusPill.text = "● ${pet.status}"
        binding.tvPassportPetBreed.text =
            "Chủ nuôi: ${pet.customerName} • ${pet.breed}\n${pet.age} • ${pet.weightKg} kg • Tiêm phòng: ${pet.vaccinationStatus}"

        binding.tvMetricWeight.text = "${pet.weightKg} kg"
        binding.tvMetricTemp.text = pet.temperature
        binding.tvDewormDate.text = pet.dewormingDate
        binding.tvVetName.text = pet.doctorName

        // Dynamic Allergy Alert Banner (Red if allergy exists, Green if safe!)
        if (!pet.allergyWarning.isNullOrBlank()) {
            binding.cardAllergyWarning.background = ContextCompat.getDrawable(this, R.drawable.bg_alert_banner)
            binding.tvAllergyWarningTitle.text = "⚠ CẢNH BÁO DỊ ỨNG NGHIÊM TRỌNG"
            binding.tvAllergyWarningTitle.setTextColor(ContextCompat.getColor(this, R.color.status_red_dark))
            binding.tvAllergyWarningText.text = "🚫 ${pet.allergyWarning}"
            binding.tvAllergyWarningText.setTextColor(ContextCompat.getColor(this, R.color.status_red_dark))
            binding.ivAllergyIcon.setImageResource(R.drawable.ic_warning_circle)
            binding.ivAllergyIcon.setColorFilter(ContextCompat.getColor(this, R.color.status_red))
        } else {
            binding.cardAllergyWarning.background = ContextCompat.getDrawable(this, R.drawable.bg_card_room_available)
            binding.tvAllergyWarningTitle.text = "✔ AN TOÀN DỊ ỨNG & THỰC PHẨM"
            binding.tvAllergyWarningTitle.setTextColor(ContextCompat.getColor(this, R.color.status_green_dark))
            binding.tvAllergyWarningText.text = "Bé ${pet.name} không có tiền sử dị ứng thực phẩm hay thuốc thú y."
            binding.tvAllergyWarningText.setTextColor(ContextCompat.getColor(this, R.color.status_green_dark))
            binding.ivAllergyIcon.setImageResource(R.drawable.ic_check_circle)
            binding.ivAllergyIcon.setColorFilter(ContextCompat.getColor(this, R.color.status_green))
        }

        binding.tvDietNotes.text = pet.dietNotes ?: "Ăn hạt Royal Canin tiêu chuẩn + nước lọc sạch"

        // Render REAL Vaccination Records from SQLite pet_health_records
        renderVaccines(repo, pet)

        binding.btnAddVaccine.setOnClickListener { showAddVaccineDialog(repo, pet) }
        binding.btnEditPassport.setOnClickListener { showEditHealthDialog(repo, pet) }

        // Resolve active booking ID for this pet
        val passedBookingId = intent.getStringExtra("booking_id")
        val activeBooking = if (!pet.currentRoomCode.isNullOrEmpty()) {
            repo.bookingDao.getActiveBookingForRoom(pet.currentRoomCode!!)
        } else null
        resolvedBookingId = passedBookingId
            ?: activeBooking?.id
            ?: if (pet.name.equals("Mimi", true)) "#BK-20261011-P104" else "#BK-20261011-P103"

        val staffName = getSharedPreferences("pawsinn_prefs", MODE_PRIVATE)
            .getString("staff_name", "Hoàng Minh") ?: "Hoàng Minh"
        val empId = getSharedPreferences("pawsinn_prefs", MODE_PRIVATE).getInt("employee_db_id", 1)

        val carePlanList = repo.careLogDao.getCarePlanItems(resolvedBookingId).toMutableList()

        fun updateProgressBadge(items: List<CarePlanItem>) {
            val done = items.count { it.status == "COMPLETED" }
            binding.tvCarePlanProgressCount.text = "$done/${items.size} việc ✓"
        }
        updateProgressBadge(carePlanList)

        val adapter = CarePlanAdapter(carePlanList) { item ->
            val newStatus = when (item.status) {
                "PENDING" -> "IN_PROGRESS"
                "IN_PROGRESS" -> "COMPLETED"
                else -> "PENDING"
            }
            item.status = newStatus
            repo.careLogDao.updateCarePlanStatus(item.id, newStatus, staffName)
            if (newStatus == "COMPLETED") {
                repo.careLogDao.insertCareLog(
                    bookingId = resolvedBookingId,
                    title = "Hoàn thành: ${item.title}",
                    description = "${item.note} (Thực hiện: $staffName)",
                    time = item.scheduledTime,
                    employeeId = empId
                )
            }
            updateProgressBadge(carePlanList)
            binding.rvCarePlan.adapter?.notifyDataSetChanged()
            val statusVi = when (newStatus) {
                "COMPLETED" -> "Đã hoàn thành ✓"
                "IN_PROGRESS" -> "Đang thực hiện ⏱"
                else -> "Chờ thực hiện"
            }
            Toast.makeText(this, "${item.title}: $statusVi", Toast.LENGTH_SHORT).show()
        }

        binding.rvCarePlan.layoutManager = LinearLayoutManager(this)
        binding.rvCarePlan.adapter = adapter

        binding.btnAddCarePlanTask.setOnClickListener {
            showAddCareTaskDialog(repo, staffName)
        }

        binding.btnSavePassport.setOnClickListener {
            Toast.makeText(this, "✔ Đã đồng bộ Smart Care Passport của bé ${pet.name} vào SQLite!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun renderVaccines(repo: PawsInnRepository, pet: Pet) {
        val container = binding.llVaccinesContainer
        container.removeAllViews()
        val records = repo.petDao.getHealthRecords(pet.id)
        if (records.isEmpty()) {
            container.addView(TextView(this).apply {
                text = "Chưa có lịch sử tiêm chủng. Bấm '+ Thêm mũi tiêm' để bổ sung."
                setTextColor(ContextCompat.getColor(context, R.color.text_muted))
                textSize = 12f
                setPadding(6, 8, 6, 8)
            })
            return
        }
        for (rec in records) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(28, 22, 28, 22)
                background = ContextCompat.getDrawable(
                    context,
                    if (rec.isValid) R.drawable.bg_card_room_available else R.drawable.bg_card_room_cleaning
                )
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                lp.bottomMargin = 16
                layoutParams = lp
            }
            val infoCol = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            infoCol.addView(TextView(this).apply {
                text = "💉 ${rec.title}"
                textSize = 13f
                setTypeface(null, android.graphics.Typeface.BOLD)
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            })
            infoCol.addView(TextView(this).apply {
                text = rec.detail
                textSize = 11f
                setTextColor(ContextCompat.getColor(context, if (rec.isValid) R.color.status_green_dark else R.color.accent_gold_dark))
            })
            val badge = TextView(this).apply {
                text = if (rec.isValid) "Hợp lệ ✔" else "Sắp tới"
                textSize = 10f
                setTypeface(null, android.graphics.Typeface.BOLD)
                setTextColor(ContextCompat.getColor(context, R.color.white))
                setPadding(20, 8, 20, 8)
                background = ContextCompat.getDrawable(
                    context,
                    if (rec.isValid) R.drawable.bg_pill_green else R.drawable.bg_pill_gold
                )
            }
            card.addView(infoCol)
            card.addView(badge)
            container.addView(card)
        }
    }

    private fun showEditHealthDialog(repo: PawsInnRepository, pet: Pet) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val etWeight = EditText(this).apply {
            hint = "Cân nặng (kg)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(pet.weightKg.toString())
        }
        val etTemp = EditText(this).apply { hint = "Thân nhiệt (VD: 38.5°C)"; setText(pet.temperature) }
        val etDeworm = EditText(this).apply { hint = "Ngày tẩy giun (VD: 15/09)"; setText(pet.dewormingDate) }
        val etAllergy = EditText(this).apply { hint = "Cảnh báo dị ứng (để trống nếu an toàn)"; setText(pet.allergyWarning ?: "") }
        val etDiet = EditText(this).apply { hint = "Khẩu phần & chế độ ăn"; setText(pet.dietNotes ?: "") }

        layout.addView(etWeight)
        layout.addView(etTemp)
        layout.addView(etDeworm)
        layout.addView(etAllergy)
        layout.addView(etDiet)

        AlertDialog.Builder(this)
            .setTitle("Cập nhật hồ sơ sức khỏe: ${pet.name}")
            .setView(layout)
            .setPositiveButton("Lưu SQLite") { _, _ ->
                val w = etWeight.text.toString().toDoubleOrNull()
                if (w == null || w <= 0.0 || w > 100.0) {
                    Toast.makeText(this, "⚠ Cân nặng không hợp lệ!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                repo.petDao.updatePetHealthProfile(
                    pet.id, w, etTemp.text.toString(), etDeworm.text.toString(),
                    etAllergy.text.toString(), etDiet.text.toString()
                )
                Toast.makeText(this, "✔ Đã cập nhật chỉ số sức khỏe của bé ${pet.name}!", Toast.LENGTH_SHORT).show()
                loadPassport()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showAddVaccineDialog(repo: PawsInnRepository, pet: Pet) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val etTitle = EditText(this).apply { hint = "Tên vắc-xin (VD: Vắc-xin 5 bệnh)" }
        val etDate = EditText(this).apply { hint = "Ngày tiêm (VD: 10/10/2026)"; setText("10/10/2026") }
        val etExp = EditText(this).apply { hint = "Ngày hết hạn (VD: 10/10/2027)"; setText("10/10/2027") }
        layout.addView(etTitle)
        layout.addView(etDate)
        layout.addView(etExp)

        AlertDialog.Builder(this)
            .setTitle("Thêm mũi tiêm chủng cho ${pet.name}")
            .setView(layout)
            .setPositiveButton("Thêm mũi tiêm") { _, _ ->
                val title = etTitle.text.toString().trim()
                if (title.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập tên vắc-xin!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                repo.petDao.insertHealthRecord(pet.id, title, etDate.text.toString(), etExp.text.toString())
                Toast.makeText(this, "✔ Đã lưu mũi tiêm vào sổ sức khỏe!", Toast.LENGTH_SHORT).show()
                loadPassport()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showAddCareTaskDialog(repo: PawsInnRepository, staffName: String) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val etTitle = EditText(this).apply { hint = "Nhiệm vụ (VD: Cho ăn bữa tối 100g)" }
        val etNote = EditText(this).apply { hint = "Ghi chú (VD: Trộn thêm men tiêu hóa)" }
        val etTime = EditText(this).apply { hint = "Giờ hẹn (VD: 19:00)"; setText("19:00") }
        layout.addView(etTitle)
        layout.addView(etNote)
        layout.addView(etTime)

        AlertDialog.Builder(this)
            .setTitle("Thêm nhiệm vụ chăm sóc")
            .setView(layout)
            .setPositiveButton("Thêm nhiệm vụ") { _, _ ->
                val title = etTitle.text.toString().trim()
                if (title.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập tên nhiệm vụ!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                repo.careLogDao.insertCarePlanItem(
                    resolvedBookingId, title, etNote.text.toString().ifBlank { "Theo lịch trình chăm sóc" },
                    etTime.text.toString().ifBlank { "18:00" }, staffName
                )
                Toast.makeText(this, "✔ Đã thêm vào Smart Care Passport!", Toast.LENGTH_SHORT).show()
                loadPassport()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
