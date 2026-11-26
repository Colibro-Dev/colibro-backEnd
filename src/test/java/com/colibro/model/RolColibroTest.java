package com.colibro.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RolColibroTest {

    @Test
    void idsCoincidenConLosRolesDefinitivosDeColibro() {
        assertEquals(1L, RolColibro.ADMINISTRADOR_GENERAL.getId());
        assertEquals(2L, RolColibro.ADMINISTRADOR_BIBLIOTECA.getId());
        assertEquals(3L, RolColibro.FUNCIONARIO.getId());
        assertEquals(4L, RolColibro.USUARIO.getId());
    }
}
