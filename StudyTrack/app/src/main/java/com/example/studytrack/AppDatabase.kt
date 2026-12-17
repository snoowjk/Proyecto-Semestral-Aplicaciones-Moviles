package com.example.studytrack

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import java.security.MessageDigest

// ---------- TABLAS (Room = copia local en el celular) ----------

@Entity(tableName = "docente", indices = [Index(value = ["correo"], unique = true)])
data class DocenteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val correo: String,
    val contrasena: String   // hash
)

// Un docente tiene muchas asignaturas (1 a N)
@Entity(
    tableName = "asignatura",
    foreignKeys = [ForeignKey(DocenteEntity::class, ["id"], ["docenteId"])],
    indices = [Index("docenteId")]
)
data class AsignaturaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val codigo: String,
    val descripcion: String,
    val progreso: Float,
    val docenteId: Int
)

@Entity(tableName = "alumno", indices = [Index(value = ["correo"], unique = true)])
data class AlumnoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val correo: String,
    val contrasena: String
)

// Tabla intermedia: muchos alumnos en muchas asignaturas (N a N)
@Entity(
    tableName = "alumno_asignatura",
    primaryKeys = ["alumnoId", "asignaturaId"],
    foreignKeys = [
        ForeignKey(AlumnoEntity::class, ["id"], ["alumnoId"]),
        ForeignKey(AsignaturaEntity::class, ["id"], ["asignaturaId"])
    ],
    indices = [Index("asignaturaId")]
)
data class AlumnoAsignaturaEntity(val alumnoId: Int, val asignaturaId: Int)

// Una asignatura tiene muchos materiales (1 a N)
@Entity(
    tableName = "material",
    foreignKeys = [ForeignKey(AsignaturaEntity::class, ["id"], ["asignaturaId"])],
    indices = [Index("asignaturaId")]
)
data class MaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val asignaturaId: Int,
    val unidad: Int,
    val titulo: String,
    val estado: String
)

// Avance de CADA alumno (copia local del servidor, sirve sin internet)
@Entity(tableName = "progreso", primaryKeys = ["alumnoId", "codigo", "unidad", "titulo"])
data class ProgresoEntity(
    val alumnoId: Int,
    val codigo: String,
    val unidad: Int,
    val titulo: String,
    val estado: String
)

// Materiales que publicaron los docentes (copia local para verlos sin internet)
@Entity(tableName = "material_publicado")
data class MaterialPublicadoEntity(
    @PrimaryKey val id: Long,
    val codigo: String,
    val unidad: Int,
    val titulo: String,
    val tipo: String,
    val nombreArchivo: String,
    val tamano: Long,
    val docente: String
)

// Materiales de ejemplo que el docente eliminó (copia local)
@Entity(tableName = "material_oculto", primaryKeys = ["codigo", "unidad", "titulo"])
data class MaterialOcultoEntity(val codigo: String, val unidad: Int, val titulo: String)

// ---------- DAO (las consultas) ----------

@Dao
interface StudyDao {
    @Insert fun insertarDocente(d: DocenteEntity): Long
    @Insert fun insertarAsignatura(a: AsignaturaEntity): Long
    @Insert fun insertarAlumno(a: AlumnoEntity): Long
    @Insert(onConflict = OnConflictStrategy.IGNORE) fun insertarRelacion(r: AlumnoAsignaturaEntity)
    @Insert fun insertarMateriales(lista: List<MaterialEntity>)

    @Query("SELECT COUNT(*) FROM asignatura") fun contarAsignaturas(): Int
    @Query("SELECT * FROM asignatura ORDER BY id") fun todasAsignaturas(): List<AsignaturaEntity>

    @Query("SELECT id FROM asignatura WHERE codigo = :codigo LIMIT 1")
    fun idPorCodigo(codigo: String): Int?

    @Query("SELECT * FROM alumno WHERE correo = :correo LIMIT 1")
    fun alumnoPorCorreo(correo: String): AlumnoEntity?

    @Query("SELECT * FROM alumno WHERE id = :id LIMIT 1")
    fun alumnoPorId(id: Int): AlumnoEntity?

    @Query("SELECT * FROM docente WHERE correo = :correo LIMIT 1")
    fun docentePorCorreo(correo: String): DocenteEntity?

    @Query("UPDATE alumno SET contrasena = :hash WHERE correo = :correo")
    fun actualizarContrasena(correo: String, hash: String)

    @Query("DELETE FROM alumno_asignatura WHERE alumnoId = :alumnoId")
    fun borrarRelacionesDe(alumnoId: Int)

    @Query("DELETE FROM alumno WHERE id = :id")
    fun borrarAlumno(id: Int)

    // JOIN: asignaturas en las que está matriculado un alumno
    @Query(
        "SELECT a.* FROM asignatura a " +
                "INNER JOIN alumno_asignatura aa ON a.id = aa.asignaturaId " +
                "WHERE aa.alumnoId = :alumnoId ORDER BY a.id"
    )
    fun asignaturasDeAlumno(alumnoId: Int): List<AsignaturaEntity>

