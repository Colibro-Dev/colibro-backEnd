package com.colibro.controller.dto;

public record UserProfileUpdateRequest(
        String nombre,
        String apellido,
        String correo,
        String telefono
) {
}
