package com.example.demo.dto;

import com.example.demo.model.Autor.Autor;
import com.example.demo.model.Categoria.Categoria;
import com.example.demo.model.Livro.Livro;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record LivroRequest(
        @NotBlank(message = "titulo e obrigatorio") String titulo,
        @NotBlank(message = "isbn e obrigatorio") String isbn,
        @NotNull(message = "anoPublicacao e obrigatorio") Integer anoPublicacao,
        @NotNull(message = "quantidade e obrigatoria") @Min(value = 0, message = "quantidade nao pode ser negativa") Integer quantidade,
        @NotNull(message = "autorId e obrigatorio") Long autorId,
        Set<Long> categoriaIds
) {
    public Livro toEntity() {
        Autor autor = new Autor();
        autor.setId(autorId);

        Livro livro = new Livro();
        livro.setTitulo(titulo);
        livro.setIsbn(isbn);
        livro.setAnoPublicacao(anoPublicacao);
        livro.setQuantidade(quantidade);
        livro.setAutor(autor);
        // stub entities carrying only ids; the service resolves them
        if (categoriaIds != null) {
            categoriaIds.forEach(id -> { Categoria c = new Categoria(); c.setId(id); livro.getCategorias().add(c); });
        }
        return livro;
    }
}
