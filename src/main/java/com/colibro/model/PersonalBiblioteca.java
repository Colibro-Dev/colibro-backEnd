package com.colibro.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDate;

@Entity
@Table(name = "personal_biblioteca", uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_personal_usuario_biblioteca",
                columnNames = {"id_usuario", "id_biblioteca"}
        )
})
@Data
public class PersonalBiblioteca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_personal")
    private Long idPersonal;

    @Column(name = "id_usuario", nullable = false)
    private Long idUsuario;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", referencedColumnName = "id_usuario", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_personal_usuario"))
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User usuario;

    @Column(name = "id_biblioteca", nullable = false)
    private Long idBiblioteca;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_biblioteca", referencedColumnName = "id_biblioteca", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_personal_biblioteca"))
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Biblioteca biblioteca;

    @Column(name = "cargo", nullable = false)
    private String cargo;

    @Column(name = "estado", nullable = false)
    private String estado;

    @Column(name = "fecha_asignacion", nullable = false)
    private LocalDate fechaAsignacion;
}
