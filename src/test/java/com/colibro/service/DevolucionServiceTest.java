package com.colibro.service;

import com.colibro.model.Biblioteca;
import com.colibro.model.Devolucion;
import com.colibro.model.PersonalBiblioteca;
import com.colibro.model.Prestamo;
import com.colibro.model.RolColibro;
import com.colibro.model.User;
import com.colibro.repository.BibliotecaRepository;
import com.colibro.repository.DevolucionRepository;
import com.colibro.repository.PersonalBibliotecaRepository;
import com.colibro.repository.PrestamoRepository;
import com.colibro.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DevolucionServiceTest {
    @Mock private DevolucionRepository devolucionRepository;
    @Mock private PrestamoRepository prestamoRepository;
    @Mock private BibliotecaRepository bibliotecaRepository;
    @Mock private PersonalBibliotecaRepository personalRepository;
    @Mock private UserRepository userRepository;
    @InjectMocks private DevolucionService service;

    @BeforeEach
    void setUpReferences() {
        lenient().when(prestamoRepository.findById(7L)).thenReturn(Optional.of(loan(7L, 2L)));
        lenient().when(bibliotecaRepository.existsById(2L)).thenReturn(true);
        lenient().when(personalRepository.findById(4L)).thenReturn(Optional.of(assignment(4L, 5L, 2L, "ACTIVO")));
        lenient().when(userRepository.findById(5L)).thenReturn(Optional.of(user(5L)));
        lenient().when(devolucionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void crear_aceptaPrestamoBibliotecaPersonalYFechaValidosIncluyendoHoy() {
        Devolucion created = service.crear(returnRow(2L, 4L, LocalDate.now()));
        assertEquals(7L, created.getIdPrestamo());
        verify(devolucionRepository).save(created);
    }

    @Test
    void crear_rechazaFechaFutura() {
        assertThrows(ResponseStatusException.class,
                () -> service.crear(returnRow(2L, 4L, LocalDate.now().plusDays(1))));
        verify(devolucionRepository, never()).save(any());
    }

    @Test
    void crear_rechazaReferenciasInexistentesYBibliotecaInconsistente() {
        when(prestamoRepository.findById(7L)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> service.crear(returnRow(2L, 4L, LocalDate.now())));

        when(prestamoRepository.findById(7L)).thenReturn(Optional.of(loan(7L, 3L)));
        assertThrows(ResponseStatusException.class, () -> service.crear(returnRow(2L, 4L, LocalDate.now())));
        verify(devolucionRepository, never()).save(any());
    }

    @Test
    void crear_rechazaPersonalAjenoOInactivo() {
        when(personalRepository.findById(4L)).thenReturn(Optional.of(assignment(4L, 5L, 3L, "ACTIVO")));
        assertThrows(ResponseStatusException.class, () -> service.crear(returnRow(2L, 4L, LocalDate.now())));

        when(personalRepository.findById(4L)).thenReturn(Optional.of(assignment(4L, 5L, 2L, "INACTIVO")));
        assertThrows(ResponseStatusException.class, () -> service.crear(returnRow(2L, 4L, LocalDate.now())));
        verify(devolucionRepository, never()).save(any());
    }

    private User user(Long id) { User user = new User(); user.setIdUsuario(id); user.setIdRol(RolColibro.FUNCIONARIO.getId()); user.setEstado("ACTIVO"); return user; }
    private Prestamo loan(Long id, Long libraryId) { Prestamo loan = new Prestamo(); loan.setIdPrestamo(id); loan.setIdBiblioteca(libraryId); return loan; }
    private PersonalBiblioteca assignment(Long id, Long userId, Long libraryId, String state) {
        PersonalBiblioteca row = new PersonalBiblioteca(); row.setIdPersonal(id); row.setIdUsuario(userId); row.setIdBiblioteca(libraryId); row.setCargo("FUNCIONARIO"); row.setEstado(state); return row;
    }
    private Devolucion returnRow(Long libraryId, Long staffId, LocalDate date) {
        Devolucion row = new Devolucion(); row.setIdPrestamo(7L); row.setIdBiblioteca(libraryId); row.setIdPersonal(staffId); row.setFechaDevolucion(date); return row;
    }
}
