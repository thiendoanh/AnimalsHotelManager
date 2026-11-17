package com.ute.pawsin.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ute.pawsin.R
import com.ute.pawsin.databinding.ItemCareLogBinding
import com.ute.pawsin.model.CareLog

class CareLogAdapter(private val logs: List<CareLog>) :
    RecyclerView.Adapter<CareLogAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemCareLogBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCareLogBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val log = logs[position]
        val ctx = holder.itemView.context
        with(holder.binding) {
            tvLogTitle.text = log.title
            tvLogDesc.text = log.description
            tvLogTime.text = log.time
            if (log.isCompleted) {
                ivLogIcon.setImageResource(R.drawable.ic_check_circle)
                ivLogIcon.setColorFilter(ContextCompat.getColor(ctx, R.color.status_green))
                holder.itemView.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_green_light)
                tvLogTime.setTextColor(ContextCompat.getColor(ctx, R.color.status_green_dark))
            } else {
                ivLogIcon.setImageResource(R.drawable.ic_clock)
                ivLogIcon.setColorFilter(ContextCompat.getColor(ctx, R.color.status_orange))
                holder.itemView.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_orange_light)
                tvLogTime.setTextColor(ContextCompat.getColor(ctx, R.color.primary))
            }
        }
    }

    override fun getItemCount() = logs.size
}

