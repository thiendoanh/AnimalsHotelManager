package com.ute.pawsin.ui.dashboard

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.ute.pawsin.CheckInActivity
import com.ute.pawsin.R
import com.ute.pawsin.RevenueReportActivity
import com.ute.pawsin.RoomDetailActivity
import com.ute.pawsin.database.PawsInnRepository
import com.ute.pawsin.databinding.FragmentDashboardBinding
import com.ute.pawsin.model.RoomStatus
import com.ute.pawsin.ui.MediaHelper
import com.ute.pawsin.ui.adapters.RoomAdapter
import com.ute.pawsin.ui.inventory.InventoryFragment

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private var selectedStatusFilter: String = "ALL"
    private var floorMode = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupHeaderSession()
        setupFilterPills()
        setupRoomGrid()
        updateStats()

        binding.cardStatAvailable.setOnClickListener {
            selectedStatusFilter = "AVAILABLE"
            highlightActiveFilter(binding.filterDashAvailable)
            setupRoomGrid()
        }
        binding.cardStatOccupied.setOnClickListener {
            selectedStatusFilter = "OCCUPIED"
            highlightActiveFilter(binding.filterDashOccupied)
            setupRoomGrid()
        }

        binding.tvFloorFilter.setOnClickListener {
            floorMode = (floorMode + 1) % 2
            binding.tvFloorFilter.text = if (floorMode == 0) "🏢 Khu VIP ▾" else "🏢 Tất cả tầng ▾"
            setupRoomGrid()
        }

        binding.btnViewReport.setOnClickListener {
            startActivity(Intent(requireContext(), RevenueReportActivity::class.java))
        }

        binding.btnQuickMenu.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, InventoryFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.btnNotification.setOnClickListener {
            showOperationalAlertsDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        setupHeaderSession()
        setupRoomGrid()
        updateStats()
    }

    private fun setupHeaderSession() {
        val prefs = requireContext().getSharedPreferences("pawsinn_prefs", Context.MODE_PRIVATE)
        val staffName = prefs.getString("staff_name", "Hoàng Minh") ?: "Hoàng Minh"
        val shiftName = prefs.getString("shift_name", "Ca Sáng") ?: "Ca Sáng"
        val role = prefs.getString("staff_role", "RECEPTIONIST") ?: "RECEPTIONIST"
        val shortShift = shiftName.substringBefore("(").trim()

        binding.tvHeaderShiftStaff.text = "$shortShift • $staffName"
        binding.tvRoleBadge.text = when (role) {
            "ADMIN" -> "👑 Quản trị"
            "CAREGIVER" -> "🩺 Chăm sóc"
            else -> "🛎 Lễ tân"
        }

        // RBAC: Caregiver focuses on room care, hides financial shift revenue banner
        binding.cardShiftRevenue.visibility = if (role == "CAREGIVER") View.GONE else View.VISIBLE
    }

    private fun setupFilterPills() {
        val map = listOf(
            binding.filterDashAll to "ALL",
            binding.filterDashAvailable to "AVAILABLE",
            binding.filterDashOccupied to "OCCUPIED",
            binding.filterDashCleaning to "CLEANING"
        )
        for ((pill, status) in map) {
            pill.setOnClickListener {
                selectedStatusFilter = status
                highlightActiveFilter(pill)
                setupRoomGrid()
            }
        }
    }

    private fun highlightActiveFilter(active: TextView) {
        val ctx = requireContext()
        binding.filterDashAll.background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_white)
        binding.filterDashAll.setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary))
        binding.filterDashAvailable.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_green_light)
        binding.filterDashAvailable.setTextColor(ContextCompat.getColor(ctx, R.color.status_green_dark))
        binding.filterDashOccupied.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_orange_light)
        binding.filterDashOccupied.setTextColor(ContextCompat.getColor(ctx, R.color.primary))
        binding.filterDashCleaning.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_gold_light)
        binding.filterDashCleaning.setTextColor(ContextCompat.getColor(ctx, R.color.accent_gold_dark))

        active.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_orange)
        active.setTextColor(ContextCompat.getColor(ctx, R.color.white))
    }

    private fun setupRoomGrid() {
        val repo = PawsInnRepository.getInstance(requireContext())
        val allRooms = repo.roomDao.getAllRooms()
        val rooms = when (selectedStatusFilter) {
            "AVAILABLE" -> allRooms.filter { it.status == RoomStatus.AVAILABLE }
            "OCCUPIED" -> allRooms.filter { it.status == RoomStatus.OCCUPIED }
            "CLEANING" -> allRooms.filter { it.status == RoomStatus.CLEANING }
            else -> allRooms
        }

        val prefs = requireContext().getSharedPreferences("pawsinn_prefs", Context.MODE_PRIVATE)
        val staffName = prefs.getString("staff_name", "Hoàng Minh") ?: "Hoàng Minh"
        val role = prefs.getString("staff_role", "RECEPTIONIST") ?: "RECEPTIONIST"

        val adapter = RoomAdapter(rooms) { room ->
            when (room.status) {
                RoomStatus.AVAILABLE -> {
                    val intent = Intent(requireContext(), CheckInActivity::class.java).apply {
                        putExtra("room_code", room.code)
                        putExtra("room_type", room.typeName)
                    }
                    startActivity(intent)
                }
                RoomStatus.OCCUPIED -> {
                    val intent = Intent(requireContext(), RoomDetailActivity::class.java).apply {
                        putExtra("room_code", room.code)
                    }
                    startActivity(intent)
                }
                RoomStatus.CLEANING -> {
                    AlertDialog.Builder(requireContext())
                        .setTitle("🧹 Xác nhận hoàn tất vệ sinh ${room.code}")
                        .setMessage("Nhân viên $staffName xác nhận đã hút bụi, lau sàn sát khuẩn và khử trùng tia UV cho phòng ${room.code}?")
                        .setPositiveButton("✔ Hoàn tất & Mở phòng") { _, _ ->
                            val success = repo.completeCleaning(room.code, staffName)
                            if (success) {
                                Toast.makeText(
                                    requireContext(),
                                    "✔ Phòng ${room.code} đã hoàn tất khử trùng và chuyển sang TRỐNG!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                setupRoomGrid()
                                updateStats()
                            }
                        }
                        .setNegativeButton("Để sau", null)
                        .show()
                }
                RoomStatus.MAINTENANCE -> {
                    if (role == "ADMIN") {
                        AlertDialog.Builder(requireContext())
                            .setTitle("🔧 Phòng ${room.code} đang bảo trì")
                            .setMessage("Bạn có muốn kết thúc bảo trì và mở lại phòng ${room.code} sang trạng thái TRỐNG không?")
                            .setPositiveButton("Mở lại phòng") { _, _ ->
                                repo.roomDao.updateRoomDetails(room.code, room.typeName, room.pricePerDay, RoomStatus.AVAILABLE)
                                setupRoomGrid()
                                updateStats()
                            }
                            .setNegativeButton("Đóng", null)
                            .show()
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "🔧 Phòng ${room.code} đang bảo trì (chặn nhận khách). Liên hệ Quản trị viên để mở lại.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
        binding.rvRooms.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvRooms.adapter = adapter
    }

    private fun updateStats() {
        val repo = PawsInnRepository.getInstance(requireContext())
        val rooms = repo.roomDao.getAllRooms()
        val available = rooms.count { it.status == RoomStatus.AVAILABLE }
        val occupied = rooms.count { it.status == RoomStatus.OCCUPIED }
        val cleaning = rooms.count { it.status == RoomStatus.CLEANING }
        val pendingCare = repo.careLogDao.getPendingCarePlanCount()

        binding.tvCleaningSummary.text = "✨ ${rooms.size} phòng • $cleaning chờ dọn • $pendingCare việc chăm sóc"
        binding.tvAvailableCount.text = "Trống ($available phòng)"
        binding.tvOccupiedCount.text = "Có khách ($occupied phòng)"
        binding.tvOccupiedSubLabel.text = if (cleaning > 0) "🧹 $cleaning phòng chờ dọn" else "Đang lưu trú"

        val shiftRev = repo.getCurrentShiftRevenue()
        binding.tvShiftRevenue.text = MediaHelper.formatVnd(shiftRev)
    }

    private fun showOperationalAlertsDialog() {
        val repo = PawsInnRepository.getInstance(requireContext())
        val rooms = repo.roomDao.getAllRooms()
        val cleaningRooms = rooms.filter { it.status == RoomStatus.CLEANING }
        val lowStock = repo.inventoryDao.getAllInventoryItems().filter { it.isWarning }
        val pendingCare = repo.careLogDao.getPendingCarePlanCount()
        val reservedCount = repo.bookingDao.getReservedBookingsForRoom(null).size

        val msg = buildString {
            appendLine("🧹 Phòng chờ khử trùng: ${if (cleaningRooms.isEmpty()) "Không có" else cleaningRooms.joinToString { it.code }}")
            appendLine("📋 Việc chăm sóc chưa xong: $pendingCare nhiệm vụ")
            appendLine("📅 Lịch đặt trước (RESERVED): $reservedCount đơn")
            appendLine("⚠ Vật tư tồn kho thấp: ${if (lowStock.isEmpty()) "Đủ hàng" else lowStock.joinToString { "${it.name} (${it.stock} ${it.unit})" }}")
        }

        AlertDialog.Builder(requireContext())
            .setTitle("🔔 Trung tâm thông báo ca trực")
            .setMessage(msg)
            .setPositiveButton("Đã xem", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
