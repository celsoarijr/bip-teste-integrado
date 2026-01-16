package com.example.backend.service;

import com.example.backend.dto.TransferenciaDTO;
import com.example.backend.entity.Beneficio;
import com.example.backend.entity.Transferencia;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.mapper.TransferenciaMapper;
import com.example.backend.repository.BeneficioRepository;
import com.example.backend.repository.TransferenciaRepository;
import com.example.backend.service.impl.TransferenciaServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferenciaServiceTest {

    @Mock
    private TransferenciaRepository repository;

    @Mock
    private BeneficioRepository beneficioRepository;

    @Mock
    private TransferenciaMapper mapper;

    @InjectMocks
    private TransferenciaServiceImpl service;

    @Test
    @DisplayName("Should return all transferencias")
    void testFindAll() {
        // 1. Prepare Data
        final Beneficio origem = new Beneficio(1L, "Origem", "Desc", new BigDecimal("100.00"), true);
        final Beneficio destino = new Beneficio(2L, "Destino", "Desc", new BigDecimal("100.00"), true);

        final Transferencia t1 = new Transferencia(1L, LocalDateTime.now(), new BigDecimal("10.00"), origem, destino);
        final Transferencia t2 = new Transferencia(2L, LocalDateTime.now(), new BigDecimal("20.00"), origem, destino);

        // 2. Mock Behavior
        when(repository.findAll()).thenReturn(Arrays.asList(t1, t2));

        when(mapper.toDTO(any(Transferencia.class))).thenAnswer(invocation -> {
            final Transferencia entity = invocation.getArgument(0);
            final TransferenciaDTO dto = new TransferenciaDTO();
            dto.setId(entity.getId());
            dto.setValor(entity.getValor());
            return dto;
        });

        // 3. Execute
        final List<TransferenciaDTO> result = service.findAll();

        // 4. Verify
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(repository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should perform transfer successfully")
    void testRealizarTransferenciaSuccess() {
        // 1. Prepare Data
        final Long origemId = 1L;
        final Long destinoId = 2L;
        final BigDecimal valorTransferencia = new BigDecimal("50.00");

        final Beneficio origem = new Beneficio(origemId, "Origem", "Desc", new BigDecimal("100.00"), true);
        final Beneficio destino = new Beneficio(destinoId, "Destino", "Desc", new BigDecimal("50.00"), true);

        // 2. Mock Behavior
        when(beneficioRepository.findById(origemId)).thenReturn(Optional.of(origem));
        when(beneficioRepository.findById(destinoId)).thenReturn(Optional.of(destino));

        // Mock saving the transfer history
        when(repository.save(any(Transferencia.class))).thenAnswer(invocation -> {
            final Transferencia t = invocation.getArgument(0);
            t.setId(100L); // Simulate DB ID generation
            return t;
        });

        // Mock Mapper
        when(mapper.toDTO(any(Transferencia.class))).thenAnswer(invocation -> {
            final Transferencia t = invocation.getArgument(0);
            final TransferenciaDTO dto = new TransferenciaDTO();
            dto.setId(t.getId());
            dto.setValor(t.getValor());
            return dto;
        });

        // 3. Execute
        final TransferenciaDTO result = service.realizarTransferencia(origemId, destinoId, valorTransferencia);

        // 4. Verify
        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals(valorTransferencia, result.getValor());

        // Verify Balances Updated
        assertEquals(new BigDecimal("50.00"), origem.getValor()); // 100 - 50
        assertEquals(new BigDecimal("100.00"), destino.getValor()); // 50 + 50

        // Verify Interactions
        verify(beneficioRepository, times(1)).save(origem);
        verify(beneficioRepository, times(1)).save(destino);
        verify(repository, times(1)).save(any(Transferencia.class));
    }

    @Test
    @DisplayName("Should throw exception when value is invalid (Zero or Negative)")
    void testRealizarTransferenciaInvalidValue() {
        assertThrows(IllegalArgumentException.class, () ->
                service.realizarTransferencia(1L, 2L, BigDecimal.ZERO)
        );

        assertThrows(IllegalArgumentException.class, () ->
                service.realizarTransferencia(1L, 2L, new BigDecimal("-10.00"))
        );

        assertThrows(IllegalArgumentException.class, () ->
                service.realizarTransferencia(1L, 2L, null)
        );
    }

    @Test
    @DisplayName("Should throw exception when origin and destination are the same")
    void testRealizarTransferenciaSameAccount() {
        assertThrows(IllegalArgumentException.class, () ->
                service.realizarTransferencia(1L, 1L, new BigDecimal("10.00"))
        );
    }

    @Test
    @DisplayName("Should throw exception when origin account not found")
    void testRealizarTransferenciaOrigemNotFound() {
        when(beneficioRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                service.realizarTransferencia(1L, 2L, new BigDecimal("10.00"))
        );
    }

    @Test
    @DisplayName("Should throw exception when destination account not found")
    void testRealizarTransferenciaDestinoNotFound() {
        final Beneficio origem = new Beneficio(1L, "Origem", "Desc", new BigDecimal("100.00"), true);
        when(beneficioRepository.findById(1L)).thenReturn(Optional.of(origem));
        when(beneficioRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                service.realizarTransferencia(1L, 2L, new BigDecimal("10.00"))
        );
    }

    @Test
    @DisplayName("Should throw exception when balance is insufficient")
    void testRealizarTransferenciaInsufficientBalance() {
        // 1. Prepare Data (Balance 10, Transfer 50)
        final Beneficio origem = new Beneficio(1L, "Origem", "Desc", new BigDecimal("10.00"), true);
        final Beneficio destino = new Beneficio(2L, "Destino", "Desc", new BigDecimal("50.00"), true);

        when(beneficioRepository.findById(1L)).thenReturn(Optional.of(origem));
        when(beneficioRepository.findById(2L)).thenReturn(Optional.of(destino));

        // 2. Execute & Verify
        final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.realizarTransferencia(1L, 2L, new BigDecimal("50.00"))
        );

        assertEquals("Saldo insuficiente para realizar a transferência.", ex.getMessage());

        // Ensure no saves happened
        verify(beneficioRepository, never()).save(any());
        verify(repository, never()).save(any());
    }
}