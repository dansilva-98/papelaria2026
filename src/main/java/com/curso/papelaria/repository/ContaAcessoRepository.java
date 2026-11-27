package com.curso.papelaria.repository;

import com.curso.papelaria.domain.ContaAcesso;
import com.curso.papelaria.domain.PerfilAcesso;
import com.curso.papelaria.domain.Status;
import com.curso.papelaria.domain.StatusContaAcesso;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ContaAcessoRepository extends JpaRepository<ContaAcesso, Long> {

    boolean existsByLoginIgnoreCase(String login);

    boolean existsByPessoaId(Long pessoaId);

    @EntityGraph(attributePaths = {"pessoa", "perfis"})
    Optional<ContaAcesso> findByLoginIgnoreCase(String login);

    @EntityGraph(attributePaths = {"pessoa", "perfis"})
    @Query("select c from ContaAcesso c where c.id = :id")
    Optional<ContaAcesso> findDetalhadaById(@Param("id") Long id);

    @Query("""
            select count(distinct c.id)
            from ContaAcesso c join c.perfis perfil
            where perfil = :perfil and c.status = :status
            """)
    long countByPerfilAndStatus(
            @Param("perfil") PerfilAcesso perfil,
            @Param("status") StatusContaAcesso status);

    /**
     * Administradores capazes de autenticar (conta ativa e pessoa ativa), lidos sob
     * lock de escrita. Serializa operações que podem remover o último administrador
     * e evita que duas transações concorrentes bloqueiem os dois últimos.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select c from ContaAcesso c
            where c.status = :status
              and c.pessoa.status = :statusPessoa
              and :perfil member of c.perfis
            order by c.id
            """)
    List<ContaAcesso> bloquearAdministradoresAptos(
            @Param("perfil") PerfilAcesso perfil,
            @Param("status") StatusContaAcesso status,
            @Param("statusPessoa") Status statusPessoa);

    @Query("select c from ContaAcesso c where c.pessoa.id = :pessoaId")
    Optional<ContaAcesso> findByPessoaId(@Param("pessoaId") Long pessoaId);
}
