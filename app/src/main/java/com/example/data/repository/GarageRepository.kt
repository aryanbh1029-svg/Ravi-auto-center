package com.example.data.repository

import androidx.room.withTransaction
import com.example.core.util.AuthConfig
import com.example.core.util.BackupSerializer
import com.example.core.util.CurrencyFormatter
import com.example.core.util.GarageBackupPayload
import com.example.core.util.PasswordHasher
import com.example.core.util.RegNumberNormalizer
import com.example.data.local.DatabaseSeeder
import com.example.data.local.GarageOSDatabase
import com.example.data.local.dao.CustomerSummaryRow
import com.example.data.local.dao.PartUsageStat
import com.example.data.local.dao.VehicleSummaryRow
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
import kotlinx.coroutines.flow.map

data class ServicePartInput(
    val productId: Long?,
    val itemType: String = "PART",
    val name: String,
    val quantity: Int,
    val unitPricePaise: Long,
    val purchaseCostPaise: Long = 0L
)

data class InvoiceLineInput(
    val productId: Long?,
    val itemType: String, // PART or LABOUR
    val description: String,
    val quantity: Int,
    val unitPricePaise: Long,
    val purchaseCostPaise: Long = 0L
)

class GarageRepository(
    private val db: GarageOSDatabase
) {
    private val userDao = db.userDao()
    private val customerDao = db.customerDao()
    private val vehicleDao = db.vehicleDao()
    private val productDao = db.productDao()
    private val serviceDao = db.serviceDao()
    private val inventoryTxDao = db.inventoryTransactionDao()
    private val invoiceDao = db.invoiceDao()
    private val settingsDao = db.workshopSettingsDao()

    suspend fun ensureSeeded() {
        DatabaseSeeder.seedIfEmpty(db)
    }

    // --- Users & Security ---
    fun observeUsers(): Flow<List<UserEntity>> = userDao.observeUsers()

    suspend fun verifyCredentials(email: String, password: String): UserEntity? {
        if (!AuthConfig.isAuthorizedEmail(email)) return null
        val normalizedEmail = AuthConfig.normalizeEmail(email)
        val owner = userDao.getUserById(1L) ?: return null
        if (!owner.isActive || AuthConfig.normalizeEmail(owner.email) != normalizedEmail) return null
        val valid = PasswordHasher.verifyPassword(password, owner.pinHash, normalizedEmail)
        return if (valid) owner else null
    }

    suspend fun updateUserProfile(
        userId: Long,
        newName: String,
        currentPassword: String? = null,
        newPassword: String? = null
    ): Result<Unit> {
        val existing = userDao.getUserById(userId)
            ?: return Result.failure(IllegalStateException("Authorized user not found"))
        val trimmedName = newName.trim()
        if (trimmedName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Name cannot be empty"))
        }

        var nextHash = existing.pinHash
        if (!newPassword.isNullOrEmpty()) {
            if (currentPassword.isNullOrEmpty() ||
                !PasswordHasher.verifyPassword(currentPassword, existing.pinHash, existing.email)
            ) {
                return Result.failure(IllegalArgumentException("Current password is incorrect"))
            }
            if (newPassword.length < 6) {
                return Result.failure(IllegalArgumentException("New password must be at least 6 characters"))
            }
            nextHash = PasswordHasher.hashPassword(newPassword, existing.email)
        }

        val initials = trimmedName.split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { existing.initials }

        val updated = existing.copy(
            name = trimmedName,
            initials = initials,
            pinHash = nextHash
        )
        userDao.upsertUser(updated)
        return Result.success(Unit)
    }

    // --- Workshop Settings ---
    fun observeSettings(): Flow<WorkshopSettingsEntity> =
        settingsDao.observeSettings().map { it ?: WorkshopSettingsEntity() }

    suspend fun getSettings(): WorkshopSettingsEntity =
        settingsDao.getSettings() ?: WorkshopSettingsEntity()

    suspend fun updateSettings(settings: WorkshopSettingsEntity) {
        settingsDao.upsert(settings.copy(id = 1, updatedAt = System.currentTimeMillis()))
    }

    // --- Customers ---
    fun observeCustomerSummaries(): Flow<List<CustomerSummaryRow>> = customerDao.observeCustomerSummaries()
    fun observeAllCustomers(): Flow<List<CustomerEntity>> = customerDao.observeAllCustomers()
    fun observeCustomer(id: Long): Flow<CustomerEntity?> = customerDao.observeCustomer(id)
    fun observeCustomerCount(): Flow<Int> = customerDao.observeCustomerCount()

    suspend fun findDuplicateCustomerByPhone(phone: String, excludeId: Long = -1L): CustomerEntity? {
        val normalized = phone.replace(" ", "").replace("+91", "").trim()
        if (normalized.length < 7) return null
        return customerDao.findByNormalizedPhone(normalized, excludeId)
    }

    suspend fun saveCustomer(customer: CustomerEntity): Long {
        val now = System.currentTimeMillis()
        return if (customer.id == 0L) {
            customerDao.insert(customer.copy(createdAt = now, updatedAt = now))
        } else {
            customerDao.update(customer.copy(updatedAt = now))
            customer.id
        }
    }

    /**
     * Safe deletion policy: prevents orphan destruction if vehicles or invoices exist,
     * returning an explicit explanatory failure message unless clean.
     */
    suspend fun deleteCustomerSafely(customerId: Long): Result<Unit> {
        val customer = customerDao.getCustomerById(customerId)
            ?: return Result.failure(IllegalStateException("Customer not found"))
        val vehicleCount = vehicleDao.countVehiclesForCustomer(customerId)
        if (vehicleCount > 0) {
            return Result.failure(
                IllegalStateException(
                    "Cannot delete ${customer.fullName}: $vehicleCount registered vehicle(s) and historical records are linked. Keep customer records to preserve vehicle service history."
                )
            )
        }
        return try {
            customerDao.delete(customer)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Cannot delete customer with existing invoices or services."))
        }
    }

    // --- Vehicles ---
    fun observeVehicleSummaries(): Flow<List<VehicleSummaryRow>> = vehicleDao.observeVehicleSummaries()
    fun observeVehiclesForCustomer(customerId: Long): Flow<List<VehicleEntity>> = vehicleDao.observeVehiclesForCustomer(customerId)
    fun observeVehicle(id: Long): Flow<VehicleEntity?> = vehicleDao.observeVehicle(id)
    fun observeVehicleCount(): Flow<Int> = vehicleDao.observeVehicleCount()

    suspend fun findDuplicateVehicle(regNumber: String, excludeId: Long = -1L): VehicleEntity? {
        val compact = RegNumberNormalizer.compactKey(regNumber)
        if (compact.isEmpty()) return null
        return vehicleDao.findByCompactReg(compact, excludeId)
    }

    suspend fun saveVehicle(vehicle: VehicleEntity): Result<Long> {
        val normalized = RegNumberNormalizer.normalize(vehicle.registrationNumber)
        val compact = RegNumberNormalizer.compactKey(normalized)
        if (compact.isEmpty()) {
            return Result.failure(IllegalArgumentException("Registration number is required."))
        }
        val duplicate = vehicleDao.findByCompactReg(compact, vehicle.id)
        if (duplicate != null) {
            return Result.failure(
                IllegalStateException("Duplicate registration number: ${duplicate.registrationNumber} is already registered.")
            )
        }
        val now = System.currentTimeMillis()
        val prepared = vehicle.copy(
            registrationNumber = normalized,
            registrationCompact = compact,
            updatedAt = now,
            createdAt = if (vehicle.id == 0L) now else vehicle.createdAt
        )
        return try {
            val id = if (prepared.id == 0L) {
                vehicleDao.insert(prepared)
            } else {
                vehicleDao.update(prepared)
                prepared.id
            }
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Services ---
    fun observeAllServices(): Flow<List<ServiceEntity>> = serviceDao.observeAllServices()
    fun observeServicesForVehicle(vehicleId: Long): Flow<List<ServiceEntity>> = serviceDao.observeServicesForVehicle(vehicleId)
    fun observeServicesForCustomer(customerId: Long): Flow<List<ServiceEntity>> = serviceDao.observeServicesForCustomer(customerId)
    fun observeService(serviceId: Long): Flow<ServiceEntity?> = serviceDao.observeService(serviceId)
    fun observeServiceItems(serviceId: Long): Flow<List<ServiceItemEntity>> = serviceDao.observeItemsForService(serviceId)
    fun observePartsUsedForVehicle(vehicleId: Long): Flow<List<PartUsageStat>> = serviceDao.observePartsUsedForVehicle(vehicleId)

    suspend fun getServiceWithItems(serviceId: Long): Pair<ServiceEntity, List<ServiceItemEntity>>? {
        val service = serviceDao.getServiceById(serviceId) ?: return null
        val items = serviceDao.getItemsForService(serviceId)
        return service to items
    }

    /**
     * Atomically creates or updates a service record + line items.
     * Automatically deducts stock once when status becomes COMPLETED (guarded by isStockDeducted).
     */
    suspend fun saveServiceRecord(
        serviceId: Long = 0L,
        vehicleId: Long,
        serviceDate: Long,
        title: String,
        complaint: String,
        workPerformed: String,
        labourChargesPaise: Long,
        status: String,
        notes: String,
        odometerAtService: Int,
        parts: List<ServicePartInput>,
        performedByUserId: Long
    ): Result<Long> {
        val vehicle = vehicleDao.getVehicleById(vehicleId)
            ?: return Result.failure(IllegalArgumentException("Please select a valid vehicle."))
        val customer = customerDao.getCustomerById(vehicle.customerId)
            ?: return Result.failure(IllegalArgumentException("Vehicle owner not found."))

        return db.withTransaction {
            val existing = if (serviceId > 0L) serviceDao.getServiceById(serviceId) else null
            val partsTotal = parts.sumOf { it.unitPricePaise * it.quantity }
            val total = partsTotal + labourChargesPaise
            val now = System.currentTimeMillis()

            val shouldDeductNow = status == "COMPLETED" && (existing == null || !existing.isStockDeducted)
            val alreadyDeducted = existing?.isStockDeducted == true

            val entity = ServiceEntity(
                id = serviceId,
                vehicleId = vehicle.id,
                customerId = customer.id,
                vehicleRegSnapshot = vehicle.registrationNumber,
                vehicleModelSnapshot = "${vehicle.brand} ${vehicle.model}".trim(),
                customerNameSnapshot = customer.fullName,
                serviceDate = serviceDate,
                title = title.ifBlank { complaint.take(50).ifBlank { "General Service" } },
                complaint = complaint.trim(),
                workPerformed = workPerformed.trim(),
                labourChargesPaise = labourChargesPaise,
                partsTotalPaise = partsTotal,
                estimatedTotalPaise = total,
                status = status,
                notes = notes.trim(),
                odometerAtService = odometerAtService,
                isStockDeducted = alreadyDeducted || shouldDeductNow,
                createdByUserId = existing?.createdByUserId ?: performedByUserId,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now
            )

            val savedId = if (serviceId == 0L) {
                serviceDao.insertService(entity)
            } else {
                serviceDao.updateService(entity)
                serviceDao.deleteItemsForService(serviceId)
                serviceId
            }

            val itemEntities = parts.map { part ->
                ServiceItemEntity(
                    serviceId = savedId,
                    productId = part.productId,
                    itemType = part.itemType,
                    itemName = part.name,
                    quantity = part.quantity,
                    unitPricePaise = part.unitPricePaise,
                    purchaseCostPaise = part.purchaseCostPaise,
                    lineTotalPaise = part.unitPricePaise * part.quantity
                )
            }
            if (itemEntities.isNotEmpty()) {
                serviceDao.insertServiceItems(itemEntities)
            }

            if (odometerAtService > vehicle.odometerKm) {
                vehicleDao.update(vehicle.copy(odometerKm = odometerAtService, updatedAt = now))
            }

            if (shouldDeductNow) {
                deductInventoryForParts(
                    parts = parts.filter { it.itemType == "PART" && it.productId != null },
                    txType = "SERVICE_DEDUCTION",
                    referenceId = savedId,
                    referenceLabel = "Service #$savedId · ${vehicle.registrationNumber}",
                    performedByUserId = performedByUserId
                )
            }

            Result.success(savedId)
        }
    }

    suspend fun updateServiceStatus(serviceId: Long, newStatus: String, performedByUserId: Long) {
        db.withTransaction {
            val existing = serviceDao.getServiceById(serviceId) ?: return@withTransaction
            val shouldDeductNow = newStatus == "COMPLETED" && !existing.isStockDeducted
            serviceDao.updateService(
                existing.copy(
                    status = newStatus,
                    isStockDeducted = existing.isStockDeducted || shouldDeductNow,
                    updatedAt = System.currentTimeMillis()
                )
            )
            if (shouldDeductNow) {
                val items = serviceDao.getItemsForService(serviceId)
                    .filter { it.itemType == "PART" && it.productId != null }
                    .map {
                        ServicePartInput(
                            productId = it.productId,
                            itemType = it.itemType,
                            name = it.itemName,
                            quantity = it.quantity,
                            unitPricePaise = it.unitPricePaise,
                            purchaseCostPaise = it.purchaseCostPaise
                        )
                    }
                deductInventoryForParts(
                    parts = items,
                    txType = "SERVICE_DEDUCTION",
                    referenceId = serviceId,
                    referenceLabel = "Service #$serviceId · ${existing.vehicleRegSnapshot}",
                    performedByUserId = performedByUserId
                )
            }
        }
    }

    // --- Billing & Invoices ---
    fun observeAllInvoices(): Flow<List<InvoiceEntity>> = invoiceDao.observeAllInvoices()
    fun observeInvoicesForVehicle(vehicleId: Long): Flow<List<InvoiceEntity>> = invoiceDao.observeInvoicesForVehicle(vehicleId)
    fun observeInvoicesForCustomer(customerId: Long): Flow<List<InvoiceEntity>> = invoiceDao.observeInvoicesForCustomer(customerId)
    fun observeInvoice(invoiceId: Long): Flow<InvoiceEntity?> = invoiceDao.observeInvoice(invoiceId)
    fun observeInvoiceItems(invoiceId: Long): Flow<List<InvoiceItemEntity>> = invoiceDao.observeItemsForInvoice(invoiceId)
    fun observeAllInvoiceItems(): Flow<List<InvoiceItemEntity>> = invoiceDao.observeAllInvoiceItems()
    fun observePaymentsForInvoice(invoiceId: Long): Flow<List<PaymentEntity>> = invoiceDao.observePaymentsForInvoice(invoiceId)
    fun observeAllPayments(): Flow<List<PaymentEntity>> = invoiceDao.observeAllPayments()

    suspend fun getInvoiceWithItems(invoiceId: Long): Pair<InvoiceEntity, List<InvoiceItemEntity>>? {
        val invoice = invoiceDao.getInvoiceById(invoiceId) ?: return null
        val items = invoiceDao.getItemsForInvoice(invoiceId)
        return invoice to items
    }

    suspend fun previewNextInvoiceNumber(): String {
        val settings = getSettings()
        return "${settings.invoicePrefix}${settings.nextInvoiceSequence.toString().padStart(3, '0')}"
    }

    /**
     * Creates a finalized invoice atomically with exact INR calculation, automatic invoice numbering,
     * payment recording (Paid / Partial / Pending), and duplicate-safe inventory stock deduction.
     */
    suspend fun createInvoice(
        vehicleId: Long,
        serviceId: Long? = null,
        invoiceDate: Long,
        lines: List<InvoiceLineInput>,
        discountPaise: Long,
        taxPercent: Int,
        paymentMethod: String,
        paymentStatusSelection: String, // PAID, PARTIAL, PENDING
        partialPaidPaise: Long = 0L,
        notes: String = "",
        performedByUserId: Long
    ): Result<Long> {
        if (lines.isEmpty()) {
            return Result.failure(IllegalArgumentException("Add at least one spare part or labour charge."))
        }
        val vehicle = vehicleDao.getVehicleById(vehicleId)
            ?: return Result.failure(IllegalArgumentException("Vehicle not found."))
        val customer = customerDao.getCustomerById(vehicle.customerId)
            ?: return Result.failure(IllegalArgumentException("Customer not found."))

        return db.withTransaction {
            val settings = settingsDao.getSettings() ?: WorkshopSettingsEntity()
            val invoiceNumber = "${settings.invoicePrefix}${settings.nextInvoiceSequence.toString().padStart(3, '0')}"

            val subtotal = lines.sumOf { it.unitPricePaise * it.quantity }
            val safeDiscount = discountPaise.coerceIn(0L, subtotal)
            val taxable = (subtotal - safeDiscount).coerceAtLeast(0L)
            val taxAmount = CurrencyFormatter.calculateTaxPaise(taxable, taxPercent)
            val grandTotal = taxable + taxAmount

            val paidAmount = when (paymentStatusSelection) {
                "PAID" -> grandTotal
                "PARTIAL" -> partialPaidPaise.coerceIn(0L, grandTotal)
                else -> 0L
            }
            val pendingAmount = (grandTotal - paidAmount).coerceAtLeast(0L)
            val resolvedStatus = when {
                pendingAmount == 0L && grandTotal > 0L -> "PAID"
                paidAmount > 0L -> "PARTIAL"
                else -> "PENDING"
            }

            // Check whether linked service already deducted stock to prevent duplicate deduction!
            val linkedService = serviceId?.let { serviceDao.getServiceById(it) }
            val stockAlreadyDeductedByService = linkedService?.isStockDeducted == true

            val now = System.currentTimeMillis()
            val invoiceId = invoiceDao.insertInvoice(
                InvoiceEntity(
                    invoiceNumber = invoiceNumber,
                    customerId = customer.id,
                    vehicleId = vehicle.id,
                    serviceId = serviceId,
                    customerNameSnapshot = customer.fullName,
                    customerPhoneSnapshot = customer.phone,
                    vehicleRegSnapshot = vehicle.registrationNumber,
                    vehicleModelSnapshot = "${vehicle.brand} ${vehicle.model}".trim(),
                    invoiceDate = invoiceDate,
                    subtotalPaise = subtotal,
                    discountPaise = safeDiscount,
                    taxPercent = taxPercent,
                    taxAmountPaise = taxAmount,
                    grandTotalPaise = grandTotal,
                    paidAmountPaise = paidAmount,
                    pendingAmountPaise = pendingAmount,
                    paymentStatus = resolvedStatus,
                    paymentMethod = paymentMethod,
                    notes = notes.trim(),
                    isStockDeducted = true,
                    createdByUserId = performedByUserId,
                    createdAt = now,
                    updatedAt = now
                )
            )

            invoiceDao.insertInvoiceItems(
                lines.map { line ->
                    InvoiceItemEntity(
                        invoiceId = invoiceId,
                        productId = line.productId,
                        itemType = line.itemType,
                        description = line.description,
                        quantity = line.quantity,
                        unitPricePaise = line.unitPricePaise,
                        purchaseCostPaise = line.purchaseCostPaise,
                        lineTotalPaise = line.unitPricePaise * line.quantity
                    )
                }
            )

            if (paidAmount > 0L) {
                invoiceDao.insertPayment(
                    PaymentEntity(
                        invoiceId = invoiceId,
                        customerId = customer.id,
                        amountPaise = paidAmount,
                        paymentMethod = paymentMethod,
                        paymentDate = invoiceDate,
                        referenceNote = if (resolvedStatus == "PAID") "Full payment on invoice" else "Initial partial payment",
                        recordedByUserId = performedByUserId
                    )
                )
            }

            // Increment sequence number atomically
            settingsDao.upsert(
                settings.copy(
                    nextInvoiceSequence = settings.nextInvoiceSequence + 1,
                    updatedAt = now
                )
            )

            // Deduct spare parts stock ONLY if not already deducted by linked service
            if (!stockAlreadyDeductedByService) {
                val partLines = lines
                    .filter { it.itemType == "PART" && it.productId != null }
                    .map {
                        ServicePartInput(
                            productId = it.productId,
                            itemType = "PART",
                            name = it.description,
                            quantity = it.quantity,
                            unitPricePaise = it.unitPricePaise,
                            purchaseCostPaise = it.purchaseCostPaise
                        )
                    }
                deductInventoryForParts(
                    parts = partLines,
                    txType = "INVOICE_DEDUCTION",
                    referenceId = invoiceId,
                    referenceLabel = invoiceNumber,
                    performedByUserId = performedByUserId
                )
                if (linkedService != null) {
                    serviceDao.updateService(
                        linkedService.copy(
                            isStockDeducted = true,
                            status = "COMPLETED",
                            updatedAt = now
                        )
                    )
                }
            }

            Result.success(invoiceId)
        }
    }

    /**
     * Records an additional partial or full settlement payment against an invoice.
     */
    suspend fun recordAdditionalPayment(
        invoiceId: Long,
        amountPaise: Long,
        paymentMethod: String,
        referenceNote: String,
        recordedByUserId: Long
    ): Result<Unit> {
        if (amountPaise <= 0L) {
            return Result.failure(IllegalArgumentException("Payment amount must be greater than zero."))
        }
        return db.withTransaction {
            val invoice = invoiceDao.getInvoiceById(invoiceId)
                ?: return@withTransaction Result.failure(IllegalStateException("Invoice not found."))
            val applied = amountPaise.coerceAtMost(invoice.pendingAmountPaise)
            if (applied <= 0L) {
                return@withTransaction Result.failure(IllegalStateException("Invoice is already fully paid."))
            }
            val now = System.currentTimeMillis()
            val newPaid = invoice.paidAmountPaise + applied
            val newPending = (invoice.grandTotalPaise - newPaid).coerceAtLeast(0L)
            val newStatus = if (newPending == 0L) "PAID" else "PARTIAL"

            invoiceDao.insertPayment(
                PaymentEntity(
                    invoiceId = invoiceId,
                    customerId = invoice.customerId,
                    amountPaise = applied,
                    paymentMethod = paymentMethod,
                    paymentDate = now,
                    referenceNote = referenceNote.ifBlank { "Payment collected" },
                    recordedByUserId = recordedByUserId
                )
            )
            invoiceDao.updateInvoice(
                invoice.copy(
                    paidAmountPaise = newPaid,
                    pendingAmountPaise = newPending,
                    paymentStatus = newStatus,
                    paymentMethod = paymentMethod,
                    updatedAt = now
                )
            )
            Result.success(Unit)
        }
    }

    // --- Inventory ---
    fun observeAllProducts(): Flow<List<ProductEntity>> = productDao.observeAllProducts()
    fun observeLowStockProducts(): Flow<List<ProductEntity>> = productDao.observeLowStockProducts()
    fun observeProductTransactions(productId: Long): Flow<List<InventoryTransactionEntity>> =
        inventoryTxDao.observeTransactionsForProduct(productId)
    fun observeRecentInventoryTransactions(limit: Int = 50): Flow<List<InventoryTransactionEntity>> =
        inventoryTxDao.observeRecentTransactions(limit)

    suspend fun saveProduct(product: ProductEntity, performedByUserId: Long): Long {
        return db.withTransaction {
            val now = System.currentTimeMillis()
            if (product.id == 0L) {
                val id = productDao.insert(product.copy(createdAt = now, updatedAt = now))
                if (product.currentStock > 0) {
                    inventoryTxDao.insert(
                        InventoryTransactionEntity(
                            productId = id,
                            productNameSnapshot = product.name,
                            transactionType = "STOCK_IN",
                            quantityDelta = product.currentStock,
                            stockAfter = product.currentStock,
                            referenceLabel = "Initial Stock Added",
                            performedByUserId = performedByUserId,
                            createdAt = now
                        )
                    )
                }
                id
            } else {
                val existing = productDao.getProductById(product.id)
                productDao.update(product.copy(updatedAt = now))
                if (existing != null && existing.currentStock != product.currentStock) {
                    val delta = product.currentStock - existing.currentStock
                    inventoryTxDao.insert(
                        InventoryTransactionEntity(
                            productId = product.id,
                            productNameSnapshot = product.name,
                            transactionType = "ADJUSTMENT",
                            quantityDelta = delta,
                            stockAfter = product.currentStock,
                            referenceLabel = "Stock edited manually",
                            performedByUserId = performedByUserId,
                            createdAt = now
                        )
                    )
                }
                product.id
            }
        }
    }

    suspend fun adjustProductStock(
        productId: Long,
        delta: Int,
        reason: String,
        performedByUserId: Long
    ) {
        if (delta == 0) return
        db.withTransaction {
            val product = productDao.getProductById(productId) ?: return@withTransaction
            val newStock = (product.currentStock + delta).coerceAtLeast(0)
            val actualDelta = newStock - product.currentStock
            if (actualDelta == 0) return@withTransaction

            val now = System.currentTimeMillis()
            productDao.update(product.copy(currentStock = newStock, updatedAt = now))
            inventoryTxDao.insert(
                InventoryTransactionEntity(
                    productId = productId,
                    productNameSnapshot = product.name,
                    transactionType = if (actualDelta > 0) "STOCK_IN" else "STOCK_OUT",
                    quantityDelta = actualDelta,
                    stockAfter = newStock,
                    referenceLabel = reason,
                    performedByUserId = performedByUserId,
                    createdAt = now
                )
            )
        }
    }

    suspend fun deleteProduct(product: ProductEntity) {
        productDao.delete(product)
    }

    private suspend fun deductInventoryForParts(
        parts: List<ServicePartInput>,
        txType: String,
        referenceId: Long,
        referenceLabel: String,
        performedByUserId: Long
    ) {
        val now = System.currentTimeMillis()
        for (part in parts) {
            val pid = part.productId ?: continue
            if (part.quantity <= 0) continue
            val product = productDao.getProductById(pid) ?: continue
            val newStock = (product.currentStock - part.quantity).coerceAtLeast(0)
            val actualDelta = newStock - product.currentStock
            productDao.update(product.copy(currentStock = newStock, updatedAt = now))
            inventoryTxDao.insert(
                InventoryTransactionEntity(
                    productId = pid,
                    productNameSnapshot = product.name,
                    transactionType = txType,
                    quantityDelta = actualDelta,
                    stockAfter = newStock,
                    referenceId = referenceId,
                    referenceLabel = referenceLabel,
                    performedByUserId = performedByUserId,
                    createdAt = now
                )
            )
        }
    }

    // --- Backup & Restore ---
    suspend fun exportBackupJson(): String {
        val settings = getSettings()
        val payload = GarageBackupPayload(
            workshopName = settings.businessName,
            users = userDao.getAllUsers(),
            workshopSettings = settings,
            customers = customerDao.getAllCustomers(),
            vehicles = vehicleDao.getAllVehicles(),
            products = productDao.getAllProducts(),
            services = serviceDao.getAllServices(),
            serviceItems = serviceDao.getAllServiceItems(),
            inventoryTransactions = inventoryTxDao.getAllTransactions(),
            invoices = invoiceDao.getAllInvoices(),
            invoiceItems = invoiceDao.getAllInvoiceItems(),
            payments = invoiceDao.getAllPayments()
        )
        return BackupSerializer.serialize(payload)
    }

    suspend fun restoreFromBackupJson(json: String): Result<String> {
        val parsedResult = BackupSerializer.deserializeAndVerify(json)
        val payload = parsedResult.getOrElse { return Result.failure(it) }

        return try {
            db.withTransaction {
                // Clear in reverse FK dependency order
                invoiceDao.clearAllPayments()
                invoiceDao.clearAllInvoiceItems()
                invoiceDao.clearAllInvoices()
                inventoryTxDao.clearAll()
                serviceDao.clearAllItems()
                serviceDao.clearAllServices()
                vehicleDao.clearAll()
                customerDao.clearAll()
                productDao.clearAll()
                settingsDao.clearAll()

                // Preserve existing authorized account; only restore business data & settings
                payload.workshopSettings?.let { settingsDao.upsert(it) }
                if (payload.customers.isNotEmpty()) customerDao.insertAll(payload.customers)
                if (payload.vehicles.isNotEmpty()) vehicleDao.insertAll(payload.vehicles)
                if (payload.products.isNotEmpty()) productDao.insertAll(payload.products)
                if (payload.services.isNotEmpty()) serviceDao.insertAllServices(payload.services)
                if (payload.serviceItems.isNotEmpty()) serviceDao.insertServiceItems(payload.serviceItems)
                if (payload.inventoryTransactions.isNotEmpty()) inventoryTxDao.insertAll(payload.inventoryTransactions)
                if (payload.invoices.isNotEmpty()) invoiceDao.insertAllInvoices(payload.invoices)
                if (payload.invoiceItems.isNotEmpty()) invoiceDao.insertInvoiceItems(payload.invoiceItems)
                if (payload.payments.isNotEmpty()) invoiceDao.insertAllPayments(payload.payments)
            }
            Result.success(
                "Restored ${payload.customers.size} customers, ${payload.vehicles.size} vehicles, ${payload.invoices.size} invoices, and ${payload.products.size} parts."
            )
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Restore failed: ${e.message}"))
        }
    }
}
