package com.colibro.service;

import com.colibro.model.PersonalBiblioteca;
import com.colibro.repository.BibliotecaRepository;
import com.colibro.repository.PersonalBibliotecaRepository;
import com.colibro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonalBibliotecaService {

    private final PersonalBibliotecaRepository personalBibliotecaRepository;
    private final BibliotecaRepository bibliotecaRepository;
    private final UserRepository userRepository;

    // CREATE
    public PersonalBiblioteca registrarPersonal(PersonalBiblioteca personal) {
        if (personal.getIdBiblioteca() == null) {
            throw new RuntimeException("Error: El ID de la biblioteca es obligatorio.");
        }
        if (personal.getIdUsuario() == null) {
            throw new RuntimeException("Error: El ID del usuario es obligatorio.");
        }
        if (personal.getCargo() == null || personal.getCargo().isBlank()) {
            throw new RuntimeException("Error: El cargo es obligatorio.");
        }
        if (!bibliotecaRepository.existsById(personal.getIdBiblioteca())) {
            throw new RuntimeException("Error: No se encontró la biblioteca con ID " + personal.getIdBiblioteca());
        }
        if (!userRepository.existsById(personal.getIdUsuario())) {
            throw new RuntimeException("Error: No se encontró el usuario con ID " + personal.getIdUsuario());
        }

        personal.setCargo(personal.getCargo().trim());
        if (personal.getEstado() == null || personal.getEstado().isBlank()) {
            personal.setEstado("ACTIVO");
        } else {
            personal.setEstado(personal.getEstado().trim().toUpperCase());
        }
        if (personal.getFechaAsignacion() == null) {
            personal.setFechaAsignacion(LocalDate.now());
        }

        return personalBibliotecaRepository.save(personal);
    }

    // READ ALL
    public List<PersonalBiblioteca> listarTodos() {
        return personalBibliotecaRepository.findAll();
    }

    // READ BY ID
    public PersonalBiblioteca obtenerPorId(Long id) {
        return personalBibliotecaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: No se encontró el personal con ID " + id));
    }

    // READ BY BIBLIOTECA
  public List<PersonalBiblioteca> listarPorBiblioteca(Long idBiblioteca) {
    if (!bibliotecaRepository.existsById(idBiblioteca)) {
        throw new RuntimeException("Error: No se encontró la biblioteca con ID " + idBiblioteca);
    }
    return personalBibliotecaRepository.findByIdBiblioteca(idBiblioteca);
}

    // UPDATE
    public PersonalBiblioteca actualizarPersonal(Long id, PersonalBiblioteca datos) {
        PersonalBiblioteca existente = obtenerPorId(id);

        if (datos.getIdBiblioteca() != null) {
            if (!bibliotecaRepository.existsById(datos.getIdBiblioteca())) {
                throw new RuntimeException("Error: No se encontró la biblioteca con ID " + datos.getIdBiblioteca());
            }
            existente.setIdBiblioteca(datos.getIdBiblioteca());
        }
        if (datos.getIdUsuario() != null) {
            if (!userRepository.existsById(datos.getIdUsuario())) {
                throw new RuntimeException("Error: No se encontró el usuario con ID " + datos.getIdUsuario());
            }
            existente.setIdUsuario(datos.getIdUsuario());
        }
        if (datos.getCargo() != null && !datos.getCargo().isBlank()) {
            existente.setCargo(datos.getCargo().trim());
        }
        if (datos.getEstado() != null && !datos.getEstado().isBlank()) {
            String estadoUpper = datos.getEstado().trim().toUpperCase();
            if (!estadoUpper.equals("ACTIVO") && !estadoUpper.equals("INACTIVO")) {
                throw new RuntimeException("Error: El estado debe ser 'ACTIVO' o 'INACTIVO'.");
            }
            existente.setEstado(estadoUpper);
        }
        if (datos.getFechaAsignacion() != null) {
            existente.setFechaAsignacion(datos.getFechaAsignacion());
        }

        return personalBibliotecaRepository.save(existente);
    }

    // DELETE
    public void eliminarPersonal(Long id) {
        PersonalBiblioteca existente = obtenerPorId(id);
        personalBibliotecaRepository.delete(existente);
    }
}