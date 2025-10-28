package org.prueba.resource;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.prueba.dto.AuthResponse;
import org.prueba.dto.LoginRequest;
import org.prueba.dto.RegisterRequest;
import org.prueba.service.AuthService;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {
    
    @Inject
    AuthService authService;
    
    @POST
    @Path("/login")
    public Response login(@Valid LoginRequest request) {
        AuthResponse response = authService.login(request);
        
        if (response.success) {
            return Response.ok(response).build();
        } else {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(response)
                    .build();
        }
    }
    
    @POST
    @Path("/register")
    public Response register(@Valid RegisterRequest request) {
        AuthResponse response = authService.registrar(request);
        
        if (response.success) {
            return Response.status(Response.Status.CREATED)
                    .entity(response)
                    .build();
        } else {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(response)
                    .build();
        }
    }
    
    @GET
    @Path("/check-email/{email}")
    public Response checkEmail(@PathParam("email") String email) {
        boolean exists = authService.buscarUsuarioPorEmail(email).isPresent();
        return Response.ok()
                .entity("{\"exists\": " + exists + "}")
                .build();
    }
    
    @GET
    @Path("/check-username/{username}")
    public Response checkUsername(@PathParam("username") String username) {
        boolean exists = org.prueba.entity.Usuario.find("username", username).firstResult() != null;
        return Response.ok()
                .entity("{\"exists\": " + exists + "}")
                .build();
    }
}
