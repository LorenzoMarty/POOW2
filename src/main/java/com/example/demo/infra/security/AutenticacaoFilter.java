package com.example.demo.infra.security;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.example.demo.service.AutenticacaoService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/** Not a @Component on purpose: it is wired only into the API chain, not registered globally. */
public class AutenticacaoFilter extends OncePerRequestFilter {
    private static final String PREFIXO = "Bearer ";

    private final TokenServiceJWT tokenService;
    private final AutenticacaoService autenticacaoService;

    public AutenticacaoFilter(TokenServiceJWT tokenService, AutenticacaoService autenticacaoService) {
        this.tokenService = tokenService;
        this.autenticacaoService = autenticacaoService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith(PREFIXO)) {
            try {
                String login = tokenService.getSubject(header.substring(PREFIXO.length()).trim());
                UserDetails usuario = autenticacaoService.loadUserByUsername(login);
                var autenticacao = new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(autenticacao);
            } catch (JWTVerificationException | UsernameNotFoundException e) {
                // invalid/expired/tampered token or deleted user: stay unauthenticated -> entry point answers 401
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
