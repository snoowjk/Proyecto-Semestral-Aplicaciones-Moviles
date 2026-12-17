package com.example.studytrack

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as ColorAndroid
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import kotlinx.coroutines.launch
import java.io.File

// Archivos descargados: quedan en la memoria interna de la app (carpeta "materiales")
object Descargas {

    fun archivoDe(contexto: Context, material: Material): File? {
        val id = material.idServidor ?: return null
        val nombre = (material.nombreArchivo ?: "archivo").replace(Regex("[^A-Za-z0-9._-]"), "_")
        return File(File(contexto.filesDir, "materiales"), "${id}_$nombre")
    }

    fun estaDescargado(contexto: Context, material: Material): Boolean =
        archivoDe(contexto, material)?.exists() == true

    fun esPdf(material: Material): Boolean =
        material.nombreArchivo?.lowercase()?.endsWith(".pdf") == true

    // Abre el archivo con otra app del celular (PPTX, video...)
    fun abrirConOtraApp(contexto: Context, archivo: File) {
        val uri = FileProvider.getUriForFile(contexto, "${contexto.packageName}.archivos", archivo)
        val extension = archivo.extension.lowercase()
        val tipo = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension) ?: "*/*"
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, tipo)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            contexto.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(contexto, "No hay una app para abrir este tipo de archivo", Toast.LENGTH_LONG).show()
        }
    }
}

// Botón para la pantalla de detalle del material.
// Descarga el archivo y después lo abre aunque no haya internet.
@Composable
fun BotonDescarga(material: Material) {
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()
    var descargado by remember(material) { mutableStateOf(Descargas.estaDescargado(contexto, material)) }
    var descargando by remember { mutableStateOf(false) }
    var verPdf by remember { mutableStateOf(false) }

    // Los materiales de ejemplo no tienen archivo real
    if (material.idServidor == null) {
        OutlinedButton(
            onClick = {
                Toast.makeText(contexto, "Para una futura actualización", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Download, contentDescription = null, tint = Verde)
            Spacer(Modifier.width(8.dp))
            Text("Descargar para ver sin internet", color = Verde)
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (!descargado) {
            Button(
                onClick = {
                    if (descargando) return@Button
                    descargando = true
                    scope.launch {
                        val error = Servidor.descargarMaterial(contexto, material)
                        descargando = false
                        if (error == null) {
                            descargado = true
                            Toast.makeText(contexto, "Descargado. Ya puedes verlo sin internet", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(contexto, error, Toast.LENGTH_LONG).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Verde)
            ) {
                if (descargando) {
                    CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Descargando...")
                } else {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Descargar para ver sin internet")
                }
            }
        } else {
            Button(
                onClick = {
                    val archivo = Descargas.archivoDe(contexto, material) ?: return@Button
                    if (Descargas.esPdf(material)) verPdf = true
                    else Descargas.abrirConOtraApp(contexto, archivo)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Verde)
            ) {
                Icon(Icons.Default.FolderOpen, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Abrir material")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.OfflinePin, contentDescription = null, tint = Verde, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Disponible sin conexión", fontSize = 12.sp, color = Verde)
            }
        }
    }

    if (verPdf) {
        Descargas.archivoDe(contexto, material)?.let { archivo ->
            VisorPdf(material.titulo, archivo) { verPdf = false }
        }
    }
}

// Visor de PDF dentro de la app (no necesita internet ni otra app)
@Composable
private fun VisorPdf(titulo: String, archivo: File, onCerrar: () -> Unit) {
    val contexto = LocalContext.current

    // Abre el PDF una vez y lo cierra al salir
    val renderer = remember(archivo) {
        try {
            PdfRenderer(ParcelFileDescriptor.open(archivo, ParcelFileDescriptor.MODE_READ_ONLY))
        } catch (e: Exception) {
            null
        }
    }
    DisposableEffect(renderer) {
        onDispose { renderer?.close() }
    }

    if (renderer == null) {
        LaunchedEffect(Unit) {
            Toast.makeText(contexto, "No se pudo abrir el PDF", Toast.LENGTH_LONG).show()
            onCerrar()
        }
        return
    }

    Dialog(onDismissRequest = onCerrar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Fondo)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onCerrar) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar")
                }
                Text(titulo, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(renderer.pageCount) { indice ->
                    val pagina = remember(indice) { renderizarPagina(renderer, indice) }
                    if (pagina != null) {
                        Image(
                            bitmap = pagina.asImageBitmap(),
                            contentDescription = "Página ${indice + 1}",
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White),
                            contentScale = ContentScale.FillWidth
                        )
                    }
                }
            }
        }
    }
}

// Dibuja una página del PDF en una imagen
private fun renderizarPagina(renderer: PdfRenderer, indice: Int): Bitmap? = try {
    renderer.openPage(indice).use { pagina ->
        val ancho = 1080
        val alto = (ancho.toFloat() * pagina.height / pagina.width).toInt().coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(ancho, alto, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(ColorAndroid.WHITE)
        pagina.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        bitmap
    }
} catch (e: Exception) {
    null
}