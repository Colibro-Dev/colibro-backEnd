package com.colibro.service;

import com.colibro.controller.dto.FuncionarioProvisioningRequest;
import com.colibro.controller.dto.LibraryAdminProvisioningRequest;
import com.colibro.controller.dto.InPersonUserRegistrationRequest;
import com.colibro.controller.dto.ProvisionedAccountResponse;
import com.colibro.controller.dto.UserRegistrationRequest;
import com.colibro.model.Biblioteca;
import com.colibro.model.PersonalBiblioteca;
import com.colibro.model.RolColibro;
import com.colibro.model.User;
import com.colibro.repository.BibliotecaRepository;
import com.colibro.repository.PersonalBibliotecaRepository;
import com.colibro.repository.RoleRepository;
import com.colibro.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;

/** Business rules for staff provisioning. Actor IDs must come from a trusted security context. */
@Service
public class AccountProvisioningService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BibliotecaRepository bibliotecaRepository;
    private final PersonalBibliotecaRepository personalRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountProvisioningService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            BibliotecaRepository bibliotecaRepository,
            PersonalBibliotecaRepository personalRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.bibliotecaRepository = bibliotecaRepository;
        this.personalRepository = personalRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public ProvisionedAccountResponse crearFuncionario(Long actorUserId, FuncionarioProvisioningRequest request) {
        requireActorRole(actorUserId, RolColibro.ADMINISTRADOR_GENERAL, RolColibro.ADMINISTRADOR_BIBLIOTECA);
        if (request == null || request.libraryId() == null) {
            throw badRequest("La biblioteca es obligatoria.");
        }
        requireLibraryScope(actorUserId, request.libraryId());
        requireActiveLibrary(request.libraryId());
        requireRoleExists(RolColibro.FUNCIONARIO);

        User employee = createAccount(request.user(), RolColibro.FUNCIONARIO);
        assignToLibrary(employee.getIdUsuario(), request.libraryId(), RolColibro.FUNCIONARIO);
        return response(employee, List.of(request.libraryId()));
    }

    /** One-time bootstrap for the local/demo profile when no general administrator exists. */
    @Transactional
    public synchronized ProvisionedAccountResponse crearAdministradorGeneralInicial(UserRegistrationRequest request) {
        requireRoleExists(RolColibro.ADMINISTRADOR_GENERAL);
        if (userRepository.existsByIdRol(RolColibro.ADMINISTRADOR_GENERAL.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe una cuenta ADMINISTRADOR_GENERAL.");
        }
        User administrator = createAccount(request, RolColibro.ADMINISTRADOR_GENERAL);
        return response(administrator, List.of());
    }

    @Transactional
    public ProvisionedAccountResponse crearAdministradorGeneral(
            Long actorUserId, UserRegistrationRequest request) {
        requireActorRole(actorUserId, RolColibro.ADMINISTRADOR_GENERAL);
        requireRoleExists(RolColibro.ADMINISTRADOR_GENERAL);
        User administrator = createAccount(request, RolColibro.ADMINISTRADOR_GENERAL);
        return response(administrator, List.of());
    }

    @Transactional
    public ProvisionedAccountResponse registrarUsuarioPresencial(
            Long actorUserId, InPersonUserRegistrationRequest request) {
        requireActorRole(actorUserId, RolColibro.ADMINISTRADOR_GENERAL,
                RolColibro.ADMINISTRADOR_BIBLIOTECA, RolColibro.FUNCIONARIO);
        if (request == null || request.libraryId() == null) {
            throw badRequest("La biblioteca es obligatoria para el registro presencial.");
        }
        requireLibraryScope(actorUserId, request.libraryId());
        requireActiveLibrary(request.libraryId());
        requireRoleExists(RolColibro.USUARIO);
        User user = createAccount(request.user(), RolColibro.USUARIO);
        return response(user, List.of(request.libraryId()));
    }

    @Transactional
    public ProvisionedAccountResponse crearAdministradorBiblioteca(
            Long actorUserId, LibraryAdminProvisioningRequest request) {
        requireActorRole(actorUserId, RolColibro.ADMINISTRADOR_GENERAL);
        if (request == null || request.libraryIds() == null || request.libraryIds().isEmpty()) {
            throw badRequest("Debe asignarse al menos una biblioteca.");
        }
        requireRoleExists(RolColibro.ADMINISTRADOR_BIBLIOTECA);

        List<Long> libraryIds = new LinkedHashSet<>(request.libraryIds()).stream()
                .filter(Objects::nonNull)
                .toList();
        if (libraryIds.isEmpty() || libraryIds.size() != request.libraryIds().size()) {
            throw badRequest("La lista de bibliotecas contiene valores nulos o repetidos.");
        }
        libraryIds.forEach(this::requireActiveLibrary);

        User libraryAdmin = createAccount(request.user(), RolColibro.ADMINISTRADOR_BIBLIOTECA);
        libraryIds.forEach(id -> assignToLibrary(
                libraryAdmin.getIdUsuario(), id, RolColibro.ADMINISTRADOR_BIBLIOTECA));
        return response(libraryAdmin, libraryIds);
    }

    private User createAccount(UserRegistrationRequest request, RolColibro role) {
        validateUserData(request);
        String email = request.correo().trim();
        String identification = request.identificacion().trim();
        if (userRepository.findByCorreoIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado.");
        }
        if (userRepository.existsByIdentificacion(identification)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La identificación ya está registrada.");
        }

        User user = new User();
        user.setNombre(request.nombre().trim());
        user.setApellido(request.apellido().trim());
        user.setCorreo(email);
        user.setContrasena(passwordEncoder.encode(request.contrasena()));
        user.setTelefono(blankToNull(request.telefono()));
        user.setIdentificacion(identification);
        user.setIdRol(role.getId());
        user.setEstado("ACTIVO");
        user.setFechaRegistro(LocalDate.now());
        return userRepository.save(user);
    }

    private void validateUserData(UserRegistrationRequest request) {
        if (request == null
                || blank(request.nombre())
                || blank(request.apellido())
                || blank(request.correo())
                || blank(request.contrasena())
                || blank(request.identificacion())) {
            throw badRequest("Nombre, apellido, correo, contraseña e identificación son obligatorios.");
        }
    }

    private void requireActorRole(Long actorUserId, RolColibro... allowedRoles) {
        if (actorUserId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Se requiere un actor autenticado.");
        }
        User actor = userRepository.findById(actorUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Actor no encontrado."));
        if (!"ACTIVO".equalsIgnoreCase(actor.getEstado())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La cuenta del actor no está activa.");
        }
        for (RolColibro role : allowedRoles) {
            if (role.getId().equals(actor.getIdRol())) {
                return;
            }
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El rol no puede realizar esta operación.");
    }

    private void requireLibraryScope(Long actorUserId, Long libraryId) {
        User actor = userRepository.findById(actorUserId).orElseThrow();
        if (RolColibro.ADMINISTRADOR_GENERAL.getId().equals(actor.getIdRol())) {
            return;
        }
        boolean assigned = personalRepository.existsByIdUsuarioAndIdBibliotecaAndEstadoIgnoreCase(
                actorUserId, libraryId, "ACTIVO");
        if (!assigned) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "La biblioteca no está dentro de las asignaciones activas del actor.");
        }
    }

    private void requireActiveLibrary(Long libraryId) {
        Biblioteca library = bibliotecaRepository.findById(libraryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Biblioteca no encontrada."));
        if (!"ACTIVO".equalsIgnoreCase(library.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La biblioteca no está activa.");
        }
    }

    private void requireRoleExists(RolColibro role) {
        if (!roleRepository.existsById(role.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No está registrado en la base de datos el rol " + role.name() + ".");
        }
    }

    private void assignToLibrary(Long userId, Long libraryId, RolColibro role) {
        if (personalRepository.existsByIdUsuarioAndIdBiblioteca(userId, libraryId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El usuario ya tiene una asignación para esa biblioteca.");
        }
        PersonalBiblioteca assignment = new PersonalBiblioteca();
        assignment.setIdUsuario(userId);
        assignment.setIdBiblioteca(libraryId);
        assignment.setCargo(role.name());
        assignment.setEstado("ACTIVO");
        assignment.setFechaAsignacion(LocalDate.now());
        personalRepository.save(assignment);
    }

    private ProvisionedAccountResponse response(User user, List<Long> libraryIds) {
        return new ProvisionedAccountResponse(
                user.getIdUsuario(), user.getIdRol(), user.getCorreo(), user.getEstado(), List.copyOf(libraryIds));
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private static String blankToNull(String value) {
        return blank(value) ? null : value.trim();
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
