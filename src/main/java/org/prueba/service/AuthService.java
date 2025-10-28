package org.prueba.service;

import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.prueba.dto.AuthResponse;
import org.prueba.dto.LoginRequest;
import org.prueba.dto.RegisterRequest;
import org.prueba.entity.Usuario;

import java.util.Optional;

@ApplicationScoped
public class AuthService {
    
    @Transactional
    public AuthResponse registrar(RegisterRequest request) {
        // Verificar si el email ya existe
        if (Usuario.find("email", request.email).firstResult() != null) {
            return new AuthResponse(false, "El email ya está registrado");
        }
        
        // Verificar si el username ya existe
        if (Usuario.find("username", request.username).firstResult() != null) {
            return new AuthResponse(false, "El nombre de usuario ya está en uso");
        }
        
        // Crear nuevo usuario
        Usuario usuario = new Usuario();
        usuario.username = request.username;
        usuario.email = request.email;
        usuario.passwordHash = BcryptUtil.bcryptHash(request.password);
        usuario.nombre = request.nombre;
        usuario.apellido = request.apellido;
        usuario.telefono = request.telefono;
        usuario.direccion = request.direccion;
        usuario.rol = Usuario.Rol.CLIENTE;
        usuario.activo = true;
        
        usuario.persist();
        
        return new AuthResponse(true, "Usuario registrado exitosamente", 
            new AuthResponse.UsuarioInfo(
                usuario.id, 
                usuario.username, 
                usuario.email, 
                usuario.nombre, 
                usuario.apellido, 
                usuario.rol.name()
            ));
    }
    
    public AuthResponse login(LoginRequest request) {
        // Buscar usuario por email
        Usuario usuario = Usuario.find("email", request.email).firstResult();
        
        if (usuario == null) {
            return new AuthResponse(false, "Credenciales inválidas");
        }
        
        if (!usuario.activo) {
            return new AuthResponse(false, "Usuario desactivado");
        }
        
        // Verificar contraseña
        if (!BcryptUtil.matches(request.password, usuario.passwordHash)) {
            return new AuthResponse(false, "Credenciales inválidas");
        }
        
        return new AuthResponse(true, "Login exitoso", 
            new AuthResponse.UsuarioInfo(
                usuario.id, 
                usuario.username, 
                usuario.email, 
                usuario.nombre, 
                usuario.apellido, 
                usuario.rol.name()
            ));
    }
    
    public Optional<Usuario> buscarUsuarioPorEmail(String email) {
        Usuario usuario = Usuario.find("email", email).firstResult();
        return Optional.ofNullable(usuario);
    }
    
    public Optional<Usuario> buscarUsuarioPorId(Long id) {
        Usuario usuario = Usuario.findById(id);
        return Optional.ofNullable(usuario);
    }
}
