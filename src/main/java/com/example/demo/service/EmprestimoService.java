package com.example.demo.service;

import com.example.demo.exception.RecursoNaoEncontradoException;
import com.example.demo.model.Emprestimo.Emprestimo;
import com.example.demo.model.Emprestimo.EmprestimoRepository;
import com.example.demo.model.Livro.Livro;
import com.example.demo.model.Livro.LivroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EmprestimoService {
    private final EmprestimoRepository repository;
    private final LivroRepository livroRepository;

    public EmprestimoService(EmprestimoRepository repository, LivroRepository livroRepository) {
        this.repository = repository;
        this.livroRepository = livroRepository;
    }

    @Transactional
    public Emprestimo salvar(Emprestimo emprestimo){
        emprestimo.setLivro(getLivroDoRepositorio(emprestimo.getLivro().getId()));
        return this.repository.save(emprestimo);
    }

    public List<Emprestimo> listar() {
        return this.repository.findAll();
    }

    public Emprestimo getEmprestimo(Long id) {
        return this.repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Emprestimo nao encontrado: id " + id));
    }

    @Transactional
    public void excluir(Long id) {
        if (!this.repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Emprestimo nao encontrado: id " + id);
        }
        this.repository.deleteById(id);
    }

    @Transactional
    public Emprestimo atualizar(Long id, Emprestimo dadosAtualizados){
        Emprestimo e = getEmprestimo(id);
        e.setLivro(getLivroDoRepositorio(dadosAtualizados.getLivro().getId()));
        e.setNomeUsuario(dadosAtualizados.getNomeUsuario());
        e.setDataEmprestimo(dadosAtualizados.getDataEmprestimo());
        e.setDataDevolucao(dadosAtualizados.getDataDevolucao());
        e.setStatus(dadosAtualizados.getStatus());
        return this.repository.save(e);
    }

    private Livro getLivroDoRepositorio(Long id) {
        return this.livroRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro nao encontrado: id " + id));
    }
}
