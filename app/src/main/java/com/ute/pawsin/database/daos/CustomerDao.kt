package com.ute.pawsin.database.daos

import com.ute.pawsin.database.room.PawsInnRoomDatabase
import com.ute.pawsin.database.room.entities.CustomerEntity
import com.ute.pawsin.model.Customer
import java.text.SimpleDateFormat
import java.util.Locale

class CustomerDao(private val roomDb: PawsInnRoomDatabase) {

    private val dao get() = roomDb.customerDao()
    private val petDao get() = roomDb.petDao()

    private fun CustomerEntity.toModel(): Customer {
        val pets = petDao.getPetSummariesByCustomerId(customerId).map {
            val breed = it.breed.orEmpty()
            if (breed.isNotEmpty()) "${it.petName} ($breed)" else it.petName
        }
        return Customer(
            id = customerId,
            name = fullName,
            phone = phone,
            membershipTier = membershipTier,
            points = loyaltyPoints,
            totalBookings = totalBookings,
            joinedDate = createdAt,
            petsList = pets,
            address = address.orEmpty()
        )
    }

    fun getAllCustomers(): List<Customer> = dao.getAllCustomers().map { it.toModel() }

    fun getCustomerById(customerId: Int): Customer? = dao.getCustomerById(customerId)?.toModel()

    fun getCustomerByPhone(phone: String): Customer? {
        val clean = phone.replace(" ", "").trim()
        return getAllCustomers().find { it.phone.replace(" ", "").trim() == clean }
    }

    fun getCustomerByName(name: String): Customer? {
        val clean = name.replace("Chị ", "").replace("Anh ", "").trim()
        return getAllCustomers().find {
            it.name.equals(name, ignoreCase = true) ||
                it.name.contains(clean, ignoreCase = true)
        }
    }

    fun searchCustomers(query: String): List<Customer> {
        val all = getAllCustomers()
        if (query.isEmpty()) return all
        val lower = query.lowercase()
        return all.filter {
            it.name.lowercase().contains(lower) ||
                it.phone.replace(" ", "").contains(lower.replace(" ", "")) ||
                it.petsList.any { pet -> pet.lowercase().contains(lower) }
        }
    }

    fun insertCustomer(
        name: String,
        phone: String,
        address: String = "",
        membershipTier: String = "Mới"
    ): Long {
        if (getCustomerByPhone(phone) != null) return -2L
        val today = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(System.currentTimeMillis())
        return dao.insertCustomer(
            CustomerEntity(
                fullName = name.trim(),
                phone = phone.trim(),
                address = address.trim(),
                membershipTier = membershipTier,
                loyaltyPoints = 50,
                totalBookings = 0,
                createdAt = today
            )
        )
    }

    fun updateCustomer(
        customerId: Int,
        name: String,
        phone: String,
        address: String,
        membershipTier: String,
        points: Int
    ): Boolean {
        return dao.updateCustomer(
            customerId = customerId,
            name = name.trim(),
            phone = phone.trim(),
            address = address.trim(),
            membershipTier = membershipTier,
            points = points.coerceAtLeast(0)
        ) > 0
    }
}
