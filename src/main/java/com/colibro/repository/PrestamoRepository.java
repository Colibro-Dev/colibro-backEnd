package com.colibro.repository;

import com.colibro.model.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    List<Prestamo> findByIdUsuario(Long idUsuario);

    List<Prestamo> findByIdBiblioteca(Long idBiblioteca);

    List<Prestamo> findByIdPersonal(Long idPersonal);

    List<Prestamo> findByEstadoIgnoreCase(String estado);

    boolean existsByIdLibro(Long idLibro);
}
