package com.example.demo.controller;

import com.example.demo.dto.AlunoRequest;
import com.example.demo.dto.AlunoResponse;
import com.example.demo.dto.AlunoUpdateRequest;
import com.example.demo.model.Aluno.Aluno;
import com.example.demo.service.AlunoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Aluno", description = "Cadastro e consulta de alunos")
@RestController
@RequestMapping("/aluno")
public class AlunoController {
    private final AlunoService service;
    public AlunoController(AlunoService service) { this.service = service; }

    @Operation(summary = "Listar alunos", description = "Retorna todos os alunos cadastrados.")
    @GetMapping
    public ResponseEntity<List<AlunoResponse>> listar(){
        List<AlunoResponse> resposta = this.service.listar().stream().map(AlunoResponse::from).toList();
        return ResponseEntity.ok(resposta);
    }

    @Operation(summary = "Buscar aluno por id", description = "Retorna um aluno a partir do seu identificador numerico.")
    @ApiResponse(responseCode = "404", description = "Aluno nao encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<AlunoResponse> aluno(@Parameter(description = "Id do aluno") @PathVariable Long id){
        return ResponseEntity.ok(AlunoResponse.from(this.service.getAluno(id)));
    }

    @Operation(summary = "Buscar aluno por uuid", description = "Retorna um aluno a partir do seu identificador uuid.")
    @ApiResponse(responseCode = "404", description = "Aluno nao encontrado")
    @GetMapping("/uuid/{uuid}")
    public ResponseEntity<AlunoResponse> aluno(@Parameter(description = "Uuid do aluno") @PathVariable String uuid){
        return ResponseEntity.ok(AlunoResponse.from(this.service.getAlunoUUID(uuid)));
    }

    @Operation(summary = "Atualizar aluno por uuid", description = "Atualiza os dados de um aluno identificado por uuid.")
    @ApiResponse(responseCode = "400", description = "Dados invalidos")
    @ApiResponse(responseCode = "404", description = "Aluno nao encontrado")
    @PutMapping("/uuid/{uuid}")
    public ResponseEntity<AlunoResponse> atualizarUUID(@Parameter(description = "Uuid do aluno") @PathVariable String uuid,
                                                         @Parameter(description = "Dados atualizados do aluno") @Valid @RequestBody AlunoUpdateRequest requisicao){
        Aluno atualizado = this.service.atualizarUUID(uuid, requisicao.toEntity());
        return ResponseEntity.ok(AlunoResponse.from(atualizado));
    }

    @Operation(summary = "Cadastrar aluno", description = "Cria um novo aluno.")
    @ApiResponse(responseCode = "201", description = "Aluno criado")
    @ApiResponse(responseCode = "400", description = "Dados invalidos")
    @PostMapping
    public ResponseEntity<AlunoResponse> salvar(@Parameter(description = "Dados do aluno a cadastrar") @Valid @RequestBody AlunoRequest requisicao){
        Aluno salvo = this.service.salvar(requisicao.toEntity());
        return ResponseEntity.status(HttpStatus.CREATED).body(AlunoResponse.from(salvo));
    }

    @Operation(summary = "Atualizar aluno", description = "Atualiza os dados de um aluno existente.")
    @ApiResponse(responseCode = "400", description = "Dados invalidos")
    @ApiResponse(responseCode = "404", description = "Aluno nao encontrado")
    @PutMapping("/{id}")
    public ResponseEntity<AlunoResponse> atualizar(@Parameter(description = "Id do aluno") @PathVariable Long id,
                                                     @Parameter(description = "Dados atualizados do aluno") @Valid @RequestBody AlunoUpdateRequest requisicao){
        Aluno atualizado = this.service.atualizar(id, requisicao.toEntity());
        return ResponseEntity.ok(AlunoResponse.from(atualizado));
    }

    @Operation(summary = "Excluir aluno", description = "Remove um aluno pelo id.")
    @ApiResponse(responseCode = "204", description = "Aluno removido")
    @ApiResponse(responseCode = "404", description = "Aluno nao encontrado")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@Parameter(description = "Id do aluno a excluir") @PathVariable Long id){
        this.service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
