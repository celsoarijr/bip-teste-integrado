package com.example.ejb.stateless;

import com.example.ejb.entity.Beneficio;
import com.example.ejb.entity.Transferencia;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Stateless
public class BeneficioEjbService {

    @PersistenceContext
    private EntityManager em;

    public void transfer(final Long origemId, final Long destinoId, final BigDecimal valor) {
        // 1. Validate inputs
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor da transferência deve ser positivo.");
        }

        if (origemId.equals(destinoId)) {
            throw new IllegalArgumentException("Origem e destino não podem ser iguais.");
        }

        // 2. Load Entities (JPA managed)
        final Beneficio origem = em.find(Beneficio.class, origemId);
        final Beneficio destino = em.find(Beneficio.class, destinoId);

        if (origem == null || destino == null) {
            throw new IllegalArgumentException("Benefício de origem ou destino não encontrado.");
        }

        // 3. Validate Balance
        if (origem.getValor().compareTo(valor) < 0) {
            throw new IllegalArgumentException("Saldo insuficiente na origem.");
        }

        // 4. Update Balances
        origem.setValor(origem.getValor().subtract(valor));
        destino.setValor(destino.getValor().add(valor));

        // Explicitly merge to ensure updates are flushed (Good practice for clarity)
        em.merge(origem);
        em.merge(destino);

        // 5. Record Transfer History
        final Transferencia transferencia = new Transferencia(
                LocalDateTime.now(),
                valor,
                origem,
                destino
        );

        em.persist(transferencia);

        // Transaction commit happens automatically here.
        // If concurrent updates occurred, JPA throws OptimisticLockException (due to @Version),
        // and the container rolls back the transaction.
    }

}