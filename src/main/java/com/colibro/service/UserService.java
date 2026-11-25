package com.colibro.service;

import com.colibro.model.User;
import com.colibro.repository.UserRepository;
import com.colibro.repository.RoleRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            RoleRepository roleRepository) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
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

        if (!roleRepository.existsById(3L)) {
            throw new RuntimeException("El rol USUARIO no existe");
        }

        user.setIdRol(3L);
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

public void eliminarUsuario(Long id) {
    User usuario = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Error: No se encontró el usuario con ID " + id));
    userRepository.delete(usuario);
}
}