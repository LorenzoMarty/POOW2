package com.example.demo.web;

import com.example.demo.model.Autor.Autor;
import com.example.demo.service.AutorService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/autores")
public class AdminAutorWebController {
    private final AutorService service;

    public AdminAutorWebController(AutorService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(Model model, Authentication authentication){
        model.addAttribute("email", authentication.getName());
        model.addAttribute("isAdmin", true);
        model.addAttribute("autores", this.service.listar());
        return "admin/autores";
    }

    @PostMapping
    public String salvar(@RequestParam String nome, @RequestParam String nacionalidade, RedirectAttributes ra){
        Autor autor = new Autor();
        autor.setNome(nome);
        autor.setNacionalidade(nacionalidade);
        this.service.salvar(autor);
        ra.addFlashAttribute("sucesso", "Registro adicionado.");
        return "redirect:/admin/autores";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra){
        this.service.excluir(id);
        ra.addFlashAttribute("sucesso", "Registro removido.");
        return "redirect:/admin/autores";
    }
}
