package com.colibro.service;

import com.colibro.model.PersonalBiblioteca;
import com.colibro.controller.dto.CurrentLibraryAssignmentResponse;
import com.colibro.model.RolColibro;
import com.colibro.model.User;
import com.colibro.repository.BibliotecaRepository;
import com.colibro.repository.PersonalBibliotecaRepository;
import com.colibro.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class PersonalBibliotecaService {

    private final PersonalBibliotecaRepository personalRepository;
    private final BibliotecaRepository bibliotecaRepository;
    private final UserRepository userRepository;

    public PersonalBibliotecaService(PersonalBibliotecaRepository personalRepository,
                                     BibliotecaRepository bibliotecaRepository,
                                     UserRepository userRepository) {
        this.personalRepository = personalRepository;
        this.bibliotecaRepository = bibliotecaRepository;
        this.userRepository = userRepository;
    }

    public PersonalBiblioteca registrarPersonal(PersonalBiblioteca personal) {
        if (personal == null || personal.getIdBiblioteca() == null || personal.getIdUsuario() == null) {
            throw badRequest("Los ID de usuario y biblioteca son obligatorios.");
        }
        if (!bibliotecaRepository.existsById(personal.getIdBiblioteca())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Biblioteca no encontrada.");
        }
        User usuario = buscarUsuario(personal.getIdUsuario());
        validarUsuarioActivo(usuario);
        String cargoReal = cargoParaRol(usuario.getIdRol());
        validarCargo(personal.getCargo(), cargoReal);

        String estado = normalizarEstado(personal.getEstado());
        if (personalRepository.existsByIdUsuarioAndIdBiblioteca(personal.getIdUsuario(), personal.getIdBiblioteca())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El empleado ya está asignado a esta biblioteca.");
        }
        validarUnicaBibliotecaParaFuncionario(usuario.getIdRol(), personal.getIdUsuario(), estado, null);

        personal.setCargo(cargoReal);
        personal.setEstado(estado);
        if (personal.getFechaAsignacion() == null) personal.setFechaAsignacion(LocalDate.now());
        return personalRepository.save(personal);
    }

    public CurrentLibraryAssignmentResponse obtenerAsignacionActiva(Long idUsuario) {
        List<PersonalBiblioteca> asignaciones = personalRepository.findByIdUsuarioAndEstadoIgnoreCase(idUsuario, "ACTIVO");
        if (asignaciones.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El funcionario no tiene una asignación activa a biblioteca.");
        }
        if (asignaciones.size() != 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El funcionario tiene más de una asignación activa; solicita que se corrija su asignación.");
        }
        PersonalBiblioteca personal = asignaciones.get(0);
        var biblioteca = bibliotecaRepository.findById(personal.getIdBiblioteca())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La biblioteca asignada no existe."));
        return new CurrentLibraryAssignmentResponse(
                personal.getIdPersonal(), personal.getIdUsuario(), personal.getIdBiblioteca(),
                personal.getCargo(), personal.getEstado(), personal.getFechaAsignacion(),
                biblioteca.getNombre(), biblioteca.getDireccion(), biblioteca.getCiudad(),
                biblioteca.getTelefono(), biblioteca.getCorreo(), biblioteca.getHorario(), biblioteca.getEstado());
    }

    public List<CurrentLibraryAssignmentResponse> obtenerAsignacionesActivas(Long idUsuario) {
        return personalRepository.findByIdUsuarioAndEstadoIgnoreCase(idUsuario, "ACTIVO").stream()
                .map(personal -> {
                    var biblioteca = bibliotecaRepository.findById(personal.getIdBiblioteca())
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La biblioteca asignada no existe."));
                    return new CurrentLibraryAssignmentResponse(
                            personal.getIdPersonal(), personal.getIdUsuario(), personal.getIdBiblioteca(),
                            personal.getCargo(), personal.getEstado(), personal.getFechaAsignacion(),
                            biblioteca.getNombre(), biblioteca.getDireccion(), biblioteca.getCiudad(),
                            biblioteca.getTelefono(), biblioteca.getCorreo(), biblioteca.getHorario(), biblioteca.getEstado());
                })
                .toList();
    }
    public List<PersonalBiblioteca> listarTodos() {
        return personalRepository.findAll();
    }

    public PersonalBiblioteca obtenerPorId(Long id) {
        return personalRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Personal no encontrado."));
    }

    public List<PersonalBiblioteca> listarPorBiblioteca(Long idBiblioteca) {
        if (idBiblioteca == null || !bibliotecaRepository.existsById(idBiblioteca)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Biblioteca no encontrada.");
        }
        return personalRepository.findByIdBiblioteca(idBiblioteca);
    }

    public PersonalBiblioteca actualizarPersonal(Long id, PersonalBiblioteca datos) {
        if (datos == null) throw badRequest("El cuerpo de actualización es obligatorio.");
        PersonalBiblioteca existente = obtenerPorId(id);
        Long nuevoIdUsuario = datos.getIdUsuario() != null ? datos.getIdUsuario() : existente.getIdUsuario();
        Long nuevaIdBiblioteca = datos.getIdBiblioteca() != null ? datos.getIdBiblioteca() : existente.getIdBiblioteca();

        if (personalRepository.existsByIdUsuarioAndIdBibliotecaAndIdPersonalNot(nuevoIdUsuario, nuevaIdBiblioteca, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El empleado ya está asignado a esta biblioteca.");
        }
        if (!bibliotecaRepository.existsById(nuevaIdBiblioteca)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Biblioteca no encontrada.");
        }

        User usuario = buscarUsuario(nuevoIdUsuario);
        validarUsuarioActivo(usuario);
        String cargoReal = cargoParaRol(usuario.getIdRol());
        if (datos.getCargo() != null) validarCargo(datos.getCargo(), cargoReal);

        String nuevoEstado = datos.getEstado() == null || datos.getEstado().isBlank()
                ? existente.getEstado() : normalizarEstado(datos.getEstado());
        validarUnicaBibliotecaParaFuncionario(usuario.getIdRol(), nuevoIdUsuario, nuevoEstado, id);

        existente.setIdUsuario(nuevoIdUsuario);
        existente.setIdBiblioteca(nuevaIdBiblioteca);
        // Recalcula el cargo por el rol real, incluso al corregir una asignación histórica.
        existente.setCargo(cargoReal);
        existente.setEstado(nuevoEstado);
        if (datos.getFechaAsignacion() != null) existente.setFechaAsignacion(datos.getFechaAsignacion());
        return personalRepository.save(existente);
    }

    public void eliminarPersonal(Long id) {
        PersonalBiblioteca existente = obtenerPorId(id);
        existente.setEstado("INACTIVO");
        personalRepository.save(existente);
    }

    private User buscarUsuario(Long idUsuario) {
        return userRepository.findById(idUsuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
    }

    private void validarUsuarioActivo(User usuario) {
        if (!"ACTIVO".equalsIgnoreCase(usuario.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario está inactivo.");
        }
    }

    private String cargoParaRol(Long idRol) {
        if (RolColibro.FUNCIONARIO.getId().equals(idRol)) return RolColibro.FUNCIONARIO.name();
        if (RolColibro.ADMINISTRADOR_BIBLIOTECA.getId().equals(idRol)) return RolColibro.ADMINISTRADOR_BIBLIOTECA.name();
        throw badRequest("Solo FUNCIONARIO y ADMINISTRADOR_BIBLIOTECA pueden pertenecer al personal.");
    }

    private void validarCargo(String cargoEnviado, String cargoReal) {
        if (!cargoReal.equals(cargoEnviado)) {
            throw badRequest("El cargo debe coincidir exactamente con el rol del usuario: " + cargoReal + ".");
        }
    }

    private String normalizarEstado(String estado) {
        if (estado == null || estado.isBlank()) return "ACTIVO";
        String normalizado = estado.trim().toUpperCase();
        if (!normalizado.equals("ACTIVO") && !normalizado.equals("INACTIVO")) {
            throw badRequest("El estado debe ser ACTIVO o INACTIVO.");
        }
        return normalizado;
    }

    private void validarUnicaBibliotecaParaFuncionario(Long idRol, Long idUsuario, String estado, Long excluirId) {
        if (!RolColibro.FUNCIONARIO.getId().equals(idRol) || !"ACTIVO".equalsIgnoreCase(estado)) return;
        boolean tieneOtra = excluirId == null
                ? personalRepository.existsByIdUsuarioAndEstadoIgnoreCase(idUsuario, "ACTIVO")
                : personalRepository.existsByIdUsuarioAndEstadoIgnoreCaseAndIdPersonalNot(idUsuario, "ACTIVO", excluirId);
        if (tieneOtra) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Un funcionario solo puede tener una asignación activa a una biblioteca.");
        }
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
