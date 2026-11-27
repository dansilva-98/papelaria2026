package com.curso.papelaria.api.dto;

import com.curso.papelaria.domain.Status;

public record ClienteResponse(Long id, Long pessoaId, String nome, String email,
                              String cpf, String telefone, Status status) { }
