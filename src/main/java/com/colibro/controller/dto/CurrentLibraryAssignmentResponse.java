package com.colibro.controller.dto;

import java.time.LocalDate;

/** Safe view of the authenticated staff member's active library assignment. */
public record CurrentLibraryAssignmentResponse(
        Long idPersonal,
        Long idUsuario,
        Long idBiblioteca,
        String cargo,
        String estado,
        LocalDate fechaAsignacion,
        String nombreBiblioteca,
        String direccion,
        String ciudad,
        String telefono,
        String correo,
        String horario,
        String estadoBiblioteca
) {}