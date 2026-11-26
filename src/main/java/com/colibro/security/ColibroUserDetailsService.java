package com.colibro.security;

import com.colibro.model.RolColibro;
import com.colibro.model.User;
import com.colibro.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
public class ColibroUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public ColibroUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByCorreoIgnoreCase(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas."));
        RolColibro role = Arrays.stream(RolColibro.values())
                .filter(candidate -> candidate.getId().equals(user.getIdRol()))
                .findFirst()
                .orElseThrow(() -> new UsernameNotFoundException("El usuario no tiene un rol válido."));

        return org.springframework.security.core.userdetails.User.withUsername(user.getCorreo())
                .password(user.getContrasena())
                .authorities("ROLE_" + role.name())
                .disabled(!"ACTIVO".equalsIgnoreCase(user.getEstado()))
                .build();
    }
}
