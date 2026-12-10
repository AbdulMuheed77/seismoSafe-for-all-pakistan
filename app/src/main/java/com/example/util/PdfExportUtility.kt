package com.example.util

import android.content.ContentValues
import android.content.Context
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
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.ui.SeismoViewModel
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExportUtility {

    fun exportSurveyToPdf(context: Context, viewModel: SeismoViewModel): Uri? {
        val result = viewModel.calculationResult
        if (result == null) {
            Toast.makeText(context, "No calculated results to export!", Toast.LENGTH_SHORT).show()
            return null
        }

        val pdfDocument = PdfDocument()

        // Page size: A4 (595 x 842 points)
        val pageWidth = 595
        val pageHeight = 842
        var pageNumber = 1

        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        // Base paint helper
        val paint = Paint().apply {
            isAntiAlias = true
            isFilterBitmap = true
            isDither = true
        }

        fun drawPageFrame(c: Canvas) {
            // Outer Frame
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1.2f
            paint.color = Color.parseColor("#94A3B8")
            c.drawRect(20f, 20f, pageWidth - 20f, pageHeight - 20f, paint)

            // Header Banner
            paint.style = Paint.Style.FILL
            paint.color = Color.parseColor("#0F172A") // Deep slate navy
            c.drawRect(28f, 28f, pageWidth - 28f, 84f, paint)

            // Title
            paint.color = Color.WHITE
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = 13f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            c.drawText("SEISMOSAFE PAKISTAN: RVS EVALUATION REPORT", pageWidth / 2f, 52f, paint)

            // Subtitle
            paint.textSize = 8.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            c.drawText("BCP-2021 Seismic Assessment & Modified FEMA P-154 Screening System", pageWidth / 2f, 68f, paint)

            // Orange Accent Line
            paint.color = Color.parseColor("#F97316")
            paint.strokeWidth = 2.5f
            c.drawLine(28f, 84f, pageWidth - 28f, 84f, paint)
        }

        // Draw initial page frame
        drawPageFrame(canvas)

        var currentY = 104f

        // Document Heading with clean English & Urdu separation
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#0F172A")
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("SEISMIC RISK ASSESSMENT SUMMARY REPORT", pageWidth / 2f, currentY, paint)

        currentY += 13f
        paint.color = Color.parseColor("#475569")
        paint.textSize = 8.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("ڈھانچے کی زلزلاتی حفاظت اور اسکریننگ رپورٹ", pageWidth / 2f, currentY, paint)

        currentY += 15f

        // Metadata Info Bar
        val infoBarHeight = 36f
        val infoBarRect = RectF(28f, currentY, pageWidth - 28f, currentY + infoBarHeight)
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#F1F5F9")
        canvas.drawRoundRect(infoBarRect, 6f, 6f, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        paint.color = Color.parseColor("#CBD5E1")
        canvas.drawRoundRect(infoBarRect, 6f, 6f, paint)

        // Metadata text entries (High-contrast, clean 4-column distribution)
        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.LEFT
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 7.5f
        paint.color = Color.parseColor("#1E293B")

        val formattedDate = SimpleDateFormat("dd-MMM-yyyy", Locale.US).format(Date())

        // Row 1
        val r1Y = currentY + 14f
        canvas.drawText("Survey ID: ${viewModel.formBuildingNo.ifBlank { "N/A" }}", 36f, r1Y, paint)
        val bldgDisplay = if (viewModel.formBuildingName.length > 20) viewModel.formBuildingName.take(18) + "..." else viewModel.formBuildingName.ifBlank { "Unnamed" }
        canvas.drawText("Building: $bldgDisplay", 160f, r1Y, paint)
        val locDisplay = if (viewModel.formLocality.length > 22) viewModel.formLocality.take(20) + "..." else viewModel.formLocality.ifBlank { "N/A" }
        canvas.drawText("Locality: $locDisplay", 310f, r1Y, paint)
        val gpsDisplay = if (viewModel.formLatitude == 0.0) "N/A" else String.format(Locale.US, "%.4f, %.4f", viewModel.formLatitude, viewModel.formLongitude)
        canvas.drawText("GPS: $gpsDisplay", 450f, r1Y, paint)

        // Row 2
        val r2Y = currentY + 27f
        canvas.drawText("Date: $formattedDate", 36f, r2Y, paint)
        val distDisplay = "${viewModel.detectedDistrict}, ${viewModel.detectedProvince}"
        canvas.drawText("District: ${if (distDisplay.length > 24) distDisplay.take(22) + "..." else distDisplay}", 160f, r2Y, paint)
        canvas.drawText("Grid S1: ${String.format(Locale.US, "%.4fg", viewModel.formS1)}", 310f, r2Y, paint)
        canvas.drawText("Grid Ss: ${String.format(Locale.US, "%.4fg", viewModel.formSs)}", 450f, r2Y, paint)

        currentY += infoBarHeight + 12f

        // Three-Column Side-By-Side Overview Panels
        val panelHeight = 165f
        val panelTopY = currentY
        val panelBottomY = currentY + panelHeight

        val panel1Left = 28f
        val panel1Right = 205f
        val panel2Left = 215f
        val panel2Right = 380f
        val panel3Left = 390f
        val panel3Right = pageWidth - 28f

        // Panel Title Paints
        val pTitlePaint = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#0F172A")
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        val pTitleUrPaint = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#475569")
            textSize = 7.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.RIGHT
        }

        // ================= PANEL 1: BUILDING ATTRIBUTES =================
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#F8FAFC")
        val panel1Rect = RectF(panel1Left, panelTopY, panel1Right, panelBottomY)
        canvas.drawRoundRect(panel1Rect, 6f, 6f, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        paint.color = Color.parseColor("#CBD5E1")
        canvas.drawRoundRect(panel1Rect, 6f, 6f, paint)

        // Panel 1 Heading (English Left, Urdu Right - separated)
        canvas.drawText("BUILDING DETAILS", panel1Left + 8f, panelTopY + 14f, pTitlePaint)
        canvas.drawText("عمارت کے کوائف", panel1Right - 8f, panelTopY + 14f, pTitleUrPaint)
        canvas.drawLine(panel1Left + 8f, panelTopY + 20f, panel1Right - 8f, panelTopY + 20f, Paint().apply { color = Color.parseColor("#E2E8F0"); strokeWidth = 1f })

        // Key attributes with clean row spacing
        val attrLabelPaint = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#475569")
            textSize = 6.8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val attrValPaint = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#0F172A")
            textSize = 7.2f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        var p1RowY = panelTopY + 32f
        val drawAttributeRow = { label: String, value: String ->
            canvas.drawText(label, panel1Left + 8f, p1RowY, attrLabelPaint)
            val cleanVal = if (value.length > 24) value.take(22) + "..." else value
            canvas.drawText(cleanVal, panel1Left + 8f, p1RowY + 9f, attrValPaint)
            p1RowY += 18.5f
        }

        val structDisplay = if (viewModel.formStructuralSystem == "C3") "Concrete Frame with Infill" else viewModel.formStructuralSystem
        drawAttributeRow("Structural Framing:", structDisplay)
        drawAttributeRow("Governing Code:", "BCP-2021 (PSHA Grid)")
        drawAttributeRow("PSHA Grid Accel:", "Ss:${String.format(Locale.US, "%.4f", viewModel.formSs)}g • S1:${String.format(Locale.US, "%.4f", viewModel.formS1)}g")
        drawAttributeRow("Year & Stories:", "${viewModel.formYearBuilt} • ${viewModel.formNumberOfStories} Stories")
        drawAttributeRow("Soil & Occupancy:", "Soil ${viewModel.formSoilType} • ${viewModel.formOccupancy}")
        drawAttributeRow("Foundation Type:", viewModel.formFoundationType)

        // ================= PANEL 2: RISK PROFILE =================
        val (riskColorHex, riskBgHex) = when (result.riskLevel) {
            "Critical" -> Pair("#EF4444", "#FEF2F2")
            "High" -> Pair("#F97316", "#FFF7ED")
            else -> Pair("#16A34A", "#F0FDF4")
        }

        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor(riskBgHex)
        val panel2Rect = RectF(panel2Left, panelTopY, panel2Right, panelBottomY)
        canvas.drawRoundRect(panel2Rect, 6f, 6f, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        paint.color = Color.parseColor(riskColorHex)
        canvas.drawRoundRect(panel2Rect, 6f, 6f, paint)

        // Panel 2 Heading (English Left, Urdu Right)
        canvas.drawText("RISK PROFILE", panel2Left + 8f, panelTopY + 14f, pTitlePaint)
        canvas.drawText("زلزلاتی خطرہ", panel2Right - 8f, panelTopY + 14f, pTitleUrPaint)
        canvas.drawLine(panel2Left + 8f, panelTopY + 20f, panel2Right - 8f, panelTopY + 20f, Paint().apply { color = Color.parseColor(riskColorHex).apply { }; strokeWidth = 1f })

        // Big Score Circle
        val p2CenterX = (panel2Left + panel2Right) / 2f
        val circleCenterY = panelTopY + 62f
        val circleRadius = 24f

        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        canvas.drawCircle(p2CenterX, circleCenterY, circleRadius, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = Color.parseColor(riskColorHex)
        canvas.drawCircle(p2CenterX, circleCenterY, circleRadius, paint)

        // Text inside score circle
        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 6.2f
        paint.color = Color.parseColor("#64748B")
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("RVS SCORE", p2CenterX, circleCenterY - 6f, paint)

        paint.textSize = 13f
        paint.color = Color.parseColor(riskColorHex)
        canvas.drawText(String.format(Locale.US, "%.2f", result.finalScore), p2CenterX, circleCenterY + 6f, paint)

        // Risk Level under circle
        paint.textSize = 9.5f
        canvas.drawText("${result.riskLevel.uppercase()} RISK", p2CenterX, circleCenterY + 38f, paint)

        paint.textSize = 8.5f
        paint.color = Color.parseColor("#334155")
        val urRiskLevel = when (result.riskLevel) {
            "Critical" -> "شدید خطرہ"
            "High" -> "اعلی خطرہ"
            else -> "کم / میڈیم خطرہ"
        }
        canvas.drawText(urRiskLevel, p2CenterX, circleCenterY + 49f, paint)

        // Risk details at bottom of Panel 2
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = 6.8f
        paint.color = Color.parseColor("#475569")
        canvas.drawText("Damage Indicator: Grade ${result.damageGrade}", panel2Left + 8f, panelBottomY - 18f, paint)
        paint.color = Color.parseColor(riskColorHex)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Retrofit: ${result.retrofitPriority.uppercase()} PRIORITY", panel2Left + 8f, panelBottomY - 7f, paint)

        // ================= PANEL 3: VISUAL EVIDENCE =================
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#F8FAFC")
        val panel3Rect = RectF(panel3Left, panelTopY, panel3Right, panelBottomY)
        canvas.drawRoundRect(panel3Rect, 6f, 6f, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        paint.color = Color.parseColor("#CBD5E1")
        canvas.drawRoundRect(panel3Rect, 6f, 6f, paint)

        // Panel 3 Heading (English Left, Urdu Right)
        canvas.drawText("VISUAL EVIDENCE", panel3Left + 8f, panelTopY + 14f, pTitlePaint)
        canvas.drawText("عمارتی تصاویر", panel3Right - 8f, panelTopY + 14f, pTitleUrPaint)
        canvas.drawLine(panel3Left + 8f, panelTopY + 20f, panel3Right - 8f, panelTopY + 20f, Paint().apply { color = Color.parseColor("#E2E8F0"); strokeWidth = 1f })

        // Photo Thumbnail / Placeholder
        val p3CenterX = (panel3Left + panel3Right) / 2f
        if (viewModel.formPhotosMap.isEmpty()) {
            val emptyPaint = Paint().apply {
                isAntiAlias = true
                color = Color.parseColor("#64748B")
                textSize = 7.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("No photographic evidence attached", p3CenterX, panelTopY + 75f, emptyPaint)
            canvas.drawText("کوئی تصویر منسلک نہیں ہے", p3CenterX, panelTopY + 88f, emptyPaint)
        } else {
            val firstEntry = viewModel.formPhotosMap.entries.first()
            val imgRect = RectF(panel3Left + 10f, panelTopY + 36f, panel3Right - 10f, panelBottomY - 24f)

            var isDrawn = false
            try {
                val path = firstEntry.value
                val cleanPath = if (path.startsWith("file://")) path.substring(7) else path
                val bitmap = BitmapFactory.decodeFile(cleanPath)
                if (bitmap != null) {
                    val scaled = Bitmap.createScaledBitmap(bitmap, imgRect.width().toInt(), imgRect.height().toInt(), true)
                    canvas.drawBitmap(scaled, imgRect.left, imgRect.top, null)
                    isDrawn = true
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            if (!isDrawn) {
                paint.style = Paint.Style.STROKE
                paint.color = Color.parseColor("#CBD5E1")
                canvas.drawRoundRect(imgRect, 4f, 4f, paint)

                paint.style = Paint.Style.FILL
                paint.color = Color.parseColor("#64748B")
                paint.textSize = 7.2f
                paint.textAlign = Paint.Align.CENTER
                canvas.drawText("Photo Linked Offline", p3CenterX, panelTopY + 75f, paint)
                canvas.drawText(firstEntry.key, p3CenterX, panelTopY + 86f, paint)
            }

            paint.style = Paint.Style.FILL
            paint.color = Color.parseColor("#475569")
            paint.textSize = 7f
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("Total Photos: ${viewModel.formPhotosMap.size} attached", p3CenterX, panelBottomY - 8f, paint)
        }

        currentY += panelHeight + 16f

        // ================= SECTION 2: SCORING LEDGER =================
        val secHeadPaint = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#0F172A")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        val secUrPaint = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#475569")
            textSize = 8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.RIGHT
        }

        // Section 2 Heading: English Left, Urdu Right (completely separated, zero overlap!)
        canvas.drawText("2. SCORING LEDGER (FEMA P-154 3rd Ed. & BCP-2021)", 28f, currentY, secHeadPaint)
        canvas.drawText("اسکورنگ کی تفصیلی تفصیلات", pageWidth - 28f, currentY, secUrPaint)

        currentY += 4f
        canvas.drawLine(28f, currentY, pageWidth - 28f, currentY, Paint().apply { color = Color.parseColor("#0F172A"); strokeWidth = 1.2f })
        currentY += 12f

        // Table Header
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#1E293B")
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("Scoring Factor / پیرامیٹر", 34f, currentY, paint)

        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Score / Modifier (قدر)", pageWidth - 34f, currentY, paint)

        currentY += 4f
        canvas.drawLine(28f, currentY, pageWidth - 28f, currentY, Paint().apply { color = Color.parseColor("#64748B"); strokeWidth = 0.8f })
        currentY += 11f

        // Table Rows with alternating background
        val rowHeight = 13.5f
        var isAltRow = false

        fun drawLedgerRow(label: String, valStr: String, valColorHex: String, bold: Boolean = false) {
            if (isAltRow) {
                val rowRect = RectF(28f, currentY - 9f, pageWidth - 28f, currentY + 4f)
                canvas.drawRect(rowRect, Paint().apply { color = Color.parseColor("#F8FAFC") })
            }
            isAltRow = !isAltRow

            val lPaint = Paint().apply {
                isAntiAlias = true
                color = Color.parseColor("#0F172A")
                textSize = 7.6f
                typeface = if (bold) Typeface.create(Typeface.DEFAULT, Typeface.BOLD) else Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textAlign = Paint.Align.LEFT
            }
            val vPaint = Paint().apply {
                isAntiAlias = true
                color = Color.parseColor(valColorHex)
                textSize = 7.6f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }

            canvas.drawText(label, 34f, currentY, lPaint)
            canvas.drawText(valStr, pageWidth - 34f, currentY, vPaint)
            currentY += rowHeight
        }

        // Basic Score
        drawLedgerRow("Basic Score (${viewModel.formStructuralSystem})", "+${result.basicScore}", "#16A34A", true)

        // Modifiers
        result.modifiers.forEach { mod ->
            val sign = if (mod.value > 0) "+" else ""
            val colorHex = when {
                mod.value < 0 -> "#DC2626"
                mod.value > 0 -> "#16A34A"
                else -> "#475569"
            }
            drawLedgerRow(mod.name, "$sign${mod.value}", colorHex)
        }

        // FEMA Minimum Rule
        if (result.femaMinimumApplied != null) {
            drawLedgerRow("FEMA Minimum Score Applied (SMIN)", String.format(Locale.US, "%.2f", result.femaMinimumApplied), "#DC2626", true)
        }

        // Manual Score Override
        val manualScore = viewModel.formManualScore.toDoubleOrNull()
        if (manualScore != null) {
            drawLedgerRow("Assessor Manual Score Override", String.format(Locale.US, "%.2f", manualScore), "#2563EB", true)
        }

        // Preliminary Score Row
        currentY += 2f
        canvas.drawLine(28f, currentY - 5f, pageWidth - 28f, currentY - 5f, Paint().apply { color = Color.parseColor("#CBD5E1"); strokeWidth = 1f })

        paint.textAlign = Paint.Align.LEFT
        paint.color = Color.parseColor("#0F172A")
        paint.textSize = 7.8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Preliminary Score (ابتدائی سکور)", 34f, currentY + 3f, paint)

        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(String.format(Locale.US, "%.2f", result.preliminaryScore), pageWidth - 34f, currentY + 3f, paint)
        currentY += rowHeight + 2f

        // Calculation Formula Box
        val formulaBoxHeight = 26f
        val formulaRect = RectF(28f, currentY, pageWidth - 28f, currentY + formulaBoxHeight)
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#EFF6FF")
        canvas.drawRoundRect(formulaRect, 4f, 4f, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        paint.color = Color.parseColor("#BFDBFE")
        canvas.drawRoundRect(formulaRect, 4f, 4f, paint)

        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.LEFT
        paint.color = Color.parseColor("#1E3A8A")
        paint.textSize = 7.5f
        paint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        val modifiersSum = result.preliminaryScore - result.basicScore
        val equation = "S = ${result.basicScore} (Basic) ${String.format(Locale.US, "%+.1f", modifiersSum)} (Modifiers)${if (result.femaMinimumApplied != null) " [FEMA SMIN]" else ""} = ${String.format(Locale.US, "%.2f", result.finalScore)}"
        canvas.drawText(equation, 36f, currentY + 11f, paint)

        paint.color = Color.parseColor("#64748B")
        paint.textSize = 6.8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        canvas.drawText("Source: ${com.example.data.RvsScoringConfig.SOURCE_REFERENCE}", 36f, currentY + 21f, paint)

        currentY += formulaBoxHeight + 14f

        // ================= SECTION 3: MITIGATION & RECOMMENDATIONS =================
        // Section 3 Heading: English Left, Urdu Right (completely separated!)
        canvas.drawText("3. MITIGATION PLAN RECOMMENDATIONS", 28f, currentY, secHeadPaint)
        canvas.drawText("تدارکاتی تجاویز اور بحالی کا منصوبہ", pageWidth - 28f, currentY, secUrPaint)

        currentY += 4f
        canvas.drawLine(28f, currentY, pageWidth - 28f, currentY, Paint().apply { color = Color.parseColor("#0F172A"); strokeWidth = 1.2f })
        currentY += 12f

        // Retrofit Priority Banner Line
        paint.textAlign = Paint.Align.LEFT
        paint.color = Color.parseColor("#1E293B")
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Required Seismic Retrofit Priority: ", 34f, currentY, paint)

        val retrofitUrStr = when (result.retrofitPriority) {
            "Critical" -> "شدید خطرہ - فوری علاج"
            "High" -> "اعلی خطرہ - جلد مرمت"
            else -> "معمولی خطرہ - باقاعدہ معائنہ"
        }
        val prioPaint = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor(riskColorHex)
            textSize = 8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("${result.retrofitPriority.uppercase()} PRIORITY", 185f, currentY, prioPaint)

        // Urdu priority label on right
        paint.textAlign = Paint.Align.RIGHT
        paint.color = Color.parseColor("#475569")
        paint.textSize = 7.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("بحالی کی ترجیح: $retrofitUrStr", pageWidth - 34f, currentY, paint)

        currentY += 14f

        // Recommendation Label (English Left, Urdu Right)
        paint.textAlign = Paint.Align.LEFT
        paint.color = Color.parseColor("#1E293B")
        paint.textSize = 7.8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Recommendation & Action Plan:", 34f, currentY, paint)

        paint.textAlign = Paint.Align.RIGHT
        paint.color = Color.parseColor("#64748B")
        paint.textSize = 7.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("تدارکاتی تجویز", pageWidth - 34f, currentY, paint)

        currentY += 10f

        // Recommendation Body Text (Wrapped properly)
        val recBodyPaint = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#334155")
            textSize = 7.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.LEFT
        }
        val maxTextWidth = pageWidth - 68f
        currentY = drawTextWrapped(result.recommendation, 34f, currentY, maxTextWidth.toFloat(), recBodyPaint, canvas, lineSpacing = 11f)

        // Field Notes (if any)
        if (viewModel.formNotes.isNotBlank()) {
            currentY += 6f
            paint.textAlign = Paint.Align.LEFT
            paint.color = Color.parseColor("#1E293B")
            paint.textSize = 7.8f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("Assessor Field Notes:", 34f, currentY, paint)

            paint.textAlign = Paint.Align.RIGHT
            paint.color = Color.parseColor("#64748B")
            paint.textSize = 7.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText("مبصر کے فیلڈ نوٹس", pageWidth - 34f, currentY, paint)

            currentY += 10f
            currentY = drawTextWrapped(viewModel.formNotes, 34f, currentY, maxTextWidth.toFloat(), recBodyPaint, canvas, lineSpacing = 11f)
        }

        // ================= FOOTER: EVALUATOR RECORD =================
        // Clean footer positioned safely at bottom
        val footerLineY = pageHeight - 65f
        canvas.drawLine(28f, footerLineY, pageWidth - 28f, footerLineY, Paint().apply { color = Color.parseColor("#CBD5E1"); strokeWidth = 1f })

        val footerLabelPaint = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#64748B")
            textSize = 7.2f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        val footerValPaint = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#0F172A")
            textSize = 7.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.LEFT
        }

        val footerY = footerLineY + 13f
        canvas.drawText("ASSESSMENT RECORD", 34f, footerY, footerLabelPaint)
        canvas.drawText("Evaluator: ${viewModel.userName.ifBlank { "Screening Assessor" }}", 34f, footerY + 11f, footerValPaint)
        canvas.drawText("Assessment Date: $formattedDate", 34f, footerY + 21f, footerValPaint)

        // Right side metadata
        val footerRightLabelPaint = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#64748B")
            textSize = 7.2f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val footerRightValPaint = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#0F172A")
            textSize = 7.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("SURVEY METADATA", pageWidth - 34f, footerY, footerRightLabelPaint)
        canvas.drawText("Building No: ${viewModel.formBuildingNo.ifBlank { "N/A" }}", pageWidth - 34f, footerY + 11f, footerRightValPaint)
        canvas.drawText("Status: Evaluation Completed", pageWidth - 34f, footerY + 21f, footerRightValPaint)

        // Bottom Application Caption
        val appFooterPaint = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#94A3B8")
            textSize = 6.8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("SeismoSafe Pakistan • Rapid Visual Seismic Screening System", pageWidth / 2f, pageHeight - 24f, appFooterPaint)

        pdfDocument.finishPage(page)

        // Save generated document
        var outputUri: Uri? = null
        try {
            val fileName = "Seismic_Report_${viewModel.formBuildingNo.ifBlank { "Screening" }}.pdf"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/SeismoSafe")
                }

                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                if (uri != null) {
                    resolver.openOutputStream(uri).use { outStream ->
                        if (outStream != null) {
                            pdfDocument.writeTo(outStream)
                            outputUri = uri
                        }
                    }
                }
            }

            // Backup save in cache dir to share via FileProvider
            val cacheFilesDir = File(context.cacheDir, "seismosafe_reports")
            if (!cacheFilesDir.exists()) {
                cacheFilesDir.mkdirs()
            }
            val cacheFile = File(cacheFilesDir, fileName)
            FileOutputStream(cacheFile).use { out ->
                pdfDocument.writeTo(out)
            }

            if (outputUri == null) {
                outputUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    cacheFile
                )
            }

            Toast.makeText(context, "PDF Report successfully saved to Downloads! (پی ڈی ایف ڈاؤن لوڈ ہو گئی ہے)", Toast.LENGTH_LONG).show()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error generating PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            pdfDocument.close()
        }

        return outputUri
    }

    /**
     * Generates a PDF directly to a target File (useful for testing and offline exports).
     */
    fun exportSurveyToFile(context: Context, viewModel: SeismoViewModel, targetFile: File): Boolean {
        return try {
            val result = viewModel.calculationResult ?: return false
            val pdfDocument = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842

            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            val paint = Paint().apply {
                isAntiAlias = true
                isFilterBitmap = true
                isDither = true
            }

            // Outer Frame
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1.2f
            paint.color = Color.parseColor("#94A3B8")
            canvas.drawRect(20f, 20f, pageWidth - 20f, pageHeight - 20f, paint)

            // Header Banner
            paint.style = Paint.Style.FILL
            paint.color = Color.parseColor("#0F172A")
            canvas.drawRect(28f, 28f, pageWidth - 28f, 84f, paint)

            paint.color = Color.WHITE
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = 13f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("SEISMOSAFE PAKISTAN: RVS EVALUATION REPORT", pageWidth / 2f, 52f, paint)

            paint.textSize = 8.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText("BCP-2021 Seismic Assessment & Modified FEMA P-154 Screening System", pageWidth / 2f, 68f, paint)

            paint.color = Color.parseColor("#F97316")
            paint.strokeWidth = 2.5f
            canvas.drawLine(28f, 84f, pageWidth - 28f, 84f, paint)

            var currentY = 104f

            // Document Title
            paint.style = Paint.Style.FILL
            paint.color = Color.parseColor("#0F172A")
            paint.textSize = 11f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("SEISMIC RISK ASSESSMENT SUMMARY REPORT", pageWidth / 2f, currentY, paint)

            currentY += 13f
            paint.color = Color.parseColor("#475569")
            paint.textSize = 8.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText("ڈھانچے کی زلزلاتی حفاظت اور اسکریننگ رپورٹ", pageWidth / 2f, currentY, paint)

            currentY += 15f

            // Metadata bar
            val infoBarHeight = 36f
            val infoBarRect = RectF(28f, currentY, pageWidth - 28f, currentY + infoBarHeight)
            paint.style = Paint.Style.FILL
            paint.color = Color.parseColor("#F1F5F9")
            canvas.drawRoundRect(infoBarRect, 6f, 6f, paint)

            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1f
            paint.color = Color.parseColor("#CBD5E1")
            canvas.drawRoundRect(infoBarRect, 6f, 6f, paint)

            paint.style = Paint.Style.FILL
            paint.textAlign = Paint.Align.LEFT
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 7.5f
            paint.color = Color.parseColor("#1E293B")

            val formattedDate = SimpleDateFormat("dd-MMM-yyyy", Locale.US).format(Date())
            canvas.drawText("Survey ID: ${viewModel.formBuildingNo.ifBlank { "N/A" }}", 36f, currentY + 14f, paint)
            canvas.drawText("Building: ${viewModel.formBuildingName.ifBlank { "Unnamed" }}", 160f, currentY + 14f, paint)
            canvas.drawText("Locality: ${viewModel.formLocality.ifBlank { "N/A" }}", 310f, currentY + 14f, paint)
            canvas.drawText("GPS: ${if (viewModel.formLatitude == 0.0) "N/A" else String.format(Locale.US, "%.4f, %.4f", viewModel.formLatitude, viewModel.formLongitude)}", 450f, currentY + 14f, paint)

            canvas.drawText("Date: $formattedDate", 36f, currentY + 27f, paint)
            canvas.drawText("District: ${viewModel.detectedDistrict}, ${viewModel.detectedProvince}", 160f, currentY + 27f, paint)
            canvas.drawText("Grid S1: ${String.format(Locale.US, "%.4fg", viewModel.formS1)}", 310f, currentY + 27f, paint)
            canvas.drawText("Grid Ss: ${String.format(Locale.US, "%.4fg", viewModel.formSs)}", 450f, currentY + 27f, paint)

            currentY += infoBarHeight + 12f

            // Section 2: Scoring Ledger
            val secHeadPaint = Paint().apply {
                isAntiAlias = true
                color = Color.parseColor("#0F172A")
                textSize = 9.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.LEFT
            }
            val secUrPaint = Paint().apply {
                isAntiAlias = true
                color = Color.parseColor("#475569")
                textSize = 8f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textAlign = Paint.Align.RIGHT
            }

            canvas.drawText("2. SCORING LEDGER (FEMA P-154 3rd Ed. & BCP-2021)", 28f, currentY, secHeadPaint)
            canvas.drawText("اسکورنگ کی تفصیلی تفصیلات", pageWidth - 28f, currentY, secUrPaint)

            currentY += 4f
            canvas.drawLine(28f, currentY, pageWidth - 28f, currentY, Paint().apply { color = Color.parseColor("#0F172A"); strokeWidth = 1.2f })
            currentY += 12f

            // Table rows
            val rowHeight = 13.5f
            var isAltRow = false
            fun drawLedgerRow(label: String, valStr: String, valColorHex: String, bold: Boolean = false) {
                if (isAltRow) {
                    val rowRect = RectF(28f, currentY - 9f, pageWidth - 28f, currentY + 4f)
                    canvas.drawRect(rowRect, Paint().apply { color = Color.parseColor("#F8FAFC") })
                }
                isAltRow = !isAltRow

                val lPaint = Paint().apply {
                    isAntiAlias = true
                    color = Color.parseColor("#0F172A")
                    textSize = 7.6f
                    typeface = if (bold) Typeface.create(Typeface.DEFAULT, Typeface.BOLD) else Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    textAlign = Paint.Align.LEFT
                }
                val vPaint = Paint().apply {
                    isAntiAlias = true
                    color = Color.parseColor(valColorHex)
                    textSize = 7.6f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.RIGHT
                }

                canvas.drawText(label, 34f, currentY, lPaint)
                canvas.drawText(valStr, pageWidth - 34f, currentY, vPaint)
                currentY += rowHeight
            }

            drawLedgerRow("Basic Score (${viewModel.formStructuralSystem})", "+${result.basicScore}", "#16A34A", true)
            result.modifiers.forEach { mod ->
                val sign = if (mod.value > 0) "+" else ""
                val colorHex = if (mod.value < 0) "#DC2626" else if (mod.value > 0) "#16A34A" else "#475569"
                drawLedgerRow(mod.name, "$sign${mod.value}", colorHex)
            }

            // Preliminary score
            currentY += 2f
            canvas.drawLine(28f, currentY - 5f, pageWidth - 28f, currentY - 5f, Paint().apply { color = Color.parseColor("#CBD5E1"); strokeWidth = 1f })
            paint.textAlign = Paint.Align.LEFT
            paint.color = Color.parseColor("#0F172A")
            paint.textSize = 7.8f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("Preliminary Score (ابتدائی سکور)", 34f, currentY + 3f, paint)

            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(String.format(Locale.US, "%.2f", result.preliminaryScore), pageWidth - 34f, currentY + 3f, paint)
            currentY += rowHeight + 2f

            // Section 3: Recommendations
            currentY += 10f
            canvas.drawText("3. MITIGATION PLAN RECOMMENDATIONS", 28f, currentY, secHeadPaint)
            canvas.drawText("تدارکاتی تجاویز اور بحالی کا منصوبہ", pageWidth - 28f, currentY, secUrPaint)
            currentY += 4f
            canvas.drawLine(28f, currentY, pageWidth - 28f, currentY, Paint().apply { color = Color.parseColor("#0F172A"); strokeWidth = 1.2f })
            currentY += 12f

            val maxTextWidth = pageWidth - 68f
            val recBodyPaint = Paint().apply {
                isAntiAlias = true
                color = Color.parseColor("#334155")
                textSize = 7.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textAlign = Paint.Align.LEFT
            }
            currentY = drawTextWrapped(result.recommendation, 34f, currentY, maxTextWidth.toFloat(), recBodyPaint, canvas, lineSpacing = 11f)

            // Footer
            val footerLineY = pageHeight - 65f
            canvas.drawLine(28f, footerLineY, pageWidth - 28f, footerLineY, Paint().apply { color = Color.parseColor("#CBD5E1"); strokeWidth = 1f })

            val footerLabelPaint = Paint().apply {
                isAntiAlias = true
                color = Color.parseColor("#64748B")
                textSize = 7.2f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.LEFT
            }
            val footerValPaint = Paint().apply {
                isAntiAlias = true
                color = Color.parseColor("#0F172A")
                textSize = 7.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textAlign = Paint.Align.LEFT
            }

            val footerY = footerLineY + 13f
            canvas.drawText("ASSESSMENT RECORD", 34f, footerY, footerLabelPaint)
            canvas.drawText("Evaluator: ${viewModel.userName.ifBlank { "Screening Assessor" }}", 34f, footerY + 11f, footerValPaint)
            canvas.drawText("Assessment Date: $formattedDate", 34f, footerY + 21f, footerValPaint)

            paint.textAlign = Paint.Align.CENTER
            paint.color = Color.parseColor("#94A3B8")
            paint.textSize = 6.8f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText("SeismoSafe Pakistan • Rapid Visual Seismic Screening System", pageWidth / 2f, pageHeight - 24f, paint)

            pdfDocument.finishPage(page)

            targetFile.parentFile?.mkdirs()
            FileOutputStream(targetFile).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun drawTextWrapped(
        text: String,
        x: Float,
        y: Float,
        maxWidth: Float,
        paint: Paint,
        canvas: Canvas,
        lineSpacing: Float = 11f
    ): Float {
        var currentY = y
        val paragraphs = text.split("\n")
        for (paragraph in paragraphs) {
            val words = paragraph.split(" ")
            var currentLineText = ""
            for (word in words) {
                if (word.isEmpty()) continue
                val testLine = if (currentLineText.isEmpty()) word else "$currentLineText $word"
                val width = paint.measureText(testLine)
                if (width <= maxWidth) {
                    currentLineText = testLine
                } else {
                    if (currentLineText.isNotEmpty()) {
                        canvas.drawText(currentLineText, x, currentY, paint)
                        currentY += lineSpacing
                    }
                    currentLineText = word
                }
            }
            if (currentLineText.isNotEmpty()) {
                canvas.drawText(currentLineText, x, currentY, paint)
                currentY += lineSpacing
            }
        }
        return currentY
    }
}
