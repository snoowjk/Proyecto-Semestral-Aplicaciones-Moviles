package com.example.studytrack

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DetalleScreen(
    indiceAsignatura: Int,
    indiceUnidad: Int,
    indiceMaterial: Int,
    onVolver: () -> Unit,
    onConsultar: () -> Unit
) {
    val contexto = LocalContext.current
    val a = asignaturas.getOrNull(indiceAsignatura)
    val unidad = a?.unidades?.getOrNull(indiceUnidad)
    val material = unidad?.materiales?.getOrNull(indiceMaterial)
    if (a == null || unidad == null || material == null) {
        MaterialNoDisponible(onVolver)
        return
    }
    val esVideo = material.tipo == "Video"
    val tieneArchivo = material.idServidor != null   // lo publicó un docente

    // Mensaje para lo que todavía no está conectado
    val proximamente = {
        Toast.makeText(contexto, "Para una futura actualización", Toast.LENGTH_SHORT).show()
    }

    Column {
        BarraSuperior("Detalle del material", onVolver)

        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaMaterial(material, unidad)

            // Los materiales de ejemplo no tienen archivo: este botón solo muestra el aviso.
            // Los que publicó el docente se ven con "Descargar" / "Abrir material".
            if (!tieneArchivo) {
                Button(
                    onClick = { proximamente() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Verde)
                ) {
                    Icon(if (esVideo) Icons.Default.PlayArrow else Icons.Default.Visibility, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (esVideo) "Reproducir video" else "Ver material")
                }
            }

            // Descarga el archivo para verlo sin internet (solo los que subió el docente)
            BotonDescarga(material)

            Text("Estado actual", fontWeight = FontWeight.Bold)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (material.revisado) VerdeClaro else GrisClaro,
                        RoundedCornerShape(8.dp)
                    )
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (material.revisado) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (material.revisado) Verde else Color.Gray
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    if (material.revisado) "Revisado" else "No estudiado",
                    color = if (material.revisado) Verde else Color.DarkGray
                )
            }

            // Cambia el estado: se guarda en Room y en el servidor (progreso de ESTE alumno)
            OutlinedButton(
                onClick = {
                    material.estado = if (material.revisado) material.estadoSinRevisar else "Revisado"
                    Repositorio.guardarEstado(a.codigo, indiceUnidad, material.titulo, material.estado)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = Verde)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (material.revisado) "Marcar como no estudiado" else "Marcar como estudiado",
                    color = Verde
                )
            }

            Text("Descripción", fontWeight = FontWeight.Bold)
            Text(material.descripcion, fontSize = 12.sp, color = Color.Gray)

            Button(
                onClick = onConsultar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Verde)
            ) {
                Icon(Icons.Default.ChatBubbleOutline, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Consultar al docente")
            }
        }
    }
}