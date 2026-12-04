package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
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
import kotlinx.coroutines.flow.Flow

data class CustomerSummaryRow(
    val id: Long,
    val fullName: String,
    val localName: String,
    val phone: String,
    val address: String,
    val notes: String,
    val vehicleCount: Int,
    val totalSpentPaise: Long,
    val pendingAmountPaise: Long
)

data class VehicleSummaryRow(
    val id: Long,
    val customerId: Long,
    val registrationNumber: String,
    val vehicleType: String,
    val brand: String,
    val model: String,
    val color: String,
    val engineCc: String,
    val odometerKm: Int,
    val notes: String,
    val photoPath: String,
    val ownerName: String,
    val ownerLocalName: String,
    val ownerPhone: String,
    val lastServiceDate: Long?,
    val latestServiceStatus: String?,
    val pendingAmountPaise: Long
)

data class PartUsageStat(
    val itemName: String,
    val totalQuantity: Int,
    val totalRevenuePaise: Long
)

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY id ASC")
    fun observeUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users ORDER BY id ASC")
    suspend fun getAllUsers(): List<UserEntity>

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: Long): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(users: List<UserEntity>)

    @Query("DELETE FROM users")
    suspend fun clearAll()
}

@Dao
interface CustomerDao {
    @Query(
        """
        SELECT c.id, c.fullName, c.localName, c.phone, c.address, c.notes,
               (SELECT COUNT(*) FROM vehicles v WHERE v.customerId = c.id) AS vehicleCount,
               COALESCE((SELECT SUM(i.grandTotalPaise) FROM invoices i WHERE i.customerId = c.id), 0) AS totalSpentPaise,
               COALESCE((SELECT SUM(i.pendingAmountPaise) FROM invoices i WHERE i.customerId = c.id), 0) AS pendingAmountPaise
        FROM customers c
        ORDER BY c.fullName COLLATE NOCASE ASC
        """
    )
    fun observeCustomerSummaries(): Flow<List<CustomerSummaryRow>>

