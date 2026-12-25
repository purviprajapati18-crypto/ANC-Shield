package com.gp.ancshield.domain

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import androidx.core.content.FileProvider
import com.gp.ancshield.data.AncProofEntity
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.InitialRecordsData
import com.gp.ancshield.data.PregnantWomanRecord
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

data class ZipBackupSaveResult(
    val zipFile: File,
    val displayPath: String,
    val recordsCount: Int,
    val proofsCount: Int
)

data class ZipRestoreResult(
    val records: List<PregnantWomanRecord>,
    val proofs: List<AncProofEntity>,
    val restoredImageCount: Int
)

object AncProofStorageManager {

    private const val PROOFS_ROOT_DIR = "anc_proofs"
    private const val MAX_IMAGE_DIMENSION_PX = 1024
    private const val COMPRESSION_QUALITY = 65
    // Keep raw JPEG <= 490 KB so Base64 stays comfortably below Firestore's 700,000-char rule limit
    private const val MAX_CLOUD_RAW_BYTES = 490_000

    val QUICK_PROOF_TAGS = listOf(
        "Hb Lab Report",
        "USG Report",
        "BP Reading",
        "ANC Visit Proof",
        "MCP Card"
    )

    val SUPPORTED_PROOF_TAGS = listOf(
        "Hb Lab Report",
        "USG Report",
        "BP Reading",
        "ANC Visit Proof",
        "MCP Card",
        "ANC-1",
        "ANC-2",
        "ANC-3",
        "ANC-4",
        "Lab Report",
        "USG",
        "Signed Declaration",
        "Home Visit Photo",
        "Mamta Card"
    )

    fun getFormattedFileSize(filePath: String): String {
        return try {
            val file = File(filePath)
            if (!file.exists()) return ""
            val bytes = file.length()
            if (bytes < 1024L) "$bytes B"
            else if (bytes < 1024L * 1024L) "${(bytes / 1024.0).roundToInt()} KB"
            else String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
        } catch (_: Exception) {
            ""
        }
    }

    fun getProofCategoryGroup(visitTag: String): String {
        val lower = visitTag.lowercase(Locale.US)
        return when {
            lower.contains("lab") || lower.contains("usg") || lower.contains("hb") || lower.contains("sonography") || lower.contains("bp") -> "Lab / USG Report"
            lower.contains("declaration") || lower.contains("refusal") || lower.contains("consent") || lower.contains("સોગંદનામું") -> "Signed Declaration"
            lower.contains("mamta") || lower.contains("mcp") || lower.contains("મમતા") -> "Mamta Card"
            else -> "Visit Photo"
        }
    }

    fun getMotherProofDir(context: Context, ancId: String): File {
        val safeAncId = ancId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val dir = File(File(context.filesDir, PROOFS_ROOT_DIR), safeAncId)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun createTempCameraCaptureUri(context: Context): Pair<File, Uri> {
        val tempDir = File(context.cacheDir, "camera_staging").apply { mkdirs() }
        val tempFile = File(tempDir, "capture_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
        return tempFile to uri
    }

    /**
     * Reads a bitmap from an Android content Uri or File, downscales it cleanly to max 1024px width/height
     * with JPEG quality 65 (~80-150 KB), and writes it permanently into `context.filesDir/anc_proofs/{ancId}/`
     * so it is never wiped by Android cache cleaners.
     */
    fun saveImageUriToPermanentVault(
        context: Context,
        ancId: String,
        sourceUri: Uri
    ): Pair<File, Bitmap>? {
        val decoded = decodeDownscaledBitmapFromUri(context, sourceUri, MAX_IMAGE_DIMENSION_PX)
            ?: return null
        return saveBitmapToPermanentVault(context, ancId, decoded)
    }

    fun saveBitmapToPermanentVault(
        context: Context,
        ancId: String,
        sourceBitmap: Bitmap
    ): Pair<File, Bitmap> {
        val scaled = scaleBitmapMaxDimension(sourceBitmap, MAX_IMAGE_DIMENSION_PX)
        val motherDir = getMotherProofDir(context, ancId)
        val timestamp = System.currentTimeMillis()
        val shortId = UUID.randomUUID().toString().take(8)
        val destFile = File(motherDir, "proof_${timestamp}_$shortId.jpg")
        FileOutputStream(destFile).use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, COMPRESSION_QUALITY, out)
            out.flush()
        }
        return destFile to scaled
    }

