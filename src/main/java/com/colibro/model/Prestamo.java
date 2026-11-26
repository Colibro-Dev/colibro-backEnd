
package com.colibro.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "prestamos")
public class Prestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_prestamo")
    private Long idPrestamo;

    @Column(name = "id_usuario", nullable = false)
    private Long idUsuario;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", referencedColumnName = "id_usuario", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_prestamos_usuario"))
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User usuario;

    @Column(name = "id_libro", nullable = false)
    private Long idLibro;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_libro", referencedColumnName = "id_libro", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_prestamos_libro"))
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Libro libro;

    @Column(name = "id_biblioteca", nullable = false)
    private Long idBiblioteca;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_biblioteca", referencedColumnName = "id_biblioteca", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_prestamos_biblioteca"))
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Biblioteca biblioteca;

    @Column(name = "id_personal", nullable = false)
    private Long idPersonal;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_personal", referencedColumnName = "id_personal", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_prestamos_personal"))
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PersonalBiblioteca personal;

    @Column(name = "fecha_prestamo", nullable = false)
    private LocalDate fechaPrestamo;

    @Column(name = "fecha_limite", nullable = false)
    private LocalDate fechaLimite;

    @Column(name = "fecha_devolucion")
    private LocalDate fechaDevolucion;

    @Column(name = "precio_prestamo", precision = 10, scale = 2)
    private BigDecimal precioPrestamo;

    @Column(name = "estado", nullable = false)
    private String estado;
}
