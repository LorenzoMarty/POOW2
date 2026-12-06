package com.example.demo.model;

import com.example.demo.model.Autor.Autor;
import com.example.demo.model.Autor.AutorRepository;
import com.example.demo.model.Categoria.Categoria;
import com.example.demo.model.Categoria.CategoriaRepository;
import com.example.demo.model.Emprestimo.Emprestimo;
import com.example.demo.model.Emprestimo.EmprestimoRepository;
import com.example.demo.model.Livro.Livro;
import com.example.demo.model.Livro.LivroRepository;
import com.example.demo.service.CategoriaService;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Runs Flyway migrations against real Postgres, so FKs and join table are exercised. */
@Testcontainers
@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(CategoriaService.class)
class RelacionamentosTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired AutorRepository autores;
    @Autowired LivroRepository livros;
    @Autowired CategoriaRepository categorias;
    @Autowired EmprestimoRepository emprestimos;
    @Autowired CategoriaService categoriaService;
    @Autowired EntityManager em;

    private Autor autor() { return autores.save(new Autor("Machado de Assis", "Brasileira")); }

    private Livro livro(Autor a, String isbn, Categoria... cs) {
        Livro l = new Livro("Dom Casmurro", isbn, 1899, 3, a);
        l.getCategorias().addAll(Set.of(cs));
        return livros.save(l);
    }

    private void limparCache() { em.flush(); em.clear(); }

    @Test
    void manyToOne_persisteERecuperaAutorDoLivro() {
        Livro l = livro(autor(), "111");
        limparCache();
        Livro lido = livros.findById(l.getId()).orElseThrow();
        assertThat(lido.getAutor().getNome()).isEqualTo("Machado de Assis");
    }

    @Test
    void oneToMany_autorEnxergaLivros() {
        Autor a = autor();
        livro(a, "111");
        livro(a, "222");
        limparCache();
        assertThat(autores.findById(a.getId()).orElseThrow().getLivros()).hasSize(2);
    }

    @Test
    void manyToMany_persisteAtualizaERemoveAssociacao() {
        Categoria romance = categorias.save(new Categoria("Romance"));
        Categoria classico = categorias.save(new Categoria("Classico"));
        Livro l = livro(autor(), "111", romance);
        limparCache();

        Livro lido = livros.findById(l.getId()).orElseThrow();
        assertThat(lido.getCategorias()).extracting(Categoria::getNome).containsExactly("Romance");

        lido.getCategorias().add(classico);
        limparCache();
        assertThat(livros.findById(l.getId()).orElseThrow().getCategorias()).hasSize(2);

        Livro l2 = livros.findById(l.getId()).orElseThrow();
        l2.getCategorias().removeIf(c -> c.getId().equals(romance.getId()));
        limparCache();
        assertThat(livros.findById(l.getId()).orElseThrow().getCategorias())
                .extracting(Categoria::getNome).containsExactly("Classico");
        assertThat(categorias.findById(romance.getId())).isPresent(); // categoria continua existindo
    }

    @Test
    void manyToMany_ladoInversoEnxergaLivros() {
        Categoria romance = categorias.save(new Categoria("Romance"));
        Autor a = autor();
        livro(a, "111", romance);
        livro(a, "222", romance);
        limparCache();
        assertThat(categorias.findById(romance.getId()).orElseThrow().getLivros()).hasSize(2);
    }

    @Test
    void excluirCategoria_desvinculaMasPreservaLivro() {
        Categoria romance = categorias.save(new Categoria("Romance"));
        Livro l = livro(autor(), "111", romance);
        limparCache();

        categoriaService.excluir(romance.getId());
        limparCache();

        assertThat(categorias.findById(romance.getId())).isEmpty();
        assertThat(livros.findById(l.getId()).orElseThrow().getCategorias()).isEmpty();
    }

    @Test
    void excluirLivro_removeLinhasDaTabelaAssociativaMasNaoACategoria() {
        Categoria romance = categorias.save(new Categoria("Romance"));
        Livro l = livro(autor(), "111", romance);
        limparCache();

        livros.deleteById(l.getId());
        limparCache();

        assertThat(livros.findById(l.getId())).isEmpty();
        assertThat(categorias.findById(romance.getId())).isPresent();
    }

    @Test
    void integridade_naoExcluiAutorComLivros() {
        Autor a = autor();
        livro(a, "111");
        limparCache();
        assertThatThrownBy(() -> { autores.deleteById(a.getId()); autores.flush(); })
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void integridade_naoExcluiLivroComEmprestimo() {
        Livro l = livro(autor(), "111");
        emprestimos.save(new Emprestimo(l, "Ana", LocalDate.now(), "ATIVO"));
        limparCache();
        assertThatThrownBy(() -> { livros.deleteById(l.getId()); livros.flush(); })
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void integridade_categoriaNomeUnico() {
        categorias.saveAndFlush(new Categoria("Romance"));
        assertThatThrownBy(() -> categorias.saveAndFlush(new Categoria("Romance")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void n1_listarLivrosUsaUmaQuery() {
        Categoria romance = categorias.save(new Categoria("Romance"));
        for (int i = 0; i < 5; i++) livro(autor(), "isbn" + i, romance);
        limparCache();

        Statistics stats = em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
        stats.clear();
        List<Livro> todos = livros.findAll();
        todos.forEach(l -> { l.getAutor().getNome(); l.getCategorias().size(); });
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
    }

    @Test
    void n1_listarEmprestimosUsaUmaQuery() {
        Categoria romance = categorias.save(new Categoria("Romance"));
        for (int i = 0; i < 5; i++) {
            emprestimos.save(new Emprestimo(livro(autor(), "isbn" + i, romance), "Ana", LocalDate.now(), "ATIVO"));
        }
        limparCache();

        Statistics stats = em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
        stats.clear();
        emprestimos.findAll().forEach(e -> { e.getLivro().getAutor().getNome(); e.getLivro().getCategorias().size(); });
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
    }
}
