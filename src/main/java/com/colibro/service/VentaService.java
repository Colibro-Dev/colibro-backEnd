package com.colibro.service;

import com.colibro.model.Libro;
import com.colibro.model.Venta;
import com.colibro.repository.LibroRepository;
import com.colibro.repository.VentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VentaService {

    private final VentaRepository ventaRepository;
    private final LibroRepository libroRepository;

    // Registrar venta, validar empleado/biblioteca/libro y actualizar inventario
    @Transactional
    public Venta registrarVenta(Venta venta) {
        if (venta.getIdLibro() == null) {
            throw new RuntimeException("Error: El ID del libro es obligatorio para la venta.");
        }
        if (venta.getIdBiblioteca() == null) {
            throw new RuntimeException("Error: El ID de la biblioteca es obligatorio.");
        }
        if (venta.getIdPersonal() == null) {
            throw new RuntimeException("Error: El ID del personal (empleado) es obligatorio.");
        }
        if (venta.getMetodoPago() == null || venta.getMetodoPago().isBlank()) {
            throw new RuntimeException("Error: El método de pago es obligatorio.");
        }

        // Verificar que el libro exista
        Libro libro = libroRepository.findById(venta.getIdLibro())
                .orElseThrow(() -> new RuntimeException("Error: No se encontró el libro con ID " + venta.getIdLibro()));

        // Validar disponibilidad de stock
        if (libro.getStock() <= 0 || !"DISPONIBLE".equalsIgnoreCase(libro.getEstado())) {
            throw new RuntimeException("Error: El libro no tiene stock disponible para la venta.");
        }

        // Fecha de venta por defecto hoy
        if (venta.getFechaVenta() == null) {
            venta.setFechaVenta(LocalDate.now());
        }

        // Actualizar inventario (Reducir stock en 1)
        int nuevoStock = libro.getStock() - 1;
        libro.setStock(nuevoStock);
        if (nuevoStock == 0) {
            libro.setEstado("AGOTADO");
        }
        libroRepository.save(libro);

        // Guardar la venta
        return ventaRepository.save(venta);
    }

    // Listar todas las ventas
    public List<Venta> listarTodas() {
        return ventaRepository.findAll();
    }

    // Obtener venta por ID
    public Venta obtenerPorId(Long id) {
        return ventaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: No se encontró la venta con ID " + id));
    }

    // Listar ventas por biblioteca
    public List<Venta> listarPorBiblioteca(Long idBiblioteca) {
        return ventaRepository.findByIdBiblioteca(idBiblioteca);
    }
}