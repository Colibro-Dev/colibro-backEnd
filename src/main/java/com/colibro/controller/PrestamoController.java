package com.colibro.controller;

import com.colibro.model.Prestamo;
import com.colibro.service.PrestamoService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @GetMapping
    @PreAuthorize("@roleAccess.hasRoleName(authentication, 'ADMINISTRADOR_GENERAL')")
    public List<Prestamo> listarTodos() {
        return prestamoService.listarTodos();
    }

    @GetMapping("/{id}")
    @PreAuthorize("@roleAccess.canAccessLoan(authentication, #id)")
    public Prestamo buscarPorId(@PathVariable Long id) {
        return prestamoService.buscarPorId(id);
    }

    @GetMapping("/usuario/{idUsuario}")
    @PreAuthorize("@roleAccess.canViewUser(authentication, #idUsuario)")
    public List<Prestamo> listarPorUsuario(@PathVariable Long idUsuario) {
        return prestamoService.listarPorUsuario(idUsuario);
    }

    @GetMapping("/biblioteca/{idBiblioteca}")
    @PreAuthorize("@roleAccess.canManageLibrary(authentication, #idBiblioteca)")
    public List<Prestamo> listarPorBiblioteca(@PathVariable Long idBiblioteca) {
        return prestamoService.listarPorBiblioteca(idBiblioteca);
    }

    @PostMapping
    @PreAuthorize("@roleAccess.canOperateLoan(authentication, #prestamo.idBiblioteca, #prestamo.idPersonal)")
    public Prestamo crear(@RequestBody Prestamo prestamo) {
        return prestamoService.crear(prestamo);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@roleAccess.canManageLoan(authentication, #id)")
    public Prestamo actualizar(
            @PathVariable Long id,
            @RequestBody Prestamo prestamo) {
        return prestamoService.actualizar(id, prestamo);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("denyAll()")
    public void eliminar(@PathVariable Long id) {
        prestamoService.eliminar(id);
    }
}
