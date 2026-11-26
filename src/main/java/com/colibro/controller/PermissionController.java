package com.colibro.controller;

import com.colibro.controller.dto.RolePermissionsResponse;
import com.colibro.service.RolePermissionCatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Read-only role capability catalog for frontend navigation and screen composition. */
@RestController
@RequestMapping("/api/permisos")
@RequiredArgsConstructor
public class PermissionController {

    private final RolePermissionCatalogService permissionCatalogService;

    @GetMapping
    public ResponseEntity<List<RolePermissionsResponse>> listarPorRol() {
        return ResponseEntity.ok(permissionCatalogService.listarTodos());
    }

    @GetMapping("/{roleId}")
    public ResponseEntity<RolePermissionsResponse> buscarPorRol(@PathVariable Long roleId) {
        return ResponseEntity.ok(permissionCatalogService.buscarPorId(roleId));
    }
}
