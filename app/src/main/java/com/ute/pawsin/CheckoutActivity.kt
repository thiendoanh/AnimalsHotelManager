package com.ute.pawsin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.ute.pawsin.database.PawsInnRepository
import com.ute.pawsin.databinding.ActivityCheckoutBinding
import com.ute.pawsin.ui.MediaHelper

class CheckoutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCheckoutBinding
    private var roomCode: String = "P103"
    private var customerName: String = "Anh Dũng"
    private var petName: String = "Milo"
    private var selectedPaymentMethod: String = "VietQR Banking"

    private var roomTotal: Long = 400000L
    private var completedServiceTotal: Long = 0L
    private var discountRatePercent: Int = 0
    private var discountAmount: Long = 0L
    private var finalGrandTotal: Long = 400000L
    private var hasPendingServices: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val repo = PawsInnRepository.getInstance(this)
        roomCode = intent.getStringExtra("room_code") ?: "P103"
        val room = repo.roomDao.getRoomByCode(roomCode)
        val booking = repo.bookingDao.getActiveBookingForRoom(roomCode)

        customerName = intent.getStringExtra("customer_name") ?: booking?.customerName ?: room?.currentCustomerName ?: "Anh Dũng"
        petName = intent.getStringExtra("pet_name") ?: booking?.petName ?: room?.currentPetName ?: "Milo"
        val customer = repo.customerDao.getCustomerByName(customerName)
        val pet = repo.petDao.getPetByName(petName)

        val bookingCode = booking?.id ?: "#BK-20261011-$roomCode"
        val daysCount = booking?.daysCount ?: 2
        val priceSnapshot = booking?.roomPriceSnapshot ?: room?.pricePerDay ?: 200000L
        roomTotal = booking?.roomPriceTotal ?: (priceSnapshot * daysCount)

        binding.ivCheckoutPetPhoto.setImageResource(MediaHelper.getPetPhotoRes(petName, pet?.species, pet?.breed))
        binding.tvCheckoutSubtitle.text = "Phòng $roomCode • Xuất hóa đơn POS"
        binding.tvBillCustomerPet.text = "$customerName – Bé $petName"
        binding.tvBillBookingCode.text = "Mã đơn: $bookingCode"
        binding.tvBillDurationBadge.text = "$daysCount ngày"

        binding.tvRoomFeeTitle.text = "🏨 Tiền phòng $roomCode (${room?.typeName ?: "Standard"})"
        binding.tvRoomFeeSub.text = "Đơn giá chốt ${MediaHelper.formatVnd(priceSnapshot)} × $daysCount ngày"
        binding.tvRoomFeeAmount.text = MediaHelper.formatVnd(roomTotal)

        // Dynamically load ACTUAL booking_services from SQLite
        val allServices = if (booking != null) repo.bookingDao.getBookingServices(booking.id) else emptyList()
        val pendingServices = allServices.filter { it.status == "PENDING" }
        val completedServices = allServices.filter { it.status == "COMPLETED" }
        hasPendingServices = pendingServices.isNotEmpty()

        if (hasPendingServices) {
            binding.tvPendingServiceWarning.visibility = View.VISIBLE
            binding.tvPendingServiceWarning.text =
                "⚠ CÒN ${pendingServices.size} DỊCH VỤ CHƯA HOÀN THÀNH (${pendingServices.joinToString { it.serviceName }})!\n" +
                "Theo quy định, chỉ dịch vụ đã hoàn tất mới được đưa vào hóa đơn. Bấm vào đây để quay lại Chi tiết phòng cập nhật."
            binding.tvPendingServiceWarning.setOnClickListener { finish() }
        } else {
            binding.tvPendingServiceWarning.visibility = View.GONE
        }

        // Render completed service lines
        val container = binding.llBillServicesContainer
        container.removeAllViews()
        if (completedServices.isEmpty()) {
            completedServiceTotal = booking?.servicesTotal ?: 0L
            if (completedServiceTotal > 0L) {
                addServiceBillRow(container, "✨ Dịch vụ Spa & Tiện ích đi kèm", "Đã hoàn tất", completedServiceTotal)
            } else {
                val noSrv = TextView(this).apply {
                    text = "• Không có dịch vụ phát sinh tính phí"
                    setTextColor(ContextCompat.getColor(context, R.color.text_muted))
                    textSize = 12f
                }
                container.addView(noSrv)
            }
        } else {
            completedServiceTotal = completedServices.sumOf { it.totalPrice }
            for (srv in completedServices) {
                addServiceBillRow(container, "✨ ${srv.serviceName}", "SL: ${srv.quantity} • Đã hoàn thành ✔", srv.totalPrice)
            }
        }

        // Loyalty Tier Discount (VIP Vàng 10%, Hội Viên Bạc 5%, Mới 0%)
        val tier = customer?.membershipTier ?: "Mới"
        discountRatePercent = when {
            tier.contains("VIP", true) -> 10
            tier.contains("Bạc", true) -> 5
            else -> 0
        }
        binding.cbApplyVipDiscount.text = if (discountRatePercent > 0) {
            "🎁 Ưu đãi $tier (-$discountRatePercent%)"
        } else {
            "🎁 Ưu đãi thành viên (Chưa đủ hạng)"
        }
        binding.cbApplyVipDiscount.isChecked = discountRatePercent > 0
        binding.cbApplyVipDiscount.isEnabled = discountRatePercent > 0
        binding.cbApplyVipDiscount.setOnCheckedChangeListener { _, _ -> recalculateTotal() }
        recalculateTotal()

        binding.tvCheckoutFooterNotice.text =
            "⚡ Khi xác nhận, hóa đơn duy nhất được lưu & phòng $roomCode tự động chuyển sang 'Chờ dọn dẹp & khử trùng'."

        binding.btnBack.setOnClickListener { finish() }

        fun updatePaymentSelection(selected: View) {
            val normalBg = ContextCompat.getDrawable(this, R.drawable.bg_card_white)
            val activeBg = ContextCompat.getDrawable(this, R.drawable.bg_card_room_occupied)
            binding.btnPayVietQr.background = normalBg
            binding.btnPayCash.background = normalBg
            binding.btnPayCard.background = normalBg
            selected.background = activeBg
        }

        binding.btnPayVietQr.setOnClickListener {
            selectedPaymentMethod = "VietQR Banking"
            updatePaymentSelection(binding.btnPayVietQr)
        }
        binding.btnPayCash.setOnClickListener {
            selectedPaymentMethod = "Tiền mặt (Tại quầy)"
            updatePaymentSelection(binding.btnPayCash)
        }
        binding.btnPayCard.setOnClickListener {
            selectedPaymentMethod = "Thẻ POS (Quẹt thẻ)"
            updatePaymentSelection(binding.btnPayCard)
        }
        updatePaymentSelection(binding.btnPayVietQr)

        binding.btnConfirmCheckout.setOnClickListener {
            if (hasPendingServices) {
                AlertDialog.Builder(this)
                    .setTitle("Chưa thể thanh toán")
                    .setMessage("Vẫn còn dịch vụ đang ở trạng thái CHỜ LÀM (PENDING). Vui lòng quay lại màn Chi tiết phòng để hoàn thành hoặc hủy hợp lệ trước khi chốt hóa đơn!")
                    .setPositiveButton("Quay lại Chi tiết phòng") { _, _ -> finish() }
                    .setNegativeButton("Đóng", null)
                    .show()
                return@setOnClickListener
            }

            // Prevent double-tap while committing
            binding.btnConfirmCheckout.isEnabled = false

            val staffName = getSharedPreferences("pawsinn_prefs", MODE_PRIVATE)
                .getString("staff_name", "Hoàng Minh") ?: "Hoàng Minh"

            val result = repo.checkOutTransaction(
                roomCode = roomCode,
                customerName = customerName,
                petName = petName,
                paymentMethod = selectedPaymentMethod,
                discountAmount = discountAmount,
                issuedBy = staffName
            )

            if (!result.success || result.invoiceCode == null) {
                binding.btnConfirmCheckout.isEnabled = true
                Toast.makeText(this, "❌ ${result.errorMessage ?: "Không thể thanh toán"}", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (result.wasAlreadyInvoiced) {
                Toast.makeText(this, "ℹ Đơn đã được chốt hóa đơn ${result.invoiceCode} (không tạo trùng)!", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "✔ Đã xuất hóa đơn ${result.invoiceCode} & chuyển phòng $roomCode sang CHỜ DỌN!", Toast.LENGTH_SHORT).show()
            }

            val intent = Intent(this, CheckoutSuccessActivity::class.java).apply {
                putExtra("room_code", roomCode)
                putExtra("customer_name", customerName)
                putExtra("pet_name", petName)
                putExtra("payment_method", selectedPaymentMethod)
                putExtra("amount", MediaHelper.formatVnd(finalGrandTotal))
                putExtra("transaction_code", result.invoiceCode)
                putExtra("room_total", roomTotal)
                putExtra("service_total", completedServiceTotal)
                putExtra("discount_amount", discountAmount)
            }
            startActivity(intent)
            finish()
        }
    }

    private fun recalculateTotal() {
        val subtotal = roomTotal + completedServiceTotal
        discountAmount = if (binding.cbApplyVipDiscount.isChecked && discountRatePercent > 0) {
            (subtotal * discountRatePercent) / 100L
        } else 0L
        finalGrandTotal = (subtotal - discountAmount).coerceAtLeast(0L)
        binding.tvDiscountAmount.text = "- ${MediaHelper.formatVnd(discountAmount)}"
        binding.tvCheckoutTotal.text = MediaHelper.formatVnd(finalGrandTotal)
    }

    private fun addServiceBillRow(parent: LinearLayout, title: String, sub: String, amount: Long) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.topMargin = 16
            layoutParams = lp
        }
        val leftCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val t1 = TextView(this).apply {
            text = title
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            textSize = 13f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        val t2 = TextView(this).apply {
            text = sub
            setTextColor(ContextCompat.getColor(context, R.color.status_green_dark))
            textSize = 11f
        }
        leftCol.addView(t1)
        leftCol.addView(t2)

        val amt = TextView(this).apply {
            text = MediaHelper.formatVnd(amount)
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            textSize = 13f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        row.addView(leftCol)
        row.addView(amt)
        parent.addView(row)
    }
}
