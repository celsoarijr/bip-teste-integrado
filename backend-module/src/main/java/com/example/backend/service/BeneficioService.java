package com.example.backend.service;

import com.example.backend.dto.BeneficioDTO;

import java.math.BigDecimal;
import java.util.List;

public interface BeneficioService {
    // Core CRUD with Filtering
    List<BeneficioDTO> findAll(String nome, String descricao, BigDecimal valor, Boolean ativo);

    BeneficioDTO findById(Long id);

    BeneficioDTO save(BeneficioDTO dto);

    BeneficioDTO update(Long id, BeneficioDTO dto);

    void delete(Long id);

    // JPA Showcase Methods
    List<BeneficioDTO> searchNative(String term);
}