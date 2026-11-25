package com.colibro.controller;

import com.colibro.model.Prestamo;
import com.colibro.service.PrestamoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
@CrossOrigin(origins = "*")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @GetMapping
    public List<Prestamo> listarTodos() {
        return prestamoService.listarTodos();
    }

    @GetMapping("/{id}")
    public Prestamo buscarPorId(@PathVariable Long id) {
        return prestamoService.buscarPorId(id);
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<Prestamo> listarPorUsuario(@PathVariable Long idUsuario) {
        return prestamoService.listarPorUsuario(idUsuario);
    }

    @GetMapping("/biblioteca/{idBiblioteca}")
    public List<Prestamo> listarPorBiblioteca(@PathVariable Long idBiblioteca) {
        return prestamoService.listarPorBiblioteca(idBiblioteca);
    }

    @PostMapping
    public Prestamo crear(@RequestBody Prestamo prestamo) {
        return prestamoService.crear(prestamo);
    }

    @PutMapping("/{id}")
    public Prestamo actualizar(
            @PathVariable Long id,
            @RequestBody Prestamo prestamo) {
        return prestamoService.actualizar(id, prestamo);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        prestamoService.eliminar(id);
    }
}