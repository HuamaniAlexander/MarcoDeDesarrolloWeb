package com.utp.lenasysabores.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.utp.lenasysabores.model.LoginForm;
import com.utp.lenasysabores.model.RegistroForm;
import com.utp.lenasysabores.model.Usuario;
import com.utp.lenasysabores.service.UsuarioService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String login(Model model, HttpSession session) {
        if (session.getAttribute("usuarioId") != null) {
            return "redirect:/";
        }

        model.addAttribute("loginForm", new LoginForm());
        return "login";
    }

    @PostMapping("/login")
    public String procesarLogin(
            @Valid @ModelAttribute("loginForm") LoginForm loginForm,
            BindingResult result,
            Model model,
            HttpSession session) {

        if (result.hasErrors()) {
            return "login";
        }

        Usuario usuario = usuarioService.autenticar(
                loginForm.getCorreo(),
                loginForm.getPassword());

        if (usuario == null) {
            model.addAttribute("error", "Correo o contraseña incorrectos.");
            return "login";
        }

        session.setAttribute("usuarioId", usuario.getId());
        session.setAttribute("usuarioNombre", usuario.getNombre());
        session.setAttribute("usuarioCorreo", usuario.getCorreo());
        session.setAttribute("usuarioRol", usuario.getRol());

        return "redirect:/";
    }

    @GetMapping("/registro")
    public String registro(Model model, HttpSession session) {
        if (session.getAttribute("usuarioId") != null) {
            return "redirect:/";
        }

        model.addAttribute("registroForm", new RegistroForm());
        return "registro";
    }

    @PostMapping("/registro")
    public String procesarRegistro(
            @Valid @ModelAttribute("registroForm") RegistroForm registroForm,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttrs) {

        if (result.hasErrors()) {
            return "registro";
        }

        if (!registroForm.getPassword().equals(registroForm.getConfirmarPassword())) {
            model.addAttribute("errorPassword", "Las contraseñas no coinciden.");
            return "registro";
        }

        Usuario nuevo = usuarioService.registrar(registroForm);

        if (nuevo == null) {
            model.addAttribute("errorCorreo", "Este correo ya está registrado.");
            return "registro";
        }

        redirectAttrs.addFlashAttribute("mensajeExito",
                "¡Cuenta creada exitosamente! Ya puedes iniciar sesión.");

        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttrs) {
        session.invalidate();
        redirectAttrs.addFlashAttribute("mensajeExito", "Sesión cerrada correctamente.");
        return "redirect:/login";
    }
}