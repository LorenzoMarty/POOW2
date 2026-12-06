package com.example.demo.controller;

import com.example.demo.dto.DadosUsuario;
import com.example.demo.dto.UsuarioResponse;
import com.example.demo.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Usuario", description = "Cadastro de usuarios (somente ADMIN)")
@RestController
@RequestMapping("/usuario")
public class UsuarioController {
    private final UsuarioService service;
    public UsuarioController(UsuarioService service) { this.service = service; }

    @Operation(summary = "Cadastrar usuario", description = "Senha e gravada com BCrypt e nunca retorna na resposta.")
    @ApiResponse(responseCode = "201", description = "Usuario criado")
    @ApiResponse(responseCode = "400", description = "Dados invalidos")
    @ApiResponse(responseCode = "409", description = "Login ja cadastrado")
    @PostMapping
    public ResponseEntity<UsuarioResponse> cadastrar(@Valid @RequestBody DadosUsuario dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponse.from(this.service.cadastrar(dados)));
    }

    @Operation(summary = "Buscar usuario por id")
    @ApiResponse(responseCode = "404", description = "Usuario nao encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(UsuarioResponse.from(this.service.buscar(id)));
    }

    @Operation(summary = "Listar usuarios")
    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listar() {
        return ResponseEntity.ok(this.service.listar().stream().map(UsuarioResponse::from).toList());
    }
}
