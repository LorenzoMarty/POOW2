package com.example.demo.service;

import com.example.demo.exception.RecursoNaoEncontradoException;
import com.example.demo.model.Autor.Autor;
import com.example.demo.model.Autor.AutorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AutorService {
    private final AutorRepository repository;

    public AutorService(AutorRepository repository) { this.repository = repository; }

    @Transactional
    public Autor salvar(Autor autor){ return this.repository.save(autor); }

    public List<Autor> listar() {
        return this.repository.findAll();
    }

    public Autor getAutor(Long id) {
        return this.repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Autor nao encontrado: id " + id));
    }

    @Transactional
    public void excluir(Long id) {
        if (!this.repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Autor nao encontrado: id " + id);
        }
        this.repository.deleteById(id);
    }

    @Transactional
    public Autor atualizar(Long id, Autor dadosAtualizados){
        Autor a = getAutor(id);
        a.setNome(dadosAtualizados.getNome());
        a.setNacionalidade(dadosAtualizados.getNacionalidade());
        return this.repository.save(a);
    }
}
