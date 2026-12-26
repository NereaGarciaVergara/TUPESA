package com.example.act2_ud1

// H3: COPIADO DEL LABORATORIO UT4.1 (MainActivity.kt) Y ADAPTADO A TUPESA.
// LOS CAMBIOS PROPIOS LLEVAN EL COMENTARIO "H3:"

import android.graphics.*
import android.media.ExifInterface
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import java.io.*
import java.util.concurrent.Executors

class ImagenActivity : ComponentActivity() {
    // H3: ETIQUETAS PARA RECIBIR LA LINEA DESDE EL DETALLE
    companion object {
        const val EXTRA_ID = "extra_id_linea"
        const val EXTRA_CODIGO = "extra_codigo_linea"
    }

    // H3: LINEA A LA QUE PERTENECE LA FOTO (-1 SI NO HAY)
    private var idLinea = -1
    private lateinit var vista: ImageView
    private lateinit var estado: TextView
    private lateinit var datos: TextView
    private var original: Bitmap? = null
    private var resultado: Bitmap? = null
    private val worker = Executors.newSingleThreadExecutor()
    private var ocupado = false
    // H3: CADA LINEA TIENE SU PROPIA FOTO. EL DETALLE ENSEÑA "foto_linea_ID.png"
    private val origenFile get() = File(filesDir, "foto_linea_${idLinea}_original.png")
    private val resultadoFile get() = File(filesDir, "foto_linea_${idLinea}.png")

