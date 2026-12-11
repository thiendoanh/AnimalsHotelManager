package com.ute.pawsin.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ute.pawsin.R
import com.ute.pawsin.databinding.ItemCarePlanBinding
import com.ute.pawsin.model.CarePlanItem

class CarePlanAdapter(
    private val items: List<CarePlanItem>,
    private val onCheckClick: ((CarePlanItem) -> Unit)? = null
) : RecyclerView.Adapter<CarePlanAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemCarePlanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCarePlanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val ctx = holder.itemView.context
        with(holder.binding) {
            tvCarePlanTitle.text = item.title
            tvCarePlanNote.text = item.note
            tvCarePlanTime.text = item.scheduledTime

            when (item.status) {
                "COMPLETED" -> {
                    root.background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_room_available)
                    vCarePlanStatus.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_green)
                    ivCarePlanCheck.setImageResource(R.drawable.ic_check_circle)
                    ivCarePlanCheck.setColorFilter(ContextCompat.getColor(ctx, R.color.status_green))
                    tvCarePlanTime.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_green_light)
                    tvCarePlanTime.setTextColor(ContextCompat.getColor(ctx, R.color.status_green_dark))
                }
                "IN_PROGRESS" -> {
                    root.background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_room_occupied)
                    vCarePlanStatus.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_orange)
                    ivCarePlanCheck.setImageResource(R.drawable.ic_clock)
                    ivCarePlanCheck.setColorFilter(ContextCompat.getColor(ctx, R.color.primary))
                    tvCarePlanTime.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_orange_light)
                    tvCarePlanTime.setTextColor(ContextCompat.getColor(ctx, R.color.primary))
                }
                else -> {
                    root.background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_white)
                    vCarePlanStatus.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_gray_light)
                    ivCarePlanCheck.setImageResource(R.drawable.ic_clock)
                    ivCarePlanCheck.setColorFilter(ContextCompat.getColor(ctx, R.color.text_muted))
                    tvCarePlanTime.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_gray_light)
                    tvCarePlanTime.setTextColor(ContextCompat.getColor(ctx, R.color.text_muted))
                }
            }

            root.setOnClickListener { onCheckClick?.invoke(item) }
            ivCarePlanCheck.setOnClickListener { onCheckClick?.invoke(item) }
        }
    }

    override fun getItemCount() = items.size
}
