package com.colibro.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "personal_biblioteca")
@Data
public class PersonalBiblioteca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_personal")
    private Long idPersonal;

    @Column(name = "id_usuario", nullable = false)
    private Long idUsuario;

    @Column(name = "id_biblioteca", nullable = false)
    private Long idBiblioteca;

    @Column(name = "cargo", nullable = false)
    private String cargo;

    @Column(name = "estado", nullable = false)
    private String estado;

    @Column(name = "fecha_asignacion", nullable = false)
    private LocalDate fechaAsignacion;
}