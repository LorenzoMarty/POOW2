package com.example.demo.infra;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.JWT;
import com.example.demo.infra.security.TokenServiceJWT;
import com.example.demo.model.User.Role;
import com.example.demo.model.User.User;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TokenServiceJWTTest {
    static final String SECRET = "segredo-de-teste-com-mais-de-32-caracteres!!";
    final User admin = new User("admin@x.com", "hash", Role.ADMIN);
    final TokenServiceJWT service = new TokenServiceJWT(SECRET, "biblioteca", 60);

    @Test
    void geraEValidaToken_comSubjectEPermissao() {
        String token = service.gerarToken(admin);
        assertThat(service.getSubject(token)).isEqualTo("admin@x.com");
        assertThat(JWT.decode(token).getClaim("permissao").asString()).isEqualTo("ADMIN");
        assertThat(JWT.decode(token).getIssuedAt()).isNotNull();
        assertThat(JWT.decode(token).getExpiresAt()).isAfter(JWT.decode(token).getIssuedAt());
    }

    @Test
    void tokenNaoContemSenha() {
        assertThat(JWT.decode(service.gerarToken(admin)).getClaims()).doesNotContainKey("senha");
    }

    @Test
    void rejeitaTokenExpirado() {
        String expirado = new TokenServiceJWT(SECRET, "biblioteca", -1).gerarToken(admin);
        assertThatThrownBy(() -> service.getSubject(expirado)).isInstanceOf(JWTVerificationException.class);
    }

    @Test
    void rejeitaTokenAdulterado() {
        String[] p = service.gerarToken(admin).split("\\.");
        String payloadForjado = java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"outro@x.com\",\"iss\":\"biblioteca\"}".getBytes());
        assertThatThrownBy(() -> service.getSubject(p[0] + "." + payloadForjado + "." + p[2]))
                .isInstanceOf(JWTVerificationException.class);
    }

    @Test
    void rejeitaTokenAssinadoComOutroSegredo() {
        String outro = new TokenServiceJWT("outro-segredo-com-mais-de-32-caracteres!!!", "biblioteca", 60).gerarToken(admin);
        assertThatThrownBy(() -> service.getSubject(outro)).isInstanceOf(JWTVerificationException.class);
    }

    @Test
    void rejeitaLixo() {
        assertThatThrownBy(() -> service.getSubject("nao.e.jwt")).isInstanceOf(JWTVerificationException.class);
    }

    @Test
    void segredoCurtoFalhaNaInicializacao() {
        assertThatThrownBy(() -> new TokenServiceJWT("curto", "biblioteca", 60)).isInstanceOf(IllegalStateException.class);
    }
}
