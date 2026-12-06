package com.example.demo.dto;

import com.example.demo.model.Aluno.Aluno;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AlunoUpdateRequest(
        @NotBlank(message = "nome e obrigatorio") String nome,
        @NotBlank(message = "matricula e obrigatoria") String matricula,
        @NotNull(message = "endereco e obrigatorio") @Valid EnderecoDTO endereco
) {
    public Aluno toEntity() {
        Aluno aluno = new Aluno();
        aluno.setNome(nome);
        aluno.setMatricula(matricula);
        aluno.setEndereco(endereco.toEntity());
        return aluno;
    }
}