    /**
     * Reads a proof image file and returns a Base64-encoded JPEG string guaranteed to stay
     * comfortably under Firestore's document size limit (~650 KB max Base64).
     */
    fun encodeFileToSafeBase64(filePath: String): String? {
        return try {
            val file = File(filePath)
            if (!file.exists() || !file.isFile) return null
            val originalBytes = file.readBytes()
            if (originalBytes.isNotEmpty() && originalBytes.size <= MAX_CLOUD_RAW_BYTES) {
                return Base64.encodeToString(originalBytes, Base64.NO_WRAP)
            }
            val bitmap = loadBitmapFromVaultPath(filePath, MAX_IMAGE_DIMENSION_PX) ?: return null
            val attempts = listOf(
                1024 to 58,
                840 to 52,
                720 to 46,
                600 to 40
            )
            for ((dim, quality) in attempts) {
                val scaled = scaleBitmapMaxDimension(bitmap, dim)
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                val bytes = out.toByteArray()
                if (bytes.isNotEmpty() && bytes.size <= MAX_CLOUD_RAW_BYTES) {
                    return Base64.encodeToString(bytes, Base64.NO_WRAP)
                }
            }
            null
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Decodes a synced Base64 JPEG proof photo from Firestore and writes it permanently into
     * `context.filesDir/anc_proofs/{ancId}/cloud_{proofId}.jpg` (deterministic path prevents duplicates).
     */
    fun saveBase64ProofToVault(
        context: Context,
        ancId: String,
        proofId: String,
        base64Data: String
    ): File? {
        return try {
            if (base64Data.isBlank()) return null
            val bytes = Base64.decode(base64Data, Base64.DEFAULT)
            if (bytes.isEmpty()) return null
            val motherDir = getMotherProofDir(context, ancId)
            val safeProofId = proofId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val destFile = File(motherDir, "cloud_$safeProofId.jpg")
            FileOutputStream(destFile).use { out ->
                out.write(bytes)
                out.flush()
            }
            destFile
        } catch (_: Exception) {
            null
        }
    }

    fun getDeterministicCloudProofFile(context: Context, ancId: String, proofId: String): File {
        val motherDir = getMotherProofDir(context, ancId)
        val safeProofId = proofId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return File(motherDir, "cloud_$safeProofId.jpg")
    }

    fun loadBitmapFromVaultPath(filePath: String, maxDimensionPx: Int = 1600): Bitmap? {
        return try {
            val file = File(filePath)
            if (!file.exists()) return null
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, boundsOpts)
            val sampleSize = calculateInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, maxDimensionPx)
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
        } catch (_: Exception) {
            null
        }
    }

