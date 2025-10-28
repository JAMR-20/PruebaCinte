package org.prueba.dto;

public class AuthResponse {
    
    public boolean success;
    public String message;
    public UsuarioInfo usuario;
    
    public AuthResponse() {}
    
    public AuthResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
    
    public AuthResponse(boolean success, String message, UsuarioInfo usuario) {
        this.success = success;
        this.message = message;
        this.usuario = usuario;
    }
    
    public static class UsuarioInfo {
        public Long id;
        public String username;
        public String email;
        public String nombre;
        public String apellido;
        public String rol;
        
        public UsuarioInfo() {}
        
        public UsuarioInfo(Long id, String username, String email, String nombre, String apellido, String rol) {
            this.id = id;
            this.username = username;
            this.email = email;
            this.nombre = nombre;
            this.apellido = apellido;
            this.rol = rol;
        }
    }
}
