package com.example.demo.infra.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.example.demo.model.User.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class TokenServiceJWT {
    private static final String CLAIM_PERMISSAO = "permissao";

    private final Algorithm algoritmo;
    private final JWTVerifier verificador;
    private final String emissor;
    private final Duration validade;

    public TokenServiceJWT(@Value("${jwt.secret}") String secret,
                           @Value("${jwt.issuer:biblioteca}") String emissor,
                           @Value("${jwt.expiration-minutes:60}") long minutos) {
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("jwt.secret (env JWT_SECRET) deve ter ao menos 32 caracteres");
        }
        this.algoritmo = Algorithm.HMAC256(secret);
        this.emissor = emissor;
        this.validade = Duration.ofMinutes(minutos);
        this.verificador = JWT.require(algoritmo).withIssuer(emissor).build();
    }

    public String gerarToken(User usuario) {
        Instant agora = Instant.now();
        return JWT.create()
                .withIssuer(emissor)
                .withSubject(usuario.getEmail())
                .withClaim(CLAIM_PERMISSAO, usuario.getRole().name())
                .withIssuedAt(agora)
                .withExpiresAt(agora.plus(validade))
                .sign(algoritmo);
    }

    /** Validates signature, issuer and expiry; returns the subject (login). */
    public String getSubject(String token) throws JWTVerificationException {
        return verificador.verify(token).getSubject();
    }
}
