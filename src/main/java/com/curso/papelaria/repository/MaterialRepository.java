package com.curso.papelaria.repository;

import com.curso.papelaria.domain.Material;
import com.curso.papelaria.domain.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MaterialRepository
        extends JpaRepository<Material, Long>,
        JpaSpecificationExecutor<Material> {

    Optional<Material> findByCodigo(String codigo);

    @EntityGraph(attributePaths = {"categoria", "fornecedor"})
    @Query("select m from Material m where m.id = :id")
    Optional<Material> buscarPorIdComRelacionamentos(@Param("id") Long id);

    boolean existsByCodigo(String codigo);

    List<Material> findByCategoriaId(Long categoriaId);

    boolean existsByCategoriaId(Long categoriaId);

    List<Material> findByStatus(Status status);

    @Override
    @EntityGraph(attributePaths = {"categoria", "fornecedor"})
    List<Material> findAll();

    @Override
    @EntityGraph(attributePaths = {"categoria", "fornecedor"})
    Optional<Material> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"categoria", "fornecedor"})
    Page<Material> findAll(
            Specification<Material> specification,
            Pageable pageable);
}
