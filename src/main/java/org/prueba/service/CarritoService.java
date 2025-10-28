package org.prueba.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.prueba.dto.CarritoItemRequest;
import org.prueba.dto.CarritoResponse;
import org.prueba.entity.CarritoItem;
import org.prueba.entity.Producto;
import org.prueba.entity.Usuario;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class CarritoService {

    @Inject
    ProductoService productoService;

    /**
     * Obtener carrito de un usuario
     */
    public CarritoResponse obtenerCarrito(Long usuarioId) {
        List<CarritoItem> items = CarritoItem.find("usuario.id", usuarioId).list();
        
        CarritoResponse response = new CarritoResponse();
        response.usuarioId = usuarioId;
        response.items = items.stream()
                .map(this::mapToItemResponse)
                .collect(java.util.stream.Collectors.toList());
        
        // Calcular totales
        response.subtotal = items.stream()
                .map(item -> item.producto.precio.multiply(BigDecimal.valueOf(item.cantidad)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        response.totalItems = items.stream()
                .mapToInt(item -> item.cantidad)
                .sum();
        
        return response;
    }

    /**
     * Agregar producto al carrito
     */
    @Transactional
    public CarritoResponse agregarAlCarrito(Long usuarioId, CarritoItemRequest request) {
        // Verificar que el producto existe y tiene stock
        Optional<Producto> productoOpt = productoService.obtenerProductoPorId(request.productoId)
                .map(response -> {
                    Producto p = new Producto();
                    p.id = response.id;
                    p.nombre = response.nombre;
                    p.precio = response.precio;
                    p.stock = response.stock;
                    p.activo = response.activo;
                    return p;
                });
        
        if (productoOpt.isEmpty()) {
            throw new IllegalArgumentException("Producto no encontrado");
        }
        
        Producto producto = productoOpt.get();
        if (!producto.activo) {
            throw new IllegalArgumentException("Producto no disponible");
        }
        
        if (producto.stock < request.cantidad) {
            throw new IllegalArgumentException("Stock insuficiente");
        }
        
        // Buscar si ya existe el item en el carrito
        CarritoItem itemExistente = CarritoItem.find("usuario.id = ?1 and producto.id = ?2", 
                usuarioId, request.productoId).firstResult();
        
        if (itemExistente != null) {
            // Actualizar cantidad - calcular diferencia
            int cantidadAnterior = itemExistente.cantidad;
            int nuevaCantidad = itemExistente.cantidad + request.cantidad;
            int diferenciaCantidad = nuevaCantidad - cantidadAnterior;
            
            if (diferenciaCantidad > producto.stock) {
                throw new IllegalArgumentException("Stock insuficiente para la cantidad solicitada");
            }
            
            // Reducir stock por la diferencia
            producto.stock -= diferenciaCantidad;
            itemExistente.cantidad = nuevaCantidad;
        } else {
            // Crear nuevo item
            CarritoItem nuevoItem = new CarritoItem();
            Usuario usuario = Usuario.findById(usuarioId);
            if (usuario == null) {
                throw new IllegalArgumentException("Usuario no encontrado");
            }
            
            // Reducir stock inmediatamente
            producto.stock -= request.cantidad;
            
            nuevoItem.usuario = usuario;
            nuevoItem.producto = producto;
            nuevoItem.cantidad = request.cantidad;
            nuevoItem.persist();
        }
        
        return obtenerCarrito(usuarioId);
    }

    /**
     * Actualizar cantidad de un item en el carrito
     */
    @Transactional
    public CarritoResponse actualizarCantidad(Long usuarioId, Long productoId, Integer nuevaCantidad) {
        CarritoItem item = CarritoItem.find("usuario.id = ?1 and producto.id = ?2", 
                usuarioId, productoId).firstResult();
        
        if (item == null) {
            throw new IllegalArgumentException("Item no encontrado en el carrito");
        }
        
        if (nuevaCantidad <= 0) {
            // Eliminar item del carrito - restaurar stock
            item.producto.stock += item.cantidad;
            item.delete();
        } else {
            // Calcular diferencia de cantidad
            int cantidadAnterior = item.cantidad;
            int diferencia = nuevaCantidad - cantidadAnterior;
            
            // Verificar si hay stock suficiente para la diferencia
            if (diferencia > item.producto.stock) {
                throw new IllegalArgumentException("Stock insuficiente para la cantidad solicitada");
            }
            
            // Actualizar stock y cantidad
            item.producto.stock -= diferencia;
            item.cantidad = nuevaCantidad;
        }
        
        return obtenerCarrito(usuarioId);
    }

    /**
     * Eliminar item del carrito
     */
    @Transactional
    public CarritoResponse eliminarDelCarrito(Long usuarioId, Long productoId) {
        CarritoItem item = CarritoItem.find("usuario.id = ?1 and producto.id = ?2", 
                usuarioId, productoId).firstResult();
        
        if (item != null) {
            // Restaurar stock antes de eliminar
            item.producto.stock += item.cantidad;
            item.delete();
        }
        
        return obtenerCarrito(usuarioId);
    }

    /**
     * Limpiar carrito completo
     */
    @Transactional
    public CarritoResponse limpiarCarrito(Long usuarioId) {
        List<CarritoItem> items = CarritoItem.find("usuario.id", usuarioId).list();
        
        // Restaurar stock de todos los items antes de eliminar
        for (CarritoItem item : items) {
            item.producto.stock += item.cantidad;
        }
        
        CarritoItem.delete("usuario.id", usuarioId);
        return obtenerCarrito(usuarioId);
    }

    /**
     * Verificar disponibilidad de todos los items del carrito
     */
    public boolean verificarDisponibilidadCarrito(Long usuarioId) {
        List<CarritoItem> items = CarritoItem.find("usuario.id", usuarioId).list();
        
        return items.stream()
                .allMatch(item -> item.producto.activo && item.producto.stock >= item.cantidad);
    }

    /**
     * Obtener total de items en el carrito
     */
    public int obtenerTotalItems(Long usuarioId) {
        List<CarritoItem> items = CarritoItem.find("usuario.id", usuarioId).list();
        return items.stream()
                .mapToInt(item -> item.cantidad)
                .sum();
    }

    /**
     * Mapear CarritoItem a CarritoItemResponse
     */
    private org.prueba.dto.CarritoItemResponse mapToItemResponse(CarritoItem item) {
        org.prueba.dto.CarritoItemResponse response = new org.prueba.dto.CarritoItemResponse();
        response.id = item.id;
        response.productoId = item.producto.id;
        response.nombreProducto = item.producto.nombre;
        response.precioUnitario = item.producto.precio;
        response.cantidad = item.cantidad;
        response.subtotal = item.producto.precio.multiply(BigDecimal.valueOf(item.cantidad));
        response.fechaAgregado = item.fechaAgregado;
        return response;
    }
}
