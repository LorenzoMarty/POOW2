package com.example.demo.model.Livro;

import com.example.demo.model.Autor.Autor;
import com.example.demo.model.Categoria.Categoria;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "livros")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@RequiredArgsConstructor
public class Livro {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NonNull
    @NotBlank(message = "titulo e obrigatorio")
    private String titulo;
    @NonNull
    @NotBlank(message = "isbn e obrigatorio")
    private String isbn;
    @NonNull
    @NotNull(message = "anoPublicacao e obrigatorio")
    private Integer anoPublicacao;
    @NonNull
    @NotNull(message = "quantidade e obrigatoria")
    @Min(value = 0, message = "quantidade nao pode ser negativa")
    private Integer quantidade;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    @NonNull
    @NotNull(message = "autor e obrigatorio")
    private Autor autor;
    // owning side of the many-to-many; Set avoids duplicates and bag-fetch issues
    @ManyToMany
    @JoinTable(name = "livros_categorias",
            joinColumns = @JoinColumn(name = "livro_id"),
            inverseJoinColumns = @JoinColumn(name = "categoria_id"))
    private Set<Categoria> categorias = new HashSet<>();
}
