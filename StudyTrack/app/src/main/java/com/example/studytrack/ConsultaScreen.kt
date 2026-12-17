package com.example.studytrack

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// esMio = lo escribió el alumno
data class Mensaje(val texto: String, val esMio: Boolean, val hora: String)

fun horaActual(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

// Cada cuánto se revisa si llegaron mensajes nuevos
const val REFRESCO_MS = 5_000L

@Composable
fun ConsultaScreen(
    indiceAsignatura: Int,
    indiceUnidad: Int,
    indiceMaterial: Int,
    onVolver: () -> Unit
) {
    val asignatura = asignaturas.getOrNull(indiceAsignatura)
    val unidad = asignatura?.unidades?.getOrNull(indiceUnidad)
    val material = unidad?.materiales?.getOrNull(indiceMaterial)
    if (asignatura == null || unidad == null || material == null) {
        MaterialNoDisponible(onVolver)
        return
    }

    val mensajes = remember { mutableStateListOf<Mensaje>() }
    var cargando by remember { mutableStateOf(true) }
    var sinConexion by remember { mutableStateOf(false) }
    var texto by remember { mutableStateOf("") }
    var enviando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    val estadoLista = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Carga la conversación y la revisa cada 5 segundos (para ver la respuesta del docente)
    LaunchedEffect(indiceAsignatura, indiceUnidad, indiceMaterial) {
        while (true) {
            val nuevos = Servidor.conversacion(Sesion.alumnoId, asignatura.codigo, indiceUnidad, indiceMaterial)
            cargando = false
            sinConexion = nuevos == null
            if (nuevos != null && nuevos != mensajes.toList()) {
                mensajes.clear()
                mensajes.addAll(nuevos)
                if (mensajes.isNotEmpty()) estadoLista.animateScrollToItem(mensajes.size)
            }
            delay(REFRESCO_MS)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        BarraSuperior("Consulta al docente", onVolver)

        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .weight(1f)
        ) {
            TarjetaMaterial(material, unidad)

            Text(
                "${asignatura.nombre} · ${unidad.nombre}",
                fontSize = 11.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 8.dp)
            )

            if (sinConexion) AvisoSinConexion()

            LazyColumn(
                state = estadoLista,
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 8.dp)
            ) {
                if (cargando) {
                    item { TextoCentrado("Cargando mensajes...") }
                } else if (mensajes.isEmpty() && !sinConexion) {
                    item {
                        TextoCentrado("Aún no has escrito sobre este material.\nEscribe tu duda sobre \"${material.titulo}\" y el docente te responderá.")
                    }
                }

                items(mensajes) { m -> Burbuja(m, aLaDerecha = m.esMio, colorFondo = if (m.esMio) VerdeClaro else Color.White) }

                // Si el último mensaje es del alumno, el docente todavía no responde
                if (mensajes.isNotEmpty() && mensajes.last().esMio) {
                    item {
                        Text(
                            "Esperando respuesta del docente…",
                            fontSize = 12.sp,
                            fontStyle = FontStyle.Italic,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }

        if (error.isNotEmpty()) {
            Text(error, color = Color(0xFFC62828), fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp))
        }

        CajaEscribir(
            texto = texto,
            onTexto = { texto = it; error = "" },
            placeholder = "Escribe tu mensaje...",
            enviando = enviando
        ) {
            if (texto.isBlank() || enviando) return@CajaEscribir
            enviando = true
            scope.launch {
                Servidor.enviarMensaje(
                    Sesion.alumnoId, asignatura.codigo, indiceUnidad, indiceMaterial, texto, deDocente = false
                ).onSuccess {
                    mensajes.add(it)
                    texto = ""
                    estadoLista.animateScrollToItem(mensajes.size)
                }.onFailure {
                    error = it.message ?: "No se pudo enviar"
                }
                enviando = false
            }
        }
    }
}

// ---------- Piezas compartidas por los chats del alumno y del docente ----------

@Composable
fun Burbuja(m: Mensaje, aLaDerecha: Boolean, colorFondo: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (aLaDerecha) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 260.dp)
                .background(colorFondo, RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            Text(m.texto, fontSize = 13.sp)
            Text(m.hora, fontSize = 10.sp, color = Color.Gray)
        }
    }
}

@Composable
fun CajaEscribir(
    texto: String,
    onTexto: (String) -> Unit,
    placeholder: String,
    enviando: Boolean,
    onEnviar: () -> Unit
) {
    Row(
        modifier = Modifier.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = texto,
            onValueChange = onTexto,
            placeholder = { Text(placeholder) },
            modifier = Modifier.weight(1f),
            shape = CircleShape,
            enabled = !enviando
        )
        Spacer(Modifier.width(8.dp))
        IconButton(
            onClick = onEnviar,
            modifier = Modifier
                .size(48.dp)
                .background(Verde, CircleShape)
        ) {
            if (enviando) {
                CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar", tint = Color.White)
            }
        }
    }
}

@Composable
fun TextoCentrado(texto: String) {
    Text(
        texto,
        fontSize = 13.sp,
        color = Color.Gray,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp)
    )
}

@Composable
fun AvisoSinConexion() {
    Text(
        "Sin conexión con el servidor. Reintentando…",
        fontSize = 12.sp,
        color = Naranja,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .background(Naranja.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
            .padding(8.dp)
    )
}

// Por si se abre una conversación de un material que aún no se cargó
@Composable
fun MaterialNoDisponible(onVolver: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        BarraSuperior("Material", onVolver)
        TextoCentrado("Este material no está disponible en este momento.\nVuelve a iniciar sesión con internet.")
    }
}