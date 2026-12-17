package com.example.studytrack

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun UnidadesScreen(indiceAsignatura: Int, onVolver: () -> Unit, onClickUnidad: (Int) -> Unit) {
    val a = asignaturas[indiceAsignatura]

    Column {
        BarraSuperior("Detalle de asignatura", onVolver)

        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Tarjeta de la asignatura
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoCuadrado(a.color, a.icono, 48.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(a.nombre, fontWeight = FontWeight.SemiBold)
                            Text("Código: ${a.codigo}", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(a.descripcion, fontSize = 12.sp, color = Color.Gray)
                    Spacer(Modifier.height(10.dp))
                    Text("Tu progreso en la asignatura", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LinearProgressIndicator(
                            progress = { a.progreso },
                            color = a.color,
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape)
                        )
                        Text("  ${(a.progreso * 100).toInt()}%", fontSize = 12.sp, color = a.color)
                    }
                }
            }

            Text("Unidades temáticas", fontWeight = FontWeight.Bold)

            // Una tarjeta por cada unidad
            a.unidades.forEachIndexed { indice, unidad ->
                Card(
                    onClick = { onClickUnidad(indice) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconoCuadrado(unidad.color, unidad.icono)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(unidad.nombre, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(unidad.tema, fontSize = 11.sp, color = Color.Gray)
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LinearProgressIndicator(
                                    progress = { unidad.progreso },
                                    color = Verde,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(5.dp)
                                        .clip(CircleShape)
                                )
                                Text("  ${(unidad.progreso * 100).toInt()}%", fontSize = 11.sp, color = Verde)
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
                    }
                }
            }
        }
    }
}