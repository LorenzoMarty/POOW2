package com.example.demo.dto;

import com.example.demo.model.Autor.Autor;
import jakarta.validation.constraints.NotBlank;

public record AutorRequest(
        @NotBlank(message = "nome e obrigatorio") String nome,
        @NotBlank(message = "nacionalidade e obrigatoria") String nacionalidade
) {
    public Autor toEntity() {
        Autor autor = new Autor();
        autor.setNome(nome);
        autor.setNacionalidade(nacionalidade);
        return autor;
    }
}
