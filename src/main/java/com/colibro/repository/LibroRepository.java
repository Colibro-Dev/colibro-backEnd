package com.colibro.repository;

import com.colibro.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LibroRepository extends JpaRepository<Libro, Long> {
    Optional<Libro> findByIsbn(String isbn);
    
    // Métodos para los filtros que requiere el sistema
    List<Libro> findByIdBiblioteca(Long idBiblioteca);
    List<Libro> findByIdCategoria(Long idCategoria);
    List<Libro> findByIdClasificacion(Long idClasificacion);
}