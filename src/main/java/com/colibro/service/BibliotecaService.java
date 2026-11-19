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

    // Registrar biblioteca con validación de campos obligatorios
    public Biblioteca registrarBiblioteca(Biblioteca biblioteca) {

        if (biblioteca.getCorreo() == null || biblioteca.getCorreo().isBlank()) {
            throw new RuntimeException("Error: El correo de la biblioteca es obligatorio.");
        }

        String correoLimpio = biblioteca.getCorreo().trim();
        if (bibliotecaRepository.existsByCorreoIgnoreCase(correoLimpio)) {
            throw new RuntimeException("Error: Ya existe una biblioteca registrada con el correo: " + correoLimpio);
        }

        biblioteca.setCorreo(correoLimpio);

        if (biblioteca.getNombre() == null || biblioteca.getNombre().isBlank()) {
            throw new RuntimeException("Error: El nombre de la biblioteca es obligatorio.");
        }
        if (biblioteca.getDireccion() == null || biblioteca.getDireccion().isBlank()) {
            throw new RuntimeException("Error: La dirección es obligatoria.");
        }
        if (biblioteca.getCiudad() == null || biblioteca.getCiudad().isBlank()) {
            throw new RuntimeException("Error: La ciudad es obligatoria.");
        }

        if (biblioteca.getEstado() == null || biblioteca.getEstado().isBlank()) {
            biblioteca.setEstado("ACTIVO");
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

    // Actualizar biblioteca
    public Biblioteca actualizarBiblioteca(Long id, Biblioteca datosNuevos) {
        Biblioteca bibliotecaExistente = obtenerPorId(id);

        bibliotecaExistente.setNombre(datosNuevos.getNombre());
        bibliotecaExistente.setDireccion(datosNuevos.getDireccion());
        bibliotecaExistente.setCiudad(datosNuevos.getCiudad());
        bibliotecaExistente.setTelefono(datosNuevos.getTelefono());
        bibliotecaExistente.setCorreo(datosNuevos.getCorreo());
        bibliotecaExistente.setHorario(datosNuevos.getHorario());

        return bibliotecaRepository.save(bibliotecaExistente);
    }

    // Cambiar estado (ACTIVO / INACTIVO)
    public Biblioteca cambiarEstado(Long id, String nuevoEstado) {
        Biblioteca biblioteca = obtenerPorId(id);

        String estadoUpper = nuevoEstado.toUpperCase();
        if (!estadoUpper.equals("ACTIVO") && !estadoUpper.equals("INACTIVO")) {
            throw new RuntimeException("Error: El estado debe ser 'ACTIVO' o 'INACTIVO'.");
        }

        biblioteca.setEstado(estadoUpper);
        return bibliotecaRepository.save(biblioteca);
    }
}