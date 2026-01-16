package com.example.ejb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "TRANSFERENCIA")
public class Transferencia implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(nullable = false)
    private BigDecimal valor;

    @ManyToOne
    @JoinColumn(name = "origem_id", nullable = false)
    private Beneficio origem;

    @ManyToOne
    @JoinColumn(name = "destino_id", nullable = false)
    private Beneficio destino;

    // Constructors
    public Transferencia() {
    }

    public Transferencia(final LocalDateTime dataHora, final BigDecimal valor, final Beneficio origem, final Beneficio destino) {
        this.dataHora = dataHora;
        this.valor = valor;
        this.origem = origem;
        this.destino = destino;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(final LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(final BigDecimal valor) {
        this.valor = valor;
    }

    public Beneficio getOrigem() {
        return origem;
    }

    public void setOrigem(final Beneficio origem) {
        this.origem = origem;
    }

    public Beneficio getDestino() {
        return destino;
    }

    public void setDestino(final Beneficio destino) {
        this.destino = destino;
    }
}