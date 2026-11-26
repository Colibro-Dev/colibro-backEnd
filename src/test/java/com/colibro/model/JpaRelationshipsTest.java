package com.colibro.model;

import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JpaRelationshipsTest {

    @Test
    void existingForeignKeyColumnsAreMappedAsReadOnlyAssociations() {
        Map<Class<?>, Map<String, String>> joins = Map.of(
                User.class, Map.of("rol", "id_rol"),
                PersonalBiblioteca.class, Map.of("usuario", "id_usuario", "biblioteca", "id_biblioteca"),
                Libro.class, Map.of("categoria", "id_categoria", "clasificacion", "id_clasificacion", "biblioteca", "id_biblioteca"),
                Reserva.class, Map.of("usuario", "id_usuario", "libro", "id_libro"),
                Prestamo.class, Map.of("usuario", "id_usuario", "libro", "id_libro", "biblioteca", "id_biblioteca", "personal", "id_personal"),
                Devolucion.class, Map.of("prestamo", "id_prestamo", "biblioteca", "id_biblioteca", "personal", "id_personal"),
                Venta.class, Map.of("libro", "id_libro", "biblioteca", "id_biblioteca", "personal", "id_personal")
        );

        joins.forEach((entityType, entityJoins) -> entityJoins.forEach((fieldName, columnName) -> {
            Field field = assertDoesNotThrow(() -> entityType.getDeclaredField(fieldName));
            assertNotNull(field.getAnnotation(ManyToOne.class), entityType.getSimpleName() + "." + fieldName);
            JoinColumn joinColumn = field.getAnnotation(JoinColumn.class);
            assertNotNull(joinColumn, entityType.getSimpleName() + "." + fieldName);
            assertEquals(columnName, joinColumn.name());
            assertFalse(joinColumn.insertable());
            assertFalse(joinColumn.updatable());
        }));
    }

    @Test
    void roleNameAndUserLibraryPairDeclareUniqueness() {
        assertUniqueConstraint(Role.class, "uk_roles_nombre_rol", "nombre_rol");
        assertUniqueConstraint(
                PersonalBiblioteca.class,
                "uk_personal_usuario_biblioteca",
                "id_usuario", "id_biblioteca");
    }

    private void assertUniqueConstraint(Class<?> entityType, String expectedName, String... columns) {
        Table table = entityType.getAnnotation(Table.class);
        assertNotNull(table);
        for (UniqueConstraint constraint : table.uniqueConstraints()) {
            if (expectedName.equals(constraint.name())) {
                assertArrayEquals(columns, constraint.columnNames());
                return;
            }
        }
        fail("Missing unique constraint " + expectedName + " on " + entityType.getSimpleName());
    }
}
