package com.example.demo.model.Aluno;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {
    public Aluno findAlunoByUuid(String uuid);
    public void deleteAlunoByUuid(String uuid);
    Optional<Aluno> findByUsuarioEmail(String email);
}
