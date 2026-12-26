package com.ute.pawsin.ui.schedule

import com.ute.pawsin.domain.StayStatusManager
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
            StayStatusManager.isSupportedStatus(it.status)
        }

        val filtered = if (selectedRoomFilter == "ALL") {
            allBookings
        } else {
            allBookings.filter { it.roomCode.equals(selectedRoomFilter, ignoreCase = true) }
        }

        val upcomingList = filtered.map { booking ->
            UpcomingItem(
                bookingId = booking.id,
                petName = "${booking.petName} • ${booking.customerName}",
                roomCode = "Phòng ${booking.roomCode}",
                dateTime = "${booking.checkInDate} ➔ ${booking.checkOutDate}",
                status = StayStatusManager.toDisplayLabel(booking.status),
                rawStatus = booking.status,
                isCat = booking.roomCode == "P101" || booking.roomCode == "P104"
            )
        }

        val pendingCnt = filtered.count { it.status == StayStatusManager.STATUS_PENDING }
        val stayingCnt = filtered.count { it.status == StayStatusManager.STATUS_STAYING }
        val returnedCnt = filtered.count { it.status == StayStatusManager.STATUS_RETURNED }
        binding.tvUpcomingCountBadge.text = "${upcomingList.size} đơn"
        binding.tvCalendarBannerText.text =
            "🐾 Chờ xác nhận: $pendingCnt • Đang lưu trú: $stayingCnt • Đã trả: $returnedCnt"

        val adapter = UpcomingCheckInAdapter(upcomingList) { item ->
            showUpdateStayStatusDialog(repo, item)
        }

        binding.rvUpcomingCheckIns.layoutManager = LinearLayoutManager(requireContext())
        binding.rvUpcomingCheckIns.adapter = adapter
    }

    private fun showUpdateStayStatusDialog(repo: PawsInnRepository, item: UpcomingItem) {
        val roomCode = item.roomCode.replace("Phòng ", "").trim()
        val options = StayStatusManager.allOptions
        val labels = options.map { (_, label) ->
            when (label) {
                "Chờ xác nhận" -> "⏳ Chờ xác nhận"
                "Đang lưu trú" -> "🏨 Đang lưu trú"
                else -> "✅ Đã trả thú cưng"
            }
        }.toTypedArray()

        var selectedIdx = options.indexOfFirst { it.first == item.rawStatus }.coerceAtLeast(0)

        val builder = AlertDialog.Builder(requireContext())
            .setTitle("Cập nhật trạng thái (${item.bookingId})")
            .setSingleChoiceItems(labels, selectedIdx) { _, which ->
                selectedIdx = which
            }
            .setPositiveButton("Lưu trạng thái") { _, _ ->
                val newStatus = options[selectedIdx].first
                val (ok, msg) = repo.updateStayStatus(item.bookingId, newStatus)
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                if (ok) loadScheduleItems()
            }
            .setNegativeButton("Đóng", null)

        if (item.rawStatus == StayStatusManager.STATUS_STAYING) {
            builder.setNeutralButton("Xem phòng $roomCode") { _, _ ->
                startActivity(Intent(requireContext(), RoomDetailActivity::class.java).apply {
                    putExtra("room_code", roomCode)
                })
            }
        } else if (item.rawStatus == StayStatusManager.STATUS_PENDING) {
            builder.setNeutralButton("Nhận phòng chi tiết") { _, _ ->
                val room = repo.roomDao.getRoomByCode(roomCode)
                if (room != null && room.status != RoomStatus.AVAILABLE) {
                    Toast.makeText(requireContext(), "⚠ Phòng $roomCode hiện chưa trống!", Toast.LENGTH_LONG).show()
                } else {
                    startActivity(Intent(requireContext(), CheckInActivity::class.java).apply {
                        putExtra("room_code", roomCode)
                        putExtra("room_type", room?.typeName ?: "Deluxe")
                        putExtra("reserved_booking_id", item.bookingId)
                    })
                }
            }
        }

        builder.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
