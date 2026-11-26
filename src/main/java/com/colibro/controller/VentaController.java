package com.colibro.controller;

import com.colibro.model.Venta;
import com.colibro.service.VentaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/ventas")
@RequiredArgsConstructor
public class VentaController {

    private final VentaService ventaService;

    @PostMapping
    @PreAuthorize("@roleAccess.canManageSale(authentication, #venta.idBiblioteca, #venta.idPersonal)")
    public ResponseEntity<?> crearVenta(@RequestBody Venta venta) {
        try {
            Venta nuevaVenta = ventaService.registrarVenta(venta);
            return new ResponseEntity<>(nuevaVenta, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping
    @PreAuthorize("@roleAccess.hasRoleName(authentication, 'ADMINISTRADOR_GENERAL')")
    public ResponseEntity<List<Venta>> listarVentas() {
        return ResponseEntity.ok(ventaService.listarTodas());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@roleAccess.canAccessSale(authentication, #id)")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(ventaService.obtenerPorId(id));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/biblioteca/{idBiblioteca}")
    @PreAuthorize("@roleAccess.canManageLibrary(authentication, #idBiblioteca)")
    public ResponseEntity<List<Venta>> listarPorBiblioteca(@PathVariable Long idBiblioteca) {
        return ResponseEntity.ok(ventaService.listarPorBiblioteca(idBiblioteca));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("denyAll()")
public ResponseEntity<Void> eliminarVenta(@PathVariable Long id) {
    ventaService.eliminarVenta(id);
    return ResponseEntity.noContent().build();
}
}
