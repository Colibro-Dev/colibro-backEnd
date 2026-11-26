package com.colibro.service;

import com.colibro.model.Libro;
import com.colibro.repository.LibroRepository;
import com.colibro.repository.ReservaRepository;
import com.colibro.repository.PrestamoRepository;
import com.colibro.repository.VentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LibroService {

    private final LibroRepository libroRepository;
    private final ReservaRepository reservaRepository;
    private final PrestamoRepository prestamoRepository;
    private final VentaRepository ventaRepository;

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

        if (libro.getFechaIngreso() == null) {
            libro.setFechaIngreso(LocalDate.now());
        }
        if (libro.getEstado() == null || libro.getEstado().isBlank()) {
            libro.setEstado("DISPONIBLE");
        }

        sincronizarEstadoPorStock(libro);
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

        if (datosNuevos.getTitulo() != null && !datosNuevos.getTitulo().isBlank()) {
            libroExistente.setTitulo(datosNuevos.getTitulo().trim());
        }
        if (datosNuevos.getIsbn() != null && !datosNuevos.getIsbn().isBlank()) {
            libroRepository.findByIsbn(datosNuevos.getIsbn().trim())
                    .filter(otro -> !otro.getIdLibro().equals(id))
                    .ifPresent(otro -> {
                        throw new RuntimeException("Error: Ya existe otro libro registrado con el ISBN: " + datosNuevos.getIsbn());
                    });
            libroExistente.setIsbn(datosNuevos.getIsbn().trim());
        }
        if (datosNuevos.getPrecioLibro() != null) {
            if (datosNuevos.getPrecioLibro().compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("Error: El precio debe ser mayor a cero.");
            }
            libroExistente.setPrecioLibro(datosNuevos.getPrecioLibro());
        }
        if (datosNuevos.getStock() != null) {
            if (datosNuevos.getStock() < 0) {
                throw new RuntimeException("Error: El stock no puede ser negativo.");
            }
            libroExistente.setStock(datosNuevos.getStock());
        }
        if (datosNuevos.getAnioPublicacion() != null) {
            libroExistente.setAnioPublicacion(datosNuevos.getAnioPublicacion());
        }
        if (datosNuevos.getDescripcion() != null) {
            libroExistente.setDescripcion(datosNuevos.getDescripcion());
        }
        if (datosNuevos.getEstado() != null && !datosNuevos.getEstado().isBlank()) {
            libroExistente.setEstado(datosNuevos.getEstado().trim().toUpperCase());
        }

        sincronizarEstadoPorStock(libroExistente);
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
    public boolean estaDisponible(Long id) {
        Libro libro = obtenerPorId(id);
        return libro.getStock() != null
                && libro.getStock() > 0
                && "DISPONIBLE".equalsIgnoreCase(libro.getEstado());
    }

    public Libro actualizarStock(Long id, Integer nuevoStock) {
        if (nuevoStock == null || nuevoStock < 0) {
            throw new RuntimeException("Error: El stock no puede ser negativo.");
        }
        Libro libro = obtenerPorId(id);
        libro.setStock(nuevoStock);
        sincronizarEstadoPorStock(libro);
        return libroRepository.save(libro);
    }

    private void sincronizarEstadoPorStock(Libro libro) {
        if ("INACTIVO".equalsIgnoreCase(libro.getEstado())) return;
        if (libro.getStock() == null || libro.getStock() < 0) {
            throw new RuntimeException("Error: El stock del libro no puede ser negativo.");
        }
        if (libro.getStock() == 0) {
            libro.setEstado("AGOTADO");
        } else if ("AGOTADO".equalsIgnoreCase(libro.getEstado()) || libro.getEstado() == null || libro.getEstado().isBlank()) {
            libro.setEstado("DISPONIBLE");
        }
    }

public Libro agregarStock(Long id, Integer cantidadAgregar) {
    if (cantidadAgregar == null || cantidadAgregar <= 0) {
        throw new RuntimeException("Error: La cantidad a agregar debe ser mayor que 0.");
    }

    Libro libro = libroRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Error: No se encontró el libro con ID " + id));

    int stockActual = libro.getStock() != null ? libro.getStock() : 0;
    int nuevoStock = stockActual + cantidadAgregar;

    libro.setStock(nuevoStock);
    libro.setEstado(nuevoStock > 0 ? "DISPONIBLE" : "AGOTADO");

    return libroRepository.save(libro);
}

public void eliminarLibro(Long id) {
    Libro libro = libroRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Error: No se encontró el libro con ID " + id));
    boolean hasHistory = reservaRepository.existsByIdLibro(id)
            || prestamoRepository.existsByIdLibro(id)
            || ventaRepository.existsByIdLibro(id);
    if (hasHistory) {
        libro.setEstado("INACTIVO");
        libroRepository.save(libro);
        return;
    }
    libroRepository.delete(libro);
}
}
