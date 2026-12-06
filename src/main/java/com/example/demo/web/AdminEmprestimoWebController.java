package com.example.demo.web;

import com.example.demo.model.Aluno.Aluno;
import com.example.demo.model.Emprestimo.Emprestimo;
import com.example.demo.model.Livro.Livro;
import com.example.demo.service.AlunoService;
import com.example.demo.service.EmprestimoService;
import com.example.demo.service.LivroService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/emprestimos")
public class AdminEmprestimoWebController {
    private final EmprestimoService service;
    private final LivroService livroService;
    private final AlunoService alunoService;

    public AdminEmprestimoWebController(EmprestimoService service, LivroService livroService, AlunoService alunoService) {
        this.service = service;
        this.livroService = livroService;
        this.alunoService = alunoService;
    }

    @GetMapping
    public String listar(Model model, Authentication authentication){
        model.addAttribute("email", authentication.getName());
        model.addAttribute("isAdmin", true);
        model.addAttribute("emprestimos", this.service.listar());
        model.addAttribute("livros", this.livrosDisponiveis());
        model.addAttribute("alunos", this.alunoService.listar());
        return "admin/emprestimos";
    }

    private List<Livro> livrosDisponiveis(){
        Map<Long, Long> emprestados = this.service.listar().stream()
                .filter(e -> "ATIVO".equals(e.getStatus()))
                .collect(Collectors.groupingBy(e -> e.getLivro().getId(), Collectors.counting()));
        return this.livroService.listar().stream()
                .filter(l -> emprestados.getOrDefault(l.getId(), 0L) < l.getQuantidade())
                .collect(Collectors.toList());
    }

    @PostMapping
    public String salvar(@RequestParam Long livroId, @RequestParam Long alunoId,
                          @RequestParam String dataEmprestimo, RedirectAttributes ra){
        Livro livro = new Livro();
        livro.setId(livroId);

        Aluno aluno = new Aluno();
        aluno.setId(alunoId);

        Aluno alunoCompleto = this.alunoService.getAluno(alunoId);

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setLivro(livro);
        emprestimo.setAluno(aluno);
        emprestimo.setNomeUsuario(alunoCompleto.getNome());
        emprestimo.setDataEmprestimo(LocalDate.parse(dataEmprestimo));
        emprestimo.setStatus("ATIVO");
        this.service.salvar(emprestimo);
        ra.addFlashAttribute("sucesso", "Registro adicionado.");
        return "redirect:/admin/emprestimos";
    }

    @PostMapping("/{id}/devolver")
    public String devolver(@PathVariable Long id){
        Emprestimo emprestimo = this.service.getEmprestimo(id);
        emprestimo.setDataDevolucao(LocalDate.now());
        emprestimo.setStatus("DEVOLVIDO");
        this.service.atualizar(id, emprestimo);
        return "redirect:/admin/emprestimos";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra){
        this.service.excluir(id);
        ra.addFlashAttribute("sucesso", "Registro removido.");
        return "redirect:/admin/emprestimos";
    }
}
