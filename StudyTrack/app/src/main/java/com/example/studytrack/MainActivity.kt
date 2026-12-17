package com.example.studytrack

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Quién puede entrar a cada pantalla
enum class Rol { ALUMNO, DOCENTE, CUALQUIERA }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppDatabase.iniciar(this)
        Repositorio.sembrarSiVacio()
        Repositorio.aplicarPublicados()   // materiales publicados guardados en el celular

        setContent {
            MaterialTheme {
                val nav = rememberNavController()
                val contexto = LocalContext.current
                val scope = rememberCoroutineScope()
                val ruta = nav.currentBackStackEntryAsState().value?.destination?.route ?: ""
                // La barra de abajo solo se muestra con sesión iniciada
                val mostrarBarra = Sesion.activa && ruta.isNotEmpty() && ruta != "login" && ruta != "registro"
                val enInicio = ruta == "inicio" || ruta.startsWith("asignatura") ||
                        ruta.startsWith("unidad") || ruta.startsWith("detalle")
                val enInicioDocente = ruta == "docente" || ruta.startsWith("docente_consulta") ||
                        ruta.startsWith("docente_asignatura")

                // Globito del docente: consultas sin responder (desde el servidor)
                var pendientes by remember { mutableIntStateOf(0) }
                LaunchedEffect(ruta) {
                    while (Sesion.activa && Sesion.esDocente) {
                        pendientes = Servidor.pendientes()
                        delay(REFRESCO_MS)
                    }
                }

                Scaffold(
                    containerColor = Fondo,
                    bottomBar = {
                        if (mostrarBarra && Sesion.esDocente) {
                            NavigationBar(containerColor = Color.White) {
                                ItemBarra("Inicio", Icons.Default.Home, enInicioDocente, insignia = pendientes) {
                                    nav.navigate("docente") {
                                        popUpTo("docente") { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                                ItemBarra("Publicar", Icons.Default.Add, ruta == "publicar") {
                                    nav.navigate("publicar") { launchSingleTop = true }
                                }
                                ItemBarra("Perfil", Icons.Default.Person, ruta == "perfil") {
                                    nav.navigate("perfil") { launchSingleTop = true }
                                }
                            }
                        } else if (mostrarBarra) {
                            NavigationBar(containerColor = Color.White) {
                                ItemBarra("Inicio", Icons.Default.Home, enInicio) {
                                    nav.navigate("inicio") {
                                        popUpTo("inicio") { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                                ItemBarra(
                                    "Mensajes", Icons.Default.ChatBubbleOutline,
                                    ruta == "mensajes" || ruta.startsWith("consulta")
                                ) {
                                    nav.navigate("mensajes") { launchSingleTop = true }
                                }
                                ItemBarra("Perfil", Icons.Default.Person, ruta == "perfil") {
                                    nav.navigate("perfil") { launchSingleTop = true }
                                }
                            }
                        }
                    }
                ) { padding ->
                    NavHost(nav, startDestination = "login", modifier = Modifier.padding(padding)) {

                        // ---------- PÚBLICAS ----------

                        composable("login") {
                            // Si ya hay sesión (por ejemplo, volviendo atrás), no se muestra el login
                            if (Sesion.activa) {
                                IrAlInicio(nav)
                                return@composable
                            }
                            LoginScreen(
                                onIrRegistro = { nav.navigate("registro") },
                                onOlvide = {
                                    Toast.makeText(contexto, "Para una futura actualización", Toast.LENGTH_SHORT).show()
                                },
                                onLoginOk = {
                                    if (Sesion.esDocente) {
                                        nav.navigate("docente") { popUpTo(nav.graph.id) { inclusive = true } }
                                        // Aviso si hay mensajes esperando respuesta
                                        scope.launch {
                                            val n = Servidor.pendientes()
                                            if (n > 0) {
                                                val texto = if (n == 1) "Te llegó 1 mensaje nuevo" else "Te llegaron $n mensajes nuevos"
                                                Toast.makeText(contexto, texto, Toast.LENGTH_LONG).show()
                                            }
                                        }
                                    } else {
                                        nav.navigate("inicio") { popUpTo(nav.graph.id) { inclusive = true } }
                                    }
                                }
                            )
                        }

                        composable("registro") {
                            RegistroScreen(
                                onVolverLogin = { nav.popBackStack() },
                                onRegistroOk = {
                                    Toast.makeText(contexto, "Cuenta creada. Ahora inicia sesión", Toast.LENGTH_LONG).show()
                                    nav.popBackStack()
                                }
                            )
                        }

                        // ---------- ALUMNO (solo con sesión de estudiante) ----------

                        composable("inicio") {
                            Protegida(nav, Rol.ALUMNO) {
                                MisAsignaturasScreen(
                                    onClickAsignatura = { a -> nav.navigate("asignatura/$a") },
                                    onClickMaterial = { a, u, mat -> nav.navigate("detalle/$a/$u/$mat") }
                                )
                            }
                        }

                        composable("asignatura/{asig}") { entrada ->
                            Protegida(nav, Rol.ALUMNO) {
                                val a = entrada.arguments?.getString("asig")!!.toInt()
                                UnidadesScreen(
                                    indiceAsignatura = a,
                                    onVolver = { nav.popBackStack() },
                                    onClickUnidad = { u -> nav.navigate("unidad/$a/$u") }
                                )
                            }
                        }

                        composable("unidad/{asig}/{unidad}") { entrada ->
                            Protegida(nav, Rol.ALUMNO) {
                                val a = entrada.arguments?.getString("asig")!!.toInt()
                                val u = entrada.arguments?.getString("unidad")!!.toInt()
                                UnidadScreen(
                                    indiceAsignatura = a,
                                    indiceUnidad = u,
                                    onVolver = { nav.popBackStack() },
                                    onClickMaterial = { mat -> nav.navigate("detalle/$a/$u/$mat") }
                                )
                            }
                        }

                        composable("detalle/{asig}/{unidad}/{material}") { entrada ->
                            Protegida(nav, Rol.ALUMNO) {
                                val a = entrada.arguments?.getString("asig")!!.toInt()
                                val u = entrada.arguments?.getString("unidad")!!.toInt()
                                val mat = entrada.arguments?.getString("material")!!.toInt()
                                DetalleScreen(
                                    indiceAsignatura = a,
                                    indiceUnidad = u,
                                    indiceMaterial = mat,
                                    onVolver = { nav.popBackStack() },
                                    onConsultar = { nav.navigate("consulta/$a/$u/$mat") }
                                )
                            }
                        }

                        composable("mensajes") {
                            Protegida(nav, Rol.ALUMNO) {
                                MensajesScreen(
                                    onClickConversacion = { a, u, mat -> nav.navigate("consulta/$a/$u/$mat") }
                                )
                            }
                        }

                        composable("consulta/{asig}/{unidad}/{material}") { entrada ->
                            Protegida(nav, Rol.ALUMNO) {
                                val a = entrada.arguments?.getString("asig")!!.toInt()
                                val u = entrada.arguments?.getString("unidad")!!.toInt()
                                val mat = entrada.arguments?.getString("material")!!.toInt()
                                ConsultaScreen(
                                    indiceAsignatura = a,
                                    indiceUnidad = u,
                                    indiceMaterial = mat,
                                    onVolver = { nav.popBackStack() }
                                )
                            }
                        }

                        // ---------- DOCENTE (solo con sesión de docente) ----------

                        composable("docente") {
                            Protegida(nav, Rol.DOCENTE) {
                                DocenteInicioScreen(
                                    onClickConsulta = { c ->
                                        nav.navigate("docente_consulta/${c.alumnoId}/${c.indiceAsignatura}/${c.unidad}/${c.material}")
                                    },
                                    onClickAsignatura = { a -> nav.navigate("docente_asignatura/$a") }
                                )
                            }
                        }

                        // Asignatura vista por el docente: unidades, materiales y eliminar
                        composable("docente_asignatura/{asig}") { entrada ->
                            Protegida(nav, Rol.DOCENTE) {
                                val a = entrada.arguments?.getString("asig")!!.toInt()
                                DocenteAsignaturaScreen(
                                    indiceAsignatura = a,
                                    onVolver = { nav.popBackStack() }
                                )
                            }
                        }

                        composable("docente_consulta/{alumno}/{asig}/{unidad}/{material}") { entrada ->
                            Protegida(nav, Rol.DOCENTE) {
                                val alumno = entrada.arguments?.getString("alumno")!!.toInt()
                                val a = entrada.arguments?.getString("asig")!!.toInt()
                                val u = entrada.arguments?.getString("unidad")!!.toInt()
                                val mat = entrada.arguments?.getString("material")!!.toInt()
                                DocenteResponderScreen(
                                    alumnoId = alumno,
                                    indiceAsignatura = a,
                                    indiceUnidad = u,
                                    indiceMaterial = mat,
                                    onVolver = { nav.popBackStack() }
                                )
                            }
                        }

                        composable("publicar") {
                            Protegida(nav, Rol.DOCENTE) {
                                PublicarMaterialScreen()
                            }
                        }

                        // ---------- PERFIL (alumno y docente) ----------

                        composable("perfil") {
                            Protegida(nav, Rol.CUALQUIERA) {
                                PerfilScreen(
                                    onCerrarSesion = {
                                        Repositorio.cerrarSesion()
                                        pendientes = 0
                                        nav.navigate("login") { popUpTo(nav.graph.id) { inclusive = true } }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// NAVEGACIÓN SEGURA: solo muestra la pantalla si hay sesión y el rol corresponde.
// Si no, manda al login (sin sesión) o al inicio de su propio rol.
@Composable
fun Protegida(nav: NavHostController, rol: Rol, contenido: @Composable () -> Unit) {
    val permitido = Sesion.activa && when (rol) {
        Rol.ALUMNO -> !Sesion.esDocente
        Rol.DOCENTE -> Sesion.esDocente
        Rol.CUALQUIERA -> true
    }
    if (permitido) contenido() else IrAlInicio(nav)
}

// Lleva al lugar correcto según la sesión y borra el historial (no se puede volver atrás)
@Composable
fun IrAlInicio(nav: NavHostController) {
    LaunchedEffect(Unit) {
        val destino = when {
            !Sesion.activa -> "login"
            Sesion.esDocente -> "docente"
            else -> "inicio"
        }
        nav.navigate(destino) {
            popUpTo(nav.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }
}

// Un ítem de la barra inferior. Si "insignia" es mayor que 0, muestra un globito con el número.
@Composable
fun RowScope.ItemBarra(
    nombre: String,
    icono: ImageVector,
    seleccionado: Boolean,
    insignia: Int = 0,
    onClick: () -> Unit
) {
    NavigationBarItem(
        selected = seleccionado,
        onClick = onClick,
        icon = {
            BadgedBox(badge = { if (insignia > 0) Badge { Text(insignia.toString()) } }) {
                Icon(icono, contentDescription = nombre)
            }
        },
        label = { Text(nombre, fontSize = 11.sp) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = Verde,
            selectedTextColor = Verde,
            indicatorColor = VerdeClaro
        )
    )
}