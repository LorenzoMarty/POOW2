package com.example.demo.dto;

import com.example.demo.model.Emprestimo.Emprestimo;

import java.time.LocalDate;

public record EmprestimoResponse(
        Long id,
        LivroResponse livro,
        String nomeUsuario,
        LocalDate dataEmprestimo,
        LocalDate dataDevolucao,
        String status,
        Long alunoId
) {
    public static EmprestimoResponse from(Emprestimo emprestimo) {
        return new EmprestimoResponse(
                emprestimo.getId(),
                LivroResponse.from(emprestimo.getLivro()),
                emprestimo.getNomeUsuario(),
                emprestimo.getDataEmprestimo(),
                emprestimo.getDataDevolucao(),
                emprestimo.getStatus(),
                emprestimo.getAluno() != null ? emprestimo.getAluno().getId() : null
        );
    }
}
