package com.example.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransferenciaDTO {
    private Long id;
    private LocalDateTime dataHora;
    private BigDecimal valor;

    // Nested DTOs allow the frontend to show details (like Name) immediately
    private BeneficioDTO origem;
    private BeneficioDTO destino;
}