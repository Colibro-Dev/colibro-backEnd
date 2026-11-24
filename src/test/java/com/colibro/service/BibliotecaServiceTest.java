package com.colibro.service;

import com.colibro.model.Biblioteca;
import com.colibro.repository.BibliotecaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BibliotecaServiceTest {

    @Mock
    private BibliotecaRepository bibliotecaRepository;

    @InjectMocks
    private BibliotecaService bibliotecaService;

    @Test
    void registrarBiblioteca_correoDuplicado_lanzaExcepcion() {
        Biblioteca bib = new Biblioteca();
        bib.setNombre("Biblioteca Central");
        bib.setCorreo("piloto@colibro.com");

        when(bibliotecaRepository.existsByCorreoIgnoreCase("piloto@colibro.com")).thenReturn(true);

        assertThrows(RuntimeException.class, () -> bibliotecaService.registrarBiblioteca(bib));
        verify(bibliotecaRepository, never()).save(any());
    }

    @Test
    void registrarBiblioteca_correoVacio_lanzaExcepcion() {
        Biblioteca bib = new Biblioteca();
        bib.setNombre("Biblioteca Central");
        bib.setCorreo("");

        assertThrows(RuntimeException.class, () -> bibliotecaService.registrarBiblioteca(bib));
        verify(bibliotecaRepository, never()).save(any());
    }
}