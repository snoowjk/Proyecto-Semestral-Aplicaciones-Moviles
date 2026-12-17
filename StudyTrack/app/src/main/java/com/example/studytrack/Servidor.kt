package com.example.studytrack

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import okio.BufferedSink
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming
import java.io.File

object Config {
    // IP de tu PC en la red (ipconfig > Dirección IPv4).
    // Sirve para el celular real y también para el emulador.
    // Si cambias de red, vuelve a mirar ipconfig y cambia este número.
    const val HOST = "192.168.18.82"
    const val URL_USUARIOS = "http://$HOST:8081/"
    const val URL_CONTENIDO = "http://$HOST:8082/"
    const val URL_MENSAJES = "http://$HOST:8083/"
}

// ---------- DTOs (lo que viaja por la red) ----------

data class RegistroRequest(
    val nombre: String, val correo: String, val clave: String,
    val rol: String, val codigoDocente: String?
)
data class LoginRequest(val correo: String, val clave: String)
data class UsuarioDto(val id: Long, val nombre: String, val correo: String, val rol: String)
data class MensajeDto(val mensaje: String?)

data class EnviarMensajeRequest(
    val alumnoId: Long, val alumnoNombre: String, val codigo: String,
    val unidad: Int, val material: Int, val texto: String, val deDocente: Boolean
)
data class MensajeChatDto(val id: Long, val texto: String, val deDocente: Boolean, val hora: String)
data class ConversacionDto(
    val codigo: String, val unidad: Int, val material: Int,
    val ultimoTexto: String, val hora: String, val respondida: Boolean
)
data class ConsultaDto(
    val alumnoId: Long, val alumno: String, val codigo: String, val unidad: Int, val material: Int,
    val ultimoTexto: String, val hora: String, val sinResponder: Boolean
)
data class CantidadDto(val cantidad: Int)

data class ProgresoDto(val alumnoId: Long?, val codigo: String, val unidad: Int, val titulo: String, val estado: String)
data class MaterialDto(
    val id: Long, val codigo: String, val unidad: Int, val titulo: String, val tipo: String,
    val nombreArchivo: String, val tamano: Long, val docente: String?
)
data class OcultoDto(val codigo: String, val unidad: Int, val titulo: String)

// ---------- Lo que usan las pantallas ----------

// Lista "Mensajes" del alumno
data class Conversacion(
    val indiceAsignatura: Int,
    val unidad: Int,
    val material: Int,
    val ultimoTexto: String,
    val hora: String,
    val respondida: Boolean      // true si el último mensaje es del docente
)

// Lista del docente
data class ConsultaDocente(
    val alumnoId: Int,
    val alumno: String,
    val indiceAsignatura: Int,
    val unidad: Int,
    val material: Int,
    val ultimoTexto: String,
    val hora: String,
    val sinResponder: Boolean    // true si el último mensaje es del alumno
)

// ---------- APIs (una por microservicio) ----------

interface UsuariosApi {
    @POST("api/usuarios/registro")
    suspend fun registro(@Body r: RegistroRequest): Response<UsuarioDto>

    @POST("api/usuarios/login")
    suspend fun login(@Body r: LoginRequest): Response<UsuarioDto>
}

interface MensajesApi {
    @POST("api/mensajes")
    suspend fun enviar(@Body r: EnviarMensajeRequest): Response<MensajeChatDto>

    @GET("api/mensajes/conversacion")
    suspend fun conversacion(
        @Query("alumnoId") alumnoId: Long, @Query("codigo") codigo: String,
        @Query("unidad") unidad: Int, @Query("material") material: Int
    ): Response<List<MensajeChatDto>>

    @GET("api/mensajes/alumno/{alumnoId}")
    suspend fun delAlumno(@Path("alumnoId") alumnoId: Long): Response<List<ConversacionDto>>

    @GET("api/mensajes/docente")
    suspend fun paraDocente(): Response<List<ConsultaDto>>

    @GET("api/mensajes/docente/pendientes")
    suspend fun pendientes(): Response<CantidadDto>
}

interface ContenidoApi {
    @GET("api/progreso/{alumnoId}")
    suspend fun progreso(@Path("alumnoId") alumnoId: Long): Response<List<ProgresoDto>>

