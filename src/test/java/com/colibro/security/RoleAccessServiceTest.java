package com.colibro.security;

import com.colibro.model.Biblioteca;
import com.colibro.model.Devolucion;
import com.colibro.model.Libro;
import com.colibro.model.PersonalBiblioteca;
import com.colibro.model.Prestamo;
import com.colibro.model.Reserva;
import com.colibro.model.Role;
import com.colibro.model.RolColibro;
import com.colibro.model.User;
import com.colibro.model.Venta;
import com.colibro.repository.BibliotecaRepository;
import com.colibro.repository.DevolucionRepository;
import com.colibro.repository.LibroRepository;
import com.colibro.repository.PersonalBibliotecaRepository;
import com.colibro.repository.PrestamoRepository;
import com.colibro.repository.ReservaRepository;
import com.colibro.repository.UserRepository;
import com.colibro.repository.VentaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoleAccessServiceTest {
    @Mock private PersonalBibliotecaRepository personalRepository;
    @Mock private BibliotecaRepository bibliotecaRepository;
    @Mock private UserRepository userRepository;
    @Mock private LibroRepository libroRepository;
    @Mock private ReservaRepository reservaRepository;
    @Mock private PrestamoRepository prestamoRepository;
    @Mock private DevolucionRepository devolucionRepository;
    @Mock private VentaRepository ventaRepository;

    private RoleAccessService service() {
        return new RoleAccessService(personalRepository, bibliotecaRepository, userRepository, libroRepository,
                reservaRepository, prestamoRepository, devolucionRepository, ventaRepository);
    }

    @Test
    void administradorGeneralPuedeAsignarRolesDePersonalActivos() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L, 1L, "ACTIVO")));
        when(userRepository.findById(5L)).thenReturn(Optional.of(user(5L, 3L, "ACTIVO")));
        assertTrue(service().canCreateAssignment(auth(1L, "ROLE_ADMINISTRADOR_GENERAL"), 99L, 5L));
    }

    @Test
    void administradorDeBibliotecaSoloPuedeAsignarFuncionarioActivoEnSuBiblioteca() {
        when(userRepository.findById(2L)).thenReturn(Optional.of(user(2L, 2L, "ACTIVO")));
        when(userRepository.findById(5L)).thenReturn(Optional.of(user(5L, 3L, "ACTIVO")));
        Biblioteca library = new Biblioteca(); library.setIdBiblioteca(20L); library.setEstado("ACTIVO");
        when(bibliotecaRepository.findById(20L)).thenReturn(Optional.of(library));
        when(personalRepository.existsByIdUsuarioAndIdBibliotecaAndEstadoIgnoreCase(2L, 20L, "ACTIVO")).thenReturn(true);
        assertTrue(service().canCreateAssignment(auth(2L, "ROLE_ADMINISTRADOR_BIBLIOTECA"), 20L, 5L));

        when(userRepository.findById(9L)).thenReturn(Optional.of(user(9L, 2L, "ACTIVO")));
        assertFalse(service().canCreateAssignment(auth(2L, "ROLE_ADMINISTRADOR_BIBLIOTECA"), 20L, 9L));
    }

    @Test
    void deniegaAccesoDeBibliotecaSinAsignacionActiva() {
        when(userRepository.findById(3L)).thenReturn(Optional.of(user(3L, 3L, "ACTIVO")));
        Biblioteca library = new Biblioteca(); library.setIdBiblioteca(20L); library.setEstado("ACTIVO");
        when(bibliotecaRepository.findById(20L)).thenReturn(Optional.of(library));
        when(personalRepository.existsByIdUsuarioAndIdBibliotecaAndEstadoIgnoreCase(3L, 20L, "ACTIVO")).thenReturn(false);
        assertFalse(service().canManageLibrary(auth(3L, "ROLE_FUNCIONARIO"), 20L));
    }

    @Test
    void funcionarioObtieneSoloLaBibliotecaDeSuAsignacionActiva() {
        User funcionario = user(3L, 3L, "ACTIVO");
        when(userRepository.findById(3L)).thenReturn(Optional.of(funcionario));
        PersonalBiblioteca assignment = new PersonalBiblioteca();
        assignment.setIdPersonal(30L); assignment.setIdUsuario(3L); assignment.setIdBiblioteca(20L);
        assignment.setEstado("ACTIVO"); assignment.setCargo("FUNCIONARIO");
        when(personalRepository.findByIdUsuarioAndEstadoIgnoreCase(3L, "ACTIVO")).thenReturn(List.of(assignment));

        RoleAccessService access = service();
        Authentication auth = auth(3L, "ROLE_FUNCIONARIO");
        assertTrue(access.canReadOwnAssignment(auth));
        assertEquals(20L, access.currentActiveLibraryId(auth));

        Biblioteca assigned = new Biblioteca(); assigned.setIdBiblioteca(20L); assigned.setEstado("ACTIVO");
        Biblioteca foreign = new Biblioteca(); foreign.setIdBiblioteca(21L); foreign.setEstado("ACTIVO");
        when(bibliotecaRepository.findById(20L)).thenReturn(Optional.of(assigned));
        when(bibliotecaRepository.findById(21L)).thenReturn(Optional.of(foreign));
        when(personalRepository.existsByIdUsuarioAndIdBibliotecaAndEstadoIgnoreCase(3L, 20L, "ACTIVO")).thenReturn(true);
        when(personalRepository.existsByIdUsuarioAndIdBibliotecaAndEstadoIgnoreCase(3L, 21L, "ACTIVO")).thenReturn(false);
        assertTrue(access.canManageLibrary(auth, 20L));
        assertFalse(access.canManageLibrary(auth, 21L));
    }

    @Test
    void funcionarioSinAsignacionActivaNoRecibeBiblioteca() {
        when(userRepository.findById(3L)).thenReturn(Optional.of(user(3L, 3L, "ACTIVO")));
        when(personalRepository.findByIdUsuarioAndEstadoIgnoreCase(3L, "ACTIVO")).thenReturn(List.of());
        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> service().currentActiveLibraryId(auth(3L, "ROLE_FUNCIONARIO")));
    }
    private Authentication auth(long uid, String role) {
        Jwt jwt = Jwt.withTokenValue("test-token").header("alg", "none").claim("uid", uid).build();
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(jwt);
        when(authentication.isAuthenticated()).thenReturn(true);
        doReturn(List.of(new SimpleGrantedAuthority(role))).when(authentication).getAuthorities();
        return authentication;
    }

    private User user(Long id, Long roleId, String state) {
        User user = new User(); user.setIdUsuario(id); user.setIdRol(roleId); user.setEstado(state); return user;
    }
}
