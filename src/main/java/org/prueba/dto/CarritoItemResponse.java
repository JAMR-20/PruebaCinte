package org.prueba.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class CarritoItemResponse {
    
    public Long id;
    public Long productoId;
    public String nombreProducto;
    public BigDecimal precioUnitario;
    public Integer cantidad;
    public BigDecimal subtotal;
    public LocalDateTime fechaAgregado;
}
