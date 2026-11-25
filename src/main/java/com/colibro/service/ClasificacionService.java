package com.colibro.service;

import com.colibro.model.Clasificacion;
import com.colibro.repository.ClasificacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClasificacionService {

    private final ClasificacionRepository clasificacionRepository;

    public Clasificacion registrarClasificacion(Clasificacion clasificacion) {
        if (clasificacion.getNombre() == null || clasificacion.getNombre().isBlank()) {
            throw new RuntimeException("Error: El nombre de la clasificación es obligatorio.");
        }
        return clasificacionRepository.save(clasificacion);
    }

    public List<Clasificacion> listarTodas() {
        return clasificacionRepository.findAll();
    }

    public Clasificacion obtenerPorId(Long id) {
        return clasificacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Clasificación no encontrada con ID: " + id));
    }

    public void eliminarClasificacion(Long id) {
        Clasificacion clasificacion = obtenerPorId(id);
        clasificacionRepository.delete(clasificacion);
    }
}
