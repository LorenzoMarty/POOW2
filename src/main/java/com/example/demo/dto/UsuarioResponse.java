package com.example.demo.dto;

import com.example.demo.model.User.Role;
import com.example.demo.model.User.User;

public record UsuarioResponse(Long id, String login, Role permissao) {
    public static UsuarioResponse from(User user) {
        return new UsuarioResponse(user.getId(), user.getEmail(), user.getRole());
    }
}
