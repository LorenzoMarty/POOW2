package com.example.demo.controller;

import com.example.demo.dto.DadosAutenticacao;
import com.example.demo.dto.TokenResponse;
import com.example.demo.infra.security.TokenServiceJWT;
import com.example.demo.model.User.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Autenticacao", description = "Login e emissao de JWT")
@RestController
public class AutenticacaoController {
    private final AuthenticationManager authenticationManager;
    private final TokenServiceJWT tokenService;
    private final UserRepository userRepository;

    public AutenticacaoController(AuthenticationManager authenticationManager, TokenServiceJWT tokenService,
                                  UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
        this.userRepository = userRepository;
    }

    @Operation(summary = "Login", description = "Valida as credenciais e devolve um JWT para o cabecalho Authorization: Bearer.")
    @ApiResponse(responseCode = "200", description = "Autenticado")
    @ApiResponse(responseCode = "401", description = "Credenciais invalidas")
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody DadosAutenticacao dados) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(dados.login(), dados.senha()));
        var usuario = userRepository.findByEmail(dados.login()).orElseThrow();
        return ResponseEntity.ok(new TokenResponse(tokenService.gerarToken(usuario)));
    }
}
