package com.colibro.service;

import com.colibro.model.Libro;
import com.colibro.model.Venta;
import com.colibro.repository.BibliotecaRepository;
import com.colibro.repository.LibroRepository;
import com.colibro.repository.PersonalBibliotecaRepository;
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
    private final BibliotecaRepository bibliotecaRepository;
    private final PersonalBibliotecaRepository personalBibliotecaRepository;

    // Registrar venta validando entidades, disponibilidad, datos y actualizando inventario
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

        // Validar existencia de empleado (personal), biblioteca y libro
        if (!personalBibliotecaRepository.existsById(venta.getIdPersonal())) {
            throw new RuntimeException("Error: No se encontró el personal de biblioteca con ID " + venta.getIdPersonal());
        }
        if (!bibliotecaRepository.existsById(venta.getIdBiblioteca())) {
            throw new RuntimeException("Error: No se encontró la biblioteca con ID " + venta.getIdBiblioteca());
        }
        Libro libro = libroRepository.findById(venta.getIdLibro())
                .orElseThrow(() -> new RuntimeException("Error: No se encontró el libro con ID " + venta.getIdLibro()));

        if (!venta.getIdBiblioteca().equals(libro.getIdBiblioteca())) {
            throw new RuntimeException("Error: El libro no pertenece a la biblioteca indicada para la venta.");
        }

        // Validar disponibilidad y stock del libro
        if (libro.getStock() == null || libro.getStock() <= 0 || !"DISPONIBLE".equalsIgnoreCase(libro.getEstado())) {
            throw new RuntimeException("Error: El libro no tiene stock disponible para la venta.");
        }

        // Registrar fecha, método de pago y observaciones
        if (venta.getFechaVenta() == null) {
            venta.setFechaVenta(LocalDate.now());
        }
        venta.setMetodoPago(venta.getMetodoPago().trim().toUpperCase());
        if (venta.getObservaciones() != null) {
            venta.setObservaciones(venta.getObservaciones().trim());
        }

        // Actualizar inventario (descontar stock y marcar AGOTADO si llega a 0)
        int nuevoStock = libro.getStock() - 1;
        libro.setStock(nuevoStock);
        if (nuevoStock == 0) {
            libro.setEstado("AGOTADO");
        }
        libroRepository.save(libro);

        return ventaRepository.save(venta);
    }

    // Consultar historial general de ventas
    public List<Venta> listarTodas() {
        return ventaRepository.findAll();
    }

    // Consultar detalle de venta por ID
    public Venta obtenerPorId(Long id) {
        return ventaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: No se encontró la venta con ID " + id));
    }

    // Consultar historial de ventas por biblioteca
    public List<Venta> listarPorBiblioteca(Long idBiblioteca) {
        return ventaRepository.findByIdBiblioteca(idBiblioteca);
    }

    public void eliminarVenta(Long id) {
    Venta venta = ventaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Error: No se encontró la venta con ID " + id));
    ventaRepository.delete(venta);
}
}