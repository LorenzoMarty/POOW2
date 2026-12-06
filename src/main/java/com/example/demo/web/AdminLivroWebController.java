package com.example.demo.web;

import com.example.demo.model.Autor.Autor;
import com.example.demo.model.Categoria.Categoria;
import com.example.demo.model.Livro.Livro;
import com.example.demo.service.AutorService;
import com.example.demo.service.CategoriaService;
import com.example.demo.service.EmprestimoService;
import com.example.demo.service.LivroService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/livros")
public class AdminLivroWebController {
    private final LivroService service;
    private final AutorService autorService;
    private final CategoriaService categoriaService;
    private final EmprestimoService emprestimoService;

    public AdminLivroWebController(LivroService service, AutorService autorService, CategoriaService categoriaService, EmprestimoService emprestimoService) {
        this.service = service;
        this.autorService = autorService;
        this.categoriaService = categoriaService;
        this.emprestimoService = emprestimoService;
    }

    @GetMapping
    public String listar(Model model, Authentication authentication){
        model.addAttribute("email", authentication.getName());
        model.addAttribute("isAdmin", true);
        model.addAttribute("livros", this.service.listar());
        model.addAttribute("autores", this.autorService.listar());
        model.addAttribute("categorias", this.categoriaService.listar());
        model.addAttribute("emprestadosPorLivro", this.emprestadosPorLivro());
        return "admin/livros";
    }

    private Map<Long, Long> emprestadosPorLivro(){
        return this.emprestimoService.listar().stream()
                .filter(e -> "ATIVO".equals(e.getStatus()))
                .collect(Collectors.groupingBy(e -> e.getLivro().getId(), Collectors.counting()));
    }

    @PostMapping
    public String salvar(@RequestParam String titulo, @RequestParam String isbn,
                          @RequestParam Integer anoPublicacao, @RequestParam Integer quantidade,
                          @RequestParam Long autorId, @RequestParam(required = false) List<Long> categoriaIds, RedirectAttributes ra){
        Autor autor = new Autor();
        autor.setId(autorId);

        Livro livro = new Livro();
        livro.setTitulo(titulo);
        livro.setIsbn(isbn);
        livro.setAnoPublicacao(anoPublicacao);
        livro.setQuantidade(quantidade);
        livro.setAutor(autor);
        if (categoriaIds != null) {
            categoriaIds.forEach(id -> { Categoria c = new Categoria(); c.setId(id); livro.getCategorias().add(c); });
        }
        this.service.salvar(livro);
        ra.addFlashAttribute("sucesso", "Registro adicionado.");
        return "redirect:/admin/livros";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra){
        this.service.excluir(id);
        ra.addFlashAttribute("sucesso", "Registro removido.");
        return "redirect:/admin/livros";
    }
}
