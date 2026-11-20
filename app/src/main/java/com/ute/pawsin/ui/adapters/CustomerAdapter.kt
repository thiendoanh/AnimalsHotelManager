package com.ute.pawsin.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ute.pawsin.R
import com.ute.pawsin.databinding.ItemCustomerBinding
import com.ute.pawsin.model.Customer

class CustomerAdapter(
    private val customers: List<Customer>,
    private val onClick: (Customer) -> Unit
) : RecyclerView.Adapter<CustomerAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemCustomerBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCustomerBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val customer = customers[position]
        val ctx = holder.itemView.context
        with(holder.binding) {
            val cleanName = customer.name.replace("Chị ", "").replace("Anh ", "").trim()
            tvCustomerInitial.text = cleanName.firstOrNull()?.uppercase() ?: "?"
            tvCustomerName.text = customer.name
            tvCustomerPhone.text = "📞 ${customer.phone}"
            tvBookingCount.text = customer.totalBookings.toString()
            tvPetsList.text = if (customer.petsList.isNotEmpty()) {
                "🐾 ${customer.petsList.joinToString(" • ")}"
            } else {
                "🐾 Chưa đăng ký thú cưng"
            }
            tvPoints.text = "⭐ ${customer.points}pt"

            when {
                customer.membershipTier.contains("VIP", ignoreCase = true) -> {
                    tvMembershipTier.text = "👑 ${customer.membershipTier}"
                    tvMembershipTier.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_gold_light)
                    tvMembershipTier.setTextColor(ContextCompat.getColor(ctx, R.color.accent_gold_dark))
                    flCustomerAvatar.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_gold_light)
                    tvCustomerInitial.setTextColor(ContextCompat.getColor(ctx, R.color.accent_gold_dark))
                }
                customer.membershipTier.contains("Bạc", ignoreCase = true) -> {
                    tvMembershipTier.text = "🥈 ${customer.membershipTier}"
                    tvMembershipTier.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_blue_light)
                    tvMembershipTier.setTextColor(ContextCompat.getColor(ctx, R.color.status_blue))
                    flCustomerAvatar.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_blue_light)
                    tvCustomerInitial.setTextColor(ContextCompat.getColor(ctx, R.color.status_blue))
                }
                else -> {
                    tvMembershipTier.text = "🌱 ${customer.membershipTier}"
                    tvMembershipTier.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_green_light)
                    tvMembershipTier.setTextColor(ContextCompat.getColor(ctx, R.color.status_green_dark))
                    flCustomerAvatar.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_green_light)
                    tvCustomerInitial.setTextColor(ContextCompat.getColor(ctx, R.color.status_green_dark))
                }
            }

            root.setOnClickListener { onClick(customer) }
        }
    }

    override fun getItemCount() = customers.size
}
