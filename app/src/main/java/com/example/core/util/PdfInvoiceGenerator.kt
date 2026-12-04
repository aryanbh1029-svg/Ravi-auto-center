package com.example.core.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.local.entity.InvoiceEntity
import com.example.data.local.entity.InvoiceItemEntity
import com.example.data.local.entity.WorkshopSettingsEntity
import java.io.File
import java.io.FileOutputStream

object PdfInvoiceGenerator {

    /**
     * Generates a clean, printable A4 PDF invoice for Ravi Auto Center using native Android PdfDocument.
     */
    fun generateInvoicePdf(
        context: Context,
        settings: WorkshopSettingsEntity,
        invoice: InvoiceEntity,
        items: List<InvoiceItemEntity>
    ): File {
        val dir = File(context.cacheDir, "invoices").apply { mkdirs() }
        val safeName = invoice.invoiceNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val file = File(dir, "$safeName.pdf")

        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val navy = Color.parseColor("#172B4D")
        val orange = Color.parseColor("#F28C28")
        val slate = Color.parseColor("#475569")
        val border = Color.parseColor("#CBD5E1")
        val softBg = Color.parseColor("#F8FAFC")
        val green = Color.parseColor("#16A36A")

        val headerBgPaint = Paint().apply { color = navy }
        val accentPaint = Paint().apply { color = orange }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subtitleWhitePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 10.5f
            isAntiAlias = true
        }
        val headingPaint = Paint().apply {
            color = navy
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 10.5f
            isAntiAlias = true
        }
        val mutedPaint = Paint().apply {
            color = slate
            textSize = 9.5f
            isAntiAlias = true
        }
        val rightBodyPaint = Paint(bodyPaint).apply { textAlign = Paint.Align.RIGHT }
        val rightBoldPaint = Paint(headingPaint).apply { textAlign = Paint.Align.RIGHT }
        val linePaint = Paint().apply {
            color = border
            strokeWidth = 1f
        }
        val rowBgPaint = Paint().apply { color = softBg }

        // Header banner
        canvas.drawRect(0f, 0f, 595f, 108f, headerBgPaint)
        canvas.drawRect(0f, 108f, 595f, 113f, accentPaint)

        canvas.drawText(settings.businessName, 36f, 44f, titlePaint)
        canvas.drawText("${settings.address}  |  ${settings.phone}", 36f, 65f, subtitleWhitePaint)
        if (settings.gstNumber.isNotBlank()) {
            canvas.drawText("GSTIN: ${settings.gstNumber}", 36f, 83f, subtitleWhitePaint)
        }

        val invTitleRight = Paint(titlePaint).apply {
            textAlign = Paint.Align.RIGHT
            textSize = 16f
        }
        val invSubRight = Paint(subtitleWhitePaint).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("TAX / SERVICE INVOICE", 559f, 44f, invTitleRight)
        canvas.drawText(invoice.invoiceNumber, 559f, 65f, invSubRight)
        canvas.drawText("Date: ${DateFormatter.formatShortDate(invoice.invoiceDate)}", 559f, 83f, invSubRight)

        // Customer & Vehicle info box
        var y = 140f
        canvas.drawRoundRect(36f, y, 559f, y + 76f, 8f, 8f, rowBgPaint)
        canvas.drawText("BILLED TO", 50f, y + 20f, mutedPaint)
        canvas.drawText(invoice.customerNameSnapshot, 50f, y + 38f, headingPaint)
        canvas.drawText(invoice.customerPhoneSnapshot, 50f, y + 56f, bodyPaint)

        canvas.drawText("VEHICLE", 320f, y + 20f, mutedPaint)
        canvas.drawText(invoice.vehicleRegSnapshot, 320f, y + 38f, headingPaint)
        canvas.drawText(invoice.vehicleModelSnapshot, 320f, y + 56f, bodyPaint)

