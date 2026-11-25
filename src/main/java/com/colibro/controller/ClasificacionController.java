package com.colibro.controller;

import com.colibro.model.Clasificacion;
import com.colibro.service.ClasificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clasificaciones")
@RequiredArgsConstructor
public class ClasificacionController {

    private final ClasificacionService clasificacionService;

    @PostMapping
    public ResponseEntity<?> crearClasificacion(@RequestBody Clasificacion clasificacion) {
        try {
            return new ResponseEntity<>(clasificacionService.registrarClasificacion(clasificacion), HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
    try {
        return ResponseEntity.ok(clasificacionService.obtenerPorId(id));
    } catch (RuntimeException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }
}

    @GetMapping
    public ResponseEntity<List<Clasificacion>> listar() {
        return ResponseEntity.ok(clasificacionService.listarTodas());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarClasificacion(@PathVariable Long id) {
        clasificacionService.eliminarClasificacion(id);
        return ResponseEntity.noContent().build();
    }
}