package com.ute.pawsin.database.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ute.pawsin.database.room.dao.*
import com.ute.pawsin.database.room.entities.*

@Database(
    entities = [
        EmployeeEntity::class,
        ShiftEntity::class,
        CustomerEntity::class,
        PetEntity::class,
        PetHealthRecordEntity::class,
        RoomEntity::class,
        ServiceEntity::class,
        BookingEntity::class,
        BookingServiceEntity::class,
        CarePlanItemEntity::class,
        CareLogEntity::class,
        InvoiceEntity::class,
        InventoryItemEntity::class,
        InventoryTransactionEntity::class,
        RoomCleaningLogEntity::class
    ],
    version = 4,
    exportSchema = true
)
@TypeConverters(PawsInnConverters::class)
abstract class PawsInnRoomDatabase : RoomDatabase() {

    abstract fun employeeDao(): EmployeeRoomDao
    abstract fun roomDao(): RoomRoomDao
    abstract fun customerDao(): CustomerRoomDao
    abstract fun petDao(): PetRoomDao
    abstract fun bookingDao(): BookingRoomDao
    abstract fun invoiceDao(): InvoiceRoomDao
    abstract fun inventoryDao(): InventoryRoomDao
    abstract fun careDao(): CareRoomDao

    companion object {
        const val DATABASE_NAME = "pawsin_room.db"

        @Volatile
        private var INSTANCE: PawsInnRoomDatabase? = null

        fun getInstance(context: Context): PawsInnRoomDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PawsInnRoomDatabase::class.java,
                    DATABASE_NAME
                )
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { db ->
                        RoomDatabaseSeeder.seedIfEmpty(db)
                        INSTANCE = db
                    }
            }
        }
    }
}
