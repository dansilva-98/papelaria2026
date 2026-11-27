package com.curso.papelaria.application;

import com.curso.papelaria.domain.CategoriaMaterial;
import com.curso.papelaria.domain.Fornecedor;
import com.curso.papelaria.domain.Material;
import com.curso.papelaria.domain.Status;
import com.curso.papelaria.repository.CategoriaMaterialRepository;
import com.curso.papelaria.repository.FornecedorRepository;
import com.curso.papelaria.repository.MaterialRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final CategoriaMaterialRepository categoriaRepository;
    private final FornecedorRepository fornecedorRepository;
    private final EntityManager entityManager;

    public MaterialService(
            MaterialRepository materialRepository,
            CategoriaMaterialRepository categoriaRepository,
            FornecedorRepository fornecedorRepository,
            EntityManager entityManager) {

        this.materialRepository = materialRepository;
        this.categoriaRepository = categoriaRepository;
        this.fornecedorRepository = fornecedorRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public Material cadastrar(
            String codigo,
            String descricao,
            BigDecimal quantidadeEstoque,
            BigDecimal precoUnitario,
            BigDecimal estoqueMinimo,
            LocalDate dataCadastro,
            Long categoriaId,
            Long fornecedorId) {

        if (materialRepository.existsByCodigo(codigo)) {
            throw new RecursoDuplicadoException(
                    "Código do material já cadastrado"
            );
        }

        CategoriaMaterial categoria = buscarCategoria(categoriaId);

        Material material = new Material(
                codigo,
                descricao,
                quantidadeEstoque,
                precoUnitario,
                estoqueMinimo,
                dataCadastro
        );

        categoria.adicionarMaterial(material);

        if (fornecedorId != null) {
            material.associarFornecedor(buscarFornecedor(fornecedorId));
        }

        return materialRepository.save(material);
    }

    @Transactional
    public Material alterar(
            Long id,
            String descricao,
            BigDecimal precoUnitario,
            BigDecimal estoqueMinimo,
            Long categoriaId,
            Long fornecedorId) {

        Material material = buscarEntidade(id);
        CategoriaMaterial categoria = buscarCategoria(categoriaId);
        Fornecedor fornecedor = fornecedorId == null
                ? null
                : buscarFornecedor(fornecedorId);

        material.alterarDescricao(descricao);
        material.alterarPrecoUnitario(precoUnitario);
        material.alterarEstoqueMinimo(estoqueMinimo);
        material.alterarCategoria(categoria);
        material.alterarFornecedor(fornecedor);
        return material;
    }

    @Transactional
    public Material alterarStatus(Long id, Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status é obrigatório");
        }

        Material material = buscarEntidade(id);
        if (status == Status.ATIVO) {
            material.ativar();
        } else {
            material.inativar();
        }
        return material;
    }

    @Transactional
    public Material receberEstoque(Long id, BigDecimal quantidade) {
        Material material = buscarEntidade(id);
        // Aula 11: lê o saldo mais recente sob lock de escrita (SELECT ... FOR UPDATE).
        entityManager.refresh(material, LockModeType.PESSIMISTIC_WRITE);
        material.adicionarEstoque(quantidade);
        return material;
    }

    @Transactional
    public Material retirarEstoque(Long id, BigDecimal quantidade) {
        Material material = buscarEntidade(id);
        entityManager.refresh(material, LockModeType.PESSIMISTIC_WRITE);
        material.retirarEstoque(quantidade);
        return material;
    }

    @Transactional
    public void excluir(Long id) {
        Material material = buscarEntidade(id);
        materialRepository.delete(material);
        materialRepository.flush();
    }

    @Transactional(readOnly = true)
    public Material buscarPorId(Long id) {
        return buscarEntidade(id);
    }

    @Transactional(readOnly = true)
    public List<Material> listar() {
        return materialRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Material> pesquisar(
            String descricao,
            Status status,
            Long categoriaId,
            Long fornecedorId,
            Boolean abaixoEstoqueMinimo,
            Pageable pageable) {

        validarOrdenacao(pageable, Set.of(
                "id",
                "codigo",
                "descricao",
                "quantidadeEstoque",
                "precoUnitario",
                "estoqueMinimo",
                "dataCadastro",
                "status"
        ));

        Specification<Material> filtros =
                (root, query, cb) -> cb.conjunction();

        if (descricao != null && !descricao.isBlank()) {
            String trecho = "%" + descricao.trim()
                    .toLowerCase(Locale.ROOT) + "%";
            filtros = filtros.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("descricao")), trecho));
        }

        if (status != null) {
            filtros = filtros.and((root, query, cb) ->
                    cb.equal(root.get("status"), status));
        }

        if (categoriaId != null) {
            filtros = filtros.and((root, query, cb) ->
                    cb.equal(root.get("categoria").get("id"), categoriaId));
        }

        if (fornecedorId != null) {
            filtros = filtros.and((root, query, cb) ->
                    cb.equal(root.get("fornecedor").get("id"), fornecedorId));
        }

        if (Boolean.TRUE.equals(abaixoEstoqueMinimo)) {
            filtros = filtros.and((root, query, cb) ->
                    cb.lessThan(
                            root.get("quantidadeEstoque"),
                            root.get("estoqueMinimo")
                    ));
        }

        return materialRepository.findAll(filtros, pageable);
    }

    private Material buscarEntidade(Long id) {
        return materialRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Material não encontrado"
                        )
                );
    }

    private CategoriaMaterial buscarCategoria(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Categoria de material não encontrada"
                        )
                );
    }

    private Fornecedor buscarFornecedor(Long id) {
        return fornecedorRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Fornecedor não encontrado"
                        )
                );
    }

    private void validarOrdenacao(
            Pageable pageable,
            Set<String> camposPermitidos) {

        pageable.getSort().forEach(ordem -> {
            if (!camposPermitidos.contains(ordem.getProperty())) {
                throw new IllegalArgumentException(
                        "Campo de ordenação inválido: "
                                + ordem.getProperty()
                );
            }
        });
    }
}
