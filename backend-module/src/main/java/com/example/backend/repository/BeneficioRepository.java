package com.example.backend.repository;

import com.example.backend.entity.Beneficio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor; // 1. Import this
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BeneficioRepository extends JpaRepository<Beneficio, Long>, JpaSpecificationExecutor<Beneficio> {
    // 2. ^^^ Extending JpaSpecificationExecutor automatically adds findAll(Specification spec)

    // Seniority Showcase: Native Query
    // This is required for the searchNative method in your service
    @Query(value = "SELECT * FROM BENEFICIO WHERE lower(nome) LIKE lower(concat('%', :term, '%')) OR lower(descricao) LIKE lower(concat('%', :term, '%'))", nativeQuery = true)
    List<Beneficio> searchNative(@Param("term") String term);
}