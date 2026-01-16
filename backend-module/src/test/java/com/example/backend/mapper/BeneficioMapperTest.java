package com.example.backend.mapper;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.entity.Beneficio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class BeneficioMapperTest {

    private final BeneficioMapper mapper = new BeneficioMapper();

    @Test
    @DisplayName("Should map Entity to DTO correctly")
    void testToDTO() {
        // 1. Prepare Data
        final Beneficio entity = new Beneficio(1L, "Gym Pass", "Access to gym", new BigDecimal("100.00"), true);

        // 2. Execute
        final BeneficioDTO dto = mapper.toDTO(entity);

        // 3. Verify
        assertNotNull(dto);
        assertEquals(entity.getId(), dto.getId());
        assertEquals(entity.getNome(), dto.getNome());
        assertEquals(entity.getDescricao(), dto.getDescricao());
        assertEquals(entity.getValor(), dto.getValor());
        assertEquals(entity.getAtivo(), dto.getAtivo());
    }

    @Test
    @DisplayName("Should return null when mapping null Entity to DTO")
    void testToDTONull() {
        assertNull(mapper.toDTO(null));
    }

    @Test
    @DisplayName("Should map DTO to Entity correctly")
    void testToEntity() {
        // 1. Prepare Data
        final BeneficioDTO dto = new BeneficioDTO(1L, "Health Plan", "Full coverage", new BigDecimal("500.00"), true);

        // 2. Execute
        final Beneficio entity = mapper.toEntity(dto);

        // 3. Verify
        assertNotNull(entity);
        assertEquals(dto.getId(), entity.getId());
        assertEquals(dto.getNome(), entity.getNome());
        assertEquals(dto.getDescricao(), entity.getDescricao());
        assertEquals(dto.getValor(), entity.getValor());
        assertEquals(dto.getAtivo(), entity.getAtivo());
    }

    @Test
    @DisplayName("Should return null when mapping null DTO to Entity")
    void testToEntityNull() {
        assertNull(mapper.toEntity(null));
    }
}