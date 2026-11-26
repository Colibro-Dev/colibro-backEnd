package com.colibro.service;

import com.colibro.model.Biblioteca;
import com.colibro.repository.BibliotecaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BibliotecaService {

    private final BibliotecaRepository bibliotecaRepository;

    // Registrar biblioteca con validación de campos obligatorios y correo único
    public Biblioteca registrarBiblioteca(Biblioteca biblioteca) {

        if (biblioteca.getCorreo() == null || biblioteca.getCorreo().isBlank()) {
            throw new RuntimeException("Error: El correo de la biblioteca es obligatorio.");
        }

        String correoLimpio = biblioteca.getCorreo().trim();
        if (bibliotecaRepository.existsByCorreoIgnoreCase(correoLimpio)) {
            throw new RuntimeException("Error: Ya existe una biblioteca registrada con el correo: " + correoLimpio);
        }

        if (biblioteca.getNombre() == null || biblioteca.getNombre().isBlank()) {
            throw new RuntimeException("Error: El nombre de la biblioteca es obligatorio.");
        }
        if (biblioteca.getDireccion() == null || biblioteca.getDireccion().isBlank()) {
            throw new RuntimeException("Error: La dirección es obligatoria.");
        }
        if (biblioteca.getCiudad() == null || biblioteca.getCiudad().isBlank()) {
            throw new RuntimeException("Error: La ciudad es obligatoria.");
        }

        biblioteca.setCorreo(correoLimpio);
        biblioteca.setNombre(biblioteca.getNombre().trim());
        biblioteca.setDireccion(biblioteca.getDireccion().trim());
        biblioteca.setCiudad(biblioteca.getCiudad().trim());

        if (biblioteca.getEstado() == null || biblioteca.getEstado().isBlank()) {
            biblioteca.setEstado("ACTIVO");
        } else {
            biblioteca.setEstado(biblioteca.getEstado().trim().toUpperCase());
        }

        return bibliotecaRepository.save(biblioteca);
    }

    // Listar todas las bibliotecas
    public List<Biblioteca> listarTodas() {
        return bibliotecaRepository.findAll();
    }

    // Buscar por ID
    public Biblioteca obtenerPorId(Long id) {
        return bibliotecaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: No se encontró la biblioteca con el ID " + id));
    }

    // Actualizar biblioteca validando correo único y campos obligatorios
    public Biblioteca actualizarBiblioteca(Long id, Biblioteca datosNuevos) {
        Biblioteca bibliotecaExistente = obtenerPorId(id);

        if (datosNuevos.getCorreo() == null || datosNuevos.getCorreo().isBlank()) {
            throw new RuntimeException("Error: El correo de la biblioteca es obligatorio.");
        }
        String correoLimpio = datosNuevos.getCorreo().trim();
        bibliotecaRepository.findByCorreoIgnoreCase(correoLimpio)
                .filter(otra -> !otra.getIdBiblioteca().equals(id))
                .ifPresent(otra -> {
                    throw new RuntimeException("Error: Ya existe otra biblioteca registrada con el correo: " + correoLimpio);
                });

        if (datosNuevos.getNombre() == null || datosNuevos.getNombre().isBlank()) {
            throw new RuntimeException("Error: El nombre de la biblioteca es obligatorio.");
        }
        if (datosNuevos.getDireccion() == null || datosNuevos.getDireccion().isBlank()) {
            throw new RuntimeException("Error: La dirección es obligatoria.");
        }
        if (datosNuevos.getCiudad() == null || datosNuevos.getCiudad().isBlank()) {
            throw new RuntimeException("Error: La ciudad es obligatoria.");
        }

        bibliotecaExistente.setNombre(datosNuevos.getNombre().trim());
        bibliotecaExistente.setDireccion(datosNuevos.getDireccion().trim());
        bibliotecaExistente.setCiudad(datosNuevos.getCiudad().trim());
        bibliotecaExistente.setTelefono(datosNuevos.getTelefono());
        bibliotecaExistente.setCorreo(correoLimpio);
        bibliotecaExistente.setHorario(datosNuevos.getHorario());

        return bibliotecaRepository.save(bibliotecaExistente);
    }

    // Cambiar estado (ACTIVO / INACTIVO)
    public Biblioteca cambiarEstado(Long id, String nuevoEstado) {
        Biblioteca biblioteca = obtenerPorId(id);

        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            throw new RuntimeException("Error: El estado es obligatorio.");
        }

        String estadoUpper = nuevoEstado.trim().toUpperCase();
        if (!estadoUpper.equals("ACTIVO") && !estadoUpper.equals("INACTIVO")) {
            throw new RuntimeException("Error: El estado debe ser 'ACTIVO' o 'INACTIVO'.");
        }

        biblioteca.setEstado(estadoUpper);
        return bibliotecaRepository.save(biblioteca);
    }

    public void eliminarBiblioteca(Long id) {
        Biblioteca biblioteca = obtenerPorId(id);
        biblioteca.setEstado("INACTIVO");
        bibliotecaRepository.save(biblioteca);
}
}
