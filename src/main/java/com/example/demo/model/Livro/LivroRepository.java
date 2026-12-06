package com.example.demo.model.Livro;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LivroRepository extends JpaRepository<Livro, Long> {
    // single query: avoids N+1 on autor and categorias
    @Override
    @EntityGraph(attributePaths = {"autor", "categorias"})
    List<Livro> findAll();

    @Override
    @EntityGraph(attributePaths = {"autor", "categorias"})
    Optional<Livro> findById(Long id);
}
