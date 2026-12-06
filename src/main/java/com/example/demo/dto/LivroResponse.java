package com.example.demo.dto;

import com.example.demo.model.Livro.Livro;

import java.util.Comparator;
import java.util.List;

public record LivroResponse(Long id, String titulo, String isbn, Integer anoPublicacao, Integer quantidade, AutorResponse autor,
                            List<CategoriaResponse> categorias) {
    public static LivroResponse from(Livro livro) {
        return new LivroResponse(livro.getId(), livro.getTitulo(), livro.getIsbn(), livro.getAnoPublicacao(),
                livro.getQuantidade(), AutorResponse.from(livro.getAutor()),
                livro.getCategorias().stream().map(CategoriaResponse::from)
                        .sorted(Comparator.comparing(CategoriaResponse::nome)).toList());
    }
}
