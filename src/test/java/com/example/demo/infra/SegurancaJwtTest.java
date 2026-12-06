package com.example.demo.infra;

import com.example.demo.infra.security.TokenServiceJWT;
import com.example.demo.model.User.Role;
import com.example.demo.model.User.User;
import com.example.demo.model.User.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest(properties = "jwt.secret=segredo-de-teste-com-mais-de-32-caracteres!!")
@AutoConfigureMockMvc
class SegurancaJwtTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    @Autowired TokenServiceJWT tokens;

    @BeforeEach
    void seed() {
        if (users.findByEmail("adm@t.com").isEmpty()) users.save(new User("adm@t.com", encoder.encode("senha123"), Role.ADMIN));
        if (users.findByEmail("aluno@t.com").isEmpty()) users.save(new User("aluno@t.com", encoder.encode("senha123"), Role.ALUNO));
    }

    private String login(String login, String senha) throws Exception {
        String body = mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"" + login + "\",\"senha\":\"" + senha + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return body.replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");
    }

    @Test
    void loginValido_devolveJwtQueAbreEndpointProtegido() throws Exception {
        String token = login("adm@t.com", "senha123");
        assertThat(tokens.getSubject(token)).isEqualTo("adm@t.com");
        mvc.perform(get("/livro").header("Authorization", "Bearer " + token)).andExpect(status().isOk());
    }

    @Test
    void loginInvalido_401SemDetalhes() throws Exception {
        mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"adm@t.com\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"naoexiste@t.com\",\"senha\":\"x\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").doesNotExist());
    }

    @Test
    void semToken_401() throws Exception {
        mvc.perform(get("/livro")).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenInvalido_401() throws Exception {
        mvc.perform(get("/livro").header("Authorization", "Bearer lixo.lixo.lixo")).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenExpirado_401() throws Exception {
        String expirado = new TokenServiceJWT("segredo-de-teste-com-mais-de-32-caracteres!!", "biblioteca", -1)
                .gerarToken(users.findByEmail("adm@t.com").orElseThrow());
        mvc.perform(get("/livro").header("Authorization", "Bearer " + expirado)).andExpect(status().isUnauthorized());
    }

    @Test
    void alunoLe_masNaoCriaNemListaUsuarios() throws Exception {
        String token = login("aluno@t.com", "senha123");
        mvc.perform(get("/livro").header("Authorization", "Bearer " + token)).andExpect(status().isOk());
        mvc.perform(post("/livro").header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/usuario").header("Authorization", "Bearer " + token)).andExpect(status().isForbidden());
    }

    @Test
    void cadastro_exigeAdmin_hasheiaSenha_naoExpoeSenha_eRejeitaLoginDuplicado() throws Exception {
        String corpo = "{\"login\":\"novo@t.com\",\"senha\":\"abc12345\",\"permissao\":\"ALUNO\"}";
        mvc.perform(post("/usuario").contentType(MediaType.APPLICATION_JSON).content(corpo)).andExpect(status().isUnauthorized());

        String admin = login("adm@t.com", "senha123");
        mvc.perform(post("/usuario").header("Authorization", "Bearer " + admin).contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.login").value("novo@t.com"))
                .andExpect(jsonPath("$.permissao").value("ALUNO"))
                .andExpect(jsonPath("$.senha").doesNotExist());

        String hash = users.findByEmail("novo@t.com").orElseThrow().getSenha();
        assertThat(hash).startsWith("$2").isNotEqualTo("abc12345");
        assertThat(encoder.matches("abc12345", hash)).isTrue();

        mvc.perform(post("/usuario").header("Authorization", "Bearer " + admin).contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isConflict());
        mvc.perform(get("/usuario").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].senha").doesNotExist());
        mvc.perform(post("/usuario").header("Authorization", "Bearer " + admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"\",\"senha\":\"1\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getUsuarioPorId_e404() throws Exception {
        String admin = login("adm@t.com", "senha123");
        Long id = users.findByEmail("adm@t.com").orElseThrow().getId();
        mvc.perform(get("/usuario/" + id).header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.login").value("adm@t.com"));
        mvc.perform(get("/usuario/999999").header("Authorization", "Bearer " + admin)).andExpect(status().isNotFound());
    }

    @Test
    void loginWeb_paginaContinuaPublica() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/admin/livros")).andExpect(status().is3xxRedirection());
    }
}
