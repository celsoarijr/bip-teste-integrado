package com.example.backend.controller;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.dto.TransferenciaDTO;
import com.example.backend.service.TransferenciaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransferenciaController.class)
class TransferenciaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransferenciaService service;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /api/v1/transferencias - Should return list of transfers")
    void testFindAll() throws Exception {
        // 1. Mock Service Response
        final BeneficioDTO origem = new BeneficioDTO(1L, "Origem", "Desc", new BigDecimal("100.00"), true);
        final BeneficioDTO destino = new BeneficioDTO(2L, "Destino", "Desc", new BigDecimal("50.00"), true);

        final TransferenciaDTO dto = new TransferenciaDTO(
                1L,
                LocalDateTime.now(),
                new BigDecimal("50.00"),
                origem,
                destino
        );

        when(service.findAll()).thenReturn(List.of(dto));

        // 2. Perform Request & Verify
        mockMvc.perform(get("/api/v1/transferencias"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].valor").value(50.00))
                .andExpect(jsonPath("$[0].origem.nome").value("Origem"));
    }

    @Test
    @DisplayName("POST /api/v1/transferencias - Should create transfer")
    void testRealizarTransferencia() throws Exception {
        // 1. Prepare Request Data (Using the inner class from Controller)
        final TransferenciaController.TransferenciaRequestDTO request = new TransferenciaController.TransferenciaRequestDTO();
        request.setOrigemId(1L);
        request.setDestinoId(2L);
        request.setValor(new BigDecimal("50.00"));

        // 2. Mock Service Response
        final BeneficioDTO origem = new BeneficioDTO(1L, "Origem", "Desc", new BigDecimal("50.00"), true); // Balance after transfer
        final BeneficioDTO destino = new BeneficioDTO(2L, "Destino", "Desc", new BigDecimal("100.00"), true);

        final TransferenciaDTO responseDTO = new TransferenciaDTO(
                10L,
                LocalDateTime.now(),
                new BigDecimal("50.00"),
                origem,
                destino
        );

        when(service.realizarTransferencia(eq(1L), eq(2L), eq(new BigDecimal("50.00"))))
                .thenReturn(responseDTO);

        // 3. Perform Request & Verify
        mockMvc.perform(post("/api/v1/transferencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.valor").value(50.00))
                .andExpect(jsonPath("$.origem.id").value(1))
                .andExpect(jsonPath("$.destino.id").value(2));
    }

    @Test
    @DisplayName("POST /api/v1/transferencias - Should return 400 Bad Request on Exception")
    void testRealizarTransferenciaError() throws Exception {
        // 1. Prepare Request Data
        final TransferenciaController.TransferenciaRequestDTO request = new TransferenciaController.TransferenciaRequestDTO();
        request.setOrigemId(1L);
        request.setDestinoId(2L);
        request.setValor(new BigDecimal("5000.00"));

        // 2. Mock Service Exception
        final String errorMessage = "Saldo insuficiente para realizar a transferência.";
        when(service.realizarTransferencia(eq(1L), eq(2L), eq(new BigDecimal("5000.00"))))
                .thenThrow(new IllegalArgumentException(errorMessage));

        // 3. Perform Request & Verify
        mockMvc.perform(post("/api/v1/transferencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(errorMessage));
    }
}