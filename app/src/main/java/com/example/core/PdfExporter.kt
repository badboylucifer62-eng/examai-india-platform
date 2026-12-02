package com.example.core

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.model.QuestionItem
import java.io.File
import java.io.FileOutputStream

object PdfExporter {
    fun exportPyqSetAndOpen(
        context: Context,
        title: String,
        questions: List<QuestionItem>
    ): Result<String> {
        return try {
            val pdfDir = File(context.cacheDir, "pyq_pdfs").apply { mkdirs() }
            val safeName = title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
            val outFile = File(pdfDir, "${safeName.ifBlank { "pyq_paper" }}.pdf")

            val document = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val margin = 40f
            val contentWidth = pageWidth - (margin * 2)

            val titlePaint = Paint().apply {
                color = Color.rgb(13, 37, 79)
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subPaint = Paint().apply {
                color = Color.rgb(71, 85, 105)
                textSize = 11f
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(15, 23, 42)
                textSize = 11.5f
            }
            val boldPaint = Paint().apply {
                color = Color.rgb(13, 37, 79)
                textSize = 11.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val ansPaint = Paint().apply {
                color = Color.rgb(21, 128, 61)
                textSize = 11f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            var pageNumber = 1
            var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            var canvas = page.canvas
            var y = margin + 10f

            fun ensureSpace(needed: Float) {
                if (y + needed > pageHeight - margin) {
                    document.finishPage(page)
                    pageNumber++
                    page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                    canvas = page.canvas
                    y = margin
                }
            }

            fun drawWrapped(text: String, paint: Paint, indent: Float = 0f): Float {
                val words = text.split(" ")
                val line = StringBuilder()
                val maxW = contentWidth - indent
                for (word in words) {
                    val candidate = if (line.isEmpty()) word else "$line $word"
                    if (paint.measureText(candidate) > maxW) {
                        ensureSpace(18f)
                        canvas.drawText(line.toString(), margin + indent, y, paint)
                        y += 16f
                        line.clear()
                        line.append(word)
                    } else {
                        if (line.isNotEmpty()) line.append(" ")
                        line.append(word)
                    }
                }
                if (line.isNotEmpty()) {
                    ensureSpace(18f)
                    canvas.drawText(line.toString(), margin + indent, y, paint)
                    y += 16f
                }
                return y
            }

            canvas.drawText("GovtExam Academy — Previous Year Paper", margin, y, titlePaint)
            y += 22f
            canvas.drawText("$title (${questions.size} Questions)", margin, y, subPaint)
            y += 22f

            questions.forEachIndexed { idx, q ->
                ensureSpace(90f)
                drawWrapped("Q${idx + 1}. [${q.examName} ${q.year} • ${q.subject}] ${q.questionText}", boldPaint)
                val labels = listOf("A", "B", "C", "D")
                q.options.forEachIndexed { optIdx, opt ->
                    drawWrapped("(${labels.getOrElse(optIdx) { "?" }}) $opt", bodyPaint, indent = 12f)
                }
                val answerLabel = labels.getOrElse(q.correctIndex.toInt()) { "A" }
                drawWrapped("Answer: ($answerLabel) ${q.options.getOrElse(q.correctIndex.toInt()) { "" }}", ansPaint, indent = 12f)
                drawWrapped("Explanation: ${q.explanation}", subPaint, indent = 12f)
                y += 10f
            }

            document.finishPage(page)
            FileOutputStream(outFile).use { stream ->
                document.writeTo(stream)
            }
            document.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, "Open PYQ PDF").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(outFile.name)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
