package com.example.act2_ud1

// H3: COPIADO DEL LABORATORIO UT4.2 (MainActivity.kt) Y ADAPTADO A TUPESA.
// LOS CAMBIOS PROPIOS LLEVAN EL COMENTARIO "H3:"

import android.media.*
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.activity.ComponentActivity

class ReproductorActivity : ComponentActivity() {
    // H3: ETIQUETA PARA RECIBIR EL CODIGO DE LA LINEA DESDE EL DETALLE
    companion object {
        const val EXTRA_CODIGO = "extra_codigo_linea"
    }

    // Son estados de nuestra interfaz, no sustituyen el diagrama interno de MediaPlayer.
    private enum class Estado { VACIO, CARGANDO, LISTO, REPRODUCIENDO, PAUSADO, FINALIZADO, ERROR }
    private var audio: MediaPlayer? = null
    private lateinit var video: VideoView
    private lateinit var textoAudio: TextView
    private lateinit var textoVideo: TextView
    private lateinit var registro: TextView
    private var ea = Estado.VACIO
    private var ev = Estado.VACIO
    private var posicionAudio = 0
    private var posicionVideo = 0
    private var focoConcedido = false
    private lateinit var manager: AudioManager
    private lateinit var foco: AudioFocusRequest
    private val valido get() = setOf(Estado.LISTO,Estado.REPRODUCIENDO,Estado.PAUSADO,Estado.FINALIZADO)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reproductor)

        // H3: PONER LA LINEA EN EL TITULO Y BOTON VOLVER
        val codigo = intent.getStringExtra(EXTRA_CODIGO) ?: ""
        findViewById<TextView>(R.id.titulo).text = "Avisos de la línea " + codigo
        findViewById<Button>(R.id.volver).setOnClickListener { finish() }

        video = findViewById(R.id.video)
        textoAudio = findViewById(R.id.estadoAudio)
        textoVideo = findViewById(R.id.estadoVideo)
        registro = findViewById(R.id.registro)
        posicionAudio = savedInstanceState?.getInt("audioPos") ?: 0
        posicionVideo = savedInstanceState?.getInt("videoPos") ?: 0
        manager = getSystemService(AUDIO_SERVICE) as AudioManager
        foco = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            .setOnAudioFocusChangeListener { cambio ->
                if (cambio != AudioManager.AUDIOFOCUS_GAIN) {
                    focoConcedido = false
                    pausarAudio(); pausarVideo()
                    evento("Pérdida de foco: se pausa; pulsa Reproducir para continuar.")
                }
            }.build()
        click(R.id.cargarAudio) { cargarAudio(false) }
        click(R.id.playAudio) { reproducirAudio() }
        click(R.id.pausaAudio) { pausarAudio() }
        click(R.id.reinicioAudio) {
            posicionAudio = 0
            if (ea in valido) { audio?.seekTo(0); pausarAudio(); estadoAudio(Estado.PAUSADO) }
            else cargarAudio(false)
        }
        click(R.id.errorAudio) { cargarAudio(true) }
        click(R.id.cargarVideo) { cargarVideo(false) }
        click(R.id.playVideo) { reproducirVideo() }
        click(R.id.pausaVideo) { pausarVideo() }
        click(R.id.reinicioVideo) {
            posicionVideo = 0
            if (ev in valido) { video.seekTo(0); pausarVideo(); estadoVideo(Estado.PAUSADO) }
            else cargarVideo(false)
        }
        click(R.id.errorVideo) { cargarVideo(true) }
        evento("Carga un medio. Al regresar de segundo plano, pulsa Cargar y después Reproducir.")
        actualizarBotones()
    }

    private fun click(id: Int, action: () -> Unit) {
        findViewById<Button>(id).setOnClickListener { action() }
    }

    private fun cargarAudio(invalido: Boolean) {
        liberarAudio()
        estadoAudio(Estado.CARGANDO)
        val player = MediaPlayer()
        audio = player
        try {
            player.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            val id = if (invalido) R.raw.audio_invalido else R.raw.tono
            resources.openRawResourceFd(id).use { fd ->
                player.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
            }
            player.setOnPreparedListener {
                if (audio === it) {
                    it.seekTo(posicionAudio.coerceAtMost(it.duration))
                    estadoAudio(Estado.LISTO)
                    evento("Audio preparado. Pulsa Reproducir.")
                }
            }
            player.setOnCompletionListener {
                posicionAudio = 0
                estadoAudio(Estado.FINALIZADO)
                evento("Audio finalizado.")
            }
            player.setOnErrorListener { _, what, extra ->
                liberarAudio()
                estadoAudio(Estado.ERROR)
                evento("Audio no válido (código " + what + "/" + extra + "). Carga el audio correcto.")
                true // El error ya ha sido comunicado al usuario.
            }
            player.prepareAsync()
        } catch (e: Exception) {
            liberarAudio()
            estadoAudio(Estado.ERROR)
            evento("No se pudo abrir el audio: " + e.javaClass.simpleName)
        }
    }

    private fun reproducirAudio() {
        if (ea !in valido || !pedirFoco()) return
        pausarVideo()
        try {
            if (ea == Estado.FINALIZADO) audio?.seekTo(0)
            audio?.start()
            estadoAudio(Estado.REPRODUCIENDO)
            Feedback.animar(findViewById(R.id.titulo))
            evento("Audio en reproducción.")
        } catch (e: IllegalStateException) {
            liberarAudio(); estadoAudio(Estado.ERROR); evento("Estado de audio no válido. Recarga.")
        }
    }
    private fun pausarAudio() {
        if (ea == Estado.REPRODUCIENDO) {
            try {
                audio?.pause()
                posicionAudio = audio?.currentPosition ?: 0
                estadoAudio(Estado.PAUSADO)
                evento("Audio pausado.")
            } catch (_: IllegalStateException) {
                liberarAudio(); estadoAudio(Estado.ERROR)
            }
        }
    }

    private fun cargarVideo(invalido: Boolean) {
        video.stopPlayback()
        estadoVideo(Estado.CARGANDO)
        video.setOnPreparedListener { player ->
            player.isLooping = false
            video.seekTo(posicionVideo.coerceAtMost(player.duration))
            estadoVideo(Estado.LISTO)
            evento("Vídeo preparado. Pulsa Reproducir.")
        }
        video.setOnCompletionListener {
            posicionVideo = 0
            estadoVideo(Estado.FINALIZADO)
            evento("Vídeo finalizado.")
        }
        video.setOnErrorListener { _, what, extra ->
            estadoVideo(Estado.ERROR)
            video.stopPlayback()
            evento("Vídeo no válido (código " + what + "/" + extra + "). Carga el vídeo correcto.")
            true
        }
        try {
            val id = if (invalido) R.raw.video_invalido else R.raw.clip
            video.setVideoURI(Uri.parse("android.resource://" + packageName + "/" + id))
        } catch (e: Exception) {
            estadoVideo(Estado.ERROR)
            evento("No se pudo abrir el vídeo: " + e.javaClass.simpleName)
        }
    }
    private fun reproducirVideo() {
        if (ev !in valido || !pedirFoco()) return
        pausarAudio()
        if (ev == Estado.FINALIZADO) video.seekTo(0)
        video.start()
        estadoVideo(Estado.REPRODUCIENDO)
        Feedback.animar(findViewById(R.id.titulo))
        evento("Vídeo en reproducción.")
    }
    private fun pausarVideo() {
        if (ev == Estado.REPRODUCIENDO) {
            video.pause()
            posicionVideo = video.currentPosition
            estadoVideo(Estado.PAUSADO)
            evento("Vídeo pausado.")
        }
    }

    private fun pedirFoco(): Boolean {
        if (!focoConcedido) focoConcedido = manager.requestAudioFocus(foco) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        if (!focoConcedido) evento("No hay foco de audio disponible; inténtalo de nuevo.")
        return focoConcedido
    }
    private fun estadoAudio(s: Estado) { ea = s; textoAudio.text = "Audio: " + s.name; actualizarBotones() }
    private fun estadoVideo(s: Estado) { ev = s; textoVideo.text = "Vídeo: " + s.name; actualizarBotones() }
    private fun actualizarBotones() {
        findViewById<Button>(R.id.playAudio).isEnabled = ea in valido
        findViewById<Button>(R.id.pausaAudio).isEnabled = ea == Estado.REPRODUCIENDO
        findViewById<Button>(R.id.playVideo).isEnabled = ev in valido
        findViewById<Button>(R.id.pausaVideo).isEnabled = ev == Estado.REPRODUCIENDO
        findViewById<Button>(R.id.reinicioAudio).isEnabled = ea != Estado.CARGANDO
        findViewById<Button>(R.id.reinicioVideo).isEnabled = ev != Estado.CARGANDO
    }
    private fun evento(s: String) {
        registro.text = (s + "\n" + registro.text.toString()).take(1400)
    }
    private fun guardarPosiciones() {
        if (ea in valido) posicionAudio = try { audio?.currentPosition ?: posicionAudio } catch (_: Exception) { posicionAudio }
        if (ev in valido) posicionVideo = video.currentPosition
    }
    override fun onSaveInstanceState(outState: Bundle) {
        guardarPosiciones()
        outState.putInt("audioPos", posicionAudio)
        outState.putInt("videoPos", posicionVideo)
        super.onSaveInstanceState(outState)
    }
    override fun onPause() {
        super.onPause()
        pausarAudio(); pausarVideo() // No continúa sonando cuando abandonas la pantalla.
    }
    override fun onStop() {
        guardarPosiciones()
        liberarAudio()
        video.stopPlayback()
        estadoAudio(Estado.VACIO); estadoVideo(Estado.VACIO)
        Feedback.cancelar(findViewById(R.id.titulo))
        manager.abandonAudioFocusRequest(foco)
        focoConcedido = false
        evento("Recursos liberados. Para volver: Cargar → Reproducir.")
        super.onStop()
    }
    private fun liberarAudio() {
        audio?.apply {
            setOnPreparedListener(null); setOnCompletionListener(null); setOnErrorListener(null)
            release()
        }
        audio = null
    }
}