package org.prueba.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "carrito_items")
public class CarritoItem extends PanacheEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    @NotNull(message = "El usuario es obligatorio")
    public Usuario usuario;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    @NotNull(message = "El producto es obligatorio")
    public Producto producto;
    
    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    @Column(nullable = false)
    public Integer cantidad = 1;
    
    @Column(name = "fecha_agregado", nullable = false)
    public LocalDateTime fechaAgregado = LocalDateTime.now();
    
    // Métodos de utilidad
    public BigDecimal getSubtotal() {
        return producto.precio.multiply(BigDecimal.valueOf(cantidad));
    }
    
    public boolean tieneStockDisponible() {
        return producto.tieneStockSuficiente(cantidad);
    }
}
