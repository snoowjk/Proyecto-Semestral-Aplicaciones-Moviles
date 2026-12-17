package com.example.studytrack

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun MensajesScreen(onClickConversacion: (Int, Int, Int) -> Unit) {
    // Las conversaciones del alumno (desde el servidor), la más reciente primero
    var lista by remember { mutableStateOf<List<Conversacion>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var sinConexion by remember { mutableStateOf(false) }

    // Se actualiza sola cada 5 segundos, así aparece "Respondida" cuando el docente contesta
    LaunchedEffect(Unit) {
        while (true) {
            val nueva = Servidor.conversacionesAlumno()
            cargando = false
            sinConexion = nueva == null
            if (nueva != null) lista = nueva
            delay(REFRESCO_MS)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Mensajes", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Tus consultas al docente, por material", fontSize = 12.sp, color = Color.Gray)

        if (sinConexion) AvisoSinConexion()

        if (cargando) {
            TextoCentrado("Cargando consultas...")
        } else if (lista.isEmpty() && !sinConexion) {
            Spacer(Modifier.height(48.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconoCuadrado(Verde, Icons.Default.ChatBubbleOutline, 56.dp)
                Spacer(Modifier.height(12.dp))
                Text("Aún no tienes consultas", fontWeight = FontWeight.SemiBold)
                Text(
                    "Entra a un material y toca \"Consultar al docente\" para escribir tu primera duda.",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                )
            }
        }

        lista.forEach { c ->
            val a = asignaturas[c.indiceAsignatura]
            val unidad = a.unidades.getOrNull(c.unidad) ?: return@forEach
            val material = unidad.materiales.getOrNull(c.material) ?: return@forEach

            Card(
                onClick = { onClickConversacion(c.indiceAsignatura, c.unidad, c.material) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconoCuadrado(a.color, a.icono, 48.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(material.titulo, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${a.nombre} · ${unidad.nombre}", fontSize = 11.sp, color = a.color)
                        Text(c.ultimoTexto, fontSize = 12.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(4.dp))
                        // Etiqueta del estado de la consulta
                        Text(
                            if (c.respondida) "Respondida" else "Esperando respuesta",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (c.respondida) Verde else Naranja,
                            modifier = Modifier
                                .background(
                                    if (c.respondida) VerdeClaro else Naranja.copy(alpha = 0.15f),
                                    CircleShape
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(c.hora, fontSize = 10.sp, color = Color.Gray)
                }
            }
        }
    }
}