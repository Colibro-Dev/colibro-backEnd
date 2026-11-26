package com.colibro.controller;

import com.colibro.controller.dto.FuncionarioProvisioningRequest;
import com.colibro.controller.dto.LibraryAdminProvisioningRequest;
import com.colibro.controller.dto.InPersonUserRegistrationRequest;
import com.colibro.controller.dto.ProvisionedAccountResponse;
import com.colibro.controller.dto.UserRegistrationRequest;
import com.colibro.service.AccountProvisioningService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class AccountProvisioningController {

    private final AccountProvisioningService accountProvisioningService;

    @PostMapping("/administradores-generales")
    @PreAuthorize("@roleAccess.hasRoleName(authentication, 'ADMINISTRADOR_GENERAL')")
    public ResponseEntity<ProvisionedAccountResponse> crearAdministradorGeneral(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody UserRegistrationRequest request) {
        return ResponseEntity.status(201).body(accountProvisioningService.crearAdministradorGeneral(
                actorId(jwt), request));
    }

    @PostMapping("/administradores-biblioteca")
    @PreAuthorize("@roleAccess.hasRoleName(authentication, 'ADMINISTRADOR_GENERAL')")
    public ResponseEntity<ProvisionedAccountResponse> crearAdministradorBiblioteca(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody LibraryAdminProvisioningRequest request) {
        return ResponseEntity.status(201).body(accountProvisioningService.crearAdministradorBiblioteca(
                actorId(jwt), request));
    }

    @PostMapping("/funcionarios")
    @PreAuthorize("@roleAccess.hasAnyRole(authentication, 'ROLE_ADMINISTRADOR_GENERAL', 'ROLE_ADMINISTRADOR_BIBLIOTECA')")
    public ResponseEntity<ProvisionedAccountResponse> crearFuncionario(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody FuncionarioProvisioningRequest request) {
        return ResponseEntity.status(201).body(accountProvisioningService.crearFuncionario(
                actorId(jwt), request));
    }

    @PostMapping("/presencial")
    @PreAuthorize("@roleAccess.hasAnyRole(authentication, 'ROLE_ADMINISTRADOR_GENERAL', 'ROLE_ADMINISTRADOR_BIBLIOTECA', 'ROLE_FUNCIONARIO')")
    public ResponseEntity<ProvisionedAccountResponse> registrarUsuarioPresencial(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody InPersonUserRegistrationRequest request) {
        return ResponseEntity.status(201).body(accountProvisioningService.registrarUsuarioPresencial(
                actorId(jwt), request));
    }

    private Long actorId(Jwt jwt) {
        Number id = jwt.getClaim("uid");
        return id == null ? null : id.longValue();
    }
}
