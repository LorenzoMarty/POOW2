package com.example.demo.config;

import com.example.demo.model.User.Role;
import com.example.demo.model.User.User;
import com.example.demo.model.User.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first admin only when ADMIN_PASSWORD is set; no default credential ships in the code. */
@Component
public class AdminSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String senha;

    public AdminSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       @Value("${app.admin.email:admin@biblioteca.com}") String email,
                       @Value("${app.admin.password:}") String senha) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(String... args) {
        if (this.userRepository.findByEmail(email).isPresent()) {
            return;
        }
        if (senha.isBlank()) {
            log.warn("Admin '{}' nao existe e ADMIN_PASSWORD nao foi definida: nenhum admin criado.", email);
            return;
        }
        this.userRepository.save(new User(email, this.passwordEncoder.encode(senha), Role.ADMIN));
    }
}
