package com.curso.papelaria.repository;

import com.curso.papelaria.domain.CategoriaMaterial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoriaMaterialRepository
        extends JpaRepository<CategoriaMaterial, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    Optional<CategoriaMaterial> findByNomeIgnoreCase(String nome);
}