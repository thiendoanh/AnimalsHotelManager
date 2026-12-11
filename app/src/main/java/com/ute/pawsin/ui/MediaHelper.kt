package com.ute.pawsin.ui

import androidx.annotation.DrawableRes
import com.ute.pawsin.R

object MediaHelper {

    @DrawableRes
    fun getPetPhotoRes(petName: String?, species: String? = null, breed: String? = null): Int {
        val text = "${petName.orEmpty()} ${breed.orEmpty()}".lowercase()
        return when {
            text.contains("milo") || text.contains("corgi") || text.contains("golden") -> R.drawable.img_pet_milo
            text.contains("mimi") || text.contains("miu") || text.contains("mun") ||
                text.contains("mèo") || text.contains("cat") || text.contains("aln") ||
                text.contains("ba tư") -> R.drawable.img_pet_mimi
            text.contains("bơ") || text.contains("bo ") || text == "bo" || text.contains("poodle") -> R.drawable.img_pet_bo
            text.contains("lu") || text.contains("husky") || text.contains("alaska") || text.contains("samoyed") -> R.drawable.img_pet_lu
            species?.contains("mèo", ignoreCase = true) == true -> R.drawable.img_pet_mimi
            else -> R.drawable.img_pet_milo
        }
    }

    @DrawableRes
    fun getRoomPhotoRes(roomCode: String?, roomType: String? = null): Int {
        val text = "${roomCode.orEmpty()} ${roomType.orEmpty()}".lowercase()
        return if (text.contains("cat") || text.contains("mèo") || text.contains("p101") || text.contains("p104")) {
            R.drawable.img_room_cat
        } else {
            R.drawable.img_room_dog
        }
    }

    @DrawableRes
    fun getProductPhotoRes(itemName: String?, category: String? = null): Int {
        val text = "${itemName.orEmpty()} ${category.orEmpty()}".lowercase()
        return when {
            text.contains("tắm") || text.contains("sos") || text.contains("spa") || text.contains("shampoo") -> R.drawable.img_prod_shampoo
            text.contains("pate") || text.contains("ciao") || text.contains("snack") || text.contains("thưởng") -> R.drawable.img_prod_pate
            text.contains("cát") || text.contains("tofu") || text.contains("vệ sinh") || text.contains("vật tư") -> R.drawable.img_prod_litter
            else -> R.drawable.img_prod_food
        }
    }

    fun formatVnd(amount: Long): String {
        return "${String.format("%,d", amount).replace(',', '.')} đ"
    }
}
