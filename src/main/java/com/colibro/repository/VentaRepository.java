package com.colibro.repository;

import com.colibro.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Long> {
    
    // Filtros por biblioteca o libro si los necesitas
    List<Venta> findByIdBiblioteca(Long idBiblioteca);
    List<Venta> findByIdLibro(Long idLibro);
    boolean existsByIdLibro(Long idLibro);
}
