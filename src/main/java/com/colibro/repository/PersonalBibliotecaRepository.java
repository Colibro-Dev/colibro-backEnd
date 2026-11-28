package com.colibro.repository;

import com.colibro.model.PersonalBiblioteca;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PersonalBibliotecaRepository extends JpaRepository<PersonalBiblioteca, Long> {
    List<PersonalBiblioteca> findByIdBiblioteca(Long idBiblioteca);
    List<PersonalBiblioteca> findByIdUsuario(Long idUsuario);
    List<PersonalBiblioteca> findByIdUsuarioAndEstadoIgnoreCase(Long idUsuario, String estado);
    boolean existsByIdUsuarioAndIdBiblioteca(
        Long idUsuario,
        Long idBiblioteca
    );

    boolean existsByIdUsuarioAndIdBibliotecaAndEstadoIgnoreCase(
            Long idUsuario,
            Long idBiblioteca,
            String estado
    );

    boolean existsByIdPersonalAndIdUsuarioAndIdBibliotecaAndEstadoIgnoreCase(
            Long idPersonal,
            Long idUsuario,
            Long idBiblioteca,
            String estado
    );

    boolean existsByIdUsuarioAndIdBibliotecaAndIdPersonalNot(
            Long idUsuario,
            Long idBiblioteca,
            Long idPersonal
    );

    boolean existsByIdUsuarioAndEstadoIgnoreCase(Long idUsuario, String estado);

    boolean existsByIdUsuarioAndEstadoIgnoreCaseAndIdPersonalNot(
            Long idUsuario,
            String estado,
            Long idPersonal
    );
}
