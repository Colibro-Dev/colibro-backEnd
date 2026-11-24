package com.colibro.repository;

import com.colibro.model.Biblioteca;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BibliotecaRepository extends JpaRepository<Biblioteca, Long> {
    boolean existsByCorreoIgnoreCase(String correo);
    Optional<Biblioteca> findByCorreoIgnoreCase(String correo);
}