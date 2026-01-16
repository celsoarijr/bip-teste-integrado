package com.example.backend.repository;

import com.example.backend.entity.Transferencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransferenciaRepository extends JpaRepository<Transferencia, Long> {
    // You can add custom queries here if needed, e.g., findByOrigemId
}