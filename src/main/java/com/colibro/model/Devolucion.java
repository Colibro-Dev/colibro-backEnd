package com.colibro.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import com.fasterxml.jackson.annotation.JsonIgnore;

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

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_prestamo", referencedColumnName = "id_prestamo", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_devoluciones_prestamo"))
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Prestamo prestamo;

    @Column(name = "id_biblioteca", nullable = false)
    private Long idBiblioteca;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_biblioteca", referencedColumnName = "id_biblioteca", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_devoluciones_biblioteca"))
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Biblioteca biblioteca;

    @Column(name = "id_personal", nullable = false)
    private Long idPersonal;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_personal", referencedColumnName = "id_personal", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_devoluciones_personal"))
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PersonalBiblioteca personal;

    @Column(name = "fecha_devolucion", nullable = false)
    private LocalDate fechaDevolucion;

    @Column(name = "tipo_devolucion")
    private String tipoDevolucion;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;
}
