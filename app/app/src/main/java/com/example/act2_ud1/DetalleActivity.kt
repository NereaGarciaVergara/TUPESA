package com.example.act2_ud1

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import android.content.Intent
import android.graphics.BitmapFactory
import android.view.View
import android.widget.ImageView
import java.io.File

class DetalleActivity : AppCompatActivity() {
    // ETIQUETA PARA PASAR EL ID
    companion object {
        const val EXTRA_ID = "extra_id"
    }

    // ID DE LA LINEA (-1 SI NO HAY)
    private var idLinea = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle)

        // 1. COGER EL ID
        idLinea = intent.getIntExtra(EXTRA_ID, -1)

        // 2. VOLVER
        findViewById<Button>(R.id.btnVolver).setOnClickListener {
            finish()
        }
        // 3. BORRAR (PIDE CONFIRMACION)
        findViewById<Button>(R.id.btnBorrar).setOnClickListener {
            confirmarBorrado()
        }
        // 4. EDITAR (ABRE EL FORMULARIO CON EL ID)
        findViewById<Button>(R.id.btnEditar).setOnClickListener {
            val intent = Intent(this, FormularioActivity::class.java)
            intent.putExtra(FormularioActivity.EXTRA_ID_EDITAR, idLinea)
            startActivity(intent)
        }
        // 5. H3: FOTO DE LA PARADA (ABRE LA PANTALLA DE IMAGEN CON LA LINEA)
        findViewById<Button>(R.id.btnFoto).setOnClickListener {
            val linea = AlmacenLineas.buscar(this, idLinea) ?: return@setOnClickListener
            val intent = Intent(this, ImagenActivity::class.java)
            intent.putExtra(ImagenActivity.EXTRA_ID, idLinea)
            intent.putExtra(ImagenActivity.EXTRA_CODIGO, linea.codigo)
            startActivity(intent)
        }
        // 6. H3: AVISOS DE AUDIO Y VIDEO
        findViewById<Button>(R.id.btnAvisos).setOnClickListener {
            val linea = AlmacenLineas.buscar(this, idLinea) ?: return@setOnClickListener
            val intent = Intent(this, ReproductorActivity::class.java)
            intent.putExtra(ReproductorActivity.EXTRA_CODIGO, linea.codigo)
            startActivity(intent)
        }
    }

    // CADA VEZ QUE VUELVO A LA PANTALLA, PINTO LOS DATOS
    override fun onResume() {
        super.onResume()
        mostrarLinea()
    }

    // H3: ARCHIVO DONDE ImagenActivity GUARDA LA FOTO PROCESADA DE ESTA LINEA
    private fun archivoFoto() = File(filesDir, "foto_linea_${idLinea}.png")

    // H3: ENSEÑAR LA FOTO SI EXISTE (SE LLAMA EN onResume, AL VOLVER DE ImagenActivity)
    private fun mostrarFoto() {
        val ivFoto = findViewById<ImageView>(R.id.ivFoto)
        val tvSinFoto = findViewById<TextView>(R.id.tvSinFoto)
        val foto = if (archivoFoto().exists()) BitmapFactory.decodeFile(archivoFoto().path) else null

        if (foto != null) {
            ivFoto.setImageBitmap(foto)
            ivFoto.visibility = View.VISIBLE
            tvSinFoto.visibility = View.GONE
        } else {
            ivFoto.visibility = View.GONE
            tvSinFoto.visibility = View.VISIBLE
        }
    }

    // BUSCAR LA LINEA Y PINTAR SUS DATOS
    private fun mostrarLinea() {
        val linea = AlmacenLineas.buscar(this, idLinea)

        // SI YA NO EXISTE, CIERRO
        if (linea == null) {
            finish()
            return
        }

        findViewById<TextView>(R.id.tvCodigo).text = linea.codigo
        findViewById<TextView>(R.id.tvRecorrido).text = linea.recorrido
        mostrarFoto()   // H3
    }

    // VENTANA DE ¿SEGURO? ANTES DE BORRAR
    private fun confirmarBorrado() {
        val linea = AlmacenLineas.buscar(this, idLinea) ?: return

        AlertDialog.Builder(this)
            .setTitle(R.string.titulo_confirmar_borrar)
            .setMessage(getString(R.string.texto_confirmar_borrar, linea.codigo))
            .setPositiveButton(R.string.btn_borrar) { _, _ ->
                AlmacenLineas.borrar(this, idLinea)
                // H3: SI SE BORRA LA LINEA, SE BORRAN TAMBIEN SUS FOTOS
                archivoFoto().delete()
                File(filesDir, "foto_linea_${idLinea}_original.png").delete()
                Toast.makeText(this, R.string.linea_borrada, Toast.LENGTH_SHORT).show()
                finish()
            }
            .setNegativeButton(R.string.btn_cancelar, null)
            .show()
    }
}