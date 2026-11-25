package com.colibro.controller;

import com.colibro.model.Devolucion;
import com.colibro.service.DevolucionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devoluciones")
@CrossOrigin(origins = "*")
public class DevolucionController {

    private final DevolucionService devolucionService;

    public DevolucionController(DevolucionService devolucionService) {
        this.devolucionService = devolucionService;
    }

    @GetMapping
    public List<Devolucion> listarTodas() {
        return devolucionService.listarTodas();
    }

    @GetMapping("/{id}")
    public Devolucion buscarPorId(@PathVariable Long id) {
        return devolucionService.buscarPorId(id);
    }

    @GetMapping("/prestamo/{idPrestamo}")
    public List<Devolucion> listarPorPrestamo(
            @PathVariable Long idPrestamo) {
        return devolucionService.listarPorPrestamo(idPrestamo);
    }

    @GetMapping("/biblioteca/{idBiblioteca}")
    public List<Devolucion> listarPorBiblioteca(
            @PathVariable Long idBiblioteca) {
        return devolucionService.listarPorBiblioteca(idBiblioteca);
    }

    @GetMapping("/personal/{idPersonal}")
    public List<Devolucion> listarPorPersonal(
            @PathVariable Long idPersonal) {
        return devolucionService.listarPorPersonal(idPersonal);
    }

    @PostMapping
    public Devolucion crear(@RequestBody Devolucion devolucion) {
        return devolucionService.crear(devolucion);
    }

    @PutMapping("/{id}")
    public Devolucion actualizar(
            @PathVariable Long id,
            @RequestBody Devolucion devolucion) {
        return devolucionService.actualizar(id, devolucion);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        devolucionService.eliminar(id);
    }
}