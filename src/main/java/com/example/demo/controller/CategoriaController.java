package com.example.demo.controller;

import com.example.demo.dto.CategoriaRequest;
import com.example.demo.dto.CategoriaResponse;
import com.example.demo.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Categoria", description = "Categorias para classificar livros")
@RestController
@RequestMapping("/categoria")
public class CategoriaController {
    private final CategoriaService service;
    public CategoriaController(CategoriaService service) { this.service = service; }

    @Operation(summary = "Listar categorias")
    @GetMapping
    public ResponseEntity<List<CategoriaResponse>> listar() {
        return ResponseEntity.ok(this.service.listar().stream().map(CategoriaResponse::from).toList());
    }

    @Operation(summary = "Buscar categoria por id")
    @ApiResponse(responseCode = "404", description = "Categoria nao encontrada")
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaResponse> categoria(@Parameter(description = "Id da categoria") @PathVariable Long id) {
        return ResponseEntity.ok(CategoriaResponse.from(this.service.getCategoria(id)));
    }

    @Operation(summary = "Cadastrar categoria")
    @ApiResponse(responseCode = "201", description = "Categoria criada")
    @ApiResponse(responseCode = "400", description = "Dados invalidos")
    @PostMapping
    public ResponseEntity<CategoriaResponse> salvar(@Valid @RequestBody CategoriaRequest requisicao) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CategoriaResponse.from(this.service.salvar(requisicao.toEntity())));
    }

    @Operation(summary = "Atualizar categoria")
    @ApiResponse(responseCode = "404", description = "Categoria nao encontrada")
    @PutMapping("/{id}")
    public ResponseEntity<CategoriaResponse> atualizar(@PathVariable Long id, @Valid @RequestBody CategoriaRequest requisicao) {
        return ResponseEntity.ok(CategoriaResponse.from(this.service.atualizar(id, requisicao.toEntity())));
    }

    @Operation(summary = "Excluir categoria", description = "Remove a categoria e desvincula dos livros; os livros permanecem.")
    @ApiResponse(responseCode = "204", description = "Categoria removida")
    @ApiResponse(responseCode = "404", description = "Categoria nao encontrada")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        this.service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
