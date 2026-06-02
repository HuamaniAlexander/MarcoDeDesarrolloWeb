package com.utp.lenasysabores.controller;

import com.utp.lenasysabores.model.CarritoItem;
import com.utp.lenasysabores.model.Producto;
import com.utp.lenasysabores.service.CatalogoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/carrito")
public class CarritoController {

    private final CatalogoService catalogoService;

    public CarritoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    // ── Obtener carrito actual ──────────────────────────────────────
    @GetMapping
    public ResponseEntity<?> obtenerCarrito(HttpSession session) {
        if (session.getAttribute("usuarioId") == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Debes iniciar sesión para ver el carrito"));
        }
        List<CarritoItem> carrito = obtenerOCrearCarrito(session);
        double total = carrito.stream().mapToDouble(CarritoItem::getSubtotal).sum();
        return ResponseEntity.ok(Map.of("items", carrito, "total", total));
    }

    // ── Agregar producto ────────────────────────────────────────────
    @PostMapping("/agregar/{productoId}")
    public ResponseEntity<?> agregar(@PathVariable Integer productoId, HttpSession session) {
        if (session.getAttribute("usuarioId") == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Debes iniciar sesión para agregar al carrito"));
        }

        // Buscar el producto en la BD
        Producto producto = catalogoService.obtenerProductos()
                .stream()
                .filter(p -> p.getId().equals(productoId))
                .findFirst()
                .orElse(null);

        if (producto == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Producto no encontrado"));
        }

        List<CarritoItem> carrito = obtenerOCrearCarrito(session);

        // Si ya existe, aumentar cantidad; si no, agregar nuevo
        CarritoItem existente = carrito.stream()
                .filter(i -> i.getProductoId().equals(productoId))
                .findFirst()
                .orElse(null);

        if (existente != null) {
            existente.setCantidad(existente.getCantidad() + 1);
        } else {
            carrito.add(new CarritoItem(
                    producto.getId(),
                    producto.getNombre(),
                    producto.getPrecio(),
                    producto.getImagenUrl()
            ));
        }

        session.setAttribute("carrito", carrito);

        double total = carrito.stream().mapToDouble(CarritoItem::getSubtotal).sum();
        return ResponseEntity.ok(Map.of(
                "mensaje", "Producto agregado",
                "cantidad", carrito.stream().mapToInt(CarritoItem::getCantidad).sum(),
                "total", total,
                "items", carrito
        ));
    }

    // ── Quitar un producto ──────────────────────────────────────────
    @DeleteMapping("/quitar/{productoId}")
    public ResponseEntity<?> quitar(@PathVariable Integer productoId, HttpSession session) {
        if (session.getAttribute("usuarioId") == null) {
            return ResponseEntity.status(401).body(Map.of("error", "No autorizado"));
        }
        List<CarritoItem> carrito = obtenerOCrearCarrito(session);
        carrito.removeIf(i -> i.getProductoId().equals(productoId));
        session.setAttribute("carrito", carrito);

        double total = carrito.stream().mapToDouble(CarritoItem::getSubtotal).sum();
        return ResponseEntity.ok(Map.of(
                "cantidad", carrito.stream().mapToInt(CarritoItem::getCantidad).sum(),
                "total", total,
                "items", carrito
        ));
    }

    // ── Vaciar carrito ──────────────────────────────────────────────
    @DeleteMapping("/vaciar")
    public ResponseEntity<?> vaciar(HttpSession session) {
        session.setAttribute("carrito", new ArrayList<>());
        return ResponseEntity.ok(Map.of("mensaje", "Carrito vaciado"));
    }

    // ── Helper ──────────────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private List<CarritoItem> obtenerOCrearCarrito(HttpSession session) {
        List<CarritoItem> carrito = (List<CarritoItem>) session.getAttribute("carrito");
        if (carrito == null) {
            carrito = new ArrayList<>();
            session.setAttribute("carrito", carrito);
        }
        return carrito;
    }
}