package com.colibro.controller;

import com.colibro.controller.dto.UserRegistrationRequest;
import com.colibro.model.User;
import com.colibro.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @Test
    void registrarUsuario_soloMapeaCamposPermitidosDelDto() {
        UserRegistrationRequest request = new UserRegistrationRequest(
                "Ana", "Prueba", "ana@example.test", "clave-prueba", "555-0100", "TEST-100");
        when(userService.registrarUsuario(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        userController.registrarUsuario(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userService).registrarUsuario(captor.capture());
        User mapeado = captor.getValue();
        assertEquals("Ana", mapeado.getNombre());
        assertEquals("Prueba", mapeado.getApellido());
        assertEquals("ana@example.test", mapeado.getCorreo());
        assertEquals("clave-prueba", mapeado.getContrasena());
        assertNull(mapeado.getIdRol());
        assertNull(mapeado.getFechaRegistro());

        Set<String> camposAceptados = Arrays.stream(UserRegistrationRequest.class.getRecordComponents())
                .map(component -> component.getName())
                .collect(Collectors.toSet());
        assertEquals(Set.of("nombre", "apellido", "correo", "contrasena", "telefono", "identificacion"),
                camposAceptados);
    }
}
