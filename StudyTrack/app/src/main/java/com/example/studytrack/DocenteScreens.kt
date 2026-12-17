package com.example.studytrack

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ---------- INICIO DEL DOCENTE ----------

@Composable
fun DocenteInicioScreen(
    onClickConsulta: (ConsultaDocente) -> Unit,
    onClickAsignatura: (Int) -> Unit
) {
    var consultas by remember { mutableStateOf<List<ConsultaDocente>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var sinConexion by remember { mutableStateOf(false) }

    // Las consultas vienen del servidor y se revisan cada 5 segundos
    LaunchedEffect(Unit) {
        while (true) {
            val nuevas = Servidor.consultasDocente()
            cargando = false
            sinConexion = nuevas == null
            if (nuevas != null) consultas = nuevas
            delay(REFRESCO_MS)
        }
    }

    val sinResponder = consultas.count { it.sinResponder }
    val alumnos = consultas.map { it.alumnoId }.distinct().size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Cabecera con el resumen
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(Brush.verticalGradient(listOf(Verde, Color(0xFF0B5A43))))
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text("Panel docente", fontSize = 13.sp, color = Color.White.copy(alpha = 0.85f))
            Text(Sesion.nombre, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Escuela de Suboficiales · ESUCAR", fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DatoDocente(Modifier.weight(1f), sinResponder.toString(), "Sin responder", Naranja)
                DatoDocente(Modifier.weight(1f), consultas.size.toString(), "Consultas", Verde)
                DatoDocente(Modifier.weight(1f), alumnos.toString(), "Alumnos", Azul)
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (sinConexion) AvisoSinConexion()

            // Aviso de mensajes nuevos
            if (sinResponder > 0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4E0))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Naranja.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = Naranja)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                if (sinResponder == 1) "Te llegó 1 mensaje nuevo" else "Te llegaron $sinResponder mensajes nuevos",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text("Hay consultas de alumnos esperando tu respuesta.", fontSize = 12.sp, color = Color.DarkGray)
                        }
                    }
                }
            }

            // Consultas de los alumnos
            Text("Consultas de alumnos", fontWeight = FontWeight.Bold, fontSize = 18.sp)

            if (cargando) {
                Text("Cargando consultas...", fontSize = 13.sp, color = Color.Gray)
            } else if (consultas.isEmpty() && !sinConexion) {
                Text(
                    "Aún no hay consultas. Cuando un alumno escriba desde un material, aparecerá aquí.",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }

            consultas.forEach { c ->
                val a = asignaturas[c.indiceAsignatura]
                val unidad = a.unidades.getOrNull(c.unidad) ?: return@forEach
                val material = unidad.materiales.getOrNull(c.material) ?: return@forEach

                Card(
                    onClick = { onClickConsulta(c) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconoCuadrado(a.color, a.icono, 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(c.alumno, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(material.titulo, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${a.nombre} · ${unidad.nombre}", fontSize = 11.sp, color = a.color)
                            Text(c.ultimoTexto, fontSize = 12.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                if (c.sinResponder) "Sin responder" else "Respondida",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (c.sinResponder) Naranja else Verde,
                                modifier = Modifier
                                    .background(
                                        if (c.sinResponder) Naranja.copy(alpha = 0.15f) else VerdeClaro,
                                        CircleShape
                                    )
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(c.hora, fontSize = 10.sp, color = Color.Gray)
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
                        }
                    }
                }
            }

            // Asignaturas a cargo (se pueden abrir para ver y eliminar materiales)
            Spacer(Modifier.height(4.dp))
            Text("Mis asignaturas", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            asignaturas.forEachIndexed { i, a ->
                Card(
                    onClick = { onClickAsignatura(i) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconoCuadrado(a.color, a.icono, 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(a.nombre, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("${a.codigo} · ${a.unidades.size} unidades", fontSize = 11.sp, color = Color.Gray)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

// Tarjeta chica con un número
@Composable
private fun DatoDocente(modifier: Modifier, numero: String, texto: String, color: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(numero, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
            Text(texto, fontSize = 11.sp, color = Color.Gray)
        }
    }
}

// ---------- VER CONSULTA Y RESPONDER ----------

@Composable
fun DocenteResponderScreen(
    alumnoId: Int,
    indiceAsignatura: Int,
    indiceUnidad: Int,
    indiceMaterial: Int,
    onVolver: () -> Unit
) {
    val a = asignaturas.getOrNull(indiceAsignatura)
    val unidad = a?.unidades?.getOrNull(indiceUnidad)
    val material = unidad?.materiales?.getOrNull(indiceMaterial)
    if (a == null || unidad == null || material == null) {
        MaterialNoDisponible(onVolver)
        return
    }

    val mensajes = remember { mutableStateListOf<Mensaje>() }
    val alumno = remember { Servidor.nombreAlumno(alumnoId) }
    var cargando by remember { mutableStateOf(true) }
    var sinConexion by remember { mutableStateOf(false) }
    var respuesta by remember { mutableStateOf("") }
    var enviando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    val estadoLista = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Carga la conversación y la revisa cada 5 segundos (por si el alumno escribe otra vez)
    LaunchedEffect(alumnoId, indiceAsignatura, indiceUnidad, indiceMaterial) {
        while (true) {
            val nuevos = Servidor.conversacion(alumnoId, a.codigo, indiceUnidad, indiceMaterial)
            cargando = false
            sinConexion = nuevos == null
            if (nuevos != null && nuevos != mensajes.toList()) {
                mensajes.clear()
                mensajes.addAll(nuevos)
                if (mensajes.isNotEmpty()) estadoLista.animateScrollToItem(mensajes.size - 1)
            }
            delay(REFRESCO_MS)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        BarraSuperior("Consulta de alumno", onVolver)

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            TarjetaMaterial(material, unidad)
            Text(
                "Alumno: $alumno · ${a.nombre}",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 8.dp)
            )

            if (sinConexion) AvisoSinConexion()

            // Aquí el alumno va a la izquierda y el docente (tú) a la derecha
            LazyColumn(
                state = estadoLista,
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 8.dp)
            ) {
                if (cargando) item { TextoCentrado("Cargando mensajes...") }

                items(mensajes) { m ->
                    Burbuja(m, aLaDerecha = !m.esMio, colorFondo = if (m.esMio) Color.White else VerdeClaro)
                }
            }
        }

        if (error.isNotEmpty()) {
            Text(error, color = Color(0xFFC62828), fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp))
        }

        // Solo el docente responde: se guarda en el servidor, en la conversación del alumno
        CajaEscribir(
            texto = respuesta,
            onTexto = { respuesta = it; error = "" },
            placeholder = "Escribe tu respuesta...",
            enviando = enviando
        ) {
            if (respuesta.isBlank() || enviando) return@CajaEscribir
            enviando = true
            scope.launch {
                Servidor.enviarMensaje(
                    alumnoId, a.codigo, indiceUnidad, indiceMaterial, respuesta, deDocente = true
                ).onSuccess {
                    mensajes.add(it)
                    respuesta = ""
                    estadoLista.animateScrollToItem(mensajes.size - 1)
                }.onFailure {
                    error = it.message ?: "No se pudo enviar"
                }
                enviando = false
            }
        }
    }
}

// ---------- PUBLICAR MATERIAL (sube el archivo al servidor) ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicarMaterialScreen() {
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()

    var titulo by remember { mutableStateOf("") }
    var asignaturaElegida by remember { mutableIntStateOf(0) }
    var unidadElegida by remember { mutableIntStateOf(0) }
    var tipoElegido by remember { mutableStateOf("PDF") }
    var archivo by remember { mutableStateOf<Uri?>(null) }
    var nombreArchivo by remember { mutableStateOf("") }
    var publicando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    // Materiales ya publicados (primero los guardados, luego se actualizan desde el servidor)
    var publicados by remember { mutableStateOf(Repositorio.materialesPublicados()) }
    LaunchedEffect(Unit) {
        Servidor.sincronizarContenido()
        publicados = Repositorio.materialesPublicados()
    }

    // Material que se quiere eliminar (abre la ventana de confirmación)
    var aEliminar by remember { mutableStateOf<MaterialPublicadoEntity?>(null) }
    var eliminando by remember { mutableStateOf(false) }

    // Selector de archivos del celular
    val elegirArchivo = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            archivo = uri
            nombreArchivo = Servidor.nombreDeArchivo(contexto, uri)
            // Adivina el tipo por la extensión
            val ext = nombreArchivo.substringAfterLast('.', "").lowercase()
            tipoElegido = when (ext) {
                "ppt", "pptx" -> "PPTX"
                "mp4", "mkv", "webm", "3gp", "mov" -> "Video"
                else -> "PDF"
            }
            if (titulo.isBlank()) titulo = nombreArchivo.substringBeforeLast('.')
            error = ""
        }
    }

    val unidades = asignaturas[asignaturaElegida].unidades

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text("Publicar material", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Sube un recurso de apoyo para tus alumnos", fontSize = 12.sp, color = Color.Gray)
        }

        CampoTexto("Título del material", titulo, { titulo = it; error = "" }, Icons.Default.Title)

        Text("Asignatura", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            asignaturas.forEachIndexed { i, a ->
                FilterChip(
                    selected = asignaturaElegida == i,
                    onClick = { asignaturaElegida = i; unidadElegida = 0 },
                    label = { Text(a.nombre) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VerdeClaro,
                        selectedLabelColor = Verde
                    )
                )
            }
        }

        Text("Unidad", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            unidades.forEachIndexed { i, u ->
                FilterChip(
                    selected = unidadElegida == i,
                    onClick = { unidadElegida = i },
                    label = { Text("${u.nombre} · ${u.tema}") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VerdeClaro,
                        selectedLabelColor = Verde
                    )
                )
            }
        }

        Text("Tipo de archivo", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("PDF", "PPTX", "Video").forEach { tipo ->
                FilterChip(
                    selected = tipoElegido == tipo,
                    onClick = { tipoElegido = tipo },
                    label = { Text(tipo) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VerdeClaro,
                        selectedLabelColor = Verde
                    )
                )
            }
        }

        OutlinedButton(
            onClick = { elegirArchivo.launch("*/*") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            enabled = !publicando
        ) {
            Icon(Icons.Default.AttachFile, contentDescription = null, tint = Verde)
            Spacer(Modifier.width(8.dp))
            Text(
                if (archivo == null) "Adjuntar archivo" else nombreArchivo,
                color = Verde,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        MensajeError(error)

        BotonPrincipal(if (publicando) "Publicando..." else "Publicar material") {
            if (publicando) return@BotonPrincipal
            val elegido = archivo
            when {
                titulo.isBlank() -> error = "Escribe el título del material"
                elegido == null -> error = "Adjunta un archivo"
                else -> {
                    error = ""
                    publicando = true
                    val a = asignaturas[asignaturaElegida]
                    scope.launch {
                        val problema = Servidor.publicarMaterial(
                            contexto, elegido, a.codigo, unidadElegida, titulo, tipoElegido
                        )
                        publicando = false
                        if (problema == null) {
                            Toast.makeText(
                                contexto,
                                "Material publicado en ${a.nombre} · ${a.unidades[unidadElegida].nombre}",
                                Toast.LENGTH_LONG
                            ).show()
                            titulo = ""
                            archivo = null
                            nombreArchivo = ""
                            publicados = Repositorio.materialesPublicados()   // aparece en la lista
                        } else {
                            error = problema
                        }
                    }
                }
            }
        }

        // ---------- Lo que ya se publicó ----------
        Spacer(Modifier.height(8.dp))
        Text("Materiales publicados", fontWeight = FontWeight.Bold, fontSize = 18.sp)

        if (publicados.isEmpty()) {
            Text(
                "Todavía no has publicado materiales.",
                fontSize = 13.sp,
                color = Color.Gray
            )
        }

        // El más nuevo primero
        publicados.reversed().forEach { p ->
            val a = asignaturas.firstOrNull { it.codigo == p.codigo }
            val unidad = a?.unidades?.getOrNull(p.unidad)
            val m = materialPublicado(p.id, p.titulo, p.tipo, p.tamano, p.nombreArchivo, p.docente)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconoCuadrado(m.color, m.icono, 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            p.titulo, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${a?.nombre ?: p.codigo} · ${unidad?.nombre ?: "Unidad ${p.unidad + 1}"}",
                            fontSize = 11.sp, color = a?.color ?: Color.Gray
                        )
                        Text(
                            "${p.tipo} · ${formatoPeso(p.tamano)} · ${p.nombreArchivo}",
                            fontSize = 11.sp, color = Color.Gray,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                    // Botón para eliminar
                    IconButton(onClick = { aEliminar = p }, enabled = !eliminando) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar material", tint = Rojo)
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }

    // ---------- Confirmación para eliminar ----------
    aEliminar?.let { p ->
        AlertDialog(
            onDismissRequest = { if (!eliminando) aEliminar = null },
            title = { Text("Eliminar material") },
            text = {
                Text("¿Seguro que quieres eliminar \"${p.titulo}\"? Los alumnos ya no lo verán en su unidad.")
            },
            confirmButton = {
                TextButton(
                    enabled = !eliminando,
                    onClick = {
                        eliminando = true
                        scope.launch {
                            val problema = Servidor.eliminarMaterial(p.id)
                            eliminando = false
                            aEliminar = null
                            if (problema == null) {
                                publicados = Repositorio.materialesPublicados()
                                Toast.makeText(contexto, "Material eliminado", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(contexto, problema, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                ) {
                    Text(if (eliminando) "Eliminando..." else "Eliminar", color = Rojo)
                }
            },
            dismissButton = {
                TextButton(enabled = !eliminando, onClick = { aEliminar = null }) {
                    Text("Cancelar", color = Color.Gray)
                }
            }
        )
    }
}
// ---------- ASIGNATURA (vista del docente): unidades y materiales ----------

@Composable
fun DocenteAsignaturaScreen(indiceAsignatura: Int, onVolver: () -> Unit) {
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()
    val a = asignaturas.getOrNull(indiceAsignatura)
    if (a == null) {
        MaterialNoDisponible(onVolver)
        return
    }

    // Material a eliminar y la unidad en la que está
    var aEliminar by remember { mutableStateOf<Pair<Int, Material>?>(null) }
    var eliminando by remember { mutableStateOf(false) }

    // Trae los materiales más recientes (la lista se actualiza sola)
    LaunchedEffect(Unit) { Servidor.sincronizarContenido() }

    Column(modifier = Modifier.fillMaxSize()) {
        BarraSuperior(a.nombre, onVolver)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Resumen de la asignatura
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconoCuadrado(a.color, a.icono, 48.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(a.nombre, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(a.codigo, fontSize = 12.sp, color = Color.Gray)
                        Text(
                            "${a.unidades.size} unidades · ${a.unidades.sumOf { it.materiales.size }} materiales",
                            fontSize = 12.sp, color = a.color
                        )
                    }
                }
            }

            // Cada unidad con sus materiales
            a.unidades.forEachIndexed { indiceUnidad, unidad ->
                Spacer(Modifier.height(4.dp))
                Text("${unidad.nombre} · ${unidad.tema}", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                if (unidad.materiales.isEmpty()) {
                    Text("Sin materiales en esta unidad.", fontSize = 12.sp, color = Color.Gray)
                }

                unidad.materiales.forEach { m ->
                    val publicado = m.idServidor != null

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconoCuadrado(m.color, m.icono, 40.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    m.titulo, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                                    maxLines = 2, overflow = TextOverflow.Ellipsis
                                )
                                Text(m.info, fontSize = 11.sp, color = Color.Gray)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    if (publicado) "Publicado" else "Material base",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (publicado) Verde else Color.Gray,
                                    modifier = Modifier
                                        .background(
                                            if (publicado) VerdeClaro else Color(0xFFEFEFEF),
                                            CircleShape
                                        )
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            // Ahora se pueden eliminar todos los materiales
                            IconButton(onClick = { aEliminar = indiceUnidad to m }, enabled = !eliminando) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar material", tint = Rojo)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }

    // ---------- Confirmación para eliminar ----------
    aEliminar?.let { (indiceUnidad, m) ->
        AlertDialog(
            onDismissRequest = { if (!eliminando) aEliminar = null },
            title = { Text("Eliminar material") },
            text = {
                Text("¿Seguro que quieres eliminar \"${m.titulo}\"? Los alumnos ya no lo verán en su unidad.")
            },
            confirmButton = {
                TextButton(
                    enabled = !eliminando,
                    onClick = {
                        eliminando = true
                        scope.launch {
                            val id = m.idServidor
                            // Publicado: se borra del servidor. De ejemplo: se oculta para todos
                            val problema = if (id != null) Servidor.eliminarMaterial(id)
                            else Servidor.ocultarMaterial(a.codigo, indiceUnidad, m.titulo)
                            eliminando = false
                            aEliminar = null
                            if (problema == null) {
                                Toast.makeText(contexto, "Material eliminado", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(contexto, problema, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                ) {
                    Text(if (eliminando) "Eliminando..." else "Eliminar", color = Rojo)
                }
            },
            dismissButton = {
                TextButton(enabled = !eliminando, onClick = { aEliminar = null }) {
                    Text("Cancelar", color = Color.Gray)
                }
            }
        )
    }
}