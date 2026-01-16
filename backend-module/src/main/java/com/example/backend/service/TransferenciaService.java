package com.example.backend.service;

import com.example.backend.dto.TransferenciaDTO;

import java.math.BigDecimal;
import java.util.List;

public interface TransferenciaService {
    List<TransferenciaDTO> findAll();

    TransferenciaDTO realizarTransferencia(Long origemId, Long destinoId, BigDecimal valor);
}