    @Query("SELECT * FROM customers ORDER BY fullName COLLATE NOCASE ASC")
    fun observeAllCustomers(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers ORDER BY id ASC")
    suspend fun getAllCustomers(): List<CustomerEntity>

    @Query("SELECT * FROM customers WHERE id = :id")
    fun observeCustomer(id: Long): Flow<CustomerEntity?>

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun getCustomerById(id: Long): CustomerEntity?

    @Query("SELECT * FROM customers WHERE REPLACE(REPLACE(phone, ' ', ''), '+91', '') = :normalizedPhone AND id != :excludeId LIMIT 1")
    suspend fun findByNormalizedPhone(normalizedPhone: String, excludeId: Long = -1L): CustomerEntity?

    @Query("SELECT COUNT(*) FROM customers")
    fun observeCustomerCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(customer: CustomerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(customers: List<CustomerEntity>)

    @Update
    suspend fun update(customer: CustomerEntity)

    @Delete
    suspend fun delete(customer: CustomerEntity)

    @Query("DELETE FROM customers")
    suspend fun clearAll()
}

@Dao
interface VehicleDao {
    @Query(
        """
        SELECT v.id, v.customerId, v.registrationNumber, v.vehicleType, v.brand, v.model,
               v.color, v.engineCc, v.odometerKm, v.notes, v.photoPath,
               c.fullName AS ownerName, c.localName AS ownerLocalName, c.phone AS ownerPhone,
               (SELECT MAX(s.serviceDate) FROM services s WHERE s.vehicleId = v.id) AS lastServiceDate,
               (SELECT s.status FROM services s WHERE s.vehicleId = v.id ORDER BY s.serviceDate DESC, s.id DESC LIMIT 1) AS latestServiceStatus,
               COALESCE((SELECT SUM(i.pendingAmountPaise) FROM invoices i WHERE i.vehicleId = v.id), 0) AS pendingAmountPaise
        FROM vehicles v
        INNER JOIN customers c ON c.id = v.customerId
        ORDER BY COALESCE((SELECT MAX(s.serviceDate) FROM services s WHERE s.vehicleId = v.id), v.createdAt) DESC
        """
    )
    fun observeVehicleSummaries(): Flow<List<VehicleSummaryRow>>

    @Query("SELECT * FROM vehicles WHERE customerId = :customerId ORDER BY updatedAt DESC")
    fun observeVehiclesForCustomer(customerId: Long): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles WHERE id = :id")
    fun observeVehicle(id: Long): Flow<VehicleEntity?>

    @Query("SELECT * FROM vehicles WHERE id = :id")
    suspend fun getVehicleById(id: Long): VehicleEntity?

    @Query("SELECT * FROM vehicles ORDER BY id ASC")
    suspend fun getAllVehicles(): List<VehicleEntity>

    @Query("SELECT * FROM vehicles WHERE registrationCompact = :compactReg AND id != :excludeId LIMIT 1")
    suspend fun findByCompactReg(compactReg: String, excludeId: Long = -1L): VehicleEntity?

    @Query("SELECT COUNT(*) FROM vehicles")
    fun observeVehicleCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM vehicles WHERE customerId = :customerId")
    suspend fun countVehiclesForCustomer(customerId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vehicle: VehicleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vehicles: List<VehicleEntity>)

    @Update
    suspend fun update(vehicle: VehicleEntity)

    @Delete
    suspend fun delete(vehicle: VehicleEntity)

    @Query("DELETE FROM vehicles")
    suspend fun clearAll()
}

@Dao
interface ServiceDao {
    @Query("SELECT * FROM services ORDER BY serviceDate DESC, id DESC")
    fun observeAllServices(): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services WHERE vehicleId = :vehicleId ORDER BY serviceDate DESC, id DESC")
    fun observeServicesForVehicle(vehicleId: Long): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services WHERE customerId = :customerId ORDER BY serviceDate DESC, id DESC")
    fun observeServicesForCustomer(customerId: Long): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services WHERE id = :id")
    fun observeService(id: Long): Flow<ServiceEntity?>

    @Query("SELECT * FROM services WHERE id = :id")
    suspend fun getServiceById(id: Long): ServiceEntity?

    @Query("SELECT * FROM services ORDER BY id ASC")
    suspend fun getAllServices(): List<ServiceEntity>

    @Query("SELECT * FROM service_items WHERE serviceId = :serviceId ORDER BY id ASC")
    fun observeItemsForService(serviceId: Long): Flow<List<ServiceItemEntity>>

    @Query("SELECT * FROM service_items WHERE serviceId = :serviceId ORDER BY id ASC")
    suspend fun getItemsForService(serviceId: Long): List<ServiceItemEntity>

    @Query("SELECT * FROM service_items ORDER BY id ASC")
    suspend fun getAllServiceItems(): List<ServiceItemEntity>

    @Query(
        """
        SELECT si.itemName, SUM(si.quantity) AS totalQuantity, SUM(si.lineTotalPaise) AS totalRevenuePaise
        FROM service_items si
        INNER JOIN services s ON s.id = si.serviceId
        WHERE s.vehicleId = :vehicleId AND si.itemType = 'PART'
        GROUP BY si.itemName
        ORDER BY totalQuantity DESC
        """
    )
    fun observePartsUsedForVehicle(vehicleId: Long): Flow<List<PartUsageStat>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: ServiceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllServices(services: List<ServiceEntity>)

    @Update
    suspend fun updateService(service: ServiceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServiceItems(items: List<ServiceItemEntity>)

    @Query("DELETE FROM service_items WHERE serviceId = :serviceId")
    suspend fun deleteItemsForService(serviceId: Long)

    @Query("DELETE FROM services WHERE id = :serviceId")
    suspend fun deleteServiceById(serviceId: Long)

    @Query("DELETE FROM service_items")
    suspend fun clearAllItems()

    @Query("DELETE FROM services")
    suspend fun clearAllServices()
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE ASC")
    fun observeAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE currentStock <= lowStockThreshold ORDER BY currentStock ASC, name ASC")
    fun observeLowStockProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    fun observeProduct(id: Long): Flow<ProductEntity?>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: Long): ProductEntity?

    @Query("SELECT * FROM products ORDER BY id ASC")
    suspend fun getAllProducts(): List<ProductEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Update
    suspend fun update(product: ProductEntity)

    @Delete
    suspend fun delete(product: ProductEntity)

    @Query("DELETE FROM products")
    suspend fun clearAll()
}

@Dao
interface InventoryTransactionDao {
    @Query("SELECT * FROM inventory_transactions WHERE productId = :productId ORDER BY createdAt DESC, id DESC")
    fun observeTransactionsForProduct(productId: Long): Flow<List<InventoryTransactionEntity>>

    @Query("SELECT * FROM inventory_transactions ORDER BY createdAt DESC, id DESC LIMIT :limit")
    fun observeRecentTransactions(limit: Int = 50): Flow<List<InventoryTransactionEntity>>

    @Query("SELECT * FROM inventory_transactions ORDER BY id ASC")
    suspend fun getAllTransactions(): List<InventoryTransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: InventoryTransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<InventoryTransactionEntity>)

    @Query("DELETE FROM inventory_transactions")
    suspend fun clearAll()
}

@Dao
interface InvoiceDao {
    @Query("SELECT * FROM invoices ORDER BY invoiceDate DESC, id DESC")
    fun observeAllInvoices(): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices WHERE vehicleId = :vehicleId ORDER BY invoiceDate DESC, id DESC")
    fun observeInvoicesForVehicle(vehicleId: Long): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices WHERE customerId = :customerId ORDER BY invoiceDate DESC, id DESC")
    fun observeInvoicesForCustomer(customerId: Long): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices WHERE id = :id")
    fun observeInvoice(id: Long): Flow<InvoiceEntity?>

