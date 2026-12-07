package com.tarun.istay.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.tarun.istay.data.local.entity.Rental
import com.tarun.istay.domain.AmountInWords
import com.tarun.istay.domain.ReceiptEntry
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Draws rent receipts into a PDF using Android's built-in PdfDocument,
 * so no third-party PDF library is needed. Two receipts fit on each A4 page.
 *
 * The file goes into the app's cache folder; sharing works through a
 * FileProvider (see AndroidManifest.xml), so other apps get temporary
 * read access without the app needing any storage permission.
 */
@Singleton
class ReceiptPdfGenerator @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private companion object {
        const val PAGE_WIDTH = 595      // A4 in PostScript points (1/72 inch)
        const val PAGE_HEIGHT = 842
        const val MARGIN = 36f
        const val GAP = 24f
        const val PADDING = 20f
        const val RECEIPTS_PER_PAGE = 2
    }

    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 18f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 11f }
    private val boldPaint = Paint(textPaint).apply { typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
    private val smallGreyPaint = Paint(textPaint).apply { textSize = 8f; color = Color.GRAY }
    private val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 12f }
    private val linePaint = Paint().apply { style = Paint.Style.STROKE; strokeWidth = 1f; color = Color.DKGRAY }

    /** Blocking work, so call it from a background thread (Dispatchers.IO). */
    fun generate(rental: Rental, tenantName: String, entries: List<ReceiptEntry>, fyLabel: String): File {
        require(entries.isNotEmpty()) { "No payments to make receipts for" }

        val document = PdfDocument()
        try {
            entries.chunked(RECEIPTS_PER_PAGE).forEachIndexed { pageIndex, pageEntries ->
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageIndex + 1).create()
                val page = document.startPage(pageInfo)
                val blockHeight = (PAGE_HEIGHT - 2 * MARGIN - GAP) / RECEIPTS_PER_PAGE

                pageEntries.forEachIndexed { i, entry ->
                    val receiptNumber = pageIndex * RECEIPTS_PER_PAGE + i + 1
                    val top = MARGIN + i * (blockHeight + GAP)
                    drawReceipt(page.canvas, top, blockHeight, rental, tenantName, entry, fyLabel, receiptNumber)
                }
                document.finishPage(page)
            }

            val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
            val file = File(dir, "Rent_Receipts_${fyLabel.replace(' ', '_')}.pdf")
            file.outputStream().use { document.writeTo(it) }
            return file
        } finally {
            document.close()
        }
    }

    private fun drawReceipt(
        canvas: Canvas,
        top: Float,
        height: Float,
        rental: Rental,
        tenantName: String,
        entry: ReceiptEntry,
        fyLabel: String,
        number: Int
    ) {
        val left = MARGIN
        val right = PAGE_WIDTH - MARGIN
        val bottom = top + height
        val contentLeft = left + PADDING
        val contentRight = right - PADDING

        canvas.drawRect(left, top, right, bottom, linePaint)

        var y = top + 36f
        canvas.drawText("RENT RECEIPT", (left + right) / 2, y, titlePaint)

        y += 28f
        canvas.drawText("Receipt no: $fyLabel/%02d".format(number), contentLeft, y, textPaint)
        val dateText = "Date: ${formatDate(entry.paidOn)}"
        canvas.drawText(dateText, contentRight - textPaint.measureText(dateText), y, textPaint)

        // The main sentence, wrapped across lines with StaticLayout.
        val period = "${formatDate(entry.month.atDay(1))} to ${formatDate(entry.month.atEndOfMonth())}"
        val body = "Received with thanks from $tenantName a sum of ${formatRupees(entry.amount)} " +
            "(${AmountInWords.rupees(entry.amount)}) towards rent of the property at " +
            "${rental.address} for the period $period."
        val width = (contentRight - contentLeft).toInt()
        val layout = StaticLayout.Builder.obtain(body, 0, body.length, bodyPaint, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(4f, 1f)
            .build()
        y += 22f
        canvas.save()
        canvas.translate(contentLeft, y)
        layout.draw(canvas)
        canvas.restore()
        y += layout.height + 22f

        val modeText = entry.modes.joinToString(", ") { it.label }
        val refText = if (entry.references.isNotEmpty()) "  ·  Ref: ${entry.references.joinToString(", ")}" else ""
        canvas.drawText("Payment mode: $modeText$refText", contentLeft, y, textPaint)

        y += 20f
        canvas.drawText("Tenant: ", contentLeft, y, boldPaint)
        canvas.drawText(tenantName, contentLeft + boldPaint.measureText("Tenant: "), y, textPaint)
        y += 18f
        canvas.drawText("Landlord: ", contentLeft, y, boldPaint)
        canvas.drawText(rental.landlordName, contentLeft + boldPaint.measureText("Landlord: "), y, textPaint)
        y += 18f
        canvas.drawText("Landlord PAN: ", contentLeft, y, boldPaint)
        canvas.drawText(
            rental.landlordPan ?: "Not provided",
            contentLeft + boldPaint.measureText("Landlord PAN: "),
            y,
            textPaint
        )

        // Revenue stamp box, only when the law requires it.
        if (entry.needsRevenueStamp) {
            canvas.drawRect(contentLeft, bottom - 100f, contentLeft + 80f, bottom - 30f, linePaint)
            canvas.drawText("Revenue", contentLeft + 18f, bottom - 70f, smallGreyPaint)
            canvas.drawText("stamp", contentLeft + 22f, bottom - 58f, smallGreyPaint)
        }

        // Signature line
        val sigLeft = contentRight - 180f
        canvas.drawLine(sigLeft, bottom - 50f, contentRight, bottom - 50f, linePaint)
        canvas.drawText("Signature of landlord", sigLeft + 40f, bottom - 36f, textPaint)

        canvas.drawText("Generated with iStay", contentLeft, bottom - 10f, smallGreyPaint)
    }
}
