package com.colibro.service;

import com.colibro.model.User;
import com.colibro.repository.LibroRepository;
import com.colibro.repository.PrestamoRepository;
import com.colibro.repository.ReservaRepository;
import com.colibro.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.Set;

@Service
public class LibraryUserQueryService {

    private final UserRepository userRepository;
    private final PrestamoRepository prestamoRepository;
    private final LibroRepository libroRepository;
    private final ReservaRepository reservaRepository;

    public LibraryUserQueryService(
            UserRepository userRepository,
            PrestamoRepository prestamoRepository,
            LibroRepository libroRepository,
            ReservaRepository reservaRepository) {
        this.userRepository = userRepository;
        this.prestamoRepository = prestamoRepository;
        this.libroRepository = libroRepository;
        this.reservaRepository = reservaRepository;
    }

    /** Returns readers who have an existing loan or reservation associated with this library. */
    @Transactional(readOnly = true)
    public java.util.List<User> listReadersWithActivity(Long libraryId) {
        Set<Long> userIds = new LinkedHashSet<>();
        prestamoRepository.findByIdBiblioteca(libraryId)
                .forEach(loan -> userIds.add(loan.getIdUsuario()));
        libroRepository.findByIdBiblioteca(libraryId).forEach(book ->
                reservaRepository.findByIdLibro(book.getIdLibro())
                        .forEach(reservation -> userIds.add(reservation.getIdUsuario())));
        return userRepository.findAllById(userIds).stream().toList();
    }
}
