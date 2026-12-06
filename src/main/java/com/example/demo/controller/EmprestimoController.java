package com.example.demo.controller;

import com.example.demo.dto.EmprestimoRequest;
import com.example.demo.dto.EmprestimoResponse;
import com.example.demo.model.Emprestimo.Emprestimo;
import com.example.demo.service.EmprestimoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Emprestimo", description = "Controle de emprestimos de livros")
@RestController
@RequestMapping("/emprestimo")
public class EmprestimoController {
    private final EmprestimoService service;
    public EmprestimoController(EmprestimoService service) { this.service = service; }

    @Operation(summary = "Listar emprestimos", description = "Retorna todos os emprestimos registrados.")
    @GetMapping
    public ResponseEntity<List<EmprestimoResponse>> listar(){
        List<EmprestimoResponse> resposta = this.service.listar().stream().map(EmprestimoResponse::from).toList();
        return ResponseEntity.ok(resposta);
    }

    @Operation(summary = "Buscar emprestimo por id", description = "Retorna um emprestimo a partir do seu identificador.")
    @ApiResponse(responseCode = "404", description = "Emprestimo nao encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<EmprestimoResponse> emprestimo(@Parameter(description = "Id do emprestimo") @PathVariable Long id){
        return ResponseEntity.ok(EmprestimoResponse.from(this.service.getEmprestimo(id)));
    }

    @Operation(summary = "Registrar emprestimo", description = "Cria um novo registro de emprestimo.")
    @ApiResponse(responseCode = "201", description = "Emprestimo registrado")
    @ApiResponse(responseCode = "400", description = "Dados invalidos")
    @ApiResponse(responseCode = "404", description = "Livro informado nao encontrado")
    @PostMapping
    public ResponseEntity<EmprestimoResponse> salvar(@Parameter(description = "Dados do emprestimo a registrar") @Valid @RequestBody EmprestimoRequest requisicao){
        Emprestimo salvo = this.service.salvar(requisicao.toEntity());
        return ResponseEntity.status(HttpStatus.CREATED).body(EmprestimoResponse.from(salvo));
    }

    @Operation(summary = "Atualizar emprestimo", description = "Atualiza os dados de um emprestimo existente (ex.: devolucao).")
    @ApiResponse(responseCode = "400", description = "Dados invalidos")
    @ApiResponse(responseCode = "404", description = "Emprestimo ou livro informado nao encontrado")
    @PutMapping("/{id}")
    public ResponseEntity<EmprestimoResponse> atualizar(@Parameter(description = "Id do emprestimo") @PathVariable Long id,
                                                          @Parameter(description = "Dados atualizados do emprestimo") @Valid @RequestBody EmprestimoRequest requisicao){
        Emprestimo atualizado = this.service.atualizar(id, requisicao.toEntity());
        return ResponseEntity.ok(EmprestimoResponse.from(atualizado));
    }

    @Operation(summary = "Excluir emprestimo", description = "Remove um emprestimo pelo id.")
    @ApiResponse(responseCode = "204", description = "Emprestimo removido")
    @ApiResponse(responseCode = "404", description = "Emprestimo nao encontrado")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@Parameter(description = "Id do emprestimo a excluir") @PathVariable Long id){
        this.service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
