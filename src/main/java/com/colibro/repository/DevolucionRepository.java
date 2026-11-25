package com.colibro.repository;

import com.colibro.model.Devolucion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DevolucionRepository extends JpaRepository<Devolucion, Long> {

    List<Devolucion> findByIdPrestamo(Long idPrestamo);

    List<Devolucion> findByIdBiblioteca(Long idBiblioteca);

    List<Devolucion> findByIdPersonal(Long idPersonal);
}