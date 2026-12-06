package com.example.demo.dto;

import com.example.demo.model.Aluno.Aluno;
import com.example.demo.model.User.Role;
import com.example.demo.model.User.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AlunoRequest(
        @NotBlank(message = "nome e obrigatorio") String nome,
        @NotBlank(message = "matricula e obrigatoria") String matricula,
        @NotNull(message = "endereco e obrigatorio") @Valid EnderecoDTO endereco,
        @NotBlank(message = "email e obrigatorio") @Email(message = "email invalido") String email,
        @NotBlank(message = "senha e obrigatoria") String senha
) {
    public Aluno toEntity() {
        User usuario = new User();
        usuario.setEmail(email);
        usuario.setSenha(senha);
        usuario.setRole(Role.ALUNO);

        Aluno aluno = new Aluno();
        aluno.setNome(nome);
        aluno.setMatricula(matricula);
        aluno.setEndereco(endereco.toEntity());
        aluno.setUsuario(usuario);
        return aluno;
    }
}
