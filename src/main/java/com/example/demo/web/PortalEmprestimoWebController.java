package com.example.demo.web;

import com.example.demo.model.Aluno.Aluno;
import com.example.demo.model.Aluno.AlunoRepository;
import com.example.demo.model.Emprestimo.EmprestimoRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;

@Controller
@RequestMapping("/portal/meus-emprestimos")
public class PortalEmprestimoWebController {
    private final EmprestimoRepository emprestimoRepository;
    private final AlunoRepository alunoRepository;

    public PortalEmprestimoWebController(EmprestimoRepository emprestimoRepository, AlunoRepository alunoRepository) {
        this.emprestimoRepository = emprestimoRepository;
        this.alunoRepository = alunoRepository;
    }

    @GetMapping
    public String listar(Model model, Authentication authentication){
        Aluno aluno = this.alunoRepository.findByUsuarioEmail(authentication.getName()).orElseThrow();
        model.addAttribute("email", authentication.getName());
        model.addAttribute("isAdmin", false);
        model.addAttribute("emprestimos", this.emprestimoRepository.findByAlunoId(aluno.getId()));
        return "portal/meus-emprestimos";
    }

    @PostMapping("/{id}/devolver")
    public String devolver(@PathVariable Long id, Authentication authentication){
        Aluno aluno = this.alunoRepository.findByUsuarioEmail(authentication.getName()).orElseThrow();
        // only the student's own loans; unknown/foreign id is ignored
        this.emprestimoRepository.findByIdAndAlunoId(id, aluno.getId()).ifPresent(emprestimo -> {
            emprestimo.setDataDevolucao(LocalDate.now());
            emprestimo.setStatus("DEVOLVIDO");
            this.emprestimoRepository.save(emprestimo);
        });
        return "redirect:/portal/meus-emprestimos";
    }
}
