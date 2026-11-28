package com.colibro.controller;

import com.colibro.model.Libro;
import com.colibro.service.LibroService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
public class LibroController {

    private final LibroService libroService;
    private final com.colibro.security.RoleAccessService roleAccess;

    @PostMapping
    @PreAuthorize("@roleAccess.canManageLibrary(authentication, #libro.idBiblioteca)")
    public ResponseEntity<?> crearLibro(@RequestBody Libro libro) {
        try {
            return new ResponseEntity<>(libroService.registrarLibro(libro), HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<Libro>> listarLibros(org.springframework.security.core.Authentication authentication) {
        if (roleAccess.hasRole(authentication, com.colibro.model.RolColibro.FUNCIONARIO)) {
            Long libraryId = roleAccess.currentActiveLibraryId(authentication);
            return ResponseEntity.ok(libroService.listarPorBiblioteca(libraryId));
        }
        return ResponseEntity.ok(libroService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id, org.springframework.security.core.Authentication authentication) {
        if (roleAccess.hasRole(authentication, com.colibro.model.RolColibro.FUNCIONARIO)
                && !roleAccess.canManageBook(authentication, id)) {
            throw new org.springframework.security.access.AccessDeniedException("El libro no pertenece a tu biblioteca asignada.");
        }
        try {
            return ResponseEntity.ok(libroService.obtenerPorId(id));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("@roleAccess.canUpdateBook(authentication, #id, #libro.idBiblioteca)")
    public ResponseEntity<?> actualizarLibro(@PathVariable Long id, @RequestBody Libro libro) {
        try {
            return ResponseEntity.ok(libroService.actualizarLibro(id, libro));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/biblioteca/{idBiblioteca}")
    @PreAuthorize("@roleAccess.canManageLibrary(authentication, #idBiblioteca)")
    public ResponseEntity<List<Libro>> listarPorBiblioteca(@PathVariable Long idBiblioteca) {
        return ResponseEntity.ok(libroService.listarPorBiblioteca(idBiblioteca));
    }

    @GetMapping("/categoria/{idCategoria}")
    public ResponseEntity<List<Libro>> listarPorCategoria(@PathVariable Long idCategoria,
            org.springframework.security.core.Authentication authentication) {
        if (roleAccess.hasRole(authentication, com.colibro.model.RolColibro.FUNCIONARIO)) {
            Long libraryId = roleAccess.currentActiveLibraryId(authentication);
            return ResponseEntity.ok(libroService.listarPorCategoria(idCategoria).stream()
                    .filter(book -> libraryId.equals(book.getIdBiblioteca())).toList());
        }
        return ResponseEntity.ok(libroService.listarPorCategoria(idCategoria));
    }

    @GetMapping("/clasificacion/{idClasificacion}")
    public ResponseEntity<List<Libro>> listarPorClasificacion(@PathVariable Long idClasificacion,
            org.springframework.security.core.Authentication authentication) {
        if (roleAccess.hasRole(authentication, com.colibro.model.RolColibro.FUNCIONARIO)) {
            Long libraryId = roleAccess.currentActiveLibraryId(authentication);
            return ResponseEntity.ok(libroService.listarPorClasificacion(idClasificacion).stream()
                    .filter(book -> libraryId.equals(book.getIdBiblioteca())).toList());
        }
        return ResponseEntity.ok(libroService.listarPorClasificacion(idClasificacion));
    }

    @PatchMapping("/{id}/stock")
    @PreAuthorize("@roleAccess.canManageBook(authentication, #id)")
    public ResponseEntity<?> actualizarStock(@PathVariable Long id, @RequestParam Integer stock) {
        try {
            return ResponseEntity.ok(libroService.actualizarStock(id, stock));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PatchMapping("/{id}/agregar-stock")
    @PreAuthorize("@roleAccess.canManageBook(authentication, #id)")
    public ResponseEntity<Libro> agregarStock(@PathVariable Long id,
            @RequestParam Integer cantidad) {
        return ResponseEntity.ok(libroService.agregarStock(id, cantidad));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@roleAccess.hasRoleName(authentication, 'ADMINISTRADOR_GENERAL') or (@roleAccess.hasRoleName(authentication, 'ADMINISTRADOR_BIBLIOTECA') and @roleAccess.canManageBook(authentication, #id))")
public ResponseEntity<Void> eliminarLibro(@PathVariable Long id) {
    libroService.eliminarLibro(id);
    return ResponseEntity.noContent().build();
}
}
