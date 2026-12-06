package com.example.demo.model.Categoria;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    // the admin screen shows how many livros each categoria has
    @Override
    @EntityGraph(attributePaths = "livros")
    List<Categoria> findAll();
}
