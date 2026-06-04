package com.utp.lenasysabores.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "venta")
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Quién hizo el pedido (viene de la sesión)
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "usuario_nombre", length = 100, nullable = false)
    private String usuarioNombre;

    @Column(name = "usuario_correo", length = 150, nullable = false)
    private String usuarioCorreo;

    // Fecha y hora automática al guardar
    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    // Total del pedido
    @Column(nullable = false)
    private Double total;

    // Estado del pedido
    @Column(length = 50, nullable = false)
    private String estado;

    // Lista de productos del pedido
    // CascadeType.ALL → si guardas la Venta, guarda también los VentaItem
    // orphanRemoval → si quitas un item de la lista, se borra de la BD
    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VentaItem> items = new ArrayList<>();

    public Venta() {}

    // Se ejecuta automáticamente ANTES de guardar en BD
    @PrePersist
    public void antesDeGuardar() {
        this.fechaHora = LocalDateTime.now();
        this.estado = "PENDIENTE";
    }

    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public String getUsuarioNombre() { return usuarioNombre; }
    public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }

    public String getUsuarioCorreo() { return usuarioCorreo; }
    public void setUsuarioCorreo(String usuarioCorreo) { this.usuarioCorreo = usuarioCorreo; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public List<VentaItem> getItems() { return items; }
    public void setItems(List<VentaItem> items) { this.items = items; }
}