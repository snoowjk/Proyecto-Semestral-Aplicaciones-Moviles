package com.esucar.contenido.model;

import jakarta.persistence.*;

// Estado de UN material para UN alumno ("Revisado", "Pendiente", "Reproducir").
// Asi cada alumno tiene su propia barra de progreso.
@Entity
@Table(name = "progreso", uniqueConstraints = {
        @UniqueConstraint(name = "uk_progreso", columnNames = {"alumnoId", "codigo", "unidad", "titulo"})
})
public class Progreso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long alumnoId;

    @Column(nullable = false)
    private String codigo;      // codigo de la asignatura

    private int unidad;         // posicion de la unidad

    @Column(nullable = false)
    private String titulo;      // titulo del material

    private String estado;

    protected Progreso() {}

    public Progreso(Long alumnoId, String codigo, int unidad, String titulo, String estado) {
        this.alumnoId = alumnoId;
        this.codigo = codigo;
        this.unidad = unidad;
        this.titulo = titulo;
        this.estado = estado;
    }

    public Long getId() { return id; }
    public Long getAlumnoId() { return alumnoId; }
    public String getCodigo() { return codigo; }
    public int getUnidad() { return unidad; }
    public String getTitulo() { return titulo; }
    public String getEstado() { return estado; }

    public void setEstado(String estado) { this.estado = estado; }
}
