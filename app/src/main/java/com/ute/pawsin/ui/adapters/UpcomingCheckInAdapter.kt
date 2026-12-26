package com.ute.pawsin.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ute.pawsin.R
import com.ute.pawsin.databinding.ItemUpcomingCheckinBinding
import com.ute.pawsin.ui.MediaHelper

data class UpcomingItem(
    val bookingId: String,
    val petName: String,
    val roomCode: String,
    val dateTime: String,
    val status: String,
    val rawStatus: String = "RESERVED",
    val isCat: Boolean = false
)

class UpcomingCheckInAdapter(
    private val items: List<UpcomingItem>,
    private val onItemClick: ((UpcomingItem) -> Unit)? = null
) : RecyclerView.Adapter<UpcomingCheckInAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemUpcomingCheckinBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemUpcomingCheckinBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val ctx = holder.itemView.context
        with(holder.binding) {
            ivUpcomingPetPhoto.setImageResource(
                MediaHelper.getPetPhotoRes(item.petName, if (item.isCat) "Mèo" else "Chó")
            )
            tvUpcomingPetName.text = item.petName
            tvUpcomingTime.text = "${item.roomCode} • ${item.dateTime}"
            tvUpcomingStatus.text = item.status

            when (item.rawStatus) {
                "CHECKED_IN" -> {
                    root.background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_room_occupied)
                    tvUpcomingStatus.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_orange)
                    tvUpcomingStatus.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                }
                "RESERVED" -> {
                    root.background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_room_available)
                    tvUpcomingStatus.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_gold)
                    tvUpcomingStatus.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                }
                "CHECKED_OUT" -> {
                    root.background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_white)
                    tvUpcomingStatus.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_blue_light)
                    tvUpcomingStatus.setTextColor(ContextCompat.getColor(ctx, R.color.status_blue))
                }
                else -> {
                    root.background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_white)
                    tvUpcomingStatus.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_gray_light)
                    tvUpcomingStatus.setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary))
                }
            }

            root.setOnClickListener { onItemClick?.invoke(item) }
        }
    }

    override fun getItemCount() = items.size
}
