package com.example.act2_ud1

// H3: COPIADO DEL LABORATORIO UT4.1 (BitmapTools.kt). COMPLETADAS reducir Y gris
import android.graphics.*
import kotlin.math.roundToInt

object BitmapTools {
    const val MAX_LADO = 400      // LADO MAS LARGO QUE PUEDE TENER LA IMAGEN REDUCIDA
    const val CALIDAD_JPEG = 70   // CALIDAD DEL JPEG (0-100). EN PNG SE IGNORA

    // REDUCIR SIN DEFORMAR: EL LADO MAS LARGO NO PASA DE maxLado
    fun reducir(src: Bitmap, maxLado: Int = MAX_LADO): Bitmap {
        require(maxLado > 0)
        val factor = minOf(1f, maxLado.toFloat() / maxOf(src.width, src.height))
        val ancho = (src.width * factor).roundToInt().coerceAtLeast(1)
        val alto = (src.height * factor).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, ancho, alto, true)
    }

    // ESCALA DE GRISES: MISMO TAMAÑO, SATURACION 0 (SIN COLOR)
    fun gris(src: Bitmap): Bitmap {
        val salida = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        val matriz = ColorMatrix().apply { setSaturation(0f) }
        val pincel = Paint().apply { colorFilter = ColorMatrixColorFilter(matriz) }
        Canvas(salida).drawBitmap(src, 0f, 0f, pincel)
        return salida
    }

    // JPEG NO GUARDA TRANSPARENCIA: PINTO FONDO BLANCO DEBAJO
    fun fondoBlanco(src: Bitmap): Bitmap {
        val salida = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        Canvas(salida).apply {
            drawColor(Color.WHITE)
            drawBitmap(src, 0f, 0f, null)
        }
        return salida
    }
}