package com.example.demo.web;

import com.example.demo.exception.RecursoNaoEncontradoException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Turns persistence/lookup failures in the Thymeleaf screens into a message on the same page. */
@ControllerAdvice(basePackages = "com.example.demo.web")
public class WebExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String integridade(HttpServletRequest request, RedirectAttributes ra) {
        ra.addFlashAttribute("erro", "Operação não permitida: o registro está em uso ou já existe (valor duplicado).");
        return voltar(request);
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public String naoEncontrado(RecursoNaoEncontradoException ex, HttpServletRequest request, RedirectAttributes ra) {
        ra.addFlashAttribute("erro", ex.getMessage());
        return voltar(request);
    }

    // Only the app's own screens are valid targets: derive from the request path, never from the Referer header.
    private String voltar(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        String[] partes = path.split("/");
        return partes.length >= 3 ? "redirect:/" + partes[1] + "/" + partes[2] : "redirect:/";
    }
}
