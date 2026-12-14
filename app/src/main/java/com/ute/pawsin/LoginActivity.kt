package com.ute.pawsin

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.ute.pawsin.database.PawsInnRepository
import com.ute.pawsin.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private var selectedShift: String = "Ca Sáng (07:00 - 15:00)"
    private var isPasswordVisible: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Shift selector toggle
        binding.btnShiftMorning.setOnClickListener {
            selectedShift = "Ca Sáng (07:00 - 15:00)"
            binding.btnShiftMorning.background = ContextCompat.getDrawable(this, R.drawable.bg_pill_orange)
            binding.btnShiftMorning.setTextColor(ContextCompat.getColor(this, R.color.white))
            binding.btnShiftEvening.background = null
            binding.btnShiftEvening.setTextColor(ContextCompat.getColor(this, R.color.primary))
        }

        binding.btnShiftEvening.setOnClickListener {
            selectedShift = "Ca Tối (15:00 - 22:00)"
            binding.btnShiftEvening.background = ContextCompat.getDrawable(this, R.drawable.bg_pill_orange)
            binding.btnShiftEvening.setTextColor(ContextCompat.getColor(this, R.color.white))
            binding.btnShiftMorning.background = null
            binding.btnShiftMorning.setTextColor(ContextCompat.getColor(this, R.color.primary))
        }

        // Quick role demo buttons (fills verified SQLite employee credentials)
        binding.chipDemoReception.setOnClickListener {
            binding.etEmployeeId.setText("NV_HOANGMINH")
            binding.etPassword.setText("12345678")
            Toast.makeText(this, "Đã chọn tài khoản Lễ tân (NV_HOANGMINH)", Toast.LENGTH_SHORT).show()
        }

        binding.chipDemoAdmin.setOnClickListener {
            binding.etEmployeeId.setText("ADMIN_PAWS")
            binding.etPassword.setText("admin123")
            Toast.makeText(this, "Đã chọn tài khoản Quản trị viên (ADMIN_PAWS)", Toast.LENGTH_SHORT).show()
        }

        binding.chipDemoCaregiver.setOnClickListener {
            binding.etEmployeeId.setText("NV_THUY")
            binding.etPassword.setText("thuy123")
            Toast.makeText(this, "Đã chọn tài khoản Nhân viên chăm sóc (NV_THUY)", Toast.LENGTH_SHORT).show()
        }

        // Password visibility toggle
        binding.ivPasswordToggle.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                binding.etPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                binding.ivPasswordToggle.text = "Ẩn"
            } else {
                binding.etPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                binding.ivPasswordToggle.text = "Hiện"
            }
            binding.etPassword.setSelection(binding.etPassword.text?.length ?: 0)
        }

        binding.tvForgotPin.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Danh sách tài khoản POS (SQLite)")
                .setMessage(
                    "• Lễ tân (RECEPTIONIST):\n  NV_HOANGMINH / 12345678\n\n" +
                    "• Quản trị viên (ADMIN):\n  ADMIN_PAWS / admin123\n\n" +
                    "• Nhân viên chăm sóc (CAREGIVER):\n  NV_THUY / thuy123"
                )
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        binding.btnLogin.setOnClickListener {
            val employeeId = binding.etEmployeeId.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (employeeId.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ mã nhân viên và mật khẩu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val repo = PawsInnRepository.getInstance(this)
            val employee = repo.authenticateEmployee(employeeId, password)
            if (employee == null) {
                Toast.makeText(
                    this,
                    "❌ Sai mã nhân viên hoặc mật khẩu! Vui lòng kiểm tra lại (bấm 'Xem TK mẫu?').",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            // Role is strictly derived from SQLite employee account, NOT self-selected
            getSharedPreferences("pawsinn_prefs", MODE_PRIVATE).edit()
                .putInt("employee_db_id", employee.id)
                .putString("staff_id", employee.username)
                .putString("staff_name", employee.displayName)
                .putString("staff_role", employee.role)
                .putString("shift_name", selectedShift)
                .apply()

            val roleVi = when (employee.role) {
                "ADMIN" -> "Quản trị viên"
                "CAREGIVER" -> "Nhân viên chăm sóc"
                else -> "Lễ tân"
            }
            Toast.makeText(this, "✔ Xin chào ${employee.displayName} ($roleVi) • $selectedShift", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        binding.btnScanNfc.setOnClickListener {
            binding.etEmployeeId.setText("NV_HOANGMINH")
            binding.etPassword.setText("12345678")
            Toast.makeText(this, "📡 Đã quét thẻ nhân viên: NV_HOANGMINH (Hoàng Minh)", Toast.LENGTH_SHORT).show()
        }
    }
}
