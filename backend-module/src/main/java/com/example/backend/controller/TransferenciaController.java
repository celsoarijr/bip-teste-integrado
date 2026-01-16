package com.example.backend.controller;

import com.example.backend.dto.TransferenciaDTO;
import com.example.backend.service.TransferenciaService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transferencias")
@CrossOrigin(origins = "*")
public class TransferenciaController {

    @Autowired
    private TransferenciaService service;

    @GetMapping
    public ResponseEntity<List<TransferenciaDTO>> findAll() {
        // You might need to update TransferenciaService to return List<TransferenciaDTO>
        // or map it here if the service returns Entities.
        // Assuming service.findAll() returns DTOs based on previous steps:
        return ResponseEntity.ok(service.findAll());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody final TransferenciaRequestDTO request) {
        // The service handles the complex logic: validation, locking, balance update, history creation
        try {
            final TransferenciaDTO created = service.realizarTransferencia(
                    request.getOrigemId(),
                    request.getDestinoId(),
                    request.getValor()
            );
            return ResponseEntity.ok(created);
        } catch (final RuntimeException e) {
            // In case of "Insufficient Balance" or "Account Not Found"
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Simple DTO for the incoming JSON request
    @Data
    public static class TransferenciaRequestDTO {
        private Long origemId;
        private Long destinoId;
        private BigDecimal valor;
    }
}