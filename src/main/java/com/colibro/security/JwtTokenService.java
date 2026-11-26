package com.colibro.security;

import com.colibro.model.RolColibro;
import com.colibro.model.User;
import com.colibro.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class JwtTokenService {

    public static final long ACCESS_TOKEN_SECONDS = 900;

    private final JwtEncoder jwtEncoder;
    private final UserRepository userRepository;
    private final String issuer;
    private final String audience;

    public JwtTokenService(
            JwtEncoder jwtEncoder,
            UserRepository userRepository,
            @Value("${colibro.jwt.issuer:colibro-api}") String issuer,
            @Value("${colibro.jwt.audience:colibro-client}") String audience) {
        this.jwtEncoder = jwtEncoder;
        this.userRepository = userRepository;
        this.issuer = issuer;
        this.audience = audience;
    }

    public String issue(Authentication authentication) {
        User user = userRepository.findByCorreoIgnoreCase(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Usuario autenticado no encontrado."));
        RolColibro role = java.util.Arrays.stream(RolColibro.values())
                .filter(candidate -> candidate.getId().equals(user.getIdRol()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("El usuario no tiene un rol válido."));

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(user.getCorreo())
                .audience(List.of(audience))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(ACCESS_TOKEN_SECONDS))
                .claim("uid", user.getIdUsuario())
                .claim("roles", List.of("ROLE_" + role.name()))
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }
}
