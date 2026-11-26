package com.colibro.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "ventas")
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ventas")
    private Long idVentas;

    @Column(name = "id_libro", nullable = false)
    private Long idLibro;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_libro", referencedColumnName = "id_libro", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_ventas_libro"))
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Libro libro;

    @Column(name = "id_biblioteca", nullable = false)
    private Long idBiblioteca;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_biblioteca", referencedColumnName = "id_biblioteca", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_ventas_biblioteca"))
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Biblioteca biblioteca;

    @Column(name = "id_personal", nullable = false)
    private Long idPersonal;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_personal", referencedColumnName = "id_personal", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_ventas_personal"))
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PersonalBiblioteca personal;

    @Column(name = "fecha_venta", nullable = false)
    private LocalDate fechaVenta;

    @Column(name = "metodo_pago", nullable = false, length = 50)
    private String metodoPago;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;
}
