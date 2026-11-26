package com.colibro.service;

import com.colibro.model.RolColibro;
import com.colibro.model.User;
import com.colibro.repository.RoleRepository;
import com.colibro.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, roleRepository, new BCryptPasswordEncoder());
    }

    @Test
    void registrarUsuario_asignaSiempreRolUsuarioYGuardaContrasenaBCrypt() {
        User entrada = usuarioNuevo();
        entrada.setIdRol(RolColibro.ADMINISTRADOR_GENERAL.getId());

        when(roleRepository.existsById(RolColibro.USUARIO.getId())).thenReturn(true);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User guardado = userService.registrarUsuario(entrada);

        assertEquals(RolColibro.USUARIO.getId(), guardado.getIdRol());
        assertNotEquals("clave-prueba", guardado.getContrasena());
        assertTrue(new BCryptPasswordEncoder().matches("clave-prueba", guardado.getContrasena()));
        verify(roleRepository).existsById(RolColibro.USUARIO.getId());
        verify(userRepository).save(entrada);
    }

    @Test
    void desactivarUsuario_conservaRegistroYMarcaEstadoInactivo() {
        User existente = usuarioNuevo();
        existente.setIdUsuario(15L);
        when(userRepository.findById(15L)).thenReturn(Optional.of(existente));
        when(userRepository.save(existente)).thenReturn(existente);

        userService.desactivarUsuario(15L);

        assertEquals("INACTIVO", existente.getEstado());
        verify(userRepository).save(existente);
        verify(userRepository, never()).delete(any(User.class));
    }

    private User usuarioNuevo() {
        User user = new User();
        user.setNombre("Ana");
        user.setApellido("Prueba");
        user.setCorreo("ana@example.test");
        user.setIdentificacion("TEST-100");
        user.setContrasena("clave-prueba");
        return user;
    }
}
