package com.example.studytrack

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

// Mensaje para lo que todavía no está conectado
private fun avisoFuturo(contexto: android.content.Context) {
    Toast.makeText(contexto, "Para una futura actualización", Toast.LENGTH_SHORT).show()
}

// ---------- PIEZAS QUE SE REPITEN ----------

// Fondo verde con degradado arriba y hoja blanca redondeada abajo
@Composable
fun FondoAuth(
    titulo: String,
    subtitulo: String,
    compacto: Boolean = false,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Verde, Color(0xFF0B5A43))))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Cabecera con el logo de ESUCAR
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = if (compacto) 16.dp else 40.dp, bottom = if (compacto) 20.dp else 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.logo_esucar),
                    contentDescription = "Logo ESUCAR",
                    modifier = Modifier.height(if (compacto) 70.dp else 120.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(titulo, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(subtitulo, fontSize = 13.sp, color = Color.White.copy(alpha = 0.85f))
            }

            // Hoja blanca con el formulario
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    content = contenido
                )
            }
        }
    }
}

// Campo de texto con ícono a la izquierda; si es clave, trae el ojito
@Composable
fun CampoTexto(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    icono: ImageVector,
    esClave: Boolean = false,
    teclado: KeyboardType = KeyboardType.Text,
    ayuda: String? = null
) {
    var visible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        leadingIcon = { Icon(icono, contentDescription = null) },
        trailingIcon = if (esClave) {
            {
                IconButton(onClick = { visible = !visible }) {
                    Icon(
                        if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = "Mostrar u ocultar clave"
                    )
                }
            }
        } else null,
        supportingText = if (ayuda != null) {
            { Text(ayuda, fontSize = 11.sp) }
        } else null,
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        visualTransformation = if (esClave && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (esClave) KeyboardType.Password else teclado),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Verde,
            focusedLabelColor = Verde,
            cursorColor = Verde,
            focusedLeadingIconColor = Verde,
            unfocusedContainerColor = Fondo,
            focusedContainerColor = Color.White,
            unfocusedBorderColor = Color.Transparent
        )
    )
}

// Botón verde grande
@Composable
fun BotonPrincipal(texto: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Verde)
    ) {
        Text(texto, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

// Cuadro rojo suave para los errores
@Composable
fun MensajeError(texto: String) {
    if (texto.isNotEmpty()) {
        Text(
            texto,
            color = Rojo,
            fontSize = 12.sp,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFFDECEC), RoundedCornerShape(10.dp))
                .padding(10.dp)
        )
    }
}

// ---------- INICIAR SESIÓN (contra el backend) ----------

@Composable
fun LoginScreen(onIrRegistro: () -> Unit, onOlvide: () -> Unit, onLoginOk: () -> Unit) {
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }

    FondoAuth(titulo = "ESUCAR", subtitulo = "Repositorio móvil de estudio") {

        Column {
            Text("Iniciar sesión", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Ingresa con tu cuenta institucional", fontSize = 13.sp, color = Color.Gray)
        }

        CampoTexto("Correo institucional", correo, { correo = it }, Icons.Default.Email, teclado = KeyboardType.Email)
        CampoTexto("Contraseña", clave, { clave = it }, Icons.Default.Lock, esClave = true)

        Row(verticalAlignment = Alignment.CenterVertically) {
            // "Recordarme" no está conectado: muestra el aviso y el cuadro no queda marcado
            Checkbox(
                checked = false,
                onCheckedChange = { avisoFuturo(contexto) },
                colors = CheckboxDefaults.colors(checkedColor = Verde)
            )
            Text("Recordarme", fontSize = 13.sp, modifier = Modifier.weight(1f))
            Text(
                "¿Olvidaste tu contraseña?", fontSize = 12.sp, color = Verde, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { onOlvide() }
            )
        }

        MensajeError(error)

        BotonPrincipal(if (cargando) "Ingresando..." else "Iniciar sesión") {
            if (cargando) return@BotonPrincipal
            if (correo.isBlank() || clave.isBlank()) {
                error = "Completa todos los campos"
                return@BotonPrincipal
            }
            cargando = true
            scope.launch {
                val problema = Servidor.iniciarSesion(correo, clave)
                cargando = false
                if (problema == null) {
                    error = ""
                    onLoginOk()
                } else {
                    error = problema
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("¿Aún no tienes cuenta? ", fontSize = 13.sp, color = Color.Gray)
            Text(
                "Regístrate", fontSize = 13.sp, color = Verde, fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onIrRegistro() }
            )
        }
    }
}

// ---------- REGISTRARSE (estudiante o docente, contra el backend) ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(onVolverLogin: () -> Unit, onRegistroOk: () -> Unit) {
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()
    var esDocente by remember { mutableStateOf(false) }
    var codigoDocente by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }
    var acepto by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }

    FondoAuth(titulo = "Crea tu cuenta", subtitulo = "Empieza a estudiar hoy", compacto = true) {

        // Tipo de cuenta
        Text("Tipo de cuenta", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !esDocente,
                onClick = { esDocente = false },
                label = { Text("Estudiante") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = VerdeClaro,
                    selectedLabelColor = Verde
                )
            )
            FilterChip(
                selected = esDocente,
                onClick = { esDocente = true },
                label = { Text("Docente") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = VerdeClaro,
                    selectedLabelColor = Verde
                )
            )
        }

        CampoTexto("Nombre completo", nombre, { nombre = it }, Icons.Default.Person)
        CampoTexto("Correo institucional", correo, { correo = it }, Icons.Default.Email, teclado = KeyboardType.Email)
        CampoTexto(
            "Contraseña", clave, { clave = it }, Icons.Default.Lock, esClave = true,
            ayuda = "Mínimo 8 caracteres, con letras y números"
        )
        CampoTexto("Confirmar contraseña", confirmar, { confirmar = it }, Icons.Default.Lock, esClave = true)

        // Solo los docentes necesitan el código que entrega la institución
        if (esDocente) {
            CampoTexto(
                "Código de docente", codigoDocente, { codigoDocente = it }, Icons.Default.Pin,
                ayuda = "Lo entrega la institución"
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = acepto,
                onCheckedChange = { acepto = it },
                colors = CheckboxDefaults.colors(checkedColor = Verde)
            )
            Column {
                Text("Acepto los Términos y condiciones y la Política de privacidad", fontSize = 12.sp)
                // Los documentos no existen todavía: muestra el aviso
                Text(
                    "Leer términos y condiciones",
                    fontSize = 12.sp,
                    color = Verde,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { avisoFuturo(contexto) }
                )
            }
        }

        MensajeError(error)

        BotonPrincipal(if (cargando) "Creando cuenta..." else "Crear cuenta") {
            if (cargando) return@BotonPrincipal
            val problema = validarRegistro(nombre, correo, clave, confirmar, acepto, esDocente, codigoDocente)
            if (problema != null) {
                error = problema
                return@BotonPrincipal
            }
            cargando = true
            scope.launch {
                val respuesta = Servidor.registrar(nombre, correo, clave, esDocente, codigoDocente)
                cargando = false
                if (respuesta == null) {
                    error = ""
                    onRegistroOk()
                } else {
                    error = respuesta
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("¿Ya tienes cuenta? ", fontSize = 13.sp, color = Color.Gray)
            Text(
                "Iniciar sesión", fontSize = 13.sp, color = Verde, fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onVolverLogin() }
            )
        }
    }
}

