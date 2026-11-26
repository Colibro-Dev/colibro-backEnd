package com.colibro.service;

import com.colibro.controller.dto.UserProfileUpdateRequest;
import com.colibro.model.User;
import com.colibro.model.RolColibro;
import com.colibro.repository.UserRepository;
import com.colibro.repository.RoleRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registrarUsuario(User user) {

        if (user == null || isBlank(user.getNombre()) || isBlank(user.getApellido())
                || isBlank(user.getCorreo()) || isBlank(user.getContrasena())
                || isBlank(user.getIdentificacion())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Nombre, apellido, correo, contraseña e identificación son obligatorios.");
        }

        user.setNombre(user.getNombre().trim());
        user.setApellido(user.getApellido().trim());
        user.setCorreo(user.getCorreo().trim());
        user.setIdentificacion(user.getIdentificacion().trim());
        if (user.getTelefono() != null) user.setTelefono(user.getTelefono().trim());

        if (userRepository.findByCorreoIgnoreCase(user.getCorreo()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo ya está registrado"
            );
        }

        if (userRepository.existsByIdentificacion(user.getIdentificacion())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La identificación ya está registrada"
            );
        }

        if (!roleRepository.existsById(RolColibro.USUARIO.getId())) {
            throw new RuntimeException("El rol USUARIO no existe");
        }

        user.setIdRol(RolColibro.USUARIO.getId());
        user.setContrasena(passwordEncoder.encode(user.getContrasena()));
        user.setFechaRegistro(LocalDate.now());
        user.setEstado("ACTIVO");

        return userRepository.save(user);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public List<User> listarUsuarios() {
        return userRepository.findAll();
    }

    public User buscarPorId(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
    }

    public User actualizarPerfil(Long id, UserProfileUpdateRequest request) {
        if (request == null || request.nombre() == null || request.nombre().isBlank()
                || request.apellido() == null || request.apellido().isBlank()
                || request.correo() == null || request.correo().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Nombre, apellido y correo son obligatorios.");
        }
        User user = buscarPorId(id);
        String email = request.correo().trim();
        userRepository.findByCorreoIgnoreCase(email)
                .filter(other -> !other.getIdUsuario().equals(id))
                .ifPresent(other -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado.");
                });
        user.setNombre(request.nombre().trim());
        user.setApellido(request.apellido().trim());
        user.setCorreo(email);
        user.setTelefono(request.telefono() == null || request.telefono().isBlank()
                ? null : request.telefono().trim());
        return userRepository.save(user);
    }

public void desactivarUsuario(Long id) {
    User usuario = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Error: No se encontró el usuario con ID " + id));
    usuario.setEstado("INACTIVO");
    userRepository.save(usuario);
}

/** Mantiene compatibilidad con llamadas anteriores sin borrar el registro. */
public void eliminarUsuario(Long id) {
    desactivarUsuario(id);
}
}
