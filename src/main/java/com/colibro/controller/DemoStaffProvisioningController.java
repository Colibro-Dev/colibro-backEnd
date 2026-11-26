package com.colibro.controller;

import com.colibro.controller.dto.FuncionarioProvisioningRequest;
import com.colibro.controller.dto.LibraryAdminProvisioningRequest;
import com.colibro.controller.dto.ProvisionedAccountResponse;
import com.colibro.controller.dto.UserRegistrationRequest;
import com.colibro.service.AccountProvisioningService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

/**
 * Local university-demo endpoints. The actor header is caller-controlled and must never be
 * treated as authentication. The controller is only registered with the "demo" profile.
 */
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@Profile("demo-legacy")
@PreAuthorize("denyAll()")
public class DemoStaffProvisioningController {

    private final AccountProvisioningService accountProvisioningService;

    @PostMapping("/administrador-general-inicial")
    public ResponseEntity<ProvisionedAccountResponse> crearAdministradorGeneralInicial(
            @RequestBody UserRegistrationRequest request) {
        return ResponseEntity.status(201)
                .body(accountProvisioningService.crearAdministradorGeneralInicial(request));
    }

    @PostMapping("/administradores-generales")
    public ResponseEntity<ProvisionedAccountResponse> crearAdministradorGeneral(
            @RequestHeader("X-Demo-Actor-Id") Long actorUserId,
            @RequestBody UserRegistrationRequest request) {
        return ResponseEntity.status(201)
                .body(accountProvisioningService.crearAdministradorGeneral(actorUserId, request));
    }

    @PostMapping("/funcionarios")
    public ResponseEntity<ProvisionedAccountResponse> crearFuncionario(
            @RequestHeader("X-Demo-Actor-Id") Long actorUserId,
            @RequestBody FuncionarioProvisioningRequest request) {
        return ResponseEntity.status(201)
                .body(accountProvisioningService.crearFuncionario(actorUserId, request));
    }

    @PostMapping("/administradores-biblioteca")
    public ResponseEntity<ProvisionedAccountResponse> crearAdministradorBiblioteca(
            @RequestHeader("X-Demo-Actor-Id") Long actorUserId,
            @RequestBody LibraryAdminProvisioningRequest request) {
        return ResponseEntity.status(201)
                .body(accountProvisioningService.crearAdministradorBiblioteca(actorUserId, request));
    }
}
