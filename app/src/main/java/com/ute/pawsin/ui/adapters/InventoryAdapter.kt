package com.ute.pawsin.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ute.pawsin.R
import com.ute.pawsin.databinding.ItemInventoryBinding
import com.ute.pawsin.model.InventoryItem
import com.ute.pawsin.ui.MediaHelper

class InventoryAdapter(
    private val items: List<InventoryItem>,
    private val onItemClick: ((InventoryItem) -> Unit)? = null
) : RecyclerView.Adapter<InventoryAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemInventoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemInventoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val ctx = holder.itemView.context
        with(holder.binding) {
            ivInventoryPhoto.setImageResource(MediaHelper.getProductPhotoRes(item.name, item.category))
            tvInventoryName.text = item.name
            tvInventorySpec.text = "${item.spec} • ${item.category}"
            tvInventoryPrice.text = if (item.price > 0) MediaHelper.formatVnd(item.price) else "Nội bộ"
            tvInventoryStock.text = item.stock.toString()
            tvInventoryUnit.text = item.unit

            if (item.isWarning) {
                root.background = ContextCompat.getDrawable(ctx, R.drawable.bg_alert_banner)
                tvInventoryWarning.visibility = View.VISIBLE
                tvInventoryWarning.text = "⚠ Sắp hết (≤${item.minThreshold}) • Nhập/Xuất"
                tvInventoryStock.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_red_light)
                tvInventoryStock.setTextColor(ContextCompat.getColor(ctx, R.color.status_red))
            } else {
                root.background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_white)
                tvInventoryWarning.visibility = View.GONE
                tvInventoryStock.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_green_light)
                tvInventoryStock.setTextColor(ContextCompat.getColor(ctx, R.color.status_green_dark))
            }

            root.setOnClickListener { onItemClick?.invoke(item) }
        }
    }

    override fun getItemCount() = items.size
}
