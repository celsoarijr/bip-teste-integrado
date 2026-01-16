package com.example.backend.mapper;

import com.example.backend.dto.TransferenciaDTO;
import com.example.backend.entity.Transferencia;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class TransferenciaMapper {

    @Autowired
    private BeneficioMapper beneficioMapper;

    public TransferenciaDTO toDTO(final Transferencia entity) {
        if (entity == null) return null;

        return new TransferenciaDTO(
                entity.getId(),
                entity.getDataHora(),
                entity.getValor(),
                beneficioMapper.toDTO(entity.getOrigem()),
                beneficioMapper.toDTO(entity.getDestino())
        );
    }

    public Transferencia toEntity(final TransferenciaDTO dto) {
        if (dto == null) return null;

        final Transferencia entity = new Transferencia();
        entity.setId(dto.getId());
        entity.setDataHora(dto.getDataHora());
        entity.setValor(dto.getValor());
        entity.setOrigem(beneficioMapper.toEntity(dto.getOrigem()));
        entity.setDestino(beneficioMapper.toEntity(dto.getDestino()));
        return entity;
    }
}