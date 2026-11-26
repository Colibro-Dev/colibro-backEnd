package com.colibro.service;

import com.colibro.model.PersonalBiblioteca;
import com.colibro.model.RolColibro;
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
        var usuario = userRepository.findById(personal.getIdUsuario())
                .orElseThrow(() -> new RuntimeException(
                        "Error: No se encontró el usuario con ID " + personal.getIdUsuario()
                ));

        validarRolAsignable(usuario.getIdRol());

        personal.setCargo(personal.getCargo().trim());

        if (personal.getEstado() == null || personal.getEstado().isBlank()) {
            personal.setEstado("ACTIVO");
        } else {
            String estadoUpper = personal.getEstado().trim().toUpperCase();

            if (!estadoUpper.equals("ACTIVO") && !estadoUpper.equals("INACTIVO")) {
                throw new RuntimeException(
                        "Error: El estado debe ser 'ACTIVO' o 'INACTIVO'."
                );
            }

            personal.setEstado(estadoUpper);
        }
        if (personal.getFechaAsignacion() == null) {
            personal.setFechaAsignacion(LocalDate.now());
        }
        if (personalBibliotecaRepository.existsByIdUsuarioAndIdBiblioteca(
                personal.getIdUsuario(),
                personal.getIdBiblioteca())) {
            throw new RuntimeException(
                    "Error: El empleado ya está asignado a esta biblioteca."
            );
        }
        validarUnicaBibliotecaParaFuncionario(
                usuario.getIdRol(), personal.getIdUsuario(), personal.getEstado(), null);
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
        
        Long nuevoIdUsuario = datos.getIdUsuario() != null
                ? datos.getIdUsuario() : existente.getIdUsuario();

        Long nuevaIdBiblioteca = datos.getIdBiblioteca() != null
                ? datos.getIdBiblioteca() : existente.getIdBiblioteca();

        if (personalBibliotecaRepository.existsByIdUsuarioAndIdBibliotecaAndIdPersonalNot(
                nuevoIdUsuario, nuevaIdBiblioteca, id)) {
            throw new RuntimeException(
                    "Error: El empleado ya está asignado a esta biblioteca."
            );
        }
        if (datos.getIdBiblioteca() != null) {
            if (!bibliotecaRepository.existsById(datos.getIdBiblioteca())) {
                throw new RuntimeException("Error: No se encontró la biblioteca con ID " + datos.getIdBiblioteca());
            }
            existente.setIdBiblioteca(datos.getIdBiblioteca());
        }
        if (datos.getIdUsuario() != null) {
            var usuario = userRepository.findById(datos.getIdUsuario())
                    .orElseThrow(() -> new RuntimeException(
                            "Error: No se encontró el usuario con ID " + datos.getIdUsuario()
                    ));

            if (!esRolAsignable(usuario.getIdRol())) {
                throw new RuntimeException(
                        "Error: Solo usuarios con rol FUNCIONARIO o ADMINISTRADOR_BIBLIOTECA "
                                + "pueden asignarse a una biblioteca."
                );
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

        var usuarioAsignado = userRepository.findById(existente.getIdUsuario())
                .orElseThrow(() -> new RuntimeException("Error: Usuario asignado no encontrado."));
        validarRolAsignable(usuarioAsignado.getIdRol());
        validarUnicaBibliotecaParaFuncionario(
                usuarioAsignado.getIdRol(), existente.getIdUsuario(), existente.getEstado(), id);

        return personalBibliotecaRepository.save(existente);
    }

    // DELETE
    public void eliminarPersonal(Long id) {
        PersonalBiblioteca existente = obtenerPorId(id);
        existente.setEstado("INACTIVO");
        personalBibliotecaRepository.save(existente);
    }

    private void validarRolAsignable(Long idRol) {
        if (!esRolAsignable(idRol)) {
            throw new RuntimeException(
                    "Error: Solo usuarios con rol FUNCIONARIO o ADMINISTRADOR_BIBLIOTECA "
                            + "pueden asignarse a una biblioteca."
            );
        }
    }

    private boolean esFuncionario(Long idRol) {
        return RolColibro.FUNCIONARIO.getId().equals(idRol);
    }

    private boolean esRolAsignable(Long idRol) {
        return RolColibro.FUNCIONARIO.getId().equals(idRol)
                || RolColibro.ADMINISTRADOR_BIBLIOTECA.getId().equals(idRol);
    }

    private void validarUnicaBibliotecaParaFuncionario(
            Long idRol, Long idUsuario, String estado, Long idPersonalExcluido) {
        if (!RolColibro.FUNCIONARIO.getId().equals(idRol) || !"ACTIVO".equalsIgnoreCase(estado)) {
            return;
        }

        boolean tieneOtraAsignacionActiva = idPersonalExcluido == null
                ? personalBibliotecaRepository.existsByIdUsuarioAndEstadoIgnoreCase(idUsuario, "ACTIVO")
                : personalBibliotecaRepository.existsByIdUsuarioAndEstadoIgnoreCaseAndIdPersonalNot(
                        idUsuario, "ACTIVO", idPersonalExcluido);

        if (tieneOtraAsignacionActiva) {
            throw new RuntimeException(
                    "Error: Un funcionario solo puede tener una asignación activa a una biblioteca."
            );
        }
    }
}
