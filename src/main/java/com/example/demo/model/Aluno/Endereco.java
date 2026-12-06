package com.example.demo.model.Aluno;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Endereco {

    private String complemento;
    @NotBlank(message = "bairro e obrigatorio")
    private String bairro;
    @NotBlank(message = "cep e obrigatorio")
    private String cep;
    @NotBlank(message = "numero e obrigatorio")
    private String numero;
    @NotBlank(message = "cidade e obrigatoria")
    private String cidade;
    @NotBlank(message = "uf e obrigatoria")
    private String uf;

}