// ---------- RECUPERAR CONTRASEÑA (todavía local) ----------

@Composable
fun RecuperarScreen(onVolverLogin: () -> Unit, onListo: () -> Unit) {
    var paso by remember { mutableIntStateOf(1) }          // 1 = pedir correo, 2 = código + clave nueva
    var correo by remember { mutableStateOf("") }
    var codigoGenerado by remember { mutableStateOf("") }  // el código que "se envió"
    var codigo by remember { mutableStateOf("") }          // el que escribe el alumno
    var clave by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    FondoAuth(titulo = "Recuperar acceso", subtitulo = "Crea una contraseña nueva", compacto = true) {

        if (paso == 1) {
            Text("Escribe tu correo institucional y te daremos un código de verificación.", fontSize = 13.sp, color = Color.Gray)

            CampoTexto("Correo institucional", correo, { correo = it }, Icons.Default.Email, teclado = KeyboardType.Email)

            MensajeError(error)

            BotonPrincipal("Enviar código") {
                if (correo.isBlank()) {
                    error = "Escribe tu correo"
                } else {
                    val generado = Repositorio.solicitarCodigo(correo)
                    if (generado == null) {
                        error = "No existe una cuenta con ese correo"
                    } else {
                        codigoGenerado = generado
                        error = ""
                        paso = 2
                    }
                }
            }
        } else {
            // Simulación del correo: en una app real este código llegaría por email
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VerdeClaro, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text("Código de verificación (simulado)", fontSize = 11.sp, color = Color.Gray)
                Text(codigoGenerado, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Verde)
                Text("En una app real este código se enviaría a tu correo.", fontSize = 11.sp, color = Color.Gray)
            }

            CampoTexto("Código de 6 dígitos", codigo, { if (it.length <= 6) codigo = it }, Icons.Default.Pin, teclado = KeyboardType.Number)
            CampoTexto(
                "Contraseña nueva", clave, { clave = it }, Icons.Default.Lock, esClave = true,
                ayuda = "Mínimo 8 caracteres, con letras y números"
            )
            CampoTexto("Confirmar contraseña", confirmar, { confirmar = it }, Icons.Default.Lock, esClave = true)

            MensajeError(error)

            BotonPrincipal("Cambiar contraseña") {
                error = when {
                    codigo.isBlank() || clave.isBlank() || confirmar.isBlank() -> "Completa todos los campos"
                    clave.length < 8 || clave.none { it.isLetter() } || clave.none { it.isDigit() } ->
                        "La contraseña debe tener 8 caracteres, letras y números"
                    clave != confirmar -> "Las contraseñas no coinciden"
                    !Repositorio.restablecerClave(codigo, clave) -> "El código es incorrecto"
                    else -> ""
                }
                if (error.isEmpty()) onListo()
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                "Volver a iniciar sesión", fontSize = 13.sp, color = Verde, fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onVolverLogin() }
            )
        }
    }
}

// Revisa el formulario. Devuelve el mensaje de error, o null si está todo bien.
private fun validarRegistro(
    nombre: String, correo: String, clave: String, confirmar: String, acepto: Boolean,
    esDocente: Boolean, codigoDocente: String
): String? {
    if (nombre.isBlank() || correo.isBlank() || clave.isBlank() || confirmar.isBlank())
        return "Completa todos los campos"
    if (!Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches())
        return "El correo no es válido"
    if (clave.length < 8 || clave.none { it.isLetter() } || clave.none { it.isDigit() })
        return "La contraseña debe tener 8 caracteres, letras y números"
    if (clave != confirmar)
        return "Las contraseñas no coinciden"
    if (esDocente && codigoDocente.isBlank())
        return "Ingresa el código de docente"
    if (!acepto)
        return "Debes aceptar los términos y condiciones"
    return null
}