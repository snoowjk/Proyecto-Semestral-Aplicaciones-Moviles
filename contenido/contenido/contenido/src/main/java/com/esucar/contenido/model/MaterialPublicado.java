package com.esucar.contenido.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// Material que un docente sube a una unidad (con su archivo)
@Entity
@Table(name = "materiales")
public class MaterialPublicado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String codigo;          // asignatura

    private int unidad;             // posicion de la unidad

    @Column(nullable = false)
    private String titulo;

    private String tipo;            // "PDF", "PPTX" o "Video"

    private String nombreArchivo;   // nombre original, ej. "guia.pdf"

    private String archivoGuardado; // nombre con el que se guardo en la carpeta

    private long tamano;            // en bytes

    private String docente;

    private LocalDateTime fecha;

    protected MaterialPublicado() {}

    public MaterialPublicado(String codigo, int unidad, String titulo, String tipo,
                             String nombreArchivo, String archivoGuardado, long tamano, String docente) {
        this.codigo = codigo;
        this.unidad = unidad;
        this.titulo = titulo;
        this.tipo = tipo;
        this.nombreArchivo = nombreArchivo;
        this.archivoGuardado = archivoGuardado;
        this.tamano = tamano;
        this.docente = docente;
        this.fecha = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public int getUnidad() { return unidad; }
    public String getTitulo() { return titulo; }
    public String getTipo() { return tipo; }
    public String getNombreArchivo() { return nombreArchivo; }
    public String getArchivoGuardado() { return archivoGuardado; }
    public long getTamano() { return tamano; }
    public String getDocente() { return docente; }
    public LocalDateTime getFecha() { return fecha; }
}