    fun decodeDownscaledBitmapFromUri(
        context: Context,
        uri: Uri,
        maxDimensionPx: Int = MAX_IMAGE_DIMENSION_PX
    ): Bitmap? {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input, null, boundsOpts)
            }
            val sampleSize = calculateInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, maxDimensionPx)
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val raw = context.contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input, null, decodeOpts)
            } ?: return null
            scaleBitmapMaxDimension(raw, maxDimensionPx)
        } catch (_: Exception) {
            null
        }
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var inSampleSize = 1
        val largest = max(width, height)
        if (largest > maxDim) {
            val half = largest / 2
            while ((half / inSampleSize) >= maxDim) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    private fun scaleBitmapMaxDimension(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val largest = max(w, h)
        if (largest <= maxDim || largest <= 0) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val targetW = (w * ratio).roundToInt().coerceAtLeast(1)
        val targetH = (h * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    /**
     * Permanently deletes a proof image file ONLY when explicitly confirmed by the user.
     */
    fun deleteProofFileFromVault(proof: AncProofEntity): Boolean {
        return try {
            val file = File(proof.filePath)
            if (file.exists()) {
                file.delete()
            } else {
                true
            }
        } catch (_: Exception) {
            false
        }
    }

    fun shareProofImage(context: Context, proof: AncProofEntity, motherName: String) {
        try {
            val file = File(proof.filePath)
            if (!file.exists()) return
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val dateStr = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.US).format(Date(proof.capturedTimestamp))
            val shareText = buildString {
                appendLine("📋 *ANC Shield Evidence & Proof Vault*")
                appendLine("• સગર્ભા નામ: *$motherName* (ID: `${proof.ancId}`)")
                appendLine("• દસ્તાવેજ પ્રકાર: *${proof.visitTag}*")
                if (proof.caption.isNotBlank()) {
                    appendLine("• વિગત / લેબલ: ${proof.caption}")
                }
                if (proof.extractedAiSummary.isNotBlank()) {
                    appendLine("• AI રિપોર્ટ સારાંશ: ${proof.extractedAiSummary}")
                }
                appendLine("• નોંધણી સમય: $dateStr")
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "પ્રૂફ ફોટો શેર કરો (WhatsApp / Share)"))
        } catch (_: Exception) {
        }
    }

    fun exportAndShareSingleProofPdf(
        context: Context,
        proof: AncProofEntity,
        motherName: String
    ): SavedPdfResult? {
        return try {
            val bitmap = loadBitmapFromVaultPath(proof.filePath, 1400) ?: return null
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F766E")
            }
            canvas.drawRect(0f, 0f, 595f, 92f, headerPaint)

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 16f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#CCFBF1")
                textSize = 11f
            }
            canvas.drawText("ANC Shield • સત્તાવાર પ્રૂફ અને દસ્તાવેજ પ્રમાણપત્ર (Official Proof Record)", 24f, 36f, titlePaint)
            canvas.drawText("${AamProfileContext.displayLocationLine("Ayushman Arogya Mandir")} • Permanent ANC Document Vault", 24f, 58f, subPaint)
            val dateStr = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.US).format(Date(proof.capturedTimestamp))
            canvas.drawText("Captured: $dateStr | Proof ID: ${proof.proofId}", 24f, 78f, subPaint)

            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1C1917")
                textSize = 12.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#44403C")
                textSize = 11.5f
            }

            canvas.drawText("સગર્ભા માતા: $motherName (TeCHO ID: ${proof.ancId})", 24f, 122f, labelPaint)
            canvas.drawText("પ્રૂફ ટેગ (Category): ${proof.visitTag} (${getProofCategoryGroup(proof.visitTag)})", 24f, 144f, bodyPaint)
            canvas.drawText("લેબલ / નોંધ: ${proof.caption.ifBlank { proof.visitTag }}", 24f, 164f, bodyPaint)
            if (proof.extractedAiSummary.isNotBlank()) {
                canvas.drawText("AI સ્કેન નિષ્કર્ષ: ${proof.extractedAiSummary.take(110)}", 24f, 184f, bodyPaint)
            }

            // Draw image inside framed box
            val maxBoxW = 545f
            val maxBoxH = 560f
            val scale = minOf(maxBoxW / bitmap.width.toFloat(), maxBoxH / bitmap.height.toFloat())
            val drawW = bitmap.width * scale
            val drawH = bitmap.height * scale
            val left = 24f + (maxBoxW - drawW) / 2f
            val top = 205f
            val destRect = RectF(left, top, left + drawW, top + drawH)
            canvas.drawBitmap(bitmap, null, destRect, null)

            doc.finishPage(page)

            val fileName = "ANC_Proof_${proof.ancId}_${System.currentTimeMillis()}.pdf"
            val cacheFile = File(context.cacheDir, fileName)
            FileOutputStream(cacheFile).use { out ->
                doc.writeTo(out)
            }
            doc.close()

            SavedPdfResult(
                cacheFile = cacheFile,
                fileName = fileName,
                downloadsUri = null,
                savedLocationDisplay = "Downloads/$fileName",
                recordCount = 1
            )
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Packages all patient records (`records.csv`), all proof metadata (`anc_proofs_metadata.json`),
     * and all permanent image files under `context.filesDir/anc_proofs/{ancId}/` into a single `.zip`
     * archive saved to `Downloads/` so proof photos are preserved across app updates or device transfers.
     */
    fun exportFullVaultBackupZip(
        context: Context,
        calculatedRecords: List<CalculatedWomanData>,
        allProofs: List<AncProofEntity>
    ): ZipBackupSaveResult {
        val timestampStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val zipFileName = "ANC_Shield_Vault_Backup_$timestampStr.zip"
        val stagingZip = File(context.cacheDir, zipFileName)

        ZipOutputStream(BufferedOutputStream(FileOutputStream(stagingZip))).use { zos ->
            // 1. Write records.csv
            val csvText = InitialRecordsData.exportRecordsToCsv(calculatedRecords)
            zos.putNextEntry(ZipEntry("records.csv"))
            zos.write(csvText.toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            // 2. Write anc_proofs_metadata.json and binary proof photos under anc_proofs/{ancId}/{fileName}
            val jsonArray = JSONArray()
            for (proof in allProofs) {
                val imgFile = File(proof.filePath)
                val safeAncId = proof.ancId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
                val relativeZipPath = "anc_proofs/$safeAncId/${imgFile.name}"

                val obj = JSONObject().apply {
                    put("proofId", proof.proofId)
                    put("ancId", proof.ancId)
                    put("visitTag", proof.visitTag)
                    put("relativeZipPath", relativeZipPath)
                    put("fileName", imgFile.name)
                    put("caption", proof.caption)
                    put("capturedTimestamp", proof.capturedTimestamp)
                    put("extractedAiSummary", proof.extractedAiSummary)
                }
                jsonArray.put(obj)

                if (imgFile.exists() && imgFile.isFile) {
                    zos.putNextEntry(ZipEntry(relativeZipPath))
                    BufferedInputStream(FileInputStream(imgFile)).use { input ->
                        input.copyTo(zos)
                    }
                    zos.closeEntry()
                }
            }

            zos.putNextEntry(ZipEntry("anc_proofs_metadata.json"))
            zos.write(jsonArray.toString(2).toByteArray(Charsets.UTF_8))
            zos.closeEntry()
        }

        // Copy to public Downloads folder for permanent device transfer / backup access
        val displayLocation = saveZipToDownloads(context, stagingZip, zipFileName)
        return ZipBackupSaveResult(
            zipFile = stagingZip,
            displayPath = displayLocation,
            recordsCount = calculatedRecords.size,
            proofsCount = allProofs.size
        )
    }

    private fun saveZipToDownloads(context: Context, sourceZip: File, fileName: String): String {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/zip")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        FileInputStream(sourceZip).use { input ->
                            input.copyTo(out)
                        }
                    }
                    "Downloads/$fileName"
                } else {
                    sourceZip.absolutePath
                }
            } else {
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                downloadsDir.mkdirs()
                val dest = File(downloadsDir, fileName)
                sourceZip.copyTo(dest, overwrite = true)
                "Downloads/$fileName"
            }
        } catch (_: Exception) {
            sourceZip.absolutePath
        }
    }

    fun shareBackupZipFile(context: Context, zipFile: File) {
        try {
            if (!zipFile.exists()) return
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                zipFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/zip"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_TEXT,
                    "ANC Shield • ${AamProfileContext.displayShortCentreName("AAM")} • Full Database + Permanent Proof Vault Backup ZIP (${zipFile.name})"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "બેકઅપ ZIP શેર કરો (Share Vault ZIP)"))
        } catch (_: Exception) {
        }
    }

    /**
     * Restores both `records.csv` and `anc_proofs/` (photos + metadata) from a backup `.zip` Uri
     * back into permanent private storage (`context.filesDir/anc_proofs/{ancId}/`).
     */
    fun importFullVaultBackupZip(context: Context, zipUri: Uri): ZipRestoreResult {
        var csvText = ""
        var metadataJsonText = ""
        val extractedFilesByRelativePath = mutableMapOf<String, File>()
        var restoredImages = 0

        context.contentResolver.openInputStream(zipUri)?.use { rawIn ->
            ZipInputStream(BufferedInputStream(rawIn)).use { zis ->
                var entry: ZipEntry? = zis.nextEntry
                while (entry != null) {
                    val name = entry.name
                    if (!entry.isDirectory) {
                        when {
                            name.equals("records.csv", ignoreCase = true) -> {
                                csvText = zis.readBytes().toString(Charsets.UTF_8)
                            }
                            name.equals("anc_proofs_metadata.json", ignoreCase = true) -> {
                                metadataJsonText = zis.readBytes().toString(Charsets.UTF_8)
                            }
                            name.startsWith("anc_proofs/") && !name.contains("..") -> {
                                val targetFile = File(context.filesDir, name)
                                targetFile.parentFile?.mkdirs()
                                FileOutputStream(targetFile).use { fos ->
                                    zis.copyTo(fos)
                                }
                                extractedFilesByRelativePath[name] = targetFile
                                restoredImages++
                            }
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        }

        val parsedRecords = if (csvText.isNotBlank()) {
            InitialRecordsData.parseCsvOrTsvToRecords(csvText)
        } else {
            emptyList()
        }

        val parsedProofs = mutableListOf<AncProofEntity>()
        if (metadataJsonText.isNotBlank()) {
            try {
                val arr = JSONArray(metadataJsonText)
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val proofId = obj.optString("proofId").ifBlank { "proof_${System.currentTimeMillis()}_$i" }
                    val ancId = obj.optString("ancId")
                    val visitTag = obj.optString("visitTag", "Home Visit Photo")
                    val relPath = obj.optString("relativeZipPath")
                    val fileName = obj.optString("fileName")
                    val caption = obj.optString("caption")
                    val capturedTimestamp = obj.optLong("capturedTimestamp", System.currentTimeMillis())
                    val extractedAiSummary = obj.optString("extractedAiSummary", "")

                    val resolvedFile = extractedFilesByRelativePath[relPath]
                        ?: File(getMotherProofDir(context, ancId), fileName)

                    if (ancId.isNotBlank()) {
                        parsedProofs.add(
                            AncProofEntity(
                                proofId = proofId,
                                ancId = ancId,
                                visitTag = visitTag,
                                filePath = resolvedFile.absolutePath,
                                caption = caption,
                                capturedTimestamp = capturedTimestamp,
                                extractedAiSummary = extractedAiSummary
                            )
                        )
                    }
                }
            } catch (_: Exception) {
            }
        }

        return ZipRestoreResult(
            records = parsedRecords,
            proofs = parsedProofs,
            restoredImageCount = restoredImages
        )
    }
}
