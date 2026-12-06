package com.example.demo.controller;

import com.example.demo.dto.AutorRequest;
import com.example.demo.dto.AutorResponse;
import com.example.demo.model.Autor.Autor;
import com.example.demo.service.AutorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Autor", description = "Cadastro e consulta de autores")
@RestController
@RequestMapping("/autor")
public class AutorController {
    private final AutorService service;
    public AutorController(AutorService service) { this.service = service; }

    @Operation(summary = "Listar autores", description = "Retorna todos os autores cadastrados.")
    @GetMapping
    public ResponseEntity<List<AutorResponse>> listar(){
        List<AutorResponse> resposta = this.service.listar().stream().map(AutorResponse::from).toList();
        return ResponseEntity.ok(resposta);
    }

    @Operation(summary = "Buscar autor por id", description = "Retorna um autor a partir do seu identificador.")
    @ApiResponse(responseCode = "404", description = "Autor nao encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<AutorResponse> autor(@Parameter(description = "Id do autor") @PathVariable Long id){
        return ResponseEntity.ok(AutorResponse.from(this.service.getAutor(id)));
    }

    @Operation(summary = "Cadastrar autor", description = "Cria um novo autor.")
    @ApiResponse(responseCode = "201", description = "Autor criado")
    @ApiResponse(responseCode = "400", description = "Dados invalidos")
    @PostMapping
    public ResponseEntity<AutorResponse> salvar(@Parameter(description = "Dados do autor a cadastrar") @Valid @RequestBody AutorRequest requisicao){
        Autor salvo = this.service.salvar(requisicao.toEntity());
        return ResponseEntity.status(HttpStatus.CREATED).body(AutorResponse.from(salvo));
    }

    @Operation(summary = "Atualizar autor", description = "Atualiza os dados de um autor existente.")
    @ApiResponse(responseCode = "400", description = "Dados invalidos")
    @ApiResponse(responseCode = "404", description = "Autor nao encontrado")
    @PutMapping("/{id}")
    public ResponseEntity<AutorResponse> atualizar(@Parameter(description = "Id do autor") @PathVariable Long id,
                                                     @Parameter(description = "Dados atualizados do autor") @Valid @RequestBody AutorRequest requisicao){
        Autor atualizado = this.service.atualizar(id, requisicao.toEntity());
        return ResponseEntity.ok(AutorResponse.from(atualizado));
    }

    @Operation(summary = "Excluir autor", description = "Remove um autor pelo id.")
    @ApiResponse(responseCode = "204", description = "Autor removido")
    @ApiResponse(responseCode = "404", description = "Autor nao encontrado")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@Parameter(description = "Id do autor a excluir") @PathVariable Long id){
        this.service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
