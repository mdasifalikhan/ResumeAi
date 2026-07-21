package resume.ai.ui.preview

import android.content.Context
import org.apache.poi.xwpf.usermodel.ParagraphAlignment
import org.apache.poi.xwpf.usermodel.XWPFDocument
import resume.ai.core.model.HeaderStyle
import resume.ai.core.model.Resume

fun generateDocxDocument(context: Context, resume: Resume): XWPFDocument {
    val document = XWPFDocument()
    
    // Primary color in POI expects hex without alpha
    val hexColor = String.format("%06X", 0xFFFFFF and resume.templateConfig.primaryColor.toInt())
    
    // Font family mapping
    val fontFamily = when(resume.templateConfig.fontFamily.lowercase()) {
        "inter" -> "Arial" // Fallback to standard MS Word fonts for compatibility
        "outfit" -> "Calibri"
        else -> "Times New Roman"
    }

    // Header
    val headerParagraph = document.createParagraph()
    val isCentered = resume.templateConfig.headerStyle == HeaderStyle.CENTERED
    headerParagraph.alignment = if (isCentered) ParagraphAlignment.CENTER else ParagraphAlignment.LEFT
    
    val nameRun = headerParagraph.createRun()
    nameRun.setText(resume.personalInfo.fullName)
    nameRun.isBold = true
    nameRun.fontSize = 22
    nameRun.fontFamily = fontFamily
    
    // Contact Info
    val contactParagraph = document.createParagraph()
    contactParagraph.alignment = if (isCentered) ParagraphAlignment.CENTER else ParagraphAlignment.LEFT
    val contactRun = contactParagraph.createRun()
    val parts = listOfNotNull(
        resume.personalInfo.email.takeIf { it.isNotBlank() },
        resume.personalInfo.phone.takeIf { it.isNotBlank() },
        resume.personalInfo.address.takeIf { it.isNotBlank() },
        resume.personalInfo.website.takeIf { it.isNotBlank() }
    )
    contactRun.setText(parts.joinToString(" | "))
    contactRun.color = hexColor
    contactRun.fontSize = 12
    contactRun.fontFamily = fontFamily
    
    // Summary
    if (resume.summary.isNotBlank()) {
        val summaryHeader = document.createParagraph()
        val shRun = summaryHeader.createRun()
        shRun.setText("SUMMARY")
        shRun.isBold = true
        shRun.color = hexColor
        shRun.fontFamily = fontFamily
        shRun.fontSize = 14
        
        val summaryBody = document.createParagraph()
        val sbRun = summaryBody.createRun()
        sbRun.setText(resume.summary)
        sbRun.fontFamily = fontFamily
    }
    
    // Experience
    if (resume.experiences.isNotEmpty()) {
        val expHeader = document.createParagraph()
        val shRun = expHeader.createRun()
        shRun.setText("EXPERIENCE")
        shRun.isBold = true
        shRun.color = hexColor
        shRun.fontFamily = fontFamily
        shRun.fontSize = 14
        
        resume.experiences.forEach { exp ->
            val p = document.createParagraph()
            val titleRun = p.createRun()
            titleRun.setText("${exp.jobTitle} at ${exp.company}")
            titleRun.isBold = true
            titleRun.fontFamily = fontFamily
            
            val p2 = document.createParagraph()
            val p2Run = p2.createRun()
            p2Run.setText("${exp.startDate} - ${if(exp.isCurrent) "Present" else exp.endDate}")
            p2Run.isItalic = true
            p2Run.fontFamily = fontFamily
            
            if (exp.description.isNotBlank()) {
                val p3 = document.createParagraph()
                val p3Run = p3.createRun()
                p3Run.setText(exp.description)
                p3Run.fontFamily = fontFamily
            }
        }
    }
    
    // Education
    if (resume.educations.isNotEmpty()) {
        val eduHeader = document.createParagraph()
        val shRun = eduHeader.createRun()
        shRun.setText("EDUCATION")
        shRun.isBold = true
        shRun.color = hexColor
        shRun.fontFamily = fontFamily
        shRun.fontSize = 14
        
        resume.educations.forEach { edu ->
            val p = document.createParagraph()
            val titleRun = p.createRun()
            titleRun.setText("${edu.degree} - ${edu.school}")
            titleRun.isBold = true
            titleRun.fontFamily = fontFamily
            
            val p2 = document.createParagraph()
            val p2Run = p2.createRun()
            p2Run.setText("${edu.startDate} - ${if(edu.isCurrent) "Present" else edu.endDate}")
            p2Run.isItalic = true
            p2Run.fontFamily = fontFamily
        }
    }
    
    // Skills
    if (resume.skills.isNotEmpty()) {
        val skillsHeader = document.createParagraph()
        val shRun = skillsHeader.createRun()
        shRun.setText("SKILLS")
        shRun.isBold = true
        shRun.color = hexColor
        shRun.fontFamily = fontFamily
        shRun.fontSize = 14
        
        val p = document.createParagraph()
        val pRun = p.createRun()
        pRun.setText(resume.skills.map { it.name }.joinToString(", "))
        pRun.fontFamily = fontFamily
    }
    
    // Projects
    if (resume.projects.isNotEmpty()) {
        val projectsHeader = document.createParagraph()
        val shRun = projectsHeader.createRun()
        shRun.setText("PROJECTS")
        shRun.isBold = true
        shRun.color = hexColor
        shRun.fontFamily = fontFamily
        shRun.fontSize = 14
        
        resume.projects.forEach { proj ->
            val p = document.createParagraph()
            val titleRun = p.createRun()
            titleRun.setText(proj.name)
            titleRun.isBold = true
            titleRun.fontFamily = fontFamily
            
            val p2 = document.createParagraph()
            val p2Run = p2.createRun()
            p2Run.setText(proj.description)
            p2Run.fontFamily = fontFamily
        }
    }
    
    return document
}
