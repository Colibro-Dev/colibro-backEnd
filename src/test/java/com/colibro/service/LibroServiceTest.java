package com.colibro.service;

import com.colibro.model.Libro;
import com.colibro.repository.LibroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibroServiceTest {

    @Mock
    private LibroRepository libroRepository;

    @InjectMocks
    private LibroService libroService;

    @Test
    void actualizarStock_aCero_cambiaEstadoAAgotado() {
        Libro libro = new Libro();
        libro.setIdLibro(1L);
        libro.setStock(4);
        libro.setEstado("DISPONIBLE");

        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(libroRepository.save(any(Libro.class))).thenAnswer(inv -> inv.getArgument(0));

        Libro actualizado = libroService.actualizarStock(1L, 0);

        assertEquals(0, actualizado.getStock());
        assertEquals("AGOTADO", actualizado.getEstado());
    }

    @Test
    void actualizarStock_negativo_lanzaExcepcion() {
        assertThrows(RuntimeException.class, () -> libroService.actualizarStock(1L, -1));
        verify(libroRepository, never()).save(any());
    }
}