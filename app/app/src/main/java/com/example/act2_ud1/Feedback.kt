package com.example.act2_ud1

// H3: COPIADO DEL LABORATORIO UT4.2 (Feedback.kt). COMPLETADA LA ANIMACION
import android.view.View

object Feedback {
    const val DURACION = 180L   // MILISEGUNDOS DE CADA TRAMO (0,18 s)

    // BAJA OPACIDAD Y TAMAÑO DEL TITULO Y LUEGO LO DEVUELVE A 1
    fun animar(vista: View) {
        vista.animate().cancel()      // SI PULSO VARIAS VECES, NO SE ACUMULAN
        vista.alpha = 1f
        vista.scaleX = 1f
        vista.scaleY = 1f
        vista.animate().alpha(0.55f).scaleX(0.95f).scaleY(0.95f)
            .setDuration(DURACION).withEndAction {
                vista.animate().alpha(1f).scaleX(1f).scaleY(1f)
                    .setDuration(DURACION).start()
            }.start()
    }

    // PARAR LA ANIMACION AL SALIR DE LA PANTALLA
    fun cancelar(vista: View) {
        vista.animate().cancel()
        vista.alpha = 1f
        vista.scaleX = 1f
        vista.scaleY = 1f
    }
}