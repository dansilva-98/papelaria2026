package com.curso.papelaria.application;

import com.curso.papelaria.domain.CategoriaMaterial;
import com.curso.papelaria.domain.Material;
import com.curso.papelaria.repository.CategoriaMaterialRepository;
import com.curso.papelaria.repository.MaterialRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final CategoriaMaterialRepository categoriaRepository;

    public MaterialService(
            MaterialRepository materialRepository,
            CategoriaMaterialRepository categoriaRepository) {

        this.materialRepository = materialRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional
    public Material cadastrar(
            String codigo,
            String descricao,
            BigDecimal quantidadeEstoque,
            BigDecimal precoUnitario,
            LocalDate dataCadastro,
            Long categoriaId) {

        if (materialRepository.existsByCodigo(codigo)) {
            throw new RecursoDuplicadoException(
                    "Código do material já cadastrado"
            );
        }

        CategoriaMaterial categoria =
                categoriaRepository.findById(categoriaId)
                        .orElseThrow(() ->
                                new RecursoNaoEncontradoException(
                                        "Categoria de material não encontrada"
                                )
                        );

        Material material = new Material(
                codigo,
                descricao,
                quantidadeEstoque,
                precoUnitario,
                dataCadastro
        );

        categoria.adicionarMaterial(material);

        return materialRepository.save(material);
    }

    @Transactional(readOnly = true)
    public Material buscarPorId(Long id) {

        return materialRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Material não encontrado"
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<Material> listar() {
        return materialRepository.findAll();
    }
}