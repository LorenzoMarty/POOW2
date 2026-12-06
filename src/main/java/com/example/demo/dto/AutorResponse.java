package com.example.demo.dto;

import com.example.demo.model.Autor.Autor;

public record AutorResponse(Long id, String nome, String nacionalidade) {
    public static AutorResponse from(Autor autor) {
        return new AutorResponse(autor.getId(), autor.getNome(), autor.getNacionalidade());
    }
}
