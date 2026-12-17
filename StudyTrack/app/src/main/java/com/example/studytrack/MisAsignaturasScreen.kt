package com.example.studytrack

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

@Composable
fun MisAsignaturasScreen(
    onClickAsignatura: (Int) -> Unit,                  // índice de la asignatura en la lista
    onClickMaterial: (Int, Int, Int) -> Unit = { _, _, _ -> }   // asignatura, unidad, material
) {
    // Índices de las asignaturas en las que está matriculado el alumno (consulta con JOIN)
    val misIndices = remember {
        Repositorio.asignaturasDelAlumno().mapNotNull { fila ->
            asignaturas.indexOfFirst { it.codigo == fila.codigo }.takeIf { it >= 0 }
        }
    }
    val mias = misIndices.map { asignaturas[it] }
    val general = if (mias.isEmpty()) 0f else mias.map { it.progreso }.average().toFloat()

    // Materiales de todas mis asignaturas
    val todosLosMateriales = mias.flatMap { a -> a.unidades.flatMap { it.materiales } }
    val revisados = todosLosMateriales.count { it.revisado }
    val pendientes = todosLosMateriales.size - revisados

    // Qué lista se está mostrando: "Revisados", "Pendientes" o ninguna
    var filtro by remember { mutableStateOf<String?>(null) }

    // Datos del alumno
    val nombreCompleto = Sesion.nombre.trim()
    val primerNombre = nombreCompleto.substringBefore(" ")
    val iniciales = nombreCompleto.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

    // Saludo según la hora del día
    val hora = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val saludo = when {
        hora < 12 -> "Buenos días"
        hora < 20 -> "Buenas tardes"
        else -> "Buenas noches"
    }

    // Mensaje según el avance
    val mensaje = when {
        general < 0.3f -> "Estás comenzando, ¡ánimo!"
        general < 0.7f -> "¡Vas por buen camino!"
        else -> "¡Excelente avance!"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {

        // ---------- CABECERA CON DEGRADADO ----------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(Brush.verticalGradient(listOf(Verde, Color(0xFF0B5A43))))
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(saludo, fontSize = 13.sp, color = Color.White.copy(alpha = 0.85f))
                    Text(primerNombre, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Continúa tu formación", fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
                }

                // Avatar con iniciales
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White.copy(alpha = 0.22f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(iniciales, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            Spacer(Modifier.height(20.dp))

            // Tarjeta de progreso general con círculo
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { general },
                            modifier = Modifier.size(76.dp),
                            color = Verde,
                            trackColor = VerdeClaro,
                            strokeWidth = 8.dp
                        )
                        Text(
                            "${(general * 100).toInt()}%",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Verde
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text("Progreso general", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(mensaje, fontSize = 12.sp, color = Color.Gray)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "${mias.size} asignaturas",
                            fontSize = 11.sp,
                            color = Verde,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .background(VerdeClaro, CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // ---------- LISTA DE ASIGNATURAS ----------
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Mis asignaturas", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
                Text("${mias.size} en curso", fontSize = 12.sp, color = Color.Gray)
            }

            misIndices.forEach { indice ->
                val a = asignaturas[indice]
                val avance = a.progreso

                Card(
                    onClick = { onClickAsignatura(indice) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconoCuadrado(a.color, a.icono, 52.dp)
                        Spacer(Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(a.nombre, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text(a.codigo, fontSize = 12.sp, color = Color.Gray)
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LinearProgressIndicator(
                                    progress = { avance },
                                    color = a.color,
                                    trackColor = GrisClaro,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(7.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "${(avance * 100).toInt()}%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = a.color,
                                    modifier = Modifier
                                        .background(a.color.copy(alpha = 0.12f), CircleShape)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.Gray
                        )
                    }
                }
            }

            // ---------- TU AVANCE EN MATERIALES ----------
            Spacer(Modifier.height(8.dp))
            Text("Tu avance en materiales", fontWeight = FontWeight.Bold, fontSize = 18.sp)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TarjetaDato(
                    modifier = Modifier.weight(1f),
                    icono = Icons.Default.CheckCircle,
                    color = Verde,
                    numero = revisados.toString(),
                    texto = "Revisados",
                    seleccionada = filtro == "Revisados",
                    onClick = { filtro = if (filtro == "Revisados") null else "Revisados" }
                )
                TarjetaDato(
                    modifier = Modifier.weight(1f),
                    icono = Icons.Default.Schedule,
                    color = Naranja,
                    numero = pendientes.toString(),
                    texto = "Pendientes",
                    seleccionada = filtro == "Pendientes",
                    onClick = { filtro = if (filtro == "Pendientes") null else "Pendientes" }
                )
                TarjetaDato(
                    modifier = Modifier.weight(1f),
                    icono = Icons.Default.ChatBubbleOutline,
                    color = Azul,
                    numero = "2",
                    texto = "Consultas"
                )
            }

            // ---------- LISTA DE REVISADOS O PENDIENTES ----------
            if (filtro != null) {
                val buscoRevisados = filtro == "Revisados"
                val cantidad = if (buscoRevisados) revisados else pendientes

                Text(
                    if (buscoRevisados) "Materiales revisados ($cantidad)" else "Te falta revisar ($cantidad)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (buscoRevisados) Verde else Naranja
                )

                if (cantidad == 0) {
                    Text(
                        if (buscoRevisados) "Aún no has revisado ningún material."
                        else "¡Excelente! No te queda nada pendiente.",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }

                // Por cada asignatura, y dentro de ella por cada unidad, muestra los materiales que coinciden
                misIndices.forEach { indiceAsig ->
                    val a = asignaturas[indiceAsig]
                    val hayAlgo = a.unidades.any { u -> u.materiales.any { it.revisado == buscoRevisados } }

                    if (hayAlgo) {
                        Text(a.nombre, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = a.color)

                        a.unidades.forEachIndexed { indiceUnidad, unidad ->
                            val coinciden = unidad.materiales.withIndex().filter { it.value.revisado == buscoRevisados }

                            if (coinciden.isNotEmpty()) {
                                Text(
                                    "${unidad.nombre} · ${unidad.tema}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.Gray
                                )
                                coinciden.forEach { (indiceMaterial, material) ->
                                    MaterialItem(
                                        material,
                                        onClick = { onClickMaterial(indiceAsig, indiceUnidad, indiceMaterial) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ---------- AVISOS ----------
            Spacer(Modifier.height(8.dp))
            Text("Avisos", fontWeight = FontWeight.Bold, fontSize = 18.sp)

            Aviso(Icons.Default.Notifications, Verde, "Nuevo material publicado", "Seguridad Pública · Unidad 2")
            Aviso(Icons.Default.Event, Naranja, "Evaluación formativa", "Gestión Administrativa · próxima semana")
            Aviso(Icons.Default.ChatBubbleOutline, Azul, "El docente respondió tu consulta", "Seguridad Pública · Marco legal")

            // ---------- CONSEJO DE ESTUDIO ----------
            Spacer(Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = VerdeClaro)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Verde, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Consejo de estudio", fontWeight = FontWeight.Bold, color = Verde)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Estudiar 25 minutos y descansar 5 te ayuda a retener mejor. Marca cada material como revisado para ver tu avance.",
                            fontSize = 13.sp,
                            color = Color.DarkGray
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

// Tarjeta chica con un número grande. Si recibe onClick se puede tocar.
@Composable
private fun TarjetaDato(
    modifier: Modifier,
    icono: ImageVector,
    color: Color,
    numero: String,
    texto: String,
    seleccionada: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    Card(
        onClick = onClick ?: {},
        enabled = onClick != null,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (seleccionada) color.copy(alpha = 0.10f) else Color.White,
            disabledContainerColor = Color.White
        ),
        border = if (seleccionada) BorderStroke(2.dp, color) else null,
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(6.dp))
            Text(numero, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
            Text(texto, fontSize = 11.sp, color = Color.Gray)
        }
    }
}

// Una fila de aviso con ícono de color
@Composable
private fun Aviso(icono: ImageVector, color: Color, titulo: String, detalle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(titulo, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(detalle, fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}