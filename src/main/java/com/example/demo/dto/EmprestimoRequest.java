package com.example.demo.dto;

import com.example.demo.model.Aluno.Aluno;
import com.example.demo.model.Emprestimo.Emprestimo;
import com.example.demo.model.Livro.Livro;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record EmprestimoRequest(
        @NotNull(message = "livroId e obrigatorio") Long livroId,
        @NotBlank(message = "nomeUsuario e obrigatorio") String nomeUsuario,
        @NotNull(message = "dataEmprestimo e obrigatoria") LocalDate dataEmprestimo,
        LocalDate dataDevolucao,
        @NotBlank(message = "status e obrigatorio") String status,
        Long alunoId
) {
    public Emprestimo toEntity() {
        Livro livro = new Livro();
        livro.setId(livroId);

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setLivro(livro);
        emprestimo.setNomeUsuario(nomeUsuario);
        emprestimo.setDataEmprestimo(dataEmprestimo);
        emprestimo.setDataDevolucao(dataDevolucao);
        emprestimo.setStatus(status);
        if (alunoId != null) {
            Aluno aluno = new Aluno();
            aluno.setId(alunoId);
            emprestimo.setAluno(aluno);
        }
        return emprestimo;
    }
}
