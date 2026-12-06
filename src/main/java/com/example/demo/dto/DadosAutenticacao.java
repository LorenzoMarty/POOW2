package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;

public record DadosAutenticacao(
        @NotBlank(message = "login e obrigatorio") String login,
        @NotBlank(message = "senha e obrigatoria") String senha
) {}
