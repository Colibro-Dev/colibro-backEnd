package com.colibro.security;

import com.colibro.model.PersonalBiblioteca;
import com.colibro.model.Libro;
import com.colibro.model.RolColibro;
import com.colibro.repository.BibliotecaRepository;
import com.colibro.repository.DevolucionRepository;
import com.colibro.repository.LibroRepository;
import com.colibro.repository.PersonalBibliotecaRepository;
import com.colibro.repository.PrestamoRepository;
import com.colibro.repository.ReservaRepository;
import com.colibro.repository.UserRepository;
import com.colibro.repository.VentaRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component("roleAccess")
public class RoleAccessService {

    private final PersonalBibliotecaRepository personalRepository;
    private final BibliotecaRepository bibliotecaRepository;
    private final UserRepository userRepository;
    private final LibroRepository libroRepository;
    private final ReservaRepository reservaRepository;
    private final PrestamoRepository prestamoRepository;
    private final DevolucionRepository devolucionRepository;
    private final VentaRepository ventaRepository;

    public RoleAccessService(
            PersonalBibliotecaRepository personalRepository,
            BibliotecaRepository bibliotecaRepository,
            UserRepository userRepository,
            LibroRepository libroRepository,
            ReservaRepository reservaRepository,
            PrestamoRepository prestamoRepository,
            DevolucionRepository devolucionRepository,
            VentaRepository ventaRepository) {
        this.personalRepository = personalRepository;
        this.bibliotecaRepository = bibliotecaRepository;
        this.userRepository = userRepository;
        this.libroRepository = libroRepository;
        this.reservaRepository = reservaRepository;
        this.prestamoRepository = prestamoRepository;
        this.devolucionRepository = devolucionRepository;
        this.ventaRepository = ventaRepository;
    }

