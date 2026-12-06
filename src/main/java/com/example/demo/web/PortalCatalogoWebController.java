package com.example.demo.web;

import com.example.demo.model.Aluno.Aluno;
import com.example.demo.model.Aluno.AlunoRepository;
import com.example.demo.model.Emprestimo.Emprestimo;
import com.example.demo.model.Livro.Livro;
import com.example.demo.service.EmprestimoService;
import com.example.demo.service.LivroService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/portal/catalogo")
public class PortalCatalogoWebController {
    private final LivroService livroService;
    private final EmprestimoService emprestimoService;
    private final AlunoRepository alunoRepository;

    public PortalCatalogoWebController(LivroService livroService, EmprestimoService emprestimoService,
                                        AlunoRepository alunoRepository) {
        this.livroService = livroService;
        this.emprestimoService = emprestimoService;
        this.alunoRepository = alunoRepository;
    }

    @GetMapping
    public String listar(Model model, Authentication authentication){
        Map<Long, Long> emprestados = this.emprestadosPorLivro();
        model.addAttribute("email", authentication.getName());
        model.addAttribute("isAdmin", false);
        model.addAttribute("livros", this.livrosDisponiveis(emprestados));
        model.addAttribute("emprestadosPorLivro", emprestados);
        return "portal/catalogo";
    }

    private Map<Long, Long> emprestadosPorLivro(){
        return this.emprestimoService.listar().stream()
                .filter(e -> "ATIVO".equals(e.getStatus()))
                .collect(Collectors.groupingBy(e -> e.getLivro().getId(), Collectors.counting()));
    }

    private List<Livro> livrosDisponiveis(Map<Long, Long> emprestados){
        return this.livroService.listar().stream()
                .filter(l -> emprestados.getOrDefault(l.getId(), 0L) < l.getQuantidade())
                .collect(Collectors.toList());
    }

    @PostMapping("/{livroId}/emprestar")
    public String emprestar(@PathVariable Long livroId, Authentication authentication){
        Aluno aluno = this.alunoRepository.findByUsuarioEmail(authentication.getName()).get();

        Livro livro = new Livro();
        livro.setId(livroId);

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setLivro(livro);
        emprestimo.setAluno(aluno);
        emprestimo.setNomeUsuario(aluno.getNome());
        emprestimo.setDataEmprestimo(LocalDate.now());
        emprestimo.setStatus("ATIVO");
        this.emprestimoService.salvar(emprestimo);
        return "redirect:/portal/meus-emprestimos";
    }
}
