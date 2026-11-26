package com.colibro.service;

import com.colibro.controller.dto.PermissionItem;
import com.colibro.controller.dto.RolePermissionsResponse;
import com.colibro.model.RolColibro;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** Static role capability catalog used to build frontend screens. Not an authorization mechanism. */
@Service
public class RolePermissionCatalogService {

    private static final Map<RolColibro, List<PermissionItem>> PERMISSIONS = Map.of(
            RolColibro.ADMINISTRADOR_GENERAL, List.of(
                    p("bibliotecas.consultar", "bibliotecas", "consultar", "GLOBAL"),
                    p("bibliotecas.crear", "bibliotecas", "crear", "GLOBAL"),
                    p("bibliotecas.editar", "bibliotecas", "editar", "GLOBAL"),
                    p("bibliotecas.cambiar_estado", "bibliotecas", "cambiar_estado", "GLOBAL"),
                    p("usuarios.consultar", "usuarios", "consultar", "GLOBAL"),
                    p("usuarios.crear", "usuarios", "crear", "GLOBAL"),
                    p("usuarios.editar", "usuarios", "editar", "GLOBAL"),
                    p("usuarios.bloquear", "usuarios", "bloquear", "GLOBAL"),
                    p("usuarios.desbloquear", "usuarios", "desbloquear", "GLOBAL"),
                    p("personal.crear_funcionario", "personal", "crear_funcionario", "GLOBAL"),
                    p("personal.crear_administrador_biblioteca", "personal", "crear_administrador_biblioteca", "GLOBAL"),
                    p("personal.asignar_bibliotecas", "personal", "asignar_bibliotecas", "GLOBAL"),
                    p("roles.consultar", "roles", "consultar", "GLOBAL"),
                    p("roles.asignar", "roles", "asignar", "GLOBAL"),
                    p("catalogo.consultar", "catalogo", "consultar", "GLOBAL"),
                    p("categorias.administrar", "categorias", "administrar", "GLOBAL"),
                    p("clasificaciones.administrar", "clasificaciones", "administrar", "GLOBAL"),
                    p("libros.consultar", "libros", "consultar", "GLOBAL"),
                    p("libros.administrar", "libros", "administrar", "GLOBAL"),
                    p("libros.eliminar", "libros", "eliminar", "GLOBAL"),
                    p("inventario.administrar", "inventario", "administrar", "GLOBAL"),
                    p("reservas.administrar", "reservas", "administrar", "GLOBAL"),
                    p("prestamos.administrar", "prestamos", "administrar", "GLOBAL"),
                    p("devoluciones.administrar", "devoluciones", "administrar", "GLOBAL"),
                    p("ventas.consultar", "ventas", "consultar", "GLOBAL"),
                    p("ventas.registrar", "ventas", "registrar", "GLOBAL"),
                    p("pagos.validar", "pagos", "validar", "GLOBAL"),
                    p("tarifas.consultar", "tarifas", "consultar", "GLOBAL"),
                    p("tarifas.configurar_referencia", "tarifas", "configurar_referencia", "GLOBAL"),
                    p("tarifas.configurar_biblioteca", "tarifas", "configurar_biblioteca", "GLOBAL"),
                    p("reportes.consultar", "reportes", "consultar", "GLOBAL"),
                    p("auditoria.consultar", "auditoria", "consultar", "GLOBAL"),
                    p("auditoria.corregir", "auditoria", "corregir", "GLOBAL")
            ),
            RolColibro.ADMINISTRADOR_BIBLIOTECA, List.of(
                    p("bibliotecas.consultar", "bibliotecas", "consultar", "ASIGNADAS"),
                    p("usuarios.consultar", "usuarios", "consultar", "ASIGNADAS"),
                    p("usuarios.crear", "usuarios", "crear", "ASIGNADAS"),
                    p("usuarios.editar", "usuarios", "editar", "ASIGNADAS"),
                    p("usuarios.bloquear", "usuarios", "bloquear", "ASIGNADAS"),
                    p("usuarios.desbloquear", "usuarios", "desbloquear", "ASIGNADAS"),
                    p("personal.consultar", "personal", "consultar", "ASIGNADAS"),
                    p("personal.crear_funcionario", "personal", "crear_funcionario", "ASIGNADAS"),
                    p("personal.asignar_funcionario", "personal", "asignar_funcionario", "ASIGNADAS"),
                    p("catalogo.consultar", "catalogo", "consultar", "GLOBAL"),
                    p("categorias.consultar", "categorias", "consultar", "GLOBAL"),
                    p("clasificaciones.consultar", "clasificaciones", "consultar", "GLOBAL"),
                    p("libros.consultar", "libros", "consultar", "ASIGNADAS"),
                    p("libros.administrar", "libros", "administrar", "ASIGNADAS"),
                    p("libros.eliminar", "libros", "eliminar", "ASIGNADAS"),
                    p("inventario.administrar", "inventario", "administrar", "ASIGNADAS"),
                    p("reservas.administrar", "reservas", "administrar", "ASIGNADAS"),
                    p("prestamos.administrar", "prestamos", "administrar", "ASIGNADAS"),
                    p("devoluciones.administrar", "devoluciones", "administrar", "ASIGNADAS"),
                    p("ventas.consultar", "ventas", "consultar", "ASIGNADAS"),
                    p("ventas.registrar", "ventas", "registrar", "ASIGNADAS"),
                    p("pagos.validar", "pagos", "validar", "ASIGNADAS"),
                    p("tarifas.consultar", "tarifas", "consultar", "ASIGNADAS"),
                    p("tarifas.configurar_biblioteca", "tarifas", "configurar_biblioteca", "ASIGNADAS"),
                    p("reportes.consultar", "reportes", "consultar", "ASIGNADAS")
            ),
            RolColibro.FUNCIONARIO, List.of(
                    p("bibliotecas.consultar", "bibliotecas", "consultar", "ASIGNADA"),
                    p("usuarios.consultar", "usuarios", "consultar", "ASIGNADA"),
                    p("usuarios.crear", "usuarios", "crear", "ASIGNADA"),
                    p("usuarios.editar", "usuarios", "editar", "ASIGNADA"),
                    p("usuarios.bloquear", "usuarios", "bloquear", "ASIGNADA"),
                    p("usuarios.desbloquear", "usuarios", "desbloquear", "ASIGNADA"),
                    p("catalogo.consultar", "catalogo", "consultar", "GLOBAL"),
                    p("categorias.consultar", "categorias", "consultar", "GLOBAL"),
                    p("clasificaciones.consultar", "clasificaciones", "consultar", "GLOBAL"),
                    p("libros.consultar", "libros", "consultar", "ASIGNADA"),
                    p("libros.administrar", "libros", "administrar", "ASIGNADA"),
                    p("inventario.administrar", "inventario", "administrar", "ASIGNADA"),
                    p("reservas.consultar", "reservas", "consultar", "ASIGNADA"),
                    p("reservas.registrar_presencial", "reservas", "registrar_presencial", "ASIGNADA"),
                    p("reservas.gestionar", "reservas", "gestionar", "ASIGNADA"),
                    p("prestamos.consultar", "prestamos", "consultar", "ASIGNADA"),
                    p("prestamos.registrar", "prestamos", "registrar", "ASIGNADA"),
                    p("devoluciones.consultar", "devoluciones", "consultar", "ASIGNADA"),
                    p("devoluciones.registrar", "devoluciones", "registrar", "ASIGNADA"),
                    p("ventas.consultar", "ventas", "consultar", "ASIGNADA"),
                    p("ventas.registrar", "ventas", "registrar", "ASIGNADA"),
                    p("pagos.validar", "pagos", "validar", "ASIGNADA"),
                    p("tarifas.consultar", "tarifas", "consultar", "ASIGNADA"),
                    p("cobros.aplicar", "cobros", "aplicar", "ASIGNADA"),
                    p("reportes.operativos", "reportes", "consultar_operativos", "ASIGNADA")
            ),
            RolColibro.USUARIO, List.of(
                    p("registro.publico", "registro", "registrarse", "PROPIO"),
                    p("catalogo.consultar", "catalogo", "consultar", "GLOBAL"),
                    p("bibliotecas.consultar", "bibliotecas", "consultar", "GLOBAL"),
                    p("disponibilidad.consultar", "disponibilidad", "consultar", "GLOBAL"),
                    p("reservas.crear", "reservas", "crear", "PROPIO"),
                    p("reservas.consultar", "reservas", "consultar", "PROPIO"),
                    p("prestamos.consultar", "prestamos", "consultar", "PROPIO"),
                    p("perfil.gestionar", "perfil", "gestionar", "PROPIO"),
                    p("pagos.consultar", "pagos", "consultar", "PROPIO"),
                    p("cobros.consultar", "cobros", "consultar", "PROPIO")
            )
    );

    public List<RolePermissionsResponse> listarTodos() {
        return Arrays.stream(RolColibro.values()).map(this::toResponse).toList();
    }

    public RolePermissionsResponse buscarPorId(Long roleId) {
        RolColibro role = Arrays.stream(RolColibro.values())
                .filter(candidate -> candidate.getId().equals(roleId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rol no encontrado"));
        return toResponse(role);
    }

    private RolePermissionsResponse toResponse(RolColibro role) {
        return new RolePermissionsResponse(role.getId(), role.name(), PERMISSIONS.get(role));
    }

    private static PermissionItem p(String code, String module, String action, String scope) {
        return new PermissionItem(code, module, action, scope);
    }
}
