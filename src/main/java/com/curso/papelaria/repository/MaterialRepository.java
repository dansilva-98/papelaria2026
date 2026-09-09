package com.curso.papelaria.repository;

import com.curso.papelaria.domain.Material;
import com.curso.papelaria.domain.Status;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MaterialRepository
        extends JpaRepository<Material, Long> {

    Optional<Material> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    List<Material> findByCategoriaId(Long categoriaId);

    List<Material> findByStatus(Status status);

    @Override
    @EntityGraph(attributePaths = {"categoria", "fornecedor"})
    List<Material> findAll();

    @Override
    @EntityGraph(attributePaths = {"categoria", "fornecedor"})
    Optional<Material> findById(Long id);
}