    // ----- progreso por alumno -----
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun guardarProgreso(p: ProgresoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun guardarProgresos(lista: List<ProgresoEntity>)

    @Query("SELECT * FROM progreso WHERE alumnoId = :alumnoId")
    fun progresoDe(alumnoId: Int): List<ProgresoEntity>

    // ----- materiales publicados -----
    @Query("SELECT * FROM material_publicado ORDER BY id")
    fun materialesPublicados(): List<MaterialPublicadoEntity>

    @Query("DELETE FROM material_publicado")
    fun borrarMaterialesPublicados()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertarMaterialesPublicados(lista: List<MaterialPublicadoEntity>)

    // ----- materiales de ejemplo ocultos -----
    @Query("SELECT * FROM material_oculto")
    fun materialesOcultos(): List<MaterialOcultoEntity>

    @Query("DELETE FROM material_oculto")
    fun borrarOcultos()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertarOcultos(lista: List<MaterialOcultoEntity>)
}

// ---------- BASE DE DATOS ----------

@Database(
    entities = [
        DocenteEntity::class, AsignaturaEntity::class, AlumnoEntity::class,
        AlumnoAsignaturaEntity::class, MaterialEntity::class,
        ProgresoEntity::class, MaterialPublicadoEntity::class, MaterialOcultoEntity::class
    ],
    version = 9,   // se agregó la tabla de materiales ocultos
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): StudyDao

    companion object {
        lateinit var instancia: AppDatabase

        fun iniciar(context: Context) {
            instancia = Room.databaseBuilder(
                context.applicationContext, AppDatabase::class.java, "studytrack_room.db"
            )
                .allowMainThreadQueries()
                .fallbackToDestructiveMigration(true) // si cambia la versión, recrea la base
                .build()
        }
    }
}

// ---------- SESIÓN (quién está conectado) ----------

object Sesion {
    var usuarioId: Long = -1      // id en el servidor (alumno o docente)
    var alumnoId: Int = -1        // -1 si es docente
    var nombre: String = ""
    var correo: String = ""       // correo con el que inició sesión (se muestra en el perfil)
    var esDocente: Boolean = false

    // Hay sesión si alguien inició sesión
    val activa: Boolean get() = nombre.isNotEmpty()
}

// ---------- REPOSITORIO (datos locales que usan las pantallas) ----------

object Repositorio {
    private val dao get() = AppDatabase.instancia.dao()

