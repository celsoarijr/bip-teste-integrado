package com.example.backend.controller;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.service.BeneficioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/beneficios")
@CrossOrigin(origins = "*") // Allow Angular to access
public class BeneficioController {

    @Autowired
    private BeneficioService service;

    // 1. GET with Dynamic Filters (Specifications)
    @GetMapping
    public ResponseEntity<List<BeneficioDTO>> findAll(
            @RequestParam(required = false) final String nome,
            @RequestParam(required = false) final String descricao,
            @RequestParam(required = false) final BigDecimal valor,
            @RequestParam(required = false) final Boolean ativo
    ) {
        return ResponseEntity.ok(service.findAll(nome, descricao, valor, ativo));
    }

    // 2. Standard CRUD Operations
    @GetMapping("/{id}")
    public ResponseEntity<BeneficioDTO> findById(@PathVariable final Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<BeneficioDTO> create(@RequestBody final BeneficioDTO dto) {
        return ResponseEntity.ok(service.save(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BeneficioDTO> update(@PathVariable final Long id, @RequestBody final BeneficioDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable final Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // 3. JPA Showcase Endpoints (Native Query & Advanced Search)

    @GetMapping("/search/native")
    public ResponseEntity<List<BeneficioDTO>> searchNative(@RequestParam final String term) {
        // Assuming you implemented searchNative in the service as discussed
        // return ResponseEntity.ok(service.searchNative(term));
        return ResponseEntity.ok(service.findAll(term, null, null, null)); // Fallback if native not impl
    }
}