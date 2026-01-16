package com.example.backend.mapper;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.dto.TransferenciaDTO;
import com.example.backend.entity.Beneficio;
import com.example.backend.entity.Transferencia;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferenciaMapperTest {

    @Mock
    private BeneficioMapper beneficioMapper;

    @InjectMocks
    private TransferenciaMapper mapper;

    @Test
    @DisplayName("Should map Entity to DTO correctly")
    void testToDTO() {
        // 1. Prepare Data
        final Beneficio origemEntity = new Beneficio();
        origemEntity.setId(1L);
        final Beneficio destinoEntity = new Beneficio();
        destinoEntity.setId(2L);

        final Transferencia entity = new Transferencia();
        entity.setId(100L);
        entity.setValor(new BigDecimal("50.00"));
        entity.setDataHora(LocalDateTime.now());
        entity.setOrigem(origemEntity);
        entity.setDestino(destinoEntity);

        final BeneficioDTO origemDTO = new BeneficioDTO();
        origemDTO.setId(1L);
        final BeneficioDTO destinoDTO = new BeneficioDTO();
        destinoDTO.setId(2L);

        // 2. Mock Dependencies
        when(beneficioMapper.toDTO(origemEntity)).thenReturn(origemDTO);
        when(beneficioMapper.toDTO(destinoEntity)).thenReturn(destinoDTO);

        // 3. Execute
        final TransferenciaDTO result = mapper.toDTO(entity);

        // 4. Verify
        assertNotNull(result);
        assertEquals(entity.getId(), result.getId());
        assertEquals(entity.getValor(), result.getValor());
        assertEquals(entity.getDataHora(), result.getDataHora());
        assertEquals(origemDTO, result.getOrigem());
        assertEquals(destinoDTO, result.getDestino());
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
        final BeneficioDTO origemDTO = new BeneficioDTO();
        origemDTO.setId(1L);
        final BeneficioDTO destinoDTO = new BeneficioDTO();
        destinoDTO.setId(2L);

        final TransferenciaDTO dto = new TransferenciaDTO();
        dto.setId(100L);
        dto.setValor(new BigDecimal("50.00"));
        dto.setDataHora(LocalDateTime.now());
        dto.setOrigem(origemDTO);
        dto.setDestino(destinoDTO);

        final Beneficio origemEntity = new Beneficio();
        origemEntity.setId(1L);
        final Beneficio destinoEntity = new Beneficio();
        destinoEntity.setId(2L);

        // 2. Mock Dependencies
        when(beneficioMapper.toEntity(origemDTO)).thenReturn(origemEntity);
        when(beneficioMapper.toEntity(destinoDTO)).thenReturn(destinoEntity);

        // 3. Execute
        final Transferencia result = mapper.toEntity(dto);

        // 4. Verify
        assertNotNull(result);
        assertEquals(dto.getId(), result.getId());
        assertEquals(dto.getValor(), result.getValor());
        assertEquals(dto.getDataHora(), result.getDataHora());
        assertEquals(origemEntity, result.getOrigem());
        assertEquals(destinoEntity, result.getDestino());
    }

    @Test
    @DisplayName("Should return null when mapping null DTO to Entity")
    void testToEntityNull() {
        assertNull(mapper.toEntity(null));
    }
}