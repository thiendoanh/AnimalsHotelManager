package com.ute.pawsin

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.ute.pawsin.databinding.ActivityCheckoutSuccessBinding
import com.ute.pawsin.ui.MediaHelper

class CheckoutSuccessActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCheckoutSuccessBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckoutSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val roomCode = intent.getStringExtra("room_code") ?: "P103"
        val customerName = intent.getStringExtra("customer_name") ?: "Anh Dũng"
        val petName = intent.getStringExtra("pet_name") ?: "Milo"
        val paymentMethod = intent.getStringExtra("payment_method") ?: "VietQR Banking"
        val amount = intent.getStringExtra("amount") ?: "650.000 đ"
        val transactionCode = intent.getStringExtra("transaction_code") ?: "#PAW-20261013-09"
        val roomTotal = intent.getLongExtra("room_total", 400000L)
        val serviceTotal = intent.getLongExtra("service_total", 250000L)
        val discountAmount = intent.getLongExtra("discount_amount", 0L)

        val staffName = getSharedPreferences("pawsinn_prefs", MODE_PRIVATE)
            .getString("staff_name", "Hoàng Minh") ?: "Hoàng Minh"

        binding.ivSuccessPetPhoto.setImageResource(MediaHelper.getPetPhotoRes(petName))
        binding.tvSuccessSubtitle.text = "Bé $petName đã hoàn thành kỳ nghỉ và sẵn sàng về với $customerName."
        binding.tvTransactionCode.text = transactionCode
        binding.tvAmountPaid.text = amount
        binding.tvPaidMethod.text = "✔ $paymentMethod"
        binding.tvRoomCleanNotice.text = "Phòng $roomCode đã chuyển trạng thái:\n'Chờ dọn dẹp & khử trùng'"
        binding.tvSuccessStaff.text = "Nhân viên lập hóa đơn: $staffName"

        val receiptText = buildString {
            appendLine("════════ PAWSINN PET HOTEL ════════")
            appendLine("Mã hóa đơn: $transactionCode")
            appendLine("Khách hàng: $customerName")
            appendLine("Thú cưng:   Bé $petName (Phòng $roomCode)")
            appendLine("-----------------------------------")
            appendLine("Tiền phòng:   ${MediaHelper.formatVnd(roomTotal)}")
            appendLine("Dịch vụ Spa:  ${MediaHelper.formatVnd(serviceTotal)}")
            appendLine("Ưu đãi TV:   -${MediaHelper.formatVnd(discountAmount)}")
            appendLine("-----------------------------------")
            appendLine("TỔNG THANH TOÁN: $amount")
            appendLine("Phương thức:  $paymentMethod")
            appendLine("Thu ngân:     $staffName")
            appendLine("═══════════════════════════════════")
            appendLine("Cảm ơn quý khách đã tin tưởng PawsInn!")
        }

        binding.btnPrintVat.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("🖨 Bản xem trước Hóa đơn K80")
                .setMessage(receiptText)
                .setPositiveButton("In ngay") { _, _ ->
                    Toast.makeText(this, "✔ Đã gửi lệnh in đến Xprinter XP-Q200 (Lưu cục bộ)!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Đóng", null)
                .show()
        }

        binding.btnSendZalo.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("🚀 Chia sẻ biên nhận điện tử")
                .setMessage("Nội dung biên nhận gửi cho $customerName:\n\n$receiptText")
                .setPositiveButton("Gửi biên nhận") { _, _ ->
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Hóa đơn PawsInn $transactionCode")
                        putExtra(Intent.EXTRA_TEXT, receiptText)
                    }
                    startActivity(Intent.createChooser(shareIntent, "Gửi hóa đơn qua Zalo / SMS"))
                }
                .setNegativeButton("Đóng", null)
                .show()
        }

        binding.btnReturnHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
            finish()
        }
    }
}
