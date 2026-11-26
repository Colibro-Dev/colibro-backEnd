package com.colibro.model;

/** Identificadores canónicos de los roles definidos para Colibro. */
public enum RolColibro {
    ADMINISTRADOR_GENERAL(1L),
    ADMINISTRADOR_BIBLIOTECA(2L),
    FUNCIONARIO(3L),
    USUARIO(4L);

    private final Long id;

    RolColibro(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
