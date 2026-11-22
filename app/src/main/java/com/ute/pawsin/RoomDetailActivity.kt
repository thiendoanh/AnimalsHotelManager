package com.ute.pawsin

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.ute.pawsin.database.PawsInnRepository
import com.ute.pawsin.databinding.ActivityRoomDetailBinding
import com.ute.pawsin.model.BookingServiceItem
import com.ute.pawsin.model.CareLog
import com.ute.pawsin.ui.MediaHelper
import com.ute.pawsin.ui.adapters.CareLogAdapter
import java.text.SimpleDateFormat
import java.util.Locale

class RoomDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRoomDetailBinding
    private var roomCode: String = "P103"
    private var activeBookingId: String = "#BK-20261011-P103"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRoomDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        roomCode = intent.getStringExtra("room_code") ?: "P103"
        binding.btnBack.setOnClickListener { finish() }

        loadRoomDetails()
    }

    override fun onResume() {
        super.onResume()
        loadRoomDetails()
    }

    private fun loadRoomDetails() {
        val repo = PawsInnRepository.getInstance(this)
        val room = repo.roomDao.getRoomByCode(roomCode)
        val activeBooking = repo.bookingDao.getActiveBookingForRoom(roomCode)

        binding.ivRoomDetailPhoto.setImageResource(MediaHelper.getRoomPhotoRes(roomCode, room?.typeName))
        binding.tvRoomTitle.text = "Chi tiết phòng $roomCode"
        binding.tvRoomSubtitle.text = "${room?.typeName ?: "Khu VIP"} • ${MediaHelper.formatVnd(room?.pricePerDay ?: 200000L)}/ngày"

        val customerName = activeBooking?.customerName ?: room?.currentCustomerName ?: "Anh Dũng"
        val petName = activeBooking?.petName ?: room?.currentPetName ?: "Milo"
        val pet = repo.petDao.getPetByName(petName)
        val customer = repo.customerDao.getCustomerByName(customerName)

        activeBookingId = activeBooking?.id ?: "#BK-20261011-$roomCode"
        binding.tvBookingIdBadge.text = activeBookingId

        binding.ivRoomPetPhoto.setImageResource(MediaHelper.getPetPhotoRes(petName, pet?.species, pet?.breed))
        binding.tvPetName.text = petName
        binding.tvPetBreed.text = pet?.breed ?: if (roomCode == "P104") "Mèo Anh Lông Ngắn (ALN)" else "Golden Retriever / Corgi mix"
        binding.tvPetAge.text = "🎂 ${pet?.age ?: "2 tuổi"}"
        binding.tvPetWeight.text = "⚖ ${pet?.weightKg ?: 12.4} kg"
        binding.tvPetVaccineBadge.text = "💉 Tiêm ngừa: ${pet?.vaccinationStatus ?: "Đủ"}"

        // Allergy Warning strip
        if (!pet?.allergyWarning.isNullOrBlank()) {
            binding.tvRoomAllergyAlert.visibility = View.VISIBLE
            binding.tvRoomAllergyAlert.text = "⚠ CẢNH BÁO DỊ ỨNG: ${pet?.allergyWarning}"
        } else {
            binding.tvRoomAllergyAlert.visibility = View.GONE
        }

        binding.tvCustomerName.text = "👤 Chủ nuôi: $customerName"
        val phone = activeBooking?.customerPhone?.ifEmpty { null }
            ?: pet?.customerPhone?.ifEmpty { null }
            ?: customer?.phone
            ?: "0988 567 890"
        binding.tvCustomerPhone.text = "📞 $phone"
        binding.tvCustomerPhone.setOnClickListener {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
        }

        binding.tvStayCheckIn.text = activeBooking?.checkInDate ?: "11/10/2026 • 10:00"
        binding.tvStayCheckOut.text = activeBooking?.checkOutDate ?: (room?.notice?.replace("Trả phòng: ", "") ?: "Hôm nay • 17:00")

        // Render In-Stay Services (Required by Report 1)
        renderInStayServices(repo)

        binding.btnAddInStayService.setOnClickListener {
            showAddServiceDialog(repo)
        }

        // Care Logs from SQLite
        val logs = repo.careLogDao.getCareLogs(activeBookingId)
        val displayLogs = if (logs.isNotEmpty()) logs else listOf(
            CareLog(1, "Đã nhận phòng & ổn định", "Bé khỏe mạnh, ăn uống bình thường", "10:00", true)
        )
        binding.tvCareLogCount.text = "${displayLogs.size} hoạt động ✓"
        binding.rvCareLogs.layoutManager = LinearLayoutManager(this)
        binding.rvCareLogs.adapter = CareLogAdapter(displayLogs)

        binding.btnAddCareLog.setOnClickListener {
            showAddCareLogDialog(repo)
        }

        binding.btnViewPassport.setOnClickListener {
            val intent = Intent(this, PetPassportActivity::class.java).apply {
                putExtra("pet_name", petName)
                putExtra("room_code", roomCode)
                putExtra("booking_id", activeBookingId)
            }
            startActivity(intent)
        }

        binding.btnProceedCheckout.setOnClickListener {
            val intent = Intent(this, CheckoutActivity::class.java).apply {
                putExtra("room_code", roomCode)
                putExtra("customer_name", customerName)
                putExtra("pet_name", petName)
            }
            startActivity(intent)
        }
    }

    private fun renderInStayServices(repo: PawsInnRepository) {
        val container = binding.llInStayServicesContainer
        container.removeAllViews()
        val services = repo.bookingDao.getBookingServices(activeBookingId)

        if (services.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = "Chưa có dịch vụ phát sinh nào. Bấm '+ Thêm dịch vụ' nếu bé sử dụng Spa/Snack."
                setTextColor(ContextCompat.getColor(context, R.color.text_muted))
                textSize = 12f
                setPadding(4, 6, 4, 6)
            }
            container.addView(emptyTv)
        } else {
            for (srv in services) {
                container.addView(buildServiceRow(srv, repo))
            }
        }

        val completedSum = services.filter { it.status == "COMPLETED" }.sumOf { it.totalPrice }
        val pendingCount = services.count { it.status == "PENDING" }
        val suffix = if (pendingCount > 0) " • ⚠ $pendingCount chờ làm" else ""
        binding.tvInStayServicesSubtotal.text = "Dịch vụ hoàn thành: ${MediaHelper.formatVnd(completedSum)}$suffix"
    }

    private fun buildServiceRow(srv: BookingServiceItem, repo: PawsInnRepository): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(24, 18, 24, 18)
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.bottomMargin = 14
            layoutParams = lp
            background = ContextCompat.getDrawable(
                context,
                when (srv.status) {
                    "COMPLETED" -> R.drawable.bg_card_room_available
                    "CANCELLED" -> R.drawable.bg_alert_banner
                    else -> R.drawable.bg_card_room_cleaning
                }
            )
        }

        val infoCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val titleTv = TextView(this).apply {
            text = "${srv.serviceName} (x${srv.quantity})"
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            textSize = 13f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val priceTv = TextView(this).apply {
            text = MediaHelper.formatVnd(srv.totalPrice)
            setTextColor(ContextCompat.getColor(context, R.color.primary))
            textSize = 12f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        infoCol.addView(titleTv)
        infoCol.addView(priceTv)

        val statusPill = TextView(this).apply {
            text = when (srv.status) {
                "COMPLETED" -> "✔ Hoàn thành"
                "CANCELLED" -> "✖ Đã hủy"
                else -> "⏱ Chờ làm"
            }
            textSize = 10f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(20, 8, 20, 8)
            setTextColor(ContextCompat.getColor(context, R.color.white))
            background = ContextCompat.getDrawable(
                context,
                when (srv.status) {
                    "COMPLETED" -> R.drawable.bg_pill_green
                    "CANCELLED" -> R.drawable.bg_pill_red
                    else -> R.drawable.bg_pill_gold
                }
            )
        }

        row.addView(infoCol)
        row.addView(statusPill)

        row.setOnClickListener {
            val options = arrayOf(
                "✔ Đánh dấu ĐÃ HOÀN THÀNH (Đưa vào hóa đơn)",
                "⏱ Chuyển về CHỜ THỰC HIỆN",
                "✖ Hủy dịch vụ này (Không tính phí)"
            )
            AlertDialog.Builder(this)
                .setTitle("Cập nhật: ${srv.serviceName}")
                .setItems(options) { _, which ->
                    val newStatus = when (which) {
                        0 -> "COMPLETED"
                        1 -> "PENDING"
                        else -> "CANCELLED"
                    }
                    repo.bookingDao.updateBookingServiceStatus(srv.id, activeBookingId, newStatus)
                    renderInStayServices(repo)
                    Toast.makeText(this, "Đã cập nhật trạng thái dịch vụ!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Đóng", null)
                .show()
        }

        return row
    }

    private fun showAddServiceDialog(repo: PawsInnRepository) {
        val catalog = repo.bookingDao.getAllServices()
        if (catalog.isEmpty()) {
            Toast.makeText(this, "Danh mục dịch vụ đang trống!", Toast.LENGTH_SHORT).show()
            return
        }
        val labels = catalog.map { "${it.name} — ${MediaHelper.formatVnd(it.unitPrice)}" }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Thêm dịch vụ phát sinh (In-stay)")
            .setItems(labels) { _, which ->
                val chosen = catalog[which]
                AlertDialog.Builder(this)
                    .setTitle("Trạng thái dịch vụ: ${chosen.name}")
                    .setMessage("Chọn trạng thái ghi nhận (chỉ dịch vụ ĐÃ HOÀN THÀNH mới được cộng vào hóa đơn Check-out):")
                    .setPositiveButton("✔ Đã hoàn thành ngay") { _, _ ->
                        repo.bookingDao.addBookingService(activeBookingId, chosen.id, chosen.name, chosen.unitPrice, 1, "COMPLETED")
                        renderInStayServices(repo)
                        Toast.makeText(this, "Đã thêm dịch vụ '${chosen.name}' (Hoàn thành)", Toast.LENGTH_SHORT).show()
                    }
                    .setNeutralButton("⏱ Đang chờ làm (PENDING)") { _, _ ->
                        repo.bookingDao.addBookingService(activeBookingId, chosen.id, chosen.name, chosen.unitPrice, 1, "PENDING")
                        renderInStayServices(repo)
                        Toast.makeText(this, "Đã giao việc '${chosen.name}' cho Caregiver (PENDING)", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Hủy", null)
                    .show()
            }
            .setNegativeButton("Đóng", null)
            .show()
    }

    private fun showAddCareLogDialog(repo: PawsInnRepository) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val etTitle = EditText(this).apply { hint = "Hoạt động (VD: Đã cho ăn trưa, Tắm sấy...)" }
        val etDesc = EditText(this).apply { hint = "Ghi chú chi tiết (VD: Bé ăn hết bát, vui vẻ)" }
        layout.addView(etTitle)
        layout.addView(etDesc)

        AlertDialog.Builder(this)
            .setTitle("Ghi nhật ký chăm sóc mới")
            .setView(layout)
            .setPositiveButton("Lưu nhật ký") { _, _ ->
                val title = etTitle.text.toString().trim()
                val desc = etDesc.text.toString().trim()
                if (title.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập tên hoạt động!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val nowTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(System.currentTimeMillis())
                val empId = getSharedPreferences("pawsinn_prefs", MODE_PRIVATE).getInt("employee_db_id", 1)
                repo.careLogDao.insertCareLog(activeBookingId, title, desc.ifEmpty { "Hoàn tất tốt" }, nowTime, empId)
                loadRoomDetails()
                Toast.makeText(this, "✔ Đã lưu nhật ký chăm sóc vào SQLite!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
