package com.esucar.usuarios.dto;

public class Dtos {
    public record RegistroRequest(String nombre, String correo, String clave, String rol, String codigoDocente) {}
    public record LoginRequest(String correo, String clave) {}
    public record UsuarioResponse(Long id, String nombre, String correo, String rol) {}
    public record Mensaje(String mensaje) {}
}