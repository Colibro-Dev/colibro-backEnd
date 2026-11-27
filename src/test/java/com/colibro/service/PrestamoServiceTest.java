package com.colibro.service;

import com.colibro.model.Biblioteca;
import com.colibro.model.Libro;
import com.colibro.model.PersonalBiblioteca;
import com.colibro.model.Prestamo;
import com.colibro.model.RolColibro;
import com.colibro.model.User;
import com.colibro.repository.BibliotecaRepository;
import com.colibro.repository.LibroRepository;
import com.colibro.repository.PersonalBibliotecaRepository;
import com.colibro.repository.PrestamoRepository;
import com.colibro.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PrestamoServiceTest {
    @Mock private PrestamoRepository prestamoRepository;
    @Mock private UserRepository userRepository;
    @Mock private LibroRepository libroRepository;
    @Mock private BibliotecaRepository bibliotecaRepository;
    @Mock private PersonalBibliotecaRepository personalRepository;
    @InjectMocks private PrestamoService service;

    @BeforeEach
    void setUpReferences() {
        when(userRepository.findById(12L)).thenReturn(Optional.of(user(12L, RolColibro.USUARIO.getId(), "ACTIVO")));
        when(userRepository.findById(5L)).thenReturn(Optional.of(user(5L, RolColibro.FUNCIONARIO.getId(), "ACTIVO")));
        when(libroRepository.findById(6L)).thenReturn(Optional.of(book(6L, 2L)));
        when(bibliotecaRepository.findById(2L)).thenReturn(Optional.of(library(2L, "ACTIVO")));
        when(personalRepository.findById(4L)).thenReturn(Optional.of(assignment(4L, 5L, 2L, "FUNCIONARIO", "ACTIVO")));
        when(prestamoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void crear_aceptaReferenciasCoherentesYFechaLimiteIgual() {
        Prestamo resultado = service.crear(loan(LocalDate.of(2026, 11, 27), LocalDate.of(2026, 11, 27)));
        assertEquals("ACTIVO", resultado.getEstado());
        verify(prestamoRepository).save(resultado);
    }

    @Test
    void crear_rechazaUsuarioLibroBibliotecaOPersonalInexistentes() {
        when(userRepository.findById(12L)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class,
                () -> service.crear(loan(LocalDate.now(), LocalDate.now().plusDays(1))));
        verify(prestamoRepository, never()).save(any());
    }

    @Test
    void crear_rechazaBibliotecaInactivaLibroDeOtraBibliotecaOPersonalInactivo() {
        when(bibliotecaRepository.findById(2L)).thenReturn(Optional.of(library(2L, "INACTIVO")));
        assertThrows(ResponseStatusException.class, () -> service.crear(loan(LocalDate.now(), LocalDate.now())));

        when(bibliotecaRepository.findById(2L)).thenReturn(Optional.of(library(2L, "ACTIVO")));
        when(libroRepository.findById(6L)).thenReturn(Optional.of(book(6L, 3L)));
        assertThrows(ResponseStatusException.class, () -> service.crear(loan(LocalDate.now(), LocalDate.now())));

        when(libroRepository.findById(6L)).thenReturn(Optional.of(book(6L, 2L)));
        when(personalRepository.findById(4L)).thenReturn(Optional.of(assignment(4L, 5L, 2L, "FUNCIONARIO", "INACTIVO")));
        assertThrows(ResponseStatusException.class, () -> service.crear(loan(LocalDate.now(), LocalDate.now())));
        verify(prestamoRepository, never()).save(any());
    }

    @Test
    void crear_rechazaPersonalConCargoInconsistenteYFechasInvertidas() {
        when(personalRepository.findById(4L)).thenReturn(Optional.of(assignment(4L, 5L, 2L, "AUXILIAR", "ACTIVO")));
        assertThrows(ResponseStatusException.class, () -> service.crear(loan(LocalDate.now(), LocalDate.now())));
        assertThrows(ResponseStatusException.class,
                () -> service.crear(loan(LocalDate.of(2026, 11, 28), LocalDate.of(2026, 11, 27))));
        verify(prestamoRepository, never()).save(any());
    }

    @Test
    void actualizar_rechazaFechaLimiteAnteriorALaFechaInicial() {
        Prestamo existente = loan(LocalDate.of(2026, 11, 27), LocalDate.of(2026, 12, 1));
        existente.setIdPrestamo(9L);
        when(prestamoRepository.findById(9L)).thenReturn(Optional.of(existente));
        Prestamo datos = new Prestamo(); datos.setFechaLimite(LocalDate.of(2026, 11, 26)); datos.setEstado("ACTIVO");
        assertThrows(ResponseStatusException.class, () -> service.actualizar(9L, datos));
        verify(prestamoRepository, never()).save(any());
    }

    private User user(Long id, Long roleId, String state) {
        User user = new User(); user.setIdUsuario(id); user.setIdRol(roleId); user.setEstado(state); return user;
    }
    private Libro book(Long id, Long libraryId) { Libro book = new Libro(); book.setIdLibro(id); book.setIdBiblioteca(libraryId); return book; }
    private Biblioteca library(Long id, String state) { Biblioteca library = new Biblioteca(); library.setIdBiblioteca(id); library.setEstado(state); return library; }
    private PersonalBiblioteca assignment(Long id, Long userId, Long libraryId, String cargo, String state) {
        PersonalBiblioteca row = new PersonalBiblioteca(); row.setIdPersonal(id); row.setIdUsuario(userId); row.setIdBiblioteca(libraryId); row.setCargo(cargo); row.setEstado(state); return row;
    }
    private Prestamo loan(LocalDate start, LocalDate limit) {
        Prestamo loan = new Prestamo(); loan.setIdUsuario(12L); loan.setIdLibro(6L); loan.setIdBiblioteca(2L);
        loan.setIdPersonal(4L); loan.setFechaPrestamo(start); loan.setFechaLimite(limit); loan.setPrecioPrestamo(BigDecimal.ZERO); return loan;
    }
}
