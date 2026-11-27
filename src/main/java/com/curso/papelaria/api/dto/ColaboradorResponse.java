package com.curso.papelaria.api.dto;

import com.curso.papelaria.domain.FuncaoColaborador;
import com.curso.papelaria.domain.Status;

import java.time.LocalDate;

public record ColaboradorResponse(Long id, Long pessoaId, String nome, String email,
                                  String cpf, Status status, String matricula,
                                  FuncaoColaborador funcao, LocalDate dataAdmissao) { }
