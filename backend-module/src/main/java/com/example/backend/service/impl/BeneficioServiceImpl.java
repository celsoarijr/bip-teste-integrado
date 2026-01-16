package com.example.backend.service.impl;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.entity.Beneficio;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.mapper.BeneficioMapper;
import com.example.backend.repository.BeneficioRepository;
import com.example.backend.repository.spec.BeneficioSpecification;
import com.example.backend.service.BeneficioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BeneficioServiceImpl implements BeneficioService {

    @Autowired
    private BeneficioRepository repository;

    @Autowired
    private BeneficioMapper mapper;

    @Override
    public List<BeneficioDTO> findAll(String nome, String descricao, BigDecimal valor, Boolean ativo) {
        // Uses the Specification to build a dynamic query based on non-null parameters
        Specification<Beneficio> spec = BeneficioSpecification.filter(nome, descricao, valor, ativo);

        return repository.findAll(spec).stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public BeneficioDTO findById(Long id) {
        Beneficio entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Beneficio not found with id: " + id));
        return mapper.toDTO(entity);
    }

    @Override
    @Transactional
    public BeneficioDTO save(BeneficioDTO dto) {
        Beneficio entity = mapper.toEntity(dto);
        // Ensure ID is null for creation
        entity.setId(null);
        return mapper.toDTO(repository.save(entity));
    }

    @Override
    @Transactional
    public BeneficioDTO update(Long id, BeneficioDTO dto) {
        Beneficio existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Beneficio not found with id: " + id));

        existing.setNome(dto.getNome());
        existing.setDescricao(dto.getDescricao());
        existing.setValor(dto.getValor());
        existing.setAtivo(dto.getAtivo());

        return mapper.toDTO(repository.save(existing));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Cannot delete. Beneficio not found with id: " + id);
        }
        repository.deleteById(id);
    }

    // --- JPA Showcase Implementation ---

    @Override
    public List<BeneficioDTO> searchNative(String term) {
        // This assumes you added the @Query(nativeQuery=true) method in your Repository
        // If not, this will fail compilation. Ensure BeneficioRepository has searchByNameNative.
        // Fallback logic if repository method isn't there yet:
        Specification<Beneficio> spec = BeneficioSpecification.filter(term, null, null, null);
        return repository.findAll(spec).stream().map(mapper::toDTO).collect(Collectors.toList());
    }
}