package com.example.demo.model.Aluno;

import com.example.demo.model.User.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "alunos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@RequiredArgsConstructor
public class Aluno {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @UuidGenerator
    private String uuid;
    @NonNull
    @NotBlank(message = "nome e obrigatorio")
    private String nome;
    @NonNull
    @NotBlank(message = "matricula e obrigatoria")
    private String matricula;
    @Embedded
    @NonNull
    @NotNull(message = "endereco e obrigatorio")
    @Valid
    private Endereco endereco;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id")
    @NonNull
    @JsonIgnore
    private User usuario;
}