    @Query("SELECT * FROM invoices WHERE id = :id")
    suspend fun getInvoiceById(id: Long): InvoiceEntity?

    @Query("SELECT * FROM invoices WHERE serviceId = :serviceId LIMIT 1")
    suspend fun getInvoiceForService(serviceId: Long): InvoiceEntity?

    @Query("SELECT * FROM invoices ORDER BY id ASC")
    suspend fun getAllInvoices(): List<InvoiceEntity>

    @Query("SELECT * FROM invoice_items WHERE invoiceId = :invoiceId ORDER BY id ASC")
    fun observeItemsForInvoice(invoiceId: Long): Flow<List<InvoiceItemEntity>>

    @Query("SELECT * FROM invoice_items WHERE invoiceId = :invoiceId ORDER BY id ASC")
    suspend fun getItemsForInvoice(invoiceId: Long): List<InvoiceItemEntity>

    @Query("SELECT * FROM invoice_items ORDER BY id ASC")
    fun observeAllInvoiceItems(): Flow<List<InvoiceItemEntity>>

    @Query("SELECT * FROM invoice_items ORDER BY id ASC")
    suspend fun getAllInvoiceItems(): List<InvoiceItemEntity>

    @Query("SELECT * FROM payments WHERE invoiceId = :invoiceId ORDER BY paymentDate DESC, id DESC")
    fun observePaymentsForInvoice(invoiceId: Long): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments ORDER BY paymentDate DESC, id DESC")
    fun observeAllPayments(): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments ORDER BY id ASC")
    suspend fun getAllPayments(): List<PaymentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: InvoiceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllInvoices(invoices: List<InvoiceEntity>)

    @Update
    suspend fun updateInvoice(invoice: InvoiceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoiceItems(items: List<InvoiceItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPayments(payments: List<PaymentEntity>)

    @Query("DELETE FROM invoice_items WHERE invoiceId = :invoiceId")
    suspend fun deleteItemsForInvoice(invoiceId: Long)

    @Query("DELETE FROM invoices WHERE id = :invoiceId")
    suspend fun deleteInvoiceById(invoiceId: Long)

    @Query("DELETE FROM payments")
    suspend fun clearAllPayments()

    @Query("DELETE FROM invoice_items")
    suspend fun clearAllInvoiceItems()

    @Query("DELETE FROM invoices")
    suspend fun clearAllInvoices()
}

@Dao
interface WorkshopSettingsDao {
    @Query("SELECT * FROM workshop_settings WHERE id = 1")
    fun observeSettings(): Flow<WorkshopSettingsEntity?>

    @Query("SELECT * FROM workshop_settings WHERE id = 1")
    suspend fun getSettings(): WorkshopSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: WorkshopSettingsEntity)

    @Query("DELETE FROM workshop_settings")
    suspend fun clearAll()
}
