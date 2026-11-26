package com.colibro.controller.dto;

/** Campos que el cliente puede proporcionar para registrar un usuario normal. */
public record UserRegistrationRequest(
        String nombre,
        String apellido,
        String correo,
        String contrasena,
        String telefono,
        String identificacion
) {
}
