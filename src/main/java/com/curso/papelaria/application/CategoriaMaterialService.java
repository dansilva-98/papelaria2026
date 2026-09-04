package com.curso.papelaria.application;

import com.curso.papelaria.domain.CategoriaMaterial;
import com.curso.papelaria.repository.CategoriaMaterialRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaMaterialService {

    private final CategoriaMaterialRepository repository;

    public CategoriaMaterialService(
            CategoriaMaterialRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CategoriaMaterial cadastrar(String nome) {

        if (repository.existsByNomeIgnoreCase(nome)) {
            throw new RecursoDuplicadoException(
                    "Nome da categoria já cadastrado"
            );
        }

        return repository.save(
                new CategoriaMaterial(nome)
        );
    }

    @Transactional(readOnly = true)
    public CategoriaMaterial buscarPorId(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Categoria de material não encontrada"
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<CategoriaMaterial> listar() {
        return repository.findAll();
    }
}