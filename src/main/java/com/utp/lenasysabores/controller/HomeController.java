package com.utp.lenasysabores.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.utp.lenasysabores.service.CatalogoService;

@Controller
public class HomeController {

    private final CatalogoService catalogoService;

    public HomeController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("promociones", catalogoService.obtenerPromociones());
        return "index";
    }

    @GetMapping("/carta")
    public String carta(Model model) {
        model.addAttribute("productos", catalogoService.obtenerProductos());
        return "carta";
    }

    @GetMapping("/promociones")
    public String promociones(Model model) {
        model.addAttribute("promociones", catalogoService.obtenerPromociones());
        return "promociones";
    }
}