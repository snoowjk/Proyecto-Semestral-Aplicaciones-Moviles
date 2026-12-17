package com.example.studytrack

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Work
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import java.util.Locale

// Un material (PDF, PPTX, video...). "estado" cambia y la pantalla se actualiza sola
class Material(
    val titulo: String,
    val info: String,          // Ejemplo: "PDF · 2.4 MB"
    estadoInicial: String,     // "Revisado", "Pendiente" o "Reproducir"
    val color: Color,
    val icono: ImageVector,
    val descripcion: String,
    val idServidor: Long? = null,       // solo los que publicó un docente (tienen archivo)
    val nombreArchivo: String? = null   // ej. "guia.pdf"
) {
    var estado by mutableStateOf(estadoInicial)

    val tipo: String get() = info.substringBefore(" ·")
    val peso: String get() = info.substringAfter("· ")
    val revisado: Boolean get() = estado == "Revisado"

    // Estado de un material que el alumno todavía no estudia
    val estadoSinRevisar: String get() = if (tipo == "Video") "Reproducir" else "Pendiente"
}

// El progreso de la unidad se calcula: materiales revisados / materiales totales.
// La lista es "observable": cuando un docente publica material, aparece sola en pantalla.
class Unidad(
    val nombre: String,
    val tema: String,
    val color: Color,
    val icono: ImageVector,
    materialesBase: List<Material>
) {
    val materiales = mutableStateListOf<Material>().apply { addAll(materialesBase) }

    val progreso: Float
        get() = if (materiales.isEmpty()) 0f
        else materiales.count { it.revisado }.toFloat() / materiales.size
}

// El progreso de la asignatura es el promedio de sus unidades
class Asignatura(
    val nombre: String,
    val codigo: String,
    val descripcion: String,
    val color: Color,
    val icono: ImageVector,
    val unidades: List<Unidad>
) {
    val progreso: Float
        get() = if (unidades.isEmpty()) 0f
        else unidades.map { it.progreso }.average().toFloat()
}

// ---------- Atajos para crear materiales sin repetir tanto código ----------
private const val DESC = "Material de apoyo de la unidad."

private fun pdf(
    titulo: String, peso: String, estado: String,
    color: Color = Rojo, descripcion: String = DESC
) = Material(titulo, "PDF · $peso", estado, color, Icons.Default.Description, descripcion)

private fun ppt(titulo: String, peso: String, estado: String) =
    Material(titulo, "PPTX · $peso", estado, Naranja, Icons.Default.Slideshow, DESC)

private fun video(titulo: String, duracion: String, estado: String) =
    Material(titulo, "Video · $duracion", estado, Morado, Icons.Default.PlayArrow, DESC)

// Material que subió un docente (viene del servidor)
fun materialPublicado(
    id: Long, titulo: String, tipo: String, tamano: Long, nombreArchivo: String, docente: String
): Material {
    val color = when (tipo) { "PPTX" -> Naranja; "Video" -> Morado; else -> Rojo }
    val icono = when (tipo) {
        "PPTX" -> Icons.Default.Slideshow
        "Video" -> Icons.Default.PlayArrow
        else -> Icons.Default.Description
    }
    val descripcion = if (docente.isBlank()) "Material publicado por el docente."
    else "Material publicado por $docente."
    val estado = if (tipo == "Video") "Reproducir" else "Pendiente"
    return Material(
        titulo, "$tipo · ${formatoPeso(tamano)}", estado, color, icono, descripcion,
        idServidor = id, nombreArchivo = nombreArchivo
    )
}

fun formatoPeso(bytes: Long): String = when {
    bytes >= 1024 * 1024 -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024 -> "${bytes / 1024} KB"
    else -> "$bytes B"
}

