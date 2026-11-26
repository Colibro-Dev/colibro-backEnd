package com.colibro.controller;

import com.colibro.model.Devolucion;
import com.colibro.service.DevolucionService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/devoluciones")
public class DevolucionController {

    private final DevolucionService devolucionService;

    public DevolucionController(DevolucionService devolucionService) {
        this.devolucionService = devolucionService;
    }

    @GetMapping
    @PreAuthorize("@roleAccess.hasRoleName(authentication, 'ADMINISTRADOR_GENERAL')")
    public List<Devolucion> listarTodas() {
        return devolucionService.listarTodas();
    }

    @GetMapping("/{id}")
    @PreAuthorize("@roleAccess.canAccessReturn(authentication, #id)")
    public Devolucion buscarPorId(@PathVariable Long id) {
        return devolucionService.buscarPorId(id);
    }

    @GetMapping("/prestamo/{idPrestamo}")
    @PreAuthorize("@roleAccess.canAccessLoan(authentication, #idPrestamo)")
    public List<Devolucion> listarPorPrestamo(
            @PathVariable Long idPrestamo) {
        return devolucionService.listarPorPrestamo(idPrestamo);
    }

    @GetMapping("/biblioteca/{idBiblioteca}")
    @PreAuthorize("@roleAccess.canManageLibrary(authentication, #idBiblioteca)")
    public List<Devolucion> listarPorBiblioteca(
            @PathVariable Long idBiblioteca) {
        return devolucionService.listarPorBiblioteca(idBiblioteca);
    }

    @GetMapping("/personal/{idPersonal}")
    @PreAuthorize("@roleAccess.canManagePersonal(authentication, #idPersonal)")
    public List<Devolucion> listarPorPersonal(
            @PathVariable Long idPersonal) {
        return devolucionService.listarPorPersonal(idPersonal);
    }

    @PostMapping
    @PreAuthorize("@roleAccess.canOperateReturn(authentication, #devolucion.idBiblioteca, #devolucion.idPersonal)")
    public Devolucion crear(@RequestBody Devolucion devolucion) {
        return devolucionService.crear(devolucion);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@roleAccess.canManageReturn(authentication, #id)")
    public Devolucion actualizar(
            @PathVariable Long id,
            @RequestBody Devolucion devolucion) {
        return devolucionService.actualizar(id, devolucion);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("denyAll()")
    public void eliminar(@PathVariable Long id) {
        devolucionService.eliminar(id);
    }
}
