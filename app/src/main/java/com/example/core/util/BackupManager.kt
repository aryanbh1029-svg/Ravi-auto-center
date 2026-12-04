package com.example.core.util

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
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.security.MessageDigest

@JsonClass(generateAdapter = true)
data class GarageBackupPayload(
    val schemaVersion: Int = 1,
    val appVersion: String = "2.4.0",
    val exportedAt: Long = System.currentTimeMillis(),
    val workshopName: String = "Ravi Auto Center",
    val checksumSha256: String = "",
    val users: List<UserEntity> = emptyList(),
    val workshopSettings: WorkshopSettingsEntity? = null,
    val customers: List<CustomerEntity> = emptyList(),
    val vehicles: List<VehicleEntity> = emptyList(),
    val products: List<ProductEntity> = emptyList(),
    val services: List<ServiceEntity> = emptyList(),
    val serviceItems: List<ServiceItemEntity> = emptyList(),
    val inventoryTransactions: List<InventoryTransactionEntity> = emptyList(),
    val invoices: List<InvoiceEntity> = emptyList(),
    val invoiceItems: List<InvoiceItemEntity> = emptyList(),
    val payments: List<PaymentEntity> = emptyList()
)

object BackupSerializer {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(GarageBackupPayload::class.java).indent("  ")

    fun serialize(payload: GarageBackupPayload): String {
        val unsigned = payload.copy(checksumSha256 = "")
        val raw = adapter.toJson(unsigned)
        val checksum = sha256(raw)
        return adapter.toJson(unsigned.copy(checksumSha256 = checksum))
    }

    fun deserializeAndVerify(json: String): Result<GarageBackupPayload> {
        return try {
            val parsed = adapter.fromJson(json)
                ?: return Result.failure(IllegalArgumentException("Empty or unreadable backup file."))
            if (parsed.schemaVersion != 1) {
                return Result.failure(IllegalArgumentException("Unsupported backup version ${parsed.schemaVersion}."))
            }
            if (parsed.checksumSha256.isNotBlank()) {
                val expected = sha256(adapter.toJson(parsed.copy(checksumSha256 = "")))
                if (expected != parsed.checksumSha256) {
                    return Result.failure(IllegalArgumentException("Backup integrity check failed. File may be corrupted."))
                }
            }
            Result.success(parsed)
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Invalid GarageOS backup format: ${e.message}"))
        }
    }

    private fun sha256(content: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(content.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
