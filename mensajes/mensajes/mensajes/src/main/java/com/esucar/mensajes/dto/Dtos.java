package com.esucar.mensajes.dto;

public class Dtos {

    // Lo que manda la app para enviar un mensaje
    public record EnviarRequest(Long alumnoId, String alumnoNombre, String codigo,
                                Integer unidad, Integer material, String texto, Boolean deDocente) {}

    public record MensajeResponse(Long id, String texto, boolean deDocente, String hora) {}

    // Una fila de la lista "Mensajes" del alumno
    public record ConversacionResponse(String codigo, int unidad, int material,
                                       String ultimoTexto, String hora, boolean respondida) {}

    // Una fila de la lista "Consultas de alumnos" del docente
    public record ConsultaResponse(Long alumnoId, String alumno, String codigo, int unidad, int material,
                                   String ultimoTexto, String hora, boolean sinResponder) {}

    public record Cantidad(int cantidad) {}

    public record Mensaje(String mensaje) {}
}
