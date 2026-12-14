package com.ute.pawsin.database.daos

import com.ute.pawsin.database.room.PawsInnRoomDatabase
import com.ute.pawsin.database.room.dao.PetWithOwnerTuple
import com.ute.pawsin.database.room.entities.PetEntity
import com.ute.pawsin.database.room.entities.PetHealthRecordEntity
import com.ute.pawsin.model.Pet
import com.ute.pawsin.model.PetHealthRecord

class PetDao(private val roomDb: PawsInnRoomDatabase) {

    private val dao get() = roomDb.petDao()

    private fun PetWithOwnerTuple.toModel(): Pet = Pet(
        id = petId,
        customerId = customerId,
        customerName = customerName ?: "Khách",
        customerPhone = customerPhone ?: "",
        name = petName,
        species = species,
        breed = breed ?: "",
        age = age ?: "1 tuổi",
        weightKg = weightKg,
        status = status ?: "Ngoại trú",
        currentRoomCode = currentRoomCode,
        allergyWarning = allergyWarning,
        dietNotes = dietNotes,
        vaccinationStatus = vaccinationStatus ?: "Đủ",
        temperature = temperature ?: "38.5°C",
        dewormingDate = dewormingDate ?: "15/09",
        doctorName = doctorName ?: "Dr. Lê Văn An"
    )

    fun getAllPets(): List<Pet> = dao.getAllPetsWithOwners().map { it.toModel() }

    fun getPetById(petId: Int): Pet? = getAllPets().find { it.id == petId }

    fun getPetByName(name: String): Pet? {
        val cleanName = name.substringBefore("(").replace("Bé ", "", ignoreCase = true).trim()
        val all = getAllPets()
        return all.find {
            it.name.equals(name, ignoreCase = true) ||
                it.name.replace("Bé ", "", ignoreCase = true).trim().equals(cleanName, ignoreCase = true)
        }
    }

    fun getPetsByCustomerId(customerId: Int): List<Pet> =
        getAllPets().filter { it.customerId == customerId }

    fun insertPet(
        customerId: Int,
        petName: String,
        species: String,
        breed: String,
        age: String,
        weightKg: Double,
        allergyWarning: String?,
        dietNotes: String?
    ): Long {
        return dao.insertPet(
            PetEntity(
                customerId = customerId,
                petName = petName.trim(),
                species = species,
                breed = breed.trim(),
                age = age.trim().ifEmpty { "1 tuổi" },
                weightKg = weightKg,
                status = "Ngoại trú",
                allergyWarning = allergyWarning?.trim()?.ifEmpty { null },
                dietNotes = dietNotes?.trim()?.ifEmpty { "Khẩu phần tiêu chuẩn + nước sạch" },
                vaccinationStatus = "Đủ",
                temperature = "38.5°C",
                dewormingDate = "15/09",
                doctorName = "Dr. Lê Văn An"
            )
        )
    }

    fun updatePetHealthProfile(
        petId: Int,
        weightKg: Double,
        temperature: String,
        dewormingDate: String,
        allergyWarning: String?,
        dietNotes: String?
    ): Boolean {
        return dao.updatePetHealthProfile(
            petId = petId,
            weightKg = weightKg,
            temperature = temperature.trim(),
            dewormingDate = dewormingDate.trim(),
            allergyWarning = allergyWarning?.trim()?.ifEmpty { null },
            dietNotes = dietNotes?.trim()?.ifEmpty { null }
        ) > 0
    }

    fun updatePetStatus(petId: Int, status: String, currentRoomCode: String?): Boolean {
        return dao.updatePetStatus(petId, status, currentRoomCode) > 0
    }

    fun getHealthRecords(petId: Int): List<PetHealthRecord> {
        return dao.getHealthRecords(petId).map {
            PetHealthRecord(
                id = it.recordId,
                petId = it.petId,
                recordType = it.recordType,
                title = it.title,
                detail = it.detail ?: "",
                recordedDate = it.recordedDate,
                expirationDate = it.expirationDate ?: "",
                doctorName = it.doctorName ?: "Dr. Lê Văn An",
                isValid = it.isValid == 1
            )
        }
    }

    fun insertHealthRecord(
        petId: Int,
        title: String,
        recordedDate: String,
        expirationDate: String,
        doctorName: String = "Dr. Lê Văn An",
        isValid: Boolean = true
    ): Long {
        return dao.insertHealthRecord(
            PetHealthRecordEntity(
                petId = petId,
                recordType = "VACCINE",
                title = title.trim(),
                detail = "Tiêm: $recordedDate • Hạn: $expirationDate",
                recordedDate = recordedDate.trim(),
                expirationDate = expirationDate.trim(),
                doctorName = doctorName,
                isValid = if (isValid) 1 else 0
            )
        )
    }
}