    @PUT("api/progreso")
    suspend fun guardarProgreso(@Body p: ProgresoDto): Response<ProgresoDto>

    @GET("api/materiales")
    suspend fun materiales(): Response<List<MaterialDto>>

    @Multipart
    @POST("api/materiales")
    suspend fun publicar(
        @Query("codigo") codigo: String, @Query("unidad") unidad: Int,
        @Query("titulo") titulo: String, @Query("tipo") tipo: String,
        @Query("docente") docente: String,
        @Part archivo: MultipartBody.Part
    ): Response<MaterialDto>

    @Streaming
    @GET("api/materiales/{id}/archivo")
    suspend fun descargar(@Path("id") id: Long): Response<ResponseBody>

    @DELETE("api/materiales/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<MensajeDto>

    @GET("api/ocultos")
    suspend fun ocultos(): Response<List<OcultoDto>>

    @POST("api/ocultos")
    suspend fun ocultar(@Body o: OcultoDto): Response<OcultoDto>
}

// Cuerpo de un archivo para subirlo (sirve con cualquier versión de OkHttp)
private class CuerpoBytes(private val bytes: ByteArray) : RequestBody() {
    override fun contentType(): MediaType? = null
    override fun contentLength(): Long = bytes.size.toLong()
    override fun writeTo(sink: BufferedSink) {
        sink.write(bytes)
    }
}

object Servidor {
    private const val SIN_CONEXION = "No se pudo conectar con el servidor. Revisa que esté encendido."
    private const val MAXIMO_BYTES = 50L * 1024 * 1024

    // Para tareas que no deben bloquear la pantalla (ej. guardar progreso)
    private val fondo = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private fun retrofit(url: String): Retrofit = Retrofit.Builder()
        .baseUrl(url)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val usuarios: UsuariosApi by lazy { retrofit(Config.URL_USUARIOS).create(UsuariosApi::class.java) }
    private val mensajes: MensajesApi by lazy { retrofit(Config.URL_MENSAJES).create(MensajesApi::class.java) }
    private val contenido: ContenidoApi by lazy { retrofit(Config.URL_CONTENIDO).create(ContenidoApi::class.java) }

    private fun textoError(r: Response<*>): String {
        val cuerpo = r.errorBody()?.string()
        val mensaje = try {
            Gson().fromJson(cuerpo, MensajeDto::class.java)?.mensaje
        } catch (e: Exception) {
            null
        }
        return mensaje ?: "Error del servidor (${r.code()})"
    }

    // ================= USUARIOS =================

    // Devuelve null si salió bien, o el mensaje de error
    suspend fun registrar(
        nombre: String, correo: String, clave: String,
        esDocente: Boolean, codigoDocente: String
    ): String? = try {
        val r = usuarios.registro(
            RegistroRequest(
                nombre.trim(), correo.trim(), clave,
                if (esDocente) "DOCENTE" else "ESTUDIANTE", codigoDocente.trim()
            )
        )
        if (r.isSuccessful) null else textoError(r)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        // Muestra el error real para saber qué pasa (al entregar se puede dejar solo SIN_CONEXION)
        "$SIN_CONEXION (${e.javaClass.simpleName}: ${e.message})"
    }

    // Devuelve null si salió bien (y deja la sesión guardada), o el error
    suspend fun iniciarSesion(correo: String, clave: String): String? {
        val u = try {
            val r = usuarios.login(LoginRequest(correo.trim(), clave))
            val cuerpo = r.body()
            if (!r.isSuccessful || cuerpo == null) return textoError(r)
            cuerpo
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return "$SIN_CONEXION (${e.javaClass.simpleName}: ${e.message})"
        }

        Sesion.usuarioId = u.id
        Sesion.nombre = u.nombre
        Sesion.correo = u.correo
        Sesion.esDocente = u.rol == "DOCENTE"
        if (Sesion.esDocente) {
            Sesion.alumnoId = -1
        } else {
            Sesion.alumnoId = u.id.toInt()
            Repositorio.matricularLocal(u.id.toInt(), u.nombre, u.correo.trim().lowercase())
        }

        // Trae materiales publicados y el avance de este alumno
        sincronizarContenido()
        return null
    }

