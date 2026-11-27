package com.curso.papelaria.repository;

import com.curso.papelaria.domain.CategoriaMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface CategoriaMaterialRepository
        extends JpaRepository<CategoriaMaterial, Long>,
        JpaSpecificationExecutor<CategoriaMaterial> {

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);

    Optional<CategoriaMaterial> findByNomeIgnoreCase(String nome);
}
