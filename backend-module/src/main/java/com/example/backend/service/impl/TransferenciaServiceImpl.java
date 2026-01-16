package com.example.backend.service.impl;

import com.example.backend.dto.TransferenciaDTO;
import com.example.backend.entity.Beneficio;
import com.example.backend.entity.Transferencia;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.mapper.TransferenciaMapper;
import com.example.backend.repository.BeneficioRepository;
import com.example.backend.repository.TransferenciaRepository;
import com.example.backend.service.TransferenciaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransferenciaServiceImpl implements TransferenciaService {

    @Autowired
    private TransferenciaRepository transferenciaRepository;

    @Autowired
    private BeneficioRepository beneficioRepository;

    @Autowired
    private TransferenciaMapper mapper;

    @Override
    public List<TransferenciaDTO> findAll() {
        return transferenciaRepository.findAll().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public TransferenciaDTO realizarTransferencia(final Long origemId, final Long destinoId, final BigDecimal valor) {
        // 1. Validate Inputs
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor da transferência deve ser positivo.");
        }
        if (origemId.equals(destinoId)) {
            throw new IllegalArgumentException("Conta de origem e destino não podem ser iguais.");
        }

        // 2. Fetch Accounts
        final Beneficio origem = beneficioRepository.findById(origemId)
                .orElseThrow(() -> new ResourceNotFoundException("Conta origem não encontrada ID: " + origemId));

        final Beneficio destino = beneficioRepository.findById(destinoId)
                .orElseThrow(() -> new ResourceNotFoundException("Conta destino não encontrada ID: " + destinoId));

        // 3. Validate Balance
        if (origem.getValor().compareTo(valor) < 0) {
            throw new IllegalArgumentException("Saldo insuficiente para realizar a transferência.");
        }

        // 4. Execute Transfer (Update State)
        origem.setValor(origem.getValor().subtract(valor));
        destino.setValor(destino.getValor().add(valor));

        beneficioRepository.save(origem);
        beneficioRepository.save(destino);

        // 5. Create History Record (Event)
        final Transferencia transferencia = new Transferencia();
        transferencia.setOrigem(origem);
        transferencia.setDestino(destino);
        transferencia.setValor(valor);
        transferencia.setDataHora(LocalDateTime.now());

        final Transferencia savedTransferencia = transferenciaRepository.save(transferencia);

        // 6. Return DTO
        return mapper.toDTO(savedTransferencia);
    }
}