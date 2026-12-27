package com.lunail.lunail_api.integration;

import com.lunail.lunail_api.model.Acabamento;
import com.lunail.lunail_api.repository.AcabamentoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de integração do repositório de acabamentos.
 *
 * Verifica a persistência, consulta, atualização,
 * exclusão e restrições de unicidade no PostgreSQL.
 */
@Testcontainers
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=update",
        "spring.sql.init.mode=never"
})
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class AcabamentoRepositoryTest {

    // =====================================================
    // CONFIGURAÇÃO DO POSTGRESQL TEMPORÁRIO
    // =====================================================

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("lunail_test")
                    .withUsername("teste")
                    .withPassword("teste");

    // Repositório real conectado ao PostgreSQL temporário
    @Autowired
    private AcabamentoRepository acabamentoRepository;

    // Controle do contexto de persistência
    @Autowired
    private TestEntityManager entityManager;

    // =====================================================
    // MÉTODO AUXILIAR
    // =====================================================

    /**
     * Salva um acabamento e limpa o contexto de persistência
     * para garantir uma nova consulta ao banco.
     */
    private Acabamento salvarAcabamento(
            String nome,
            String descricao) {

        Acabamento acabamento = new Acabamento(
                nome,
                descricao
        );

        Acabamento acabamentoSalvo =
                acabamentoRepository.save(acabamento);

        entityManager.flush();
        entityManager.clear();

        return acabamentoSalvo;
    }

    // =====================================================
    // TESTE 01 - SALVAR ACABAMENTO COM DESCRIÇÃO
    // =====================================================

    @Test
    void deveSalvarAcabamentoComDescricao() {

        Acabamento acabamento = salvarAcabamento(
                "Cremoso",
                "Acabamento uniforme e sem partículas."
        );

        Optional<Acabamento> resultado =
                acabamentoRepository.findById(acabamento.getId());

        assertTrue(resultado.isPresent());

        Acabamento acabamentoSalvo = resultado.get();

        assertNotNull(acabamentoSalvo.getId());

        assertEquals(
                "Cremoso",
                acabamentoSalvo.getNomeAcabamento()
        );

        assertEquals(
                "Acabamento uniforme e sem partículas.",
                acabamentoSalvo.getDescricao()
        );
    }

    // =====================================================
    // TESTE 02 - SALVAR ACABAMENTO SEM DESCRIÇÃO
    // =====================================================

    @Test
    void deveSalvarAcabamentoSemDescricao() {

        Acabamento acabamento = salvarAcabamento(
                "Cintilante",
                null
        );

        Optional<Acabamento> resultado =
                acabamentoRepository.findById(acabamento.getId());

        assertTrue(resultado.isPresent());

        assertEquals(
                "Cintilante",
                resultado.get().getNomeAcabamento()
        );

        // Confirma que o banco aceita descrição nula
        assertNull(resultado.get().getDescricao());
    }

    // =====================================================
    // TESTE 03 - LISTAGEM DE ACABAMENTOS
    // =====================================================

    @Test
    void deveListarAcabamentosCadastrados() {

        Acabamento cremoso = salvarAcabamento(
                "Cremoso",
                "Acabamento uniforme."
        );

        Acabamento cintilante = salvarAcabamento(
                "Cintilante",
                "Acabamento com brilho."
        );

        Acabamento magnetico = salvarAcabamento(
                "Magnético",
                null
        );

        // Consulta todos os acabamentos
        List<Acabamento> acabamentos =
                acabamentoRepository.findAll();

        assertEquals(3, acabamentos.size());

        // Verifica os identificadores
        assertThat(acabamentos)
                .extracting(Acabamento::getId)
                .containsExactlyInAnyOrder(
                        cremoso.getId(),
                        cintilante.getId(),
                        magnetico.getId()
                );

        // Verifica os nomes
        assertThat(acabamentos)
                .extracting(Acabamento::getNomeAcabamento)
                .containsExactlyInAnyOrder(
                        "Cremoso",
                        "Cintilante",
                        "Magnético"
                );
    }

    // =====================================================
    // TESTE 04 - IMPEDIR NOME DUPLICADO
    // =====================================================

    @Test
    void deveImpedirNomeDeAcabamentoDuplicado() {

        salvarAcabamento(
                "Cremoso",
                "Primeira descrição."
        );

        // Mesmo nome com uma descrição diferente
        Acabamento acabamentoDuplicado = new Acabamento(
                "Cremoso",
                "Segunda descrição."
        );

        // Verifica a restrição UNIQUE do PostgreSQL
        assertThatThrownBy(() -> {

            acabamentoRepository.save(acabamentoDuplicado);

            entityManager.flush();

        }).rootCause()
                .isInstanceOfSatisfying(
                        SQLException.class,
                        erro -> assertEquals("23505", erro.getSQLState())
                );
    }

    // =====================================================
    // TESTE 05 - ATUALIZAR ACABAMENTO
    // =====================================================

    @Test
    void deveAtualizarAcabamento() {

        Acabamento acabamento = salvarAcabamento(
                "Brilhante",
                "Descrição antiga."
        );

        // Atualiza o nome e a descrição
        acabamento.setNomeAcabamento("Holográfico");

        acabamento.setDescricao(
                "Reflete diferentes cores conforme a iluminação."
        );

        acabamentoRepository.save(acabamento);

        entityManager.flush();
        entityManager.clear();

        // Recupera o registro atualizado
        Optional<Acabamento> resultado =
                acabamentoRepository.findById(acabamento.getId());

        assertTrue(resultado.isPresent());

        assertEquals(
                "Holográfico",
                resultado.get().getNomeAcabamento()
        );

        assertEquals(
                "Reflete diferentes cores conforme a iluminação.",
                resultado.get().getDescricao()
        );

        // Confirma que o identificador foi preservado
        assertEquals(
                acabamento.getId(),
                resultado.get().getId()
        );
    }

    // =====================================================
    // TESTE 06 - EXCLUIR ACABAMENTO
    // =====================================================

    @Test
    void deveExcluirAcabamentoSemEsmaltesAssociados() {

        Acabamento acabamento = salvarAcabamento(
                "Acabamento Temporário",
                null
        );

        // Exclui o registro
        acabamentoRepository.deleteById(acabamento.getId());

        entityManager.flush();
        entityManager.clear();

        // Confirma que o registro foi removido
        Optional<Acabamento> resultado =
                acabamentoRepository.findById(acabamento.getId());

        assertTrue(resultado.isEmpty());
    }
}