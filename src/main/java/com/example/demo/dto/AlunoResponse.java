package com.example.demo.dto;

import com.example.demo.model.Aluno.Aluno;

public record AlunoResponse(Long id, String uuid, String nome, String matricula, EnderecoDTO endereco) {
    public static AlunoResponse from(Aluno aluno) {
        return new AlunoResponse(aluno.getId(), aluno.getUuid(), aluno.getNome(), aluno.getMatricula(),
                EnderecoDTO.from(aluno.getEndereco()));
    }
}
