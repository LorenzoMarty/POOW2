package com.example.demo.service;

import com.example.demo.exception.RecursoNaoEncontradoException;
import com.example.demo.model.Autor.Autor;
import com.example.demo.model.Autor.AutorRepository;
import com.example.demo.model.Livro.Livro;
import com.example.demo.model.Livro.LivroRepository;
import com.example.demo.model.Categoria.Categoria;
import com.example.demo.model.Categoria.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class LivroService {
    private final LivroRepository repository;
    private final AutorRepository autorRepository;
    private final CategoriaRepository categoriaRepository;

    public LivroService(LivroRepository repository, AutorRepository autorRepository, CategoriaRepository categoriaRepository) {
        this.repository = repository;
        this.autorRepository = autorRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional
    public Livro salvar(Livro livro){
        livro.setAutor(getAutor(livro.getAutor().getId()));
        livro.setCategorias(resolverCategorias(livro.getCategorias()));
        return this.repository.save(livro);
    }

    public List<Livro> listar() {
        return this.repository.findAll();
    }

    public Livro getLivro(Long id) {
        return this.repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro nao encontrado: id " + id));
    }

    @Transactional
    public void excluir(Long id) {
        if (!this.repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Livro nao encontrado: id " + id);
        }
        this.repository.deleteById(id);
    }

    @Transactional
    public Livro atualizar(Long id, Livro dadosAtualizados){
        Livro l = getLivro(id);
        l.setTitulo(dadosAtualizados.getTitulo());
        l.setIsbn(dadosAtualizados.getIsbn());
        l.setAnoPublicacao(dadosAtualizados.getAnoPublicacao());
        l.setQuantidade(dadosAtualizados.getQuantidade());
        l.setAutor(getAutor(dadosAtualizados.getAutor().getId()));
        l.setCategorias(resolverCategorias(dadosAtualizados.getCategorias()));
        return this.repository.save(l);
    }

    private Set<Categoria> resolverCategorias(Set<Categoria> stubs) {
        Set<Categoria> resolvidas = new HashSet<>();
        stubs.forEach(c -> resolvidas.add(this.categoriaRepository.findById(c.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria nao encontrada: id " + c.getId()))));
        return resolvidas;
    }

    private Autor getAutor(Long id) {
        return this.autorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Autor nao encontrado: id " + id));
    }
}
