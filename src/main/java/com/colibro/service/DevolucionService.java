package com.colibro.service;

import com.colibro.model.Devolucion;
import com.colibro.repository.DevolucionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DevolucionService {

    private final DevolucionRepository devolucionRepository;

    public DevolucionService(DevolucionRepository devolucionRepository) {
        this.devolucionRepository = devolucionRepository;
    }

    public List<Devolucion> listarTodas() {
        return devolucionRepository.findAll();
    }

    public Devolucion buscarPorId(Long id) {
        return devolucionRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Devolución no encontrada"));
    }

    public List<Devolucion> listarPorPrestamo(Long idPrestamo) {
        return devolucionRepository.findByIdPrestamo(idPrestamo);
    }

    public List<Devolucion> listarPorBiblioteca(Long idBiblioteca) {
        return devolucionRepository.findByIdBiblioteca(idBiblioteca);
    }

    public List<Devolucion> listarPorPersonal(Long idPersonal) {
        return devolucionRepository.findByIdPersonal(idPersonal);
    }

    public Devolucion crear(Devolucion devolucion) {

        if (devolucion.getFechaDevolucion() == null) {
            throw new RuntimeException(
                    "La fecha de devolución es obligatoria");
        }

        if (devolucion.getFechaDevolucion().isAfter(LocalDate.now())) {
            throw new RuntimeException(
                    "La fecha de devolución no puede ser futura");
        }

        return devolucionRepository.save(devolucion);
    }

    public Devolucion actualizar(Long id, Devolucion datos) {
        Devolucion devolucion = buscarPorId(id);

        devolucion.setFechaDevolucion(datos.getFechaDevolucion());
        devolucion.setTipoDevolucion(datos.getTipoDevolucion());
        devolucion.setObservaciones(datos.getObservaciones());

        return devolucionRepository.save(devolucion);
    }

    public void eliminar(Long id) {
        Devolucion devolucion = buscarPorId(id);
        devolucionRepository.delete(devolucion);
    }
}