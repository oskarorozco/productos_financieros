package com.novatec.apigateway.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.Optional;

@Service
public class JwtSessionService {
    public record UsuarioSesion(String username, String role) {}
    private record UsuarioRegistrado(String passwordHash, String role) {}

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final byte[] secretBytes;
    private final Map<String, UsuarioRegistrado> usuarios;

    public JwtSessionService(@Value("${app.security.jwt-secret}") String secret) {
        this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.usuarios = Map.of(
                "admin", new UsuarioRegistrado(passwordEncoder.encode("Admin*123"), "ADMIN"),
                "asesor", new UsuarioRegistrado(passwordEncoder.encode("Asesor*123"), "ASESOR")
        );
    }

    public Optional<UsuarioSesion> autenticar(String username, String rawPassword) {
        if (username == null || rawPassword == null) {
            return Optional.empty();
        }
        String normalizado = username.trim().toLowerCase();
        UsuarioRegistrado encontrado = usuarios.get(normalizado);
        if (encontrado == null || !passwordEncoder.matches(rawPassword, encontrado.passwordHash())) {
            return Optional.empty();
        }
        return Optional.of(new UsuarioSesion(normalizado, encontrado.role()));
    }

    public String emitirToken(UsuarioSesion sesion) throws Exception {
        Instant ahora = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(sesion.username())
                .claim("role", sesion.role())
                .issueTime(Date.from(ahora))
                .expirationTime(Date.from(ahora.plusSeconds(3600)))
                .build();

        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        jwt.sign(new MACSigner(secretBytes));
        return jwt.serialize();
    }

    public Optional<UsuarioSesion> validarToken(String token) {
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            boolean firmaValida = jwt.verify(new MACVerifier(secretBytes));
            Date expiracion = jwt.getJWTClaimsSet().getExpirationTime();
            if (!firmaValida || expiracion == null || expiracion.before(new Date())) {
                return Optional.empty();
            }
            return Optional.of(new UsuarioSesion(
                    jwt.getJWTClaimsSet().getSubject(),
                    jwt.getJWTClaimsSet().getStringClaim("role")
            ));
        } catch (Exception ex) {
            return Optional.empty();
        }
    }
}
