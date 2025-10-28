package org.prueba.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class CarritoItemRequest {
    
    @NotNull(message = "El ID del producto es obligatorio")
    public Long productoId;
    
    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser mayor a 0")
    public Integer cantidad;
}
