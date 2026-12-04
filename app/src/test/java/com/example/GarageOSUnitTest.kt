package com.example

import com.example.core.util.AuthConfig
import com.example.core.util.BackupSerializer
import com.example.core.util.CurrencyFormatter
import com.example.core.util.GarageBackupPayload
import com.example.core.util.PasswordHasher
import com.example.core.util.RegNumberNormalizer
import com.example.data.local.entity.CustomerEntity
import com.example.data.local.entity.ProductEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GarageOSUnitTest {

    @Test
    fun `INR Indian grouping and paise conversion are exact`() {
        assertEquals("₹0", CurrencyFormatter.formatInr(0L))
        assertEquals("₹950", CurrencyFormatter.formatInr(95000L))
        assertEquals("₹14,250", CurrencyFormatter.formatInr(1425000L))
        assertEquals("₹1,48,600", CurrencyFormatter.formatInr(14860000L))
        assertEquals("₹12,34,56,789.50", CurrencyFormatter.formatInr(12345678950L))
        assertEquals(42050L, CurrencyFormatter.rupeesToPaise("420.50"))
        assertEquals("420", CurrencyFormatter.paiseToRupeesInput(42000L))
        assertEquals("420.50", CurrencyFormatter.paiseToRupeesInput(42050L))
    }

    @Test
    fun `GST tax rounding uses BigDecimal HALF_UP precision`() {
        assertEquals(0L, CurrencyFormatter.calculateTaxPaise(100000L, 0))
        assertEquals(5000L, CurrencyFormatter.calculateTaxPaise(100000L, 5))
        assertEquals(18000L, CurrencyFormatter.calculateTaxPaise(100000L, 18))
        assertEquals(1799L, CurrencyFormatter.calculateTaxPaise(9995L, 18))
    }

    @Test
    fun `registration number normalization standardizes plates and compact keys`() {
        assertEquals("PB 10 HD 4821", RegNumberNormalizer.normalize("pb10hd4821"))
        assertEquals("PB 10 EF 9012", RegNumberNormalizer.normalize("  pb 10  ef 9012 "))
        assertEquals("PB10HD4821", RegNumberNormalizer.compactKey("PB 10 HD 4821"))
        assertEquals("PB10HD4821", RegNumberNormalizer.compactKey("pb-10-hd-4821"))
    }

    @Test
    fun `PBKDF2 password hashing and single-Gmail allowlist enforce authorized access`() {
        assertTrue(AuthConfig.isAuthorizedEmail("aryanbh84@gmail.com"))
        assertTrue(AuthConfig.isAuthorizedEmail("  ARYANBH84@GMAIL.COM  "))
        assertFalse(AuthConfig.isAuthorizedEmail("unauthorized@gmail.com"))
        assertFalse(AuthConfig.isAuthorizedEmail(""))

        assertTrue(
            PasswordHasher.verifyPassword(
                password = "aryanbh1029",
                expectedHash = AuthConfig.INITIAL_OWNER_PASSWORD_HASH,
                email = "aryanbh84@gmail.com"
            )
        )
        assertFalse(
            PasswordHasher.verifyPassword(
                password = "wrongpassword",
                expectedHash = AuthConfig.INITIAL_OWNER_PASSWORD_HASH,
                email = "aryanbh84@gmail.com"
            )
        )
        assertFalse(
            PasswordHasher.verifyPassword(
                password = "aryanbh1029",
                expectedHash = AuthConfig.INITIAL_OWNER_PASSWORD_HASH,
                email = "other@gmail.com"
            )
        )
    }

    @Test
    fun `JSON backup serialization verifies SHA-256 integrity and rejects tampering`() {
        val payload = GarageBackupPayload(
            workshopName = "Ravi Auto Center",
            customers = listOf(
                CustomerEntity(id = 1L, fullName = "Harpreet Singh", localName = "ਹਰਪ੍ਰੀਤ ਸਿੰਘ", phone = "+91 98140 22310")
            ),
            products = listOf(
                ProductEntity(
                    id = 1L,
                    name = "Motul 10W30 4T Oil (800ml)",
                    category = "Lubricants & Oils",
                    purchasePricePaise = 31000L,
                    sellingPricePaise = 42000L,
                    currentStock = 2,
                    lowStockThreshold = 5
                )
            )
        )
        val json = BackupSerializer.serialize(payload)
        val restored = BackupSerializer.deserializeAndVerify(json)
        assertTrue(restored.isSuccess)
        assertEquals("ਹਰਪ੍ਰੀਤ ਸਿੰਘ", restored.getOrThrow().customers.first().localName)
        assertEquals(42000L, restored.getOrThrow().products.first().sellingPricePaise)

        val tampered = json.replace("Ravi Auto Center", "Tampered Shop")
        assertTrue(BackupSerializer.deserializeAndVerify(tampered).isFailure)
    }
}
