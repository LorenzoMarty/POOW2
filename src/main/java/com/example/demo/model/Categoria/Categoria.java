package com.example.demo.model.Categoria;

import com.example.demo.model.Livro.Livro;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "categorias")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@RequiredArgsConstructor
public class Categoria {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NonNull
    @NotBlank(message = "nome e obrigatorio")
    private String nome;
    // inverse side: Livro owns the join table
    @ManyToMany(mappedBy = "categorias")
    private Set<Livro> livros = new HashSet<>();
}
