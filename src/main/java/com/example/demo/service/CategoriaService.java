package com.example.demo.service;

import com.example.demo.exception.RecursoNaoEncontradoException;
import com.example.demo.model.Categoria.Categoria;
import com.example.demo.model.Categoria.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {
    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) { this.repository = repository; }

    public Categoria salvar(Categoria categoria) { return this.repository.save(categoria); }

    public List<Categoria> listar() { return this.repository.findAll(); }

    public Categoria getCategoria(Long id) {
        return this.repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria nao encontrada: id " + id));
    }

    @Transactional
    public Categoria atualizar(Long id, Categoria dados) {
        Categoria c = getCategoria(id);
        c.setNome(dados.getNome());
        return c;
    }

    // Livro owns the join table, so unlink from every livro before deleting.
    @Transactional
    public void excluir(Long id) {
        Categoria c = getCategoria(id);
        c.getLivros().forEach(l -> l.getCategorias().remove(c));
        this.repository.delete(c);
    }
}
