package org.prueba.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "ordenes")
public class Orden extends PanacheEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    @NotNull(message = "El usuario es obligatorio")
    public Usuario usuario;
    
    @NotBlank(message = "El número de orden es obligatorio")
    @Column(name = "numero_orden", unique = true, nullable = false, length = 50)
    public String numeroOrden;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public EstadoOrden estado = EstadoOrden.PENDIENTE;
    
    @NotNull(message = "El total es obligatorio")
    @DecimalMin(value = "0.01", message = "El total debe ser mayor a 0")
    @Column(nullable = false, precision = 10, scale = 2)
    public BigDecimal total;
    
    @NotBlank(message = "La dirección de envío es obligatoria")
    @Column(name = "direccion_envio", columnDefinition = "TEXT", nullable = false)
    public String direccionEnvio;
    
    @NotBlank(message = "El método de pago es obligatorio")
    @Column(name = "metodo_pago", nullable = false, length = 50)
    public String metodoPago;
    
    @Column(name = "fecha_creacion", nullable = false)
    public LocalDateTime fechaCreacion = LocalDateTime.now();
    
    @Column(name = "fecha_actualizacion")
    public LocalDateTime fechaActualizacion;
    
    // Relaciones
    @OneToMany(mappedBy = "orden", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    public List<OrdenItem> ordenItems;
    
    @PrePersist
    public void prePersist() {
        if (numeroOrden == null) {
            numeroOrden = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
    }
    
    @PreUpdate
    public void preUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    // Métodos de utilidad
    public boolean puedeCancelar() {
        return estado == EstadoOrden.PENDIENTE || estado == EstadoOrden.CONFIRMADA;
    }
    
    public void cancelar() {
        if (puedeCancelar()) {
            this.estado = EstadoOrden.CANCELADA;
            // Devolver stock
            for (OrdenItem item : ordenItems) {
                item.producto.aumentarStock(item.cantidad);
            }
        } else {
            throw new IllegalStateException("No se puede cancelar la orden en estado: " + estado);
        }
    }
    
    public void confirmar() {
        if (estado == EstadoOrden.PENDIENTE) {
            this.estado = EstadoOrden.CONFIRMADA;
        } else {
            throw new IllegalStateException("Solo se pueden confirmar órdenes pendientes");
        }
    }
    
    public void enviar() {
        if (estado == EstadoOrden.CONFIRMADA) {
            this.estado = EstadoOrden.ENVIADA;
        } else {
            throw new IllegalStateException("Solo se pueden enviar órdenes confirmadas");
        }
    }
    
    public void entregar() {
        if (estado == EstadoOrden.ENVIADA) {
            this.estado = EstadoOrden.ENTREGADA;
        } else {
            throw new IllegalStateException("Solo se pueden entregar órdenes enviadas");
        }
    }
    
    public enum EstadoOrden {
        PENDIENTE, CONFIRMADA, ENVIADA, ENTREGADA, CANCELADA
    }
}
