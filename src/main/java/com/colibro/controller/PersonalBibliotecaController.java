package com.colibro.controller;

import com.colibro.model.PersonalBiblioteca;
import com.colibro.service.PersonalBibliotecaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/personal-biblioteca")
@RequiredArgsConstructor
public class PersonalBibliotecaController {

    private final PersonalBibliotecaService personalBibliotecaService;

    @PostMapping
    public ResponseEntity<PersonalBiblioteca> crear(@RequestBody PersonalBiblioteca personal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(personalBibliotecaService.registrarPersonal(personal));
    }

    @GetMapping
    public ResponseEntity<List<PersonalBiblioteca>> listar() {
        return ResponseEntity.ok(personalBibliotecaService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PersonalBiblioteca> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(personalBibliotecaService.obtenerPorId(id));
    }

    @GetMapping("/biblioteca/{idBiblioteca}")
    public ResponseEntity<List<PersonalBiblioteca>> listarPorBiblioteca(@PathVariable Long idBiblioteca) {
        return ResponseEntity.ok(personalBibliotecaService.listarPorBiblioteca(idBiblioteca));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PersonalBiblioteca> actualizar(@PathVariable Long id,
                                                         @RequestBody PersonalBiblioteca datos) {
        return ResponseEntity.ok(personalBibliotecaService.actualizarPersonal(id, datos));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        personalBibliotecaService.eliminarPersonal(id);
        return ResponseEntity.noContent().build();
    }
}