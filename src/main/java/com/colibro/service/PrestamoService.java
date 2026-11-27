package com.colibro.service;

import com.colibro.model.Biblioteca;
import com.colibro.model.Libro;
import com.colibro.model.PersonalBiblioteca;
import com.colibro.model.Prestamo;
import com.colibro.model.RolColibro;
import com.colibro.model.User;
import com.colibro.repository.BibliotecaRepository;
import com.colibro.repository.LibroRepository;
import com.colibro.repository.PersonalBibliotecaRepository;
import com.colibro.repository.PrestamoRepository;
import com.colibro.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final UserRepository userRepository;
    private final LibroRepository libroRepository;
    private final BibliotecaRepository bibliotecaRepository;
    private final PersonalBibliotecaRepository personalRepository;

    public PrestamoService(PrestamoRepository prestamoRepository, UserRepository userRepository,
                           LibroRepository libroRepository, BibliotecaRepository bibliotecaRepository,
                           PersonalBibliotecaRepository personalRepository) {
        this.prestamoRepository = prestamoRepository;
        this.userRepository = userRepository;
        this.libroRepository = libroRepository;
        this.bibliotecaRepository = bibliotecaRepository;
        this.personalRepository = personalRepository;
    }

    public List<Prestamo> listarTodos() { return prestamoRepository.findAll(); }

    public Prestamo buscarPorId(Long id) {
        return prestamoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Préstamo no encontrado."));
    }

    public List<Prestamo> listarPorUsuario(Long idUsuario) { return prestamoRepository.findByIdUsuario(idUsuario); }
    public List<Prestamo> listarPorBiblioteca(Long idBiblioteca) { return prestamoRepository.findByIdBiblioteca(idBiblioteca); }

    public Prestamo crear(Prestamo prestamo) {
        if (prestamo == null) throw badRequest("El cuerpo del préstamo es obligatorio.");
        validarIds(prestamo);
        validarFechas(prestamo.getFechaPrestamo(), prestamo.getFechaLimite());

        if (userRepository.findById(prestamo.getIdUsuario()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado.");
        }
        Libro libro = libroRepository.findById(prestamo.getIdLibro())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado."));
        Biblioteca biblioteca = bibliotecaRepository.findById(prestamo.getIdBiblioteca())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Biblioteca no encontrada."));
        if (!"ACTIVO".equalsIgnoreCase(biblioteca.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La biblioteca está inactiva.");
        }
        if (!prestamo.getIdBiblioteca().equals(libro.getIdBiblioteca())) {
            throw badRequest("El libro no pertenece a la biblioteca indicada.");
        }
        validarPersonal(prestamo.getIdPersonal(), prestamo.getIdBiblioteca());

        prestamo.setEstado("ACTIVO");
        return prestamoRepository.save(prestamo);
    }

    public Prestamo actualizar(Long id, Prestamo datos) {
        if (datos == null) throw badRequest("El cuerpo de actualización es obligatorio.");
        Prestamo prestamo = buscarPorId(id);
        validarFechas(prestamo.getFechaPrestamo(), datos.getFechaLimite());
        if (datos.getEstado() == null || datos.getEstado().isBlank()) {
            throw badRequest("El estado del préstamo es obligatorio al actualizar.");
        }
        prestamo.setFechaLimite(datos.getFechaLimite());
        prestamo.setFechaDevolucion(datos.getFechaDevolucion());
        prestamo.setPrecioPrestamo(datos.getPrecioPrestamo());
        prestamo.setEstado(datos.getEstado());
        return prestamoRepository.save(prestamo);
    }

    public void eliminar(Long id) {
        Prestamo prestamo = buscarPorId(id);
        prestamoRepository.delete(prestamo);
    }

    private void validarIds(Prestamo prestamo) {
        if (prestamo.getIdUsuario() == null || prestamo.getIdLibro() == null
                || prestamo.getIdBiblioteca() == null || prestamo.getIdPersonal() == null) {
            throw badRequest("Usuario, libro, biblioteca y personal son obligatorios.");
        }
    }

    private void validarFechas(LocalDate inicio, LocalDate limite) {
        if (inicio == null || limite == null) throw badRequest("Las fechas del préstamo son obligatorias.");
        if (limite.isBefore(inicio)) throw badRequest("La fecha límite no puede ser anterior a la fecha del préstamo.");
    }

    private void validarPersonal(Long idPersonal, Long idBiblioteca) {
        PersonalBiblioteca personal = personalRepository.findById(idPersonal)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Asignación de personal no encontrada."));
        if (!"ACTIVO".equalsIgnoreCase(personal.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La asignación de personal está inactiva.");
        }
        if (!idBiblioteca.equals(personal.getIdBiblioteca())) {
            throw badRequest("La asignación de personal no pertenece a la biblioteca del préstamo.");
        }
        User empleado = userRepository.findById(personal.getIdUsuario())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario del personal no encontrado."));
        String cargo = cargoParaRol(empleado.getIdRol());
        if (!"ACTIVO".equalsIgnoreCase(empleado.getEstado()) || cargo.isEmpty() || !cargo.equals(personal.getCargo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El personal debe tener usuario activo y cargo coincidente con su rol.");
        }
    }

    private String cargoParaRol(Long idRol) {
        if (RolColibro.FUNCIONARIO.getId().equals(idRol)) return RolColibro.FUNCIONARIO.name();
        if (RolColibro.ADMINISTRADOR_BIBLIOTECA.getId().equals(idRol)) return RolColibro.ADMINISTRADOR_BIBLIOTECA.name();
        return "";
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
