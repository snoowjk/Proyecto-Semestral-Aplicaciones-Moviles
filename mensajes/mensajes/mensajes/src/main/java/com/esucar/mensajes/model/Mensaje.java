package com.esucar.mensajes.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// Cada mensaje pertenece a la conversacion de un alumno sobre un material:
// asignatura (codigo) + unidad + material (posiciones dentro de la app)
@Entity
@Table(name = "mensajes", indexes = {
        @Index(name = "idx_conversacion", columnList = "alumnoId, codigo, unidad, material")
})
public class Mensaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long alumnoId;

    private String alumnoNombre;

    @Column(nullable = false)
    private String codigo;       // ej. "DIN201"

    private int unidad;          // posicion de la unidad
    private int material;        // posicion del material

    @Column(nullable = false, length = 1000)
    private String texto;

    private boolean deDocente;   // true = lo escribio el docente

    private LocalDateTime fecha;

    protected Mensaje() {}

    public Mensaje(Long alumnoId, String alumnoNombre, String codigo, int unidad, int material,
                   String texto, boolean deDocente) {
        this.alumnoId = alumnoId;
        this.alumnoNombre = alumnoNombre;
        this.codigo = codigo;
        this.unidad = unidad;
        this.material = material;
        this.texto = texto;
        this.deDocente = deDocente;
        this.fecha = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getAlumnoId() { return alumnoId; }
    public String getAlumnoNombre() { return alumnoNombre; }
    public String getCodigo() { return codigo; }
    public int getUnidad() { return unidad; }
    public int getMaterial() { return material; }
    public String getTexto() { return texto; }
    public boolean isDeDocente() { return deDocente; }
    public LocalDateTime getFecha() { return fecha; }
}
