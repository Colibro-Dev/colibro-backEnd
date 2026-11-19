package com.colibro.repository;

import com.colibro.model.Biblioteca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BibliotecaRepository extends JpaRepository<Biblioteca, Long> {
    boolean existsByCorreoIgnoreCase(String correo);
}