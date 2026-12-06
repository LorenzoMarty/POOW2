package com.example.demo.service;

import com.example.demo.exception.RecursoNaoEncontradoException;
import com.example.demo.model.Aluno.Aluno;
import com.example.demo.model.Aluno.AlunoRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class AlunoService {
    private final AlunoRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AlunoService(AlunoRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Aluno salvar(Aluno aluno){
        aluno.getUsuario().setSenha(this.passwordEncoder.encode(aluno.getUsuario().getSenha()));
        return this.repository.save(aluno);
    }

    public List<Aluno> listar() {
        return this.repository.findAll();
    }

    public Aluno getAluno(Long id) {
        return this.repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno nao encontrado: id " + id));
    }

    @Transactional
    public void excluir(Long id) {
        if (!this.repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Aluno nao encontrado: id " + id);
        }
        this.repository.deleteById(id);
    }

    @Transactional
    public Aluno atualizar(Long id, Aluno dadosAtualizados){
        Aluno a = getAluno(id);
        a.setNome(dadosAtualizados.getNome());
        a.setMatricula(dadosAtualizados.getMatricula());
        a.setEndereco(dadosAtualizados.getEndereco());
        return this.repository.save(a);
    }

    @Transactional
    public Aluno atualizarUUID(String uuid, Aluno dadosAtualizados){
        Aluno a = getAlunoUUID(uuid);
        a.setNome(dadosAtualizados.getNome());
        a.setMatricula(dadosAtualizados.getMatricula());
        a.setEndereco(dadosAtualizados.getEndereco());
        return this.repository.save(a);
    }

    public Aluno getAlunoUUID(String uuid){
        UUID.fromString(uuid);
        Aluno a = this.repository.findAlunoByUuid(uuid);
        if (a == null) {
            throw new RecursoNaoEncontradoException("Aluno nao encontrado: uuid " + uuid);
        }
        return a;
    }

    @Transactional
    public void deletarUUID(String uuid){
        UUID.fromString(uuid);
        this.repository.deleteAlunoByUuid(uuid);
    }
}
