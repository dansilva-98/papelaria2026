package com.curso.papelaria;

import com.curso.papelaria.application.FornecedorService;
import com.curso.papelaria.application.RecursoDuplicadoException;
import com.curso.papelaria.application.RecursoNaoEncontradoException;
import com.curso.papelaria.domain.Fornecedor;
import com.curso.papelaria.domain.Status;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FornecedorServiceTest {

    @Autowired
    private FornecedorService fornecedorService;

    @Test
    void deveCadastrarFornecedor() {

        Fornecedor fornecedor =
                fornecedorService.cadastrar(
                        "Papelaria Distribuidora Ltda",
                        "12345678000199"
                );

        assertNotNull(fornecedor.getId());

        assertEquals(
                "Papelaria Distribuidora Ltda",
                fornecedor.getRazaoSocial()
        );

        assertEquals(
                "12345678000199",
                fornecedor.getCnpj()
        );

        assertEquals(
                Status.ATIVO,
                fornecedor.getStatus()
        );
    }

    @Test
    void naoDeveCadastrarFornecedorComCnpjDuplicado() {

        fornecedorService.cadastrar(
                "Fornecedor A",
                "11111111000111"
        );

        assertThrows(
                RecursoDuplicadoException.class,
                () -> fornecedorService.cadastrar(
                        "Fornecedor B",
                        "11111111000111"
                )
        );
    }

    @Test
    void deveBuscarFornecedorPorId() {

        Fornecedor fornecedor =
                fornecedorService.cadastrar(
                        "Fornecedor Teste",
                        "22222222000122"
                );

        Fornecedor encontrado =
                fornecedorService.buscarPorId(
                        fornecedor.getId()
                );

        assertEquals(
                fornecedor.getId(),
                encontrado.getId()
        );
    }

    @Test
    void deveLancarErroQuandoFornecedorNaoExiste() {

        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> fornecedorService.buscarPorId(
                        999999L
                )
        );
    }
}