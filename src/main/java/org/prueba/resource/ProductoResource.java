package org.prueba.resource;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.prueba.dto.ProductoRequest;
import org.prueba.dto.ProductoResponse;
import org.prueba.service.ProductoService;

import java.util.List;
import java.util.Optional;

@Path("/productos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductoResource {

    @Inject
    ProductoService productoService;

    /**
     * Obtener todos los productos activos
     */
    @GET
    public Response obtenerTodosLosProductos() {
        List<ProductoResponse> productos = productoService.obtenerTodosLosProductos();
        return Response.ok(productos).build();
    }

    /**
     * Obtener producto por ID
     */
    @GET
    @Path("/{id}")
    public Response obtenerProductoPorId(@PathParam("id") Long id) {
        Optional<ProductoResponse> producto = productoService.obtenerProductoPorId(id);
        
        if (producto.isPresent()) {
            return Response.ok(producto.get()).build();
        } else {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Producto no encontrado\"}")
                    .build();
        }
    }

    /**
     * Buscar productos por término
     */
    @GET
    @Path("/buscar")
    public Response buscarProductos(@QueryParam("q") String termino) {
        if (termino == null || termino.trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Término de búsqueda requerido\"}")
                    .build();
        }
        
        List<ProductoResponse> productos = productoService.buscarProductos(termino);
        return Response.ok(productos).build();
    }

    /**
     * Obtener productos por categoría
     */
    @GET
    @Path("/categoria/{categoria}")
    public Response obtenerProductosPorCategoria(@PathParam("categoria") String categoria) {
        List<ProductoResponse> productos = productoService.obtenerProductosPorCategoria(categoria);
        return Response.ok(productos).build();
    }

    /**
     * Obtener categorías disponibles
     */
    @GET
    @Path("/categorias")
    public Response obtenerCategorias() {
        List<String> categorias = productoService.obtenerCategorias();
        return Response.ok(categorias).build();
    }

    /**
     * Crear nuevo producto
     */
    @POST
    public Response crearProducto(@Valid ProductoRequest request) {
        try {
            ProductoResponse producto = productoService.crearProducto(request);
            return Response.status(Response.Status.CREATED)
                    .entity(producto)
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Error al crear el producto: " + e.getMessage() + "\"}")
                    .build();
        }
    }

    /**
     * Actualizar producto existente
     */
    @PUT
    @Path("/{id}")
    public Response actualizarProducto(@PathParam("id") Long id, @Valid ProductoRequest request) {
        Optional<ProductoResponse> producto = productoService.actualizarProducto(id, request);
        
        if (producto.isPresent()) {
            return Response.ok(producto.get()).build();
        } else {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Producto no encontrado\"}")
                    .build();
        }
    }

    /**
     * Desactivar producto
     */
    @DELETE
    @Path("/{id}")
    public Response desactivarProducto(@PathParam("id") Long id) {
        boolean eliminado = productoService.desactivarProducto(id);
        
        if (eliminado) {
            return Response.ok("{\"message\": \"Producto desactivado exitosamente\"}").build();
        } else {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Producto no encontrado\"}")
                    .build();
        }
    }

    /**
     * Verificar disponibilidad de stock
     */
    @GET
    @Path("/{id}/stock")
    public Response verificarStock(@PathParam("id") Long id, @QueryParam("cantidad") Integer cantidad) {
        if (cantidad == null || cantidad <= 0) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Cantidad debe ser mayor a 0\"}")
                    .build();
        }
        
        boolean disponible = productoService.verificarStockDisponible(id, cantidad);
        return Response.ok("{\"disponible\": " + disponible + "}").build();
    }
}
