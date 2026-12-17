package com.example.studytrack

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Cuadrado de color con ícono adentro
@Composable
fun IconoCuadrado(color: Color, icono: ImageVector, tamano: Dp = 40.dp) {
    Box(
        modifier = Modifier
            .size(tamano)
            .background(color, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icono, contentDescription = null, tint = Color.White)
    }
}

// Barra de arriba con flecha y título
@Composable
fun BarraSuperior(titulo: String, onVolver: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onVolver) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
        }
        Text(
            titulo,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp
        )
        Spacer(Modifier.width(48.dp)) // para que el título quede centrado
    }
}

// Etiqueta gris chica (PDF, 2.4 MB)
@Composable
fun Etiqueta(texto: String) {
    Text(
        texto,
        fontSize = 10.sp,
        color = Color.DarkGray,
        modifier = Modifier
            .background(GrisClaro, CircleShape)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

// Tarjeta de cada material en la lista de la unidad
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialItem(material: Material, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconoCuadrado(material.color, material.icono)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(material.titulo, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text(material.info, fontSize = 11.sp, color = Color.Gray)
            }
            if (material.revisado) {
                // Ya revisado: solo un check verde
                Icon(Icons.Default.CheckCircle, contentDescription = "Revisado", tint = Verde)
            } else {
                // Pendiente: etiqueta + tres puntitos
                Text(
                    material.estado,
                    fontSize = 11.sp,
                    color = Verde,
                    modifier = Modifier
                        .background(VerdeClaro, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
                Icon(Icons.Default.MoreVert, contentDescription = null, tint = Color.Gray)
            }
        }
    }
}

// Tarjeta del material (aparece arriba en Detalle y en Consulta)
@Composable
fun TarjetaMaterial(material: Material, unidad: Unidad) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconoCuadrado(material.color, material.icono, 48.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(material.titulo, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text("${unidad.nombre} · ${unidad.tema}", fontSize = 11.sp, color = Color.Gray)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Etiqueta(material.tipo)
                    Etiqueta(material.peso)
                }
            }
        }
    }
}