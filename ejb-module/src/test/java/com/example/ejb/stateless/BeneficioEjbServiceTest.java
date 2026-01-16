package com.example.ejb.stateless;

import com.example.ejb.entity.Beneficio;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BeneficioEjbServiceTest {

    private EntityManagerFactory emf;
    private EntityManager em;
    private BeneficioEjbService service;

    @BeforeEach
    void setUp() throws Exception {
        // 1. Initialize JPA with H2
        emf = Persistence.createEntityManagerFactory("EjbTestPU");
        em = emf.createEntityManager();

        // 2. Initialize Service
        service = new BeneficioEjbService();

        // 3. Inject EntityManager manually (Reflection)
        final Field emField = BeneficioEjbService.class.getDeclaredField("em");
        emField.setAccessible(true);
        emField.set(service, em);

        // 4. Start Transaction
        em.getTransaction().begin();
    }

    @AfterEach
    void tearDown() {
        if (em != null) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
        if (emf != null) {
            emf.close();
        }
    }

    // Helper method to create data
    private Beneficio createBeneficio(final String nome, final String valor) {
        final Beneficio b = new Beneficio();
        b.setNome(nome);
        b.setValor(new BigDecimal(valor));
        b.setAtivo(true);
        em.persist(b);
        return b;
    }

    @Test
    void testTransferenciaSucesso() {
        final Beneficio origem = createBeneficio("Origem", "100.00");
        final Beneficio destino = createBeneficio("Destino", "50.00");
        em.flush(); // Generate IDs

        service.transfer(origem.getId(), destino.getId(), new BigDecimal("20.00"));
        em.flush();

        em.refresh(origem);
        em.refresh(destino);

        assertEquals(0, new BigDecimal("80.00").compareTo(origem.getValor()));
        assertEquals(0, new BigDecimal("70.00").compareTo(destino.getValor()));
    }

    @Test
    void testTransferenciaSaldoInsuficiente() {
        final Beneficio origem = createBeneficio("Origem", "50.00");
        final Beneficio destino = createBeneficio("Destino", "50.00");
        em.flush();

        // Try to transfer more than balance
        final Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            service.transfer(origem.getId(), destino.getId(), new BigDecimal("100.00"));
        });

        assertEquals("Saldo insuficiente na origem.", exception.getMessage());
    }

    @Test
    void testTransferenciaValorInvalido() {
        // Try to transfer zero or negative
        final Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            service.transfer(1L, 2L, new BigDecimal("-10.00"));
        });

        assertEquals("Valor da transferência deve ser positivo.", exception.getMessage());
    }

    @Test
    void testTransferenciaMesmaConta() {
        // Try to transfer to self
        final Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            service.transfer(1L, 1L, new BigDecimal("10.00"));
        });

        assertEquals("Origem e destino não podem ser iguais.", exception.getMessage());
    }
}