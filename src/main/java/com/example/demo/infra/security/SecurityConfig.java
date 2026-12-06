package com.example.demo.infra.security;

import com.example.demo.service.AutenticacaoService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpStatus;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /** REST API: stateless, JWT bearer token, no CSRF (no cookies involved). */
    @Bean
    @Order(1)
    public SecurityFilterChain apiFilterChain(HttpSecurity http, TokenServiceJWT tokenService,
                                              AutenticacaoService autenticacaoService) throws Exception {
        http
            .securityMatchers(m -> m
                .requestMatchers(HttpMethod.POST, "/login")
                .requestMatchers("/autor/**", "/livro/**", "/emprestimo/**", "/aluno/**", "/categoria/**", "/usuario/**"))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(e -> e
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                // plain 403: sendError would forward to /error, which the web chain redirects to /login (302)
                .accessDeniedHandler((req, res, ex) -> res.setStatus(HttpStatus.FORBIDDEN.value())))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/login").permitAll()
                .requestMatchers("/usuario/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/autor/**", "/livro/**", "/emprestimo/**", "/categoria/**").hasAnyRole("ALUNO", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/aluno/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/autor", "/livro", "/emprestimo", "/categoria", "/aluno/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/autor/**", "/livro/**", "/emprestimo/**", "/categoria/**", "/aluno/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/autor/**", "/livro/**", "/emprestimo/**", "/categoria/**", "/aluno/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .addFilterBefore(new AutenticacaoFilter(tokenService, autenticacaoService), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /** Thymeleaf UI: session + form login (unchanged behaviour, login form posts to /entrar). */
    @Bean
    @Order(2)
    public SecurityFilterChain webFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/css/**", "/js/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/api-docs/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/portal/**").hasRole("ALUNO")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/entrar")
                .defaultSuccessUrl("/", true)
                .permitAll()
            )
            .logout(logout -> logout.permitAll());
        return http.build();
    }
}
