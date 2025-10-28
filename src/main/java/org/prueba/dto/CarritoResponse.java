package org.prueba.dto;

import java.math.BigDecimal;
import java.util.List;

public class CarritoResponse {
    
    public Long usuarioId;
    public List<CarritoItemResponse> items;
    public BigDecimal subtotal;
    public Integer totalItems;
}
