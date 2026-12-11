package com.ute.pawsin.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ute.pawsin.R
import com.ute.pawsin.databinding.ItemRoomCardBinding
import com.ute.pawsin.model.Room
import com.ute.pawsin.model.RoomStatus
import com.ute.pawsin.ui.MediaHelper

class RoomAdapter(
    private val rooms: List<Room>,
    private val onRoomClick: (Room) -> Unit
) : RecyclerView.Adapter<RoomAdapter.RoomViewHolder>() {

    inner class RoomViewHolder(val binding: ItemRoomCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoomViewHolder {
        val binding = ItemRoomCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RoomViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RoomViewHolder, position: Int) {
        val room = rooms[position]
        val ctx = holder.itemView.context
        with(holder.binding) {
            tvRoomCode.text = room.code
            tvRoomType.text = room.typeName
            val priceFormatted = "${String.format("%,d", room.pricePerDay / 1000)}k/ngày"
            tvRoomPriceTag.text = "💰 $priceFormatted"
            ivRoomPhoto.setImageResource(MediaHelper.getRoomPhotoRes(room.code, room.typeName))

            when (room.status) {
                RoomStatus.AVAILABLE -> {
                    cardRoom.background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_room_available)
                    tvRoomStatusBadge.text = "● TRỐNG"
                    tvRoomStatusBadge.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_green)
                    tvRoomStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                    llCenterBox.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_green_light)
                    val notice = room.notice ?: "Sẵn sàng nhận khách"
                    tvRoomNotice.text = "✔ $notice"
                    tvRoomNotice.setTextColor(ContextCompat.getColor(ctx, R.color.status_green_dark))
                    tvRoomNotice.visibility = View.VISIBLE
                    llOccupiedDetails.visibility = View.GONE
                    btnRoomAction.text = "+ Nhận phòng"
                    btnRoomAction.background = ContextCompat.getDrawable(ctx, R.drawable.bg_button_green)
                    btnRoomAction.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                }

                RoomStatus.OCCUPIED -> {
                    cardRoom.background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_room_occupied)
                    tvRoomStatusBadge.text = "● CÓ KHÁCH"
                    tvRoomStatusBadge.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_orange)
                    tvRoomStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                    llCenterBox.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_orange_light)
                    tvRoomNotice.visibility = View.GONE
                    llOccupiedDetails.visibility = View.VISIBLE
                    val petLabel = room.currentPetName ?: "Thú cưng"
                    ivOccupiedPetPhoto.setImageResource(MediaHelper.getPetPhotoRes(petLabel))
                    tvOccupiedPet.text = if (petLabel.startsWith("Bé ", true)) petLabel else "Bé $petLabel"
                    tvOccupiedCustomer.text = room.currentCustomerName ?: "Khách"
                    tvOccupiedTime.text = "⏱ ${room.notice ?: "Đang lưu trú"}"
                    btnRoomAction.text = "Xem chi tiết ➔"
                    btnRoomAction.background = ContextCompat.getDrawable(ctx, R.drawable.bg_button_primary)
                    btnRoomAction.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                }

                RoomStatus.CLEANING -> {
                    cardRoom.background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_room_cleaning)
                    tvRoomStatusBadge.text = "● CHỜ DỌN"
                    tvRoomStatusBadge.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_gold)
                    tvRoomStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                    llCenterBox.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_gold_light)
                    tvRoomNotice.text = "🧹 Cần dọn dẹp &\nkhử trùng tia UV"
                    tvRoomNotice.setTextColor(ContextCompat.getColor(ctx, R.color.accent_gold_dark))
                    tvRoomNotice.visibility = View.VISIBLE
                    llOccupiedDetails.visibility = View.GONE
                    btnRoomAction.text = "✔ Đánh dấu sạch"
                    btnRoomAction.background = ContextCompat.getDrawable(ctx, R.drawable.bg_button_gold)
                    btnRoomAction.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                }

                RoomStatus.MAINTENANCE -> {
                    cardRoom.background = ContextCompat.getDrawable(ctx, R.drawable.bg_alert_banner)
                    tvRoomStatusBadge.text = "● BẢO TRÌ"
                    tvRoomStatusBadge.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_red)
                    tvRoomStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                    llCenterBox.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_red_light)
                    tvRoomNotice.text = "🔧 Đang bảo trì\n(Chặn đặt phòng)"
                    tvRoomNotice.setTextColor(ContextCompat.getColor(ctx, R.color.status_red_dark))
                    tvRoomNotice.visibility = View.VISIBLE
                    llOccupiedDetails.visibility = View.GONE
                    btnRoomAction.text = "Đang bảo trì"
                    btnRoomAction.background = ContextCompat.getDrawable(ctx, R.drawable.bg_button_dark)
                    btnRoomAction.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                }
            }

            btnRoomAction.setOnClickListener { onRoomClick(room) }
            cardRoom.setOnClickListener { onRoomClick(room) }
        }
    }

    override fun getItemCount() = rooms.size
}
