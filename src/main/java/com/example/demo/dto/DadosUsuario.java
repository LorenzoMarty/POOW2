package com.example.demo.dto;

import com.example.demo.model.User.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DadosUsuario(
        @NotBlank(message = "login e obrigatorio") @Size(max = 255, message = "login muito longo") String login,
        @NotBlank(message = "senha e obrigatoria") @Size(min = 6, max = 72, message = "senha deve ter entre 6 e 72 caracteres") String senha,
        @NotNull(message = "permissao e obrigatoria") Role permissao
) {}
