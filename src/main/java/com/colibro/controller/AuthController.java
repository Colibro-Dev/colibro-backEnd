package com.colibro.controller;

import com.colibro.controller.dto.LoginRequest;
import com.colibro.controller.dto.LoginResponse;
import com.colibro.model.RolColibro;
import com.colibro.model.User;
import com.colibro.repository.UserRepository;
import com.colibro.security.JwtTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService tokenService;
    private final UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        if (request == null || request.correo() == null || request.contrasena() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Correo y contraseña son obligatorios.");
        }
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.correo(), request.contrasena()));
        User user = userRepository.findByCorreoIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas."));
        RolColibro role = Arrays.stream(RolColibro.values())
                .filter(candidate -> candidate.getId().equals(user.getIdRol()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Rol no válido."));
        return ResponseEntity.ok(new LoginResponse(
                tokenService.issue(authentication), "Bearer", JwtTokenService.ACCESS_TOKEN_SECONDS,
                user.getIdUsuario(), user.getIdRol(), role.name()));
    }
}
