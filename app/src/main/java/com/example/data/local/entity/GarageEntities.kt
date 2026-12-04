package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val initials: String,
    val email: String = "",
    val role: String, // OWNER
    val roleLabel: String,
    val pinHash: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "customers",
    indices = [Index(value = ["phone"]), Index(value = ["fullName"])]
)
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val localName: String = "", // Optional Hindi / Punjabi script display name
    val phone: String,
    val address: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "vehicles",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["customerId"]),
        Index(value = ["registrationNumber"], unique = true),
        Index(value = ["registrationCompact"], unique = true)
    ]
)
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val registrationNumber: String,
    val registrationCompact: String,
    val vehicleType: String, // MOTORCYCLE, SCOOTER
    val brand: String,
    val model: String,
    val color: String = "",
    val engineCc: String = "",
    val odometerKm: Int = 0,
    val registrationYear: String = "",
    val notes: String = "",
    val photoPath: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "products",
    indices = [Index(value = ["name"]), Index(value = ["category"])]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val sku: String = "",
    val purchasePricePaise: Long,
    val sellingPricePaise: Long,
    val currentStock: Int,
    val lowStockThreshold: Int = 5,
    val unit: String = "pcs",
    val photoPath: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "services",
    foreignKeys = [
        ForeignKey(
            entity = VehicleEntity::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["vehicleId"]), Index(value = ["customerId"]), Index(value = ["serviceDate"])]
)
data class ServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val customerId: Long,
    val vehicleRegSnapshot: String,
    val vehicleModelSnapshot: String,
    val customerNameSnapshot: String,
    val serviceDate: Long,
    val title: String,
    val complaint: String,
    val workPerformed: String,
    val labourChargesPaise: Long,
    val partsTotalPaise: Long,
    val estimatedTotalPaise: Long,
    val status: String, // PENDING, IN_PROGRESS, COMPLETED
    val notes: String = "",
    val odometerAtService: Int = 0,
    val isStockDeducted: Boolean = false,
    val createdByUserId: Long = 1L,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "service_items",
    foreignKeys = [
        ForeignKey(
            entity = ServiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["serviceId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["serviceId"]), Index(value = ["productId"])]
)
data class ServiceItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val serviceId: Long,
    val productId: Long? = null,
    val itemType: String, // PART, TASK
    val itemName: String,
    val quantity: Int,
    val unitPricePaise: Long,
    val purchaseCostPaise: Long = 0L,
    val lineTotalPaise: Long
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "inventory_transactions",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["productId"]), Index(value = ["createdAt"])]
)
data class InventoryTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val productNameSnapshot: String,
    val transactionType: String, // STOCK_IN, STOCK_OUT, ADJUSTMENT, INVOICE_DEDUCTION, SERVICE_DEDUCTION
    val quantityDelta: Int,
    val stockAfter: Int,
    val referenceId: Long? = null,
    val referenceLabel: String = "",
    val performedByUserId: Long = 1L,
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "invoices",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = VehicleEntity::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = ServiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["serviceId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["invoiceNumber"], unique = true),
        Index(value = ["customerId"]),
        Index(value = ["vehicleId"]),
        Index(value = ["serviceId"]),
        Index(value = ["invoiceDate"])
    ]
)
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,
    val customerId: Long,
    val vehicleId: Long,
    val serviceId: Long? = null,
    val customerNameSnapshot: String,
    val customerPhoneSnapshot: String,
    val vehicleRegSnapshot: String,
    val vehicleModelSnapshot: String,
    val invoiceDate: Long,
    val subtotalPaise: Long,
    val discountPaise: Long,
    val taxPercent: Int = 0,
    val taxAmountPaise: Long = 0L,
    val grandTotalPaise: Long,
    val paidAmountPaise: Long,
    val pendingAmountPaise: Long,
    val paymentStatus: String, // PAID, PARTIAL, PENDING
    val paymentMethod: String, // UPI, CASH, CARD
    val notes: String = "",
    val isStockDeducted: Boolean = false,
    val createdByUserId: Long = 1L,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "invoice_items",
    foreignKeys = [
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoiceId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["invoiceId"]), Index(value = ["productId"])]
)
data class InvoiceItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceId: Long,
    val productId: Long? = null,
    val itemType: String, // PART, LABOUR
    val description: String,
    val quantity: Int,
    val unitPricePaise: Long,
    val purchaseCostPaise: Long = 0L,
    val lineTotalPaise: Long
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoiceId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["invoiceId"]), Index(value = ["paymentDate"])]
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceId: Long,
    val customerId: Long,
    val amountPaise: Long,
    val paymentMethod: String, // UPI, CASH, CARD
    val paymentDate: Long,
    val referenceNote: String = "",
    val recordedByUserId: Long = 1L
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "workshop_settings")
data class WorkshopSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val businessName: String = "Ravi Auto Center",
    val ownerName: String = "Aryan",
    val address: String = "",
    val phone: String = "",
    val gstNumber: String = "",
    val invoicePrefix: String = "INV-2026-",
    val nextInvoiceSequence: Int = 1,
    val defaultTaxPercent: Int = 0,
    val currencySymbol: String = "₹",
    val invoiceFooterNote: String = "Thank you for visiting Ravi Auto Center!",
    val languagePreference: String = "English UI + Hindi & Punjabi Data",
    val updatedAt: Long = System.currentTimeMillis()
)