        // Table Header
        y = 244f
        canvas.drawRect(36f, y, 559f, y + 26f, headerBgPaint)
        val tblHdr = Paint(subtitleWhitePaint).apply {
            color = Color.WHITE
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val tblHdrRight = Paint(tblHdr).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("DESCRIPTION", 48f, y + 17f, tblHdr)
        canvas.drawText("TYPE", 315f, y + 17f, tblHdr)
        canvas.drawText("QTY", 390f, y + 17f, tblHdrRight)
        canvas.drawText("RATE", 468f, y + 17f, tblHdrRight)
        canvas.drawText("AMOUNT", 548f, y + 17f, tblHdrRight)

        y += 26f
        items.forEachIndexed { idx, item ->
            if (idx % 2 == 1) {
                canvas.drawRect(36f, y, 559f, y + 28f, rowBgPaint)
            }
            val desc = if (item.description.length > 42) item.description.take(40) + "…" else item.description
            canvas.drawText(desc, 48f, y + 18f, bodyPaint)
            canvas.drawText(if (item.itemType == "PART") "Spare Part" else "Labour", 315f, y + 18f, mutedPaint)
            canvas.drawText(item.quantity.toString(), 390f, y + 18f, rightBodyPaint)
            canvas.drawText(CurrencyFormatter.formatInr(item.unitPricePaise, settings.currencySymbol), 468f, y + 18f, rightBodyPaint)
            canvas.drawText(CurrencyFormatter.formatInr(item.lineTotalPaise, settings.currencySymbol), 548f, y + 18f, rightBodyPaint)
            y += 28f
            canvas.drawLine(36f, y, 559f, y, linePaint)
        }

        // Totals Summary
        y += 20f
        canvas.drawText("Subtotal", 360f, y, mutedPaint)
        canvas.drawText(CurrencyFormatter.formatInr(invoice.subtotalPaise, settings.currencySymbol), 548f, y, rightBodyPaint)

        if (invoice.discountPaise > 0) {
            y += 18f
            canvas.drawText("Discount", 360f, y, mutedPaint)
            canvas.drawText("- ${CurrencyFormatter.formatInr(invoice.discountPaise, settings.currencySymbol)}", 548f, y, rightBodyPaint)
        }
        if (invoice.taxAmountPaise > 0) {
            y += 18f
            canvas.drawText("Tax (${invoice.taxPercent}%)", 360f, y, mutedPaint)
            canvas.drawText(CurrencyFormatter.formatInr(invoice.taxAmountPaise, settings.currencySymbol), 548f, y, rightBodyPaint)
        }

        y += 12f
        canvas.drawLine(350f, y, 559f, y, linePaint)
        y += 22f
        val grandLabelPaint = Paint(headingPaint).apply { textSize = 14f }
        val grandValuePaint = Paint(rightBoldPaint).apply { textSize = 15f }
        canvas.drawText("Grand Total", 360f, y, grandLabelPaint)
        canvas.drawText(CurrencyFormatter.formatInr(invoice.grandTotalPaise, settings.currencySymbol), 548f, y, grandValuePaint)

        y += 22f
        canvas.drawText("Paid (${invoice.paymentMethod})", 360f, y, mutedPaint)
        val paidPaint = Paint(rightBodyPaint).apply { color = green }
        canvas.drawText(CurrencyFormatter.formatInr(invoice.paidAmountPaise, settings.currencySymbol), 548f, y, paidPaint)

        if (invoice.pendingAmountPaise > 0) {
            y += 18f
            val duePaint = Paint(rightBoldPaint).apply { color = Color.parseColor("#E05252") }
            canvas.drawText("Balance Due", 360f, y, mutedPaint)
            canvas.drawText(CurrencyFormatter.formatInr(invoice.pendingAmountPaise, settings.currencySymbol), 548f, y, duePaint)
        }

        // Status badge on left
        val statusColor = when (invoice.paymentStatus) {
            "PAID" -> green
            "PARTIAL" -> orange
            else -> Color.parseColor("#E05252")
        }
        val statusPaint = Paint(headingPaint).apply { color = statusColor }
        canvas.drawText("PAYMENT STATUS: ${invoice.paymentStatus}", 36f, y - 20f, statusPaint)
        if (invoice.notes.isNotBlank()) {
            canvas.drawText("Notes: ${invoice.notes}", 36f, y, mutedPaint)
        }

        // Footer
        canvas.drawLine(36f, 775f, 559f, 775f, linePaint)
        canvas.drawText(settings.invoiceFooterNote, 36f, 796f, mutedPaint)
        canvas.drawText("Generated by GarageOS · ${settings.businessName}", 36f, 814f, mutedPaint)

        pdf.finishPage(page)
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        return file
    }

    fun getFileUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun createSharePdfIntent(context: Context, file: File, invoiceNumber: String): Intent {
        val uri = getFileUri(context, file)
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Invoice $invoiceNumber - Ravi Auto Center")
            putExtra(Intent.EXTRA_TEXT, "Please find attached service invoice $invoiceNumber from Ravi Auto Center.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun createShareTextReportIntent(context: Context, csvContent: String, fileName: String): Intent {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, fileName)
        file.writeText(csvContent, Charsets.UTF_8)
        val uri = getFileUri(context, file)
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "GarageOS Workshop Report - $fileName")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
