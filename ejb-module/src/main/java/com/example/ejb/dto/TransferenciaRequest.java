package com.example.ejb.dto;

import java.io.Serializable;
import java.math.BigDecimal;

public class TransferenciaRequest implements Serializable {
    private Long origemId;
    private Long destinoId;
    private BigDecimal valor;

    // Getters and Setters
    public Long getOrigemId() {
        return origemId;
    }

    public void setOrigemId(final Long origemId) {
        this.origemId = origemId;
    }

    public Long getDestinoId() {
        return destinoId;
    }

    public void setDestinoId(final Long destinoId) {
        this.destinoId = destinoId;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(final BigDecimal valor) {
        this.valor = valor;
    }
}