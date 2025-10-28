package org.prueba.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.prueba.entity.Producto;
import org.prueba.dto.ProductoRequest;
import org.prueba.dto.ProductoResponse;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@ApplicationScoped
public class ProductoService {

    /**
     * Obtener todos los productos activos
     */
    public List<ProductoResponse> obtenerTodosLosProductos() {
        return Producto.list("activo", true)
                .stream()
                .map(producto -> mapToResponse((Producto) producto))
                .collect(Collectors.toList());
    }

    /**
     * Obtener productos por categoría
     */
    public List<ProductoResponse> obtenerProductosPorCategoria(String categoria) {
        return Producto.list("categoria = ?1 and activo = ?2", categoria, true)
                .stream()
                .map(producto -> mapToResponse((Producto) producto))
                .collect(Collectors.toList());
    }

    /**
     * Buscar productos por nombre
     */
    public List<ProductoResponse> buscarProductos(String termino) {
        return Producto.find("nombre like ?1 and activo = ?2", 
                "%" + termino + "%", true)
                .stream()
                .map(producto -> mapToResponse((Producto) producto))
                .collect(Collectors.toList());
    }

    /**
     * Obtener producto por ID
     */
    public Optional<ProductoResponse> obtenerProductoPorId(Long id) {
        return Producto.findByIdOptional(id)
                .map(producto -> mapToResponse((Producto) producto));
    }

    /**
     * Crear nuevo producto (solo ADMIN)
     */
    @Transactional
    public ProductoResponse crearProducto(ProductoRequest request) {
        Producto producto = new Producto();
        producto.nombre = request.nombre;
        producto.descripcion = request.descripcion;
        producto.precio = request.precio;
        producto.stock = request.stock;
        producto.categoria = request.categoria;
        producto.imagenUrl = request.imagenUrl;
        producto.activo = true;
        
        producto.persist();
        
        return mapToResponse(producto);
    }

    /**
     * Actualizar producto existente (solo ADMIN)
     */
    @Transactional
    public Optional<ProductoResponse> actualizarProducto(Long id, ProductoRequest request) {
        return Producto.findByIdOptional(id)
                .map(producto -> {
                    Producto p = (Producto) producto;
                    p.nombre = request.nombre;
                    p.descripcion = request.descripcion;
                    p.precio = request.precio;
                    p.stock = request.stock;
                    p.categoria = request.categoria;
                    p.imagenUrl = request.imagenUrl;
                    
                    return mapToResponse(p);
                });
    }

    /**
     * Desactivar producto (soft delete) (solo ADMIN)
     */
    @Transactional
    public boolean desactivarProducto(Long id) {
        return Producto.findByIdOptional(id)
                .map(producto -> {
                    Producto p = (Producto) producto;
                    p.activo = false;
                    return true;
                })
                .orElse(false);
    }

    /**
     * Verificar disponibilidad de stock
     */
    public boolean verificarStockDisponible(Long productoId, int cantidadSolicitada) {
        return Producto.findByIdOptional(productoId)
                .map(producto -> {
                    Producto p = (Producto) producto;
                    return p.activo && p.stock >= cantidadSolicitada;
                })
                .orElse(false);
    }

    /**
     * Reducir stock después de una compra
     */
    @Transactional
    public boolean reducirStock(Long productoId, int cantidad) {
        return Producto.findByIdOptional(productoId)
                .map(producto -> {
                    Producto p = (Producto) producto;
                    if (p.stock >= cantidad) {
                        p.stock -= cantidad;
                        return true;
                    }
                    return false;
                })
                .orElse(false);
    }

    /**
     * Restaurar stock (para cancelaciones)
     */
    @Transactional
    public boolean restaurarStock(Long productoId, int cantidad) {
        return Producto.findByIdOptional(productoId)
                .map(producto -> {
                    Producto p = (Producto) producto;
                    p.stock += cantidad;
                    return true;
                })
                .orElse(false);
    }

    /**
     * Obtener categorías disponibles
     */
    public List<String> obtenerCategorias() {
        List<Producto> productos = Producto.list("activo", true);
        return productos.stream()
                .map(producto -> producto.categoria)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * Mapear entidad a DTO de respuesta
     */
    private ProductoResponse mapToResponse(Producto producto) {
        ProductoResponse response = new ProductoResponse();
        response.id = producto.id;
        response.nombre = producto.nombre;
        response.descripcion = producto.descripcion;
        response.precio = producto.precio;
        response.stock = producto.stock;
        response.categoria = producto.categoria;
        response.imagenUrl = producto.imagenUrl;
        response.activo = producto.activo;
        response.fechaCreacion = producto.fechaCreacion;
        response.fechaActualizacion = producto.fechaActualizacion;
        return response;
    }
}
