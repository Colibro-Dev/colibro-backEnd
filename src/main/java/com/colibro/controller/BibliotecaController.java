package com.colibro.controller;

import com.colibro.model.Biblioteca;
import com.colibro.service.BibliotecaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bibliotecas")
@RequiredArgsConstructor
public class BibliotecaController {

    private final BibliotecaService bibliotecaService;
    private final com.colibro.security.RoleAccessService roleAccess;

    @PostMapping
    @PreAuthorize("@roleAccess.hasRoleName(authentication, 'ADMINISTRADOR_GENERAL')")
    public ResponseEntity<?> crearBiblioteca(@RequestBody Biblioteca biblioteca) {
        try {
            Biblioteca nuevaBiblioteca = bibliotecaService.registrarBiblioteca(biblioteca);
            return new ResponseEntity<>(nuevaBiblioteca, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<Biblioteca>> listarBibliotecas(org.springframework.security.core.Authentication authentication) {
        if (roleAccess.hasRole(authentication, com.colibro.model.RolColibro.FUNCIONARIO)) {
            Long libraryId = roleAccess.currentActiveLibraryId(authentication);
            return ResponseEntity.ok(List.of(bibliotecaService.obtenerPorId(libraryId)));
        }
        return ResponseEntity.ok(bibliotecaService.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerBibliotecaPorId(@PathVariable Long id,
            org.springframework.security.core.Authentication authentication) {
        if (roleAccess.hasRole(authentication, com.colibro.model.RolColibro.FUNCIONARIO)
                && !roleAccess.canManageLibrary(authentication, id)) {
            throw new org.springframework.security.access.AccessDeniedException("La biblioteca no pertenece a tu asignación activa.");
        }
        try {
            return ResponseEntity.ok(bibliotecaService.obtenerPorId(id));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("@roleAccess.hasRoleName(authentication, 'ADMINISTRADOR_GENERAL')")
    public ResponseEntity<?> actualizarBiblioteca(@PathVariable Long id, @RequestBody Biblioteca biblioteca) {
        try {
            return ResponseEntity.ok(bibliotecaService.actualizarBiblioteca(id, biblioteca));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("@roleAccess.hasRoleName(authentication, 'ADMINISTRADOR_GENERAL')")
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id, @RequestParam String estado) {
        try {
            return ResponseEntity.ok(bibliotecaService.cambiarEstado(id, estado));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@roleAccess.hasRoleName(authentication, 'ADMINISTRADOR_GENERAL')")
    public ResponseEntity<Void> eliminarBiblioteca(@PathVariable Long id) {
        bibliotecaService.eliminarBiblioteca(id);
        return ResponseEntity.noContent().build();
    }   
}
