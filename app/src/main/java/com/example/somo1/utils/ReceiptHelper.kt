package com.example.somo1.utils

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.somo1.models.Payment
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Draws a one-page PDF receipt and opens the share sheet so the student can save or send it
object ReceiptHelper {

    fun shareReceipt(context: Context, payment: Payment) {
        val pdf = PdfDocument()
        // 595 x 842 points = an A4 page
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        // Two "pens": one for the title, one for the body text
        val titlePaint = Paint().apply {
            textSize = 24f
            isFakeBoldText = true
            color = 0xFF3B2A2A.toInt()       // DarkBrown from your palette
        }
        val textPaint = Paint().apply {
            textSize = 14f
            color = 0xFF000000.toInt()
        }

        var y = 80f   // how far down the page we are drawing
        canvas.drawText("SOMO - Payment Receipt", 40f, y, titlePaint)
        y += 50f

        // Small helper that draws one "Label: value" line and moves down
        fun line(label: String, value: String) {
            canvas.drawText("$label: $value", 40f, y, textPaint)
            y += 28f
        }

        // If the M-Pesa receipt number is missing (e.g. a manual test), fall back to our own id
        line("Receipt no", payment.mpesaReceipt.ifEmpty { payment.id })
        line("Student", payment.studentName)
        line("Reg no", payment.regNo)
        line("Amount paid", "KES ${payment.amount}")
        line("Phone", payment.phone)
        line(
            "Date",
            SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                .format(Date(payment.createdAt))
        )
        line("Status", "Paid via M-Pesa")

        pdf.finishPage(page)

        // Save into the app's private cache folder
        val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val file = File(dir, "receipt_${payment.id}.pdf")
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()

        // FileProvider gives other apps (Drive, WhatsApp) safe, temporary access to the file
        val uri = FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Save or share receipt"))
    }
}