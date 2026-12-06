package com.example.demo.dto;

import com.example.demo.model.Categoria.Categoria;

public record CategoriaResponse(Long id, String nome) {
    public static CategoriaResponse from(Categoria categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNome());
    }
}
