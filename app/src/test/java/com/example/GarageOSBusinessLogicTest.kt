package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.util.BackupSerializer
import com.example.core.util.CurrencyFormatter
import com.example.core.util.PdfInvoiceGenerator
import com.example.core.util.RegNumberNormalizer
import com.example.data.local.GarageOSDatabase
import com.example.data.local.entity.CustomerEntity
import com.example.data.local.entity.ProductEntity
import com.example.data.local.entity.VehicleEntity
import com.example.data.repository.GarageRepository
import com.example.data.repository.InvoiceLineInput
import com.example.data.repository.ServicePartInput
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GarageOSBusinessLogicTest {

    private lateinit var context: Context
    private lateinit var db: GarageOSDatabase
    private lateinit var repository: GarageRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, GarageOSDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = GarageRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app identity and INR formatting work accurately`() {
        assertEquals("GarageOS", context.getString(R.string.app_name))
        assertEquals("₹1,48,600", CurrencyFormatter.formatInr(14860000L))
        assertEquals("₹14,250", CurrencyFormatter.formatInr(1425000L))
        assertEquals("₹950.50", CurrencyFormatter.formatInr(95050L))
        assertEquals("PB 10 HD 4821", RegNumberNormalizer.normalize("pb10hd4821"))
        assertEquals(18000L, CurrencyFormatter.calculateTaxPaise(100000L, 18))
    }

    @Test
    fun `seed creates only single authorized Gmail user and zero fake operational records`() = runTest {
        repository.ensureSeeded()
        val users = repository.observeUsers().first()
        assertEquals(1, users.size)
        assertEquals("aryanbh84@gmail.com", users.first().email)

        assertNotNull(repository.verifyCredentials("aryanbh84@gmail.com", "aryanbh1029"))
        assertNull(repository.verifyCredentials("aryanbh84@gmail.com", "wrongpass"))
        assertNull(repository.verifyCredentials("other@gmail.com", "aryanbh1029"))

        // Confirm zero fake customers, vehicles, inventory, services, or invoices exist
        assertEquals(0, repository.observeCustomerCount().first())
        assertEquals(0, repository.observeVehicleCount().first())
        assertTrue(repository.observeAllProducts().first().isEmpty())
        assertTrue(repository.observeAllServices().first().isEmpty())
        assertTrue(repository.observeAllInvoices().first().isEmpty())
    }

    @Test
    fun `duplicate vehicle registration and safe customer deletion are enforced`() = runTest {
        repository.ensureSeeded()

        val custId = repository.saveCustomer(
            CustomerEntity(
                fullName = "Sukhdev Singh",
                localName = "ਸੁਖਦੇਵ ਸਿੰਘ",
                phone = "+91 98140 99887",
                address = "Gill Road, Ludhiana"
            )
        )
        assertNotNull(repository.findDuplicateCustomerByPhone("9814099887"))

        val firstVehicle = repository.saveVehicle(
            VehicleEntity(
                customerId = custId,
                registrationNumber = "pb10zz1234",
                registrationCompact = "",
                vehicleType = "MOTORCYCLE",
                brand = "Hero",
                model = "Splendor+"
            )
        )
        assertTrue(firstVehicle.isSuccess)

        // Duplicate reg number must fail
        val dupVehicle = repository.saveVehicle(
            VehicleEntity(
                customerId = custId,
                registrationNumber = "PB 10 ZZ 1234",
                registrationCompact = "",
                vehicleType = "MOTORCYCLE",
                brand = "Hero",
                model = "Splendor+"
            )
        )
        assertTrue(dupVehicle.isFailure)

        // Customer with linked vehicle must be protected from deletion
        val deleteResult = repository.deleteCustomerSafely(custId)
        assertTrue(deleteResult.isFailure)
    }

    @Test
    fun `service completion deducts stock once and billing does not double-deduct`() = runTest {
        repository.ensureSeeded()
        val productId = repository.saveProduct(
            ProductEntity(
                name = "Test Oil 1L",
                category = "Lubricants & Oils",
                purchasePricePaise = 30000L,
                sellingPricePaise = 45000L,
                currentStock = 10,
                lowStockThreshold = 3,
                unit = "bottles"
            ),
            performedByUserId = 1L
        )
        val custId = repository.saveCustomer(
            CustomerEntity(fullName = "Test Owner", phone = "+91 98140 11223")
        )
        val vehicleId = repository.saveVehicle(
            VehicleEntity(
                customerId = custId,
                registrationNumber = "PB 10 AB 1001",
                registrationCompact = "",
                vehicleType = "MOTORCYCLE",
                brand = "Honda",
                model = "Shine"
            )
        ).getOrThrow()
        val vehicle = repository.observeVehicleSummaries().first().first { it.id == vehicleId }

        // Create COMPLETED service using 2 bottles -> stock should become 8
        val svcRes = repository.saveServiceRecord(
            vehicleId = vehicle.id,
            serviceDate = System.currentTimeMillis(),
            title = "Oil Change",
            complaint = "Regular oil change",
            workPerformed = "Changed oil",
            labourChargesPaise = 30000L,
            status = "COMPLETED",
            notes = "",
            odometerAtService = 25000,
            parts = listOf(
                ServicePartInput(
                    productId = productId,
                    name = "Test Oil 1L",
                    quantity = 2,
                    unitPricePaise = 45000L,
                    purchaseCostPaise = 30000L
                )
            ),
            performedByUserId = 1L
        )
        assertTrue(svcRes.isSuccess)
        val serviceId = svcRes.getOrThrow()

        val afterServiceStock = db.productDao().getProductById(productId)!!.currentStock
        assertEquals(8, afterServiceStock)

        // Convert linked service into Invoice with discount ₹50, 10% tax, and Partial payment ₹500
        val invRes = repository.createInvoice(
            vehicleId = vehicle.id,
            serviceId = serviceId,
            invoiceDate = System.currentTimeMillis(),
            lines = listOf(
                InvoiceLineInput(productId, "PART", "Test Oil 1L", 2, 45000L, 30000L),
                InvoiceLineInput(null, "LABOUR", "Labour", 1, 30000L, 0L)
            ),
            discountPaise = 5000L,
            taxPercent = 10,
            paymentMethod = "UPI",
            paymentStatusSelection = "PARTIAL",
            partialPaidPaise = 50000L,
            notes = "Part payment test",
            performedByUserId = 1L
        )
        assertTrue(invRes.isSuccess)
        val invoiceId = invRes.getOrThrow()

        // Stock must STILL be 8 (no duplicate deduction!)
        val afterInvoiceStock = db.productDao().getProductById(productId)!!.currentStock
        assertEquals(8, afterInvoiceStock)

        // Verify invoice math: subtotal 1200 - discount 50 = 1150; 10% tax = 115; grand = 1265; paid 500; pending 765
        val invoice = db.invoiceDao().getInvoiceById(invoiceId)!!
        assertEquals(120000L, invoice.subtotalPaise)
        assertEquals(11500L, invoice.taxAmountPaise)
        assertEquals(126500L, invoice.grandTotalPaise)
        assertEquals(50000L, invoice.paidAmountPaise)
        assertEquals(76500L, invoice.pendingAmountPaise)
        assertEquals("PARTIAL", invoice.paymentStatus)

        // Settle remaining balance
        val payRes = repository.recordAdditionalPayment(invoiceId, 76500L, "CASH", "Final balance", 1L)
        assertTrue(payRes.isSuccess)
        val settled = db.invoiceDao().getInvoiceById(invoiceId)!!
        assertEquals("PAID", settled.paymentStatus)
        assertEquals(0L, settled.pendingAmountPaise)

        // Generate PDF Invoice file
        val items = db.invoiceDao().getItemsForInvoice(invoiceId)
        val pdfFile = PdfInvoiceGenerator.generateInvoicePdf(context, repository.getSettings(), settled, items)
        assertTrue(pdfFile.exists() && pdfFile.length() > 100L)
    }

    @Test
    fun `json backup checksum detects tampering and restores full relational database`() = runTest {
        repository.ensureSeeded()
        val initialCustomerCount = repository.observeCustomerCount().first()
        val backupJson = repository.exportBackupJson()

        // Tamper detection check
        val tampered = backupJson.replace("Ravi Auto Center", "Fake Center")
        assertTrue(BackupSerializer.deserializeAndVerify(tampered).isFailure)

        // Add an extra customer, then restore original backup
        repository.saveCustomer(CustomerEntity(fullName = "Temp Customer", phone = "9999900000"))
        assertEquals(initialCustomerCount + 1, repository.observeCustomerCount().first())

        val restoreResult = repository.restoreFromBackupJson(backupJson)
        assertTrue(restoreResult.isSuccess)
        assertEquals(initialCustomerCount, repository.observeCustomerCount().first())
    }
}
