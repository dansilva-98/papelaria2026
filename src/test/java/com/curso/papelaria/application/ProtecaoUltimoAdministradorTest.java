package com.curso.papelaria.application;

import com.curso.papelaria.domain.ContaAcesso;
import com.curso.papelaria.domain.PerfilAcesso;
import com.curso.papelaria.domain.Pessoa;
import com.curso.papelaria.domain.Status;
import com.curso.papelaria.domain.StatusContaAcesso;
import com.curso.papelaria.repository.ContaAcessoRepository;
import com.curso.papelaria.repository.PessoaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Aula 14: nunca deve restar um sistema sem administrador capaz de autenticar. */
class ProtecaoUltimoAdministradorTest {

    private ContaAcessoRepository contaRepository;
    private PessoaRepository pessoaRepository;
    private ContaAcessoService contaService;
    private PessoaService pessoaService;
    private ContaAcesso administrador;
    private ContaAcesso outroAdministrador;

    @BeforeEach
    void preparar() {
        contaRepository = mock(ContaAcessoRepository.class);
        pessoaRepository = mock(PessoaRepository.class);
        AuditoriaSegurancaService auditoria = mock(AuditoriaSegurancaService.class);
        contaService = new ContaAcessoService(
                contaRepository, pessoaRepository, mock(PasswordEncoder.class), auditoria);
        pessoaService = new PessoaService(pessoaRepository, contaRepository);

        administrador = novaConta(1L, "admin.um");
        outroAdministrador = novaConta(2L, "admin.dois");
        when(contaRepository.findDetalhadaById(1L)).thenReturn(Optional.of(administrador));
        when(contaRepository.findDetalhadaById(2L)).thenReturn(Optional.of(outroAdministrador));
        when(contaRepository.findByLoginIgnoreCase("admin.dois"))
                .thenReturn(Optional.of(outroAdministrador));
        when(contaRepository.findByLoginIgnoreCase("admin.um"))
                .thenReturn(Optional.of(administrador));
    }

    @Test
    void naoDeveBloquearOUltimoAdministradorAtivo() {
        administradoresAptos(administrador);

        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> contaService.alterarStatus(1L, StatusContaAcesso.BLOQUEADA, "admin.dois"));

        assertEquals("O sistema deve manter ao menos um administrador ativo", erro.getMessage());
        assertEquals(StatusContaAcesso.ATIVA, administrador.getStatus());
    }

    @Test
    void devePermitirBloquearAdministradorQuandoExisteOutroAtivo() {
        administradoresAptos(administrador, outroAdministrador);

        assertDoesNotThrow(() ->
                contaService.alterarStatus(1L, StatusContaAcesso.BLOQUEADA, "admin.dois"));
        assertEquals(StatusContaAcesso.BLOQUEADA, administrador.getStatus());
    }

    @Test
    void naoDeveRemoverPerfilAdministrativoDoUltimoAdministrador() {
        administradoresAptos(administrador);

        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> contaService.alterarPerfis(
                        1L, Set.of(PerfilAcesso.OPERADOR), "admin.dois"));

        assertEquals("O sistema deve manter ao menos um administrador ativo", erro.getMessage());
        assertEquals(Set.of(PerfilAcesso.OPERADOR, PerfilAcesso.ADMINISTRADOR), administrador.getPerfis());
    }

    @Test
    void naoDeveRemoverOProprioPerfilAdministrativo() {
        administradoresAptos(administrador, outroAdministrador);

        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> contaService.alterarPerfis(
                        1L, Set.of(PerfilAcesso.OPERADOR), "admin.um"));

        assertEquals("O administrador não pode remover o próprio perfil administrativo", erro.getMessage());
    }

    @Test
    void naoDeveInativarAPessoaDoUltimoAdministrador() {
        administradoresAptos(administrador);
        Pessoa pessoa = administrador.getPessoa();
        when(pessoaRepository.findById(10L)).thenReturn(Optional.of(pessoa));
        when(contaRepository.findByPessoaId(10L)).thenReturn(Optional.of(administrador));

        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> pessoaService.alterarStatus(10L, Status.INATIVO));

        assertEquals("O sistema deve manter ao menos um administrador ativo", erro.getMessage());
        assertEquals(Status.ATIVO, pessoa.getStatus());
    }

    @Test
    void devePermitirInativarAPessoaDeAdministradorQuandoExisteOutro() {
        administradoresAptos(administrador, outroAdministrador);
        Pessoa pessoa = administrador.getPessoa();
        when(pessoaRepository.findById(10L)).thenReturn(Optional.of(pessoa));
        when(contaRepository.findByPessoaId(10L)).thenReturn(Optional.of(administrador));

        pessoaService.alterarStatus(10L, Status.INATIVO);

        assertEquals(Status.INATIVO, pessoa.getStatus());
    }

    @Test
    void devePermitirInativarPessoaSemContaAdministrativa() {
        Pessoa pessoa = new Pessoa("Sem conta", "sem.conta@example.com", "52998224725", LocalDate.now());
        ReflectionTestUtils.setField(pessoa, "id", 11L);
        when(pessoaRepository.findById(11L)).thenReturn(Optional.of(pessoa));
        when(contaRepository.findByPessoaId(11L)).thenReturn(Optional.empty());

        pessoaService.alterarStatus(11L, Status.INATIVO);

        assertEquals(Status.INATIVO, pessoa.getStatus());
    }

    private void administradoresAptos(ContaAcesso... contas) {
        when(contaRepository.bloquearAdministradoresAptos(
                any(), any(), any())).thenReturn(List.of(contas));
    }

    private ContaAcesso novaConta(long id, String login) {
        Pessoa pessoa = new Pessoa("Admin " + login, login + "@example.com",
                id == 1L ? "52998224725" : "11144477735", LocalDate.now());
        ReflectionTestUtils.setField(pessoa, "id", id == 1L ? 10L : 12L);
        ContaAcesso conta = new ContaAcesso(pessoa, login, "{bcrypt}hash");
        conta.concederPerfil(PerfilAcesso.ADMINISTRADOR);
        ReflectionTestUtils.setField(conta, "id", id);
        return conta;
    }
}