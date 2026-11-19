package com.colibro.service;

import com.colibro.model.Libro;
import com.colibro.model.Reserva;
import com.colibro.repository.LibroRepository;
import com.colibro.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final LibroRepository libroRepository;

    // Registrar reserva con validaciones de usuario, libro y stock
    public Reserva registrarReserva(Reserva reserva) {
        if (reserva.getIdUsuario() == null) {
            throw new RuntimeException("Error: El ID del usuario es obligatorio para la reserva.");
        }
        if (reserva.getIdLibro() == null) {
            throw new RuntimeException("Error: El ID del libro es obligatorio.");
        }

        // Verificar que el libro exista
        Libro libro = libroRepository.findById(reserva.getIdLibro())
                .orElseThrow(() -> new RuntimeException("Error: No se encontró el libro con ID " + reserva.getIdLibro()));

        // Verificar disponibilidad (stock > 0 y estado disponible)
        if (libro.getStock() <= 0 || !"DISPONIBLE".equalsIgnoreCase(libro.getEstado())) {
            throw new RuntimeException("Error: El libro no se encuentra disponible para reserva en este momento.");
        }

        // Validar fechas
        if (reserva.getFechaReserva() == null) {
            reserva.setFechaReserva(LocalDate.now());
        }
        if (reserva.getFechaExpiracion() == null) {
            // Por defecto, la reserva expira en 3 días
            reserva.setFechaExpiracion(reserva.getFechaReserva().plusDays(3));
        }

        if (reserva.getFechaExpiracion().isBefore(reserva.getFechaReserva())) {
            throw new RuntimeException("Error: La fecha de expiración no puede ser anterior a la fecha de reserva.");
        }

        reserva.setEstado("PENDIENTE");

        // Opcional: Reducir stock temporalmente o dejarlo para cuando se confirme el préstamo. 
        // Por ahora registramos la reserva correctamente.
        return reservaRepository.save(reserva);
    }

    // Listar todas las reservas
    public List<Reserva> listarTodas() {
        return reservaRepository.findAll();
    }

    // Obtener por ID
    public Reserva obtenerPorId(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: No se encontró la reserva con ID " + id));
    }

    // Listar reservas por usuario
    public List<Reserva> listarPorUsuario(Long idUsuario) {
        return reservaRepository.findByIdUsuario(idUsuario);
    }

    // Gestionar / Cambiar estado de la reserva
    public Reserva actualizarEstadoReserva(Long id, String nuevoEstado) {
        Reserva reserva = obtenerPorId(id);
        
        String estadoUpper = nuevoEstado.toUpperCase();
        if (!estadoUpper.equals("PENDIENTE") && !estadoUpper.equals("CONFIRMADA") && 
            !estadoUpper.equals("EXPIRADA") && !estadoUpper.equals("CANCELADA")) {
            throw new RuntimeException("Error: Estado de reserva no válido.");
        }

        reserva.setEstado(estadoUpper);
        return reservaRepository.save(reserva);
    }
}