package com.colibro.service;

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

        if (userRepository.existsByCorreo(user.getCorreo())) {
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

    public List<User> listarUsuarios() {
        return userRepository.findAll();
    }

    public User buscarPorId(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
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