    public boolean hasAnyRole(Authentication authentication, String... roleNames) {
        Long actorId = userId(authentication);
        if (actorId == null || authentication == null || !authentication.isAuthenticated()) return false;
        var actor = userRepository.findById(actorId).orElse(null);
        if (actor == null || !"ACTIVO".equalsIgnoreCase(actor.getEstado())) return false;
        return java.util.Arrays.stream(RolColibro.values())
                .filter(role -> role.getId().equals(actor.getIdRol()))
                .anyMatch(role -> Set.of(roleNames).contains("ROLE_" + role.name())
                        && authentication.getAuthorities().stream()
                        .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role.name())));
    }

    public boolean canManageLibrary(Authentication authentication, Long libraryId) {
        if (libraryId == null) return false;
        if (hasRole(authentication, RolColibro.ADMINISTRADOR_GENERAL)) return true;
        if (!hasAnyRole(authentication, "ROLE_ADMINISTRADOR_BIBLIOTECA", "ROLE_FUNCIONARIO")) return false;
        boolean libraryIsActive = bibliotecaRepository.findById(libraryId)
                .map(library -> "ACTIVO".equalsIgnoreCase(library.getEstado()))
                .orElse(false);
        if (!libraryIsActive) return false;
        Long userId = userId(authentication);
        return userId != null && personalRepository.existsByIdUsuarioAndIdBibliotecaAndEstadoIgnoreCase(
                userId, libraryId, "ACTIVO");
    }

    public boolean canCreateAssignment(Authentication authentication, Long libraryId, Long targetUserId) {
        if (!canManageLibrary(authentication, libraryId) || targetUserId == null) return false;
        if (hasRole(authentication, RolColibro.ADMINISTRADOR_GENERAL)) {
            return userRepository.findById(targetUserId)
                    .map(user -> "ACTIVO".equalsIgnoreCase(user.getEstado())
                            && (RolColibro.FUNCIONARIO.getId().equals(user.getIdRol())
                            || RolColibro.ADMINISTRADOR_BIBLIOTECA.getId().equals(user.getIdRol()))
                    )
                    .orElse(false);
        }
        return hasRole(authentication, RolColibro.ADMINISTRADOR_BIBLIOTECA)
                && userRepository.findById(targetUserId)
                        .map(user -> "ACTIVO".equalsIgnoreCase(user.getEstado())
                                && RolColibro.FUNCIONARIO.getId().equals(user.getIdRol()))
                        .orElse(false);
    }

    public boolean canUpdatePersonal(
            Authentication authentication, Long personalId, Long targetLibraryId, Long targetUserId) {
        if (hasRole(authentication, RolColibro.FUNCIONARIO)) return false;
        if (!canManagePersonal(authentication, personalId)) return false;
        PersonalBiblioteca current = personalRepository.findById(personalId).orElse(null);
        if (current == null) return false;
        if (targetLibraryId != null && !canManageLibrary(authentication, targetLibraryId)) return false;
        if (hasRole(authentication, RolColibro.ADMINISTRADOR_BIBLIOTECA)) {
            Long effectiveUserId = targetUserId == null ? current.getIdUsuario() : targetUserId;
            return userRepository.findById(current.getIdUsuario())
                    .map(user -> RolColibro.FUNCIONARIO.getId().equals(user.getIdRol()))
                    .orElse(false)
                    && userRepository.findById(effectiveUserId)
                    .map(user -> RolColibro.FUNCIONARIO.getId().equals(user.getIdRol())
                            && "ACTIVO".equalsIgnoreCase(user.getEstado()))
                    .orElse(false);
        }
        return true;
    }

    public boolean canUpdateBook(Authentication authentication, Long bookId, Long targetLibraryId) {
        if (bookId == null || targetLibraryId == null) return false;
        if (hasRole(authentication, RolColibro.ADMINISTRADOR_GENERAL)) return true;
        Libro current = libroRepository.findById(bookId).orElse(null);
        return current != null
                && canManageLibrary(authentication, current.getIdBiblioteca())
                && canManageLibrary(authentication, targetLibraryId);
    }
    public boolean canManageBook(Authentication authentication, Long bookId) {
        if (hasRole(authentication, RolColibro.ADMINISTRADOR_GENERAL)) return true;
        return bookId != null && libroRepository.findById(bookId)
                .map(book -> canManageLibrary(authentication, book.getIdBiblioteca()))
                .orElse(false);
    }

    public boolean canCreateReservation(Authentication authentication, Long targetUserId, Long bookId) {
        Long actorId = userId(authentication);
        if (actorId == null || targetUserId == null || bookId == null) return false;
        if (hasRole(authentication, RolColibro.ADMINISTRADOR_GENERAL)) return true;
        if (hasRole(authentication, RolColibro.USUARIO)) return actorId.equals(targetUserId);
        if (!hasAnyRole(authentication, "ROLE_ADMINISTRADOR_BIBLIOTECA", "ROLE_FUNCIONARIO")) return false;
        Long libraryId = libroRepository.findById(bookId).map(book -> book.getIdBiblioteca()).orElse(null);
        return canManageLibrary(authentication, libraryId);
    }

    public boolean canManageLoan(Authentication authentication, Long loanId) {
        if (hasRole(authentication, RolColibro.ADMINISTRADOR_GENERAL)) return true;
        var loan = prestamoRepository.findById(loanId).orElse(null);
        return loan != null && canOperateLoan(authentication, loan.getIdBiblioteca(), loan.getIdPersonal());
    }

    public boolean canOperateReturn(Authentication authentication, Long libraryId, Long personalId) {
        return canOperateLoan(authentication, libraryId, personalId);
    }

    public boolean canManageSale(Authentication authentication, Long libraryId, Long personalId) {
        return canOperateLoan(authentication, libraryId, personalId);
    }

    public boolean canViewUser(Authentication authentication, Long targetUserId) {
        Long actorId = userId(authentication);
        if (actorId == null || targetUserId == null || !isActive(actorId)) return false;
        if (hasRole(authentication, RolColibro.ADMINISTRADOR_GENERAL) || actorId.equals(targetUserId)) return true;
        if (!hasAnyRole(authentication, "ROLE_ADMINISTRADOR_BIBLIOTECA", "ROLE_FUNCIONARIO")) return false;

        Set<Long> libraryIds = activeLibraryIds(actorId);
        if (libraryIds.isEmpty()) return false;
        boolean hasLoanInScope = prestamoRepository.findByIdUsuario(targetUserId).stream()
                .anyMatch(loan -> libraryIds.contains(loan.getIdBiblioteca()));
        if (hasLoanInScope) return true;
        return reservaRepository.findByIdUsuario(targetUserId).stream()
                .map(reservation -> libroRepository.findById(reservation.getIdLibro()).orElse(null))
                .filter(java.util.Objects::nonNull)
                .anyMatch(book -> libraryIds.contains(book.getIdBiblioteca()));
    }

    public boolean canManagePersonal(Authentication authentication, Long personalId) {
        if (hasRole(authentication, RolColibro.ADMINISTRADOR_GENERAL)) return true;
        if (personalId == null) return false;
        Optional<PersonalBiblioteca> assignment = personalRepository.findById(personalId);
        if (assignment.isEmpty() || !"ACTIVO".equalsIgnoreCase(assignment.get().getEstado())) return false;
        if (hasRole(authentication, RolColibro.ADMINISTRADOR_BIBLIOTECA)) {
            return userRepository.findById(assignment.get().getIdUsuario())
                    .map(user -> RolColibro.FUNCIONARIO.getId().equals(user.getIdRol()))
                    .orElse(false)
                    && canManageLibrary(authentication, assignment.get().getIdBiblioteca());
        }
        Long actorId = userId(authentication);
        return hasRole(authentication, RolColibro.FUNCIONARIO)
                && actorId != null && actorId.equals(assignment.get().getIdUsuario());
    }

    public boolean canDeletePersonal(Authentication authentication, Long personalId) {
        if (hasRole(authentication, RolColibro.ADMINISTRADOR_GENERAL)) return true;
        if (!hasRole(authentication, RolColibro.ADMINISTRADOR_BIBLIOTECA) || personalId == null) return false;
        PersonalBiblioteca assignment = personalRepository.findById(personalId).orElse(null);
        return assignment != null
                && userRepository.findById(assignment.getIdUsuario())
                        .map(user -> RolColibro.FUNCIONARIO.getId().equals(user.getIdRol()))
                        .orElse(false)
                && canManageLibrary(authentication, assignment.getIdBiblioteca());
    }

    public boolean canAccessReservation(Authentication authentication, Long reservationId) {
        var reservation = reservaRepository.findById(reservationId).orElse(null);
        if (reservation == null) return false;
        Long actorId = userId(authentication);
        if (hasRole(authentication, RolColibro.ADMINISTRADOR_GENERAL)
                || (actorId != null && isActive(actorId) && actorId.equals(reservation.getIdUsuario()))) return true;
        Long libraryId = libroRepository.findById(reservation.getIdLibro())
                .map(book -> book.getIdBiblioteca()).orElse(null);
        return canManageLibrary(authentication, libraryId);
    }

    public boolean canManageReservation(Authentication authentication, Long reservationId) {
        if (hasRole(authentication, RolColibro.ADMINISTRADOR_GENERAL)) return true;
        if (reservationId == null) return false;
        var reservation = reservaRepository.findById(reservationId).orElse(null);
        if (reservation == null) return false;
        Long libraryId = libroRepository.findById(reservation.getIdLibro())
                .map(book -> book.getIdBiblioteca()).orElse(null);
        return canManageLibrary(authentication, libraryId);
    }

    public boolean canAccessLoan(Authentication authentication, Long loanId) {
        var loan = prestamoRepository.findById(loanId).orElse(null);
        if (loan == null) return false;
        Long actorId = userId(authentication);
        return hasRole(authentication, RolColibro.ADMINISTRADOR_GENERAL)
                || (actorId != null && isActive(actorId) && actorId.equals(loan.getIdUsuario()))
                || canManageLibrary(authentication, loan.getIdBiblioteca());
    }

    public boolean canOperateLoan(Authentication authentication, Long libraryId, Long personalId) {
        if (libraryId == null || personalId == null) return false;
        PersonalBiblioteca assignment = personalRepository.findById(personalId).orElse(null);
        if (assignment == null || !"ACTIVO".equalsIgnoreCase(assignment.getEstado())
                || !libraryId.equals(assignment.getIdBiblioteca())) return false;
        if (hasRole(authentication, RolColibro.ADMINISTRADOR_GENERAL)) return true;
        if (!canManageLibrary(authentication, libraryId)) return false;
        if (hasRole(authentication, RolColibro.ADMINISTRADOR_BIBLIOTECA)) return true;
        Long actorId = userId(authentication);
        return actorId != null && personalId != null
                && actorId.equals(assignment.getIdUsuario());
    }

    public boolean canAccessReturn(Authentication authentication, Long returnId) {
        var returned = devolucionRepository.findById(returnId).orElse(null);
        if (returned == null) return false;
        return hasRole(authentication, RolColibro.ADMINISTRADOR_GENERAL)
                || canManageLibrary(authentication, returned.getIdBiblioteca())
                || prestamoRepository.findById(returned.getIdPrestamo())
                        .map(loan -> userId(authentication) != null && isActive(userId(authentication))
                                && userId(authentication).equals(loan.getIdUsuario()))
                        .orElse(false);
    }

    public boolean canManageReturn(Authentication authentication, Long returnId) {
        if (hasRole(authentication, RolColibro.ADMINISTRADOR_GENERAL)) return true;
        var returned = devolucionRepository.findById(returnId).orElse(null);
        return returned != null && canOperateReturn(
                authentication, returned.getIdBiblioteca(), returned.getIdPersonal());
    }

    public boolean canAccessSale(Authentication authentication, Long saleId) {
        var sale = ventaRepository.findById(saleId).orElse(null);
        return sale != null && (hasRole(authentication, RolColibro.ADMINISTRADOR_GENERAL)
                || canManageLibrary(authentication, sale.getIdBiblioteca()));
    }

    public boolean canManageUser(Authentication authentication, Long targetUserId) {
        return hasRole(authentication, RolColibro.ADMINISTRADOR_GENERAL)
                || (canViewUser(authentication, targetUserId)
                && hasAnyRole(authentication, "ROLE_ADMINISTRADOR_BIBLIOTECA", "ROLE_FUNCIONARIO"));
    }

    public boolean canEditUser(Authentication authentication, Long targetUserId) {
        Long actorId = userId(authentication);
        return actorId != null && targetUserId != null && isActive(actorId)
                && (hasRole(authentication, RolColibro.ADMINISTRADOR_GENERAL)
                || actorId.equals(targetUserId)
                || (canViewUser(authentication, targetUserId)
                && hasAnyRole(authentication, "ROLE_ADMINISTRADOR_BIBLIOTECA", "ROLE_FUNCIONARIO")));
    }

    public Long userId(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) return null;
        Object claim = jwt.getClaim("uid");
        if (claim instanceof Number number) return number.longValue();
        try {
            return claim == null ? null : Long.valueOf(claim.toString());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    public boolean hasRole(Authentication authentication, RolColibro role) {
        return hasAnyRole(authentication, "ROLE_" + role.name());
    }

    public boolean hasRoleName(Authentication authentication, String roleName) {
        try {
            return hasRole(authentication, RolColibro.valueOf(roleName));
        } catch (IllegalArgumentException | NullPointerException ignored) {
            return false;
        }
    }

    private Set<Long> activeLibraryIds(Long userId) {
        return personalRepository.findByIdUsuario(userId).stream()
                .filter(personal -> "ACTIVO".equalsIgnoreCase(personal.getEstado()))
                .map(PersonalBiblioteca::getIdBiblioteca)
                .collect(Collectors.toSet());
    }

    public boolean canReadOwnAssignment(Authentication authentication) {
        Long actorId = userId(authentication);
        return actorId != null && hasRole(authentication, RolColibro.FUNCIONARIO) && isActive(actorId);
    }

    public boolean canReadOwnAssignments(Authentication authentication) {
        Long actorId = userId(authentication);
        return actorId != null && hasRole(authentication, RolColibro.ADMINISTRADOR_BIBLIOTECA) && isActive(actorId);
    }
    public Long currentActiveLibraryId(Authentication authentication) {
        if (!canReadOwnAssignment(authentication)) {
            throw new org.springframework.security.access.AccessDeniedException("No tienes permiso para consultar la asignación.");
        }
        Long actorId = userId(authentication);
        List<PersonalBiblioteca> assignments = personalRepository.findByIdUsuarioAndEstadoIgnoreCase(actorId, "ACTIVO");
        if (assignments.isEmpty()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND, "El funcionario no tiene una asignación activa a biblioteca.");
        }
        if (assignments.size() != 1) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT, "El funcionario tiene más de una asignación activa.");
        }
        return assignments.get(0).getIdBiblioteca();
    }
    private boolean isActive(Long userId) {
        return userRepository.findById(userId)
                .map(user -> "ACTIVO".equalsIgnoreCase(user.getEstado()))
                .orElse(false);
    }
}
