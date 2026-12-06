package com.example.demo.service;

import com.example.demo.dto.DadosUsuario;
import com.example.demo.exception.ConflitoException;
import com.example.demo.exception.RecursoNaoEncontradoException;
import com.example.demo.model.User.User;
import com.example.demo.model.User.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User cadastrar(DadosUsuario dados) {
        if (this.repository.findByEmail(dados.login()).isPresent()) {
            throw new ConflitoException("Login ja cadastrado");
        }
        return this.repository.save(new User(dados.login(), this.passwordEncoder.encode(dados.senha()), dados.permissao()));
    }

    @Transactional(readOnly = true)
    public User buscar(Long id) {
        return this.repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado: id " + id));
    }

    @Transactional(readOnly = true)
    public List<User> listar() { return this.repository.findAll(); }
}
