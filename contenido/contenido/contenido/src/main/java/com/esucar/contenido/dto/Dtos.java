package com.esucar.contenido.dto;

public class Dtos {

    public record ProgresoRequest(Long alumnoId, String codigo, Integer unidad, String titulo, String estado) {}

    public record ProgresoResponse(String codigo, int unidad, String titulo, String estado) {}

    public record MaterialResponse(Long id, String codigo, int unidad, String titulo, String tipo,
                                   String nombreArchivo, long tamano, String docente) {}

    public record OcultoDto(String codigo, Integer unidad, String titulo) {}

    public record Mensaje(String mensaje) {}
}