    // ================= CONTENIDO Y PROGRESO =================

    // Si no hay internet, se usa lo que quedó guardado en Room
    suspend fun sincronizarContenido() {
        try {
            val r = contenido.materiales()
            val lista = r.body()
            if (r.isSuccessful && lista != null) {
                Repositorio.guardarPublicadosLocal(lista.map {
                    MaterialPublicadoEntity(
                        it.id, it.codigo, it.unidad, it.titulo, it.tipo,
                        it.nombreArchivo, it.tamano, it.docente ?: ""
                    )
                })
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // sin conexión: sigue con la copia local
        }

        // Materiales de ejemplo que el docente eliminó
        try {
            val r = contenido.ocultos()
            val lista = r.body()
            if (r.isSuccessful && lista != null) {
                Repositorio.guardarOcultosLocal(lista.map { MaterialOcultoEntity(it.codigo, it.unidad, it.titulo) })
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // sin conexión: sigue con la copia local
        }

        Repositorio.aplicarPublicados()

        if (!Sesion.esDocente && Sesion.alumnoId > 0) {
            try {
                val r = contenido.progreso(Sesion.usuarioId)
                val lista = r.body()
                if (r.isSuccessful && lista != null) {
                    Repositorio.guardarProgresoDelServidor(lista.map {
                        ProgresoEntity(Sesion.alumnoId, it.codigo, it.unidad, it.titulo, it.estado)
                    })
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // sin conexión: sigue con la copia local
            }
        }
        Repositorio.cargarEstados()
    }

    // Guarda el avance en el servidor sin hacer esperar a la pantalla
    fun enviarProgreso(codigo: String, unidad: Int, titulo: String, estado: String) {
        val alumnoId = Sesion.usuarioId
        if (alumnoId <= 0) return
        fondo.launch {
            try {
                contenido.guardarProgreso(ProgresoDto(alumnoId, codigo, unidad, titulo, estado))
            } catch (e: Exception) {
                // sin conexión: queda guardado en Room
            }
        }
    }

    // El docente sube un archivo a una unidad. Devuelve null si salió bien, o el error
    suspend fun publicarMaterial(
        contexto: Context, archivo: Uri,
        codigo: String, unidad: Int, titulo: String, tipo: String
    ): String? = try {
        val nombre = nombreDeArchivo(contexto, archivo)
        val bytes = withContext(Dispatchers.IO) {
            contexto.contentResolver.openInputStream(archivo)?.use { it.readBytes() }
        }
        when {
            bytes == null -> "No se pudo leer el archivo"
            bytes.isEmpty() -> "El archivo está vacío"
            bytes.size > MAXIMO_BYTES -> "El archivo pesa más de 50 MB"
            else -> {
                val parte = MultipartBody.Part.createFormData("archivo", nombre, CuerpoBytes(bytes))
                val r = contenido.publicar(codigo, unidad, titulo.trim(), tipo, Sesion.nombre, parte)
                if (r.isSuccessful) {
                    sincronizarContenido()   // para que aparezca de inmediato en la unidad
                    null
                } else textoError(r)
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: OutOfMemoryError) {
        "El archivo es demasiado grande"
    } catch (e: Exception) {
        SIN_CONEXION
    }

    // El docente elimina un material publicado. Devuelve null si salió bien, o el error
    suspend fun eliminarMaterial(id: Long): String? = try {
        val r = contenido.eliminar(id)
        if (r.isSuccessful) {
            sincronizarContenido()   // para que desaparezca de la unidad
            null
        } else textoError(r)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        SIN_CONEXION
    }

    // El docente elimina un material de ejemplo (se oculta para todos). Devuelve null si salió bien
    suspend fun ocultarMaterial(codigo: String, unidad: Int, titulo: String): String? = try {
        val r = contenido.ocultar(OcultoDto(codigo, unidad, titulo))
        if (r.isSuccessful) {
            sincronizarContenido()   // para que desaparezca de la unidad
            null
        } else textoError(r)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        SIN_CONEXION
    }

    fun nombreDeArchivo(contexto: Context, uri: Uri): String {
        var nombre: String? = null
        try {
            contexto.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { c -> if (c.moveToFirst()) nombre = c.getString(0) }
        } catch (e: Exception) {
            // si falla, se usa un nombre genérico
        }
        return nombre?.takeIf { it.isNotBlank() } ?: "archivo"
    }

    // Descarga el archivo de un material al celular. Devuelve null si salió bien, o el error
    suspend fun descargarMaterial(contexto: Context, material: Material): String? {
        val id = material.idServidor ?: return "Este material no tiene archivo"
        val destino = Descargas.archivoDe(contexto, material) ?: return "Este material no tiene archivo"
        return try {
            val r = contenido.descargar(id)
            val cuerpo = r.body()
            if (!r.isSuccessful || cuerpo == null) return textoError(r)
            withContext(Dispatchers.IO) {
                destino.parentFile?.mkdirs()
                val temporal = File(destino.parentFile, destino.name + ".parcial")
                cuerpo.byteStream().use { entrada ->
                    temporal.outputStream().use { salida -> entrada.copyTo(salida) }
                }
                if (destino.exists()) destino.delete()
                temporal.renameTo(destino)
            }
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SIN_CONEXION
        }
    }

    // ================= MENSAJES =================
    // Nunca se genera una respuesta automática: solo se guarda lo que escribe cada persona.

    // Mensajes de una conversación. esMio = lo escribió el alumno. null si no hay conexión
    suspend fun conversacion(alumnoId: Int, codigo: String, unidad: Int, material: Int): List<Mensaje>? = try {
        val r = mensajes.conversacion(alumnoId.toLong(), codigo, unidad, material)
        r.body()?.takeIf { r.isSuccessful }?.map { Mensaje(it.texto, !it.deDocente, it.hora) }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

    // Envía un mensaje. Devuelve el mensaje guardado o el error
    suspend fun enviarMensaje(
        alumnoId: Int, codigo: String, unidad: Int, material: Int, texto: String, deDocente: Boolean
    ): Result<Mensaje> = try {
        val r = mensajes.enviar(
            EnviarMensajeRequest(
                alumnoId.toLong(), if (deDocente) nombresAlumnos[alumnoId] ?: "" else Sesion.nombre,
                codigo, unidad, material, texto.trim(), deDocente
            )
        )
        val m = r.body()
        if (r.isSuccessful && m != null) Result.success(Mensaje(m.texto, !m.deDocente, m.hora))
        else Result.failure(Exception(textoError(r)))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(Exception(SIN_CONEXION))
    }

    // Conversaciones del alumno conectado. null si no hay conexión
    suspend fun conversacionesAlumno(): List<Conversacion>? = try {
        val r = mensajes.delAlumno(Sesion.usuarioId)
        r.body()?.takeIf { r.isSuccessful }?.mapNotNull { c ->
            val indice = asignaturas.indexOfFirst { it.codigo == c.codigo }
            if (indice < 0) null
            else Conversacion(indice, c.unidad, c.material, c.ultimoTexto, c.hora, c.respondida)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

    // Nombres de los alumnos que escribieron (para la pantalla de responder)
    private val nombresAlumnos = mutableMapOf<Int, String>()

    fun nombreAlumno(alumnoId: Int): String = nombresAlumnos[alumnoId] ?: "Alumno"

    // Todas las consultas (docente). null si no hay conexión
    suspend fun consultasDocente(): List<ConsultaDocente>? = try {
        val r = mensajes.paraDocente()
        r.body()?.takeIf { r.isSuccessful }?.mapNotNull { c ->
            nombresAlumnos[c.alumnoId.toInt()] = c.alumno
            val indice = asignaturas.indexOfFirst { it.codigo == c.codigo }
            if (indice < 0) null
            else ConsultaDocente(
                c.alumnoId.toInt(), c.alumno, indice, c.unidad, c.material,
                c.ultimoTexto, c.hora, c.sinResponder
            )
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

    // Cuántas consultas esperan respuesta (0 si no hay conexión)
    suspend fun pendientes(): Int = try {
        mensajes.pendientes().body()?.cantidad ?: 0
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        0
    }

    // ¿Responden los microservicios? (para el estado del servidor en el perfil)
    suspend fun servidorConectado(): Boolean = try {
        mensajes.pendientes().isSuccessful && contenido.materiales().isSuccessful
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        false
    }
}