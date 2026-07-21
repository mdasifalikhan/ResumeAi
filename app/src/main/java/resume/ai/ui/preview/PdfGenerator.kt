package resume.ai.ui.preview

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import resume.ai.core.model.HeaderStyle
import resume.ai.core.model.LayoutStyle
import resume.ai.core.model.Resume

import android.content.Context
import androidx.core.content.res.ResourcesCompat
import resume.ai.R

fun generatePdfDocument(context: Context, resume: Resume): PdfDocument {
    val document = PdfDocument()
    val pageWidth = resume.templateConfig.pageSize.widthInches * 72f
    val pageHeight = resume.templateConfig.pageSize.heightInches * 72f
    val margin = 50f

    val primaryColor = resume.templateConfig.primaryColor.toInt()
    var baseTypeface = Typeface.SANS_SERIF
    var boldTypeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)

    when (resume.templateConfig.fontFamily.lowercase()) {
        "inter" -> {
            try {
                baseTypeface = ResourcesCompat.getFont(context, R.font.inter_regular) ?: Typeface.SANS_SERIF
                boldTypeface = ResourcesCompat.getFont(context, R.font.inter_bold) ?: Typeface.create(baseTypeface, Typeface.BOLD)
            } catch (e: Exception) {
                // Fallback
            }
        }
        "outfit" -> {
            try {
                baseTypeface = ResourcesCompat.getFont(context, R.font.outfit_regular) ?: Typeface.SANS_SERIF
                boldTypeface = ResourcesCompat.getFont(context, R.font.outfit_bold) ?: Typeface.create(baseTypeface, Typeface.BOLD)
            } catch (e: Exception) {
                // Fallback
            }
        }
        "serif" -> {
            baseTypeface = Typeface.SERIF
            boldTypeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
    }
    val titleAlign = if (resume.templateConfig.headerStyle == HeaderStyle.CENTERED) Paint.Align.CENTER else Paint.Align.LEFT

    val titlePaint = Paint().apply {
        textSize = 22f
        typeface = boldTypeface
        color = android.graphics.Color.parseColor("#0F172A")
        textAlign = titleAlign
    }
    val subtitlePaint = Paint().apply {
        textSize = 14f
        typeface = baseTypeface
        color = primaryColor
        textAlign = titleAlign
    }
    val headingPaint = Paint().apply {
        textSize = 12f
        typeface = boldTypeface
        color = primaryColor
    }
    val bodyPaint = Paint().apply {
        textSize = 10f
        typeface = baseTypeface
        color = android.graphics.Color.parseColor("#334155")
    }
    val boldPaint = Paint().apply {
        textSize = 10f
        typeface = boldTypeface
        color = android.graphics.Color.parseColor("#0F172A")
    }
    val lightPaint = Paint().apply {
        textSize = 9f
        typeface = baseTypeface
        color = android.graphics.Color.parseColor("#64748B")
        textAlign = titleAlign
    }
    val linePaint = Paint().apply {
        color = android.graphics.Color.parseColor("#CBD5E1")
        strokeWidth = 1f
    }

    var pageNumber = 1
    var pageInfo = PdfDocument.PageInfo.Builder(pageWidth.toInt(), pageHeight.toInt(), pageNumber).create()
    var page = document.startPage(pageInfo)
    var canvas = page.canvas
    var yPos = margin

    fun checkPageBreak(requiredHeight: Float) {
        if (yPos + requiredHeight > pageHeight - margin) {
            document.finishPage(page)
            pageNumber++
            pageInfo = PdfDocument.PageInfo.Builder(pageWidth.toInt(), pageHeight.toInt(), pageNumber).create()
            page = document.startPage(pageInfo)
            canvas = page.canvas
            yPos = margin
        }
    }

    fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var currentLine = ""
        words.forEach { word ->
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(testLine) <= maxWidth) {
                currentLine = testLine
            } else {
                if (currentLine.isNotEmpty()) lines.add(currentLine)
                currentLine = word
            }
        }
        if (currentLine.isNotEmpty()) lines.add(currentLine)
        return lines
    }

    fun drawSectionHeader(title: String, x: Float, width: Float, currentY: Float): Float {
        var cy = currentY
        if (cy + 30f > pageHeight - margin) {
            checkPageBreak(30f) // this will change global yPos to margin. 
            // In a real 2-column this gets tricky, but for now we assume checkPageBreak syncs nicely.
            cy = yPos
        }
        canvas.drawText(title, x, cy + 12f, headingPaint)
        cy += 18f
        canvas.drawLine(x, cy, x + width, cy, linePaint)
        cy += 8f
        return cy
    }

    // --- Header ---
    if (resume.templateConfig.headerStyle == HeaderStyle.BOXED) {
        val boxPaint = Paint().apply { color = primaryColor; alpha = 20 }
        canvas.drawRect(0f, 0f, pageWidth, 130f, boxPaint)
    }

    val headerX = if (titleAlign == Paint.Align.CENTER) pageWidth / 2f else margin
    if (resume.personalInfo.fullName.isNotBlank()) {
        canvas.drawText(resume.personalInfo.fullName, headerX, yPos + 22f, titlePaint)
        yPos += 30f
    }
    if (resume.personalInfo.jobTitle.isNotBlank()) {
        canvas.drawText(resume.personalInfo.jobTitle, headerX, yPos + 14f, subtitlePaint)
        yPos += 22f
    }

    val contactParts = listOfNotNull(
        resume.personalInfo.email.takeIf { it.isNotBlank() },
        resume.personalInfo.phone.takeIf { it.isNotBlank() },
        "${resume.personalInfo.city}, ${resume.personalInfo.state}".takeIf { resume.personalInfo.city.isNotBlank() },
    )
    if (contactParts.isNotEmpty()) {
        canvas.drawText(contactParts.joinToString("  |  "), headerX, yPos + 10f, lightPaint)
        yPos += 18f
    }
    val links = listOfNotNull(
        resume.personalInfo.linkedIn.takeIf { it.isNotBlank() },
        resume.personalInfo.github.takeIf { it.isNotBlank() },
        resume.personalInfo.portfolio.takeIf { it.isNotBlank() },
    )
    if (links.isNotEmpty()) {
        canvas.drawText(links.joinToString("  |  "), headerX, yPos + 10f, lightPaint)
        yPos += 18f
    }
    yPos += 12f

    // Restore light paint alignment to LEFT for body content
    lightPaint.textAlign = Paint.Align.LEFT

    // --- Section Drawers ---
    fun drawSummary(x: Float, width: Float, startY: Float): Float {
        if (resume.summary.isBlank()) return startY
        var cy = drawSectionHeader("PROFESSIONAL SUMMARY", x, width, startY)
        val lines = wrapText(resume.summary, bodyPaint, width)
        lines.forEach { line ->
            if (cy + 14f > pageHeight - margin) { checkPageBreak(14f); cy = yPos }
            canvas.drawText(line, x, cy + 10f, bodyPaint)
            cy += 14f
        }
        return cy + 12f
    }

    fun drawExperience(x: Float, width: Float, startY: Float): Float {
        if (resume.experiences.isEmpty()) return startY
        var cy = drawSectionHeader("EXPERIENCE", x, width, startY)
        resume.experiences.forEach { exp ->
            if (cy + 28f > pageHeight - margin) { checkPageBreak(28f); cy = yPos }
            canvas.drawText("${exp.jobTitle}${if (exp.company.isNotBlank()) " at ${exp.company}" else ""}", x, cy + 10f, boldPaint)
            cy += 14f
            val dateStr = "${exp.startDate} - ${if (exp.isCurrent) "Present" else exp.endDate}"
            if (dateStr.isNotBlank() && dateStr != " - ") {
                canvas.drawText("$dateStr${if (exp.location.isNotBlank()) "  •  ${exp.location}" else ""}", x, cy + 10f, lightPaint)
                cy += 14f
            }
            exp.bullets.forEach { bullet ->
                val lines = wrapText("• $bullet", bodyPaint, width - 10f)
                lines.forEachIndexed { i, line ->
                    if (cy + 14f > pageHeight - margin) { checkPageBreak(14f); cy = yPos }
                    canvas.drawText(line, x + if (i == 0) 0f else 10f, cy + 10f, bodyPaint)
                    cy += 14f
                }
            }
            cy += 6f
        }
        return cy + 6f
    }

    fun drawEducation(x: Float, width: Float, startY: Float): Float {
        if (resume.educations.isEmpty()) return startY
        var cy = drawSectionHeader("EDUCATION", x, width, startY)
        resume.educations.forEach { edu ->
            if (cy + 28f > pageHeight - margin) { checkPageBreak(28f); cy = yPos }
            canvas.drawText("${edu.degree} in ${edu.fieldOfStudy}".trim(), x, cy + 10f, boldPaint)
            cy += 14f
            canvas.drawText("${edu.school}${if (edu.gpa.isNotBlank()) "  •  GPA: ${edu.gpa}" else ""}", x, cy + 10f, lightPaint)
            cy += 14f
            cy += 6f
        }
        return cy + 6f
    }

    fun drawSkills(x: Float, width: Float, startY: Float): Float {
        if (resume.skills.isEmpty()) return startY
        var cy = drawSectionHeader("SKILLS", x, width, startY)
        val skillText = resume.skills.joinToString(", ") { it.name }
        val lines = wrapText(skillText, bodyPaint, width)
        lines.forEach { line ->
            if (cy + 14f > pageHeight - margin) { checkPageBreak(14f); cy = yPos }
            canvas.drawText(line, x, cy + 10f, bodyPaint)
            cy += 14f
        }
        return cy + 12f
    }

    fun drawProjects(x: Float, width: Float, startY: Float): Float {
        if (resume.projects.isEmpty()) return startY
        var cy = drawSectionHeader("PROJECTS", x, width, startY)
        resume.projects.forEach { proj ->
            if (cy + 14f > pageHeight - margin) { checkPageBreak(14f); cy = yPos }
            canvas.drawText(proj.name, x, cy + 10f, boldPaint)
            cy += 14f
            if (proj.description.isNotBlank()) {
                val lines = wrapText(proj.description, bodyPaint, width)
                lines.forEach { line ->
                    if (cy + 14f > pageHeight - margin) { checkPageBreak(14f); cy = yPos }
                    canvas.drawText(line, x, cy + 10f, bodyPaint)
                    cy += 14f
                }
            }
            cy += 6f
        }
        return cy + 6f
    }

    // --- Execute Layout ---
    if (resume.templateConfig.layoutStyle == LayoutStyle.TWO_COLUMN) {
        val leftWidth = (pageWidth - 2 * margin) * 0.35f
        val rightWidth = (pageWidth - 2 * margin) * 0.60f
        val leftX = margin
        val rightX = pageWidth - margin - rightWidth

        val contentStartY = yPos
        var leftY = contentStartY
        
        // Draw left side completely (assuming it fits on page 1 for simplicity)
        leftY = drawSkills(leftX, leftWidth, leftY)
        // Add more left-column sections here in future if needed (Languages, etc)

        // Reset global yPos so right column and checkPageBreak work naturally
        yPos = contentStartY
        yPos = drawSummary(rightX, rightWidth, yPos)
        yPos = drawExperience(rightX, rightWidth, yPos)
        yPos = drawEducation(rightX, rightWidth, yPos)
        yPos = drawProjects(rightX, rightWidth, yPos)
    } else {
        // SINGLE COLUMN
        val width = pageWidth - 2 * margin
        yPos = drawSummary(margin, width, yPos)
        yPos = drawExperience(margin, width, yPos)
        yPos = drawEducation(margin, width, yPos)
        yPos = drawSkills(margin, width, yPos)
        yPos = drawProjects(margin, width, yPos)
    }

    document.finishPage(page)
    return document
}
