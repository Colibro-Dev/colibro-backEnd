package com.colibro.repository;

import com.colibro.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    
    // Consulta para filtrar reservas por usuario
    List<Reserva> findByIdUsuario(Long idUsuario);

    // Consulta para filtrar reservas por libro
    List<Reserva> findByIdLibro(Long idLibro);
    List<Reserva> findByIdLibroIn(List<Long> idsLibro);

    // Consulta para buscar reservas por estado
    List<Reserva> findByEstado(String estado);

    boolean existsByIdLibro(Long idLibro);
}
