package com.colibro.service;

import com.colibro.model.Libro;
import com.colibro.model.Reserva;
import com.colibro.repository.LibroRepository;
import com.colibro.repository.ReservaRepository;
import com.colibro.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private ReservaRepository reservaRepository;

    @Mock
    private LibroRepository libroRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ReservaService reservaService;

    @Test
    void registrarReserva_exitosa_asignaFechasYEstadoActiva() {
        Libro libro = new Libro();
        libro.setIdLibro(1L);
        libro.setStock(2);
        libro.setEstado("DISPONIBLE");

        Reserva reserva = new Reserva();
        reserva.setIdUsuario(1L);
        reserva.setIdLibro(1L);

        when(userRepository.existsById(1L)).thenReturn(true);
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));

        Reserva guardada = reservaService.registrarReserva(reserva);

        assertEquals("ACTIVA", guardada.getEstado());
        assertEquals(LocalDate.now(), guardada.getFechaReserva());
        assertEquals(LocalDate.now().plusDays(3), guardada.getFechaExpiracion());
        verify(reservaRepository, times(1)).save(reserva);
    }

    @Test
    void registrarReserva_libroSinStock_lanzaExcepcion() {
        Libro libroAgotado = new Libro();
        libroAgotado.setIdLibro(1L);
        libroAgotado.setStock(0);
        libroAgotado.setEstado("AGOTADO");

        Reserva reserva = new Reserva();
        reserva.setIdUsuario(1L);
        reserva.setIdLibro(1L);

        when(userRepository.existsById(1L)).thenReturn(true);
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libroAgotado));

        assertThrows(RuntimeException.class, () -> reservaService.registrarReserva(reserva));
        verify(reservaRepository, never()).save(any());
    }

    @Test
    void listarPorUsuario_reservaVencida_cambiaEstadoAExpirada() {
        Reserva vencida = new Reserva();
        vencida.setIdUsuario(1L);
        vencida.setEstado("ACTIVA");
        vencida.setFechaReserva(LocalDate.now().minusDays(5));
        vencida.setFechaExpiracion(LocalDate.now().minusDays(1));

        when(userRepository.existsById(1L)).thenReturn(true);
        when(reservaRepository.findByIdUsuario(1L)).thenReturn(List.of(vencida));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));

        List<Reserva> resultado = reservaService.listarPorUsuario(1L);

        assertEquals("EXPIRADA", resultado.get(0).getEstado());
        verify(reservaRepository, times(1)).save(vencida);
    }
}