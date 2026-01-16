package com.example.backend.repository.spec;

import com.example.backend.entity.Beneficio;
import com.example.backend.repository.BeneficioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
class BeneficioSpecificationTest {

    @Autowired
    private BeneficioRepository repository;

    @BeforeEach
    void setUp() {
        // Seed data for testing
        repository.save(new Beneficio(null, "Alpha", "Description One", new BigDecimal("10.00"), true));
        repository.save(new Beneficio(null, "Beta", "Description Two", new BigDecimal("20.00"), false));
        repository.save(new Beneficio(null, "Gamma", "Description One", new BigDecimal("30.00"), true));
    }

    @Test
    @DisplayName("Should filter by Name (Case Insensitive)")
    void testFilterByNome() {
        // Test partial match and case insensitivity
        final Specification<Beneficio> spec = BeneficioSpecification.filter("alp", null, null, null);
        final List<Beneficio> results = repository.findAll(spec);

        assertEquals(1, results.size());
        assertEquals("Alpha", results.get(0).getNome());
    }

    @Test
    @DisplayName("Should filter by Description")
    void testFilterByDescricao() {
        final Specification<Beneficio> spec = BeneficioSpecification.filter(null, "one", null, null);
        final List<Beneficio> results = repository.findAll(spec);

        assertEquals(2, results.size()); // Alpha and Gamma
    }

    @Test
    @DisplayName("Should filter by Valor")
    void testFilterByValor() {
        final Specification<Beneficio> spec = BeneficioSpecification.filter(null, null, new BigDecimal("20.00"), null);
        final List<Beneficio> results = repository.findAll(spec);

        assertEquals(1, results.size());
        assertEquals("Beta", results.get(0).getNome());
    }

    @Test
    @DisplayName("Should filter by Ativo status")
    void testFilterByAtivo() {
        final Specification<Beneficio> spec = BeneficioSpecification.filter(null, null, null, true);
        final List<Beneficio> results = repository.findAll(spec);

        assertEquals(2, results.size()); // Alpha and Gamma
    }

    @Test
    @DisplayName("Should combine all filters (AND logic)")
    void testCombinedFilters() {
        // Should match only Alpha
        final Specification<Beneficio> spec = BeneficioSpecification.filter("Alpha", "One", new BigDecimal("10.00"), true);
        final List<Beneficio> results = repository.findAll(spec);

        assertEquals(1, results.size());
        assertEquals("Alpha", results.get(0).getNome());
    }

    @Test
    @DisplayName("Should return all records when filters are null")
    void testNoFilters() {
        final Specification<Beneficio> spec = BeneficioSpecification.filter(null, null, null, null);
        final List<Beneficio> results = repository.findAll(spec);

        assertEquals(3, results.size());
    }

    @Test
    @DisplayName("Should ignore empty strings in text filters")
    void testEmptyStringFilters() {
        // Empty strings should be treated as null (ignored)
        final Specification<Beneficio> spec = BeneficioSpecification.filter("", "", null, null);
        final List<Beneficio> results = repository.findAll(spec);

        assertEquals(3, results.size());
    }
}