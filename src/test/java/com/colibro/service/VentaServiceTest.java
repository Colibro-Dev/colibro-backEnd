package com.colibro.service;

import com.colibro.model.Libro;
import com.colibro.model.Venta;
import com.colibro.repository.BibliotecaRepository;
import com.colibro.repository.LibroRepository;
import com.colibro.repository.PersonalBibliotecaRepository;
import com.colibro.repository.VentaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private LibroRepository libroRepository;

    @Mock
    private BibliotecaRepository bibliotecaRepository;

    @Mock
    private PersonalBibliotecaRepository personalBibliotecaRepository;

    @InjectMocks
    private VentaService ventaService;

    @Test
    void registrarVenta_exitosa_descuentaStockYGuardaVenta() {
        Libro libro = new Libro();
        libro.setIdLibro(1L);
        libro.setIdBiblioteca(1L);
        libro.setStock(3);
        libro.setEstado("DISPONIBLE");
        libro.setPrecioLibro(BigDecimal.valueOf(35000));

        Venta venta = new Venta();
        venta.setIdLibro(1L);
        venta.setIdBiblioteca(1L);
        venta.setIdPersonal(1L);
        venta.setMetodoPago("efectivo");

        when(personalBibliotecaRepository.existsById(1L)).thenReturn(true);
        when(bibliotecaRepository.existsById(1L)).thenReturn(true);
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(libroRepository.save(any(Libro.class))).thenAnswer(inv -> inv.getArgument(0));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        Venta resultado = ventaService.registrarVenta(venta);

        assertNotNull(resultado.getFechaVenta());
        assertEquals("EFECTIVO", resultado.getMetodoPago());
        assertEquals(2, libro.getStock());
        assertEquals("DISPONIBLE", libro.getEstado());
        verify(libroRepository, times(1)).save(libro);
        verify(ventaRepository, times(1)).save(venta);
    }

    @Test
    void registrarVenta_sinStock_lanzaExcepcionYNoGuardaVenta() {
        Libro libroAgotado = new Libro();
        libroAgotado.setIdLibro(1L);
        libroAgotado.setStock(0);
        libroAgotado.setEstado("AGOTADO");

        Venta venta = new Venta();
        venta.setIdLibro(1L);
        venta.setIdBiblioteca(1L);
        venta.setIdPersonal(1L);
        venta.setMetodoPago("TARJETA");

        when(personalBibliotecaRepository.existsById(1L)).thenReturn(true);
        when(bibliotecaRepository.existsById(1L)).thenReturn(true);
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libroAgotado));

        assertThrows(RuntimeException.class, () -> ventaService.registrarVenta(venta));
        verify(ventaRepository, never()).save(any());
    }
}