package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.core.util.AuthConfig
import com.example.data.local.dao.CustomerDao
import com.example.data.local.dao.InventoryTransactionDao
import com.example.data.local.dao.InvoiceDao
import com.example.data.local.dao.ProductDao
import com.example.data.local.dao.ServiceDao
import com.example.data.local.dao.UserDao
import com.example.data.local.dao.VehicleDao
import com.example.data.local.dao.WorkshopSettingsDao
import com.example.data.local.entity.CustomerEntity
import com.example.data.local.entity.InventoryTransactionEntity
import com.example.data.local.entity.InvoiceEntity
import com.example.data.local.entity.InvoiceItemEntity
import com.example.data.local.entity.PaymentEntity
import com.example.data.local.entity.ProductEntity
import com.example.data.local.entity.ServiceEntity
import com.example.data.local.entity.ServiceItemEntity
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.VehicleEntity
import com.example.data.local.entity.WorkshopSettingsEntity

@Database(
    entities = [
        UserEntity::class,
        CustomerEntity::class,
        VehicleEntity::class,
        ProductEntity::class,
        ServiceEntity::class,
        ServiceItemEntity::class,
        InventoryTransactionEntity::class,
        InvoiceEntity::class,
        InvoiceItemEntity::class,
        PaymentEntity::class,
        WorkshopSettingsEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class GarageOSDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun customerDao(): CustomerDao
    abstract fun vehicleDao(): VehicleDao
    abstract fun productDao(): ProductDao
    abstract fun serviceDao(): ServiceDao
    abstract fun inventoryTransactionDao(): InventoryTransactionDao
    abstract fun invoiceDao(): InvoiceDao
    abstract fun workshopSettingsDao(): WorkshopSettingsDao

    companion object {
        const val DATABASE_NAME = "garageos_ravi_auto.db"

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE vehicles ADD COLUMN photoPath TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE products ADD COLUMN photoPath TEXT NOT NULL DEFAULT ''")
            }
        }

        fun create(context: Context): GarageOSDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                GarageOSDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(MIGRATION_2_3)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
        }
    }
}

/**
 * Initializes only the authorized owner account and clean workshop settings.
 * Zero sample/fake customers, vehicles, inventory, services, or invoices are seeded.
 */
object DatabaseSeeder {
    suspend fun seedIfEmpty(db: GarageOSDatabase) {
        if (db.userDao().getAllUsers().isNotEmpty()) return

        db.withTransaction {
            val now = System.currentTimeMillis()

            // Single authorized Gmail account (aryanbh84@gmail.com)
            db.userDao().upsertUser(
                UserEntity(
                    id = 1L,
                    name = "Aryan",
                    initials = "AR",
                    email = AuthConfig.AUTHORIZED_EMAIL,
                    role = "OWNER",
                    roleLabel = "Authorized Admin · ${AuthConfig.AUTHORIZED_EMAIL}",
                    pinHash = AuthConfig.INITIAL_OWNER_PASSWORD_HASH,
                    isActive = true,
                    createdAt = now
                )
            )

            // Clean initial workshop profile (zero fake operational records)
            db.workshopSettingsDao().upsert(
                WorkshopSettingsEntity(
                    id = 1,
                    businessName = "Ravi Auto Center",
                    ownerName = "Aryan",
                    address = "",
                    phone = "",
                    gstNumber = "",
                    invoicePrefix = "INV-2026-",
                    nextInvoiceSequence = 1,
                    defaultTaxPercent = 0,
                    currencySymbol = "₹",
                    invoiceFooterNote = "Thank you for visiting Ravi Auto Center!",
                    languagePreference = "English UI + Hindi & Punjabi Data",
                    updatedAt = now
                )
            )
        }
    }
}
