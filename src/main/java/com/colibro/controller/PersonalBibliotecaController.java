package com.colibro.controller;

import com.colibro.model.PersonalBiblioteca;
import com.colibro.controller.dto.CurrentLibraryAssignmentResponse;
import com.colibro.service.PersonalBibliotecaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/personal-biblioteca")
@RequiredArgsConstructor
public class PersonalBibliotecaController {

    private final PersonalBibliotecaService personalBibliotecaService;

    @PostMapping
    @PreAuthorize("@roleAccess.canCreateAssignment(authentication, #personal.idBiblioteca, #personal.idUsuario)")
    public ResponseEntity<PersonalBiblioteca> crear(@RequestBody PersonalBiblioteca personal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(personalBibliotecaService.registrarPersonal(personal));
    }

    @GetMapping("/mi-asignacion")
    @PreAuthorize("@roleAccess.canReadOwnAssignment(authentication)")
    public ResponseEntity<CurrentLibraryAssignmentResponse> miAsignacion(
            @org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt) {
        Object claim = jwt.getClaim("uid");
        Long userId = claim instanceof Number number ? number.longValue() : Long.valueOf(claim.toString());
        return ResponseEntity.ok(personalBibliotecaService.obtenerAsignacionActiva(userId));
    }

    @GetMapping("/mis-asignaciones")
    @PreAuthorize("@roleAccess.canReadOwnAssignments(authentication)")
    public ResponseEntity<List<CurrentLibraryAssignmentResponse>> misAsignaciones(
            @org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt) {
        Object claim = jwt.getClaim("uid");
        Long userId = claim instanceof Number number ? number.longValue() : Long.valueOf(claim.toString());
        return ResponseEntity.ok(personalBibliotecaService.obtenerAsignacionesActivas(userId));
    }
    @GetMapping
    @PreAuthorize("@roleAccess.hasRoleName(authentication, 'ADMINISTRADOR_GENERAL')")
    public ResponseEntity<List<PersonalBiblioteca>> listar() {
        return ResponseEntity.ok(personalBibliotecaService.listarTodos());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@roleAccess.canManagePersonal(authentication, #id)")
    public ResponseEntity<PersonalBiblioteca> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(personalBibliotecaService.obtenerPorId(id));
    }

    @GetMapping("/biblioteca/{idBiblioteca}")
    @PreAuthorize("@roleAccess.canManageLibrary(authentication, #idBiblioteca)")
    public ResponseEntity<List<PersonalBiblioteca>> listarPorBiblioteca(@PathVariable Long idBiblioteca) {
        return ResponseEntity.ok(personalBibliotecaService.listarPorBiblioteca(idBiblioteca));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@roleAccess.canUpdatePersonal(authentication, #id, #datos.idBiblioteca, #datos.idUsuario)")
    public ResponseEntity<PersonalBiblioteca> actualizar(@PathVariable Long id,
                                                         @RequestBody PersonalBiblioteca datos) {
        return ResponseEntity.ok(personalBibliotecaService.actualizarPersonal(id, datos));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@roleAccess.canDeletePersonal(authentication, #id)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        personalBibliotecaService.eliminarPersonal(id);
        return ResponseEntity.noContent().build();
    }
}