    // El selector da acceso solo al archivo elegido. No pedimos permiso de toda la galería.
    private val elegir = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) mensaje("Selección cancelada; se conserva la imagen.")
        else cargar { contentResolver.openInputStream(uri) ?: error("No se puede abrir") }
    }
    // Devuelve una miniatura, no una fotografía a resolución completa.
    private val foto = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap == null) mensaje("Cámara cancelada o sin imagen.")
        else tarea {
            aceptarOriginal(bitmap)
            "Miniatura de cámara recibida. Comprueba sus dimensiones reales."
        }
    }
    private val guardarPng = registerForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        if (uri == null) mensaje("Guardado cancelado.") else exportar(uri, false)
    }
    private val guardarJpg = registerForActivityResult(ActivityResultContracts.CreateDocument("image/jpeg")) { uri ->
        if (uri == null) mensaje("Guardado cancelado.") else exportar(uri, true)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_imagen)

        // H3: COGER LA LINEA Y PONERLA EN EL TITULO
        idLinea = intent.getIntExtra(EXTRA_ID, -1)
        val codigo = intent.getStringExtra(EXTRA_CODIGO) ?: ""
        findViewById<TextView>(R.id.titulo).text = "Foto de la parada · línea " + codigo

        // H3: BOTON VOLVER AL DETALLE
        findViewById<Button>(R.id.volver).setOnClickListener { finish() }

        vista = findViewById(R.id.imagen)
        estado = findViewById(R.id.estado)
        datos = findViewById(R.id.datos)
        findViewById<Button>(R.id.ejemplo).setOnClickListener { cargar { resources.openRawResource(R.raw.patron) } }
        findViewById<Button>(R.id.elegir).setOnClickListener {
            try { elegir.launch("image/*") } catch (e: Exception) { mensaje("No hay selector: usa Imagen de ejemplo.") }
        }
        findViewById<Button>(R.id.camara).setOnClickListener {
            try { foto.launch(null) } catch (e: Exception) { mensaje("No hay cámara disponible. Usa Imagen de ejemplo.") }
        }
        findViewById<Button>(R.id.fallo).setOnClickListener { cargar { resources.openRawResource(R.raw.no_es_imagen) } }
        findViewById<Button>(R.id.reducir).setOnClickListener { transformar { BitmapTools.reducir(it) } }
        findViewById<Button>(R.id.gris).setOnClickListener { transformar { BitmapTools.gris(it) } }
        findViewById<Button>(R.id.restaurar).setOnClickListener {
            tarea {
                resultado = original ?: error("Primero carga una imagen.")
                persistirResultado()
                "Original restaurado."
            }
        }
        // H3: NOMBRE DEL ARCHIVO CON LA LINEA
        findViewById<Button>(R.id.png).setOnClickListener { if (hayImagen()) guardarPng.launch("parada_linea_" + idLinea + ".png") }
        findViewById<Button>(R.id.jpg).setOnClickListener { if (hayImagen()) guardarJpg.launch("parada_linea_" + idLinea + ".jpg") }
        if (origenFile.exists() && resultadoFile.exists()) tarea {
            original = BitmapFactory.decodeFile(origenFile.path)
            resultado = BitmapFactory.decodeFile(resultadoFile.path)
            "Se recupera la última imagen guardada internamente."
        }
    }

    private fun hayImagen(): Boolean {
        if (resultado == null) { mensaje("Primero carga una imagen."); return false }
        return true
    }

    private fun cargar(abrir: () -> InputStream) {
        tarea {
            // Límite docente: evita leer sin control un archivo enorme.
            val bytes = abrir().use { input ->
                val out = ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                var total = 0
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    total += n
                    require(total <= 15 * 1024 * 1024) { "Máximo de entrada: 15 MiB." }
                    out.write(buffer, 0, n)
                }
                out.toByteArray()
            }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            require(bounds.outWidth > 0 && bounds.outHeight > 0) { "El archivo no contiene una imagen válida." }
            val options = BitmapFactory.Options().apply { inSampleSize = 1 }
            while (maxOf(bounds.outWidth, bounds.outHeight) / options.inSampleSize > 1600) {
                options.inSampleSize *= 2
            }
            val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
                ?: error("Formato no admitido.")
            val orientada = orientar(decoded, bytes)
            aceptarOriginal(orientada)
            "Entrada: " + bounds.outWidth + " × " + bounds.outHeight + " px, " +
                    bytes.size + " bytes. Se trabaja con copia limitada en memoria."
        }
    }

    private fun orientar(b: Bitmap, bytes: ByteArray): Bitmap {
        val orientation = try {
            ExifInterface(ByteArrayInputStream(bytes)).getAttributeInt(
                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        } catch (_: Exception) { ExifInterface.ORIENTATION_NORMAL }
        val m = Matrix()
        when (orientation) {
            2 -> m.setScale(-1f, 1f)
            3 -> m.setRotate(180f)
            4 -> m.setScale(1f, -1f)
            5 -> { m.setRotate(90f); m.postScale(-1f, 1f) }
            6 -> m.setRotate(90f)
            7 -> { m.setRotate(-90f); m.postScale(-1f, 1f) }
            8 -> m.setRotate(-90f)
        }
        return Bitmap.createBitmap(b, 0, 0, b.width, b.height, m, true)
    }

    private fun aceptarOriginal(b: Bitmap) {
        original = b
        resultado = b
        origenFile.outputStream().use { check(b.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        persistirResultado()
    }

    private fun persistirResultado() {
        val b = resultado ?: error("Sin resultado")
        resultadoFile.outputStream().use { check(b.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    private fun transformar(operacion: (Bitmap) -> Bitmap) {
        tarea {
            val actual = resultado ?: error("Primero carga una imagen.")
            resultado = operacion(actual)
            persistirResultado()
            "Transformación aplicada por código."
        }
    }

    private fun exportar(uri: Uri, jpeg: Boolean) {
        tarea {
            val b = resultado ?: error("La imagen no está disponible: vuelve a cargarla.")
            val salida = if (jpeg) BitmapTools.fondoBlanco(b) else b
            val formato = if (jpeg) Bitmap.CompressFormat.JPEG else Bitmap.CompressFormat.PNG
            val bytes = ByteArrayOutputStream().use { out ->
                check(salida.compress(formato, BitmapTools.CALIDAD_JPEG, out)) { "No se pudo codificar." }
                out.toByteArray()
            }
            contentResolver.openOutputStream(uri, "wt")?.use { it.write(bytes) }
                ?: error("No se puede escribir en el destino.")
            "Guardado " + (if (jpeg) "JPEG" else "PNG") + ": " + bytes.size +
                    " bytes; " + salida.width + " × " + salida.height + " px."
        }
    }

    // Infraestructura: no tienes que escribirla desde cero en esta práctica.
    private fun tarea(bloque: () -> String) {
        if (ocupado) return
        ocupado = true
        botones(false)
        mensaje("Procesando…")
        worker.execute {
            val texto = try { bloque() }
            catch (e: Exception) { "Error controlado: " + (e.message ?: "operación no disponible") }
            runOnUiThread {
                if (!isDestroyed) {
                    resultado?.let {
                        vista.setImageBitmap(it)
                        datos.text = "Copia de trabajo: " + it.width + " × " + it.height +
                                " px. Memoria ARGB aproximada: " + (it.width.toLong()*it.height*4) + " bytes."
                    }
                    ocupado = false
                    botones(true)
                    mensaje(texto)
                }
            }
        }
    }
    private fun botones(enabled: Boolean) {
        for (id in intArrayOf(R.id.ejemplo,R.id.elegir,R.id.camara,R.id.fallo,R.id.reducir,
            R.id.gris,R.id.restaurar,R.id.png,R.id.jpg)) findViewById<Button>(id).isEnabled = enabled
    }
    private fun mensaje(s: String) { estado.text = s }
    override fun onDestroy() {
        super.onDestroy()
        worker.shutdown() // deja terminar la escritura en curso; no se envían nuevas tareas
    }
}