package com.example.demo.model.Emprestimo;

import com.example.demo.model.Aluno.Aluno;
import com.example.demo.model.Livro.Livro;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "emprestimos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@RequiredArgsConstructor
public class Emprestimo {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livro_id", nullable = false)
    @NonNull
    @NotNull(message = "livro e obrigatorio")
    private Livro livro;
    @NonNull
    @NotBlank(message = "nomeUsuario e obrigatorio")
    private String nomeUsuario;
    @NonNull
    @NotNull(message = "dataEmprestimo e obrigatoria")
    private LocalDate dataEmprestimo;
    private LocalDate dataDevolucao;
    @NonNull
    @NotBlank(message = "status e obrigatorio")
    private String status;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aluno_id")
    private Aluno aluno;
}