    private fun hash(texto: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(texto.toByteArray())
            .joinToString("") { "%02x".format(it) }

    // Llena la base la primera vez que se abre la app
    fun sembrarSiVacio() {
        if (dao.contarAsignaturas() > 0) return

        val docenteId = dao.insertarDocente(
            DocenteEntity(nombre = "Carlos Rojas", correo = "docente@esucar.cl", contrasena = hash("Docente123"))
        ).toInt()

        asignaturas.forEach { a ->
            val asignaturaId = dao.insertarAsignatura(
                AsignaturaEntity(
                    nombre = a.nombre, codigo = a.codigo, descripcion = a.descripcion,
                    progreso = a.progreso, docenteId = docenteId
                )
            ).toInt()

            val materiales = a.unidades.flatMapIndexed { i, unidad ->
                unidad.materiales.map {
                    MaterialEntity(asignaturaId = asignaturaId, unidad = i, titulo = it.titulo, estado = it.estado)
                }
            }
            dao.insertarMateriales(materiales)
        }
    }

    // (Versión local antigua del registro. La app ahora usa Servidor.registrar)
    fun registrar(nombre: String, correo: String, clave: String): String? {
        val correoLimpio = correo.trim().lowercase()
        if (dao.alumnoPorCorreo(correoLimpio) != null || dao.docentePorCorreo(correoLimpio) != null)
            return "Ese correo ya está registrado"
        val id = dao.insertarAlumno(
            AlumnoEntity(nombre = nombre.trim(), correo = correoLimpio, contrasena = hash(clave))
        ).toInt()
        dao.todasAsignaturas().forEach { dao.insertarRelacion(AlumnoAsignaturaEntity(id, it.id)) }
        return null
    }

    // (Versión local antigua del login. La app ahora usa Servidor.iniciarSesion)
    fun iniciarSesion(correo: String, clave: String): Boolean {
        val correoLimpio = correo.trim().lowercase()
        val alumno = dao.alumnoPorCorreo(correoLimpio)
        if (alumno != null && alumno.contrasena == hash(clave)) {
            Sesion.alumnoId = alumno.id
            Sesion.nombre = alumno.nombre
            Sesion.esDocente = false
            return true
        }
        val docente = dao.docentePorCorreo(correoLimpio)
        if (docente != null && docente.contrasena == hash(clave)) {
            Sesion.alumnoId = -1
            Sesion.nombre = docente.nombre
            Sesion.esDocente = true
            return true
        }
        return false
    }

    fun cerrarSesion() {
        Sesion.usuarioId = -1
        Sesion.alumnoId = -1
        Sesion.nombre = ""
        Sesion.correo = ""
        Sesion.esDocente = false
    }

    // ---------- RECUPERAR CONTRASEÑA (local) ----------
    private var codigoRecuperacion = ""
    private var correoRecuperacion = ""

    fun solicitarCodigo(correo: String): String? {
        val correoLimpio = correo.trim().lowercase()
        if (dao.alumnoPorCorreo(correoLimpio) == null) return null
        codigoRecuperacion = (100000..999999).random().toString()
        correoRecuperacion = correoLimpio
        return codigoRecuperacion
    }

    fun restablecerClave(codigo: String, nuevaClave: String): Boolean {
        if (correoRecuperacion.isEmpty() || codigo.trim() != codigoRecuperacion) return false
        dao.actualizarContrasena(correoRecuperacion, hash(nuevaClave))
        codigoRecuperacion = ""
        correoRecuperacion = ""
        return true
    }

    fun asignaturasDelAlumno(): List<AsignaturaEntity> = dao.asignaturasDeAlumno(Sesion.alumnoId)

    // El alumno que entra por el servidor también debe existir en Room
    fun matricularLocal(id: Int, nombre: String, correo: String) {
        val porCorreo = dao.alumnoPorCorreo(correo)
        if (porCorreo != null && porCorreo.id != id) {
            dao.borrarRelacionesDe(porCorreo.id)
            dao.borrarAlumno(porCorreo.id)
        }
        if (dao.alumnoPorId(id) == null) {
            dao.insertarAlumno(AlumnoEntity(id = id, nombre = nombre, correo = correo, contrasena = ""))
        }
        dao.todasAsignaturas().forEach { dao.insertarRelacion(AlumnoAsignaturaEntity(id, it.id)) }
    }

    // ---------- PROGRESO (de cada alumno) ----------

    // Deja todo "sin revisar" y aplica lo que ESTE alumno ya estudió
    fun cargarEstados() {
        val guardado = if (Sesion.alumnoId > 0) dao.progresoDe(Sesion.alumnoId) else emptyList()
        val porClave = guardado.associateBy { "${it.codigo}|${it.unidad}|${it.titulo}" }

        asignaturas.forEach { a ->
            a.unidades.forEachIndexed { i, unidad ->
                unidad.materiales.forEach { m ->
                    m.estado = porClave["${a.codigo}|$i|${m.titulo}"]?.estado ?: m.estadoSinRevisar
                }
            }
        }
    }

    // Lo llama la pantalla de detalle al marcar un material como estudiado
    fun guardarEstado(codigoAsignatura: String, indiceUnidad: Int, titulo: String, estado: String) {
        if (Sesion.alumnoId <= 0) return
        dao.guardarProgreso(ProgresoEntity(Sesion.alumnoId, codigoAsignatura, indiceUnidad, titulo, estado))
        Servidor.enviarProgreso(codigoAsignatura, indiceUnidad, titulo, estado)
    }

    fun guardarProgresoDelServidor(lista: List<ProgresoEntity>) {
        dao.guardarProgresos(lista)
    }

    // ---------- MATERIALES PUBLICADOS Y OCULTOS ----------

    fun guardarPublicadosLocal(lista: List<MaterialPublicadoEntity>) {
        dao.borrarMaterialesPublicados()
        dao.insertarMaterialesPublicados(lista)
    }

    fun guardarOcultosLocal(lista: List<MaterialOcultoEntity>) {
        dao.borrarOcultos()
        dao.insertarOcultos(lista)
    }

    // Lista de materiales publicados (para que el docente vea lo que subió)
    fun materialesPublicados(): List<MaterialPublicadoEntity> = dao.materialesPublicados()

    // Pone los materiales publicados al final de cada unidad
    // y quita los de ejemplo que el docente eliminó
    fun aplicarPublicados() {
        val publicados = dao.materialesPublicados()
        val ocultos = dao.materialesOcultos().map { "${it.codigo}|${it.unidad}|${it.titulo}" }.toSet()

        asignaturas.forEach { a ->
            a.unidades.forEachIndexed { i, u ->
                u.materiales.removeAll { it.idServidor != null }
                u.materiales.removeAll { "${a.codigo}|$i|${it.titulo}" in ocultos }
            }
        }
        publicados.forEach { p ->
            val unidad = asignaturas.firstOrNull { it.codigo == p.codigo }?.unidades?.getOrNull(p.unidad)
                ?: return@forEach
            unidad.materiales.add(
                materialPublicado(p.id, p.titulo, p.tipo, p.tamano, p.nombreArchivo, p.docente)
            )
        }
    }
}