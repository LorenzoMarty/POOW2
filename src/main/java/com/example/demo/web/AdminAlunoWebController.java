package com.example.demo.web;

import com.example.demo.model.Aluno.Aluno;
import com.example.demo.model.Aluno.Endereco;
import com.example.demo.model.User.Role;
import com.example.demo.model.User.User;
import com.example.demo.service.AlunoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/alunos")
public class AdminAlunoWebController {
    private final AlunoService service;

    public AdminAlunoWebController(AlunoService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(Model model, Authentication authentication){
        model.addAttribute("email", authentication.getName());
        model.addAttribute("isAdmin", true);
        model.addAttribute("alunos", this.service.listar());
        return "admin/alunos";
    }

    @PostMapping
    public String salvar(@RequestParam String nome, @RequestParam String matricula,
                          @RequestParam String email, @RequestParam String senha,
                          @RequestParam String bairro, @RequestParam String cep,
                          @RequestParam String numero, @RequestParam String cidade,
                          @RequestParam String uf, RedirectAttributes ra){
        User usuario = new User();
        usuario.setEmail(email);
        usuario.setSenha(senha);
        usuario.setRole(Role.ALUNO);

        Endereco endereco = new Endereco();
        endereco.setComplemento("");
        endereco.setBairro(bairro);
        endereco.setCep(cep);
        endereco.setNumero(numero);
        endereco.setCidade(cidade);
        endereco.setUf(uf);

        Aluno aluno = new Aluno();
        aluno.setNome(nome);
        aluno.setMatricula(matricula);
        aluno.setEndereco(endereco);
        aluno.setUsuario(usuario);

        this.service.salvar(aluno);
        ra.addFlashAttribute("sucesso", "Registro adicionado.");
        return "redirect:/admin/alunos";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra){
        this.service.excluir(id);
        ra.addFlashAttribute("sucesso", "Registro removido.");
        return "redirect:/admin/alunos";
    }
}
