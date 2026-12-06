package com.example.demo.controller;

import com.example.demo.dto.LivroRequest;
import com.example.demo.dto.LivroResponse;
import com.example.demo.model.Livro.Livro;
import com.example.demo.service.LivroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Livro", description = "Cadastro e consulta de livros do acervo")
@RestController
@RequestMapping("/livro")
public class LivroController {
    private final LivroService service;
    public LivroController(LivroService service) { this.service = service; }

    @Operation(summary = "Listar livros", description = "Retorna todos os livros cadastrados no acervo.")
    @GetMapping
    public ResponseEntity<List<LivroResponse>> listar(){
        List<LivroResponse> resposta = this.service.listar().stream().map(LivroResponse::from).toList();
        return ResponseEntity.ok(resposta);
    }

    @Operation(summary = "Buscar livro por id", description = "Retorna um livro a partir do seu identificador.")
    @ApiResponse(responseCode = "404", description = "Livro nao encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<LivroResponse> livro(@Parameter(description = "Id do livro") @PathVariable Long id){
        return ResponseEntity.ok(LivroResponse.from(this.service.getLivro(id)));
    }

    @Operation(summary = "Cadastrar livro", description = "Cria um novo livro no acervo.")
    @ApiResponse(responseCode = "201", description = "Livro criado")
    @ApiResponse(responseCode = "400", description = "Dados invalidos")
    @ApiResponse(responseCode = "404", description = "Autor informado nao encontrado")
    @PostMapping
    public ResponseEntity<LivroResponse> salvar(@Parameter(description = "Dados do livro a cadastrar") @Valid @RequestBody LivroRequest requisicao){
        Livro salvo = this.service.salvar(requisicao.toEntity());
        return ResponseEntity.status(HttpStatus.CREATED).body(LivroResponse.from(salvo));
    }

    @Operation(summary = "Atualizar livro", description = "Atualiza os dados de um livro existente.")
    @ApiResponse(responseCode = "400", description = "Dados invalidos")
    @ApiResponse(responseCode = "404", description = "Livro ou autor informado nao encontrado")
    @PutMapping("/{id}")
    public ResponseEntity<LivroResponse> atualizar(@Parameter(description = "Id do livro") @PathVariable Long id,
                                                     @Parameter(description = "Dados atualizados do livro") @Valid @RequestBody LivroRequest requisicao){
        Livro atualizado = this.service.atualizar(id, requisicao.toEntity());
        return ResponseEntity.ok(LivroResponse.from(atualizado));
    }

    @Operation(summary = "Excluir livro", description = "Remove um livro do acervo pelo id.")
    @ApiResponse(responseCode = "204", description = "Livro removido")
    @ApiResponse(responseCode = "404", description = "Livro nao encontrado")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@Parameter(description = "Id do livro a excluir") @PathVariable Long id){
        this.service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
