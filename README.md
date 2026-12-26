# TUPESA · Hito 3 PMDM

App Android de **líneas de autobús interurbano de Sevilla**. En el Hito 3 cada línea tiene una **foto de su parada**, que se procesa en la app (reducir, gris y guardar en PNG o JPEG), y una pantalla de **avisos de audio y vídeo** con una animación de confirmación. Las dos se abren desde el detalle de la línea.

- **Alumna:** Nerea García Vergara
- **Módulo:** Programación Multimedia y Dispositivos Móviles (PMDM) · UT4 · Hito 3 · Curso 2026/2027
- **Versión de la app:** 3.0 (versionCode 3)

---

## 1. Qué hace la app

| Función | Dónde está | Criterio |
| --- | --- | --- |
| Botones «Foto de la parada» y «Avisos de audio y vídeo» en el detalle | `DetalleActivity` | — |
| Cargar imagen: ejemplo, selector o miniatura de cámara; cancelar conserva la imagen | `ImagenActivity` (`cargar`) | RA3.b |
| Reducir sin deformar (lado máximo 400 px) y escala de grises | `BitmapTools` (`reducir`, `gris`) | RA3.d |
| Convertir y guardar en PNG o JPEG con `compress` | `ImagenActivity` (`exportar`), `BitmapTools.fondoBlanco` | RA3.b, RA3.c |
| Foto procesada de cada línea en su ficha | `DetalleActivity` (`mostrarFoto`) | RA3.b |
| Audio (`MediaPlayer`) y vídeo (`VideoView`) con estados, final y error | `ReproductorActivity` | RA3.e, RA3.g |
| Animación del título al reproducir (alpha 0,55 y escala 0,95, 180 ms) | `Feedback` | RA3.f |
| Pausa en `onPause`, liberación en `onStop`, posición guardada al girar, foco de audio | `ReproductorActivity` | RA3.g |

Del Hito 2 se mantienen el listado, el detalle, el formulario, la persistencia, el orden de la lista, la consulta al Consorcio y la parada más cercana.

---

## 2. Versiones utilizadas

| Herramienta | Versión |
| --- | --- |
| Android Studio | Rabbit 1 · 2026.2.1 |
| Lenguaje | Kotlin |
| Gradle (Wrapper) | 9.6.0 |
| Android Gradle Plugin (AGP) | 9.4.1 |
| compileSdk / targetSdk | 37 |
| minSdk | **26** (Android 8.0) |
| Emulador de pruebas | Medium Phone · API 37.0 |

El `minSdk` sube de 24 a 26 porque el reproductor usa `AudioFocusRequest`, que existe desde Android 8.0. No se ha añadido ninguna librería nueva: la imagen usa `Bitmap`/`Canvas` y el reproductor `MediaPlayer`/`VideoView`, que vienen con Android.

---

## 3. Estructura de la entrega

```
Garcia_Nerea_H3/
├── README.md          ← este archivo
├── app/               ← proyecto de Android Studio
├── documentacion/     ← HITO_3_NGV.docx, README.txt y los 4 CSV
└── evidencias/        ← capturas de las pruebas (P00 a P20)
```

La entrega **no** incluye `.gradle`, `build`, `.idea` ni `local.properties`. Sí incluye el **Gradle Wrapper**.

---

## 4. Cómo abrir y ejecutar el proyecto

1. Abre Android Studio → **File → Open**.
2. Selecciona la carpeta **`app`** (la que contiene `settings.gradle.kts` y `gradlew`).
3. Espera a que termine el **Gradle Sync** y pulsa ▶️ **Run** con un emulador API 26 o superior.

### Recorrido multimedia
1. **Ver líneas** → toca una línea → **Detalle**.
2. **📷 Foto de la parada** → *Imagen de ejemplo* → *Reducir a 400 px* → *Escala de grises* → *Guardar PNG* / *Guardar JPEG* → *Volver al detalle*. La foto sale en la ficha.
3. **🔊 Avisos de audio y vídeo** → *Cargar aviso sonoro* → *Reproducir* / *Pausar*; *Cargar vídeo de demostración* → *Reproducir vídeo*.
4. Errores: *Probar imagen no válida*, *Probar aviso incorrecto* y *Probar vídeo incorrecto*. Para volver al flujo normal, se carga el archivo bueno.

---

## 5. Código reutilizado

| De dónde | Qué | Nombre en TUPESA |
| --- | --- | --- |
| Laboratorio **UT4.1** | `MainActivity.kt` y `activity_main.xml` | `ImagenActivity.kt` y `activity_imagen.xml` |
| Laboratorio **UT4.1** | `BitmapTools.kt`, `patron.png`, `no_es_imagen.png` | Igual |
| Laboratorio **UT4.2** | `MainActivity.kt` y `activity_main.xml` | `ReproductorActivity.kt` y `activity_reproductor.xml` |
| Laboratorio **UT4.2** | `Feedback.kt`, `tono.wav`, `clip.mp4`, `audio_invalido.mp3`, `video_invalido.mp4` | Igual |

En los archivos copiados, los cambios propios llevan el comentario `H3:`. El detalle completo está en `documentacion/README.txt`.

---

## 6. Recursos y licencias

Todos los recursos son del paquete de la UT4: generados por ordenador y de reutilización educativa autorizada. No hay canciones ni vídeos descargados de internet. El detalle está en `documentacion/catalogo_recursos.csv`.

---

## 7. Pruebas e incidencias

- **Pruebas:** en `documentacion/pruebas.csv` y en el apartado 9 de `HITO_3_NGV.docx`. Las capturas están en `evidencias/`.
- **Incidencia I1:** al copiar `ImagenActivity` se quedó `setContentView(R.layout.activity_main)`. Como ese layout existe en TUPESA, no daba error al compilar, pero habría cargado la pantalla de la lista. Se corrigió a `R.layout.activity_imagen`.
- **No realizado:** medir los bytes del JPEG, las calidades 40 y 95, la variante de 300 px y las capturas de la animación y de salir con Inicio.

---

## 8. Ayudas utilizadas

Material de la profesora (UT4.0, UT4.1, UT4.2 y plantillas del H3). He usado Claude (IA) para planificar la integración, adaptar el código de los laboratorios y preparar la documentación. Las pruebas las he hecho yo en el emulador.

---

## 9. Historial (commits)

| Commit | Contenido |
| --- | --- |
| H3 · 1 | Imagen (`ImagenActivity`, `BitmapTools`) y reproductor (`ReproductorActivity`, `Feedback`) integrados en el detalle |
| H3 · 2 | Documentación (Word, README, CSV) y evidencias de las pruebas |
| H3 · 3 | CSV de pruebas y recursos corregidos |
| H3 · 4 | Documentación final e incidencia I1 |

El historial del Hito 2 se conserva en el mismo repositorio.

Repositorio: https://github.com/lcfxr/HITO3_PMM
