package com.example.demo.model.Emprestimo;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {
    @EntityGraph(attributePaths = {"livro", "livro.autor", "livro.categorias"})
    List<Emprestimo> findByAlunoId(Long alunoId);

    Optional<Emprestimo> findByIdAndAlunoId(Long id, Long alunoId);

    @Override
    @EntityGraph(attributePaths = {"livro", "livro.autor", "livro.categorias"})
    List<Emprestimo> findAll();
}
