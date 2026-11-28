package com.colibro.service;

import com.colibro.model.PersonalBiblioteca;
import com.colibro.model.Biblioteca;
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
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PersonalBibliotecaServiceTest {
    @Mock private PersonalBibliotecaRepository personalRepository;
    @Mock private BibliotecaRepository bibliotecaRepository;
    @Mock private UserRepository userRepository;
    @InjectMocks private PersonalBibliotecaService service;

    @Test
    void crear_funcionarioAsignaCargoDelRolYValoresPredeterminados() {
        prepararUsuario(RolColibro.FUNCIONARIO.getId());
        when(personalRepository.existsByIdUsuarioAndIdBiblioteca(10L, 20L)).thenReturn(false);
        when(personalRepository.existsByIdUsuarioAndEstadoIgnoreCase(10L, "ACTIVO")).thenReturn(false);
        when(personalRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        PersonalBiblioteca creado = service.registrarPersonal(asignacion("FUNCIONARIO"));

        assertEquals("FUNCIONARIO", creado.getCargo());
        assertEquals("ACTIVO", creado.getEstado());
        assertEquals(LocalDate.now(), creado.getFechaAsignacion());
        verify(personalRepository).save(creado);
    }

    @Test
    void crear_administradorBibliotecaPermiteCargoCoincidente() {
        prepararUsuario(RolColibro.ADMINISTRADOR_BIBLIOTECA.getId());
        when(personalRepository.existsByIdUsuarioAndIdBiblioteca(10L, 20L)).thenReturn(false);
        when(personalRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertEquals("ADMINISTRADOR_BIBLIOTECA",
                service.registrarPersonal(asignacion("ADMINISTRADOR_BIBLIOTECA")).getCargo());
        verify(personalRepository, never()).existsByIdUsuarioAndEstadoIgnoreCase(10L, "ACTIVO");
    }

    @Test
    void crear_rechazaCargoDiferenteDelRolSinGuardar() {
        prepararUsuario(RolColibro.FUNCIONARIO.getId());
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.registrarPersonal(asignacion("AUXILIAR")));
        assertEquals(400, error.getStatusCode().value());
        verify(personalRepository, never()).save(any());
    }

    @Test
    void crear_rechazaUsuarioSinRolPersonal() {
        prepararUsuario(RolColibro.USUARIO.getId());
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.registrarPersonal(asignacion("USUARIO")));
        assertEquals(400, error.getStatusCode().value());
        verify(personalRepository, never()).save(any());
    }

    @Test
    void crear_rechazaUsuarioInactivo() {
        User usuario = usuario(RolColibro.FUNCIONARIO.getId()); usuario.setEstado("INACTIVO");
        when(bibliotecaRepository.existsById(20L)).thenReturn(true);
        when(userRepository.findById(10L)).thenReturn(Optional.of(usuario));
        assertThrows(ResponseStatusException.class, () -> service.registrarPersonal(asignacion("FUNCIONARIO")));
        verify(personalRepository, never()).save(any());
    }

    @Test
    void crear_rechazaDuplicadoYSegundaAsignacionActivaDeFuncionario() {
        prepararUsuario(RolColibro.FUNCIONARIO.getId());
        when(personalRepository.existsByIdUsuarioAndIdBiblioteca(10L, 20L)).thenReturn(true);
        ResponseStatusException duplicate = assertThrows(ResponseStatusException.class,
                () -> service.registrarPersonal(asignacion("FUNCIONARIO")));
        assertEquals(409, duplicate.getStatusCode().value());

        when(personalRepository.existsByIdUsuarioAndIdBiblioteca(10L, 20L)).thenReturn(false);
        when(personalRepository.existsByIdUsuarioAndEstadoIgnoreCase(10L, "ACTIVO")).thenReturn(true);
        ResponseStatusException secondActive = assertThrows(ResponseStatusException.class,
                () -> service.registrarPersonal(asignacion("FUNCIONARIO")));
        assertEquals(409, secondActive.getStatusCode().value());
        verify(personalRepository, never()).save(any());
    }

    @Test
    void actualizar_sinCargoEnBodyLoRecalculaDesdeRolYConservaCamposEditables() {
        PersonalBiblioteca existente = asignacion("AUXILIAR");
        existente.setIdPersonal(30L); existente.setEstado("ACTIVO");
        PersonalBiblioteca datos = new PersonalBiblioteca();
        datos.setIdBiblioteca(21L); datos.setFechaAsignacion(LocalDate.of(2026, 11, 27));
        when(userRepository.findById(10L)).thenReturn(Optional.of(usuario(RolColibro.FUNCIONARIO.getId())));
        when(personalRepository.findById(30L)).thenReturn(Optional.of(existente));
        when(personalRepository.existsByIdUsuarioAndIdBibliotecaAndIdPersonalNot(10L, 21L, 30L)).thenReturn(false);
        when(bibliotecaRepository.existsById(21L)).thenReturn(true);
        when(personalRepository.existsByIdUsuarioAndEstadoIgnoreCaseAndIdPersonalNot(10L, "ACTIVO", 30L)).thenReturn(false);
        when(personalRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        PersonalBiblioteca actualizado = service.actualizarPersonal(30L, datos);

        assertEquals("FUNCIONARIO", actualizado.getCargo());
        assertEquals(21L, actualizado.getIdBiblioteca());
        assertEquals(LocalDate.of(2026, 11, 27), actualizado.getFechaAsignacion());
    }

    @Test
    void actualizar_rechazaCargoDiferenteDelRol() {
        PersonalBiblioteca existente = asignacion("FUNCIONARIO"); existente.setIdPersonal(30L); existente.setEstado("ACTIVO");
        PersonalBiblioteca datos = new PersonalBiblioteca(); datos.setCargo("AUXILIAR");
        when(personalRepository.findById(30L)).thenReturn(Optional.of(existente));
        when(personalRepository.existsByIdUsuarioAndIdBibliotecaAndIdPersonalNot(10L, 20L, 30L)).thenReturn(false);
        when(bibliotecaRepository.existsById(20L)).thenReturn(true);
        when(userRepository.findById(10L)).thenReturn(Optional.of(usuario(RolColibro.FUNCIONARIO.getId())));

        assertThrows(ResponseStatusException.class, () -> service.actualizarPersonal(30L, datos));
        verify(personalRepository, never()).save(any());
    }

    @Test
    void consultarAsignacionActiva_devuelveDatosDeBibliotecaDelUsuarioAutenticado() {
        PersonalBiblioteca assignment = asignacion("FUNCIONARIO");
        assignment.setIdPersonal(30L); assignment.setEstado("ACTIVO");
        Biblioteca biblioteca = new Biblioteca(); biblioteca.setIdBiblioteca(20L);
        biblioteca.setNombre("Biblioteca Piloto"); biblioteca.setDireccion("Calle 1");
        biblioteca.setCiudad("Bogotá"); biblioteca.setEstado("ACTIVO");
        when(personalRepository.findByIdUsuarioAndEstadoIgnoreCase(10L, "ACTIVO")).thenReturn(java.util.List.of(assignment));
        when(bibliotecaRepository.findById(20L)).thenReturn(Optional.of(biblioteca));

        var response = service.obtenerAsignacionActiva(10L);

        assertEquals(30L, response.idPersonal());
        assertEquals(10L, response.idUsuario());
        assertEquals(20L, response.idBiblioteca());
        assertEquals("Biblioteca Piloto", response.nombreBiblioteca());
    }

    @Test
    void consultarAsignacionActiva_sinAsignacionDevuelveNotFoundClaro() {
        when(personalRepository.findByIdUsuarioAndEstadoIgnoreCase(10L, "ACTIVO")).thenReturn(java.util.List.of());
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.obtenerAsignacionActiva(10L));
        assertEquals(404, error.getStatusCode().value());
    }
    private void prepararUsuario(Long roleId) {
        when(bibliotecaRepository.existsById(20L)).thenReturn(true);
        when(userRepository.findById(10L)).thenReturn(Optional.of(usuario(roleId)));
    }

    private User usuario(Long roleId) {
        User user = new User(); user.setIdUsuario(10L); user.setIdRol(roleId); user.setEstado("ACTIVO"); return user;
    }

    private PersonalBiblioteca asignacion(String cargo) {
        PersonalBiblioteca row = new PersonalBiblioteca(); row.setIdUsuario(10L); row.setIdBiblioteca(20L); row.setCargo(cargo); return row;
    }
}
