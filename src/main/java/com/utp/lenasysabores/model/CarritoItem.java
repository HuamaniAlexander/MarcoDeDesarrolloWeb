package com.utp.lenasysabores.model;

import java.io.Serializable;

public class CarritoItem implements Serializable {

    private Integer productoId;
    private String nombre;
    private double precio;
    private String imagenUrl;
    private int cantidad;

    public CarritoItem() {}

    public CarritoItem(Integer productoId, String nombre, double precio, String imagenUrl) {
        this.productoId = productoId;
        this.nombre = nombre;
        this.precio = precio;
        this.imagenUrl = imagenUrl;
        this.cantidad = 1;
    }

    public double getSubtotal() {
        return precio * cantidad;
    }

    // Getters y Setters
    public Integer getProductoId() { return productoId; }
    public void setProductoId(Integer productoId) { this.productoId = productoId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}