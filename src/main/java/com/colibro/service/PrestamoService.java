package com.colibro.service;

import com.colibro.model.Prestamo;
import com.colibro.repository.PrestamoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PrestamoService {

    private final PrestamoRepository prestamoRepository;

    public PrestamoService(PrestamoRepository prestamoRepository) {
        this.prestamoRepository = prestamoRepository;
    }

    public List<Prestamo> listarTodos() {
        return prestamoRepository.findAll();
    }

    public Prestamo buscarPorId(Long id) {
        return prestamoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Préstamo no encontrado"));
    }

    public List<Prestamo> listarPorUsuario(Long idUsuario) {
        return prestamoRepository.findByIdUsuario(idUsuario);
    }

    public List<Prestamo> listarPorBiblioteca(Long idBiblioteca) {
        return prestamoRepository.findByIdBiblioteca(idBiblioteca);
    }

    public Prestamo crear(Prestamo prestamo) {

        if (prestamo.getFechaPrestamo() == null ||
            prestamo.getFechaLimite() == null) {
            throw new RuntimeException("Las fechas del préstamo son obligatorias");
        }

        if (prestamo.getFechaLimite().isBefore(prestamo.getFechaPrestamo())) {
            throw new RuntimeException("La fecha límite no puede ser anterior a la fecha del préstamo");
        }

        prestamo.setEstado("ACTIVO");

        return prestamoRepository.save(prestamo);
    }

    public Prestamo actualizar(Long id, Prestamo datos) {
        Prestamo prestamo = buscarPorId(id);

        prestamo.setFechaLimite(datos.getFechaLimite());
        prestamo.setFechaDevolucion(datos.getFechaDevolucion());
        prestamo.setPrecioPrestamo(datos.getPrecioPrestamo());
        prestamo.setEstado(datos.getEstado());

        return prestamoRepository.save(prestamo);
    }

    public void eliminar(Long id) {
        Prestamo prestamo = buscarPorId(id);
        prestamoRepository.delete(prestamo);
    }
}