// ---------- Las 4 asignaturas (el orden importa: es el mismo de la base de datos) ----------
val asignaturas = listOf(

    Asignatura(
        "Seguridad Pública", "SEG101",
        "Desarrolla conocimientos sobre seguridad pública, sus fundamentos y aplicación en el ámbito profesional.",
        Verde, Icons.Default.Security,
        listOf(
            Unidad(
                "Unidad 1", "Fundamentos de seguridad pública", VerdeUnidad, Icons.Default.MenuBook,
                listOf(
                    pdf("Guía introductoria", "1.2 MB", "Revisado"),
                    video("Video de bienvenida", "8 min", "Revisado")
                )
            ),
            Unidad(
                "Unidad 2", "Marco normativo", Naranja, Icons.Default.MenuBook,
                listOf(
                    pdf(
                        "Guía de estudio - Marco legal", "2.4 MB", "Revisado",
                        descripcion = "Esta guía presenta los conceptos del marco legal aplicable a la seguridad pública, incluyendo principios, obligaciones y herramientas fundamentales."
                    ),
                    pdf("Lectura complementaria", "1.8 MB", "Revisado", Azul),
                    ppt("Presentación - Normativa aplicable", "4.5 MB", "Pendiente"),
                    video("Video explicativo", "14 min", "Reproducir")
                )
            ),
            Unidad(
                "Unidad 3", "Procedimientos y protocolos", Morado, Icons.Default.Assignment,
                listOf(
                    pdf("Manual de protocolos", "3.0 MB", "Revisado"),
                    ppt("Casos prácticos", "2.2 MB", "Pendiente")
                )
            ),
            Unidad(
                "Unidad 4", "Comunicación y atención ciudadana", Azul, Icons.Default.ChatBubbleOutline,
                listOf(
                    pdf("Guía de atención", "1.5 MB", "Revisado"),
                    pdf("Trato al ciudadano", "1.1 MB", "Pendiente", Azul),
                    ppt("Comunicación efectiva", "3.2 MB", "Pendiente"),
                    video("Video de casos reales", "10 min", "Reproducir"),
                    pdf("Pauta de autoevaluación", "0.8 MB", "Pendiente")
                )
            )
        )
    ),

    Asignatura(
        "Gestión Administrativa", "GAD102",
        "Aprende los fundamentos de la administración pública, la gestión de recursos y la planificación institucional.",
        Azul, Icons.Default.Work,
        listOf(
            Unidad(
                "Unidad 1", "Fundamentos de la administración", VerdeUnidad, Icons.Default.MenuBook,
                listOf(
                    pdf("Guía de introducción a la administración", "1.6 MB", "Revisado"),
                    pdf("Lectura: principios administrativos", "2.1 MB", "Revisado", Azul),
                    video("Video: funciones del administrador", "9 min", "Reproducir")
                )
            ),
            Unidad(
                "Unidad 2", "Planificación y organización", Naranja, Icons.Default.Assignment,
                listOf(
                    ppt("Presentación - Planificación estratégica", "3.8 MB", "Pendiente"),
                    pdf("Guía de ejercicios de planificación", "1.4 MB", "Pendiente"),
                    pdf("Pauta de organización institucional", "0.7 MB", "Revisado")
                )
            ),
            Unidad(
                "Unidad 3", "Gestión de recursos", Morado, Icons.Default.Work,
                listOf(
                    pdf("Lectura: presupuesto público", "2.6 MB", "Pendiente", Azul),
                    ppt("Presentación - Control de gestión", "4.1 MB", "Pendiente"),
                    video("Video: caso práctico de gestión", "12 min", "Reproducir")
                )
            )
        )
    ),

    Asignatura(
        "Derecho Institucional", "DIN201",
        "Estudia la estructura jurídica del Estado, el rol de las instituciones y el marco legal de la función policial.",
        Naranja, Icons.Default.Gavel,
        listOf(
            Unidad(
                "Unidad 1", "Estructura del Estado", VerdeUnidad, Icons.Default.MenuBook,
                listOf(
                    pdf("Guía: Constitución Política", "2.2 MB", "Revisado"),
                    pdf("Lectura: poderes del Estado", "1.9 MB", "Revisado", Azul),
                    video("Video: organización del Estado", "11 min", "Reproducir")
                )
            ),
            Unidad(
                "Unidad 2", "Instituciones de orden y seguridad", Naranja, Icons.Default.Gavel,
                listOf(
                    ppt("Presentación - Rol de las instituciones", "4.0 MB", "Pendiente"),
                    pdf("Lectura: ley orgánica institucional", "2.8 MB", "Pendiente", Azul)
                )
            ),
            Unidad(
                "Unidad 3", "Responsabilidad y control", Morado, Icons.Default.Assignment,
                listOf(
                    pdf("Guía de casos de responsabilidad", "1.3 MB", "Pendiente"),
                    pdf("Pauta de análisis jurídico", "0.9 MB", "Pendiente")
                )
            )
        )
    ),

    Asignatura(
        "Ética Profesional", "EPR101",
        "Reflexiona sobre los principios éticos, los valores institucionales y la conducta profesional en el servicio público.",
        Morado, Icons.Default.Verified,
        listOf(
            Unidad(
                "Unidad 1", "Principios y valores", VerdeUnidad, Icons.Default.MenuBook,
                listOf(
                    pdf("Guía: ética y moral", "1.5 MB", "Revisado"),
                    pdf("Lectura: valores institucionales", "1.7 MB", "Revisado", Azul),
                    video("Video: dilemas éticos", "10 min", "Revisado")
                )
            ),
            Unidad(
                "Unidad 2", "Probidad y transparencia", Naranja, Icons.Default.Verified,
                listOf(
                    ppt("Presentación - Probidad administrativa", "3.5 MB", "Revisado"),
                    pdf("Lectura: código de ética", "2.0 MB", "Pendiente", Azul)
                )
            ),
            Unidad(
                "Unidad 3", "Conducta profesional", Morado, Icons.Default.Assignment,
                listOf(
                    pdf("Guía de casos éticos", "1.2 MB", "Pendiente"),
                    pdf("Pauta de autoevaluación", "0.6 MB", "Pendiente")
                )
            )
        )
    )
)