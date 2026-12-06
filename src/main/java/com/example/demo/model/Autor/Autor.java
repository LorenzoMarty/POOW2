package com.example.demo.model.Autor;

import com.example.demo.model.Livro.Livro;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "autores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@RequiredArgsConstructor
public class Autor {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NonNull
    @NotBlank(message = "nome e obrigatorio")
    private String nome;
    @NonNull
    @NotBlank(message = "nacionalidade e obrigatoria")
    private String nacionalidade;
    @OneToMany(mappedBy = "autor")
    @JsonIgnore
    private List<Livro> livros = new ArrayList<>();
}
