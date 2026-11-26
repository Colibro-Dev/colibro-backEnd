
package com.colibro.controller;

import com.colibro.controller.dto.UserRegistrationRequest;
import com.colibro.controller.dto.UserProfileUpdateRequest;
import com.colibro.model.User;
import com.colibro.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<User> registrarUsuario(@RequestBody UserRegistrationRequest request) {
        User user = new User();
        user.setNombre(request.nombre());
        user.setApellido(request.apellido());
        user.setCorreo(request.correo());
        user.setContrasena(request.contrasena());
        user.setTelefono(request.telefono());
        user.setIdentificacion(request.identificacion());

        User usuarioRegistrado = userService.registrarUsuario(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioRegistrado);
    }

    @GetMapping
    @PreAuthorize("@roleAccess.hasRoleName(authentication, 'ADMINISTRADOR_GENERAL')")
    public ResponseEntity<List<User>> listarUsuarios() {
        return ResponseEntity.ok(userService.listarUsuarios());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@roleAccess.canViewUser(authentication, #id)")
    public ResponseEntity<User> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(userService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@roleAccess.canEditUser(authentication, #id)")
    public ResponseEntity<User> actualizarPerfil(
            @PathVariable Long id,
            @RequestBody UserProfileUpdateRequest request) {
        return ResponseEntity.ok(userService.actualizarPerfil(id, request));
    }

@DeleteMapping("/{id}")
@PreAuthorize("@roleAccess.hasRoleName(authentication, 'ADMINISTRADOR_GENERAL')")
public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
    userService.desactivarUsuario(id);
    return ResponseEntity.noContent().build();
}
}
