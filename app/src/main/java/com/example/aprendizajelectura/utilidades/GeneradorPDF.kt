package com.example.aprendizajelectura.utilidades

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.aprendizajelectura.R
import com.example.aprendizajelectura.datos.modelo.Usuario
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class GeneradorPDF(private val context: Context) {

    // Paleta de colores profesional
    private val colorPrimary = Color.rgb(30, 41, 59)    // Slate 800 (Azul muy oscuro)
    private val colorSecondary = Color.rgb(79, 70, 229)  // Indigo 600
    private val colorAccent = Color.rgb(245, 158, 11)    // Amber 500
    private val colorTextMain = Color.rgb(15, 23, 42)    // Slate 900
    private val colorTextSecondary = Color.rgb(100, 116, 139) // Slate 500
    private val colorBgLight = Color.rgb(248, 250, 252)  // Slate 50

    fun generarYVerReporte(aprendiz: Usuario, progreso: Map<String, Any>?) {
        val pdfDocument = PdfDocument()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG)

        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas
        var y = 0f

        // --- CÁLCULOS ANALÍTICOS ---
        val nBasico = (progreso?.get("nivelBasico") as? Long ?: 0L).toInt()
        val nMedio = (progreso?.get("nivelMedio") as? Long ?: 0L).toInt()
        val nAvanzado = (progreso?.get("nivelAvanzado") as? Long ?: 0L).toInt()
        
        val nSopa = (progreso?.get("nivelSopaLetras") as? Long ?: 0L).toInt()
        val nCruci = (progreso?.get("nivelCrucigrama") as? Long ?: 0L).toInt()
        val nMemo = ((progreso?.get("nivelMemorama1") as? Long ?: 0L) + (progreso?.get("nivelMemorama2") as? Long ?: 0L) + (progreso?.get("nivelMemorama3") as? Long ?: 0L)).toInt()
        val nComp = ((progreso?.get("nivelCompletarFacil") as? Long ?: 0L) + (progreso?.get("nivelCompletarMedio") as? Long ?: 0L) + (progreso?.get("nivelCompletarDificil") as? Long ?: 0L)).toInt()
        val nRela = ((progreso?.get("nivelRelacionarAudio1") as? Long ?: 0L) + (progreso?.get("nivelRelacionarAudio2") as? Long ?: 0L) + (progreso?.get("nivelRelacionarAudio3") as? Long ?: 0L)).toInt()

        val totalLogrado = nBasico + nMedio + nAvanzado + nSopa + nCruci + nMemo + nComp + nRela
        val totalPosible = 27 + 102 + 30 + 30 + 5 + 15 + 52 + 15 
        val porcentajeGeneral = (totalLogrado.toFloat() / totalPosible.toFloat() * 100).toInt()

        val (nivelEtiqueta, nivelColor) = when {
            porcentajeGeneral >= 80 -> "ALTO / DESTACADO" to Color.rgb(16, 185, 129)
            porcentajeGeneral >= 40 -> "MEDIO / EN PROCESO" to Color.rgb(245, 158, 11)
            else -> "BAJO / INICIAL" to Color.rgb(225, 29, 72)
        }

        // --- DISEÑO HEADER ---
        paint.color = colorPrimary
        canvas.drawRect(0f, 0f, 595f, 130f, paint) // Mayor altura para evitar amontonamiento

        // Dibujar Logotipo en el Header (Alineado a la izquierda)
        try {
            val logoBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.logotipo)
            if (logoBitmap != null) {
                val ratio = logoBitmap.width.toFloat() / logoBitmap.height.toFloat()
                val targetHeight = 50f
                val targetWidth = targetHeight * ratio
                
                val srcRect = Rect(0, 0, logoBitmap.width, logoBitmap.height)
                val dstRect = RectF(30f, 40f, 30f + targetWidth, 40f + targetHeight)
                canvas.drawBitmap(logoBitmap, srcRect, dstRect, paint)
                
                // Texto de título con mejor distribución
                titlePaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                titlePaint.textSize = 24f
                titlePaint.color = Color.WHITE
                canvas.drawText("REPORTE ACADÉMICO", 30f, 110f, titlePaint)
                
                paint.textSize = 9f
                paint.color = Color.rgb(200, 200, 200)
                paint.typeface = Typeface.DEFAULT
                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText("Sistema de Apoyo a la Lectoescritura", 565f, 110f, paint)
                paint.textAlign = Paint.Align.LEFT
            }
        } catch (e: Exception) {
            e.printStackTrace()
            titlePaint.textSize = 22f
            titlePaint.color = Color.WHITE
            canvas.drawText("REPORTE ACADÉMICO", 30f, 110f, titlePaint)
        }

        // Indicador de nivel ("Badge") movido y con mejor estilo
        val statusPaint = Paint().apply { color = nivelColor; style = Paint.Style.FILL }
        canvas.drawRoundRect(430f, 40f, 565f, 65f, 8f, 8f, statusPaint)
        
        paint.textSize = 9f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(nivelEtiqueta, 497.5f, 56f, paint)
        paint.textAlign = Paint.Align.LEFT

        y = 160f

        // --- SECCIÓN: DATOS GENERALES ---
        dibujarSeccionTitulo(canvas, "PERFIL DEL ESTUDIANTE", y, paint)
        y += 30f
        
        paint.textSize = 11f
        paint.color = colorTextMain
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Nombre:", 50f, y, paint)
        paint.typeface = Typeface.DEFAULT
        canvas.drawText(aprendiz.nombre, 105f, y, paint)
        
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Correo:", 330f, y, paint)
        paint.typeface = Typeface.DEFAULT
        canvas.drawText(aprendiz.correo, 380f, y, paint)
        
        y += 20f
        paint.color = colorTextSecondary
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val fechaReg = aprendiz.fechaRegistro?.toDate()
        canvas.drawText("Miembro desde: ${if (fechaReg != null) sdf.format(fechaReg) else "N/A"}", 50f, y, paint)
        canvas.drawText("Fecha de Reporte: ${sdf.format(Date())}", 330f, y, paint)

        // --- SECCIÓN: RENDIMIENTO ACADÉMICO ---
        y += 50f
        dibujarSeccionTitulo(canvas, "ANÁLISIS DE AVANCE POR NIVELES", y, paint)
        y += 35f
        
        dibujarBarraProgresoMejorada(canvas, 50f, y, nBasico, 27, "Competencia Fonológica (Nivel Básico)", paint)
        y += 45f
        dibujarBarraProgresoMejorada(canvas, 50f, y, nMedio, 102, "Fluidez Silábica (Nivel Medio)", paint)
        y += 45f
        dibujarBarraProgresoMejorada(canvas, 50f, y, nAvanzado, 30, "Comprensión de Oraciones (Nivel Avanzado)", paint)

        // --- SECCIÓN: JUEGOS Y REFUERZO ---
        y += 60f
        dibujarSeccionTitulo(canvas, "ESTADÍSTICAS DE REFUERZO LÚDICO", y, paint)
        y += 30f
        
        // Cuadrícula de juegos
        dibujarItemJuego(canvas, 50f, y, "Sopa de Letras", nSopa, 30, paint)
        dibujarItemJuego(canvas, 220f, y, "Crucigrama", nCruci, 5, paint)
        dibujarItemJuego(canvas, 390f, y, "Memorama", nMemo, 15, paint)
        y += 50f
        dibujarItemJuego(canvas, 50f, y, "Completar Palabras", nComp, 52, paint)
        dibujarItemJuego(canvas, 220f, y, "Relacionar Audio", nRela, 15, paint)

        // --- SECCIÓN: CONCLUSIONES ---
        y += 70f
        dibujarSeccionTitulo(canvas, "CONCLUSIONES Y CONSEJOS PEDAGÓGICOS", y, paint)
        y += 30f
        
        val rectBg = RectF(40f, y - 15f, 555f, y + 160f)
        paint.color = colorBgLight
        canvas.drawRoundRect(rectBg, 10f, 10f, paint)
        
        val conclusiones = generarConclusiones(nBasico, nMedio, nAvanzado, nComp, nRela)
        paint.textSize = 10.5f
        paint.color = colorTextMain
        y += 10f
        conclusiones.forEach { linea ->
            canvas.drawCircle(55f, y - 4f, 2.5f, Paint().apply { color = colorSecondary })
            canvas.drawText(linea, 70f, y, paint)
            y += 22f
        }

        // --- PIE DE PÁGINA ---
        paint.color = colorTextSecondary
        paint.textSize = 9f
        canvas.drawRect(40f, 800f, 555f, 801f, paint) // Línea divisoria
        canvas.drawText("Aprendizaje Lectura - Reporte de Seguimiento", 40f, 820f, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Página 1 de 1", 555f, 820f, paint)

        pdfDocument.finishPage(page)

        val fileName = "Informe_Aprendizaje_${aprendiz.nombre.replace(" ", "_")}.pdf"
        
        try {
            val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val resultUri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                resultUri?.also {
                    context.contentResolver.openOutputStream(it)?.use { outputStream ->
                        pdfDocument.writeTo(outputStream)
                    }
                }
            } else {
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val file = File(downloadsDir, fileName)
                pdfDocument.writeTo(FileOutputStream(file))
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            }

            if (uri != null) {
                Toast.makeText(context, "Informe generado correctamente", Toast.LENGTH_SHORT).show()
                abrirPDF(uri)
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            pdfDocument.close()
        }
    }

    private fun dibujarSeccionTitulo(canvas: Canvas, titulo: String, y: Float, paint: Paint) {
        paint.color = colorSecondary
        canvas.drawRect(40f, y - 15f, 45f, y + 5f, paint) // Pequeña barra vertical decorativa
        
        paint.color = colorTextMain
        paint.textSize = 13f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(titulo, 55f, y, paint)
        
        paint.color = Color.rgb(226, 232, 240) // Border E2E8F0
        canvas.drawRect(40f, y + 12f, 555f, y + 13f, paint)
    }

    private fun dibujarBarraProgresoMejorada(canvas: Canvas, x: Float, y: Float, actual: Int, total: Int, etiqueta: String, paint: Paint) {
        val anchoTotal = 500f
        val altoBarra = 14f
        val porcentaje = if (total > 0) actual.toFloat() / total.toFloat() else 0f
        
        paint.textSize = 10f
        paint.color = colorTextMain
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(etiqueta, x, y - 8f, paint)
        
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("${(porcentaje * 100).toInt()}%", x + anchoTotal, y - 8f, paint)
        paint.textAlign = Paint.Align.LEFT
        
        // Fondo (Track)
        paint.color = Color.rgb(226, 232, 240)
        canvas.drawRoundRect(x, y, x + anchoTotal, y + altoBarra, 7f, 7f, paint)
        
        // Progreso (Fill)
        paint.color = colorSecondary
        if (porcentaje > 0) {
            canvas.drawRoundRect(x, y, x + (anchoTotal * porcentaje), y + altoBarra, 7f, 7f, paint)
        }
    }

    private fun dibujarItemJuego(canvas: Canvas, x: Float, y: Float, titulo: String, actual: Int, total: Int, paint: Paint) {
        paint.textSize = 9f
        paint.color = colorTextSecondary
        paint.typeface = Typeface.DEFAULT
        canvas.drawText(titulo, x, y, paint)
        
        paint.textSize = 11f
        paint.color = colorTextMain
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("$actual / $total", x, y + 15f, paint)
    }

    private fun generarConclusiones(basico: Int, medio: Int, avanzado: Int, comp: Int, rela: Int): List<String> {
        val lista = mutableListOf<String>()
        if (basico < 20) {
            lista.add("Fase Inicial: Requiere mayor énfasis en la identificación fonológica de las letras.")
        } else if (medio < 60) {
            lista.add("Fase Intermedia: Muestra dominio de letras, enfocarse ahora en la fluidez de sílabas.")
        } else if (avanzado < 15) {
            lista.add("Fase de Transición: Se recomienda practicar la entonación y pausas en oraciones.")
        } else {
            lista.add("Fase Avanzada: El estudiante posee una base sólida de lectoescritura.")
        }

        if (rela < 10) lista.add("Sugerencia: Practicar juegos de asociación para fortalecer la discriminación auditiva.")
        if (comp < 30) lista.add("Sugerencia: Reforzar la escritura manual de las palabras fallidas en 'Completar'.")

        lista.add("Consejo: Mantener sesiones de uso de 15 a 20 minutos para evitar fatiga cognitiva.")
        lista.add("Consejo: Celebrar cada logro en el nivel general para fomentar la motivación.")
        
        return lista
    }

    private fun abrirPDF(uri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "No hay aplicaciones para ver PDF", Toast.LENGTH_SHORT).show()
        }
    }
}