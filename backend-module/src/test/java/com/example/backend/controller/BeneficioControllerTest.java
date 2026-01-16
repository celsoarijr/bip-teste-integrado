package com.example.backend.controller;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.service.BeneficioService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BeneficioController.class)
class BeneficioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BeneficioService service;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /api/v1/beneficios - Should return list (No filters)")
    void testFindAllNoFilters() throws Exception {
        // 1. Mock Service Response
        final BeneficioDTO dto = new BeneficioDTO(1L, "Test", "Desc", BigDecimal.TEN, true);

        // Controller calls service.findAll(null, null, null, null) when params are missing
        when(service.findAll(isNull(), isNull(), isNull(), isNull()))
                .thenReturn(List.of(dto));

        // 2. Perform Request & Verify
        mockMvc.perform(get("/api/v1/beneficios"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("Test"));
    }

    @Test
    @DisplayName("GET /api/v1/beneficios - Should return list (With filters)")
    void testFindAllWithFilters() throws Exception {
        // 1. Mock Service Response
        final BeneficioDTO dto = new BeneficioDTO(1L, "Test", "Desc", new BigDecimal("10"), true);

        // Controller passes parameters to service
        when(service.findAll(eq("Test"), eq("Desc"), eq(new BigDecimal("10")), eq(true)))
                .thenReturn(List.of(dto));

        // 2. Perform Request & Verify
        mockMvc.perform(get("/api/v1/beneficios")
                        .param("nome", "Test")
                        .param("descricao", "Desc")
                        .param("valor", "10")
                        .param("ativo", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    @DisplayName("GET /api/v1/beneficios/{id} - Should return benefit")
    void testFindById() throws Exception {
        // 1. Mock Service Response
        final BeneficioDTO dto = new BeneficioDTO(1L, "Test", "Desc", BigDecimal.TEN, true);
        when(service.findById(1L)).thenReturn(dto);

        // 2. Perform Request & Verify
        mockMvc.perform(get("/api/v1/beneficios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Test"));
    }

    @Test
    @DisplayName("POST /api/v1/beneficios - Should create benefit")
    void testCreate() throws Exception {
        // 1. Prepare Data
        final BeneficioDTO input = new BeneficioDTO(null, "New", "Desc", BigDecimal.TEN, true);
        final BeneficioDTO output = new BeneficioDTO(1L, "New", "Desc", BigDecimal.TEN, true);

        when(service.save(any(BeneficioDTO.class))).thenReturn(output);

        // 2. Perform Request & Verify
        mockMvc.perform(post("/api/v1/beneficios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("New"));
    }

    @Test
    @DisplayName("PUT /api/v1/beneficios/{id} - Should update benefit")
    void testUpdate() throws Exception {
        // 1. Prepare Data
        final BeneficioDTO input = new BeneficioDTO(null, "Updated", "Desc", BigDecimal.TEN, true);
        final BeneficioDTO output = new BeneficioDTO(1L, "Updated", "Desc", BigDecimal.TEN, true);

        when(service.update(eq(1L), any(BeneficioDTO.class))).thenReturn(output);

        // 2. Perform Request & Verify
        mockMvc.perform(put("/api/v1/beneficios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Updated"));
    }

    @Test
    @DisplayName("DELETE /api/v1/beneficios/{id} - Should delete benefit")
    void testDelete() throws Exception {
        // 1. Mock Service
        doNothing().when(service).delete(1L);

        // 2. Perform Request & Verify
        mockMvc.perform(delete("/api/v1/beneficios/1"))
                .andExpect(status().isNoContent()); // 204 No Content
    }

    @Test
    @DisplayName("GET /api/v1/beneficios/search/native - Should search using fallback logic")
    void testSearchNative() throws Exception {
        // 1. Mock Service Response
        final BeneficioDTO dto = new BeneficioDTO(1L, "Native", "Desc", BigDecimal.TEN, true);

        // The controller implementation currently falls back to findAll(term, null, null, null)
        when(service.findAll(eq("Native"), isNull(), isNull(), isNull()))
                .thenReturn(List.of(dto));

        // 2. Perform Request & Verify
        mockMvc.perform(get("/api/v1/beneficios/search/native")
                        .param("term", "Native"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Native"));
    }
}