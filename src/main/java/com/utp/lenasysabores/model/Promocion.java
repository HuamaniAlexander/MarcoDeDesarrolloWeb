package com.utp.lenasysabores.model;

import jakarta.persistence.*;

@Entity
@Table(name = "promocion")
public class Promocion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "titulo", length = 100, nullable = false)
    private String titulo;

    @Column(name = "descripcion", length = 500)
    private String descripcion;

    @Column(name = "precio_antes", nullable = false)
    private Double precioAntes;

    @Column(name = "precio_ahora", nullable = false)
    private Double precioAhora;

    @Column(name = "etiqueta", length = 50)
    private String etiqueta;

    @Column(name = "imagen_url", length = 300)
    private String imagenUrl;

    public Promocion() {
    }

    public Promocion(Integer id, String titulo, String descripcion,
                     Double precioAntes, Double precioAhora,
                     String etiqueta, String imagenUrl) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.precioAntes = precioAntes;
        this.precioAhora = precioAhora;
        this.etiqueta = etiqueta;
        this.imagenUrl = imagenUrl;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Double getPrecioAntes() {
        return precioAntes;
    }

    public void setPrecioAntes(Double precioAntes) {
        this.precioAntes = precioAntes;
    }

    public Double getPrecioAhora() {
        return precioAhora;
    }

    public void setPrecioAhora(Double precioAhora) {
        this.precioAhora = precioAhora;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public void setEtiqueta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }
}
