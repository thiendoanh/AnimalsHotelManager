package com.ute.pawsin.ui.settings

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.ute.pawsin.LoginActivity
import com.ute.pawsin.R
import com.ute.pawsin.RevenueReportActivity
import com.ute.pawsin.database.PawsInnRepository
import com.ute.pawsin.databinding.FragmentSettingsBinding
import com.ute.pawsin.model.Room
import com.ute.pawsin.model.RoomStatus
import com.ute.pawsin.model.ServiceItem
import com.ute.pawsin.ui.MediaHelper
import com.ute.pawsin.ui.inventory.InventoryFragment

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireContext().getSharedPreferences("pawsinn_prefs", Context.MODE_PRIVATE)
        val staffName = prefs.getString("staff_name", "Hoàng Minh") ?: "Hoàng Minh"
        val shiftName = prefs.getString("shift_name", "Ca Sáng (07:00 - 15:00)") ?: "Ca Sáng (07:00 - 15:00)"
        val role = prefs.getString("staff_role", "RECEPTIONIST") ?: "RECEPTIONIST"

        val roleVi = when (role) {
            "ADMIN" -> "Quản trị viên"
            "CAREGIVER" -> "Chăm sóc"
            else -> "Lễ tân"
        }

        binding.tvStaffName.text = "$staffName ($roleVi)"
        binding.tvStaffBranch.text = "● $shiftName • Thảo Điền"
        binding.tvAdminRoleTag.text = if (role == "ADMIN") "👑 Toàn quyền" else "🔒 Quyền $roleVi"

        val words = staffName.trim().split(" ")
        val initials = if (words.size >= 2) {
            "${words.first().firstOrNull() ?: 'H'}${words.last().firstOrNull() ?: 'M'}".uppercase()
        } else {
            staffName.take(2).uppercase()
        }
        binding.tvStaffInitials.text = initials

        // Admin Room & Price Management
        binding.btnManageRooms.setOnClickListener {
            if (role != "ADMIN") {
                Toast.makeText(requireContext(), "🔒 Chức năng cấu hình Phòng & Giá dành cho Quản trị viên (ADMIN_PAWS)!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            showManageRoomsDialog()
        }

        // Admin Service Catalog Management
        binding.btnManageServices.setOnClickListener {
            if (role != "ADMIN") {
                Toast.makeText(requireContext(), "🔒 Chức năng quản lý Menu Dịch Vụ dành cho Quản trị viên (ADMIN_PAWS)!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            showManageServicesDialog()
        }

        binding.btnOpenInventory.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, InventoryFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.btnOpenRevenueReport.setOnClickListener {
            if (role == "CAREGIVER") {
                Toast.makeText(requireContext(), "🔒 Báo cáo doanh thu dành cho Quản trị viên / Lễ tân!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            startActivity(Intent(requireContext(), RevenueReportActivity::class.java))
        }

        binding.btnChangeShift.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Bàn giao ca trực?")
                .setMessage("Đăng xuất tài khoản $staffName để chuyển sang ca trực khác hoặc đổi vai trò?")
                .setPositiveButton("Đổi ca ngay") { _, _ ->
                    val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        binding.btnAddPrinter.setOnClickListener {
            Toast.makeText(requireContext(), "🖨 Đang dò máy in nhiệt Bluetooth / LAN (192.168.1.120)...", Toast.LENGTH_SHORT).show()
        }

        // Real SQLite database file backup
        binding.btnBackupData.setOnClickListener {
            val repo = PawsInnRepository.getInstance(requireContext())
            val backupFile = repo.backupDatabaseFile()
            if (backupFile != null) {
                val kb = (backupFile.length() / 1024).coerceAtLeast(1)
                AlertDialog.Builder(requireContext())
                    .setTitle("💾 Sao lưu Room SQLite thành công!")
                    .setMessage("Đã sao lưu toàn bộ 15 bảng Jetpack Room:\n• File: ${backupFile.name}\n• Dung lượng: $kb KB\n• Thư mục: ${backupFile.parent}")
                    .setPositiveButton("Tuyệt vời", null)
                    .show()
            } else {
                Toast.makeText(requireContext(), "❌ Lỗi sao lưu cơ sở dữ liệu!", Toast.LENGTH_SHORT).show()
            }
        }

        // Restore & persist switches
        binding.switchAutoReport.isChecked = prefs.getBoolean("pref_auto_report", true)
        binding.switchSendZalo.isChecked = prefs.getBoolean("pref_send_zalo", true)
        binding.switchStockAlert.isChecked = prefs.getBoolean("pref_stock_alert", true)

        binding.switchAutoReport.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("pref_auto_report", isChecked).apply()
            Toast.makeText(requireContext(), "Báo cáo chốt ca tự động: ${if (isChecked) "BẬT" else "TẮT"}", Toast.LENGTH_SHORT).show()
        }
        binding.switchSendZalo.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("pref_send_zalo", isChecked).apply()
            Toast.makeText(requireContext(), "Gửi tóm tắt qua Zalo: ${if (isChecked) "BẬT" else "TẮT"}", Toast.LENGTH_SHORT).show()
        }
        binding.switchStockAlert.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("pref_stock_alert", isChecked).apply()
            Toast.makeText(requireContext(), "Cảnh báo vật tư: ${if (isChecked) "BẬT" else "TẮT"}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showManageRoomsDialog() {
        val ctx = requireContext()
        val repo = PawsInnRepository.getInstance(ctx)
        val rooms = repo.roomDao.getAllRooms()
        val labels = rooms.map {
            "${it.code} • ${it.typeName} • ${MediaHelper.formatVnd(it.pricePerDay)}/ngày [${it.status.name}]"
        }.toTypedArray()

        AlertDialog.Builder(ctx)
            .setTitle("🏠 Quản lý Phòng & Đơn giá (Admin)")
            .setItems(labels) { _, idx ->
                showEditRoomDialog(rooms[idx])
            }
            .setPositiveButton("+ Thêm phòng mới") { _, _ ->
                showAddRoomDialog()
            }
            .setNegativeButton("Đóng", null)
            .show()
    }

    private fun showEditRoomDialog(room: Room) {
        val ctx = requireContext()
        val layout = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val etType = EditText(ctx).apply { hint = "Loại phòng"; setText(room.typeName) }
        val etPrice = EditText(ctx).apply {
            hint = "Đơn giá / ngày (VNĐ)"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(room.pricePerDay.toString())
        }
        val statusOptions = arrayOf("Giữ nguyên (${room.status.name})", "AVAILABLE (Trống)", "MAINTENANCE (Bảo trì - Chặn đặt)")
        val spStatus = Spinner(ctx).apply {
            adapter = ArrayAdapter(ctx, android.R.layout.simple_spinner_dropdown_item, statusOptions)
        }
        layout.addView(etType)
        layout.addView(etPrice)
        layout.addView(spStatus)

        AlertDialog.Builder(ctx)
            .setTitle("Chỉnh sửa phòng ${room.code}")
            .setMessage("Lưu ý: Cập nhật giá phòng mới sẽ không làm thay đổi đơn giá đã chốt của các Booking cũ (snapshot).")
            .setView(layout)
            .setPositiveButton("Lưu cập nhật") { _, _ ->
                val price = etPrice.text.toString().toLongOrNull()
                if (price == null || price <= 0L) {
                    Toast.makeText(ctx, "⚠ Đơn giá phải lớn hơn 0!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val newStatus = when (spStatus.selectedItemPosition) {
                    1 -> RoomStatus.AVAILABLE
                    2 -> if (room.status == RoomStatus.OCCUPIED) {
                        Toast.makeText(ctx, "⚠ Phòng đang có khách, hãy trả phòng trước khi bảo trì!", Toast.LENGTH_LONG).show()
                        return@setPositiveButton
                    } else RoomStatus.MAINTENANCE
                    else -> null
                }
                val repo = PawsInnRepository.getInstance(ctx)
                repo.roomDao.updateRoomDetails(room.code, etType.text.toString(), price, newStatus)
                Toast.makeText(ctx, "✔ Đã cập nhật phòng ${room.code} vào SQLite!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showAddRoomDialog() {
        val ctx = requireContext()
        val layout = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val etCode = EditText(ctx).apply { hint = "Mã phòng (VD: P105, P201)" }
        val etType = EditText(ctx).apply { hint = "Loại phòng (VD: Phòng VIP Suite Dog)" }
        val etPrice = EditText(ctx).apply {
            hint = "Giá/ngày (VNĐ)"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText("300000")
        }
        layout.addView(etCode)
        layout.addView(etType)
        layout.addView(etPrice)

        AlertDialog.Builder(ctx)
            .setTitle("➕ Thêm phòng mới")
            .setView(layout)
            .setPositiveButton("Thêm phòng") { _, _ ->
                val code = etCode.text.toString().trim().uppercase()
                val type = etType.text.toString().trim()
                val price = etPrice.text.toString().toLongOrNull()
                if (code.isEmpty() || type.isEmpty() || price == null || price <= 0L) {
                    Toast.makeText(ctx, "⚠ Vui lòng nhập đầy đủ mã phòng, loại và giá > 0!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val repo = PawsInnRepository.getInstance(ctx)
                val res = repo.roomDao.insertRoom(code, type, price)
                if (res > 0) {
                    Toast.makeText(ctx, "✔ Đã thêm phòng $code thành công!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(ctx, "⚠ Mã phòng $code đã tồn tại!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showManageServicesDialog() {
        val ctx = requireContext()
        val repo = PawsInnRepository.getInstance(ctx)
        val services = repo.bookingDao.getAllServices()
        val labels = services.map { "${it.name} — ${MediaHelper.formatVnd(it.unitPrice)} (${it.category})" }.toTypedArray()

        AlertDialog.Builder(ctx)
            .setTitle("🛁 Quản lý Menu Dịch Vụ Spa")
            .setItems(labels) { _, idx ->
                showEditServiceDialog(services[idx])
            }
            .setPositiveButton("+ Thêm dịch vụ mới") { _, _ ->
                showAddServiceDialog()
            }
            .setNegativeButton("Đóng", null)
            .show()
    }

    private fun showEditServiceDialog(service: ServiceItem) {
        val ctx = requireContext()
        val layout = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val etName = EditText(ctx).apply { hint = "Tên dịch vụ"; setText(service.name) }
        val etPrice = EditText(ctx).apply {
            hint = "Đơn giá (VNĐ)"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(service.unitPrice.toString())
        }
        layout.addView(etName)
        layout.addView(etPrice)

        AlertDialog.Builder(ctx)
            .setTitle("Cập nhật dịch vụ")
            .setView(layout)
            .setPositiveButton("Lưu") { _, _ ->
                val price = etPrice.text.toString().toLongOrNull()
                if (etName.text.isBlank() || price == null || price <= 0L) {
                    Toast.makeText(ctx, "⚠ Tên dịch vụ và đơn giá không hợp lệ!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                PawsInnRepository.getInstance(ctx).bookingDao.updateServicePrice(service.id, etName.text.toString().trim(), price)
                Toast.makeText(ctx, "✔ Đã cập nhật giá dịch vụ!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showAddServiceDialog() {
        val ctx = requireContext()
        val layout = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val etName = EditText(ctx).apply { hint = "Tên dịch vụ mới (VD: Massage thư giãn)" }
        val etPrice = EditText(ctx).apply {
            hint = "Đơn giá (VNĐ)"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText("120000")
        }
        val etDesc = EditText(ctx).apply { hint = "Mô tả ngắn" }
        layout.addView(etName)
        layout.addView(etPrice)
        layout.addView(etDesc)

        AlertDialog.Builder(ctx)
            .setTitle("➕ Thêm dịch vụ Spa mới")
            .setView(layout)
            .setPositiveButton("Lưu SQLite") { _, _ ->
                val name = etName.text.toString().trim()
                val price = etPrice.text.toString().toLongOrNull()
                if (name.isEmpty() || price == null || price <= 0L) {
                    Toast.makeText(ctx, "⚠ Vui lòng nhập tên và giá > 0!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val res = PawsInnRepository.getInstance(ctx).bookingDao.insertService(name, "Spa & Grooming", price, etDesc.text.toString())
                if (res > 0) {
                    Toast.makeText(ctx, "✔ Đã thêm dịch vụ '$name'!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(ctx, "⚠ Dịch vụ '$name' đã tồn tại!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
