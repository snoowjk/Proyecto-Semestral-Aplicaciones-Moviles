package com.esucar.contenido.model;

import jakarta.persistence.*;

// Material de ejemplo que el docente eliminó: ya no se muestra a nadie
@Entity
@Table(name = "materiales_ocultos", uniqueConstraints = {
        @UniqueConstraint(name = "uk_oculto", columnNames = {"codigo", "unidad", "titulo"})
})
public class MaterialOculto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String codigo;     // asignatura

    private int unidad;        // posición de la unidad

    @Column(nullable = false)
    private String titulo;     // título del material

    protected MaterialOculto() {}

    public MaterialOculto(String codigo, int unidad, String titulo) {
        this.codigo = codigo;
        this.unidad = unidad;
        this.titulo = titulo;
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public int getUnidad() { return unidad; }
    public String getTitulo() { return titulo; }
}