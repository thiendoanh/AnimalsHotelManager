package com.ute.pawsin

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.ute.pawsin.database.PawsInnRepository
import com.ute.pawsin.databinding.ActivityCustomerDetailBinding
import com.ute.pawsin.model.Customer
import com.ute.pawsin.ui.MediaHelper
import com.ute.pawsin.ui.adapters.PetAdapter

class CustomerDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCustomerDetailBinding
    private var customerId: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCustomerDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        customerId = intent.getIntExtra("customer_id", 1)
        binding.btnBack.setOnClickListener { finish() }

        loadCustomerData()
    }

    override fun onResume() {
        super.onResume()
        loadCustomerData()
    }

    private fun loadCustomerData() {
        val repo = PawsInnRepository.getInstance(this)
        val allCustomers = repo.customerDao.getAllCustomers()
        val customer = repo.customerDao.getCustomerById(customerId) ?: allCustomers.firstOrNull() ?: return
        customerId = customer.id

        val cleanName = customer.name.replace("Chị ", "").replace("Anh ", "").trim()
        binding.tvCustomerHeroInitial.text = cleanName.firstOrNull()?.uppercase() ?: "M"
        binding.tvCustomerDetailName.text = customer.name
        val addrInfo = if (customer.address.isNotBlank()) " • ${customer.address}" else ""
        binding.tvCustomerDetailSub.text = "Tham gia ${customer.joinedDate}$addrInfo"
        binding.tvMembershipBadge.text = "👑 ${customer.membershipTier}"

        when {
            customer.membershipTier.contains("VIP", ignoreCase = true) -> {
                binding.tvMembershipBadge.background = ContextCompat.getDrawable(this, R.drawable.bg_pill_gold)
            }
            customer.membershipTier.contains("Bạc", ignoreCase = true) -> {
                binding.tvMembershipBadge.background = ContextCompat.getDrawable(this, R.drawable.bg_pill_blue_light)
                binding.tvMembershipBadge.setTextColor(ContextCompat.getColor(this, R.color.status_blue_dark))
            }
            else -> {
                binding.tvMembershipBadge.background = ContextCompat.getDrawable(this, R.drawable.bg_pill_green)
            }
        }

        val petsForCustomer = repo.petDao.getPetsByCustomerId(customer.id)
        binding.tvTotalBookings.text = customer.totalBookings.toString()
        binding.tvLoyaltyPoints.text = String.format("%,d", customer.points)
        binding.tvPetsCount.text = petsForCustomer.size.toString()
        binding.tvContactPhone.text = customer.phone

        binding.btnCallCustomer.setOnClickListener {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${customer.phone}")))
        }

        binding.btnChatCustomer.setOnClickListener {
            val smsIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${customer.phone}")).apply {
                putExtra("sms_body", "PawsInn xin chào ${customer.name}! ")
            }
            startActivity(smsIntent)
        }

        val petAdapter = PetAdapter(petsForCustomer) { pet ->
            val intent = Intent(this, PetPassportActivity::class.java).apply {
                putExtra("pet_name", pet.name)
            }
            startActivity(intent)
        }
        binding.rvCustomerPets.layoutManager = LinearLayoutManager(this)
        binding.rvCustomerPets.adapter = petAdapter

        // Load real booking history for this customer
        val bkContainer = binding.llCustomerBookings
        bkContainer.removeAllViews()
        val bookings = repo.bookingDao.getBookingsByCustomer(customer.id, customer.name)
        if (bookings.isEmpty()) {
            bkContainer.addView(TextView(this).apply {
                text = "Chưa có lượt đặt phòng nào."
                setTextColor(ContextCompat.getColor(context, R.color.text_muted))
                textSize = 12f
            })
        } else {
            for (bk in bookings.take(5)) {
                val item = TextView(this).apply {
                    text = "${bk.id} • Phòng ${bk.roomCode} • Bé ${bk.petName}\n${bk.checkInDate} ➔ ${MediaHelper.formatVnd(bk.grandTotal)} [${bk.status}]"
                    textSize = 12f
                    setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                    background = ContextCompat.getDrawable(context, R.drawable.bg_card_white)
                    setPadding(28, 20, 28, 20)
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    lp.bottomMargin = 14
                    layoutParams = lp
                }
                bkContainer.addView(item)
            }
        }

        binding.btnNewBookingForCustomer.setOnClickListener {
            val intent = Intent(this, CreateBookingActivity::class.java).apply {
                putExtra("customer_id", customer.id)
            }
            startActivity(intent)
        }

        binding.btnAddPetForCustomer.setOnClickListener {
            showAddPetDialog(repo, customer)
        }

        binding.btnEditCustomer.setOnClickListener {
            showEditCustomerDialog(repo, customer)
        }
    }

    private fun showEditCustomerDialog(repo: PawsInnRepository, customer: Customer) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val etName = EditText(this).apply { hint = "Họ tên"; setText(customer.name) }
        val etPhone = EditText(this).apply {
            hint = "Số điện thoại"
            inputType = InputType.TYPE_CLASS_PHONE
            setText(customer.phone)
        }
        val etAddress = EditText(this).apply { hint = "Địa chỉ"; setText(customer.address) }
        val etPoints = EditText(this).apply {
            hint = "Điểm thưởng"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(customer.points.toString())
        }
        val tiers = arrayOf("Mới", "Hội Viên Bạc", "VIP Vàng")
        val spTier = Spinner(this).apply {
            adapter = ArrayAdapter(this@CustomerDetailActivity, android.R.layout.simple_spinner_dropdown_item, tiers)
            setSelection(tiers.indexOf(customer.membershipTier).coerceAtLeast(0))
        }
        layout.addView(etName)
        layout.addView(etPhone)
        layout.addView(etAddress)
        layout.addView(etPoints)
        layout.addView(spTier)

        AlertDialog.Builder(this)
            .setTitle("Cập nhật hồ sơ & điểm thưởng")
            .setView(layout)
            .setPositiveButton("Lưu thay đổi") { _, _ ->
                val name = etName.text.toString().trim()
                val phone = etPhone.text.toString().trim()
                val pts = etPoints.text.toString().toIntOrNull() ?: customer.points
                if (name.length < 2 || phone.replace(Regex("[^0-9]"), "").length < 9) {
                    Toast.makeText(this, "⚠ Họ tên hoặc số điện thoại không hợp lệ!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                repo.customerDao.updateCustomer(
                    customer.id, name, phone, etAddress.text.toString(), tiers[spTier.selectedItemPosition], pts
                )
                Toast.makeText(this, "✔ Đã cập nhật hồ sơ khách hàng vào SQLite!", Toast.LENGTH_SHORT).show()
                loadCustomerData()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showAddPetDialog(repo: PawsInnRepository, customer: Customer) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val etName = EditText(this).apply { hint = "Tên thú cưng (VD: Bông, Mun...)" }
        val speciesArr = arrayOf("Chó", "Mèo")
        val spSpecies = Spinner(this).apply {
            adapter = ArrayAdapter(this@CustomerDetailActivity, android.R.layout.simple_spinner_dropdown_item, speciesArr)
        }
        val etBreed = EditText(this).apply { hint = "Giống (VD: Poodle, Mèo ALN...)" }
        val etAge = EditText(this).apply { hint = "Tuổi (VD: 1 tuổi)"; setText("1 tuổi") }
        val etWeight = EditText(this).apply {
            hint = "Cân nặng (kg)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText("4.0")
        }
        val etAllergy = EditText(this).apply { hint = "Cảnh báo dị ứng (để trống nếu không có)" }
        val etDiet = EditText(this).apply { hint = "Chế độ ăn uống" }

        layout.addView(etName)
        layout.addView(spSpecies)
        layout.addView(etBreed)
        layout.addView(etAge)
        layout.addView(etWeight)
        layout.addView(etAllergy)
        layout.addView(etDiet)

        AlertDialog.Builder(this)
            .setTitle("Thêm thú cưng cho ${customer.name}")
            .setView(layout)
            .setPositiveButton("Thêm vào SQLite") { _, _ ->
                val pName = etName.text.toString().trim()
                val w = etWeight.text.toString().toDoubleOrNull()
                if (pName.isEmpty() || w == null || w <= 0.0) {
                    Toast.makeText(this, "⚠ Vui lòng nhập tên thú cưng và cân nặng > 0!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                repo.petDao.insertPet(
                    customerId = customer.id,
                    petName = pName,
                    species = speciesArr[spSpecies.selectedItemPosition],
                    breed = etBreed.text.toString().ifBlank { "Thuần chủng" },
                    age = etAge.text.toString(),
                    weightKg = w,
                    allergyWarning = etAllergy.text.toString(),
                    dietNotes = etDiet.text.toString()
                )
                Toast.makeText(this, "✔ Đã thêm bé $pName cho ${customer.name}!", Toast.LENGTH_SHORT).show()
                loadCustomerData()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
