package com.example.backend.service;

import com.example.backend.configuration.TestDatabaseConfig;
import com.example.backend.dto.BeneficioDTO;
import com.example.backend.exception.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Import(TestDatabaseConfig.class) // Forces the use of H2
@Transactional // Rolls back data after each test so they stay clean
public class BeneficioServiceTest {

    @Autowired
    private BeneficioService service;

    @Test
    @DisplayName("Should create a new Beneficio successfully")
    void testSave() {
        // 1. Prepare Data
        final BeneficioDTO newBeneficio = new BeneficioDTO(null, "Gym Pass", "Access", new BigDecimal("100.00"), true);

        // 2. Execute
        final BeneficioDTO saved = service.save(newBeneficio);

        // 3. Verify
        assertNotNull(saved.getId());
        assertEquals("Gym Pass", saved.getNome());
        assertEquals(new BigDecimal("100.00"), saved.getValor());
        assertTrue(saved.getAtivo());
    }

    @Test
    @DisplayName("Should find Beneficio by ID")
    void testFindById() {
        // 1. Create Record
        final BeneficioDTO saved = service.save(new BeneficioDTO(null, "Find Me", "Desc", BigDecimal.TEN, true));

        // 2. Execute
        final BeneficioDTO found = service.findById(saved.getId());

        // 3. Verify
        assertNotNull(found);
        assertEquals(saved.getId(), found.getId());
        assertEquals("Find Me", found.getNome());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when finding non-existent ID")
    void testFindByIdNotFound() {
        assertThrows(ResourceNotFoundException.class, () -> service.findById(999L));
    }

    @Test
    @DisplayName("Should find all Beneficios with and without filters")
    void testFindAll() {
        // 1. Prepare Data
        service.save(new BeneficioDTO(null, "Alpha", "Desc A", new BigDecimal("10.00"), true));
        service.save(new BeneficioDTO(null, "Beta", "Desc B", new BigDecimal("20.00"), false));
        service.save(new BeneficioDTO(null, "Gamma", "Desc A", new BigDecimal("30.00"), true));

        // 2. Test No Filters
        final List<BeneficioDTO> all = service.findAll(null, null, null, null);
        assertEquals(3, all.size());

        // 3. Test Filter by Name
        final List<BeneficioDTO> byName = service.findAll("Alpha", null, null, null);
        assertEquals(1, byName.size());
        assertEquals("Alpha", byName.get(0).getNome());

        // 4. Test Filter by Description
        final List<BeneficioDTO> byDesc = service.findAll(null, "Desc A", null, null);
        assertEquals(2, byDesc.size()); // Alpha and Gamma

        // 5. Test Filter by Value
        final List<BeneficioDTO> byValor = service.findAll(null, null, new BigDecimal("20.00"), null);
        assertEquals(1, byValor.size());
        assertEquals("Beta", byValor.get(0).getNome());

        // 6. Test Filter by Active
        final List<BeneficioDTO> byActive = service.findAll(null, null, null, true);
        assertEquals(2, byActive.size()); // Alpha and Gamma
    }

    @Test
    @DisplayName("Should update an existing Beneficio")
    void testUpdate() {
        // 1. Create Record
        final BeneficioDTO saved = service.save(new BeneficioDTO(null, "Old Name", "Old Desc", BigDecimal.ONE, true));

        // 2. Prepare Update
        final BeneficioDTO updateDTO = new BeneficioDTO(null, "New Name", "New Desc", BigDecimal.TEN, false);

        // 3. Execute
        final BeneficioDTO updated = service.update(saved.getId(), updateDTO);

        // 4. Verify
        assertEquals(saved.getId(), updated.getId());
        assertEquals("New Name", updated.getNome());
        assertEquals("New Desc", updated.getDescricao());
        assertEquals(BigDecimal.TEN, updated.getValor());
        assertFalse(updated.getAtivo());

        // Verify persistence
        final BeneficioDTO found = service.findById(saved.getId());
        assertEquals("New Name", found.getNome());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating non-existent ID")
    void testUpdateNotFound() {
        final BeneficioDTO updateDTO = new BeneficioDTO(null, "Name", "Desc", BigDecimal.TEN, true);
        assertThrows(ResourceNotFoundException.class, () -> service.update(999L, updateDTO));
    }

    @Test
    @DisplayName("Should delete an existing Beneficio")
    void testDelete() {
        // 1. Create Record
        final BeneficioDTO saved = service.save(new BeneficioDTO(null, "To Delete", "Desc", BigDecimal.TEN, true));

        // 2. Execute
        service.delete(saved.getId());

        // 3. Verify it's gone
        assertThrows(ResourceNotFoundException.class, () -> service.findById(saved.getId()));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent ID")
    void testDeleteNotFound() {
        assertThrows(ResourceNotFoundException.class, () -> service.delete(999L));
    }

    @Test
    @DisplayName("Should search using native query logic (fallback to spec)")
    void testSearchNative() {
        // 1. Prepare Data
        service.save(new BeneficioDTO(null, "NativeTarget", "Description", BigDecimal.TEN, true));
        service.save(new BeneficioDTO(null, "Ignored", "Description", BigDecimal.TEN, true));

        // 2. Execute
        final List<BeneficioDTO> result = service.searchNative("NativeTarget");

        // 3. Verify
        assertEquals(1, result.size());
        assertEquals("NativeTarget", result.get(0).getNome());
    }
}