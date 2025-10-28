package org.prueba.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ProductoResponse {
    
    public Long id;
    public String nombre;
    public String descripcion;
    public BigDecimal precio;
    public Integer stock;
    public String categoria;
    public String imagenUrl;
    public Boolean activo;
    public LocalDateTime fechaCreacion;
    public LocalDateTime fechaActualizacion;
}
