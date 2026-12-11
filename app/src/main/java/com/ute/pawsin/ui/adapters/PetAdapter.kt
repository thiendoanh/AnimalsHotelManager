package com.ute.pawsin.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ute.pawsin.R
import com.ute.pawsin.databinding.ItemPetBinding
import com.ute.pawsin.model.Pet
import com.ute.pawsin.ui.MediaHelper

class PetAdapter(
    private val pets: List<Pet>,
    private val onClick: (Pet) -> Unit
) : RecyclerView.Adapter<PetAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemPetBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPetBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val pet = pets[position]
        val ctx = holder.itemView.context
        with(holder.binding) {
            tvPetName.text = pet.name
            tvPetBreedAge.text = "${pet.breed} • ${pet.age} • ${pet.weightKg}kg"
            tvPetOwner.text = "👤 ${pet.customerName}"
            ivPetPhoto.setImageResource(MediaHelper.getPetPhotoRes(pet.name, pet.species, pet.breed))

            when {
                pet.status.contains("Đang lưu trú", ignoreCase = true) -> {
                    val roomSuffix = if (!pet.currentRoomCode.isNullOrEmpty()) " • ${pet.currentRoomCode}" else ""
                    tvPetStatusBadge.text = "🏠 Đang lưu trú$roomSuffix"
                    tvPetStatusBadge.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_orange_light)
                    tvPetStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.primary))
                    root.background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_room_occupied)
                }
                pet.status.contains("Đặt trước", ignoreCase = true) -> {
                    tvPetStatusBadge.text = "📅 ${pet.status}"
                    tvPetStatusBadge.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_gold_light)
                    tvPetStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.accent_gold_dark))
                    root.background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_room_cleaning)
                }
                else -> {
                    tvPetStatusBadge.text = "🏡 ${pet.status}"
                    tvPetStatusBadge.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_blue_light)
                    tvPetStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.status_blue))
                    root.background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_white)
                }
            }

            if (!pet.allergyWarning.isNullOrEmpty()) {
                ivAllergyWarning.visibility = View.VISIBLE
                tvAllergyTag.visibility = View.VISIBLE
            } else {
                ivAllergyWarning.visibility = View.GONE
                tvAllergyTag.visibility = View.GONE
            }

            root.setOnClickListener { onClick(pet) }
        }
    }

    override fun getItemCount() = pets.size
}
