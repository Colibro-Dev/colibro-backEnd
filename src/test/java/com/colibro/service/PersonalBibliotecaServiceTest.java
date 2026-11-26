package com.colibro.service;

import com.colibro.model.PersonalBiblioteca;
import com.colibro.model.RolColibro;
import com.colibro.model.User;
import com.colibro.repository.BibliotecaRepository;
import com.colibro.repository.PersonalBibliotecaRepository;
import com.colibro.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PersonalBibliotecaServiceTest {

    @Mock
    private PersonalBibliotecaRepository personalBibliotecaRepository;

    @Mock
    private BibliotecaRepository bibliotecaRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PersonalBibliotecaService personalBibliotecaService;

    @Test
    void registrarPersonal_aceptaFuncionarioConUnaAsignacionActiva() {
        prepararNuevoPersonal(RolColibro.FUNCIONARIO.getId());
        when(personalBibliotecaRepository.existsByIdUsuarioAndIdBiblioteca(10L, 20L)).thenReturn(false);
        when(personalBibliotecaRepository.save(any(PersonalBiblioteca.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PersonalBiblioteca resultado = personalBibliotecaService.registrarPersonal(personalNuevo());

        assertEquals("ACTIVO", resultado.getEstado());
        verify(personalBibliotecaRepository).existsByIdUsuarioAndEstadoIgnoreCase(10L, "ACTIVO");
        verify(personalBibliotecaRepository).save(any(PersonalBiblioteca.class));
    }

    @Test
    void registrarPersonal_aceptaAdministradorBibliotecaConVariasAsignaciones() {
        prepararNuevoPersonal(RolColibro.ADMINISTRADOR_BIBLIOTECA.getId());
        when(personalBibliotecaRepository.existsByIdUsuarioAndIdBiblioteca(10L, 20L)).thenReturn(false);
        when(personalBibliotecaRepository.save(any(PersonalBiblioteca.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertDoesNotThrow(() -> personalBibliotecaService.registrarPersonal(personalNuevo()));
        verify(personalBibliotecaRepository, never())
                .existsByIdUsuarioAndEstadoIgnoreCase(10L, "ACTIVO");
    }

    @Test
    void registrarPersonal_rechazaUsuarioSinRolDePersonal() {
        prepararNuevoPersonal(RolColibro.USUARIO.getId());

        assertThrows(RuntimeException.class,
                () -> personalBibliotecaService.registrarPersonal(personalNuevo()));
        verify(personalBibliotecaRepository, never()).save(any(PersonalBiblioteca.class));
    }

    @Test
    void registrarPersonal_rechazaFuncionarioConOtraAsignacionActiva() {
        prepararNuevoPersonal(RolColibro.FUNCIONARIO.getId());
        when(personalBibliotecaRepository.existsByIdUsuarioAndIdBiblioteca(10L, 20L)).thenReturn(false);
        when(personalBibliotecaRepository.existsByIdUsuarioAndEstadoIgnoreCase(10L, "ACTIVO"))
                .thenReturn(true);

        assertThrows(RuntimeException.class,
                () -> personalBibliotecaService.registrarPersonal(personalNuevo()));
        verify(personalBibliotecaRepository, never()).save(any(PersonalBiblioteca.class));
    }

    @Test
    void actualizarPersonal_aceptaFuncionarioYValidaAsignacionActivaUnica() {
        PersonalBiblioteca existente = new PersonalBiblioteca();
        existente.setIdPersonal(30L);
        existente.setIdUsuario(9L);
        existente.setIdBiblioteca(21L);
        existente.setCargo("Atención");
        existente.setEstado("ACTIVO");
        existente.setFechaAsignacion(LocalDate.now());

        User funcionario = new User();
        funcionario.setIdUsuario(10L);
        funcionario.setIdRol(RolColibro.FUNCIONARIO.getId());

        PersonalBiblioteca datos = new PersonalBiblioteca();
        datos.setIdUsuario(10L);
        datos.setIdBiblioteca(20L);

        when(personalBibliotecaRepository.findById(30L)).thenReturn(Optional.of(existente));
        when(personalBibliotecaRepository.existsByIdUsuarioAndIdBibliotecaAndIdPersonalNot(10L, 20L, 30L))
                .thenReturn(false);
        when(bibliotecaRepository.existsById(20L)).thenReturn(true);
        when(userRepository.findById(10L)).thenReturn(Optional.of(funcionario));
        when(personalBibliotecaRepository.existsByIdUsuarioAndEstadoIgnoreCaseAndIdPersonalNot(
                10L, "ACTIVO", 30L)).thenReturn(false);
        when(personalBibliotecaRepository.save(any(PersonalBiblioteca.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PersonalBiblioteca actualizado = personalBibliotecaService.actualizarPersonal(30L, datos);

        assertEquals(10L, actualizado.getIdUsuario());
        assertEquals(20L, actualizado.getIdBiblioteca());
        verify(personalBibliotecaRepository)
                .existsByIdUsuarioAndEstadoIgnoreCaseAndIdPersonalNot(10L, "ACTIVO", 30L);
    }

    private void prepararNuevoPersonal(Long idRol) {
        User user = new User();
        user.setIdUsuario(10L);
        user.setIdRol(idRol);
        when(bibliotecaRepository.existsById(20L)).thenReturn(true);
        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
    }

    private PersonalBiblioteca personalNuevo() {
        PersonalBiblioteca personal = new PersonalBiblioteca();
        personal.setIdUsuario(10L);
        personal.setIdBiblioteca(20L);
        personal.setCargo("Atención");
        return personal;
    }
}
