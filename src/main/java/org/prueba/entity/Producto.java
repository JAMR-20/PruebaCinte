package org.prueba.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "productos")
public class Producto extends PanacheEntity {
    
    @NotBlank(message = "El nombre del producto es obligatorio")
    @Column(nullable = false, length = 200)
    public String nombre;
    
    @Column(columnDefinition = "TEXT")
    public String descripcion;
    
    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
    @Column(nullable = false, precision = 10, scale = 2)
    public BigDecimal precio;
    
    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    @Column(nullable = false)
    public Integer stock = 0;
    
    @Column(length = 100)
    public String categoria;
    
    @Column(name = "imagen_url", length = 500)
    public String imagenUrl;
    
    @Column(nullable = false)
    public Boolean activo = true;
    
    @Column(name = "fecha_creacion", nullable = false)
    public LocalDateTime fechaCreacion = LocalDateTime.now();
    
    @Column(name = "fecha_actualizacion")
    public LocalDateTime fechaActualizacion;
    
    // Relaciones
    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    public List<CarritoItem> carritoItems;
    
    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    public List<OrdenItem> ordenItems;
    
    @PreUpdate
    public void preUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    // Métodos de utilidad
    public boolean tieneStock() {
        return stock > 0;
    }
    
    public boolean tieneStockSuficiente(int cantidad) {
        return stock >= cantidad;
    }
    
    public void reducirStock(int cantidad) {
        if (tieneStockSuficiente(cantidad)) {
            this.stock -= cantidad;
        } else {
            throw new IllegalArgumentException("Stock insuficiente");
        }
    }
    
    public void aumentarStock(int cantidad) {
        this.stock += cantidad;
    }
}
