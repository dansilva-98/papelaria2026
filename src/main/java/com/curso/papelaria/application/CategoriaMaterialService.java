package com.curso.papelaria.application;

import com.curso.papelaria.domain.CategoriaMaterial;
import com.curso.papelaria.domain.Status;
import com.curso.papelaria.repository.CategoriaMaterialRepository;
import com.curso.papelaria.repository.MaterialRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class CategoriaMaterialService {

    private final CategoriaMaterialRepository repository;
    private final MaterialRepository materialRepository;

    public CategoriaMaterialService(
            CategoriaMaterialRepository repository,
            MaterialRepository materialRepository) {
        this.repository = repository;
        this.materialRepository = materialRepository;
    }

    @Transactional
    public CategoriaMaterial cadastrar(String nome) {
        String nomeNormalizado = normalizarNome(nome);

        if (repository.existsByNomeIgnoreCase(nomeNormalizado)) {
            throw new RecursoDuplicadoException(
                    "Nome da categoria já cadastrado"
            );
        }

        return repository.save(
                new CategoriaMaterial(nomeNormalizado)
        );
    }

    @Transactional
    public CategoriaMaterial alterar(Long id, String nome) {
        String nomeNormalizado = normalizarNome(nome);

        if (repository.existsByNomeIgnoreCaseAndIdNot(
                nomeNormalizado, id)) {
            throw new RecursoDuplicadoException(
                    "Nome da categoria já cadastrado"
            );
        }

        CategoriaMaterial categoria = buscarEntidade(id);
        categoria.alterarNome(nomeNormalizado);
        return categoria;
    }

    @Transactional
    public CategoriaMaterial alterarStatus(Long id, Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status é obrigatório");
        }

        CategoriaMaterial categoria = buscarEntidade(id);
        if (status == Status.ATIVO) {
            categoria.ativar();
        } else {
            categoria.inativar();
        }
        return categoria;
    }

    @Transactional
    public void excluir(Long id) {
        CategoriaMaterial categoria = buscarEntidade(id);

        if (materialRepository.existsByCategoriaId(id)) {
            throw new RecursoEmUsoException(
                    "Categoria de material não pode ser excluída porque possui materiais"
            );
        }

        repository.delete(categoria);
        repository.flush();
    }

    @Transactional(readOnly = true)
    public CategoriaMaterial buscarPorId(Long id) {
        return buscarEntidade(id);
    }

    @Transactional(readOnly = true)
    public List<CategoriaMaterial> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<CategoriaMaterial> pesquisar(
            String nome,
            Status status,
            Pageable pageable) {

        validarOrdenacao(pageable, Set.of("id", "nome", "status"));

        Specification<CategoriaMaterial> filtros =
                (root, query, cb) -> cb.conjunction();

        if (nome != null && !nome.isBlank()) {
            String trecho = "%" + nome.trim().toLowerCase(Locale.ROOT) + "%";
            filtros = filtros.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("nome")), trecho));
        }

        if (status != null) {
            filtros = filtros.and((root, query, cb) ->
                    cb.equal(root.get("status"), status));
        }

        return repository.findAll(filtros, pageable);
    }

    private CategoriaMaterial buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Categoria de material não encontrada"
                        )
                );
    }

    private String normalizarNome(String nome) {
        return nome == null ? null : nome.trim();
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
