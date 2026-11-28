package com.colibro.service;

import com.colibro.model.Libro;
import com.colibro.model.Reserva;
import com.colibro.repository.LibroRepository;
import com.colibro.repository.ReservaRepository;
import com.colibro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ReservaService {

    private static final Set<String> ESTADOS_VALIDOS = Set.of("ACTIVA", "EXPIRADA", "CANCELADA", "COMPLETADA");

    private final ReservaRepository reservaRepository;
    private final LibroRepository libroRepository;
    private final UserRepository userRepository;

    public Reserva registrarReserva(Reserva reserva) {
        if (reserva.getIdUsuario() == null) {
            throw new RuntimeException("Error: El ID del usuario es obligatorio para la reserva.");
        }
        if (reserva.getIdLibro() == null) {
            throw new RuntimeException("Error: El ID del libro es obligatorio.");
        }

        // Validar que el usuario exista
        if (!userRepository.existsById(reserva.getIdUsuario())) {
            throw new RuntimeException("Error: No se encontró el usuario con ID " + reserva.getIdUsuario());
        }

        // Validar que el libro exista
        Libro libro = libroRepository.findById(reserva.getIdLibro())
                .orElseThrow(() -> new RuntimeException("Error: No se encontró el libro con ID " + reserva.getIdLibro()));

        // Validar situación/disponibilidad y stock del libro
        if (libro.getStock() == null || libro.getStock() <= 0 || !"DISPONIBLE".equalsIgnoreCase(libro.getEstado())) {
            throw new RuntimeException("Error: El libro no se encuentra disponible para reserva en este momento.");
        }

        // Validar y asignar fechas
        LocalDate fechaReserva = (reserva.getFechaReserva() != null) ? reserva.getFechaReserva() : LocalDate.now();
        LocalDate fechaExpiracion = (reserva.getFechaExpiracion() != null)
                ? reserva.getFechaExpiracion()
                : fechaReserva.plusDays(3);

        if (fechaExpiracion.isBefore(fechaReserva)) {
            throw new RuntimeException("Error: La fecha de expiración no puede ser anterior a la fecha de reserva.");
        }

        reserva.setFechaReserva(fechaReserva);
        reserva.setFechaExpiracion(fechaExpiracion);
        reserva.setEstado("ACTIVA");

        return reservaRepository.save(reserva);
    }

    public List<Reserva> listarPorBiblioteca(Long idBiblioteca) {
        List<Long> idsLibro = libroRepository.findByIdBiblioteca(idBiblioteca).stream()
                .map(Libro::getIdLibro).toList();
        if (idsLibro.isEmpty()) return List.of();
        List<Reserva> reservas = reservaRepository.findByIdLibroIn(idsLibro);
        reservas.forEach(this::expirarSiVencio);
        return reservas;
    }

    public List<Reserva> listarTodas() {
        List<Reserva> reservas = reservaRepository.findAll();
        reservas.forEach(this::expirarSiVencio);
        return reservas;
    }

    public Reserva obtenerPorId(Long id) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: No se encontró la reserva con ID " + id));
        return expirarSiVencio(reserva);
    }

    // Fila 16: Consultar reservas por usuario y gestionar estados y expiración
    public List<Reserva> listarPorUsuario(Long idUsuario) {
        if (!userRepository.existsById(idUsuario)) {
            throw new RuntimeException("Error: No se encontró el usuario con ID " + idUsuario);
        }
        List<Reserva> reservas = reservaRepository.findByIdUsuario(idUsuario);
        reservas.forEach(this::expirarSiVencio);
        return reservas;
    }

    // Fila 16: Gestionar / Cambiar estado de la reserva
    public Reserva actualizarEstadoReserva(Long id, String nuevoEstado) {
        Reserva reserva = obtenerPorId(id);

        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            throw new RuntimeException("Error: El nuevo estado es obligatorio.");
        }

        String estadoUpper = nuevoEstado.trim().toUpperCase();
        if (!ESTADOS_VALIDOS.contains(estadoUpper)) {
            throw new RuntimeException("Error: Estado de reserva no válido. Use: ACTIVA, EXPIRADA, CANCELADA o COMPLETADA.");
        }

        reserva.setEstado(estadoUpper);
        return reservaRepository.save(reserva);
    }

    private Reserva expirarSiVencio(Reserva reserva) {
        if ("ACTIVA".equalsIgnoreCase(reserva.getEstado())
                && reserva.getFechaExpiracion() != null
                && reserva.getFechaExpiracion().isBefore(LocalDate.now())) {
            reserva.setEstado("EXPIRADA");
            return reservaRepository.save(reserva);
        }
        return reserva;
    }

    public void eliminarReserva(Long id) {
    Reserva reserva = reservaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Error: No se encontró la reserva con ID " + id));
    reservaRepository.delete(reserva);
}
}