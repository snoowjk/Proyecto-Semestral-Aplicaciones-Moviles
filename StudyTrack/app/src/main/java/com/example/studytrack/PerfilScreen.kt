package com.example.studytrack

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun PerfilScreen(onCerrarSesion: () -> Unit) {
    val contexto = LocalContext.current

    // null = revisando, true = conectado, false = sin conexión
    var conectado by remember { mutableStateOf<Boolean?>(null) }
    var confirmarSalida by remember { mutableStateOf(false) }

    // Revisa el servidor al abrir y cada 5 segundos
    LaunchedEffect(Unit) {
        while (true) {
            conectado = Servidor.servidorConectado()
            delay(REFRESCO_MS)
        }
    }

    val inscritas = remember {
        if (Sesion.esDocente) asignaturas.size else Repositorio.asignaturasDelAlumno().size
    }
    val iniciales = Sesion.nombre.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
    val tipoCuenta = if (Sesion.esDocente) "Docente" else "Estudiante"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // ---------- Cabecera verde con avatar ----------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(Brush.verticalGradient(listOf(Verde, Color(0xFF0B5A43))))
                .statusBarsPadding()
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .background(Color.White.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(iniciales, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(Modifier.height(12.dp))
            Text(Sesion.nombre, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(6.dp))
            Text(
                tipoCuenta,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Verde,
                modifier = Modifier
                    .background(Color.White, CircleShape)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ---------- Datos de la cuenta ----------
            Text("Datos de la cuenta", fontWeight = FontWeight.Bold, fontSize = 18.sp)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column {
                    FilaDato(Icons.Default.Email, "Correo", Sesion.correo.ifBlank { "—" })
                    HorizontalDivider(color = Fondo)
                    FilaDato(Icons.Default.School, "Escuela", "ESUCAR · Escuela de Suboficiales")
                    HorizontalDivider(color = Fondo)
                    FilaDato(Icons.Default.Badge, "Tipo de cuenta", tipoCuenta)
                    HorizontalDivider(color = Fondo)
                    FilaDato(
                        Icons.Default.MenuBook,
                        if (Sesion.esDocente) "Asignaturas a cargo" else "Asignaturas inscritas",
                        inscritas.toString()
                    )
                    HorizontalDivider(color = Fondo)
                    FilaEstadoServidor(conectado)
                }
            }

            Spacer(Modifier.height(4.dp))

            // ---------- Botones ----------
            OutlinedButton(
                onClick = {
                    Toast.makeText(contexto, "Para una futura actualización", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = Verde)
                Spacer(Modifier.width(8.dp))
                Text("Editar perfil", color = Verde)
            }

            Button(
                onClick = { confirmarSalida = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Rojo)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Cerrar sesión")
            }
        }
    }

    // ---------- Confirmación para cerrar sesión ----------
    if (confirmarSalida) {
        AlertDialog(
            onDismissRequest = { confirmarSalida = false },
            title = { Text("Cerrar sesión") },
            text = { Text("¿Seguro que quieres cerrar sesión?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarSalida = false
                    onCerrarSesion()
                }) { Text("Cerrar sesión", color = Rojo) }
            },
            dismissButton = {
                TextButton(onClick = { confirmarSalida = false }) { Text("Cancelar", color = Color.Gray) }
            }
        )
    }
}

// Una fila con ícono, título y valor
@Composable
private fun FilaDato(icono: ImageVector, titulo: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(VerdeClaro, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icono, contentDescription = null, tint = Verde, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(titulo, fontSize = 11.sp, color = Color.Gray)
            Text(valor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// Fila del estado del servidor, con un puntito de color
@Composable
private fun FilaEstadoServidor(conectado: Boolean?) {
    val color = when (conectado) {
        true -> Verde
        false -> Rojo
        null -> Color.Gray
    }
    val texto = when (conectado) {
        true -> "Conectado"
        false -> "Sin conexión"
        null -> "Revisando..."
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(color.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (conectado == false) Icons.Default.CloudOff else Icons.Default.Cloud,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("Estado del servidor", fontSize = 11.sp, color = Color.Gray)
            Text(texto, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = color)
        }
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
    }
}