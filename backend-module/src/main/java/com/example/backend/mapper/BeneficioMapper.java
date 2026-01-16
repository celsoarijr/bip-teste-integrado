package com.example.backend.mapper;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.entity.Beneficio;
import org.springframework.stereotype.Component;

@Component
public class BeneficioMapper {

    public BeneficioDTO toDTO(final Beneficio entity) {
        if (entity == null) return null;
        return new BeneficioDTO(
                entity.getId(),
                entity.getNome(),
                entity.getDescricao(),
                entity.getValor(),
                entity.getAtivo()
        );
    }

    public Beneficio toEntity(final BeneficioDTO dto) {
        if (dto == null) return null;
        return new Beneficio(
                dto.getId(),
                dto.getNome(),
                dto.getDescricao(),
                dto.getValor(),
                dto.getAtivo()
        );
    }
}