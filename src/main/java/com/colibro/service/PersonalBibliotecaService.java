package com.colibro.service;

import com.colibro.model.PersonalBiblioteca;
import com.colibro.repository.BibliotecaRepository;
import com.colibro.repository.PersonalBibliotecaRepository;
import com.colibro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonalBibliotecaService {

    private final PersonalBibliotecaRepository personalBibliotecaRepository;
    private final BibliotecaRepository bibliotecaRepository;
    private final UserRepository userRepository;

    public PersonalBiblioteca registrar(PersonalBiblioteca personal) {
        if (personal.getIdBiblioteca() == null) {
            throw new RuntimeException("Error: El ID de la biblioteca es obligatorio.");
        }
        if (personal.getIdUsuario() == null) {
            throw new RuntimeException("Error: El ID del usuario es obligatorio.");
        }
        if (!bibliotecaRepository.existsById(personal.getIdBiblioteca())) {
            throw new RuntimeException("Error: No se encontró la biblioteca con ID " + personal.getIdBiblioteca());
        }
        if (!userRepository.existsById(personal.getIdUsuario())) {
            throw new RuntimeException("Error: No se encontró el usuario con ID " + personal.getIdUsuario());
        }
        return personalBibliotecaRepository.save(personal);
    }

    public List<PersonalBiblioteca> listarTodos() {
        return personalBibliotecaRepository.findAll();
    }

    public PersonalBiblioteca obtenerPorId(Long id) {
        return personalBibliotecaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: No se encontró el personal con ID " + id));
    }

    public List<PersonalBiblioteca> listarPorBiblioteca(Long idBiblioteca) {
        return personalBibliotecaRepository.findByIdBiblioteca(idBiblioteca);
    }

    public PersonalBiblioteca actualizar(Long id, PersonalBiblioteca datos) {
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
        return personalBibliotecaRepository.save(existente);
    }

    public void eliminar(Long id) {
        PersonalBiblioteca existente = obtenerPorId(id);
        personalBibliotecaRepository.delete(existente);
    }
}