package com.utp.lenasysabores.controller;

import com.utp.lenasysabores.model.LoginForm;
import com.utp.lenasysabores.model.Producto;
import com.utp.lenasysabores.model.RegistroForm;
import com.utp.lenasysabores.model.Reserva;
import com.utp.lenasysabores.model.Usuario;
import com.utp.lenasysabores.service.CatalogoService;
import com.utp.lenasysabores.service.ReservaService;
import com.utp.lenasysabores.service.UsuarioService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HomeController {

    private final CatalogoService catalogoService;
    private final ReservaService reservaService;
    private final UsuarioService usuarioService;

    public HomeController(CatalogoService catalogoService,
                          ReservaService reservaService,
                          UsuarioService usuarioService) {
        this.catalogoService = catalogoService;
        this.reservaService = reservaService;
        this.usuarioService = usuarioService;
    }

    // ─────────────────────────────────────────────
    // PÁGINAS PÚBLICAS
    // ─────────────────────────────────────────────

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

    // ─────────────────────────────────────────────
    // RESERVAS (requiere sesión iniciada)
    // ─────────────────────────────────────────────

    @GetMapping("/reserva")
    public String reserva(Model model, HttpSession session) {
        // Si no hay sesión, redirige al login con mensaje
        if (session.getAttribute("usuarioId") == null) {
            model.addAttribute("mensaje", "Debes iniciar sesión para hacer una reserva.");
            model.addAttribute("loginForm", new LoginForm());
            return "login";
        }
        model.addAttribute("reserva", new Reserva());
        model.addAttribute("reservas", reservaService.listar());
        return "reserva";
    }

    @PostMapping("/reserva")
    public String guardarReserva(
            @Valid @ModelAttribute("reserva") Reserva reserva,
            BindingResult result,
            Model model,
            HttpSession session,
            RedirectAttributes redirectAttrs) {

        // Protección también en el POST
        if (session.getAttribute("usuarioId") == null) {
            return "redirect:/login";
        }

        if (result.hasErrors()) {
            model.addAttribute("reservas", reservaService.listar());
            model.addAttribute("mensaje", "Corrige los errores marcados en el formulario.");
            return "reserva";
        }

        reservaService.registrar(reserva);
        redirectAttrs.addFlashAttribute(
                "mensaje",
                "Reserva registrada correctamente para " + reserva.getNombre());
        return "redirect:/reserva";
 
    }
    @PostMapping("/reserva/eliminar/{id}")
public String eliminarReserva(@PathVariable("id") Integer id, HttpSession session) {
    String rol = (String) session.getAttribute("usuarioRol");
    if (!"ADMIN".equals(rol)) {
        return "redirect:/";
    }
    reservaService.eliminar(id);
    return "redirect:/reserva";
}

    // ─────────────────────────────────────────────
    // LOGIN
    // ─────────────────────────────────────────────

    @GetMapping("/login")
    public String login(Model model, HttpSession session) {
        // Si ya inició sesión, redirige al inicio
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

        // Validar credenciales contra la BD
        Usuario usuario = usuarioService.autenticar(
                loginForm.getCorreo(),
                loginForm.getPassword());

        if (usuario == null) {
            // Credenciales incorrectas
            model.addAttribute("error", "Correo o contraseña incorrectos.");
            return "login";
        }

        // Guardar datos del usuario en sesión
        session.setAttribute("usuarioId", usuario.getId());
        session.setAttribute("usuarioNombre", usuario.getNombre());
        session.setAttribute("usuarioCorreo", usuario.getCorreo());
        session.setAttribute("usuarioRol", usuario.getRol());

        return "redirect:/";
    }

    // ─────────────────────────────────────────────
    // REGISTRO
    // ─────────────────────────────────────────────

    @GetMapping("/registro")
    public String registro(Model model, HttpSession session) {
        // Si ya inició sesión, no necesita registrarse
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

        // Validaciones de Bean Validation
        if (result.hasErrors()) {
            return "registro";
        }

        // Validar que las contraseñas coincidan
        if (!registroForm.getPassword().equals(registroForm.getConfirmarPassword())) {
            model.addAttribute("errorPassword", "Las contraseñas no coinciden.");
            return "registro";
        }

        // Intentar registrar (retorna null si el correo ya existe)
        Usuario nuevo = usuarioService.registrar(registroForm);

        if (nuevo == null) {
            model.addAttribute("errorCorreo", "Este correo ya está registrado.");
            return "registro";
        }

        // Registro exitoso → redirige al login con mensaje
        redirectAttrs.addFlashAttribute("mensajeExito",
                "¡Cuenta creada exitosamente! Ya puedes iniciar sesión.");
        return "redirect:/login";
    }

    // ─────────────────────────────────────────────
    // AGREGAR PRODUCTOS
    // ─────────────────────────────────────────────
   @GetMapping("/productos/nuevo")
public String nuevoProducto(HttpSession session, Model model) {

    String rol = (String) session.getAttribute("usuarioRol");

    if (!"ADMIN".equals(rol)) {
        return "redirect:/";
    }

    model.addAttribute("producto", new Producto());
     model.addAttribute("esEditar", false);

    return "producto-form";
}
@PostMapping("/productos/nuevo") // ¡Misma ruta aquí!
public String guardarProducto(@ModelAttribute("producto") Producto producto, HttpSession session) {
    String rol = (String) session.getAttribute("usuarioRol");
    if (!"ADMIN".equals(rol)) {
        return "redirect:/";
    }
    
    // Aquí guardas el producto en tu base de datos
    catalogoService.guardarProducto(producto);
    
    return "redirect:/carta"; 
}
// 1. GET: Muestra el formulario con los datos del producto elegido
@GetMapping("/productos/editar/{id}")
public String mostrarFormularioEditar(@PathVariable("id") Integer id, HttpSession session, Model model) {
    String rol = (String) session.getAttribute("usuarioRol");
    if (!"ADMIN".equals(rol)) {
        return "redirect:/";
    }

    // Buscamos el producto en la base de datos
    Producto producto = catalogoService.obtenerProductoPorId(id);
    
    // Lo pasamos al modelo. Thymeleaf llenará los inputs automáticamente gracias a th:object
    model.addAttribute("producto", producto);
    model.addAttribute("esEditar", true);
    
    // Reutilizamos el mismo formulario HTML que usas para agregar
    return "producto-form"; 
}

// 2. POST: Recibe el producto modificado (¡Debe incluir el ID escondido!)
@PostMapping("/productos/editar")
public String actualizarProducto(@ModelAttribute("producto") Producto producto, HttpSession session) {
    String rol = (String) session.getAttribute("usuarioRol");
    if (!"ADMIN".equals(rol)) {
        return "redirect:/";
    }
     
    catalogoService.guardarProducto(producto);
    return "redirect:/carta";
}
@PostMapping("/productos/eliminar/{id}")
public String eliminarProducto(@PathVariable("id") Integer id, HttpSession session) {
    String rol = (String) session.getAttribute("usuarioRol");
    if (!"ADMIN".equals(rol)) {
        return "redirect:/";
    }
    catalogoService.eliminarProducto(id);
    return "redirect:/carta";
}
    // ─────────────────────────────────────────────
    // CERRAR SESIÓN
    // ─────────────────────────────────────────────

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttrs) {
        session.invalidate(); // Elimina todos los datos de sesión
        redirectAttrs.addFlashAttribute("mensajeExito", "Sesión cerrada correctamente.");
        return "redirect:/login";
    }
}