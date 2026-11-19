package com.colibro.service;

import com.colibro.model.Libro;
import com.colibro.repository.LibroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LibroService {

    private final LibroRepository libroRepository;

    // 1. Registrar libro con restricciones (ISBN único, precio > 0, stock >= 0, campos obligatorios)
    public Libro registrarLibro(Libro libro) {
        if (libro.getTitulo() == null || libro.getTitulo().isBlank()) {
            throw new RuntimeException("Error: El título del libro es obligatorio.");
        }
        if (libro.getIsbn() == null || libro.getIsbn().isBlank()) {
            throw new RuntimeException("Error: El ISBN es obligatorio.");
        }
        if (libroRepository.findByIsbn(libro.getIsbn()).isPresent()) {
            throw new RuntimeException("Error: Ya existe un libro registrado con el ISBN: " + libro.getIsbn());
        }
        if (libro.getPrecioLibro() == null || libro.getPrecioLibro().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Error: El precio del libro debe ser mayor a cero.");
        }
        if (libro.getStock() == null || libro.getStock() < 0) {
            throw new RuntimeException("Error: El stock no puede ser negativo.");
        }

        // Valores por defecto
        if (libro.getFechaIngreso() == null) {
            libro.setFechaIngreso(LocalDate.now());
        }
        if (libro.getEstado() == null || libro.getEstado().isBlank()) {
            libro.setEstado("DISPONIBLE");
        }

        return libroRepository.save(libro);
    }

    // 2. Listar todos los libros
    public List<Libro> listarTodos() {
        return libroRepository.findAll();
    }

    // 3. Obtener por ID
    public Libro obtenerPorId(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Libro no encontrado con ID: " + id));
    }

    // 4. Actualizar libro (CRUD)
    public Libro actualizarLibro(Long id, Libro datosNuevos) {
        Libro libroExistente = obtenerPorId(id);

        if (datosNuevos.getPrecioLibro() != null && datosNuevos.getPrecioLibro().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Error: El precio debe ser mayor a cero.");
        }
        if (datosNuevos.getStock() != null && datosNuevos.getStock() < 0) {
            throw new RuntimeException("Error: El stock no puede ser negativo.");
        }

        libroExistente.setTitulo(datosNuevos.getTitulo());
        libroExistente.setIsbn(datosNuevos.getIsbn());
        libroExistente.setAnioPublicacion(datosNuevos.getAnioPublicacion());
        libroExistente.setDescripcion(datosNuevos.getDescripcion());
        libroExistente.setPrecioLibro(datosNuevos.getPrecioLibro());
        libroExistente.setStock(datosNuevos.getStock());
        libroExistente.setEstado(datosNuevos.getEstado());

        return libroRepository.save(libroExistente);
    }

    // 5. Filtros requeridos por el sistema
    public List<Libro> listarPorBiblioteca(Long idBiblioteca) {
        return libroRepository.findByIdBiblioteca(idBiblioteca);
    }

    public List<Libro> listarPorCategoria(Long idCategoria) {
        return libroRepository.findByIdCategoria(idCategoria);
    }

    public List<Libro> listarPorClasificacion(Long idClasificacion) {
        return libroRepository.findByIdClasificacion(idClasificacion);
    }

    // 6. Consultar disponibilidad y actualizar inventario (Stock)
    public Libro actualizarStock(Long id, Integer nuevoStock) {
        Libro libro = obtenerPorId(id);
        if (nuevoStock < 0) {
            throw new RuntimeException("Error: El stock no puede ser negativo.");
        }
        libro.setStock(nuevoStock);
        if (nuevoStock == 0) {
            libro.setEstado("AGOTADO");
        } else if (libro.getEstado().equals("AGOTADO") && nuevoStock > 0) {
            libro.setEstado("DISPONIBLE");
        }
        return libroRepository.save(libro);
    }
}