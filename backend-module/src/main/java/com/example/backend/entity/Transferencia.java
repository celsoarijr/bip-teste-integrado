package com.example.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "TRANSFERENCIA")
@Data // Generates Getters, Setters, toString, equals, hashCode
@NoArgsConstructor // Generates empty constructor
@AllArgsConstructor
public class Transferencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(nullable = false)
    private BigDecimal valor;

    // We store the relationship to know WHO sent/received
    @ManyToOne
    @JoinColumn(name = "origem_id", nullable = false)
    private Beneficio origem;

    @ManyToOne
    @JoinColumn(name = "destino_id", nullable = false)
    private Beneficio destino;

}