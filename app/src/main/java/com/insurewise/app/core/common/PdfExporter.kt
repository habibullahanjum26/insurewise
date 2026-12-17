package com.insurewise.app.core.common

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.insurewise.app.domain.model.ClaimDraft
import com.insurewise.app.domain.model.DocumentRecord
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PdfExporter @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun exportClaimSummaryPdf(claim: ClaimDraft): Result<File> = runCatching {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeTitle = claim.title.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "claim_summary" }
        val outFile = File(exportDir, "${safeTitle}_${System.currentTimeMillis()}.pdf")

        val lines = buildList {
            add("INSUREWISE - CLAIM PREPARATION SUMMARY")
            add("Educational & Organizational Checklist Only - Not an Official Insurer Submission")
            add("------------------------------------------------------------")
            add("Title: ${claim.title.ifBlank { "Untitled Incident" }}")
            add("Incident Date & Time: ${claim.incidentDateText.ifBlank { "Not entered" }}")
            add("Location: ${claim.locationText.ifBlank { "Not entered" }}")
            add("Status: ${claim.status.label}")
            add("")
            add("SAFETY CHECKLIST:")
            add("  [${mark(claim.everyoneSafe)}] Checked all occupants & bystanders for safety")
            add("  [${mark(claim.emergencyServicesContacted)}] Contacted emergency services if needed")
            add("  [${mark(claim.movedToSafeArea)}] Moved to safe location / activated hazards")
            add("")
            add("VEHICLES & OTHER PARTIES:")
            add("  ${claim.vehiclesInvolved.ifBlank { "Not recorded" }}")
            add("")
            add("INCIDENT DESCRIPTION:")
            add("  ${claim.description.ifBlank { "Not recorded" }}")
            add("")
            add("DAMAGE SUMMARY:")
            add("  ${claim.damageSummary.ifBlank { "Not recorded" }}")
            add("")
            add("WITNESSES:")
            add("  ${claim.witnesses.ifBlank { "None recorded" }}")
            add("")
            add("OFFICIAL REFERENCES:")
            add("  Police / Incident Report Ref: ${claim.policeReportRef.ifBlank { "Not entered" }}")
            add("  Insurer Contact / Reference: ${claim.insurerContact.ifBlank { "Not entered" }}")
            add("  Attached Photos / Files: ${claim.attachmentUris.size}")
            add("")
            add("DOCUMENT CHECKLIST:")
            add("  [${mark(claim.hasPolicyCopy)}] Copy of policy / certificate")
            add("  [${mark(claim.hasPhotos)}] Scene & damage photos")
            add("  [${mark(claim.hasPoliceReport)}] Police / official report reference")
            add("  [${mark(claim.hasRepairEstimate)}] Independent repair estimate")
            add("")
            add("Generated locally on ${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())}")
            add("Disclaimer: Submit claims directly through your insurer's official channel.")
        }

        writeLinesToPdf(outFile, lines)
        outFile
    }

    fun exportDocumentsSummaryPdf(documents: List<DocumentRecord>): Result<File> = runCatching {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(exportDir, "insurewise_documents_${System.currentTimeMillis()}.pdf")
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        val lines = buildList {
            add("INSUREWISE - LOCAL DOCUMENT INVENTORY")
            add("Stored privately on device. Review before sharing.")
            add("------------------------------------------------------------")
            if (documents.isEmpty()) {
                add("No documents saved yet.")
            } else {
                documents.forEachIndexed { index, doc ->
                    add("${index + 1}. ${doc.title} (${doc.type.label})")
                    add("   Insurer: ${doc.insurerName.ifBlank { "Not specified" }}")
                    if (doc.policyNumber.isNotBlank()) {
                        add("   Policy Ref: ${doc.policyNumber}")
                    }
                    val issue = doc.issueDateMillis?.let { dateFormat.format(Date(it)) } ?: "N/A"
                    val expiry = doc.expiryDateMillis?.let { dateFormat.format(Date(it)) } ?: "N/A"
                    add("   Issue: $issue | Expiry: $expiry")
                    if (doc.notes.isNotBlank()) {
                        add("   Notes: ${doc.notes}")
                    }
                    add("")
                }
            }
            add("Generated locally on ${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())}")
        }

        writeLinesToPdf(outFile, lines)
        outFile
    }

    fun createShareIntent(file: File, chooserTitle: String): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(shareIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun mark(checked: Boolean): String = if (checked) "X" else " "

    private fun writeLinesToPdf(outFile: File, rawLines: List<String>) {
        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 40f
        val maxWidth = pageWidth - margin * 2
        val titlePaint = Paint().apply {
            color = Color.parseColor("#0D1B2A")
            textSize = 14f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#1E293B")
            textSize = 11f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            isAntiAlias = true
        }

        val wrappedLines = mutableListOf<Pair<String, Boolean>>()
        rawLines.forEachIndexed { idx, line ->
            val isHeader = idx == 0 || line.endsWith(":")
            if (line.isEmpty()) {
                wrappedLines.add("" to false)
            } else {
                val paint = if (isHeader) titlePaint else bodyPaint
                wrapText(line, paint, maxWidth).forEach { wrapped ->
                    wrappedLines.add(wrapped to isHeader)
                }
            }
        }

        var pageNumber = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas
        var y = margin + 16f

        wrappedLines.forEach { (line, isHeader) ->
            if (y > pageHeight - margin) {
                pdf.finishPage(page)
                pageNumber++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                y = margin + 16f
            }
            val paint = if (isHeader) titlePaint else bodyPaint
            canvas.drawText(line, margin, y, paint)
            y += if (isHeader) 20f else 16f
        }
        pdf.finishPage(page)

        FileOutputStream(outFile).use { stream ->
            pdf.writeTo(stream)
        }
        pdf.close()
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        if (paint.measureText(text) <= maxWidth) return listOf(text)
        val words = text.split(" ")
        val result = mutableListOf<String>()
        var current = StringBuilder()
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth) {
                current = StringBuilder(candidate)
            } else {
                if (current.isNotEmpty()) result.add(current.toString())
                current = StringBuilder(word)
            }
        }
        if (current.isNotEmpty()) result.add(current.toString())
        return result
    }
}
