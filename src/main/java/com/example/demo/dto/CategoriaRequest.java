package com.example.demo.dto;

import com.example.demo.model.Categoria.Categoria;
import jakarta.validation.constraints.NotBlank;

public record CategoriaRequest(@NotBlank(message = "nome e obrigatorio") String nome) {
    public Categoria toEntity() {
        return new Categoria(nome);
    }
}
