package org.prueba.resource;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.prueba.dto.CarritoItemRequest;
import org.prueba.dto.CarritoResponse;
import org.prueba.service.CarritoService;

@Path("/carrito")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CarritoResource {

    @Inject
    CarritoService carritoService;

    /**
     * Obtener carrito del usuario
     */
    @GET
    public Response obtenerCarrito(@QueryParam("usuarioId") Long usuarioId) {
        try {
            CarritoResponse carrito = carritoService.obtenerCarrito(usuarioId);
            return Response.ok(carrito).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    /**
     * Agregar producto al carrito
     */
    @POST
    @Path("/agregar")
    public Response agregarAlCarrito(@QueryParam("usuarioId") Long usuarioId, 
                                   @Valid CarritoItemRequest request) {
        try {
            CarritoResponse carrito = carritoService.agregarAlCarrito(usuarioId, request);
            return Response.ok(carrito).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Error interno del servidor\"}")
                    .build();
        }
    }

    /**
     * Actualizar cantidad de un item en el carrito
     */
    @PUT
    @Path("/actualizar")
    public Response actualizarCantidad(@QueryParam("usuarioId") Long usuarioId,
                                     @QueryParam("productoId") Long productoId,
                                     @QueryParam("cantidad") Integer cantidad) {
        try {
            CarritoResponse carrito = carritoService.actualizarCantidad(usuarioId, productoId, cantidad);
            return Response.ok(carrito).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Error interno del servidor\"}")
                    .build();
        }
    }

    /**
     * Eliminar item del carrito
     */
    @DELETE
    @Path("/eliminar")
    public Response eliminarDelCarrito(@QueryParam("usuarioId") Long usuarioId,
                                     @QueryParam("productoId") Long productoId) {
        try {
            CarritoResponse carrito = carritoService.eliminarDelCarrito(usuarioId, productoId);
            return Response.ok(carrito).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Error interno del servidor\"}")
                    .build();
        }
    }

    /**
     * Limpiar carrito completo
     */
    @DELETE
    @Path("/limpiar")
    public Response limpiarCarrito(@QueryParam("usuarioId") Long usuarioId) {
        try {
            CarritoResponse carrito = carritoService.limpiarCarrito(usuarioId);
            return Response.ok(carrito).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Error interno del servidor\"}")
                    .build();
        }
    }

    /**
     * Verificar disponibilidad de todos los items del carrito
     */
    @GET
    @Path("/verificar-disponibilidad")
    public Response verificarDisponibilidad(@QueryParam("usuarioId") Long usuarioId) {
        try {
            boolean disponible = carritoService.verificarDisponibilidadCarrito(usuarioId);
            return Response.ok("{\"disponible\": " + disponible + "}").build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Error interno del servidor\"}")
                    .build();
        }
    }

    /**
     * Obtener total de items en el carrito
     */
    @GET
    @Path("/total-items")
    public Response obtenerTotalItems(@QueryParam("usuarioId") Long usuarioId) {
        try {
            int totalItems = carritoService.obtenerTotalItems(usuarioId);
            return Response.ok("{\"totalItems\": " + totalItems + "}").build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Error interno del servidor\"}")
                    .build();
        }
    }
}
