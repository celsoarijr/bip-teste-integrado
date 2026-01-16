package com.example.backend.repository.spec;

import com.example.backend.entity.Beneficio;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class BeneficioSpecification {

    public static Specification<Beneficio> filter(final String nome, final String descricao, final BigDecimal valor, final Boolean ativo) {
        return (root, query, criteriaBuilder) -> {
            final List<Predicate> predicates = new ArrayList<>();

            // Filter by Nome (Contains, Case Insensitive)
            if (nome != null && !nome.isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("nome")),
                        "%" + nome.toLowerCase() + "%"
                ));
            }

            // Filter by Descricao (Contains, Case Insensitive)
            if (descricao != null && !descricao.isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("descricao")),
                        "%" + descricao.toLowerCase() + "%"
                ));
            }

            // Filter by Valor (Exact match)
            if (valor != null) {
                predicates.add(criteriaBuilder.equal(root.get("valor"), valor));
            }

            // Filter by Ativo (Exact match)
            if (ativo != null) {
                predicates.add(criteriaBuilder.equal(root.get("ativo"), ativo));
            }

            // Combine all predicates with AND
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}