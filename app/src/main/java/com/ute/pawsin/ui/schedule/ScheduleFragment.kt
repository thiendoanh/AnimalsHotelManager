package com.ute.pawsin.ui.schedule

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
import androidx.recyclerview.widget.LinearLayoutManager
import com.ute.pawsin.CheckInActivity
import com.ute.pawsin.CreateBookingActivity
import com.ute.pawsin.R
import com.ute.pawsin.RoomDetailActivity
import com.ute.pawsin.database.PawsInnRepository
import com.ute.pawsin.databinding.FragmentScheduleBinding
import com.ute.pawsin.model.RoomStatus
import com.ute.pawsin.ui.adapters.UpcomingCheckInAdapter
import com.ute.pawsin.ui.adapters.UpcomingItem

class ScheduleFragment : Fragment() {

    private var _binding: FragmentScheduleBinding? = null
    private val binding get() = _binding!!
    private var selectedRoomFilter: String = "ALL"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRoomFilterPills()
        loadScheduleItems()

        binding.fabAddBooking.setOnClickListener {
            startActivity(Intent(requireContext(), CreateBookingActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadScheduleItems()
    }

    private fun setupRoomFilterPills() {
        val pills = listOf(
            binding.filterRoomAll to "ALL",
            binding.filterRoomP101 to "P101",
            binding.filterRoomP102 to "P102",
            binding.filterRoomP103 to "P103",
            binding.filterRoomP104 to "P104"
        )

        fun updateActivePill(activeView: TextView) {
            val ctx = requireContext()
            for ((pill, _) in pills) {
                pill.background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_white)
                pill.setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary))
            }
            activeView.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_orange)
            activeView.setTextColor(ContextCompat.getColor(ctx, R.color.white))
        }

        for ((pill, code) in pills) {
            pill.setOnClickListener {
                selectedRoomFilter = code
                updateActivePill(pill)
                loadScheduleItems()
            }
        }
    }

    private fun loadScheduleItems() {
        val repo = PawsInnRepository.getInstance(requireContext())
        val allBookings = repo.bookingDao.getAllBookings().filter {
            it.status == "CHECKED_IN" || it.status == "RESERVED"
        }

        val filtered = if (selectedRoomFilter == "ALL") {
            allBookings
        } else {
            allBookings.filter { it.roomCode.equals(selectedRoomFilter, ignoreCase = true) }
        }

        val upcomingList = filtered.map { booking ->
            val statusLabel = when (booking.status) {
                "CHECKED_IN" -> "Đang lưu trú"
                "RESERVED" -> "Đặt trước"
                else -> "Hoàn thành"
            }
            UpcomingItem(
                bookingId = booking.id,
                petName = "${booking.petName} • ${booking.customerName}",
                roomCode = "Phòng ${booking.roomCode}",
                dateTime = "${booking.checkInDate} ➔ ${booking.checkOutDate}",
                status = statusLabel,
                rawStatus = booking.status,
                isCat = booking.roomCode == "P101" || booking.roomCode == "P104"
            )
        }

        binding.tvUpcomingCountBadge.text = "${upcomingList.size} lịch hẹn"
        val firstActive = filtered.firstOrNull()
        if (firstActive != null) {
            binding.tvCalendarBannerText.text =
                "🐾 ${firstActive.checkInDate.substringBefore("•").trim()}: ${firstActive.petName} (${firstActive.roomCode})"
        } else {
            binding.tvCalendarBannerText.text = "🐾 Không có lịch đặt cho bộ lọc hiện tại"
        }

        val adapter = UpcomingCheckInAdapter(upcomingList) { item ->
            val roomCode = item.roomCode.replace("Phòng ", "").trim()
            if (item.rawStatus == "CHECKED_IN") {
                val intent = Intent(requireContext(), RoomDetailActivity::class.java).apply {
                    putExtra("room_code", roomCode)
                }
                startActivity(intent)
            } else {
                // RESERVED booking -> Allow Check-in directly (RESERVED -> CHECKED_IN) OR Cancel!
                val room = repo.roomDao.getRoomByCode(roomCode)
                AlertDialog.Builder(requireContext())
                    .setTitle("Lịch đặt trước ${item.bookingId}")
                    .setMessage(
                        "• Thú cưng & Chủ: ${item.petName}\n" +
                        "• ${item.roomCode}\n" +
                        "• Thời gian: ${item.dateTime}\n" +
                        "• Trạng thái phòng hiện tại: ${room?.status?.name ?: "AVAILABLE"}"
                    )
                    .setPositiveButton("✔ Nhận phòng ngay") { _, _ ->
                        if (room != null && room.status != RoomStatus.AVAILABLE) {
                            Toast.makeText(
                                requireContext(),
                                "⚠ Phòng $roomCode hiện chưa trống (${room.status.name}). Vui lòng trả/dọn phòng trước!",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            val intent = Intent(requireContext(), CheckInActivity::class.java).apply {
                                putExtra("room_code", roomCode)
                                putExtra("room_type", room?.typeName ?: "Deluxe")
                                putExtra("reserved_booking_id", item.bookingId)
                            }
                            startActivity(intent)
                        }
                    }
                    .setNeutralButton("✖ Hủy lịch đặt") { _, _ ->
                        repo.bookingDao.updateBookingStatus(item.bookingId, "CANCELLED")
                        Toast.makeText(requireContext(), "Đã hủy lịch đặt ${item.bookingId}", Toast.LENGTH_SHORT).show()
                        loadScheduleItems()
                    }
                    .setNegativeButton("Đóng", null)
                    .show()
            }
        }

        binding.rvUpcomingCheckIns.layoutManager = LinearLayoutManager(requireContext())
        binding.rvUpcomingCheckIns.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
