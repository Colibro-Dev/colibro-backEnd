package com.colibro.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "devoluciones")
public class Devolucion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_devolucion")
    private Long idDevolucion;

    @Column(name = "id_prestamo", nullable = false)
    private Long idPrestamo;

    @Column(name = "id_biblioteca", nullable = false)
    private Long idBiblioteca;

    @Column(name = "id_personal", nullable = false)
    private Long idPersonal;

    @Column(name = "fecha_devolucion", nullable = false)
    private LocalDate fechaDevolucion;

    @Column(name = "tipo_devolucion")
    private String tipoDevolucion;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;
}