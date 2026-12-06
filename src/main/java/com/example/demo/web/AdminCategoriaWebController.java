package com.example.demo.web;

import com.example.demo.model.Categoria.Categoria;
import com.example.demo.service.CategoriaService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/categorias")
public class AdminCategoriaWebController {
    private final CategoriaService service;

    public AdminCategoriaWebController(CategoriaService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(Model model, Authentication authentication){
        model.addAttribute("email", authentication.getName());
        model.addAttribute("isAdmin", true);
        model.addAttribute("categorias", this.service.listar());
        return "admin/categorias";
    }

    @PostMapping
    public String salvar(@RequestParam String nome, RedirectAttributes ra){
        this.service.salvar(new Categoria(nome.trim()));
        ra.addFlashAttribute("sucesso", "Registro adicionado.");
        return "redirect:/admin/categorias";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra){
        this.service.excluir(id);
        ra.addFlashAttribute("sucesso", "Registro removido.");
        return "redirect:/admin/categorias";
    }
}
