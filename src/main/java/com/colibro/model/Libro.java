package com.colibro.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "libros")
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_libro")
    private Long idLibro;

    @Column(name = "id_categoria", nullable = false)
    private Long idCategoria;

    @Column(name = "id_clasificacion", nullable = false)
    private Long idClasificacion;

    @Column(name = "id_biblioteca", nullable = false)
    private Long idBiblioteca;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @Column(name = "isbn", unique = true, nullable = false, length = 50)
    private String isbn;

    @Column(name = "anio_publicacion")
    private Integer anioPublicacion;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "precio_libro", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioLibro;

    @Column(name = "stock", nullable = false)
    private Integer stock = 0;

    @Column(name = "fecha_ingreso")
    private LocalDate fechaIngreso;

    @Column(name = "estado", nullable = false, length = 30)
    private String estado = "DISPONIBLE";
}