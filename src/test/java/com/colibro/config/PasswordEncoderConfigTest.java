package com.colibro.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class PasswordEncoderConfigTest {

    @Test
    void passwordEncoderConfig_proveeBCrypt() {
        PasswordEncoder encoder = new PasswordEncoderConfig().passwordEncoder();

        assertInstanceOf(BCryptPasswordEncoder.class, encoder);
        String hash = encoder.encode("clave-prueba");
        assertNotEquals("clave-prueba", hash);
        assertTrue(encoder.matches("clave-prueba", hash));
    }
}
