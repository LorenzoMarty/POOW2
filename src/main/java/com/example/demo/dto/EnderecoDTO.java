package com.example.demo.dto;

import com.example.demo.model.Aluno.Endereco;
import jakarta.validation.constraints.NotBlank;

public record EnderecoDTO(
        String complemento,
        @NotBlank(message = "bairro e obrigatorio") String bairro,
        @NotBlank(message = "cep e obrigatorio") String cep,
        @NotBlank(message = "numero e obrigatorio") String numero,
        @NotBlank(message = "cidade e obrigatoria") String cidade,
        @NotBlank(message = "uf e obrigatoria") String uf
) {
    public Endereco toEntity() {
        Endereco endereco = new Endereco();
        endereco.setComplemento(complemento);
        endereco.setBairro(bairro);
        endereco.setCep(cep);
        endereco.setNumero(numero);
        endereco.setCidade(cidade);
        endereco.setUf(uf);
        return endereco;
    }

    public static EnderecoDTO from(Endereco endereco) {
        return new EnderecoDTO(endereco.getComplemento(), endereco.getBairro(), endereco.getCep(),
                endereco.getNumero(), endereco.getCidade(), endereco.getUf());
    }
}
