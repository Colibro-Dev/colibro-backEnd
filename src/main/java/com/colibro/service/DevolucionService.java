package com.colibro.service;

import com.colibro.model.Devolucion;
import com.colibro.model.PersonalBiblioteca;
import com.colibro.model.Prestamo;
import com.colibro.model.RolColibro;
import com.colibro.model.User;
import com.colibro.repository.BibliotecaRepository;
import com.colibro.repository.DevolucionRepository;
import com.colibro.repository.PersonalBibliotecaRepository;
import com.colibro.repository.PrestamoRepository;
import com.colibro.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class DevolucionService {

    private final DevolucionRepository devolucionRepository;
    private final PrestamoRepository prestamoRepository;
    private final BibliotecaRepository bibliotecaRepository;
    private final PersonalBibliotecaRepository personalRepository;
    private final UserRepository userRepository;

    public DevolucionService(DevolucionRepository devolucionRepository, PrestamoRepository prestamoRepository,
                             BibliotecaRepository bibliotecaRepository, PersonalBibliotecaRepository personalRepository,
                             UserRepository userRepository) {
        this.devolucionRepository = devolucionRepository;
        this.prestamoRepository = prestamoRepository;
        this.bibliotecaRepository = bibliotecaRepository;
        this.personalRepository = personalRepository;
        this.userRepository = userRepository;
    }

    public List<Devolucion> listarTodas() { return devolucionRepository.findAll(); }

    public Devolucion buscarPorId(Long id) {
        return devolucionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Devolución no encontrada."));
    }

    public List<Devolucion> listarPorPrestamo(Long idPrestamo) { return devolucionRepository.findByIdPrestamo(idPrestamo); }
    public List<Devolucion> listarPorBiblioteca(Long idBiblioteca) { return devolucionRepository.findByIdBiblioteca(idBiblioteca); }
    public List<Devolucion> listarPorPersonal(Long idPersonal) { return devolucionRepository.findByIdPersonal(idPersonal); }

    public Devolucion crear(Devolucion devolucion) {
        if (devolucion == null) throw badRequest("El cuerpo de la devolución es obligatorio.");
        validarFecha(devolucion.getFechaDevolucion());
        validarReferencias(devolucion, true);
        return devolucionRepository.save(devolucion);
    }

    public Devolucion actualizar(Long id, Devolucion datos) {
        if (datos == null) throw badRequest("El cuerpo de actualización es obligatorio.");
        Devolucion devolucion = buscarPorId(id);
        validarFecha(datos.getFechaDevolucion());
        // Los identificadores no se editan por este PUT; comprueba que las relaciones existentes sigan coherentes.
        validarReferencias(devolucion, false);
        devolucion.setFechaDevolucion(datos.getFechaDevolucion());
        devolucion.setTipoDevolucion(datos.getTipoDevolucion());
        devolucion.setObservaciones(datos.getObservaciones());
        return devolucionRepository.save(devolucion);
    }

    public void eliminar(Long id) {
        Devolucion devolucion = buscarPorId(id);
        devolucionRepository.delete(devolucion);
    }

    private void validarReferencias(Devolucion devolucion, boolean requerirPersonalActivo) {
        if (devolucion.getIdPrestamo() == null || devolucion.getIdBiblioteca() == null || devolucion.getIdPersonal() == null) {
            throw badRequest("Préstamo, biblioteca y personal son obligatorios.");
        }
        Prestamo prestamo = prestamoRepository.findById(devolucion.getIdPrestamo())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Préstamo no encontrado."));
        if (!devolucion.getIdBiblioteca().equals(prestamo.getIdBiblioteca())) {
            throw badRequest("La devolución y el préstamo deben pertenecer a la misma biblioteca.");
        }
        if (!bibliotecaRepository.existsById(devolucion.getIdBiblioteca())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Biblioteca no encontrada.");
        }
        PersonalBiblioteca personal = personalRepository.findById(devolucion.getIdPersonal())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Asignación de personal no encontrada."));
        if (!devolucion.getIdBiblioteca().equals(personal.getIdBiblioteca())) {
            throw badRequest("El personal no pertenece a la biblioteca de la devolución.");
        }
        if (requerirPersonalActivo) {
            if (!"ACTIVO".equalsIgnoreCase(personal.getEstado())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "La asignación de personal está inactiva.");
            }
            User empleado = userRepository.findById(personal.getIdUsuario())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario del personal no encontrado."));
            String cargoEsperado = cargoParaRol(empleado.getIdRol());
            if (!"ACTIVO".equalsIgnoreCase(empleado.getEstado()) || cargoEsperado.isEmpty()
                    || !cargoEsperado.equals(personal.getCargo())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "El personal debe tener usuario activo y cargo coincidente con su rol.");
            }
        }
    }

    private void validarFecha(LocalDate fecha) {
        if (fecha == null) throw badRequest("La fecha de devolución es obligatoria.");
        if (fecha.isAfter(LocalDate.now())) throw badRequest("La fecha de devolución no puede ser futura.");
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
